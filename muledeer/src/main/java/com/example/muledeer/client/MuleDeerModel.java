package com.example.muledeer.client;

import com.example.muledeer.MuleDeerMod;
import com.example.muledeer.entity.MuleDeerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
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

    private static final float NECK_LEN = 11.0F;   // 5 + 6, two stacked segments
    private static final float NECK_REST = 0.5F;
    private static final float NECK_Y = 8.0F;
    private static final float NECK_Z = -6.0F;
    private static final float SHIN_REST = -0.3F;  // hind leg hock bend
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
            ModelPart beam2 = beam.getChild("beam_2");
            ModelPart forkF = beam2.getChild("fork_f");
            ModelPart forkR = beam2.getChild("fork_r");
            beams.add(beam);
            tier1.add(forkR.getChild("g2"));
            tier1.add(forkR.getChild("g3"));
            tier2.add(forkF.getChild("g4"));
            tier3.add(beam.getChild("brow"));
        }
    }

    private static PartDefinition tine(PartDefinition parent, String name, float x, float y, float z,
                                       float len, float thick, float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(100, 36)
                        .addBox(-thick / 2.0F, -len, -thick / 2.0F, thick, len, thick),
                PartPose.offsetAndRotation(x, y, z, rx, ry, rz));
    }

    /**
     * Mule deer rack, modelled on the scoring diagram. sx = +1 / -1 for the two sides.
     *  - main beam leaves the head going up, out and BACK, then curves forward and inward (the lyre / basket shape)
     *  - at the top it splits in two:
     *      front fork (F): sweeps forward, with a tine (G4) rising off it
     *      rear fork: goes up and splits again into G2 (tallest, up and back) and G3 (up, a bit forward)
     *  - small brow tine (G1) low on the beam
     * Angles are relative to the parent; the head is tilted down ~0.4 rad, which is compensated in the first beam.
     */
    private static void antler(PartDefinition head, String side, float sx) {
        PartDefinition beam = tine(head, side + "_beam", sx * 1.8F, -2.5F, 1.0F, 6.0F, 1.9F, -0.9F, 0.0F, sx * 0.8F);
        PartDefinition beam2 = tine(beam, "beam_2", 0, -5.7F, 0, 5.0F, 1.5F, 0.7F, 0.0F, sx * -0.5F);

        // front fork F, sweeping forward and slightly in, with G4 rising from it
        PartDefinition forkF = tine(beam2, "fork_f", 0, -4.7F, 0, 6.0F, 1.2F, 0.8F, 0.0F, sx * -0.4F);
        tine(forkF, "g4", 0, -3.2F, 0, 4.0F, 0.95F, -1.0F, 0.0F, sx * -0.2F);

        // rear fork, splitting into G2 and G3
        PartDefinition forkR = tine(beam2, "fork_r", 0, -4.7F, 0, 3.5F, 1.2F, -0.35F, 0.0F, sx * -0.3F);
        tine(forkR, "g2", 0, -3.2F, 0, 6.0F, 1.0F, -0.2F, 0.0F, sx * -0.1F);
        tine(forkR, "g3", 0, -3.2F, 0, 5.0F, 1.0F, 0.35F, 0.0F, sx * -0.25F);

        // brow tine G1
        tine(beam, "brow", 0, -1.8F, 0, 2.4F, 0.9F, 1.4F, 0.0F, sx * -0.3F);
    }

    private static void foreLeg(PartDefinition root, String name, float x) {
        PartDefinition leg = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(48, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(x, 11.0F, -4.5F));
        leg.addOrReplaceChild("lower",
                CubeListBuilder.create().texOffs(60, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
    }

    private static void hindLeg(PartDefinition root, String name, float x) {
        PartDefinition leg = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(68, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(x, 11.0F, 6.5F));
        leg.addOrReplaceChild("shin",
                CubeListBuilder.create().texOffs(60, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.4F, 0.3F, SHIN_REST, 0.0F, 0.0F));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation soft = new CubeDeformation(0.25F); // slightly puffy so it reads less boxy

        // deep chest, tucked-up waist, rounded haunches
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -4.0F, -7.0F, 7.0F, 9.0F, 7.0F, soft)
                        .texOffs(28, 0).addBox(-3.0F, -3.5F, 0.0F, 6.0F, 7.0F, 4.0F, soft)
                        .texOffs(48, 0).addBox(-3.0F, -4.0F, 4.0F, 6.0F, 8.0F, 5.0F, soft),
                PartPose.offset(0.0F, 10.0F, 0.0F));

        // thick two-piece neck, carried fairly upright
        PartDefinition neck = root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(70, 0).addBox(-3.0F, -5.0F, -2.5F, 6.0F, 5.0F, 5.0F, soft),
                PartPose.offsetAndRotation(0.0F, NECK_Y, NECK_Z, NECK_REST, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_top",
                CubeListBuilder.create().texOffs(92, 0).addBox(-2.5F, -6.0F, -2.0F, 5.0F, 6.0F, 4.0F, soft),
                PartPose.offset(0.0F, -5.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 20).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, NECK_Y - NECK_LEN * Mth.cos(NECK_REST),
                        NECK_Z - NECK_LEN * Mth.sin(NECK_REST), 0.4F, 0.0F, 0.0F));

        head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(24, 20).addBox(-2.0F, -0.5F, -9.0F, 4.0F, 3.0F, 4.0F),
                PartPose.ZERO);

        // big, outward-angled mule deer ears
        head.addOrReplaceChild("ear_l",
                CubeListBuilder.create().texOffs(40, 20).addBox(0.0F, -5.0F, -1.5F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(2.2F, -1.8F, 1.2F, 0.0F, 0.15F, 0.7F));
        head.addOrReplaceChild("ear_r",
                CubeListBuilder.create().texOffs(40, 20).addBox(-1.0F, -5.0F, -1.5F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-2.2F, -1.8F, 1.2F, 0.0F, -0.15F, -0.7F));

        antler(head, "l", 1.0F);
        antler(head, "r", -1.0F);

        foreLeg(root, "leg_fl", 2.3F);
        foreLeg(root, "leg_fr", -2.3F);
        hindLeg(root, "leg_bl", 2.2F);
        hindLeg(root, "leg_br", -2.2F);

        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(80, 20).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 9.2F, 0.35F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MuleDeerEntity e, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // grazing lowers neck and head; fighting drops the head with antlers forward
        float p = Math.max(e.getEatProgress(), e.isFighting() ? 0.55F : 0.0F);
        float neckX = Mth.lerp(p, NECK_REST, 1.9F);
        neck.xRot = neckX;
        head.y = NECK_Y - NECK_LEN * Mth.cos(neckX);
        head.z = NECK_Z - NECK_LEN * Mth.sin(neckX);
        head.xRot = Mth.lerp(p, 0.4F + headPitch * DEG, 1.5F);
        head.yRot = netHeadYaw * DEG * (1.0F - p);

        if (e.isStotting()) {
            legFL.xRot = legFR.xRot = -0.7F;
            legBL.xRot = legBR.xRot = 0.7F;
            lowFL.xRot = lowFR.xRot = 1.0F;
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
        tail.xRot = 0.35F + Mth.cos(ageInTicks * 0.1F) * 0.03F;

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
