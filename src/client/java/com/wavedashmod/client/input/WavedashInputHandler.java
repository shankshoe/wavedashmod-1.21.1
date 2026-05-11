package com.wavedashmod.client.input;

import com.wavedashmod.Wavedashmod;
import com.wavedashmod.packet.WavedashPacket;
import com.wavedashmod.state.WavedashState;
import com.wavedashmod.config.WavedashConfigManager;
import com.wavedashmod.client.ClientHandling.ClientSideHandling;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class WavedashInputHandler {

    private final WavedashState STATE = new WavedashState();
    private boolean jumpOnce;
    private boolean sneakOnce;
    private InputState state = InputState.START;
   
    private boolean wasOnGround = false;
    private int slideParticlesTicks = 0;

    public void register() {

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            ClientPlayerEntity player = client.player;

            if (player == null) return;

            STATE.tick();

            handleInput(player);
        });
    }
    
    
    private void handleInput(ClientPlayerEntity player) {

        MinecraftClient client = MinecraftClient.getInstance();

        boolean movementPressed =
                client.options.forwardKey.isPressed()
             || client.options.backKey.isPressed()
             || client.options.leftKey.isPressed()
             || client.options.rightKey.isPressed();

        boolean sneakPressed = client.options.sneakKey.isPressed();

        boolean jumpPressed = client.options.jumpKey.isPressed();

        if (jumpPressed) {jumpOnce = true;}
        if (sneakPressed) {sneakOnce = true;}


        if (sneakOnce && state == InputState.START) {state = InputState.INVALID;}
        if (jumpOnce && state == InputState.START) {state = InputState.JUMPED_FIRST;}
        if (sneakOnce && state == InputState.JUMPED_FIRST) {state = InputState.VALID;}

        if (state == InputState.VALID && movementPressed && !STATE.isWavedashing()) {

            Vec3d boost = calculateBoost(player);

            STATE.setWavedashing(true);
            STATE.setWavedashBoost((float) boost.horizontalLength());

            ClientSideHandling.sendBoost(boost);
        }

        boolean onGround = player.isOnGround();

        // Detect wavedash landing
        if (!wasOnGround && onGround && STATE.isWavedashing()) {

            spawnLandingParticles(player);

            // start slide particle duration
            slideParticlesTicks = WavedashConfigManager.get().slidePhaseDuration + 1; // match server slide duration
        }

        // Sliding particles
        if (slideParticlesTicks > 0) {

            spawnSlideParticles(player);
            slideParticlesTicks--;
        }

        wasOnGround = onGround;

        /*
         * Reset once grounded
         */

        
        if (player.isOnGround()) {
            STATE.reset();
            state = InputState.START;
            jumpOnce = false;
            sneakOnce = false;
        }
    }


   

    private Vec3d calculateBoost(ClientPlayerEntity player) {

        MinecraftClient client = MinecraftClient.getInstance();

        float forward = 0;
        float sideways = 0;

        if (client.options.forwardKey.isPressed()) forward += 1;
        if (client.options.backKey.isPressed()) forward -= 1;

        if (client.options.leftKey.isPressed()) sideways += 1;
        if (client.options.rightKey.isPressed()) sideways -= 1;

        Vec3d movement = new Vec3d(sideways, 0, forward);

        if (movement.lengthSquared() > 0) {
            movement = movement.normalize();
        }

        float yaw = player.getYaw();

        double radians = Math.toRadians(yaw);

        double sin = Math.sin(radians);
        double cos = Math.cos(radians);

        double x = movement.x * cos - movement.z * sin;
        double z = movement.z * cos + movement.x * sin;

        double strength = WavedashConfigManager.get().boostStrength; // CONFIG 
        double downwardForce = WavedashConfigManager.get().downwardForce; // CONFIG 

        return new Vec3d(
                x * strength,
                downwardForce,
                z * strength
        );
    }


    private void spawnLandingParticles(ClientPlayerEntity player) {

        if (player.getWorld() == null) return;

        for (int i = 0; i < 12; i++) {

            double offsetX = (player.getRandom().nextDouble() - 0.5) * 0.8;
            double offsetZ = (player.getRandom().nextDouble() - 0.5) * 0.8;

            double velocityX = offsetX * 0.2;
            double velocityZ = offsetZ * 0.2;

            player.getWorld().addParticle(
                    net.minecraft.particle.ParticleTypes.CLOUD,
                    player.getX() + offsetX,
                    player.getY() + 0.05,
                    player.getZ() + offsetZ,
                    velocityX,
                    0.05,
                    velocityZ
            );
        }
    }

    private void spawnSlideParticles(ClientPlayerEntity player) {

        if (player.getWorld() == null) return;

        Vec3d vel = player.getVelocity();

        // only while actually moving
        if (vel.horizontalLengthSquared() < 0.01) return;

        double behindX = player.getX() - vel.x * 0.4;
        double behindZ = player.getZ() - vel.z * 0.4;

        player.getWorld().addParticle(
                net.minecraft.particle.ParticleTypes.POOF,
                behindX,
                player.getY() + 0.05,
                behindZ,
                0,
                0.01,
                0
        );
    }
}