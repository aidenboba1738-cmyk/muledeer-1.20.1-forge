package com.example.muledeer;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.function.Supplier;

/** Uses vanilla sounds, so no sound files are needed. Swap these for custom events later if you want. */
public class ModSounds {
    public static final Supplier<SoundEvent> AMBIENT = () -> SoundEvents.GOAT_AMBIENT;
    public static final Supplier<SoundEvent> FAWN = () -> SoundEvents.GOAT_AMBIENT;
    public static final Supplier<SoundEvent> HURT = () -> SoundEvents.GOAT_HURT;
    public static final Supplier<SoundEvent> DEATH = () -> SoundEvents.GOAT_DEATH;
    public static final Supplier<SoundEvent> SNORT = () -> SoundEvents.HORSE_BREATHE;
    public static final Supplier<SoundEvent> RUT_CALL = () -> SoundEvents.GOAT_SCREAMING_AMBIENT;
    public static final Supplier<SoundEvent> ANTLER_CLASH = () -> SoundEvents.GOAT_RAM_IMPACT;
}
