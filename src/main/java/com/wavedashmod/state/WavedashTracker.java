package com.wavedashmod.state;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.wavedashmod.config.WavedashConfigManager;
import com.wavedashmod.physics.WavedashPhysics;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class WavedashTracker {

    private static final Map<UUID, Integer> SHIFT_LOCK = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> WAVEDASHING = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> SLIDE_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> BOOST_USED = new ConcurrentHashMap<>();
    
    public static void start(ServerPlayerEntity player) {
        // lasts for 5 ticks
        WAVEDASHING.put(player.getUuid(),  WavedashConfigManager.get().airPhaseDuration); // CONFIG 
        BOOST_USED.put(player.getUuid(), false);
    }

    public static boolean isWavedashing(ServerPlayerEntity player) {
        return WAVEDASHING.containsKey(player.getUuid());
    }

    public static void tick(ServerPlayerEntity player) {

        UUID uuid = player.getUuid();

        // AIR PHASE (air dodge)
        Integer wavedashTicks = WAVEDASHING.get(uuid);

        if (wavedashTicks != null) {

            boolean used = BOOST_USED.getOrDefault(uuid, false);

            Vec3d boost = WavedashPhysics.getBoost(player);

            // apply boost once                   
            if (boost != null && wavedashTicks > 0 && !used) { // CONFIG

                BOOST_USED.put(uuid, true);
                Vec3d velocity = player.getVelocity();

                player.setVelocity(
                        boost.x,
                        boost.y,
                        boost.z
                );

                player.velocityModified = true;
                SHIFT_LOCK.put(uuid, WavedashConfigManager.get().shiftLockDuration); // CONFIG
                
                //Wavedashmod.LOGGER.info("Applied wavedash boost of " + boost + " velocity is now " + player.getVelocity());
            }

            wavedashTicks--;

            //Wavedashmod.LOGGER.info("velocity y: " + player.getVelocity().y);
            // landed → begin slide
            if (player.isOnGround()) {

                WAVEDASHING.remove(uuid);
                BOOST_USED.remove(uuid);

                // 6 ticks of sliding
                SLIDE_TICKS.put(uuid, WavedashConfigManager.get().slidePhaseDuration); // CONFIG 
            }
            else if (wavedashTicks <= 0) {

                WAVEDASHING.remove(uuid);
                BOOST_USED.remove(uuid);
                WavedashPhysics.clear(player);  
            }
            else {
                WAVEDASHING.put(uuid, wavedashTicks);
            }
        }

        // GROUND SLIDE PHASE
        Integer slideTicks = SLIDE_TICKS.get(uuid);
        double maxSpeed = WavedashConfigManager.get().maxSlideSpeed;

        if (slideTicks != null) {

            Vec3d vel = player.getVelocity();

            // horizontal speed only
            Vec3d horizontal = new Vec3d(vel.x, 0, vel.z);

            double speed = horizontal.length();

            if (horizontal.length() > maxSpeed) {
                horizontal = horizontal.normalize().multiply(maxSpeed);
            }
            
            // stop tiny movement jitter
            if (speed < 0.05) {

                player.setVelocity(
                        0,
                        vel.y,
                        0
                );

                SLIDE_TICKS.remove(uuid);
                WavedashPhysics.clear(player);

                return;
            }

            
            double traction = WavedashConfigManager.get().traction; // CONFIG
            /*
            * Traction curve
            if (speed > 0.7) {
                traction = 0.97;
            }
            else if (speed > 0.3) {
                traction = 0.93;
            }
            else {
                traction = 0.86;
            }
            */

            horizontal = horizontal.multiply(traction);

            player.setVelocity(
                    horizontal.x,
                    vel.y,
                    horizontal.z
            );

            player.velocityModified = true;

            slideTicks--;

            if (slideTicks <= 0) {

                SLIDE_TICKS.remove(uuid);
                WavedashPhysics.clear(player);
            }
            else {
                SLIDE_TICKS.put(uuid, slideTicks);
            }
        }

        // SHIFT LOCK
        Integer lock = SHIFT_LOCK.get(uuid);

        if (lock != null) {

            lock--;

            if (lock <= 0) {
                SHIFT_LOCK.remove(uuid);
            }
            else {
                SHIFT_LOCK.put(uuid, lock);
            }
        }
    }
}