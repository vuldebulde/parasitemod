package com.parasitemod.item;

import com.parasitemod.core.init.ModEntities;
import com.parasitemod.world.structure.BossArenaBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BossSummoningAltarItem extends Item {
    private final BossType bossType;

    public enum BossType {
        NEST_TITAN("Nest Titan", ModEntities.NEST_TITAN),
        NIGHTMARE_BURROWER("Nightmare Burrower", ModEntities.NIGHTMARE_BURROWER),
        CRUSHER("The Crusher", ModEntities.CRUSHER),
        OVERMIND("THE OVERMIND", ModEntities.OVERMIND);

        private final String displayName;
        private final EntityType<?> entityType;

        BossType(String displayName, Object entityType) {
            this.displayName = displayName;
            this.entityType = (EntityType<?>) entityType;
        }

        public String getDisplayName() {
            return displayName;
        }

        public EntityType<?> getEntityType() {
            return entityType;
        }
    }

    public BossSummoningAltarItem(BossType bossType) {
        super(new Item.Properties().stacksTo(1));
        this.bossType = bossType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        BlockPos clickedPos = context.getClickedPos();
        BlockPos arenaCenter = clickedPos.above(5); // Build arena slightly above ground

        // Play dramatic sound
        level.playSound(null, clickedPos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.5F);

        // Build the arena
        context.getPlayer().displayClientMessage(
            Component.literal("Building boss arena..."),
            true
        );

        BossArenaBuilder.buildArena(serverLevel, arenaCenter);

        // Wait a moment, then spawn the boss
        serverLevel.getServer().tell(new net.minecraft.server.TickTask(
            serverLevel.getServer().getTickCount() + 40, // 2 seconds delay
            () -> {
                // Spawn boss on central platform
                BlockPos bossSpawnPos = arenaCenter.above(4);
                Entity boss = bossType.getEntityType().spawn(
                    serverLevel,
                    bossSpawnPos,
                    MobSpawnType.TRIGGERED
                );

                if (boss != null) {
                    // Play boss spawn sound
                    level.playSound(null, bossSpawnPos, SoundEvents.ENDER_DRAGON_GROWL,
                        SoundSource.HOSTILE, 2.0F, 0.5F);

                    context.getPlayer().displayClientMessage(
                        Component.literal("§c§l" + bossType.getDisplayName() + " has awakened!"),
                        true
                    );

                    // Consume the altar item
                    context.getItemInHand().shrink(1);
                }
            }
        ));

        return InteractionResult.SUCCESS;
    }
}
