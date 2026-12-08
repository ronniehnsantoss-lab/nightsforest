package com.seuusuario.nightsforest.entity.ai;

import com.seuusuario.nightsforest.entity.CatAllyEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Salto rapido do Gato sobre o alvo (3 a 8 blocos). Causa dano e deixa o alvo lento por 2 s. */
public class PounceGoal extends Goal {
    private final CatAllyEntity cat;
    private int airTicks;
    private boolean hit;

    public PounceGoal(CatAllyEntity cat) {
        this.cat = cat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = cat.getTarget();
        if (target == null || !target.isAlive() || cat.isOrderedToSit() || !cat.onGround()
                || cat.getPounceCooldown() > 0) {
            return false;
        }
        double dist = cat.distanceToSqr(target);
        return dist >= 9.0D && dist <= 64.0D && cat.hasLineOfSight(target)
                && cat.getRandom().nextInt(reducedTickDelay(3)) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return cat.isAlive() && airTicks < 30 && (airTicks < 4 || !cat.onGround());
    }

    @Override
    public void start() {
        LivingEntity target = cat.getTarget();
        airTicks = 0;
        hit = false;
        cat.getNavigation().stop();
        cat.setPouncing(true);
        cat.setPounceCooldown(50);
        if (target != null) {
            Vec3 dir = new Vec3(target.getX() - cat.getX(), 0.0D, target.getZ() - cat.getZ());
            if (dir.lengthSqr() > 1.0E-6D) {
                dir = dir.normalize();
                cat.setDeltaMovement(dir.x * 0.9D, 0.45D, dir.z * 0.9D);
            }
        }
        cat.playSound(SoundEvents.CAT_HISS, 1.0F, 1.2F);
    }

    @Override
    public void tick() {
        airTicks++;
        LivingEntity target = cat.getTarget();
        if (!hit && target != null && cat.getBoundingBox().inflate(0.35D).intersects(target.getBoundingBox())) {
            hit = true;
            if (cat.doHurtTarget(target)) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            }
        }
    }

    @Override
    public void stop() {
        cat.setPouncing(false);
    }
}
