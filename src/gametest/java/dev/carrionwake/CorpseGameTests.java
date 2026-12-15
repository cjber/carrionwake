package dev.carrionwake;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class CorpseGameTests implements FabricGameTest {
    private static final BlockPos SITE = new BlockPos(1, 1, 1);

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 640)
    public void harvestedCorpsePaysOnceAndNeverRises(TestContext context) {
        CorpseEntity corpse = killCow(context);
        PlayerEntity player = context.createMockSurvivalPlayer();
        context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Death released loot before harvest");
        CorpseEntity restored = reload(context, corpse);
        restored.interact(player, Hand.MAIN_HAND);
        int beef = beefOnGround(context);
        context.assertTrue(beef > 0, "Harvested cow must release its beef after reload");
        context.assertTrue(restored.isRemoved(), "Harvested corpse must disappear");
        restored.interact(player, Hand.MAIN_HAND);
        context.assertTrue(beefOnGround(context) == beef, "Second interaction duplicated the harvest");
        context.waitAndRun(605, () -> {
            context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "Harvest spawned a zombie");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 640)
    public void unharvestedCorpseKeepsDeadlineAndRises(TestContext context) {
        CorpseEntity corpse = killCow(context);
        context.waitAndRun(250, () -> reload(context, corpse));
        context.waitAndRun(590, () -> {
            context.assertTrue(nearby(context, CorpseEntity.class).size() == 1, "Corpse disappeared early");
            context.assertTrue(nearby(context, ZombieEntity.class).isEmpty(), "Zombie rose early");
        });
        context.waitAndRun(603, () -> {
            context.assertTrue(nearby(context, CorpseEntity.class).isEmpty(), "Expired corpse remained");
            List<ZombieEntity> risen = nearby(context, ZombieEntity.class);
            context.assertTrue(risen.size() == 1, "Expected one zombie at the original deadline after reload");
            context.assertTrue(nearby(context, ItemEntity.class).isEmpty(), "Expired corpse released loot");
            PlayerEntity player = context.createMockSurvivalPlayer();
            ZombieEntity zombie = risen.get(0);
            player.setPosition(zombie.getPos());
            float health = player.getHealth();
            context.assertTrue(zombie.canTarget(player) && zombie.tryAttack(player) && player.getHealth() < health,
                    "Risen zombie must be hostile to a survival player");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void corpseFallsWhenItsSupportIsRemoved(TestContext context) {
        CorpseEntity corpse = killCow(context);
        double startY = corpse.getY();
        context.waitAndRun(5, () -> context.setBlockState(SITE.down(), Blocks.AIR));
        context.waitAndRun(15, () -> {
            context.assertTrue(corpse.getY() < startY, "Corpse must fall with its support gone");
            context.complete();
        });
    }

    private static CorpseEntity killCow(TestContext context) {
        context.setBlockState(SITE.down(), Blocks.STONE);
        CowEntity cow = context.spawnMob(EntityType.COW, SITE);
        cow.damage(cow.getDamageSources().generic(), Float.MAX_VALUE);
        List<CorpseEntity> corpses = nearby(context, CorpseEntity.class);
        context.assertTrue(corpses.size() == 1, "Cow death must leave exactly one corpse");
        return corpses.get(0);
    }

    private static CorpseEntity reload(TestContext context, CorpseEntity original) {
        NbtCompound saved = new NbtCompound();
        context.assertTrue(original.saveNbt(saved), "Corpse must serialize");
        original.discard();
        Entity loaded = EntityType.getEntityFromNbt(saved, context.getWorld()).orElseThrow();
        context.assertTrue(loaded instanceof CorpseEntity && context.getWorld().spawnEntity(loaded),
                "Serialized corpse must reload in the world");
        return (CorpseEntity) loaded;
    }

    private static int beefOnGround(TestContext context) {
        return nearby(context, ItemEntity.class).stream().map(ItemEntity::getStack)
                .filter(stack -> stack.isOf(Items.BEEF)).mapToInt(stack -> stack.getCount()).sum();
    }

    private static <T extends Entity> List<T> nearby(TestContext context, Class<T> type) {
        Box bounds = new Box(context.getAbsolutePos(SITE)).expand(1.5);
        return context.getWorld().getEntitiesByClass(type, bounds, Entity::isAlive);
    }
}
