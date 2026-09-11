package gr1mly4memes.battletowers.entity.render;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public class TowerGolemModel extends HumanoidModel<TowerGolemRenderState> {

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        return LayerDefinition.create(mesh, 64, 32);
    }

    public TowerGolemModel(ModelPart root) {
        super(root);
    }
}
