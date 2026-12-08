package com.seuusuario.nightsforest.network;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.data.NightsData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NightsForestNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NightsForestMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered;

    public static synchronized void register() {
        if (registered) return;
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(id++, SyncNightPacket.class,
                SyncNightPacket::encode, SyncNightPacket::decode, SyncNightPacket::handle);
    }

    public static void syncAll(NightsData data) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new SyncNightPacket(data.getNights(), data.isCompleted()));
    }

    public static void syncTo(ServerPlayer player, NightsData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncNightPacket(data.getNights(), data.isCompleted()));
    }

    private NightsForestNetwork() {}
}
