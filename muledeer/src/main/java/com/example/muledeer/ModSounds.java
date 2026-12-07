package com.example.muledeer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MuleDeerMod.MOD_ID);

    public static final RegistryObject<SoundEvent> AMBIENT = reg("mule_deer_ambient");
    public static final RegistryObject<SoundEvent> FAWN = reg("mule_deer_fawn");
    public static final RegistryObject<SoundEvent> HURT = reg("mule_deer_hurt");
    public static final RegistryObject<SoundEvent> DEATH = reg("mule_deer_death");
    public static final RegistryObject<SoundEvent> SNORT = reg("mule_deer_snort");
    public static final RegistryObject<SoundEvent> RUT_CALL = reg("mule_deer_rut_call");
    public static final RegistryObject<SoundEvent> ANTLER_CLASH = reg("antler_clash");

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MuleDeerMod.MOD_ID, name)));
    }
}
