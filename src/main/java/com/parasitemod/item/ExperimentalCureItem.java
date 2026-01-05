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

public class ExperimentalCureItem extends Item {
    public ExperimentalCureItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (target instanceof InfectedHumanoidEntity infected) {
            Level level = infected.level();

            // Works on any mutation tier (UPSIDE: More powerful than basic cure)
            if (level instanceof ServerLevel serverLevel) {
                // Spawn particles
                for (int i = 0; i < 20; i++) {
                    double d0 = infected.getRandomX(1.0D);
                    double d1 = infected.getRandomY() + 0.5D;
                    double d2 = infected.getRandomZ(1.0D);
                    serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }

                // Play sound
                level.playSound(null, infected.blockPosition(), SoundEvents.BREWING_STAND_BREW,
                    SoundSource.NEUTRAL, 1.0F, 0.8F);

                // Spawn cured villager
                Villager villager = EntityType.VILLAGER.create(level);
                if (villager != null) {
                    villager.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                        infected.getYRot(), infected.getXRot());
                    infected.discard();
                    level.addFreshEntity(villager);

                    // DOWNSIDE: Give player severe debuffs
                    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 1)); // 30 seconds weakness II
                    player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 2)); // 30 seconds hunger III
                    player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0)); // 10 seconds nausea

                    // Consume item
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }

                    player.displayClientMessage(
                        Component.literal("§eCured! But you feel the experimental side effects..."),
                        true
                    );

                    return InteractionResult.SUCCESS;
                }
            }
        }

        return InteractionResult.PASS;
    }
}
