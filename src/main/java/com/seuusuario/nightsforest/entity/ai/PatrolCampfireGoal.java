package com.seuusuario.nightsforest.entity.ai;

import com.seuusuario.nightsforest.data.NightsData;
import com.seuusuario.nightsforest.entity.AbstractForestAlly;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Aliado domesticado patrulha em volta da fogueira quando o dono esta perto do acampamento.
 * Prioridade deve ser MENOR (numero maior) que FollowOwnerGoal: quando o dono se afasta, o aliado o segue.
 */
public class PatrolCampfireGoal extends Goal {
    private final AbstractForestAlly mob;
    private final double speed;
    private final int radius;
    private BlockPos camp;

    public PatrolCampfireGoal(AbstractForestAlly mob, double speed, int radius) {
        this.mob = mob;
        this.speed = speed;
        this.radius = radius;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!(mob.level() instanceof ServerLevel level)) return false;
        if (!mob.isTame() || mob.isOrderedToSit() || mob.isLeashed() || mob.isPassenger()) return false;
        if (mob.getRandom().nextInt(reducedTickDelay(30)) != 0) return false;

        BlockPos found = NightsData.get(level).findNearestCampfire(level, mob.blockPosition(), 32.0D, false);
        if (found == null) return false;

        LivingEntity owner = mob.getOwner();
        if (owner != null && owner.distanceToSqr(Vec3.atCenterOf(found)) > 30.0D * 30.0D) return false;

        this.camp = found;
        return true;
    }

    @Override
    public void start() {
        RandomSource random = mob.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double dist = 3.0D + random.nextDouble() * Math.max(1, radius - 3);
        double x = camp.getX() + 0.5D + Math.cos(angle) * dist;
        double z = camp.getZ() + 0.5D + Math.sin(angle) * dist;
        mob.getNavigation().moveTo(x, camp.getY(), z, speed);
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone() && !mob.isOrderedToSit();
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        camp = null;
    }
}
