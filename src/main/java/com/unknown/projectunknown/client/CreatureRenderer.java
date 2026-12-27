package com.unknown.projectunknown.client;

import com.unknown.projectunknown.ProjectUnknown;
import com.unknown.projectunknown.entity.CreatureEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CreatureRenderer extends MobRenderer<CreatureEntity, CreatureModel<CreatureEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ProjectUnknown.MODID, "textures/entity/creature.png");

    public CreatureRenderer(EntityRendererProvider.Context context) {
        super(context, new CreatureModel<>(context.bakeLayer(CreatureModel.LAYER_LOCATION)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(CreatureEntity entity) {
        return TEXTURE;
    }
}
