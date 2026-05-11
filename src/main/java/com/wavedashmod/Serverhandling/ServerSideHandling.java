package com.wavedashmod.Serverhandling;

import com.wavedashmod.packet.WavedashPacket;
import com.wavedashmod.physics.WavedashPhysics;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class ServerSideHandling {

    public static void register() {

        PayloadTypeRegistry.playC2S().register(
                WavedashPacket.ID,
                WavedashPacket.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                WavedashPacket.ID,
                (payload, context) -> {

                    context.server().execute(() -> {

                        ServerPlayerEntity player =
                                context.player();

                        Vec3d boost =
                                payload.boost();

                        if (!validate(player, boost)) {
                        /*
                        Wavedashmod.LOGGER.warn(
                            "[SERVER] Invalid wavedash from "
                            + player.getName().getString()
                        );
                        */
                            return;
                        }

                        WavedashPhysics.apply(
                                player,
                                boost
                        );
                        /*
                        Wavedashmod.LOGGER.info(
                                "[SERVER] Applied wavedash to "
                                + player.getName().getString()
                            );
                        */
                    });
                }
        );
    }

    private static boolean validate(
            ServerPlayerEntity player,
            Vec3d boost
    ) {

        // must be airborne
        if (player.isOnGround())
            return false;

        // must be sneaking
        if (!player.isSneaking())
            return false;

        // prevent creative flight weirdness
        if (player.getAbilities().flying)
            return false;

        // sanity check velocity
        double horizontal = boost.horizontalLength();

        if (horizontal <= 0)
            return false;

        // reject absurd values
        if (horizontal > 5.0)
            return false;

        return true;
    }
}