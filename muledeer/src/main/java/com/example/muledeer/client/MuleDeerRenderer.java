package com.example.muledeer.client;

import com.example.muledeer.MuleDeerMod;
import com.example.muledeer.entity.MuleDeerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MuleDeerRenderer extends MobRenderer<MuleDeerEntity, MuleDeerModel> {
    private static final ResourceLocation[] COATS = {
            tex("mule_deer_0"), tex("mule_deer_1"), tex("mule_deer_2")
    };
    private static final ResourceLocation FAWN = tex("mule_deer_fawn");

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(MuleDeerMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    public MuleDeerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MuleDeerModel(ctx.bakeLayer(MuleDeerModel.LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MuleDeerEntity e) {
        return e.isBaby() ? FAWN : COATS[e.getCoat() % COATS.length];
    }

    @Override
    protected void scale(MuleDeerEntity e, PoseStack ps, float partialTick) {
        if (e.isBaby()) {
            ps.scale(0.5F, 0.5F, 0.5F);
            this.shadowRadius = 0.25F;
        } else {
            float s = e.isBuck() ? 1.08F : 1.0F;
            ps.scale(s, s, s);
            this.shadowRadius = 0.5F;
        }
    }
}
