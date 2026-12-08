package com.seuusuario.nightsforest.data;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.block.ForestCampfireBlock;
import com.seuusuario.nightsforest.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Dados persistentes do mundo (sempre guardados no Overworld):
 * contador de noites, dia da ultima noite contada e posicoes das fogueiras.
 */
public class NightsData extends SavedData {
    public static final String NAME = NightsForestMod.MODID + "_nights";
    public static final int MAX_NIGHTS = 99;
    /** Os cultistas atacam a cada N noites. */
    public static final int RAID_INTERVAL = 3;

    private int nights;
    private long lastCountedDay = -1L;
    private boolean completed;
    private final Set<BlockPos> campfires = new HashSet<>();

    public static NightsData get(ServerLevel anyLevel) {
        return anyLevel.getServer().overworld().getDataStorage()
                .computeIfAbsent(NightsData::load, NightsData::new, NAME);
    }

    // ------------------------------------------------------------------ noites
    public int getNights() { return nights; }
    public long getLastCountedDay() { return lastCountedDay; }
    public boolean isCompleted() { return completed; }

    /** Inicia uma nova noite. Retorna o novo valor do contador. */
    public int beginNight(long dayIndex) {
        if (nights < MAX_NIGHTS) {
            nights++;
        }
        lastCountedDay = dayIndex;
        setDirty();
        return nights;
    }

    public void complete() {
        completed = true;
        setDirty();
    }

    public void setNights(int value, long currentDay) {
        nights = Math.max(0, Math.min(MAX_NIGHTS, value));
        lastCountedDay = currentDay;
        completed = false;
        setDirty();
    }

    public void reset() {
        nights = 0;
        lastCountedDay = -1L;
        completed = false;
        setDirty();
    }

    // ------------------------------------------------------------------ fogueiras
    public void addCampfire(BlockPos pos) {
        if (campfires.add(pos.immutable())) {
            setDirty();
        }
    }

    public void removeCampfire(BlockPos pos) {
        if (campfires.remove(pos)) {
            setDirty();
        }
    }

    public List<BlockPos> getCampfires() {
        return new ArrayList<>(campfires);
    }

    /** Fogueira valida mais proxima (ignora/limpa posicoes obsoletas). */
    @Nullable
    public BlockPos findNearestCampfire(ServerLevel level, BlockPos from, double maxDistance, boolean onlyLit) {
        BlockPos best = null;
        double bestDist = maxDistance * maxDistance;
        List<BlockPos> stale = null;

        for (BlockPos pos : campfires) {
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(ModBlocks.FOREST_CAMPFIRE.get())) {
                if (stale == null) stale = new ArrayList<>();
                stale.add(pos);
                continue;
            }
            if (onlyLit && !state.getValue(ForestCampfireBlock.LIT)) {
                continue;
            }
            double dist = pos.distSqr(from);
            if (dist <= bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        if (stale != null) {
            campfires.removeAll(stale);
            setDirty();
        }
        return best;
    }

    // ------------------------------------------------------------------ NBT
    public static NightsData load(CompoundTag tag) {
        NightsData data = new NightsData();
        data.nights = tag.getInt("Nights");
        data.lastCountedDay = tag.contains("LastCountedDay") ? tag.getLong("LastCountedDay") : -1L;
        data.completed = tag.getBoolean("Completed");
        for (long packed : tag.getLongArray("Campfires")) {
            data.campfires.add(BlockPos.of(packed));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Nights", nights);
        tag.putLong("LastCountedDay", lastCountedDay);
        tag.putBoolean("Completed", completed);
        tag.putLongArray("Campfires", campfires.stream().mapToLong(BlockPos::asLong).toArray());
        return tag;
    }
}
