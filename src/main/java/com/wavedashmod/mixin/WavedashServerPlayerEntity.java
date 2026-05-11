package com.wavedashmod.mixin;

import com.wavedashmod.physics.WavedashPhysics;
import com.wavedashmod.state.WavedashTracker;
import com.wavedashmod.config.WavedashConfigManager;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class WavedashServerPlayerEntity {

    @Inject(method = "travel", at = @At("HEAD"))
    private void wavedashTick(CallbackInfo ci) {

        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

        WavedashTracker.tick(player);
    }
    
    @Inject(method = "travel", at = @At("TAIL"))
    private void wavedashOverride(CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;

        if (!WavedashTracker.isWavedashing(player)) return;

        Vec3d boost = WavedashPhysics.getBoost(player);
        if (boost == null) return;

        Vec3d vel = player.getVelocity();

        double maxBoostspeed = WavedashConfigManager.get().maxBoostSpeed; // CONFIG
        if (vel.x > maxBoostspeed || vel.z > maxBoostspeed) return;

        player.setVelocity(
                vel.x,
                boost.y,
                vel.z
        );

        player.velocityModified = true;
    }
}