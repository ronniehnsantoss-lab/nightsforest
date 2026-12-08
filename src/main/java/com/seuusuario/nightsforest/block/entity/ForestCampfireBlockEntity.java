package com.seuusuario.nightsforest.block.entity;

import com.seuusuario.nightsforest.block.ForestCampfireBlock;
import com.seuusuario.nightsforest.entity.AbstractForestAlly;
import com.seuusuario.nightsforest.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ForestCampfireBlockEntity extends BlockEntity {
    public static final int MAX_FUEL = 24000;          // 20 min
    public static final double HEAL_RADIUS = 12.0D;

    private int fuel;

    public ForestCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOREST_CAMPFIRE.get(), pos, state);
    }

    /** Duracao (em ticks) que o item adiciona. 0 = nao e combustivel valido. */
    public static int getFuelValue(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(ItemTags.LOGS_THAT_BURN)) return 3600;
        if (stack.is(ItemTags.PLANKS)) return 900;
        if (stack.is(ItemTags.COALS)) return 4800;
        return 0;
    }

    public int getFuel() {
        return fuel;
    }

    public boolean addFuel(int ticks) {
        if (fuel >= MAX_FUEL) return false;
        fuel = Math.min(MAX_FUEL, fuel + ticks);
        setChanged();
        return true;
    }

    /** Usado pelos Cultistas para apagar a fogueira. */
    public void drainFuel(int ticks) {
        fuel = Math.max(0, fuel - ticks);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ForestCampfireBlockEntity be) {
        if (be.fuel > 0) {
            be.fuel--;
        }
        boolean shouldBeLit = be.fuel > 0;
        if (state.getValue(ForestCampfireBlock.LIT) != shouldBeLit) {
            level.setBlock(pos, state.setValue(ForestCampfireBlock.LIT, shouldBeLit), Block.UPDATE_ALL);
        }
        if (shouldBeLit && level instanceof ServerLevel serverLevel && level.getGameTime() % 40L == 0L) {
            be.healAllies(serverLevel, pos);
        }
        if (level.getGameTime() % 200L == 0L) {
            be.setChanged();
        }
    }

    /** Aliados domesticados proximos ganham Regeneracao II enquanto a fogueira estiver acesa. */
    private void healAllies(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(HEAL_RADIUS);
        for (AbstractForestAlly ally : level.getEntitiesOfClass(AbstractForestAlly.class, area,
                a -> a.isTame() && a.isAlive() && a.getHealth() < a.getMaxHealth())) {
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, true, false));
            level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + ally.getBbHeight() + 0.3D, ally.getZ(),
                    1, 0.3D, 0.1D, 0.3D, 0.0D);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Fuel", fuel);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        fuel = tag.getInt("Fuel");
    }
}
