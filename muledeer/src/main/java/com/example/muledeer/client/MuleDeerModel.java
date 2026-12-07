package com.example.muledeer.client;

import com.example.muledeer.MuleDeerMod;
import com.example.muledeer.entity.MuleDeerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class MuleDeerModel extends EntityModel<MuleDeerEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(MuleDeerMod.MOD_ID, "mule_deer"), "main");

    private static final float NECK_LEN = 10.0F;
    private static final float DEG = (float) Math.PI / 180.0F;

    private final ModelPart root, neck, head, tail, legFL, legFR, legBL, legBR;
    private final List<ModelPart> beams = new ArrayList<>();
    private final List<ModelPart> tier1 = new ArrayList<>();
    private final List<ModelPart> tier2 = new ArrayList<>();
    private final List<ModelPart> tier3 = new ArrayList<>();

    public MuleDeerModel(ModelPart root) {
        this.root = root;
        this.neck = root.getChild("neck");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.legFL = root.getChild("leg_fl");
        this.legFR = root.getChild("leg_fr");
        this.legBL = root.getChild("leg_bl");
        this.legBR = root.getChild("leg_br");

        for (String s : new String[]{"l", "r"}) {
            ModelPart beam = head.getChild(s + "_beam");
            ModelPart a = beam.getChild("fork_a");
            ModelPart b = beam.getChild("fork_b");
            beams.add(beam);
            tier1.add(a.getChild("tine_1"));
            tier1.add(b.getChild("tine_1"));
            tier2.add(a.getChild("tine_2"));
            tier2.add(b.getChild("tine_2"));
            tier3.add(beam.getChild("brow"));
        }
    }

    private static PartDefinition tine(PartDefinition parent, String name, float x, float y, float z,
                                       float len, float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(44, 44).addBox(-0.5F, -len, -0.5F, 1.0F, len, 1.0F),
                PartPose.offsetAndRotation(x, y, z, rx, ry, rz));
    }

    /** sx = +1 for one side, -1 for the other. Mule deer antlers fork, then fork again. */
    private static void antler(PartDefinition head, String side, float sx) {
        PartDefinition beam = tine(head, side + "_beam", sx * 1.7F, -2.4F, -0.5F, 7.0F, -0.7F, 0.0F, sx * 0.45F);
        PartDefinition a = tine(beam, "fork_a", 0, -6.5F, 0, 5.5F, -0.45F, 0.0F, sx * 0.45F);
        PartDefinition b = tine(beam, "fork_b", 0, -6.5F, 0, 5.0F, 0.55F, 0.0F, sx * -0.15F);
        tine(a, "tine_1", 0, -5.0F, 0, 3.5F, -0.2F, 0.0F, sx * 0.5F);
        tine(a, "tine_2", 0, -5.0F, 0, 3.0F, 0.3F, 0.0F, sx * -0.4F);
        tine(b, "tine_1", 0, -4.5F, 0, 3.5F, 0.3F, 0.0F, sx * 0.35F);
        tine(b, "tine_2", 0, -4.5F, 0, 3.0F, -0.3F, 0.0F, sx * -0.4F);
        tine(beam, "brow", 0, -2.5F, 0, 3.0F, 0.95F, 0.0F, sx * -0.3F);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -8.0F, 7.0F, 7.0F, 16.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 24).addBox(-2.0F, -NECK_LEN, -2.0F, 4.0F, NECK_LEN, 4.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, -7.0F, 0.6F, 0.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(16, 24).addBox(-2.5F, -2.5F, -6.0F, 5.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F - NECK_LEN * Mth.cos(0.6F), -7.0F - NECK_LEN * Mth.sin(0.6F), 0.5F, 0.0F, 0.0F));

        head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(40, 24).addBox(-1.5F, 0.0F, -9.0F, 3.0F, 3.0F, 3.0F),
                PartPose.ZERO);

        // big mule-deer ears
        head.addOrReplaceChild("ear_l",
                CubeListBuilder.create().texOffs(0, 38).addBox(0.0F, -6.0F, -1.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, -1.5F, 0.0F, 0.0F, 0.0F, 1.0F));
        head.addOrReplaceChild("ear_r",
                CubeListBuilder.create().texOffs(0, 38).addBox(-1.0F, -6.0F, -1.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, -1.5F, 0.0F, 0.0F, 0.0F, -1.0F));

        antler(head, "l", 1.0F);
        antler(head, "r", -1.0F);

        CubeListBuilder leg = CubeListBuilder.create().texOffs(8, 38).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F);
        root.addOrReplaceChild("leg_fl", leg, PartPose.offset(2.0F, 14.0F, -6.5F));
        root.addOrReplaceChild("leg_fr", leg, PartPose.offset(-2.0F, 14.0F, -6.5F));
        root.addOrReplaceChild("leg_bl", leg, PartPose.offset(2.0F, 14.0F, 6.5F));
        root.addOrReplaceChild("leg_br", leg, PartPose.offset(-2.0F, 14.0F, 6.5F));

        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(16, 38).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.5F, 8.0F, 0.35F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MuleDeerEntity e, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // neck + head (grazing lowers both)
        float p = Math.max(e.getEatProgress(), e.isFighting() ? 0.55F : 0.0F); // head down, antlers forward when fighting
        float neckX = Mth.lerp(p, 0.6F, 1.9F);
        neck.xRot = neckX;
        head.y = 9.0F - NECK_LEN * Mth.cos(neckX);
        head.z = -7.0F - NECK_LEN * Mth.sin(neckX);
        head.xRot = Mth.lerp(p, 0.5F + headPitch * DEG, 1.5F);
        head.yRot = netHeadYaw * DEG * (1.0F - p);

        // legs
        if (e.isStotting()) {
            legFL.xRot = legFR.xRot = -0.6F;
            legBL.xRot = legBR.xRot = 0.6F;
        } else {
            float swing = Mth.cos(limbSwing * 0.6662F) * 1.3F * limbSwingAmount;
            legFL.xRot = swing;
            legBR.xRot = swing;
            legFR.xRot = -swing;
            legBL.xRot = -swing;
        }
        tail.xRot = 0.35F + Mth.cos(ageInTicks * 0.1F) * 0.03F;

        // antlers: bucks only, number of tines comes from genetics
        boolean show = e.isBuck() && !e.isBaby();
        int tier = e.getAntlerTier();
        for (ModelPart part : beams) part.visible = show;
        for (ModelPart part : tier1) part.visible = tier >= 1;
        for (ModelPart part : tier2) part.visible = tier >= 2;
        for (ModelPart part : tier3) part.visible = tier >= 3;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(ps, vc, light, overlay, r, g, b, a);
    }
}
