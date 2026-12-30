package com.example.voicegroupradio;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(VoiceGroupRadio.MOD_ID)
public class VoiceGroupRadio {

    public static final String MOD_ID = "voicegroupradio";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> GROUP_RADIO =
            ITEMS.registerSimpleItem("group_radio", new Item.Properties().stacksTo(1));

    public VoiceGroupRadio(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(this::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> GroupAccess.onPlayerTick(event.getEntity()));
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientGroupLock.register();
        }
    }

    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(GROUP_RADIO.get());
        }
    }
}
