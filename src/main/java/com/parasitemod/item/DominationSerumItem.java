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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;

public class DominationSerumItem extends Item {
    public DominationSerumItem() {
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
                // Purple domination particles
                for (int i = 0; i < 30; i++) {
                    double d0 = infected.getRandomX(1.0D);
                    double d1 = infected.getRandomY() + 0.5D;
                    double d2 = infected.getRandomZ(1.0D);
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                        d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }

                level.playSound(null, infected.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                    SoundSource.NEUTRAL, 1.0F, 0.7F);

                // UPSIDE: Don't cure - instead make infected friendly and powerful
                infected.setTarget(null); // Clear aggro
                infected.setPersistenceRequired(); // Don't despawn

                // Power up the infected ally
                infected.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 9999999, 1));
                infected.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 9999999, 0));
                infected.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 9999999, 0));

                // DOWNSIDE: Player takes poison damage from the domination link
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 1)); // 20 seconds poison II
                player.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0)); // 5 seconds wither

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                player.displayClientMessage(
                    Component.literal("§5Dominated! The infected is now your thrall... but you feel the corruption spreading."),
                    true
                );

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }
}
