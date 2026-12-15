package dev.carrionwake;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public final class CorpseEntity extends Entity {
    public static final int HARVEST_TICKS = 600;
    private static final TrackedData<NbtCompound> LOOK =
            DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    // These vanilla save fields describe the model. Inventory and owner data stay on the server.
    private static final List<String> MODEL_FIELDS = List.of("Variant", "variant", "Type", "RabbitType",
            "Color", "Sheared", "MainGene", "HiddenGene", "HasLeftHorn", "HasRightHorn", "Age");
    private final List<ItemStack> loot = new ArrayList<>();
    private long deadline;
    private AnimalEntity appearance;

    public CorpseEntity(EntityType<? extends CorpseEntity> type, World world) {
        super(type, world);
        deadline = world.getTime() + HARVEST_TICKS;
    }

    public static CorpseEntity leave(AnimalEntity animal, ServerWorld world) {
        CorpseEntity corpse = new CorpseEntity(Carrionwake.CORPSE, world);
        NbtCompound look = new NbtCompound();
        look.putString("Species", Registries.ENTITY_TYPE.getId(animal.getType()).toString());
        look.putFloat("Width", Math.max(animal.getWidth(), animal.getHeight()));
        look.putFloat("Height", animal.getWidth());
        NbtCompound animalData = new NbtCompound();
        animal.writeCustomDataToNbt(animalData);
        NbtCompound model = new NbtCompound();
        for (String field : MODEL_FIELDS) {
            if (animalData.contains(field)) model.put(field, animalData.get(field).copy());
        }
        look.put("Model", model);
        corpse.dataTracker.set(LOOK, look);
        corpse.refreshPositionAndAngles(animal.getX(), animal.getY(), animal.getZ(), animal.getYaw(), 0);
        return world.spawnEntity(corpse) ? corpse : null;
    }

    public void store(ItemStack stack) {
        if (!stack.isEmpty()) loot.add(stack.copy());
    }

    @Override
    protected void initDataTracker() {
        dataTracker.startTracking(LOOK, new NbtCompound());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (LOOK.equals(data)) {
            appearance = null;
            calculateDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        NbtCompound look = dataTracker.get(LOOK);
        return look.contains("Width") ? EntityDimensions.fixed(look.getFloat("Width"), look.getFloat("Height"))
                : super.getDimensions(pose);
    }

    public AnimalEntity appearance() {
        NbtCompound look = dataTracker.get(LOOK);
        if (appearance == null && look.contains("Species")) {
            Identifier species = Identifier.tryParse(look.getString("Species"));
            if (species != null && Registries.ENTITY_TYPE.getOrEmpty(species)
                    .map(type -> type.create(getWorld())).orElse(null) instanceof AnimalEntity animal) {
                animal.readCustomDataFromNbt(look.getCompound("Model"));
                appearance = animal;
            }
        }
        return appearance;
    }

    @Override
    public boolean canHit() {
        return !isRemoved();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.isSpectator() || isRemoved()) return ActionResult.PASS;
        if (getWorld() instanceof ServerWorld world) {
            if (world.getTime() >= deadline) {
                rise(world);
            } else {
                loot.forEach(this::dropStack);
                discard();
            }
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld world) {
            if (world.getTime() >= deadline) {
                rise(world);
                return;
            }
            setVelocity(getVelocity().add(0, -0.04, 0));
            move(MovementType.SELF, getVelocity());
            setVelocity(isOnGround() ? Vec3d.ZERO : getVelocity().multiply(0.98));
        }
    }

    private void rise(ServerWorld world) {
        if (world.getDifficulty() != Difficulty.PEACEFUL) {
            ZombieEntity zombie = EntityType.ZOMBIE.create(world);
            if (zombie == null) return;
            zombie.refreshPositionAndAngles(getX(), getY(), getZ(), getYaw(), 0);
            zombie.setCustomName(Text.translatable("entity.carrionwake.feral_zombie"));
            zombie.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.32);
            if (!world.spawnEntity(zombie)) return;
        }
        discard();
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.put("Look", dataTracker.get(LOOK).copy());
        nbt.putLong("Deadline", deadline);
        NbtList items = new NbtList();
        for (ItemStack stack : loot) items.add(stack.writeNbt(new NbtCompound()));
        nbt.put("Loot", items);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(LOOK, nbt.getCompound("Look"));
        if (nbt.contains("Deadline", NbtElement.NUMBER_TYPE)) deadline = nbt.getLong("Deadline");
        loot.clear();
        NbtList items = nbt.getList("Loot", NbtElement.COMPOUND_TYPE);
        for (int index = 0; index < items.size(); index++) store(ItemStack.fromNbt(items.getCompound(index)));
    }
}
