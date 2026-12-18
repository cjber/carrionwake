package dev.carrionwake;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/** A zombie that keeps the body of the animal it rose from. */
public class FeralEntity extends ZombieEntity {
    private static final TrackedData<String> SPECIES =
            DataTracker.registerData(FeralEntity.class, TrackedDataHandlerRegistry.STRING);

    public FeralEntity(EntityType<? extends FeralEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(SPECIES, "");
    }

    public void setSpecies(Identifier species) {
        dataTracker.set(SPECIES, species.toString());
    }

    public EntityType<?> species() {
        Identifier id = Identifier.tryParse(dataTracker.get(SPECIES));
        return id == null ? null : Registries.ENTITY_TYPE.getOrEmpty(id).orElse(null);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SPECIES.equals(data)) {
            calculateDimensions();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("Species", dataTracker.get(SPECIES));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(SPECIES, nbt.getString("Species"));
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        EntityType<?> species = species();
        return species == null ? super.getDimensions(pose) : species.getDimensions().scaled(getScaleFactor());
    }

    @Override
    protected float getActiveEyeHeight(EntityPose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.85F;
    }

    /** A feral is already the animal's body, so water does not turn it into a drowned. */
    @Override
    protected boolean canConvertInWater() {
        return false;
    }

    /** After players and villagers, a feral hunts the animals that would rise from their own corpses. */
    @Override
    protected void initCustomGoals() {
        super.initCustomGoals();
        targetSelector.add(4, new ActiveTargetGoal<>(this, AnimalEntity.class, true,
                animal -> Carrionwake.config().feralsHuntAnimals && CorpseEntity.canLeaveCorpse(animal)
                        && !CorpseEntity.isTamed(animal)));
    }
}
