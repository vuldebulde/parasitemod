package com.parasitemod.hivemind;

import com.parasitemod.ParasiteMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Event handler for Hive Mind tick updates
 */
@Mod.EventBusSubscriber(modid = ParasiteMod.MOD_ID)
public class HiveMindEventHandler {

    /**
     * Tick the hive mind AI system
     */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        // Tick hive mind for each dimension
        event.getServer().getAllLevels().forEach(level -> {
            if (level instanceof ServerLevel serverLevel) {
                ParasiteHiveMind hiveMind = ParasiteHiveMind.get(serverLevel);
                hiveMind.tick(serverLevel);
            }
        });
    }
}
