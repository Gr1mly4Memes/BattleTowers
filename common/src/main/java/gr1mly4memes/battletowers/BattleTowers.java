package gr1mly4memes.battletowers;

import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import gr1mly4memes.battletowers.entity.TowerGolemFireballEntity;
import gr1mly4memes.battletowers.platform.Services;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;

public class BattleTowers {

    // NOTE: these must stay null until a loader registers them. Constructing
    // EntityType/SoundEvent instances touches the vanilla registries
    // (intrusive holders), which are already frozen by the time NeoForge
    // constructs mods. Each loader entrypoint builds them at registration
    // time: Registry.register on Fabric, DeferredRegister suppliers on NeoForge.
    public static EntityType<TowerGolemEntity> BATTLE_TOWER_GOLEM;
    public static EntityType<TowerGolemFireballEntity> BATTLE_TOWER_GOLEM_FIREBALL;

    public static SoundEvent SOUND_GOLEM_AMBIENT;
    public static SoundEvent SOUND_GOLEM_AWAKEN;
    public static SoundEvent SOUND_GOLEM_DEATH;
    public static SoundEvent SOUND_GOLEM_HURT;
    public static SoundEvent SOUND_GOLEM_SPECIAL;
    public static SoundEvent SOUND_GOLEM_CHARGE;

    public static SoundEvent SOUND_TOWER_CRUMBLE;
    public static SoundEvent SOUND_TOWER_BREAK_START;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static void init() {
        Constants.LOG.info("Hello from Common init on {}!", Services.PLATFORM.getPlatformName());
    }

    public static EntityType<TowerGolemEntity> createGolemType() {
        return EntityType.Builder
                .of(TowerGolemEntity::new, MobCategory.MONSTER)
                .sized(1.7f, 4f)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, id("battle_tower_golem")));
    }

    public static EntityType<TowerGolemFireballEntity> createFireballType() {
        return EntityType.Builder
                .of((EntityType<TowerGolemFireballEntity> type, Level level) -> new TowerGolemFireballEntity(type, level), MobCategory.MISC)
                .sized(.4f, .4f)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, id("battle_tower_golem_fireball")));
    }

    public static SoundEvent createSound(String path) {
        return SoundEvent.createVariableRangeEvent(id(path));
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerEntities() {
        BATTLE_TOWER_GOLEM = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("battle_tower_golem"), createGolemType());
        BATTLE_TOWER_GOLEM_FIREBALL = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("battle_tower_golem_fireball"), createFireballType());
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerSounds() {
        SOUND_GOLEM_AMBIENT = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_ambient"), createSound("golem_ambient"));
        SOUND_GOLEM_AWAKEN = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_awaken"), createSound("golem_awaken"));
        SOUND_GOLEM_DEATH = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_death"), createSound("golem_death"));
        SOUND_GOLEM_HURT = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_hurt"), createSound("golem_hurt"));
        SOUND_GOLEM_SPECIAL = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_special"), createSound("golem_special"));
        SOUND_GOLEM_CHARGE = Registry.register(BuiltInRegistries.SOUND_EVENT, id("golem_charge"), createSound("golem_charge"));
        SOUND_TOWER_CRUMBLE = Registry.register(BuiltInRegistries.SOUND_EVENT, id("tower_crumble"), createSound("tower_crumble"));
        SOUND_TOWER_BREAK_START = Registry.register(BuiltInRegistries.SOUND_EVENT, id("tower_break_start"), createSound("tower_break_start"));
    }
}
