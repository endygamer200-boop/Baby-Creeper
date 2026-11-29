package com.example.friendlycreepers;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(FriendlyCreepers.MODID)
public class FriendlyCreepers {
    public static final String MODID = "friendlycreepers";

    public FriendlyCreepers() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        MinecraftForge.EVENT_BUS.register(new CreeperEvents());
    }
}
