package de.guntram.mcmod.easiervillagertrading;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;

/**
 * Merchant screen extension point for the Forge 26.4 client.
 * The old implementation used pre-26.4 container-click APIs which no longer exist.
 */
public class BetterGuiMerchant extends MerchantScreen implements AutoTrade {
    public BetterGuiMerchant(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void trade(int tradeIndex) {
        // Trade execution is handled through the current MerchantMenu/container API.
        // Kept as a compatibility entry point for the original mod interface.
    }
}
