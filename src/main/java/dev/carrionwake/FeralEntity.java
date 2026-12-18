package dev.carrionwake;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/** A zombie that keeps the body of the animal it rose from. */
public class FeralEntity extends ZombieEntity {
    private static final TrackedData<String> SPECIES =
            DataTracker.registerData(FeralEntity.class, TrackedDataHandlerRegistry.STRING);

    private LivingEntity appearance;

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
            appearance = null;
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
        LivingEntity animal = species() == null ? null : appearance();
        return animal == null ? super.getDimensions(pose) : animal.getDimensions(EntityPose.STANDING);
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

    @Override
    public Identifier getLootTableId() {
        return EntityType.ZOMBIE.getLootTableId();
    }

    /**
     * The body drawn in place of the zombie, created on first use: the species' default variant, which is
     * the one with a decayed skin, grown or baby like the feral. A feral with no known species is a zombie.
     */
    public LivingEntity appearance() {
        if (appearance == null) {
            EntityType<?> species = species();
            if ((species == null ? EntityType.ZOMBIE : species).create(getWorld()) instanceof LivingEntity animal) {
                if (animal instanceof SheepEntity sheep) {
                    sheep.setSheared(true);
                }
                appearance = animal;
            }
        }
        if (appearance instanceof MobEntity mob && mob.isBaby() != isBaby()) {
            mob.setBaby(isBaby());
        }
        return appearance;
    }

    @Override
    protected void updateLimbs(float posDelta) {
        super.updateLimbs(posDelta);
        if (appearance != null) {
            appearance.limbAnimator.updateLimbs(Math.min(posDelta * 4.0F, 1.0F), 0.4F);
        }
    }
}
