package dev.carrionwake.mixin;

import dev.carrionwake.CorpseEntity;
import java.util.function.Consumer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Fabric API has no event that intercepts an animal's death loot or cancels its drop, so this mixin
// replaces the drop consumer inside LivingEntity.drop and routes the rolled loot into the corpse.
@Mixin(LivingEntity.class)
abstract class CorpseDeathMixin {
    @Unique private CorpseEntity carrionwake$corpse;

    //? if >=1.21.11 {
    /*@Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void carrionwake$leaveCorpse(ServerLevel world, DamageSource source, CallbackInfo info) {
        LivingEntity living = (LivingEntity) (Object) this;
        carrionwake$corpse = CorpseEntity.leave(living, world, source);
    }

    @ModifyArg(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
            index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"))
    private Consumer<ItemStack> carrionwake$collectLoot(Consumer<ItemStack> drop) {
        return carrionwake$corpse == null ? drop : carrionwake$corpse::store;
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void carrionwake$finishDrops(ServerLevel world, DamageSource source, CallbackInfo info) {
        carrionwake$corpse = null;
    }
    *///?} elif >=1.21 {
    /*@Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void carrionwake$leaveCorpse(ServerLevel world, DamageSource source, CallbackInfo info) {
        LivingEntity living = (LivingEntity) (Object) this;
        carrionwake$corpse = CorpseEntity.leave(living, world, source);
    }

    @ModifyArg(method = "dropFromLootTable", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"))
    private Consumer<ItemStack> carrionwake$collectLoot(Consumer<ItemStack> drop) {
        return carrionwake$corpse == null ? drop : carrionwake$corpse::store;
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void carrionwake$finishDrops(ServerLevel world, DamageSource source, CallbackInfo info) {
        carrionwake$corpse = null;
    }
    *///?} else {
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void carrionwake$leaveCorpse(DamageSource source, CallbackInfo info) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living.level() instanceof ServerLevel world) {
            carrionwake$corpse = CorpseEntity.leave(living, world, source);
        }
    }

    @ModifyArg(method = "dropFromLootTable", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"))
    private Consumer<ItemStack> carrionwake$collectLoot(Consumer<ItemStack> drop) {
        return carrionwake$corpse == null ? drop : carrionwake$corpse::store;
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void carrionwake$finishDrops(DamageSource source, CallbackInfo info) {
        carrionwake$corpse = null;
    }
    //?}
}
