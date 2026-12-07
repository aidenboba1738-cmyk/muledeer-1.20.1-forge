package com.example.muledeer;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MuleDeerMod.MOD_ID);

    public static final RegistryObject<Item> ANTLER = ITEMS.register("mule_deer_antler",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> RAW_VENISON = ITEMS.register("raw_venison",
            () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(3).saturationMod(0.3F).meat().build())));

    public static final RegistryObject<Item> COOKED_VENISON = ITEMS.register("cooked_venison",
            () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(8).saturationMod(0.8F).meat().build())));

    public static final RegistryObject<Item> SPAWN_EGG = ITEMS.register("mule_deer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MULE_DEER, 0x8A6A4B, 0xEADFCB, new Item.Properties()));
}
