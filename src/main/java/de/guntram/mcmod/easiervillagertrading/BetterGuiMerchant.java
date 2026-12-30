package de.guntram.mcmod.easiervillagertrading;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;

/**
 * Adds EasierVillagerTrading shortcuts to the Minecraft 26.4 merchant screen.
 *
 * Shift-click is deliberately delegated to vanilla MerchantScreen. Minecraft
 * 26.4 already implements repeat trading there; invoking its private helper
 * again after super.mouseClicked would run the repeat logic twice.
 */
public class BetterGuiMerchant extends MerchantScreen implements AutoTrade {
    private static final String TRADE_BUTTON_CLASS = "TradeOfferButton";

    public BetterGuiMerchant(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int offerIndex = getClickedOfferIndex(event.x(), event.y());
        if (offerIndex < 0) {
            return super.mouseClicked(event, doubleClick);
        }

        int modifiers = event.modifiers();
        boolean control = (modifiers & InputConstants.MOD_CONTROL) != 0;
        boolean shift = (modifiers & InputConstants.MOD_SHIFT) != 0;

        // Let vanilla select the offer and handle Shift-click repeat trading.
        boolean handled = super.mouseClicked(event, doubleClick);

        // Ctrl-click only prepares/selects the offer; it must not take the output.
        if (control || shift) {
            return handled;
        }

        // A plain click performs exactly one trade after the offer is selected.
        trade(offerIndex);
        return true;
    }

    private int getClickedOfferIndex(double mouseX, double mouseY) {
        int index = 0;
        for (GuiEventListener child : children()) {
            if (child.getClass().getSimpleName().equals(TRADE_BUTTON_CLASS)) {
                if (child instanceof AbstractWidget widget && widget.isMouseOver(mouseX, mouseY)) {
                    return index;
                }
                index++;
            }
        }
        return -1;
    }

    @Override
    public void trade(int tradeIndex) {
        if (tradeIndex < 0 || tradeIndex >= menu.getOffers().size()) {
            return;
        }
        slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
    }
}
