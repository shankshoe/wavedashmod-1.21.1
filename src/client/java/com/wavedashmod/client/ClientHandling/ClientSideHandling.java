package com.wavedashmod.client.ClientHandling;

import com.wavedashmod.packet.WavedashPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.util.math.Vec3d;

public class ClientSideHandling {

    public static void sendBoost(Vec3d boost) {
        ClientPlayNetworking.send(new WavedashPacket(boost));
    }
}