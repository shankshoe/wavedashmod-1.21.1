package com.wavedashmod.physics;
import com.wavedashmod.state.WavedashTracker;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class WavedashPhysics {

    private static final Map<UUID, Vec3d> ACTIVE_BOOSTS = new ConcurrentHashMap<>();

    public static void apply(ServerPlayerEntity player, Vec3d boost) {

        // store instead of applying instantly
        ACTIVE_BOOSTS.put(player.getUuid(), boost);

        WavedashTracker.start(player);
    }

    public static Vec3d getBoost(ServerPlayerEntity player) {
        return ACTIVE_BOOSTS.get(player.getUuid());
    }

    public static void clear(ServerPlayerEntity player) {
        ACTIVE_BOOSTS.remove(player.getUuid());
    }
}