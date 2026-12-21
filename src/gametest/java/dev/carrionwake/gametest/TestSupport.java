package dev.carrionwake.gametest;

import dev.carrionwake.Carrionwake;
import dev.carrionwake.CorpseEntity;
import dev.carrionwake.FeralEntity;
import dev.carrionwake.Ids;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

final class TestSupport {
    private TestSupport() {
    }

    static Player mockSurvivalPlayer(net.minecraft.gametest.framework.GameTestHelper context) {
        //? if >=1.21 {
        /*return context.makeMockPlayer(GameType.SURVIVAL);
        *///?} else {
        return context.makeMockSurvivalPlayer();
        //?}
    }

    static ServerPlayer mockCreativeServerPlayer(net.minecraft.gametest.framework.GameTestHelper context) {
        ServerLevel level = context.getLevel();
        net.minecraft.server.MinecraftServer server = level.getServer();
        com.mojang.authlib.GameProfile profile =
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player");
        //? if >=1.21 {
        /*ServerPlayer player = new ServerPlayer(server, level, profile,
                net.minecraft.server.level.ClientInformation.createDefault());
        *///?} else {
        ServerPlayer player = new ServerPlayer(server, level, profile);
        //?}
        player.getAbilities().instabuild = true;
        return player;
    }

    static <E extends Mob> E spawnMob(net.minecraft.gametest.framework.GameTestHelper context,
            EntityType<E> type, BlockPos pos) {
        return context.spawnWithNoFreeWill(type, pos);
    }

    static <E extends Entity> E spawnEntity(net.minecraft.gametest.framework.GameTestHelper context,
            EntityType<E> type, BlockPos pos) {
        return context.spawn(type, pos);
    }

    static void interact(CorpseEntity corpse, Player player, InteractionHand hand) {
        //? if >=26.1 {
        /*corpse.interact(player, hand, player.position());
        *///?} else {
        corpse.interact(player, hand);
        //?}
    }

    static void setTamed(TamableAnimal animal, boolean tamed) {
        //? if >=1.21 {
        /*animal.setTame(tamed, false);
        *///?} else {
        animal.setTame(tamed);
        //?}
    }

    static void setWolfCollar(Wolf wolf, DyeColor color) {
        //? if >=1.21 {
        /*try {
            java.lang.reflect.Method method = Wolf.class.getDeclaredMethod("setCollarColor", DyeColor.class);
            method.setAccessible(true);
            method.invoke(wolf, color);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not set collar colour", e);
        }
        *///?} else {
        wolf.setCollarColor(color);
        //?}
    }

    static void setWolfOwner(Wolf wolf, LivingEntity owner) {
        //? if >=1.21.11 {
        /*wolf.setOwner(owner);
        *///?} else {
        wolf.setOwnerUUID(owner.getUUID());
        //?}
    }

    static void saddleHorse(AbstractHorse horse) {
        //? if >=1.21.11 {
        /*horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        horse.setGuaranteedDrop(EquipmentSlot.SADDLE);
        *///?} elif >=1.21 {
        /*horse.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
        *///?} else {
        horse.equipSaddle(SoundSource.NEUTRAL);
        //?}
    }

    static void kill(net.minecraft.gametest.framework.GameTestHelper context, LivingEntity entity,
            DamageSource source) {
        //? if >=1.21.11 {
        /*entity.hurtServer(context.getLevel(), source, Float.MAX_VALUE);
        *///?} else {
        entity.hurt(source, Float.MAX_VALUE);
        //?}
    }

    static void ignite(Entity entity, int seconds) {
        //? if >=1.21 {
        /*entity.igniteForSeconds(seconds);
        *///?} else {
        entity.setSecondsOnFire(seconds);
        //?}
    }

    static boolean hurtTarget(Mob mob, ServerLevel level, LivingEntity target) {
        //? if >=1.21.11 {
        /*return mob.doHurtTarget(level, target);
        *///?} else {
        return mob.doHurtTarget(target);
        //?}
    }

    static CompoundTag saveFull(net.minecraft.gametest.framework.GameTestHelper context, Entity entity) {
        //? if >=1.21.11 {
        /*net.minecraft.world.level.storage.TagValueOutput output =
                net.minecraft.world.level.storage.TagValueOutput.createWithContext(
                        net.minecraft.util.ProblemReporter.DISCARDING, context.getLevel().registryAccess());
        context.assertTrue(entity.save(output), "Entity must serialize");
        return output.buildResult();
        *///?} else {
        CompoundTag saved = new CompoundTag();
        context.assertTrue(entity.save(saved), "Entity must serialize");
        return saved;
        //?}
    }

    static Entity loadFull(EntityType<?> type, CompoundTag saved, ServerLevel level) {
        //? if >=1.21.11 {
        /*return EntityType.create(type,
                net.minecraft.world.level.storage.TagValueInput.create(
                        net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), saved),
                level, net.minecraft.world.entity.EntitySpawnReason.LOAD).orElseThrow();
        *///?} else {
        return EntityType.create(saved, level).orElseThrow();
        //?}
    }

    static CompoundTag saveWithoutId(Entity entity, ServerLevel level) {
        //? if >=1.21.11 {
        /*net.minecraft.world.level.storage.TagValueOutput output =
                net.minecraft.world.level.storage.TagValueOutput.createWithContext(
                        net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
        *///?} else {
        return entity.saveWithoutId(new CompoundTag());
        //?}
    }

    static void loadWithoutId(Entity entity, CompoundTag data, ServerLevel level) {
        //? if >=1.21.11 {
        /*entity.load(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), data));
        *///?} else {
        entity.load(data);
        //?}
    }

    static long savedDeadline(CorpseEntity corpse, ServerLevel level) {
        CompoundTag saved = saveWithoutId(corpse, level);
        //? if >=1.21.11 {
        /*return saved.getLongOr("Deadline", Long.MIN_VALUE);
        *///?} else {
        return saved.getLong("Deadline");
        //?}
    }

    static AABB buildEnclosure(net.minecraft.gametest.framework.GameTestHelper context, BlockPos center) {
        int minX = center.getX() - 3;
        int maxX = center.getX() + 3;
        int minZ = center.getZ() - 3;
        int maxZ = center.getZ() + 3;
        int floorY = center.getY() - 1;
        int wallBottomY = center.getY();
        int wallTopY = center.getY() + 3;
        int roofY = wallTopY + 1;
        context.assertTrue(minX >= 0 && minZ >= 0 && maxX <= 7 && maxZ <= 7
                        && floorY >= 0 && roofY <= 7,
                "Enclosure centered at " + center + " must stay inside the 8x8x8 empty template");
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                // Older GameTest runners keep the structure block at the template origin.
                if (x != 0 || floorY != 0 || z != 0) {
                    context.setBlock(new BlockPos(x, floorY, z), Blocks.STONE);
                }
                context.setBlock(new BlockPos(x, roofY, z), Blocks.STONE);
            }
        }
        for (int y = wallBottomY; y <= wallTopY; y++) {
            for (int x = minX; x <= maxX; x++) {
                context.setBlock(new BlockPos(x, y, minZ), Blocks.STONE);
                context.setBlock(new BlockPos(x, y, maxZ), Blocks.STONE);
            }
            for (int z = minZ + 1; z < maxZ; z++) {
                context.setBlock(new BlockPos(minX, y, z), Blocks.STONE);
                context.setBlock(new BlockPos(maxX, y, z), Blocks.STONE);
            }
        }
        BlockPos first = context.absolutePos(new BlockPos(minX + 1, wallBottomY, minZ + 1));
        BlockPos last = context.absolutePos(new BlockPos(maxX - 1, wallTopY, maxZ - 1));
        return new AABB(first).minmax(new AABB(last));
    }

    static <T extends Entity> List<T> entitiesInside(net.minecraft.gametest.framework.GameTestHelper context,
            AABB bounds, Class<T> type) {
        return context.getLevel().getEntitiesOfClass(type, bounds,
                entity -> entity.isAlive()
                        && bounds.contains(entity.getX(), entity.getY(), entity.getZ()));
    }

    static int countInside(net.minecraft.gametest.framework.GameTestHelper context, AABB bounds, Item item) {
        return TestSupport.entitiesInside(context, bounds, ItemEntity.class).stream().map(ItemEntity::getItem)
                .filter(stack -> stack.getItem() == item).mapToInt(ItemStack::getCount).sum();
    }

    static String describeEntities(List<? extends Entity> entities) {
        StringBuilder text = new StringBuilder("[");
        for (int index = 0; index < entities.size(); index++) {
            if (index > 0) {
                text.append(", ");
            }
            Entity entity = entities.get(index);
            text.append(entity.getType()).append(" id=").append(entity.getId())
                    .append(" pos=").append(entity.position());
            if (entity instanceof FeralEntity feral) {
                text.append(" species=").append(feral.species());
            }
        }
        return text.append("]").toString();
    }

    static Entity createEntity(EntityType<?> type, ServerLevel level) {
        //? if >=1.21.11 {
        /*return type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        *///?} else {
        return type.create(level);
        //?}
    }

    static FeralEntity createFeral(ServerLevel level) {
        //? if >=1.21.11 {
        /*return Carrionwake.FERAL.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        *///?} else {
        return Carrionwake.FERAL.create(level);
        //?}
    }

    static boolean advancementDone(ServerPlayer player, String path) {
        //? if >=1.21.11 {
        /*net.minecraft.server.MinecraftServer server = player.level().getServer();
        *///?} else {
        net.minecraft.server.MinecraftServer server = player.getServer();
        //?}
        if (server == null) {
            return false;
        }
        //? if >=1.21 {
        /*net.minecraft.advancements.AdvancementHolder advancement = server.getAdvancements().get(Ids.of(path));
        if (advancement == null) {
            return false;
        }
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
        *///?} else {
        net.minecraft.advancements.Advancement advancement = server.getAdvancements().getAdvancement(Ids.of(path));
        if (advancement == null) {
            return false;
        }
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
        //?}
    }

    static void assertRecipe(net.minecraft.gametest.framework.GameTestHelper context, String path,
            Item result, int count, Item... inputs) {
        ServerLevel level = context.getLevel();
        //? if >=1.21.11 {
        /*net.minecraft.world.item.crafting.RecipeHolder<?> holder = level.getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, Ids.of(Carrionwake.MOD_ID, path))).orElse(null);
        context.assertTrue(holder != null, "Missing recipe " + path);
        net.minecraft.world.item.crafting.Recipe<?> recipe = holder.value();
        List<Ingredient> ingredients = recipe.placementInfo().ingredients();
        net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay display =
                (net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay) recipe.display().get(0);
        ItemStack output = display.result().resolveForFirstStack(
                net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level));
        *///?} elif >=1.21 {
        /*net.minecraft.world.item.crafting.RecipeHolder<?> holder = level.getRecipeManager()
                .byKey(Ids.of(Carrionwake.MOD_ID, path)).orElse(null);
        context.assertTrue(holder != null, "Missing recipe " + path);
        net.minecraft.world.item.crafting.Recipe<?> recipe = holder.value();
        List<Ingredient> ingredients = recipe.getIngredients();
        ItemStack output = recipe.getResultItem(level.registryAccess());
        *///?} else {
        net.minecraft.world.item.crafting.Recipe<?> recipe = level.getRecipeManager()
                .byKey(Ids.of(Carrionwake.MOD_ID, path)).orElse(null);
        context.assertTrue(recipe != null, "Missing recipe " + path);
        List<Ingredient> ingredients = recipe.getIngredients();
        ItemStack output = recipe.getResultItem(level.registryAccess());
        //?}
        context.assertTrue(output.getItem() == result && output.getCount() == count,
                path + " makes the wrong output");
        context.assertTrue(ingredients.size() == inputs.length, path + " has the wrong ingredient count");
        for (int index = 0; index < inputs.length; index++) {
            context.assertTrue(ingredients.get(index).test(new ItemStack(inputs[index])),
                    path + " must take " + inputs[index]);
        }
    }

}
