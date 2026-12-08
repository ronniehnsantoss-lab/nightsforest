package com.seuusuario.nightsforest.entity;

import com.seuusuario.nightsforest.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Base de todos os aliados da floresta (Cervo, Coruja, Carneiro, Morcego, Gato).
 *
 * - Nunca atacam jogadores.
 * - Domesticaveis com o item de domesticacao (Ingredient) ou Bandagem.
 * - Clique direito do dono: alimenta/cura ou alterna sentar/seguir.
 * - Defendem o dono contra mobs hostis (Enemy) ao alcance.
 * - Regeneram mais rapido perto da Fogueira (ver ForestCampfireBlockEntity).
 */
public abstract class AbstractForestAlly extends TamableAnimal {
    protected static final double THREAT_RANGE_SQR = 24.0D * 24.0D;

    protected AbstractForestAlly(EntityType<? extends AbstractForestAlly> type, Level level) {
        super(type, level);
    }

    // ------------------------------------------------------------------ configuracao por especie
    protected abstract Ingredient getTameIngredient();

    protected abstract double getWildMaxHealth();

    protected abstract double getTamedMaxHealth();

    public boolean isTameItem(ItemStack stack) {
        return !stack.isEmpty() && (getTameIngredient().test(stack) || stack.is(ModItems.BANDAGE.get()));
    }

    // ------------------------------------------------------------------ IA de defesa
    /** Alvo que ameaca o dono? Subclasses podem restringir/ampliar. */
    protected boolean isThreat(LivingEntity candidate) {
        if (!isTame() || isOrderedToSit() || !(candidate instanceof Enemy) || candidate instanceof Creeper) {
            return false;
        }
        LivingEntity owner = getOwner();
        return owner != null && candidate.distanceToSqr(owner) <= THREAT_RANGE_SQR;
    }

    /** Chame no fim de registerGoals(). */
    protected void registerAllyTargetGoals() {
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::isThreat));
    }

    /** Aliados jamais atacam jogadores. */
    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof Player) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target == owner || target instanceof Player) return false;
        if (target instanceof TamableAnimal pet && pet.isTame()) return false;
        return !(target instanceof Creeper) || this.attacksCreepers();
    }

    protected boolean attacksCreepers() {
        return false;
    }

    // ------------------------------------------------------------------ domesticacao
    @Override
    public void setTame(boolean tame) {
        super.setTame(tame);
        // Nao mexe na vida atual (setTame tambem roda ao carregar NBT).
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(tame ? getTamedMaxHealth() : getWildMaxHealth());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (this.level().isClientSide) {
            boolean consumes = isTame() ? isOwnedBy(player) : isTameItem(stack);
            return consumes ? InteractionResult.CONSUME : InteractionResult.PASS;
        }

        if (isTame()) {
            if (!isOwnedBy(player)) {
                return InteractionResult.PASS;
            }
            if (isTameItem(stack) && getHealth() < getMaxHealth()) {
                float amount = 2.0F;
                if (stack.is(ModItems.BANDAGE.get())) {
                    amount = 8.0F;
                } else {
                    FoodProperties food = stack.getFoodProperties(this);
                    if (food != null) amount = Math.max(2.0F, food.getNutrition());
                }
                heal(amount);
                playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                return InteractionResult.SUCCESS;
            }
            InteractionResult result = super.mobInteract(player, hand);
            if (!result.consumesAction()) {
                setOrderedToSit(!isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                setTarget(null);
                return InteractionResult.SUCCESS;
            }
            return result;
        }

        if (isTameItem(stack)) {
            boolean guaranteed = stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)
                    || stack.is(ModItems.BANDAGE.get());
            if (!player.getAbilities().instabuild) stack.shrink(1);

            if (guaranteed || this.random.nextInt(3) == 0) {
                tame(player);
                setHealth(getMaxHealth());
                this.navigation.stop();
                setTarget(null);
                setOrderedToSit(false); // ja segue o jogador
                this.level().broadcastEntityEvent(this, (byte) 7);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    // ------------------------------------------------------------------ sem reproducao
    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }
}
