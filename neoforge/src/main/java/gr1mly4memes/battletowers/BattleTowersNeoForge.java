package gr1mly4memes.battletowers;

import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import gr1mly4memes.battletowers.entity.render.TowerGolemModel;
import gr1mly4memes.battletowers.entity.render.TowerGolemRenderer;
import gr1mly4memes.battletowers.world.BattleTowerDestructionManager;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Constants.MOD_ID)
public class BattleTowersNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, Constants.MOD_ID);

    static {
        // Suppliers run during the registry events when writes are allowed.
        // They also publish the instances to the common holders used by
        // gameplay/render code, which only runs after registration.
        ENTITY_TYPES.register("battle_tower_golem",
                () -> BattleTowers.BATTLE_TOWER_GOLEM = BattleTowers.createGolemType());
        ENTITY_TYPES.register("battle_tower_golem_fireball",
                () -> BattleTowers.BATTLE_TOWER_GOLEM_FIREBALL = BattleTowers.createFireballType());
        SOUND_EVENTS.register("golem_ambient",
                () -> BattleTowers.SOUND_GOLEM_AMBIENT = BattleTowers.createSound("golem_ambient"));
        SOUND_EVENTS.register("golem_awaken",
                () -> BattleTowers.SOUND_GOLEM_AWAKEN = BattleTowers.createSound("golem_awaken"));
        SOUND_EVENTS.register("golem_death",
                () -> BattleTowers.SOUND_GOLEM_DEATH = BattleTowers.createSound("golem_death"));
        SOUND_EVENTS.register("golem_hurt",
                () -> BattleTowers.SOUND_GOLEM_HURT = BattleTowers.createSound("golem_hurt"));
        SOUND_EVENTS.register("golem_special",
                () -> BattleTowers.SOUND_GOLEM_SPECIAL = BattleTowers.createSound("golem_special"));
        SOUND_EVENTS.register("golem_charge",
                () -> BattleTowers.SOUND_GOLEM_CHARGE = BattleTowers.createSound("golem_charge"));
        SOUND_EVENTS.register("tower_crumble",
                () -> BattleTowers.SOUND_TOWER_CRUMBLE = BattleTowers.createSound("tower_crumble"));
        SOUND_EVENTS.register("tower_break_start",
                () -> BattleTowers.SOUND_TOWER_BREAK_START = BattleTowers.createSound("tower_break_start"));
    }

    public BattleTowersNeoForge(IEventBus eventBus) {
        BattleTowers.init();
        ENTITY_TYPES.register(eventBus);
        SOUND_EVENTS.register(eventBus);
        eventBus.addListener(this::registerAttributes);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            eventBus.addListener(this::registerLayerDefinitions);
            eventBus.addListener(this::registerRenderers);
        }
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(BattleTowers.BATTLE_TOWER_GOLEM, TowerGolemEntity.createTowerGolemAttributes().build());
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BattleTowersClient.MODEL_TOWER_GOLEM_LAYER, TowerGolemModel::getTexturedModelData);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BattleTowers.BATTLE_TOWER_GOLEM, TowerGolemRenderer::new);
        event.registerEntityRenderer(BattleTowers.BATTLE_TOWER_GOLEM_FIREBALL, ThrownItemRenderer::new);
    }

    @EventBusSubscriber(modid = Constants.MOD_ID)
    public static class Events {
        @SubscribeEvent
        public static void onEntityJoin(EntityJoinLevelEvent event) {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                BattleTowerEvents.onEntityLoad(event.getEntity(), serverLevel);
            }
        }

        @SubscribeEvent
        public static void onLevelTick(LevelTickEvent.Pre event) {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                BattleTowerDestructionManager.tick(serverLevel);
            }
        }
    }
}
