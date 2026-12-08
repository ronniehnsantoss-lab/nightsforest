package com.seuusuario.nightsforest.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A Coruja: voa (mesma base da Parrot), avisa o dono com um som quando inimigos se aproximam,
 * marca os inimigos com Brilho e ataca Cultistas a noite.
 */
public class OwlEntity extends AbstractForestAlly implements FlyingAnimal {
    private static final double ALERT_RANGE = 24.0D;
    private static final int ALERT_COOLDOWN_TICKS = 200;

    private int alertCooldown;

    public OwlEntity(EntityType<? extends OwlEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FLYING_SPEED, 0.6D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected Ingredient getTameIngredient() {
        return Ingredient.of(Items.CHICKEN, Items.COOKED_CHICKEN, Items.RABBIT, Items.COOKED_RABBIT,
                Items.PORKCHOP, Items.COOKED_PORKCHOP, Items.BEEF, Items.COOKED_BEEF);
    }

    @Override
    protected double getWildMaxHealth() {
        return 10.0D;
    }

    @Override
    protected double getTamedMaxHealth() {
        return 20.0D;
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
        // sem dano de queda
    }

    // ------------------------------------------------------------------ IA
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0D, 5.0F, 1.0F, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        registerAllyTargetGoals();
    }

    /** A coruja so persegue Cultistas, e apenas a noite. */
    @Override
    protected boolean isThreat(LivingEntity candidate) {
        return isTame() && !isOrderedToSit() && candidate instanceof CultistEntity && !this.level().isDay();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        // plana em vez de despencar (igual ao Parrot)
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround() && motion.y < 0.0D) {
            this.setDeltaMovement(motion.multiply(1.0D, 0.6D, 1.0D));
        }

        if (!this.level().isClientSide && isTame() && this.tickCount % 20 == 0) {
            scanForEnemies();
        }
    }

    /** Avisa o dono com um som + mensagem e marca os inimigos com Brilho. */
    private void scanForEnemies() {
        if (alertCooldown > 0) {
            alertCooldown -= 20;
        }
        LivingEntity owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            return;
        }
        List<Mob> enemies = this.level().getEntitiesOfClass(Mob.class,
                owner.getBoundingBox().inflate(ALERT_RANGE),
                mob -> mob instanceof Enemy && mob.isAlive());
        if (enemies.isEmpty()) {
            return;
        }
        for (Mob enemy : enemies) {
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
        }
        if (alertCooldown <= 0) {
            alertCooldown = ALERT_COOLDOWN_TICKS;
            this.level().playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.PARROT_IMITATE_PILLAGER, SoundSource.NEUTRAL, 1.2F, 0.7F);
            if (owner instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.nightsforest.owl_alert", enemies.size()), true);
            }
        }
    }

    // ------------------------------------------------------------------ sons
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }
}
