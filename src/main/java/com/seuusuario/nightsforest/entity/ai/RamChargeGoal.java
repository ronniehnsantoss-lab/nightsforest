package com.seuusuario.nightsforest.entity.ai;

import com.seuusuario.nightsforest.entity.RamEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Investida do Carneiro: prepara (20 ticks), dispara em linha reta e arremessa quem estiver no caminho. */
public class RamChargeGoal extends Goal {
    private static final int WINDUP_TICKS = 20;
    private static final int MAX_CHARGE_TICKS = 22;
    private static final double CHARGE_SPEED = 0.55D;

    private final RamEntity ram;
    private final List<LivingEntity> alreadyHit = new ArrayList<>();
    private int windup;
    private int chargeTicks;
    private boolean finished;
    private Vec3 direction = Vec3.ZERO;

    public RamChargeGoal(RamEntity ram) {
        this.ram = ram;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = ram.getTarget();
        if (target == null || !target.isAlive() || ram.isOrderedToSit() || !ram.onGround()
                || ram.getChargeCooldown() > 0) {
            return false;
        }
        double dist = ram.distanceToSqr(target);
        return dist >= 16.0D && dist <= 196.0D && ram.hasLineOfSight(target)
                && ram.getRandom().nextInt(reducedTickDelay(5)) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && ram.isAlive() && !ram.isOrderedToSit();
    }

    @Override
    public void start() {
        windup = WINDUP_TICKS;
        chargeTicks = 0;
        finished = false;
        direction = Vec3.ZERO;
        alreadyHit.clear();
        ram.setCharging(true);
        ram.getNavigation().stop();
        ram.playSound(SoundEvents.GOAT_PREPARE_RAM, 1.0F, 1.0F);
    }

    @Override
    public void tick() {
        LivingEntity target = ram.getTarget();

        if (windup > 0) {
            windup--;
            ram.setDeltaMovement(0.0D, ram.getDeltaMovement().y, 0.0D);
            if (target != null) {
                ram.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            if (windup == 0) {
                if (target == null) {
                    finished = true;
                    return;
                }
                Vec3 flat = new Vec3(target.getX() - ram.getX(), 0.0D, target.getZ() - ram.getZ());
                if (flat.lengthSqr() < 1.0E-6D) {
                    finished = true;
                    return;
                }
                direction = flat.normalize();
            }
            return;
        }

        chargeTicks++;
        ram.setDeltaMovement(direction.x * CHARGE_SPEED, ram.getDeltaMovement().y, direction.z * CHARGE_SPEED);
        ram.getLookControl().setLookAt(ram.getX() + direction.x * 4.0D, ram.getEyeY(), ram.getZ() + direction.z * 4.0D);
        hitVictims();

        if (ram.horizontalCollision || chargeTicks >= MAX_CHARGE_TICKS) {
            finished = true;
        }
    }

    private void hitVictims() {
        float damage = (float) ram.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F;
        for (LivingEntity victim : ram.level().getEntitiesOfClass(LivingEntity.class,
                ram.getBoundingBox().inflate(0.6D, 0.2D, 0.6D), this::isValidVictim)) {
            if (alreadyHit.contains(victim)) {
                continue;
            }
            alreadyHit.add(victim);
            if (victim.hurt(ram.damageSources().mobAttack(ram), damage)) {
                // knockback() empurra no sentido oposto ao vetor passado -> passamos o inverso da direcao.
                victim.knockback(2.2D, -direction.x, -direction.z);
                victim.hurtMarked = true;
                ram.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.0F, 1.0F);
            }
        }
    }

    private boolean isValidVictim(LivingEntity entity) {
        if (entity == ram || !entity.isAlive() || !ram.canAttack(entity)) {
            return false;
        }
        if (!ram.wantsToAttack(entity, ram.getOwner())) {
            return false;
        }
        return entity == ram.getTarget() || entity instanceof Enemy;
    }

    @Override
    public void stop() {
        ram.setCharging(false);
        ram.setChargeCooldown(100);
        alreadyHit.clear();
        finished = true;
    }
}
