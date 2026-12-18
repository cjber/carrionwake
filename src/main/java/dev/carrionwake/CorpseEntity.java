package dev.carrionwake;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancement.Advancement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public final class CorpseEntity extends Entity {
    public static final TagKey<EntityType<?>> LEAVES_CORPSE =
            TagKey.of(RegistryKeys.ENTITY_TYPE, new Identifier("carrionwake", "leaves_corpse"));
    public static final TagKey<EntityType<?>> NO_CORPSE =
            TagKey.of(RegistryKeys.ENTITY_TYPE, new Identifier("carrionwake", "no_corpse"));
    private static final double ADVANCEMENT_RADIUS_SQUARED = 16.0 * 16.0;
    private static final double COUNTDOWN_REACH = 5.0;
    private static final double GRAVITY = 0.04;
    /** The share of the body under water when a corpse floats at rest. */
    private static final double FLOATING_DEPTH = 0.35;
    /** Caps the lift, so a corpse on the bottom drifts up instead of shooting out of the water. */
    private static final double MAX_LIFT = 1.25;
    private static final TrackedData<NbtCompound> LOOK =
            DataTracker.registerData(CorpseEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    // These vanilla save fields describe the model. Inventory and owner data stay on the server.
    private static final List<String> MODEL_FIELDS = List.of("Variant", "variant", "Type", "RabbitType",
            "Color", "CollarColor", "Sheared", "MainGene", "HiddenGene", "HasLeftHorn",
            "HasRightHorn", "Age");
    private final List<ItemStack> loot = new ArrayList<>();
    private static final int BURN_DELAY_TICKS = 30;
    private long deadline;
    /** Killed by a feral: the corpse rises after {@code blightedSeconds} instead of the harvest window. */
    private boolean blighted;
    /** Treated with grave salt: the corpse never rises and waits to be harvested. */
    private boolean salted;
    private int burnTicks;
    private LivingEntity appearance;

    public CorpseEntity(EntityType<? extends CorpseEntity> type, World world) {
        super(type, world);
        deadline = CarrionRules.deadline(world.getTime(), Carrionwake.config().harvestSeconds);
    }

    /** Animals leave corpses unless tagged no_corpse; any other mob type must be tagged leaves_corpse. */
    public static boolean canLeaveCorpse(LivingEntity entity) {
        EntityType<?> type = entity.getType();
        if (entity instanceof PlayerEntity || type.isIn(NO_CORPSE)) {
            return false;
        }
        return entity instanceof AnimalEntity || type.isIn(LEAVES_CORPSE);
    }

    /** Whether this animal would leave a corpse if it died now, under the current config. */
    static boolean leavesCorpse(LivingEntity animal) {
        return canLeaveCorpse(animal)
                && CarrionRules.shouldLeaveCorpse(animal.isBaby(), isTamed(animal), Carrionwake.config());
    }

    public static CorpseEntity leave(LivingEntity animal, ServerWorld world, DamageSource source) {
        if (!leavesCorpse(animal)) {
            return null;
        }
        CorpseEntity corpse = new CorpseEntity(Carrionwake.CORPSE, world);
        if (source.getAttacker() instanceof FeralEntity) {
            corpse.blighted = true;
            corpse.deadline = CarrionRules.deadline(world.getTime(), Carrionwake.config().blightedSeconds);
        }
        NbtCompound look = new NbtCompound();
        look.putString("Species", Registries.ENTITY_TYPE.getId(animal.getType()).toString());
        look.putFloat("Width", Math.max(animal.getWidth(), animal.getHeight()));
        look.putFloat("Height", animal.getWidth());
        look.putDouble("FeralHealth", CarrionRules.feralZombieHealth(animal.getWidth(), animal.getHeight()));
        NbtCompound animalData = new NbtCompound();
        animal.writeCustomDataToNbt(animalData);
        NbtCompound model = new NbtCompound();
        for (String field : MODEL_FIELDS) {
            if (animalData.contains(field)) model.put(field, animalData.get(field).copy());
        }
        if (isTamed(animal)) model.putBoolean("Tamed", true);
        look.put("Model", model);
        corpse.dataTracker.set(LOOK, look);
        corpse.refreshPositionAndAngles(animal.getX(), animal.getY(), animal.getZ(), animal.getYaw(), 0);
        return world.spawnEntity(corpse) ? corpse : null;
    }

    static boolean isTamed(LivingEntity animal) {
        if (animal instanceof TameableEntity tameable) {
            return tameable.isTamed();
        }
        if (animal instanceof AbstractHorseEntity horse) {
            return horse.isTame();
        }
        return false;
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

    public LivingEntity appearance() {
        NbtCompound look = dataTracker.get(LOOK);
        if (appearance == null && look.contains("Species")) {
            Identifier species = Identifier.tryParse(look.getString("Species"));
            if (species != null && Registries.ENTITY_TYPE.getOrEmpty(species)
                    .map(type -> type.create(getWorld())).orElse(null) instanceof LivingEntity animal) {
                NbtCompound model = look.getCompound("Model");
                animal.readCustomDataFromNbt(model);
                if (model.getBoolean("Tamed") && animal instanceof TameableEntity tameable) {
                    tameable.setTamed(true);
                }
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
            ServerPlayerEntity serverPlayer = player instanceof ServerPlayerEntity ? (ServerPlayerEntity) player : null;
            ItemStack held = player.getStackInHand(hand);
            if (!salted && held.isOf(Carrionwake.GRAVE_SALT)) {
                salt(world, serverPlayer);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
            } else if (!salted && world.getTime() >= deadline) {
                rise(world, serverPlayer);
            } else {
                if (serverPlayer != null) {
                    award(serverPlayer, "still_fresh");
                }
                loot.forEach(this::dropStack);
                world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_ITEM_PICKUP,
                        SoundCategory.NEUTRAL, 0.6F, 0.9F + world.random.nextFloat() * 0.2F);
                world.spawnParticles(ParticleTypes.POOF, getX(), getY() + getHeight() * 0.5, getZ(),
                        8, 0.3, 0.2, 0.3, 0.01);
                discard();
            }
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld world) {
            if (Carrionwake.config().fireCooksCorpses) {
                if (inLava(world)) {
                    burn(world, true);
                    return;
                }
                if (isTouchingWater()) {
                    burnTicks = 0;
                }
                if (isOnFire() || burnTicks > 0) {
                    // Once lit the corpse burns for a moment, so players see it alight before it is cooked.
                    setFireTicks(Math.max(getFireTicks(), 2));
                    if (++burnTicks >= BURN_DELAY_TICKS) {
                        burn(world, false);
                    }
                    return;
                }
            }
            if (!salted && world.getTime() >= deadline) {
                rise(world, null);
                return;
            }
            updateWaterState();
            long remaining = deadline - world.getTime();
            if (blighted && !salted && remaining % 4 == 0) {
                world.spawnParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + getHeight() * 0.5, getZ(),
                        1, 0.3, 0.15, 0.3, 0.01);
            }
            if (!salted && CarrionRules.shouldEmitWarningParticles(remaining)) {
                world.spawnParticles(ParticleTypes.SMOKE, getX(), getY() + getHeight() * 0.6, getZ(),
                        1, 0.25, 0.15, 0.25, 0.0);
            }
            if (remaining % 10 == 0 && Carrionwake.config().showCountdown) {
                for (ServerPlayerEntity player : world.getPlayers(this::withinCountdownRange)) {
                    Text hint = countdownHint(player);
                    if (hint != null) player.sendMessage(hint, true);
                }
            }
            double lift = Math.min(MAX_LIFT,
                    getFluidHeight(FluidTags.WATER) / (getHeight() * FLOATING_DEPTH));
            Vec3d velocity = getVelocity().add(0.0, GRAVITY * (lift - 1.0), 0.0);
            setVelocity(velocity);
            move(MovementType.SELF, velocity);
            if (isTouchingWater()) {
                setVelocity(getVelocity().multiply(0.8));
            } else if (isOnGround()) {
                setVelocity(Vec3d.ZERO);
            } else {
                setVelocity(getVelocity().multiply(0.98));
            }
        }
    }

    private boolean withinCountdownRange(ServerPlayerEntity player) {
        return !player.isSpectator() && player.squaredDistanceTo(this) <= 64.0;
    }

    /** The action bar text for a player who is aiming at this corpse, or null when they are not. */
    public Text countdownHint(ServerPlayerEntity player) {
        Vec3d eye = player.getEyePos();
        Vec3d end = eye.add(player.getRotationVec(1.0F).multiply(COUNTDOWN_REACH));
        Box area = player.getBoundingBox().stretch(end.subtract(eye)).expand(1.0);
        EntityHitResult hit = ProjectileUtil.raycast(player, eye, end, area, target -> target == this,
                COUNTDOWN_REACH * COUNTDOWN_REACH);
        if (hit == null) return null;
        if (salted) return Text.translatable("message.carrionwake.salted");
        long remaining = deadline - getWorld().getTime();
        return Text.translatable("message.carrionwake.countdown", CarrionRules.secondsLeft(remaining));
    }

    private boolean inLava(ServerWorld world) {
        return world.getFluidState(getBlockPos()).isIn(FluidTags.LAVA);
    }

    /** Fire stops the corpse rising. It cooks the loot, and lava destroys it. */
    private void burn(ServerWorld world, boolean lava) {
        if (!lava) {
            for (ItemStack stack : loot) {
                dropStack(cooked(world, stack));
            }
        }
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_GENERIC_BURN,
                SoundCategory.NEUTRAL, 0.6F, 1.0F);
        world.spawnParticles(ParticleTypes.FLAME, getX(), getY() + getHeight() * 0.5, getZ(),
                12, 0.4, 0.2, 0.4, 0.02);
        world.spawnParticles(ParticleTypes.SMOKE, getX(), getY() + getHeight() * 0.7, getZ(),
                8, 0.3, 0.2, 0.3, 0.01);
        discard();
    }

    private static ItemStack cooked(ServerWorld world, ItemStack stack) {
        return world.getRecipeManager().getFirstMatch(RecipeType.SMELTING, new SimpleInventory(stack), world)
                .map(recipe -> {
                    ItemStack result = recipe.getOutput(world.getRegistryManager()).copy();
                    result.setCount(result.getCount() * stack.getCount());
                    return result;
                }).orElse(stack);
    }

    /** Grave salt stops the rise for good. The loot stays inside until a player harvests it. */
    private void salt(ServerWorld world, ServerPlayerEntity player) {
        salted = true;
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_SAND_PLACE,
                SoundCategory.NEUTRAL, 0.8F, 1.2F);
        world.spawnParticles(ParticleTypes.WHITE_ASH, getX(), getY() + getHeight() * 0.7, getZ(),
                24, 0.4, 0.2, 0.4, 0.02);
        if (player != null) {
            award(player, "laid_to_rest");
        }
    }

    public boolean isBlighted() {
        return blighted;
    }

    public boolean isSalted() {
        return salted;
    }

    private Text feralName() {
        NbtCompound look = dataTracker.get(LOOK);
        Identifier species = Identifier.tryParse(look.getString("Species"));
        return species == null ? Text.translatable("entity.carrionwake.feral_zombie")
                : Registries.ENTITY_TYPE.getOrEmpty(species)
                        .<Text>map(type -> Text.translatable("entity.carrionwake.feral", type.getName()))
                        .orElseGet(() -> Text.translatable("entity.carrionwake.feral_zombie"));
    }

    private void rise(ServerWorld world, ServerPlayerEntity player) {
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            discard();
            return;
        }
        FeralEntity zombie = Carrionwake.FERAL.create(world);
        if (zombie == null) {
            discard();
            return;
        }
        zombie.refreshPositionAndAngles(getX(), getY(), getZ(), getYaw(), 0);
        zombie.setCustomName(feralName());
        Identifier species = Identifier.tryParse(dataTracker.get(LOOK).getString("Species"));
        if (species != null) {
            zombie.setSpecies(species);
        }
        zombie.setBaby(dataTracker.get(LOOK).getCompound("Model").getInt("Age") < 0);
        double speed = Carrionwake.config().feralZombieSpeed;
        zombie.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(speed);
        double health = feralHealth();
        zombie.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(health);
        zombie.setHealth((float) health);
        if (!world.spawnEntity(zombie)) {
            return;
        }
        if (player != null) {
            award(player, "wake_the_dead");
        } else {
            for (ServerPlayerEntity nearby : world.getPlayers()) {
                if (nearby.squaredDistanceTo(this) <= ADVANCEMENT_RADIUS_SQUARED) {
                    award(nearby, "wake_the_dead");
                }
            }
        }
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_ZOMBIE_AMBIENT,
                SoundCategory.HOSTILE, 1.0F, 0.8F + world.random.nextFloat() * 0.2F);
        world.spawnParticles(ParticleTypes.SMOKE, getX(), getY() + getHeight() * 0.5, getZ(),
                12, 0.4, 0.3, 0.4, 0.02);
        discard();
    }

    private double feralHealth() {
        NbtCompound look = dataTracker.get(LOOK);
        double stored = look.getDouble("FeralHealth");
        return stored > 0.0 ? stored : 20.0;
    }

    private static void award(ServerPlayerEntity player, String advancementPath) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        awardCriterion(server, player, "root", "found");
        awardCriterion(server, player, advancementPath, "done");
    }

    private static void awardCriterion(MinecraftServer server, ServerPlayerEntity player,
                                       String advancementPath, String criterion) {
        Advancement advancement = server.getAdvancementLoader()
                .get(new Identifier("carrionwake", advancementPath));
        if (advancement != null) {
            player.getAdvancementTracker().grantCriterion(advancement, criterion);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.put("Look", dataTracker.get(LOOK).copy());
        nbt.putLong("Deadline", deadline);
        nbt.putBoolean("Blighted", blighted);
        nbt.putBoolean("Salted", salted);
        NbtList items = new NbtList();
        for (ItemStack stack : loot) items.add(stack.writeNbt(new NbtCompound()));
        nbt.put("Loot", items);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(LOOK, nbt.getCompound("Look"));
        if (nbt.contains("Deadline", NbtElement.NUMBER_TYPE)) deadline = nbt.getLong("Deadline");
        blighted = nbt.getBoolean("Blighted");
        salted = nbt.getBoolean("Salted");
        loot.clear();
        NbtList items = nbt.getList("Loot", NbtElement.COMPOUND_TYPE);
        for (int index = 0; index < items.size(); index++) store(ItemStack.fromNbt(items.getCompound(index)));
    }
}
