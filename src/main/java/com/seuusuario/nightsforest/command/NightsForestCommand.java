package com.seuusuario.nightsforest.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.seuusuario.nightsforest.data.NightsData;
import com.seuusuario.nightsforest.network.NightsForestNetwork;
import com.seuusuario.nightsforest.raid.CultistRaid;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/** Comandos de teste: /nightsforest get | set <n> | raid | reset */
public final class NightsForestCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("nightsforest")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("get").executes(ctx -> get(ctx.getSource())))
                .then(Commands.literal("set")
                        .then(Commands.argument("nights", IntegerArgumentType.integer(0, NightsData.MAX_NIGHTS))
                                .executes(ctx -> set(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "nights")))))
                .then(Commands.literal("raid").executes(ctx -> raid(ctx.getSource())))
                .then(Commands.literal("reset").executes(ctx -> reset(ctx.getSource()))));
    }

    private static int get(CommandSourceStack src) {
        NightsData data = NightsData.get(src.getLevel());
        int nights = data.getNights();
        src.sendSuccess(() -> Component.translatable("hud.nightsforest.night", nights, NightsData.MAX_NIGHTS), false);
        return nights;
    }

    private static int set(CommandSourceStack src, int value) {
        ServerLevel overworld = src.getServer().overworld();
        NightsData data = NightsData.get(overworld);
        data.setNights(value, overworld.getDayTime() / 24000L);
        NightsForestNetwork.syncAll(data);
        src.sendSuccess(() -> Component.translatable("hud.nightsforest.night", value, NightsData.MAX_NIGHTS), true);
        return value;
    }

    private static int raid(CommandSourceStack src) {
        ServerLevel overworld = src.getServer().overworld();
        NightsData data = NightsData.get(overworld);
        int spawned = CultistRaid.start(overworld, Math.max(1, data.getNights()));
        src.sendSuccess(() -> Component.literal("Cultists spawned: " + spawned), true);
        return spawned;
    }

    private static int reset(CommandSourceStack src) {
        ServerLevel overworld = src.getServer().overworld();
        NightsData data = NightsData.get(overworld);
        data.reset();
        NightsForestNetwork.syncAll(data);
        src.sendSuccess(() -> Component.literal("99 Nights counter reset."), true);
        return 1;
    }

    private NightsForestCommand() {}
}
