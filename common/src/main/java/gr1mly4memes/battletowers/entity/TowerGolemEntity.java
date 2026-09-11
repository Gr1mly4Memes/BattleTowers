package gr1mly4memes.battletowers.entity;

import gr1mly4memes.battletowers.BattleTowers;
import gr1mly4memes.battletowers.entity.ai.NotDormantGoalProxy;
import gr1mly4memes.battletowers.entity.ai.TowerGolemShootGoal;
import gr1mly4memes.battletowers.entity.ai.TowerGolemSleepGoal;
import gr1mly4memes.battletowers.entity.ai.TowerGolemStompGoal;
import gr1mly4memes.battletowers.world.BattleTowerDestructionManager;
import gr1mly4memes.battletowers.world.BattleTowerDestructionTask;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class TowerGolemEntity extends Monster implements RangedAttackMob {

    protected static final EntityDataAccessor<BlockPos> TOWER_POS;
    protected static final EntityDataAccessor<Boolean> DORMANT;
    protected static final EntityDataAccessor<Boolean> UNDERGROUND;

    static {
        TOWER_POS = SynchedEntityData.defineId(TowerGolemEntity.class, EntityDataSerializers.BLOCK_POS);
        DORMANT = SynchedEntityData.defineId(TowerGolemEntity.class, EntityDataSerializers.BOOLEAN);
        UNDERGROUND = SynchedEntityData.defineId(TowerGolemEntity.class, EntityDataSerializers.BOOLEAN);
    }

    public static AttributeSupplier.Builder createTowerGolemAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.ATTACK_KNOCKBACK, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.ARMOR, 1)
                .add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    public TowerGolemEntity(EntityType<TowerGolemEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TOWER_POS, BlockPos.ZERO);
        builder.define(UNDERGROUND, false);
        builder.define(DORMANT, true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));

        // Attacking goals
        this.goalSelector.addGoal(1, whenAwake(new MeleeAttackGoal(this, 1d, true)));
        this.goalSelector.addGoal(2, whenAwake(new TowerGolemShootGoal(this, 20 * 3, 20f)));
        this.goalSelector.addGoal(3, whenAwake(new TowerGolemStompGoal(this, 20 * 5, 6f)));

        // Ambient goals
        this.goalSelector.addGoal(4, whenAwake(new LookAtPlayerGoal(this, Player.class, 12f)));
        this.goalSelector.addGoal(5, whenAwake(new TowerGolemSleepGoal(this, 20 * 15)));

        // Targeting
        this.targetSelector.addGoal(1, whenAwake(new HurtByTargetGoal(this)));
        this.targetSelector.addGoal(2, whenAwake(new NearestAttackableTargetGoal<>(this, Player.class, false)));
    }

    private Goal whenAwake(Goal goal) {
        return new NotDormantGoalProxy(this, goal);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        if (!this.level().isClientSide() && !getTowerPosition().equals(BlockPos.ZERO)
                && this.level() instanceof ServerLevel serverLevel) {
            // Destroy Tower
            BattleTowerDestructionManager.registerTask(new BattleTowerDestructionTask(serverLevel, getTowerPosition(), isTowerUnderground()));

            Component deathText = Component.translatable("notify.battletowers.golem_defeated");
            Objects.requireNonNull(serverLevel.getServer()).getPlayerList().broadcastSystemMessage(deathText, false);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (source.getEntity() != null) {
            Entity attacker = source.getEntity();

            if (attacker instanceof LivingEntity livingAttacker) {
                // Wake up Battle Tower Golem when player attacks from further away
                setTarget(livingAttacker);
                wakeUpGolem();
            }
        }

        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        double srcX = getX();
        double srcY = getEyeY();
        double srcZ = getZ();

        double dstX = target.getX() - srcX;
        double dstY = target.getY() + (target.getEyeHeight() * .5) - srcY;
        double dstZ = target.getZ() - srcZ;

        TowerGolemFireballEntity fireball = new TowerGolemFireballEntity(this.level(), this, dstX, dstY, dstZ, power);
        fireball.setPos(srcX, srcY, srcZ);
        fireball.setOwner(this);

        this.level().playSound(null, blockPosition(), SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, getSoundVolume(), 1f);
        this.level().addFreshEntity(fireball);
    }

    @Override
    public void tick() {
        super.tick();

        // Check for victims within 6 blocks
        if (isDormant() && !this.level().isClientSide()) {
            Player player = this.level().getNearestPlayer(getX(), getY(), getZ(), 6d, true);

            if (player != null && this.getSensing().hasLineOfSight(player)) {
                setTarget(player);
                wakeUpGolem();
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public int getMaxFallDistance() {
        return 999;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BattleTowers.SOUND_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BattleTowers.SOUND_GOLEM_DEATH;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return BattleTowers.SOUND_GOLEM_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 20 * 20;
    }

    public void wakeUpGolem() {
        if (isDormant()) {
            this.level().playSound(null, blockPosition(), BattleTowers.SOUND_GOLEM_AWAKEN, SoundSource.HOSTILE, 2f, 1f);
        }

        this.entityData.set(DORMANT, false);
    }

    public void setDormant(boolean value) {
        this.entityData.set(DORMANT, value);
    }

    public boolean isDormant() {
        return this.entityData.get(DORMANT);
    }

    public BlockPos getTowerPosition() {
        return this.entityData.get(TOWER_POS);
    }

    public void setTowerPosition(BlockPos towerPos) {
        this.entityData.set(TOWER_POS, towerPos);
    }

    public void setTowerUnderground(boolean value) {
        this.entityData.set(UNDERGROUND, value);
    }

    public boolean isTowerUnderground() {
        return this.entityData.get(UNDERGROUND);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput nbt) {
        super.readAdditionalSaveData(nbt);

        java.util.Optional<Integer> towerX = nbt.getInt("TowerX");
        java.util.Optional<Integer> towerY = nbt.getInt("TowerY");
        java.util.Optional<Integer> towerZ = nbt.getInt("TowerZ");
        if (towerX.isPresent() && towerY.isPresent() && towerZ.isPresent()) {
            setTowerPosition(new BlockPos(towerX.get(), towerY.get(), towerZ.get()));
        }

        setTowerUnderground(nbt.getBooleanOr("TowerUnderground", isTowerUnderground()));
        setDormant(nbt.getBooleanOr("Dormant", isDormant()));
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("Dormant", isDormant());
        nbt.putBoolean("TowerUnderground", isTowerUnderground());

        BlockPos spawnPos = getTowerPosition();
        nbt.putInt("TowerX", spawnPos.getX());
        nbt.putInt("TowerY", spawnPos.getY());
        nbt.putInt("TowerZ", spawnPos.getZ());
    }
}
