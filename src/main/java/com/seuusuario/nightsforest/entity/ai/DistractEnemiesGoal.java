package com.seuusuario.nightsforest.entity.ai;

import com.seuusuario.nightsforest.entity.BatAllyEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** No escuro, o Morcego esvoaca na cara do inimigo que persegue o jogador e puxa a atencao dele. */
public class DistractEnemiesGoal extends Goal {
    private final BatAllyEntity bat;
    private final double speed;
    @Nullable
    private Mob victim;
    private int repathTimer;

    public DistractEnemiesGoal(BatAllyEntity bat, double speed) {
        this.bat = bat;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!bat.isTame() || bat.isOrderedToSit() || !bat.isInDarkness()) return false;
        LivingEntity owner = bat.getOwner();
        if (owner == null) return false;

        List<Mob> candidates = bat.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(16.0D),
                m -> m instanceof Enemy && m.isAlive() && (m.getTarget() == owner || m.getTarget() instanceof Player));
        if (candidates.isEmpty()) return false;

        candidates.sort(Comparator.comparingDouble((Mob m) -> bat.distanceToSqr(m)));
        victim = candidates.get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return victim != null && victim.isAlive() && bat.isTame() && !bat.isOrderedToSit()
                && bat.isInDarkness() && bat.distanceToSqr(victim) < 24.0D * 24.0D;
    }

    @Override
    public void start() {
        repathTimer = 0;
    }

    @Override
    public void tick() {
        if (victim == null) return;

        if (bat.tickCount % 10 == 0 && victim.getTarget() != bat) {
            victim.setTarget(bat);
        }
        if (--repathTimer <= 0) {
            repathTimer = 15;
            double angle = bat.getRandom().nextDouble() * Math.PI * 2.0D;
            double x = victim.getX() + Math.cos(angle) * 3.0D;
            double z = victim.getZ() + Math.sin(angle) * 3.0D;
            double y = victim.getY() + 3.0D + bat.getRandom().nextDouble();
            bat.getNavigation().moveTo(x, y, z, speed);
        }
    }

    @Override
    public void stop() {
        bat.getNavigation().stop();
        if (victim != null && victim.getTarget() == bat) {
            victim.setTarget(null);
        }
        victim = null;
    }
}
