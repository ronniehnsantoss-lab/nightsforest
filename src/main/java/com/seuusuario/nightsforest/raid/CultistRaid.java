package com.seuusuario.nightsforest.raid;

import com.seuusuario.nightsforest.data.NightsData;
import com.seuusuario.nightsforest.entity.CultistEntity;
import com.seuusuario.nightsforest.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.List;

/** Ataque dos Cultistas ao acampamento. */
public final class CultistRaid {

    public static int cultistCountFor(int nights) {
        int count = Mth.clamp(2 + nights / 6, 2, 14);
        if (nights >= NightsData.MAX_NIGHTS) {
            count += 4; // noite final
        }
        return count;
    }

    /** Retorna quantos cultistas nasceram. */
    public static int start(ServerLevel level, int nights) {
        NightsData data = NightsData.get(level);
        BlockPos center = pickTarget(level, data);
        if (center == null) {
            return 0;
        }

        RandomSource random = level.getRandom();
        int wanted = cultistCountFor(nights);
        int spawned = 0;

        for (int i = 0; i < wanted; i++) {
            for (int attempt = 0; attempt < 12; attempt++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double dist = 22.0D + random.nextDouble() * 10.0D;
                int x = center.getX() + (int) Math.round(Math.cos(angle) * dist);
                int z = center.getZ() + (int) Math.round(Math.sin(angle) * dist);

                if (!level.hasChunkAt(new BlockPos(x, center.getY(), z))) {
                    continue;
                }
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.getFluidState(pos.below()).isEmpty()) {
                    continue;
                }

                CultistEntity cultist = ModEntities.CULTIST.get().create(level);
                if (cultist == null) {
                    continue;
                }
                cultist.moveTo(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                if (!level.noCollision(cultist)) {
                    cultist.discard();
                    continue;
                }
                cultist.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
                cultist.setPersistenceRequired();
                level.addFreshEntityWithPassengers(cultist);
                spawned++;
                break;
            }
        }

        if (spawned > 0) {
            level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.nightsforest.raid").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                    false);
        }
        return spawned;
    }

    /** Fogueira com jogador por perto; senao, um jogador aleatorio. */
    @Nullable
    private static BlockPos pickTarget(ServerLevel level, NightsData data) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return null;
        }
        List<BlockPos> candidates = data.getCampfires().stream()
                .filter(level::hasChunkAt)
                .filter(p -> players.stream().anyMatch(pl -> pl.blockPosition().closerThan(p, 96.0D)))
                .toList();
        if (!candidates.isEmpty()) {
            return candidates.get(level.getRandom().nextInt(candidates.size()));
        }
        return players.get(level.getRandom().nextInt(players.size())).blockPosition();
    }

    private CultistRaid() {}
}
