package com.seuusuario.nightsforest.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import com.seuusuario.nightsforest.entity.ai.DistractEnemiesGoal;

/**
 * O Morcego: companheiro de cavernas.
 * - Concede Visao Noturna temporaria ao dono (ate 16 blocos) e a jogadores a ate 8 blocos.
 * - No escuro, distrai inimigos que perseguem o jogador.
 */
public class BatAllyEntity extends AbstractForestAlly implements FlyingAnimal {
    private static final double OWNER_NV_RANGE_SQR = 16.0D * 16.0D;
    private static final double PLAYER_NV_RANGE = 8.0D;

    public BatAllyEntity(EntityType<? extends BatAllyEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.FLYING_SPEED, 0.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.15D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected Ingredient getTameIngredient() {
        return Ingredient.of(Items.SWEET_BERRIES, Items.GLOW_BERRIES);
    }

    @Override
    protected double getWildMaxHealth() {
        return 8.0D;
    }

    @Override
    protected double getTamedMaxHealth() {
        return 16.0D;
    }

    // ------------------------------------------------------------------ voo
    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    public boolean isInDarkness() {
        return this.level().getMaxLocalRawBrightness(this.blockPosition()) < 8;
    }

    // ------------------------------------------------------------------ IA
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new DistractEnemiesGoal(this, 1.3D));
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0D, 4.0F, 1.5F, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        // O morcego nao ataca: so distrai. Por isso nao chama registerAllyTargetGoals().
    }

    @Override
    public void aiStep() {
        super.aiStep();

        boolean grounded = this.isOrderedToSit() || this.isInSittingPose();
        this.setNoGravity(!grounded);               // paira no ar; pousa quando mandado sentar

        if (!this.level().isClientSide && this.isTame() && this.tickCount % 40 == 0) {
            grantNightVision();
        }
    }

    private void grantNightVision() {
        LivingEntity owner = this.getOwner();
        if (owner != null && owner.isAlive() && this.distanceToSqr(owner) <= OWNER_NV_RANGE_SQR) {
            applyNightVision(owner);
        }
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(PLAYER_NV_RANGE))) {
            applyNightVision(player);
        }
    }

    /** 20 s (acima de 10 s evita o "piscar" da visao noturna). Some sozinha ao se afastar. */
    private static void applyNightVision(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true));
    }

    // ------------------------------------------------------------------ spawn em cavernas
    public static boolean checkSpawnRules(EntityType<BatAllyEntity> type, LevelAccessor level, MobSpawnType reason,
                                          BlockPos pos, RandomSource random) {
        if (pos.getY() >= level.getSeaLevel()) {
            return false;
        }
        return level.getMaxLocalRawBrightness(pos) <= 4 && checkMobSpawnRules(type, level, reason, pos, random);
    }

    /** Morcegos selvagens somem longe do jogador; os domesticados ficam. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isTame();
    }

    // ------------------------------------------------------------------ sons
    @Override
    public int getAmbientSoundInterval() {
        return 90;
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }
}
