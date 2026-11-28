#!/usr/bin/env bash
# Uploads the built Fabric + NeoForge jars to Modrinth as a single version.
# Requires MODRINTH_TOKEN (a Modrinth PAT with VERSION_CREATE scope).
set -euo pipefail

# --- Project metadata -------------------------------------------------------
PROP() { grep -E "^$1=" gradle.properties | head -n1 | cut -d= -f2- | tr -d '\r'; }

VERSION=$(PROP version)
MC_VERSION=$(PROP minecraft_version)

MODRINTH_PROJECT_ID="1WoX7FWI" # https://modrinth.com/mod/battletowers

# --- Version number: <gradle version>+<commit count> ------------------------
# Unique per commit, valid semver build metadata. Bumping `version` in
# gradle.properties gives you a clean new base version.
COMMIT_COUNT=$(git rev-list --count HEAD)
VERSION_NUMBER="${VERSION}+${COMMIT_COUNT}"

# --- Changelog: commits since last tag, else last 10 commits ----------------
if git describe --tags --abbrev=0 >/dev/null 2>&1; then
  CHANGELOG=$(git log --pretty=format:'- %s (%h)' "$(git describe --tags --abbrev=0)..HEAD")
else
  CHANGELOG=$(git log -10 --pretty=format:'- %s (%h)')
fi
[ -z "$CHANGELOG" ] && CHANGELOG="Automated release"

# --- Locate jars ------------------------------------------------------------
FABRIC_JAR="fabric/build/libs/battletowers-fabric-${MC_VERSION}-${VERSION}.jar"
NEOFORGE_JAR="neoforge/build/libs/battletowers-neoforge-${MC_VERSION}-${VERSION}.jar"

for jar in "$FABRIC_JAR" "$NEOFORGE_JAR"; do
  if [ ! -f "$jar" ]; then
    echo "ERROR: expected jar not found: $jar" >&2
    exit 1
  fi
done

# --- Build version metadata -------------------------------------------------
cat > version.json <<EOF
{
  "name": "Battle Towers ${VERSION_NUMBER}",
  "version_number": "${VERSION_NUMBER}",
  "changelog": $(printf '%s' "$CHANGELOG" | jq -Rs .),
  "dependencies": [],
  "game_versions": ["${MC_VERSION}"],
  "version_type": "release",
  "loaders": ["fabric", "neoforge"],
  "featured": false,
  "project_id": "${MODRINTH_PROJECT_ID}",
  "primary_file": "fabric",
  "file_parts": ["fabric", "neoforge"],
  "environment": "client_and_server"
}
EOF

# --- Upload (single multipart request) --------------------------------------
echo "Releasing Battle Towers ${VERSION_NUMBER} (${MC_VERSION}) to Modrinth..."

RESPONSE=$(curl -sS -w '\n%{http_code}' -X POST "https://api.modrinth.com/v2/version" \
  -H "Authorization: ${MODRINTH_TOKEN}" \
  -F "data=<version.json;type=application/json" \
  -F "fabric=<${FABRIC_JAR};type=application/octet-stream" \
  -F "neoforge=<${NEOFORGE_JAR};type=application/octet-stream")

HTTP_CODE=$(printf '%s' "$RESPONSE" | tail -n1)
BODY=$(printf '%s' "$RESPONSE" | sed '$d')

if [ "$HTTP_CODE" -ge 200 ] && [ "$HTTP_CODE" -lt 300 ]; then
  echo "Released: $(printf '%s' "$BODY" | jq -r '.url // "ok"')"
else
  echo "Modrinth API error (HTTP ${HTTP_CODE}):" >&2
  printf '%s\n' "$BODY" | jq . 2>/dev/null || printf '%s\n' "$BODY"
  exit 1
fi
