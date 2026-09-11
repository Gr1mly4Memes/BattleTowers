package gr1mly4memes.battletowers.world;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.server.level.ServerLevel;

public final class BattleTowerDestructionManager {

    private static final List<BattleTowerDestructionTask> DESTRUCTION_TASKS = new LinkedList<>();

    private BattleTowerDestructionManager() {}

    public static void tick(ServerLevel world) {
        Iterator<BattleTowerDestructionTask> iter = DESTRUCTION_TASKS.iterator();
        while (iter.hasNext()) {
            BattleTowerDestructionTask task = iter.next();
            if (task.isInWorld(world)) {
                task.run();
            }
            if (task.isFinished()) {
                iter.remove();
            }
        }
    }

    public static boolean registerTask(BattleTowerDestructionTask task) {
        return DESTRUCTION_TASKS.add(task);
    }
}
