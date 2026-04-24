package com.example.modid.network;

import com.example.modid.Tags;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    private static int packetId = 0;

    public static void init() {
        INSTANCE.registerMessage(PacketToggleFly.Handler.class, PacketToggleFly.class, packetId++, Side.SERVER);
    }
}
