package com.dgr;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod(modid = DGR.ID, name = "DGR", version = "0.2", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = DGR.ID)
public class DGR {
    public static final String ID = "dgr";

    @Mod.Instance(ID)
    public static DGR instance;

    @SidedProxy(clientSide = "com.dgr.client.ClientProxy", serverSide = "com.dgr.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        proxy.preInit();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        Chamada.limpar();
        e.registerServerCommand(new CommandDGR());
    }

    @SubscribeEvent
    public static void entidades(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityBartender.class)
                .id(new ResourceLocation(ID, "vesna"), 0)
                .name(ID + ".vesna")
                .tracker(64, 3, true)
                .egg(0x1F6F78, 0xC9D6E8)
                .build());
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityPortal.class)
                .id(new ResourceLocation(ID, "portal"), 1)
                .name(ID + ".portal")
                .tracker(64, 10, false)
                .build());
    }
}
