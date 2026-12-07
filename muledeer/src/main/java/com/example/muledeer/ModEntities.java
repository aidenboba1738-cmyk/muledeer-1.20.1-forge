package com.example.muledeer;

import com.example.muledeer.entity.MuleDeerEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MuleDeerMod.MOD_ID);

    public static final RegistryObject<EntityType<MuleDeerEntity>> MULE_DEER = ENTITIES.register("mule_deer",
            () -> EntityType.Builder.of(MuleDeerEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.5F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(MuleDeerMod.MOD_ID, "mule_deer").toString()));
}
