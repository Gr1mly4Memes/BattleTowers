#!/usr/bin/env bash
# Uploads the built Fabric + NeoForge jars to Modrinth as two separate versions
# (one per loader). Modrinth's quick-download always serves a version's primary
# file, so a single combined version would hand NeoForge users the Fabric jar.
# Requires MODRINTH_TOKEN (a Modrinth PAT with VERSION_CREATE scope).
set -euo pipefail

# --- Project metadata -------------------------------------------------------
PROP() { grep -E "^$1=" gradle.properties | head -n1 | cut -d= -f2- | tr -d '\r'; }

VERSION=$(PROP version)
MC_VERSION=$(PROP minecraft_version)

MODRINTH_PROJECT_ID="1WoX7FWI" # https://modrinth.com/mod/battletowers

# --- Version number: <gradle version>+<commit count> ------------------------
# Unique per commit, valid semver build metadata. Bumping `version` in
# gradle.properties gives you a clean new base version. Modrinth allows the
# same version_number across loaders, so both loader versions share it.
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

# --- Upload one loader version ----------------------------------------------
upload() {
  local loader="$1" jar="$2" part="$3"

  cat > version.json <<EOF
{
  "name": "Battle Towers ${VERSION_NUMBER}",
  "version_number": "${VERSION_NUMBER}",
  "changelog": $(printf '%s' "$CHANGELOG" | jq -Rs .),
  "dependencies": [],
  "game_versions": ["${MC_VERSION}"],
  "version_type": "release",
  "loaders": ["${loader}"],
  "featured": false,
  "project_id": "${MODRINTH_PROJECT_ID}",
  "primary_file": "${part}",
  "file_parts": ["${part}"],
  "environment": "client_and_server"
}
EOF

  echo "Releasing Battle Towers ${VERSION_NUMBER} (${loader}, ${MC_VERSION}) to Modrinth..."

  local response http_code body
  response=$(curl -sS -w '\n%{http_code}' -X POST "https://api.modrinth.com/v2/version" \
    -H "Authorization: ${MODRINTH_TOKEN}" \
    -F "data=<version.json;type=application/json" \
    -F "${part}=@${jar};type=application/octet-stream")

  http_code=$(printf '%s' "$response" | tail -n1)
  body=$(printf '%s' "$response" | sed '$d')

  if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
    echo "Released: $(printf '%s' "$body" | jq -r '.url // "ok"')"
  else
    echo "Modrinth API error for ${loader} (HTTP ${http_code}):" >&2
    printf '%s\n' "$body" | jq . 2>/dev/null || printf '%s\n' "$body"
    exit 1
  fi
}

upload "fabric" "$FABRIC_JAR" "fabric"
upload "neoforge" "$NEOFORGE_JAR" "neoforge"