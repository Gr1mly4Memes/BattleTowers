package gr1mly4memes.battletowers;

import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import gr1mly4memes.battletowers.world.BattleTowerDestructionManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class BattleTowersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        BattleTowers.init();
        BattleTowers.registerEntities();
        BattleTowers.registerSounds();
        FabricDefaultAttributeRegistry.register(BattleTowers.BATTLE_TOWER_GOLEM, TowerGolemEntity.createTowerGolemAttributes());

        ServerEntityEvents.ENTITY_LOAD.register(BattleTowerEvents::onEntityLoad);
        ServerTickEvents.START_LEVEL_TICK.register(BattleTowerDestructionManager::tick);
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
                BattleTowerEvents.onUseBlock(player, world, hitResult.getBlockPos()));
    }
}
