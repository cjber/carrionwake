package dev.carrionwake;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** A zombie that keeps the body of the animal it rose from. */
public class FeralEntity extends Zombie {
    private static final EntityDataAccessor<String> SPECIES =
            SynchedEntityData.defineId(FeralEntity.class, EntityDataSerializers.STRING);

    public FeralEntity(EntityType<? extends FeralEntity> type, Level world) {
        super(type, world);
    }

    //? if >=1.21 {
    /*@Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPECIES, "");
    }
    *///?} else {
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SPECIES, "");
    }
    //?}

    public void setSpecies(ResourceLocation species) {
        entityData.set(SPECIES, species.toString());
    }

    public EntityType<?> species() {
        ResourceLocation id = ResourceLocation.tryParse(entityData.get(SPECIES));
        return id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (SPECIES.equals(data)) {
            refreshDimensions();
        }
    }

    //? if >=1.21.11 {
    /*@Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Species", entityData.get(SPECIES));
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(SPECIES, input.getStringOr("Species", ""));
    }
    *///?} else {
    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString("Species", entityData.get(SPECIES));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        entityData.set(SPECIES, nbt.getString("Species"));
    }
    //?}

    //? if >=1.21 {
    /*@Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityType<?> species = species();
        return species == null ? super.getDefaultDimensions(pose) : species.getDimensions().scale(getAgeScale());
    }
    *///?} else {
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityType<?> species = species();
        return species == null ? super.getDimensions(pose) : species.getDimensions().scale(getScale());
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.85F;
    }
    //?}

    /** A feral is already the animal's body, so water does not turn it into a drowned. */
    @Override
    protected boolean convertsInWater() {
        return false;
    }

    /** After players and villagers, a feral hunts the animals that would rise from their own corpses. */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        //? if >=1.21.11 {
        /*targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Animal.class, true,
                (animal, serverLevel) -> Carrionwake.config().feralsHuntAnimals
                        && CorpseEntity.leavesCorpse(animal) && !CorpseEntity.isTamed(animal)));
        *///?} else {
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Animal.class, true,
                animal -> Carrionwake.config().feralsHuntAnimals && CorpseEntity.leavesCorpse(animal)
                        && !CorpseEntity.isTamed(animal)));
        //?}
    }
}
