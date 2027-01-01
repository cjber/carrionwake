package dev.carrionwake;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.Difficulty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("deprecation")
public final class CorpseEntity extends Entity {
    public static final TagKey<EntityType<?>> LEAVES_CORPSE =
            TagKey.create(Registries.ENTITY_TYPE, Ids.of("leaves_corpse"));
    public static final TagKey<EntityType<?>> NO_CORPSE =
            TagKey.create(Registries.ENTITY_TYPE, Ids.of("no_corpse"));
    /** Non-zero entity ID for the display-only appearance model, matching vanilla spawners. */
    public static final int DISPLAY_ENTITY_ID = -1;
    private static final double ADVANCEMENT_RADIUS_SQUARED = 16.0 * 16.0;
    private static final double COUNTDOWN_REACH = 5.0;
    private static final double GRAVITY = 0.04;
    /** The share of the body under water when a corpse floats at rest. */
    private static final double FLOATING_DEPTH = 0.35;
    /** Caps the lift, so a corpse on the bottom drifts up instead of shooting out of the water. */
    private static final double MAX_LIFT = 1.25;
    //? if >=1.21.11 {
    /*private static final EntityDataAccessor<String> LOOK =
            SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    *///?} else {
    private static final EntityDataAccessor<CompoundTag> LOOK =
            SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.COMPOUND_TAG);
    //?}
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

    public CorpseEntity(EntityType<? extends CorpseEntity> type, Level world) {
        super(type, world);
        deadline = CarrionRules.deadline(world.getGameTime(), Carrionwake.config().harvestSeconds);
    }

    /** Animals leave corpses unless tagged no_corpse; any other mob type must be tagged leaves_corpse. */
    public static boolean canLeaveCorpse(LivingEntity entity) {
        EntityType<?> type = entity.getType();
        if (entity instanceof Player || FeralFamily.isType(type, NO_CORPSE)) {
            return false;
        }
        return entity instanceof Animal || FeralFamily.isType(type, LEAVES_CORPSE);
    }

    /** Whether this animal would leave a corpse if it died now, under the current config. */
    static boolean leavesCorpse(LivingEntity animal) {
        return canLeaveCorpse(animal)
                && CarrionRules.shouldLeaveCorpse(animal.isBaby(), isTamed(animal), Carrionwake.config());
    }

    public static CorpseEntity leave(LivingEntity animal, ServerLevel world, DamageSource source) {
        if (!leavesCorpse(animal)) {
            return null;
        }
        CorpseEntity corpse = new CorpseEntity(Carrionwake.CORPSE, world);
        if (source.getEntity() instanceof FeralEntity) {
            corpse.blighted = true;
            corpse.deadline = CarrionRules.deadline(world.getGameTime(), Carrionwake.config().blightedSeconds);
        }
        CompoundTag look = new CompoundTag();
        look.putString("Species", EntityType.getKey(animal.getType()).toString());
        look.putFloat("Width", Math.max(animal.getBbWidth(), animal.getBbHeight()));
        look.putFloat("Height", animal.getBbWidth());
        look.putDouble("FeralHealth", CarrionRules.feralZombieHealth(animal.getBbWidth(), animal.getBbHeight()));
        //? if >=1.21.11 {
        /*net.minecraft.world.level.storage.TagValueOutput animalOutput =
                net.minecraft.world.level.storage.TagValueOutput.createWithContext(
                        net.minecraft.util.ProblemReporter.DISCARDING, world.registryAccess());
        animal.saveWithoutId(animalOutput);
        CompoundTag animalData = animalOutput.buildResult();
        *///?} else {
        CompoundTag animalData = new CompoundTag();
        animal.addAdditionalSaveData(animalData);
        //?}
        CompoundTag model = new CompoundTag();
        for (String field : MODEL_FIELDS) {
            if (animalData.contains(field)) {
                model.put(field, animalData.get(field).copy());
            }
        }
        if (isTamed(animal)) {
            model.putBoolean("Tamed", true);
        }
        look.put("Model", model);
        corpse.setLook(look);
        //? if >=1.21.11 {
        /*corpse.snapTo(animal.getX(), animal.getY(), animal.getZ(), animal.getYRot(), 0);
        *///?} else {
        corpse.moveTo(animal.getX(), animal.getY(), animal.getZ(), animal.getYRot(), 0);
        //?}
        return world.addFreshEntity(corpse) ? corpse : null;
    }

    static boolean isTamed(LivingEntity animal) {
        if (animal instanceof TamableAnimal tameable) {
            return tameable.isTame();
        }
        // Camel overrides AbstractHorse.isTamed to always return true, but a camel has no owner;
        // only a saddle shows it is a player's pet.
        if (animal instanceof Camel camel) {
            //? if >=1.21.11 {
            /*// isSaddled is false for a dead camel, and this also runs as it dies.
            return !camel.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.SADDLE).isEmpty();
            *///?} else {
            return camel.isSaddled();
            //?}
        }
        if (animal instanceof AbstractHorse horse) {
            return horse.isTamed();
        }
        return false;
    }

    public void store(ItemStack stack) {
        if (!stack.isEmpty()) {
            loot.add(stack.copy());
        }
    }

    //? if >=1.21.11 {
    /*@Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LOOK, new CompoundTag().toString());
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LOOK, new CompoundTag());
    }
    *///?} else {
    @Override
    protected void defineSynchedData() {
        entityData.define(LOOK, new CompoundTag());
    }
    //?}

    //? if >=1.21.11 {
    /*@Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        return false;
    }

    private CompoundTag look() {
        try {
            return net.minecraft.nbt.TagParser.parseCompoundFully(entityData.get(LOOK));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return new CompoundTag();
        }
    }

    private void setLook(CompoundTag look) {
        entityData.set(LOOK, look.toString());
    }

    private static float lookFloat(CompoundTag tag, String key) {
        return tag.getFloatOr(key, 0.0F);
    }

    private static String lookString(CompoundTag tag, String key) {
        return tag.getStringOr(key, "");
    }

    private static CompoundTag lookCompound(CompoundTag tag, String key) {
        return tag.getCompoundOrEmpty(key);
    }

    private static int lookInt(CompoundTag tag, String key) {
        return tag.getIntOr(key, 0);
    }

    private static double lookDouble(CompoundTag tag, String key) {
        return tag.getDoubleOr(key, 0.0);
    }

    private static boolean lookBoolean(CompoundTag tag, String key) {
        return tag.getBooleanOr(key, false);
    }
    *///?} else {
    private CompoundTag look() {
        return entityData.get(LOOK);
    }

    private void setLook(CompoundTag look) {
        entityData.set(LOOK, look);
    }

    private static float lookFloat(CompoundTag tag, String key) {
        return tag.getFloat(key);
    }

    private static String lookString(CompoundTag tag, String key) {
        return tag.getString(key);
    }

    private static CompoundTag lookCompound(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

    private static int lookInt(CompoundTag tag, String key) {
        return tag.getInt(key);
    }

    private static double lookDouble(CompoundTag tag, String key) {
        return tag.getDouble(key);
    }

    private static boolean lookBoolean(CompoundTag tag, String key) {
        return tag.getBoolean(key);
    }
    //?}

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (LOOK.equals(data)) {
            appearance = null;
            refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        CompoundTag look = look();
        return look.contains("Width") ? EntityDimensions.fixed(lookFloat(look, "Width"), lookFloat(look, "Height"))
                : super.getDimensions(pose);
    }

    public LivingEntity appearance() {
        CompoundTag look = look();
        if (appearance == null && look.contains("Species")) {
            ResourceLocation species = ResourceLocation.tryParse(lookString(look, "Species"));
            //? if >=1.21.11 {
            /*if (species != null && BuiltInRegistries.ENTITY_TYPE.getOptional(species)
                    .map(type -> type.create(level(), net.minecraft.world.entity.EntitySpawnReason.LOAD))
                    .orElse(null) instanceof LivingEntity animal) {
            *///?} else {
            if (species != null && BuiltInRegistries.ENTITY_TYPE.getOptional(species)
                    .map(type -> type.create(level())).orElse(null) instanceof LivingEntity animal) {
            //?}
                animal.setId(DISPLAY_ENTITY_ID);
                CompoundTag model = lookCompound(look, "Model");
                //? if >=1.21.11 {
                /*animal.load(net.minecraft.world.level.storage.TagValueInput.create(
                        net.minecraft.util.ProblemReporter.DISCARDING, level().registryAccess(), model));
                *///?} else {
                animal.readAdditionalSaveData(model);
                //?}
                if (lookBoolean(model, "Tamed") && animal instanceof TamableAnimal tameable) {
                    //? if >=1.21 {
                    /*tameable.setTame(true, false);
                    *///?} else {
                    tameable.setTame(true);
                    //?}
                }
                appearance = animal;
            }
        }
        return appearance;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    //? if >=26.1 {
    /*@Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 pos) {
    *///?} else {
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
    //?}
        if (player.isSpectator() || isRemoved()) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel world) {
            ServerPlayer serverPlayer = player instanceof ServerPlayer ? (ServerPlayer) player : null;
            ItemStack held = player.getItemInHand(hand);
            if (held.is(Carrionwake.GRAVE_SALT)) {
                // Salt never collects, so a repeated click leaves a salted body where it is.
                if (!salted) {
                    salt(world, serverPlayer);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                }
            } else if (!salted && world.getGameTime() >= deadline) {
                rise(world, serverPlayer);
            } else {
                if (serverPlayer != null) {
                    award(serverPlayer, "still_fresh");
                }
                for (ItemStack stack : loot) {
                    dropItem(world, stack);
                }
                world.playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP,
                        SoundSource.NEUTRAL, 0.6F, 0.9F + random.nextFloat() * 0.2F);
                world.sendParticles(ParticleTypes.POOF, getX(), getY() + getBbHeight() * 0.5, getZ(),
                        8, 0.3, 0.2, 0.3, 0.01);
                discard();
            }
        }
        //? if >=1.21.11 {
        /*return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        *///?} else {
        return InteractionResult.sidedSuccess(level().isClientSide);
        //?}
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel world) {
            if (Carrionwake.config().fireCooksCorpses) {
                if (inLava(world)) {
                    burn(world, true);
                    return;
                }
                if (isInWater()) {
                    burnTicks = 0;
                }
                if (isOnFire() || burnTicks > 0) {
                    // Once lit the corpse burns for a moment, so players see it alight before it is cooked.
                    setRemainingFireTicks(Math.max(getRemainingFireTicks(), 2));
                    if (++burnTicks >= BURN_DELAY_TICKS) {
                        burn(world, false);
                    }
                    return;
                }
            }
            if (!salted && world.getGameTime() >= deadline) {
                rise(world, null);
                return;
            }
            long remaining = deadline - world.getGameTime();
            if (blighted && !salted && remaining % 4 == 0) {
                world.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + getBbHeight() * 0.5, getZ(),
                        1, 0.3, 0.15, 0.3, 0.01);
            }
            if (!salted && CarrionRules.shouldEmitWarningParticles(remaining)) {
                world.sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() * 0.6, getZ(),
                        1, 0.25, 0.15, 0.25, 0.0);
            }
            if (remaining % 10 == 0 && Carrionwake.config().showCountdown) {
                for (ServerPlayer player : world.getPlayers(this::withinCountdownRange)) {
                    Component hint = countdownHint(player);
                    if (hint != null) {
                        //? if >=26.1 {
                        /*player.sendOverlayMessage(hint);
                        *///?} else {
                        player.displayClientMessage(hint, true);
                        //?}
                    }
                }
            }
            double lift = Math.min(MAX_LIFT,
                    getFluidHeight(FluidTags.WATER) / (getBbHeight() * FLOATING_DEPTH));
            Vec3 velocity = getDeltaMovement().add(0.0, GRAVITY * (lift - 1.0), 0.0);
            setDeltaMovement(velocity);
            move(MoverType.SELF, velocity);
            if (isInWater()) {
                setDeltaMovement(getDeltaMovement().multiply(0.8, 0.8, 0.8));
            } else if (onGround()) {
                setDeltaMovement(Vec3.ZERO);
            } else {
                setDeltaMovement(getDeltaMovement().multiply(0.98, 0.98, 0.98));
            }
        }
    }

    private boolean withinCountdownRange(ServerPlayer player) {
        return !player.isSpectator() && player.distanceToSqr(this) <= 64.0;
    }

    /** The action bar text for a player who is aiming at this corpse, or null when they are not. */
    public Component countdownHint(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(COUNTDOWN_REACH));
        AABB area = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, area, target -> target == this,
                COUNTDOWN_REACH * COUNTDOWN_REACH);
        if (hit == null || level().clip(new ClipContext(eye, hit.getLocation(), ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
            return null;
        }
        if (salted) {
            return Component.translatable("message.carrionwake.salted");
        }
        long remaining = deadline - level().getGameTime();
        String key = CarrionRules.countdownMessageKey(level().getDifficulty() == Difficulty.PEACEFUL);
        return Component.translatable(key, CarrionRules.secondsLeft(remaining));
    }

    private boolean inLava(LevelAccessor world) {
        BlockPos pos = blockPosition();
        return world.getFluidState(pos).is(FluidTags.LAVA);
    }

    /** Fire stops the corpse rising. It cooks the loot, and lava destroys it. */
    private void burn(ServerLevel world, boolean lava) {
        if (!lava) {
            BlockPos dropAt = cookedDropSpot(world);
            for (ItemStack stack : loot) {
                ItemStack cookedStack = cooked(world, stack);
                if (dropAt != null) {
                    dropItemAt(world, cookedStack, dropAt);
                } else {
                    dropItem(world, cookedStack);
                }
            }
        }
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_BURN,
                SoundSource.NEUTRAL, 0.6F, 1.0F);
        world.sendParticles(ParticleTypes.FLAME, getX(), getY() + getBbHeight() * 0.5, getZ(),
                12, 0.4, 0.2, 0.4, 0.02);
        world.sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() * 0.7, getZ(),
                8, 0.3, 0.2, 0.3, 0.01);
        discard();
    }

    private BlockPos cookedDropSpot(ServerLevel world) {
        // The body can straddle a flame while its center is in the next block.
        if (BlockPos.betweenClosedStream(getBoundingBox())
                .noneMatch(pos -> world.getBlockState(pos).getBlock() instanceof BaseFireBlock)) {
            return null;
        }
        BlockPos center = blockPosition();
        if (canDropAt(world, center)) {
            return center;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos candidate = center.relative(direction);
            if (canDropAt(world, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean canDropAt(ServerLevel world, BlockPos pos) {
        BlockPos support = pos.below();
        return world.getBlockState(pos).isAir()
                && world.getBlockState(support).isFaceSturdy(world, support, Direction.UP);
    }

    private static void dropItemAt(ServerLevel world, ItemStack stack, BlockPos pos) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity item = new ItemEntity(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, stack);
        item.setDefaultPickUpDelay();
        item.setDeltaMovement(0.0, 0.0, 0.0);
        world.addFreshEntity(item);
    }

    private void dropItem(ServerLevel world, ItemStack stack) {
        //? if >=1.21.11 {
        /*spawnAtLocation(world, stack);
        *///?} else {
        spawnAtLocation(stack);
        //?}
    }

    private static ItemStack cooked(ServerLevel world, ItemStack stack) {
        //? if >=26.1 {
        /*return world.getServer().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING,
                        new net.minecraft.world.item.crafting.SingleRecipeInput(stack), world)
                .map(holder -> {
                    ItemStack result = holder.value()
                            .assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(stack)).copy();
                    result.setCount(result.getCount() * stack.getCount());
                    return result;
                }).orElse(stack);
        *///?} elif >=1.21.11 {
        /*return world.getServer().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING,
                        new net.minecraft.world.item.crafting.SingleRecipeInput(stack), world)
                .map(holder -> {
                    ItemStack result = holder.value()
                            .assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(stack),
                                    world.registryAccess()).copy();
                    result.setCount(result.getCount() * stack.getCount());
                    return result;
                }).orElse(stack);
        *///?} elif >=1.21 {
        /*return world.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING,
                        new net.minecraft.world.item.crafting.SingleRecipeInput(stack), world)
                .map(holder -> {
                    ItemStack result = holder.value().getResultItem(world.registryAccess()).copy();
                    result.setCount(result.getCount() * stack.getCount());
                    return result;
                }).orElse(stack);
        *///?} else {
        return world.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(stack), world)
                .map(recipe -> {
                    ItemStack result = recipe.getResultItem(world.registryAccess()).copy();
                    result.setCount(result.getCount() * stack.getCount());
                    return result;
                }).orElse(stack);
        //?}
    }

    /** Grave salt stops the rise for good. The loot stays inside until a player harvests it. */
    private void salt(ServerLevel world, ServerPlayer player) {
        salted = true;
        //? if >=26.1 {
        /*SoundEvents.SAND.placeSound().ifPresent(sound ->
                world.playSound(null, getX(), getY(), getZ(), sound, SoundSource.NEUTRAL, 0.8F, 1.2F));
        *///?} else {
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_PLACE,
                SoundSource.NEUTRAL, 0.8F, 1.2F);
        //?}
        world.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + getBbHeight() * 0.7, getZ(),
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

    private Component feralName() {
        CompoundTag look = look();
        ResourceLocation species = ResourceLocation.tryParse(lookString(look, "Species"));
        return species == null ? Component.translatable("entity.carrionwake.feral_zombie")
                : BuiltInRegistries.ENTITY_TYPE.getOptional(species)
                        .<Component>map(type -> Component.translatable("entity.carrionwake.feral", type.getDescription()))
                        .orElseGet(() -> Component.translatable("entity.carrionwake.feral_zombie"));
    }

    private void rise(ServerLevel world, ServerPlayer player) {
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            discard();
            return;
        }
        //? if >=1.21.11 {
        /*FeralEntity zombie = Carrionwake.FERAL.create(world, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        *///?} else {
        FeralEntity zombie = Carrionwake.FERAL.create(world);
        //?}
        if (zombie == null) {
            discard();
            return;
        }
        //? if >=1.21.11 {
        /*zombie.snapTo(getX(), getY(), getZ(), getYRot(), 0);
        *///?} else {
        zombie.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        //?}
        zombie.setCustomName(feralName());
        ResourceLocation species = ResourceLocation.tryParse(lookString(look(), "Species"));
        if (species != null) {
            zombie.setSpecies(species);
        }
        zombie.setBaby(lookInt(lookCompound(look(), "Model"), "Age") < 0);
        double speed = Carrionwake.config().feralZombieSpeed;
        zombie.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        double health = feralHealth();
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        zombie.setHealth((float) health);
        if (!world.addFreshEntity(zombie)) {
            return;
        }
        if (player != null) {
            award(player, "wake_the_dead");
        } else {
            for (ServerPlayer nearby : world.players()) {
                if (nearby.distanceToSqr(this) <= ADVANCEMENT_RADIUS_SQUARED) {
                    award(nearby, "wake_the_dead");
                }
            }
        }
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.ZOMBIE_AMBIENT,
                SoundSource.HOSTILE, 1.0F, 0.8F + random.nextFloat() * 0.2F);
        world.sendParticles(ParticleTypes.SMOKE, getX(), getY() + getBbHeight() * 0.5, getZ(),
                12, 0.4, 0.3, 0.4, 0.02);
        discard();
    }

    private double feralHealth() {
        CompoundTag look = look();
        double stored = lookDouble(look, "FeralHealth");
        return stored > 0.0 ? stored : 20.0;
    }

    private static void award(ServerPlayer player, String advancementPath) {
        //? if >=1.21.11 {
        /*MinecraftServer server = player.level().getServer();
        *///?} else {
        MinecraftServer server = player.getServer();
        //?}
        if (server == null) {
            return;
        }
        awardCriterion(server, player, "root", "found");
        awardCriterion(server, player, advancementPath, "done");
    }

    private static void awardCriterion(MinecraftServer server, ServerPlayer player,
                                       String advancementPath, String criterion) {
        //? if >=1.21 {
        /*net.minecraft.advancements.AdvancementHolder advancement =
                server.getAdvancements().get(Ids.of(advancementPath));
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
        *///?} else {
        Advancement advancement = server.getAdvancements().getAdvancement(Ids.of(advancementPath));
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        output.store("Look", CompoundTag.CODEC, look());
        output.putLong("Deadline", deadline);
        output.putBoolean("Blighted", blighted);
        output.putBoolean("Salted", salted);
        net.minecraft.world.level.storage.ValueOutput.TypedOutputList<ItemStack> items =
                output.list("Loot", ItemStack.CODEC);
        for (ItemStack stack : loot) {
            items.add(stack);
        }
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        setLook(input.read("Look", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        deadline = input.getLongOr("Deadline", deadline);
        blighted = input.getBooleanOr("Blighted", false);
        salted = input.getBooleanOr("Salted", false);
        loot.clear();
        net.minecraft.world.level.storage.ValueInput.TypedInputList<ItemStack> items =
                input.listOrEmpty("Loot", ItemStack.CODEC);
        for (ItemStack stack : items) {
            store(stack);
        }
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.put("Look", look().copy());
        nbt.putLong("Deadline", deadline);
        nbt.putBoolean("Blighted", blighted);
        nbt.putBoolean("Salted", salted);
        ListTag items = new ListTag();
        for (ItemStack stack : loot) {
            items.add(stack.save(registryAccess()));
        }
        nbt.put("Loot", items);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        setLook(nbt.getCompound("Look"));
        if (nbt.contains("Deadline", Tag.TAG_ANY_NUMERIC)) {
            deadline = nbt.getLong("Deadline");
        }
        blighted = nbt.getBoolean("Blighted");
        salted = nbt.getBoolean("Salted");
        loot.clear();
        ListTag items = nbt.getList("Loot", Tag.TAG_COMPOUND);
        for (int index = 0; index < items.size(); index++) {
            store(ItemStack.parse(registryAccess(), items.getCompound(index)).orElse(ItemStack.EMPTY));
        }
    }
    *///?} else {
    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.put("Look", look().copy());
        nbt.putLong("Deadline", deadline);
        nbt.putBoolean("Blighted", blighted);
        nbt.putBoolean("Salted", salted);
        ListTag items = new ListTag();
        for (ItemStack stack : loot) {
            items.add(stack.save(new CompoundTag()));
        }
        nbt.put("Loot", items);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        setLook(nbt.getCompound("Look"));
        if (nbt.contains("Deadline", Tag.TAG_ANY_NUMERIC)) {
            deadline = nbt.getLong("Deadline");
        }
        blighted = nbt.getBoolean("Blighted");
        salted = nbt.getBoolean("Salted");
        loot.clear();
        ListTag items = nbt.getList("Loot", Tag.TAG_COMPOUND);
        for (int index = 0; index < items.size(); index++) {
            store(ItemStack.of(items.getCompound(index)));
        }
    }
    //?}
}
