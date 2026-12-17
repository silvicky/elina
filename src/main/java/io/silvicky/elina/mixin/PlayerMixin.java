package io.silvicky.elina.mixin;

import io.silvicky.elina.flybreak.FlyBreakSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static io.silvicky.elina.StateSaver.getServerState;

@Mixin(Player.class)
public abstract class PlayerMixin
{
    @SuppressWarnings("deprecation")
    @Inject(method = "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", at = @At("RETURN"), cancellable = true)
    private void elina$restoreMiningSpeed(BlockState state, CallbackInfoReturnable<Float> cir)
    {
        Player player = (Player)(Object)this;
        boolean enabled = player instanceof ServerPlayer serverPlayer
                ? getServerState(serverPlayer.level().getServer()).flyBreak
                : FlyBreakSync.clientEnabled;
        if (!enabled) return;
        float speed = cir.getReturnValue();
        if (!player.onGround())
        {
            speed *= 5.0F;
        }
        if (player.isEyeInFluid(FluidTags.WATER))
        {
            double submerged = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
            if (submerged > 0.0 && submerged < 1.0)
            {
                speed /= (float)submerged;
            }
        }
        cir.setReturnValue(speed);
    }
}
