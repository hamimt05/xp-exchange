package com.example.xpexchange;

import com.example.xpexchange.trade.TradeEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(XpExchange.MODID)
public class XpExchange {
    public static final String MODID = "xpexchange";

    public XpExchange(FMLJavaModLoadingContext context) {
        ModRegistries.register(context.getModBusGroup());
        TradeEvents.register();
        BuildCreativeModeTabContentsEvent.BUS.addListener(XpExchange::addToTabs);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModRegistries.EXPERIENCE_TABLE_ITEM);
        }
    }
}
