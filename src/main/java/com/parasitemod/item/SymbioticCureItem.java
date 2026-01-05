package com.parasitemod.item;

import com.parasitemod.entity.InfectedHumanoidEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;

public class SymbioticCureItem extends Item {
    public SymbioticCureItem() {
        super(new Item.Properties().stacksTo(8));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (target instanceof InfectedHumanoidEntity infected) {
            Level level = infected.level();

            if (level instanceof ServerLevel serverLevel) {
                // Spawn green particles
                for (int i = 0; i < 30; i++) {
                    double d0 = infected.getRandomX(1.0D);
                    double d1 = infected.getRandomY() + 0.5D;
                    double d2 = infected.getRandomZ(1.0D);
                    serverLevel.sendParticles(ParticleTypes.COMPOSTER,
                        d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }

                level.playSound(null, infected.blockPosition(), SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.NEUTRAL, 1.0F, 1.2F);

                // Cure the infected
                Villager villager = EntityType.VILLAGER.create(level);
                if (villager != null) {
                    villager.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                        infected.getYRot(), infected.getXRot());
                    infected.discard();
                    level.addFreshEntity(villager);

                    // UPSIDE: Give player powerful long-lasting buffs
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 1)); // 2 min regen II
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 1)); // 2 min strength II
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0)); // 2 min resistance I

                    // DOWNSIDE: Constant hunger effect (symbiote needs food)
                    player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 2400, 1)); // 2 min hunger II

                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }

                    player.displayClientMessage(
                        Component.literal("§aCured! You feel the symbiote's power... and its hunger."),
                        true
                    );

                    return InteractionResult.SUCCESS;
                }
            }
        }

        return InteractionResult.PASS;
    }
}
