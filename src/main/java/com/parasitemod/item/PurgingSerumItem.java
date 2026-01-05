package com.parasitemod.item;

import com.parasitemod.entity.InfectedHumanoidEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;

public class PurgingSerumItem extends Item {
    public PurgingSerumItem() {
        super(new Item.Properties().stacksTo(4));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (target instanceof InfectedHumanoidEntity infected) {
            Level level = infected.level();

            // UPSIDE: Works on ANY tier, even TRANSFORMED (most powerful cure)
            if (level instanceof ServerLevel serverLevel) {
                // Dramatic particle effect
                for (int i = 0; i < 50; i++) {
                    double d0 = infected.getRandomX(1.5D);
                    double d1 = infected.getRandomY() + 0.5D;
                    double d2 = infected.getRandomZ(1.5D);
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                        d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }

                level.playSound(null, infected.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                    SoundSource.NEUTRAL, 0.5F, 1.5F);

                // Higher chance to spawn iron golem (reward for using expensive cure)
                LivingEntity cured;
                if (infected.getRandom().nextFloat() < 0.3f) {
                    IronGolem golem = EntityType.IRON_GOLEM.create(level);
                    golem.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                        infected.getYRot(), infected.getXRot());
                    golem.setPlayerCreated(true);
                    cured = golem;
                } else {
                    Villager villager = EntityType.VILLAGER.create(level);
                    villager.moveTo(infected.getX(), infected.getY(), infected.getZ(),
                        infected.getYRot(), infected.getXRot());
                    cured = villager;
                }

                infected.discard();
                level.addFreshEntity(cured);

                // DOWNSIDE: Severely damages the player (purging is painful)
                player.hurt(player.damageSources().magic(), 10.0F); // 5 hearts damage
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT,
                    SoundSource.PLAYERS, 1.0F, 0.8F);

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                player.displayClientMessage(
                    Component.literal("§cCured! The purging process was agonizing..."),
                    true
                );

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }
}
