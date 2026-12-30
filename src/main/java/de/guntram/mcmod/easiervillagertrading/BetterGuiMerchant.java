package de.guntram.mcmod.easiervillagertrading;

import java.lang.reflect.Method;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;

/**
 * Adds EasierVillagerTrading shortcuts to the 26.4 merchant screen.
 * Vanilla handles offer selection and payment-slot preparation.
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

        boolean control = Screen.hasControlDown();
        boolean repeat = Screen.hasShiftDown() != ConfigData.shiftSwapped;
        boolean handled = super.mouseClicked(event, doubleClick);

        // Ctrl-click leaves the selected offer prepared in the payment slots.
        if (control) {
            return handled;
        }

        trade(offerIndex, repeat);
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
        trade(tradeIndex, false);
    }

    private void trade(int tradeIndex, boolean repeat) {
        if (tradeIndex < 0 || tradeIndex >= menu.getOffers().size()) {
            return;
        }

        if (!repeat) {
            slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
            return;
        }

        // Reuse the current vanilla screen's repeat helper. This avoids sending
        // a burst of client-side clicks before the server has synchronized slots.
        try {
            Method repeatMethod = MerchantScreen.class.getDeclaredMethod("tryRepeatTrade");
            repeatMethod.setAccessible(true);
            for (int i = 0; i < Math.max(1, ConfigData.tradeLimit); i++) {
                Object result = repeatMethod.invoke(this);
                if (!(result instanceof Boolean successful) || !successful) {
                    break;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            // Keep the UI usable if Mojang changes the private helper in a later release.
            slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
        }
    }
}