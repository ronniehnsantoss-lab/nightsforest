package com.seuusuario.nightsforest.network;

import com.seuusuario.nightsforest.client.ClientNightData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: valor do contador para o HUD. */
public record SyncNightPacket(int nights, boolean completed) {

    public static void encode(SyncNightPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.nights);
        buf.writeBoolean(packet.completed);
    }

    public static SyncNightPacket decode(FriendlyByteBuf buf) {
        return new SyncNightPacket(buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(SyncNightPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientNightData.set(packet.nights, packet.completed)));
        ctx.get().setPacketHandled(true);
    }
}
