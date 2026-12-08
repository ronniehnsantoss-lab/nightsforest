package com.seuusuario.nightsforest.entity.ai;

import com.seuusuario.nightsforest.block.entity.ForestCampfireBlockEntity;
import com.seuusuario.nightsforest.data.NightsData;
import com.seuusuario.nightsforest.entity.CultistEntity;
import com.seuusuario.nightsforest.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Sem alvo vivo, o Cultista marcha ate a fogueira e drena o combustivel dela. */
public class RaidCampfireGoal extends Goal {
    private static final double REACH_SQR = 2.5D * 2.5D;

    private final CultistEntity mob;
    private final double speed;
    private BlockPos target;
    private int drainTimer;

    public RaidCampfireGoal(CultistEntity mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.getTarget() != null || !(mob.level() instanceof ServerLevel level)) return false;
        if (mob.getRandom().nextInt(reducedTickDelay(10)) != 0) return false;
        target = NightsData.get(level).findNearestCampfire(level, mob.blockPosition(), 64.0D, false);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null
                && mob.getTarget() == null
                && mob.level().getBlockState(target).is(ModBlocks.FOREST_CAMPFIRE.get());
    }

    @Override
    public void start() {
        drainTimer = 0;
        moveToTarget();
    }

    @Override
    public void tick() {
        Vec3 center = Vec3.atCenterOf(target);
        if (mob.distanceToSqr(center) > REACH_SQR) {
            if (mob.getNavigation().isDone() || mob.tickCount % 20 == 0) {
                moveToTarget();
            }
            return;
        }
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(center);
        if (--drainTimer <= 0) {
            drainTimer = 20;
            BlockEntity be = mob.level().getBlockEntity(target);
            if (be instanceof ForestCampfireBlockEntity campfire) {
                campfire.drainFuel(240);
                mob.swing(InteractionHand.MAIN_HAND);
            }
        }
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        target = null;
    }

    private void moveToTarget() {
        mob.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, speed);
    }
}
