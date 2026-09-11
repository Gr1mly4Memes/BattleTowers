package gr1mly4memes.battletowers.entity.ai;

import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

public class NotDormantGoalProxy extends Goal {

    private final Goal wrapped;
    private final TowerGolemEntity towerGolem;

    public NotDormantGoalProxy(TowerGolemEntity golem, Goal wrapped) {
        this.towerGolem = golem;
        this.wrapped = wrapped;
    }

    @Override
    public boolean canUse() {
        return !towerGolem.isDormant() && wrapped.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !towerGolem.isDormant() && wrapped.canContinueToUse();
    }

    @Override
    public boolean isInterruptable() {
        return wrapped.isInterruptable();
    }

    @Override
    public EnumSet<Flag> getFlags() {
        return wrapped.getFlags();
    }

    @Override
    public void setFlags(EnumSet<Flag> flags) {
        wrapped.setFlags(flags);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return wrapped.requiresUpdateEveryTick();
    }

    @Override
    public void start() {
        wrapped.start();
    }

    @Override
    public void stop() {
        wrapped.stop();
    }

    @Override
    public void tick() {
        wrapped.tick();
    }

    @Override
    public String toString() {
        return wrapped.toString();
    }

    @Override
    public int hashCode() {
        return wrapped.hashCode();
    }
}
