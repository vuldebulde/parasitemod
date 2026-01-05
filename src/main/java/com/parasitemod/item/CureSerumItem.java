package com.parasitemod.item;

import com.parasitemod.entity.InfectedHumanoidEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

public class CureSerumItem extends Item {
    public CureSerumItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Check if the target is an Infected Humanoid
        if (target instanceof InfectedHumanoidEntity infectedEntity) {
            return cureInfectedHumanoid(stack, player, infectedEntity, hand);
        }

        return InteractionResult.PASS;
    }

    private InteractionResult cureInfectedHumanoid(ItemStack stack, Player player, InfectedHumanoidEntity infected, InteractionHand hand) {
        Level level = infected.level();

        // Don't cure if mutation tier is too high
        if (infected.getMutationTier().ordinal() >= InfectedHumanoidEntity.MutationTier.TRANSFORMED.ordinal()) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                    Component.literal("The infection is too advanced to cure!"),
                    true
                );
            }
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel serverLevel) {
            // Spawn particles
            for (int i = 0; i < 30; i++) {
                double d0 = infected.getRandomX(1.0D);
                double d1 = infected.getRandomY() + 0.5D;
                double d2 = infected.getRandomZ(1.0D);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            // Play sound
            level.playSound(null, infected.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE,
                SoundSource.NEUTRAL, 1.0F, 1.0F);

            // Spawn cured entity based on what the infected was
            LivingEntity curedEntity = null;

            // Check what the infected humanoid was originally (based on model/texture)
            // For now, we'll spawn a villager as default
            // You can enhance this by adding NBT data to track original entity type
            if (infected.getRandom().nextBoolean()) {
                Villager villager = EntityType.VILLAGER.create(level);
                if (villager != null) {
                    villager.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                        infected.getYRot(), infected.getXRot());
                    curedEntity = villager;
                }
            } else {
                // Sometimes spawn an iron golem as a "reward" for curing
                if (infected.getRandom().nextFloat() < 0.1f) {
                    IronGolem golem = EntityType.IRON_GOLEM.create(level);
                    if (golem != null) {
                        golem.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                            infected.getYRot(), infected.getXRot());
                        golem.setPlayerCreated(true);
                        curedEntity = golem;
                    }
                } else {
                    Villager villager = EntityType.VILLAGER.create(level);
                    if (villager != null) {
                        villager.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                            infected.getYRot(), infected.getXRot());
                        curedEntity = villager;
                    }
                }
            }

            if (curedEntity != null) {
                // Remove the infected entity
                infected.discard();

                // Add the cured entity
                level.addFreshEntity(curedEntity);

                // Play success sound
                level.playSound(null, curedEntity.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                    SoundSource.NEUTRAL, 0.5F, 1.0F);

                // Consume the serum
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                // Show success message
                player.displayClientMessage(
                    Component.literal("The infected humanoid has been cured!"),
                    true
                );

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.FAIL;
    }
}
