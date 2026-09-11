package gr1mly4memes.battletowers.entity.render;

import static gr1mly4memes.battletowers.BattleTowers.id;

import gr1mly4memes.battletowers.BattleTowersClient;
import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

public class TowerGolemRenderer extends HumanoidMobRenderer<TowerGolemEntity, TowerGolemRenderState, TowerGolemModel> {

    private static final Identifier TEXTURE_DORMANT = id("textures/model/tower_golem_dormant.png");
    private static final Identifier TEXTURE_AWAKE = id("textures/model/tower_golem.png");

    public TowerGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new TowerGolemModel(context.bakeLayer(BattleTowersClient.MODEL_TOWER_GOLEM_LAYER)), 0.95f);
    }

    @Override
    public TowerGolemRenderState createRenderState() {
        return new TowerGolemRenderState();
    }

    @Override
    public void extractRenderState(TowerGolemEntity entity, TowerGolemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dormant = entity.isDormant();
    }

    @Override
    public Identifier getTextureLocation(TowerGolemRenderState state) {
        return state.dormant ? TEXTURE_DORMANT : TEXTURE_AWAKE;
    }
}
