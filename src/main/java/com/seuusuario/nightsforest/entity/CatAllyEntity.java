package com.seuusuario.nightsforest.entity;

import com.seuusuario.nightsforest.entity.ai.PounceGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * O Gato: guardiao agil da selva. Salta (pounce) sobre inimigos e afasta Creepers (cancela o pavio e os
 * faz fugir) e Cultistas (repele com um chiado).
 */
public class CatAllyEntity extends AbstractForestAlly {
    private static final EntityDataAccessor<Boolean> DATA_POUNCING =
            SynchedEntityData.defineId(CatAllyEntity.class, EntityDataSerializers.BOOLEAN);

    private int pounceCooldown;
    private int hissCooldown;

    public CatAllyEntity(EntityType<? extends CatAllyEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_POUNCING, false);
    }

    public boolean isPouncing() {
        return this.entityData.get(DATA_POUNCING);
    }

    public void setPouncing(boolean pouncing) {
        this.entityData.set(DATA_POUNCING, pouncing);
    }

    public int getPounceCooldown() {
        return pounceCooldown;
    }

    public void setPounceCooldown(int ticks) {
        this.pounceCooldown = ticks;
    }

    @Override
    protected Ingredient getTameIngredient() {
        return Ingredient.of(Items.COD, Items.SALMON, Items.COOKED_COD, Items.COOKED_SALMON,
                Items.CHICKEN, Items.COOKED_CHICKEN, Items.RABBIT, Items.COOKED_RABBIT);
    }

    @Override
    protected double getWildMaxHealth() {
        return 14.0D;
    }

    @Override
    protected double getTamedMaxHealth() {
        return 24.0D;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new PounceGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.4D, true));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2D, 6.0F, 2.0F, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        registerAllyTargetGoals();
    }

    // ------------------------------------------------------------------ afastar creepers / cultistas
    @Override
    public void aiStep() {
        super.aiStep();
        if (pounceCooldown > 0) pounceCooldown--;
        if (hissCooldown > 0) hissCooldown--;

        if (!this.level().isClientSide && this.isTame() && !this.isOrderedToSit() && this.tickCount % 10 == 0) {
            repelThreats();
        }
    }

    private void repelThreats() {
        List<Mob> nearby = this.level().getEntitiesOfClass(Mob.class,
                this.getBoundingBox().inflate(7.0D, 3.0D, 7.0D),
                m -> (m instanceof Creeper || m instanceof CultistEntity) && m.isAlive());

        boolean hissed = false;
        for (Mob mob : nearby) {
            if (mob instanceof Creeper creeper) {
                creeper.setSwellDir(-1);   // cancela o pavio
                creeper.setTarget(null);
                Vec3 away = DefaultRandomPos.getPosAway(creeper, 8, 4, this.position());
                if (away != null) {
                    creeper.getNavigation().moveTo(away.x, away.y, away.z, 1.4D);
                }
            } else if (hissCooldown <= 0 && this.distanceToSqr(mob) < 16.0D) {
                // knockback() empurra no sentido oposto ao vetor passado.
                double dx = mob.getX() - this.getX();
                double dz = mob.getZ() - this.getZ();
                mob.knockback(0.9D, -dx, -dz);
                mob.hurtMarked = true;
                hissed = true;
            }
        }
        if (hissed) {
            hissCooldown = 60;
            this.playSound(SoundEvents.CAT_HISS, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false; // sempre cai de pe
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }
}
