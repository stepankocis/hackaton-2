package com.example.modid.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketToggleFly implements IMessage {

    public PacketToggleFly() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<PacketToggleFly, IMessage> {
        @Override
        public IMessage onMessage(PacketToggleFly message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                player.capabilities.allowFlying = !player.capabilities.allowFlying;
                if (!player.capabilities.allowFlying) {
                    player.capabilities.isFlying = false;
                }
                player.sendPlayerAbilities();
                player.sendMessage(new TextComponentString("Flight mode: " + (player.capabilities.allowFlying ? "ON" : "OFF")));
            });
            return null;
        }
    }
}
