package gr1mly4memes.battletowers.world;

import gr1mly4memes.battletowers.BattleTowers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class BattleTowerDestructionTask implements Runnable {

    private static final int INITIAL_DELAY = 20 * 15;
    private static final int PER_FLOOR_DELAY = 20 * 5;
    private static final int MAX_FLOORS = 5;

    private final ServerLevel world;
    private final BlockPos startPos;
    private final boolean underground;

    private int tickCounter = 0;
    private int floorCounter = 0;

    public BattleTowerDestructionTask(ServerLevel world, BlockPos startPos, boolean underground) {
        this.startPos = startPos;
        this.world = world;
        this.underground = underground;

        world.playSound(null, startPos, BattleTowers.SOUND_TOWER_BREAK_START, SoundSource.HOSTILE, 4f, 1f);
    }

    @Override
    public void run() {
        int centerX = startPos.getX();
        int centerZ = startPos.getZ();
        tickCounter++;

        if (tickCounter % (INITIAL_DELAY + floorCounter * PER_FLOOR_DELAY) == 0) {
            if (!world.isClientSide()) {
                explodeCircular(centerX, centerZ, 4, 8);
                if (!underground) removeFlyingBlocks();
            }

            floorCounter++;
        }

        if (tickCounter % (INITIAL_DELAY + floorCounter * PER_FLOOR_DELAY + 10) == 0) {
            world.playSound(null, centerX, getAdjustedY(), centerZ, BattleTowers.SOUND_TOWER_CRUMBLE, SoundSource.HOSTILE, 4f, 1f);
        }
    }

    private void explodeCircular(int centerX, int centerZ, int towerRadius, int explosionCount) {
        float angleIncrement = 360f / explosionCount;

        for (int i = 0; i < explosionCount; i++) {
            float angle = angleIncrement * i;
            int x = (int) (towerRadius * Math.cos(angle));
            int z = (int) (towerRadius * Math.sin(angle));

            world.explode(null, centerX + x, getAdjustedY() - 2, centerZ + z, 4f, Level.ExplosionInteraction.MOB);
        }
    }

    private void removeFlyingBlocks() {
        int yOffset = -floorCounter * 7;

        for (int x = -8; x < 8; x++) {
            for (int z = -8; z < 8; z++) {
                for (int y = 1; y < 9; y++) {
                    BlockPos pos = startPos.offset(x, yOffset + y, z);

                    if (!world.isEmptyBlock(pos)) {
                        world.removeBlock(pos, false);
                    }
                }
            }
        }
    }

    private int getAdjustedY() {
        return underground ? startPos.getY() + floorCounter * 7 : startPos.getY() - floorCounter * 7;
    }

    public boolean isInWorld(ServerLevel world) {
        return this.world.dimension() == world.dimension();
    }

    public boolean isFinished() {
        return tickCounter > INITIAL_DELAY + MAX_FLOORS * PER_FLOOR_DELAY;
    }
}
