package com.example.muledeer.entity;

import com.example.muledeer.ModEntities;
import com.example.muledeer.ModItems;
import com.example.muledeer.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class MuleDeerEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_BUCK =
            SynchedEntityData.defineId(MuleDeerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ANTLERS =
            SynchedEntityData.defineId(MuleDeerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COAT =
            SynchedEntityData.defineId(MuleDeerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_STOTTING =
            SynchedEntityData.defineId(MuleDeerEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int MAX_ANTLER_TIER = 3;
    public static final int COAT_COUNT = 3;

    private static final EntityDataAccessor<Boolean> DATA_FIGHTING =
            SynchedEntityData.defineId(MuleDeerEntity.class, EntityDataSerializers.BOOLEAN);

    // rut fight state (server side)
    private MuleDeerEntity rival;
    private boolean rutInitiator;
    private int rutPhase;      // 0 approach, 1 posture, 2 clash
    private int clashes;
    private int rutTimer;
    private int rutCooldown = 200;
    private int fleeTicks;
    private MuleDeerEntity fleeFrom;
    private boolean wasFleeing;
    private int snortCooldown;

    private int eatTick;
    private int stotCooldown;
    private boolean fleeing;

    public MuleDeerEntity(EntityType<? extends MuleDeerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0D));
        this.goalSelector.addGoal(2, new SubmitGoal(this));
        this.goalSelector.addGoal(3, new FleePlayerGoal(this));
        this.goalSelector.addGoal(4, new RutFightGoal(this));
        this.goalSelector.addGoal(5, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new TemptGoal(this, 1.1D, Ingredient.of(Items.WHEAT, Items.SWEET_BERRIES), false));
        this.goalSelector.addGoal(7, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(8, new FollowHerdGoal(this));
        this.goalSelector.addGoal(9, new EatBlockGoal(this));
        this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));
    }

    // ---------- data / genetics ----------

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BUCK, false);
        this.entityData.define(DATA_ANTLERS, 0);
        this.entityData.define(DATA_COAT, 0);
        this.entityData.define(DATA_STOTTING, false);
        this.entityData.define(DATA_FIGHTING, false);
    }

    public boolean isBuck() { return this.entityData.get(DATA_BUCK); }
    public void setBuck(boolean buck) { this.entityData.set(DATA_BUCK, buck); }

    /** 0 = simple fork, 1 = 3x3, 2 = 4x4, 3 = 4x4 with brow tines. */
    public int getAntlerTier() { return this.entityData.get(DATA_ANTLERS); }
    public void setAntlerTier(int tier) { this.entityData.set(DATA_ANTLERS, Mth.clamp(tier, 0, MAX_ANTLER_TIER)); }

    public int getCoat() { return this.entityData.get(DATA_COAT); }
    public void setCoat(int coat) { this.entityData.set(DATA_COAT, Mth.clamp(coat, 0, COAT_COUNT - 1)); }

    public boolean isFighting() { return this.entityData.get(DATA_FIGHTING); }
    private void setFighting(boolean f) { this.entityData.set(DATA_FIGHTING, f); }

    public boolean isStotting() { return this.entityData.get(DATA_STOTTING); }

    /** 0..1, how far the head is lowered while grazing (client side). */
    public float getEatProgress() {
        float t = this.eatTick;
        if (t <= 0) return 0.0F;
        if (t > 34) return (40.0F - t) / 6.0F;
        if (t < 6) return t / 6.0F;
        return 1.0F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Buck", this.isBuck());
        tag.putInt("AntlerTier", this.getAntlerTier());
        tag.putInt("Coat", this.getCoat());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setBuck(tag.getBoolean("Buck"));
        this.setAntlerTier(tag.getInt("AntlerTier"));
        this.setCoat(tag.getInt("Coat"));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        RandomSource r = level.getRandom();
        this.setBuck(r.nextFloat() < 0.4F);
        int roll = r.nextInt(100);
        this.setAntlerTier(roll < 20 ? 0 : roll < 55 ? 1 : roll < 85 ? 2 : 3);
        this.setCoat(r.nextInt(COAT_COUNT));
        if (data == null) {
            data = new AgeableMobGroupData(0.15F);
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        MuleDeerEntity baby = ModEntities.MULE_DEER.get().create(level);
        if (baby == null) return null;
        MuleDeerEntity parent = other instanceof MuleDeerEntity d ? d : this;
        RandomSource r = this.getRandom();

        baby.setBuck(r.nextBoolean());
        int tier = r.nextBoolean() ? this.getAntlerTier() : parent.getAntlerTier();
        if (r.nextInt(5) == 0) tier += r.nextBoolean() ? 1 : -1; // mutation
        baby.setAntlerTier(tier);
        baby.setCoat(r.nextBoolean() ? this.getCoat() : parent.getCoat());
        return baby;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT) || stack.is(Items.SWEET_BERRIES);
    }

    // ---------- behaviour ----------

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.eatTick > 0) this.eatTick--;
            return;
        }

        if (this.tickCount % 4 == 0) {
            this.fleeing = this.goalSelector.getRunningGoals()
                    .anyMatch(g -> g.getGoal() instanceof PanicGoal || g.getGoal() instanceof FleePlayerGoal
                            || g.getGoal() instanceof SubmitGoal);
            if (this.fleeing && !this.wasFleeing && this.snortCooldown <= 0 && !this.isBaby()) {
                this.playSound(ModSounds.SNORT.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
                this.snortCooldown = 100;
            }
            this.wasFleeing = this.fleeing;
        }
        if (this.stotCooldown > 0) this.stotCooldown--;
        if (this.snortCooldown > 0) this.snortCooldown--;
        if (this.rutCooldown > 0) this.rutCooldown--;
        if (this.fleeTicks > 0) this.fleeTicks--;
        if (this.rival != null) {
            if (!this.rival.isAlive() || this.rival.isRemoved() || this.rival.rival != this || ++this.rutTimer > 900) {
                this.abortRut();
            }
        } else {
            this.rutTimer = 0;
            if (this.isFighting()) this.setFighting(false);
            if (this.tickCount % 200 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(1.0F);
        }

        // Stotting / pronking: bounding on all four legs while fleeing.
        if (this.fleeing && this.onGround() && this.stotCooldown <= 0
                && this.getDeltaMovement().horizontalDistanceSqr() > 0.004D) {
            Vec3 m = this.getDeltaMovement();
            this.setDeltaMovement(m.x * 1.15D, this.isBaby() ? 0.4D : 0.5D, m.z * 1.15D);
            this.hasImpulse = true;
            this.stotCooldown = 12;
            this.playSound(SoundEvents.RABBIT_JUMP, 0.5F, 0.7F);
        }
        this.entityData.set(DATA_STOTTING, this.fleeing && !this.onGround());
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 10) {
            this.eatTick = 40; // sent by EatBlockGoal
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.isBuck() && !this.isBaby()) {
            this.spawnAtLocation(new ItemStack(ModItems.ANTLER.get(), 2));
        }
    }

    // ---------- sounds ----------

    @Override protected SoundEvent getAmbientSound() { return this.isBaby() ? ModSounds.FAWN.get() : ModSounds.AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return ModSounds.HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.DEATH.get(); }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15F, 1.0F);
    }

    // ---------- goals ----------

    /** Runs away from players, but sneaking players can get fairly close and food-holders are trusted. */
    static class FleePlayerGoal extends AvoidEntityGoal<Player> {
        FleePlayerGoal(MuleDeerEntity deer) {
            super(deer, Player.class, 14.0F, 1.2D, 1.7D, e -> spooks(deer, e));
        }

        private static boolean spooks(MuleDeerEntity deer, LivingEntity e) {
            if (!(e instanceof Player p) || p.isCreative() || p.isSpectator()) return false;
            if (deer.isFood(p.getMainHandItem()) || deer.isFood(p.getOffhandItem())) return false;
            if (p.isCrouching()) return p.distanceToSqr(deer) < 36.0D;
            return true;
        }
    }

    /** Drifts back toward the nearest other deer so groups stay together. */
    static class FollowHerdGoal extends Goal {
        private final MuleDeerEntity deer;
        private MuleDeerEntity target;
        private int recalc;

        FollowHerdGoal(MuleDeerEntity deer) {
            this.deer = deer;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (deer.isBaby() || deer.getRandom().nextInt(20) != 0) return false;
            List<MuleDeerEntity> others = deer.level().getEntitiesOfClass(MuleDeerEntity.class,
                    deer.getBoundingBox().inflate(24.0D, 8.0D, 24.0D), d -> d != deer && d.isAlive());
            MuleDeerEntity nearest = others.stream()
                    .min(Comparator.comparingDouble(deer::distanceToSqr)).orElse(null);
            if (nearest == null || deer.distanceToSqr(nearest) < 36.0D) return false;
            this.target = nearest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && deer.distanceToSqr(target) > 16.0D;
        }

        @Override
        public void start() { recalc = 0; }

        @Override
        public void stop() { target = null; deer.getNavigation().stop(); }

        @Override
        public void tick() {
            if (--recalc <= 0) {
                recalc = this.adjustedTickDelay(10);
                deer.getNavigation().moveTo(target, 1.0D);
            }
        }
    }

    // ---------- rut fight helpers ----------

    private void clearRut() {
        this.rival = null;
        this.rutPhase = 0;
        this.clashes = 0;
        this.rutTimer = 0;
        this.setFighting(false);
    }

    private void abortRut() {
        MuleDeerEntity r = this.rival;
        this.clearRut();
        this.rutCooldown = 600;
        if (r != null && r.rival == this) {
            r.clearRut();
            r.rutCooldown = 600;
        }
    }

    private void endRut(MuleDeerEntity winner, MuleDeerEntity loser) {
        winner.clearRut();
        loser.clearRut();
        winner.rutCooldown = 2400;
        loser.rutCooldown = 3600;
        loser.fleeTicks = 160;
        loser.fleeFrom = winner;
        winner.playSound(ModSounds.RUT_CALL.get(), 1.3F, 1.0F);
    }

    /** Lowers health without marking an attacker, so the bucks don't panic mid-fight. Never kills. */
    private static void rutHurt(MuleDeerEntity e, float amount) {
        e.setHealth(Math.max(2.0F, e.getHealth() - amount));
        e.level().broadcastEntityEvent(e, (byte) 2);
    }

    private static float strength(MuleDeerEntity e) {
        return e.getAntlerTier() + 3.0F * e.getHealth() / e.getMaxHealth() + e.getRandom().nextFloat() * 2.0F;
    }

    private void resolveClash(MuleDeerEntity r) {
        this.level().playSound(null, this.blockPosition(), ModSounds.ANTLER_CLASH.get(), SoundSource.NEUTRAL,
                1.3F, 0.9F + this.random.nextFloat() * 0.2F);
        boolean iWin = strength(this) >= strength(r);
        rutHurt(r, iWin ? 2.0F : 1.0F);
        rutHurt(this, iWin ? 1.0F : 2.0F);
        this.knockback(0.7D, r.getX() - this.getX(), r.getZ() - this.getZ());
        r.knockback(0.7D, this.getX() - r.getX(), this.getZ() - r.getZ());
        this.clashes++;

        boolean someoneBeaten = this.getHealth() <= this.getMaxHealth() * 0.45F || r.getHealth() <= r.getMaxHealth() * 0.45F;
        if (this.clashes >= 3 + this.random.nextInt(3) || someoneBeaten) {
            float mine = this.getHealth() + this.getAntlerTier() * 2.0F;
            float theirs = r.getHealth() + r.getAntlerTier() * 2.0F;
            if (mine >= theirs) this.endRut(this, r); else this.endRut(r, this);
        }
    }

    /** The beaten buck runs from the winner for a few seconds. */
    static class SubmitGoal extends Goal {
        private final MuleDeerEntity deer;

        SubmitGoal(MuleDeerEntity deer) {
            this.deer = deer;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return deer.fleeTicks > 0 && deer.fleeFrom != null && deer.fleeFrom.isAlive();
        }

        @Override
        public boolean canContinueToUse() { return canUse(); }

        @Override
        public void tick() {
            if (deer.getNavigation().isDone()) {
                Vec3 p = DefaultRandomPos.getPosAway(deer, 16, 7, deer.fleeFrom.position());
                if (p != null) deer.getNavigation().moveTo(p.x, p.y, p.z, 1.5D);
            }
        }

        @Override
        public void stop() { deer.fleeFrom = null; deer.fleeTicks = 0; }
    }

    /** Two adult bucks square off: approach, posture side by side, then lock antlers in a few clashes. */
    static class RutFightGoal extends Goal {
        private final MuleDeerEntity deer;
        private int postureTicks;
        private int clashDelay;

        RutFightGoal(MuleDeerEntity deer) {
            this.deer = deer;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (deer.isBaby() || deer.getLastHurtByMob() != null) return false;
            if (deer.rival != null) return deer.rival.isAlive() && deer.rival.rival == deer;
            if (!deer.isBuck() || deer.rutCooldown > 0 || deer.fleeTicks > 0 || deer.getRandom().nextInt(150) != 0) return false;

            List<MuleDeerEntity> bucks = deer.level().getEntitiesOfClass(MuleDeerEntity.class,
                    deer.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                    d -> d != deer && d.isAlive() && d.isBuck() && !d.isBaby()
                            && d.rival == null && d.rutCooldown <= 0 && d.fleeTicks <= 0);
            MuleDeerEntity nearest = bucks.stream().min(Comparator.comparingDouble(deer::distanceToSqr)).orElse(null);
            if (nearest == null) return false;

            deer.rival = nearest;
            nearest.rival = deer;
            deer.rutInitiator = true;
            nearest.rutInitiator = false;
            deer.rutPhase = 0;
            deer.clashes = 0;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return deer.rival != null && deer.rival.isAlive() && deer.rival.rival == deer
                    && deer.fleeTicks <= 0 && deer.getLastHurtByMob() == null;
        }

        @Override
        public void start() { postureTicks = 50; clashDelay = 0; }

        @Override
        public void stop() {
            deer.setFighting(false);
            deer.getNavigation().stop();
            if (deer.rival != null) deer.abortRut(); // interrupted (e.g. a player scared them)
        }

        @Override
        public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            MuleDeerEntity r = deer.rival;
            if (r == null) return;
            deer.getLookControl().setLookAt(r, 30.0F, 30.0F);
            double d = deer.distanceTo(r);

            if (deer.rutInitiator) {
                if (deer.rutPhase == 0 && d < 5.0D) {
                    deer.rutPhase = 1;
                    postureTicks = 50;
                    deer.playSound(ModSounds.RUT_CALL.get(), 1.2F, 1.0F);
                } else if (deer.rutPhase == 1 && --postureTicks <= 0) {
                    deer.rutPhase = 2;
                }
                if (clashDelay > 0) clashDelay--;
                if (deer.rutPhase == 2 && d < 2.6D && clashDelay <= 0) {
                    deer.resolveClash(r);
                    clashDelay = 25;
                    if (deer.rival == null) return; // fight just ended
                }
            }

            int phase = deer.rutInitiator ? deer.rutPhase : r.rutPhase;
            deer.setFighting(phase >= 2);
            if (deer.tickCount % 5 != 0) return;
            switch (phase) {
                case 0 -> deer.getNavigation().moveTo(r, 1.0D);
                case 1 -> {
                    if (d > 3.5D) deer.getNavigation().moveTo(r, 0.6D); else deer.getNavigation().stop();
                }
                default -> deer.getNavigation().moveTo(r, 1.4D);
            }
        }
    }
}
