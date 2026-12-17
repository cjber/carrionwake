package dev.carrionwake.mixin;

import dev.carrionwake.CorpseEntity;
import java.util.function.Consumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Fabric API has no event that intercepts an animal's death loot or cancels its drop, so this mixin
// replaces the drop consumer inside LivingEntity.drop and routes the rolled loot into the corpse.
@Mixin(LivingEntity.class)
abstract class AnimalDeathMixin {
    @Unique private CorpseEntity carrionwake$corpse;

    @Inject(method = "drop", at = @At("HEAD"))
    private void carrionwake$leaveCorpse(DamageSource source, CallbackInfo info) {
        if ((Object) this instanceof AnimalEntity animal && animal.getWorld() instanceof ServerWorld world) {
            carrionwake$corpse = CorpseEntity.leave(animal, world);
        }
    }

    @ModifyArg(method = "dropLoot", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/loot/LootTable;generateLoot(Lnet/minecraft/loot/context/LootContextParameterSet;JLjava/util/function/Consumer;)V"))
    private Consumer<ItemStack> carrionwake$collectLoot(Consumer<ItemStack> drop) {
        return carrionwake$corpse == null ? drop : carrionwake$corpse::store;
    }

    @Inject(method = "drop", at = @At("RETURN"))
    private void carrionwake$finishDrops(DamageSource source, CallbackInfo info) {
        carrionwake$corpse = null;
    }
}
