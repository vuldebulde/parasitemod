package com.parasitemod.infection;

import com.parasitemod.ParasiteMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class InfectionDataProvider implements ICapabilityProvider, ICapabilitySerializable<CompoundTag> {

    public static final Capability<InfectionData> INFECTION_DATA = CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation IDENTIFIER = new ResourceLocation(ParasiteMod.MOD_ID, "infection_data");

    private final InfectionData infectionData = new InfectionData();
    private final LazyOptional<InfectionData> optional = LazyOptional.of(() -> infectionData);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == INFECTION_DATA) {
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return infectionData.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        infectionData.deserializeNBT(nbt);
    }

    public void invalidate() {
        optional.invalidate();
    }
}
