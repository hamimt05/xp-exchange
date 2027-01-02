package com.example.xpexchange.client;

import com.example.xpexchange.XpExchange;
import com.example.xpexchange.menu.TradeMenu;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

/** Client only: links the trading menu to its screen. The screen's id matches the menu's id. */
public final class ClientSetup {
    public static void register(BusGroup bus) {
        DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> screens =
                DeferredRegister.create(ClientRegistries.MENU_SCREEN, XpExchange.MODID);
        screens.register("trading", () -> (MenuScreens.ScreenConstructor<TradeMenu, TradeScreen>) TradeScreen::new);
        screens.register(bus);
    }

    private ClientSetup() {}
}
