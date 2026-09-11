package gr1mly4memes.battletowers;

import net.minecraft.client.model.geom.ModelLayerLocation;

public final class BattleTowersClient {
    public static final ModelLayerLocation MODEL_TOWER_GOLEM_LAYER =
            new ModelLayerLocation(BattleTowers.id("tower_golem"), "main");

    private BattleTowersClient() {}

    public static ModelLayerLocation getGolemLayer() {
        return MODEL_TOWER_GOLEM_LAYER;
    }
}
