package gr1mly4memes.battletowers;

import java.util.List;
import java.util.Set;

import gr1mly4memes.battletowers.entity.TowerGolemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/**
 * Vanilla-only hooks invoked by loader-specific event handlers.
 */
public final class BattleTowerEvents {

    private BattleTowerEvents() {}

    public static void onEntityLoad(Entity entity, ServerLevel world) {
        if (!(entity instanceof Marker)) {
            return;
        }
        Set<String> entityTags = entity.entityTags();
        if (!entityTags.contains("battletowers.summon.default_golem") &&
                !entityTags.contains("battletowers.summon.default_golem_underground")) {
            return;
        }
        TowerGolemEntity battleTowerGolem = new TowerGolemEntity(BattleTowers.BATTLE_TOWER_GOLEM, world);
        battleTowerGolem.setPos(entity.getX(), entity.getY(), entity.getZ());
        battleTowerGolem.setTowerPosition(entity.blockPosition());
        if (entityTags.contains("battletowers.summon.default_golem_underground")) {
            battleTowerGolem.setTowerUnderground(true);
        }
        world.addFreshEntity(battleTowerGolem);
        entity.remove(RemovalReason.DISCARDED);
    }

    public static InteractionResult onUseBlock(Player player, Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (world.isClientSide()) {
            return InteractionResult.PASS;
        }
        if (!state.is(Blocks.CHEST) && !state.is(Blocks.HOPPER)) {
            return InteractionResult.PASS;
        }
        List<TowerGolemEntity> nearbyGolems = world.getEntitiesOfClass(
                TowerGolemEntity.class,
                new AABB(pos).inflate(10),
                golem -> true);
        if (!nearbyGolems.isEmpty()) {
            nearbyGolems.forEach(golem -> {
                golem.wakeUpGolem();
                golem.setTarget(player);
            });
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }
}
