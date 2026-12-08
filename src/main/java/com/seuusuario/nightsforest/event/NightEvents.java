package com.seuusuario.nightsforest.event;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.command.NightsForestCommand;
import com.seuusuario.nightsforest.data.NightsData;
import com.seuusuario.nightsforest.network.NightsForestNetwork;
import com.seuusuario.nightsforest.raid.CultistRaid;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.LogicalSide;

@Mod.EventBusSubscriber(modid = NightsForestMod.MODID)
public final class NightEvents {

    private static final long NIGHT_START = 13000L;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % 20L != 0L) return; // 1x por segundo

        NightsData data = NightsData.get(level);
        if (data.isCompleted()) return;

        long dayTime = level.getDayTime();
        long day = dayTime / 24000L;
        boolean isNightTime = (dayTime % 24000L) >= NIGHT_START;

        if (data.getNights() < NightsData.MAX_NIGHTS && isNightTime && day != data.getLastCountedDay()) {
            int nights = data.beginNight(day);
            NightsForestNetwork.syncAll(data);

            level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.nightsforest.night_begins", nights, NightsData.MAX_NIGHTS)
                            .withStyle(ChatFormatting.GOLD), false);
            if (nights == NightsData.MAX_NIGHTS) {
                level.getServer().getPlayerList().broadcastSystemMessage(
                        Component.translatable("message.nightsforest.final_night")
                                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
            }
            if (nights % NightsData.RAID_INTERVAL == 0) {
                CultistRaid.start(level, nights);
            }
        } else if (data.getNights() >= NightsData.MAX_NIGHTS && !isNightTime && day > data.getLastCountedDay()) {
            data.complete();
            NightsForestNetwork.syncAll(data);
            level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.nightsforest.survived")
                            .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NightsForestNetwork.syncTo(player, NightsData.get(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        NightsForestCommand.register(event.getDispatcher());
    }

    private NightEvents() {}
}
