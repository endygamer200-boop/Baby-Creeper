package com.example.friendlycreepers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, FriendlyCreepers.MODID);

    public static final RegistryObject<EntityType<TamedCreeper>> TAMED_CREEPER = ENTITY_TYPES.register(
            "tamed_creeper",
            () -> EntityType.Builder.of(TamedCreeper::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.7F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(FriendlyCreepers.MODID, "tamed_creeper").toString()));
}
