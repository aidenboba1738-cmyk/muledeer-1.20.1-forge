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

    private static final float NECK_LEN = 11.0F;   // two stacked neck segments: 5 + 6
    private static final float NECK_REST = 0.65F;
    private static final float SHIN_REST = -0.35F; // hind leg hock bend
    private static final float DEG = (float) Math.PI / 180.0F;

    private final ModelPart root, neck, head, tail, legFL, legFR, legBL, legBR;
    private final ModelPart lowFL, lowFR, shinBL, shinBR;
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
        this.lowFL = legFL.getChild("lower");
        this.lowFR = legFR.getChild("lower");
        this.shinBL = legBL.getChild("shin");
        this.shinBR = legBR.getChild("shin");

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
                                       float len, float thick, float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(100, 4)
                        .addBox(-thick / 2.0F, -len, -thick / 2.0F, thick, len, thick),
                PartPose.offsetAndRotation(x, y, z, rx, ry, rz));
    }

    /** sx = +1 / -1 for the two sides. Beams sweep up and back, then fork, and each fork forks again. */
    private static void antler(PartDefinition head, String side, float sx) {
        PartDefinition beam = tine(head, side + "_beam", sx * 1.2F, -2.0F, 0.6F, 6.5F, 1.4F, -0.55F, 0.0F, sx * 0.4F);
        PartDefinition a = tine(beam, "fork_a", 0, -6.2F, 0, 5.5F, 1.1F, -0.35F, 0.0F, sx * 0.45F);
        PartDefinition b = tine(beam, "fork_b", 0, -6.2F, 0, 5.0F, 1.1F, 0.7F, 0.0F, sx * -0.1F);
        tine(a, "tine_1", 0, -4.8F, 0, 3.5F, 0.9F, -0.2F, 0.0F, sx * 0.5F);
        tine(a, "tine_2", 0, -4.8F, 0, 3.0F, 0.9F, 0.3F, 0.0F, sx * -0.4F);
        tine(b, "tine_1", 0, -4.3F, 0, 3.5F, 0.9F, 0.3F, 0.0F, sx * 0.35F);
        tine(b, "tine_2", 0, -4.3F, 0, 3.0F, 0.9F, -0.3F, 0.0F, sx * -0.4F);
        tine(beam, "brow", 0, -2.2F, 0, 3.0F, 0.9F, 1.0F, 0.0F, sx * -0.3F);
    }

    private static void foreLeg(PartDefinition root, String name, float x) {
        PartDefinition leg = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(50, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(x, 12.0F, -6.0F));
        leg.addOrReplaceChild("lower",
                CubeListBuilder.create().texOffs(62, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
    }

    private static void hindLeg(PartDefinition root, String name, float x) {
        PartDefinition leg = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(70, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(x, 12.0F, 6.0F));
        leg.addOrReplaceChild("shin",
                CubeListBuilder.create().texOffs(62, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.3F, 0.3F, SHIN_REST, 0.0F, 0.0F));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // deep chest + slimmer hindquarters
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -4.0F, -8.0F, 7.0F, 8.0F, 9.0F)
                        .texOffs(32, 0).addBox(-3.0F, -4.0F, 1.0F, 6.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        // two-piece tapering neck
        PartDefinition neck = root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(60, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, -6.5F, NECK_REST, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_top",
                CubeListBuilder.create().texOffs(80, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(0.0F, -5.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 18).addBox(-2.0F, -2.0F, -4.5F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F - NECK_LEN * Mth.cos(NECK_REST),
                        -6.5F - NECK_LEN * Mth.sin(NECK_REST), 0.45F, 0.0F, 0.0F));

        head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(20, 18).addBox(-1.5F, -0.5F, -8.5F, 3.0F, 3.0F, 4.0F),
                PartPose.ZERO);

        // big, outward-angled mule deer ears
        head.addOrReplaceChild("ear_l",
                CubeListBuilder.create().texOffs(34, 18).addBox(0.0F, -5.0F, -1.5F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(1.6F, -1.2F, 0.8F, 0.0F, 0.0F, 0.65F));
        head.addOrReplaceChild("ear_r",
                CubeListBuilder.create().texOffs(34, 18).addBox(-1.0F, -5.0F, -1.5F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-1.6F, -1.2F, 0.8F, 0.0F, 0.0F, -0.65F));

        antler(head, "l", 1.0F);
        antler(head, "r", -1.0F);

        foreLeg(root, "leg_fl", 2.2F);
        foreLeg(root, "leg_fr", -2.2F);
        hindLeg(root, "leg_bl", 2.0F);
        hindLeg(root, "leg_br", -2.0F);

        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(82, 18).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 9.0F, 0.3F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MuleDeerEntity e, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // neck + head: grazing lowers both, fighting drops the head with antlers forward
        float p = Math.max(e.getEatProgress(), e.isFighting() ? 0.55F : 0.0F);
        float neckX = Mth.lerp(p, NECK_REST, 1.9F);
        neck.xRot = neckX;
        head.y = 9.0F - NECK_LEN * Mth.cos(neckX);
        head.z = -6.5F - NECK_LEN * Mth.sin(neckX);
        head.xRot = Mth.lerp(p, 0.45F + headPitch * DEG, 1.5F);
        head.yRot = netHeadYaw * DEG * (1.0F - p);

        // legs
        if (e.isStotting()) {
            legFL.xRot = legFR.xRot = -0.6F;
            legBL.xRot = legBR.xRot = 0.6F;
            lowFL.xRot = lowFR.xRot = 0.9F;
            shinBL.xRot = shinBR.xRot = SHIN_REST + 0.2F;
        } else {
            float swing = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
            legFL.xRot = swing;
            legBR.xRot = swing;
            legFR.xRot = -swing;
            legBL.xRot = -swing;
            lowFL.xRot = Math.max(0.0F, -swing) * 0.8F;
            lowFR.xRot = Math.max(0.0F, swing) * 0.8F;
            shinBL.xRot = SHIN_REST + Math.max(0.0F, swing) * 0.9F;
            shinBR.xRot = SHIN_REST + Math.max(0.0F, -swing) * 0.9F;
        }
        tail.xRot = 0.3F + Mth.cos(ageInTicks * 0.1F) * 0.03F;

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
