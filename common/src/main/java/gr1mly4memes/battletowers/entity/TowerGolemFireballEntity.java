package gr1mly4memes.battletowers.entity;

import gr1mly4memes.battletowers.BattleTowers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class TowerGolemFireballEntity extends AbstractHurtingProjectile implements ItemSupplier {

    private final float explosionPower;

    public TowerGolemFireballEntity(EntityType<TowerGolemFireballEntity> type, Level level) {
        super(type, level);
        this.explosionPower = 1f;
    }

    public TowerGolemFireballEntity(Level level, LivingEntity owner, double velocityX, double velocityY, double velocityZ, float explosionPower) {
        super(BattleTowers.BATTLE_TOWER_GOLEM_FIREBALL, owner, new Vec3(velocityX, velocityY, velocityZ), level);
        this.explosionPower = explosionPower;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);

        if (this.level().isClientSide()) {
            return;
        }

        Entity hitEntity = entityHitResult.getEntity();
        createExplosion(hitEntity.blockPosition());
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);

        if (this.level().isClientSide()) {
            return;
        }

        BlockPos targetPos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
        createExplosion(targetPos);

        if (this.level().isEmptyBlock(targetPos)) {
            this.level().setBlockAndUpdate(targetPos, BaseFireBlock.getState(this.level(), targetPos));
        }
    }

    private void createExplosion(BlockPos pos) {
        Entity thrower = this.getOwner();

        if (this.level() instanceof ServerLevel serverLevel) {
            if (!(thrower instanceof Monster) || serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                this.level().explode(thrower, pos.getX(), pos.getY(), pos.getZ(), explosionPower, Level.ExplosionInteraction.MOB);
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.FIRE_CHARGE);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        return false;
    }
}
