package gr1mly4memes.battletowers;

import gr1mly4memes.battletowers.entity.render.TowerGolemModel;
import gr1mly4memes.battletowers.entity.render.TowerGolemRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class BattleTowersFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BattleTowers.BATTLE_TOWER_GOLEM, TowerGolemRenderer::new);
        ModelLayerRegistry.registerModelLayer(BattleTowersClient.MODEL_TOWER_GOLEM_LAYER, TowerGolemModel::getTexturedModelData);
        EntityRendererRegistry.register(BattleTowers.BATTLE_TOWER_GOLEM_FIREBALL, ThrownItemRenderer::new);
    }
}
