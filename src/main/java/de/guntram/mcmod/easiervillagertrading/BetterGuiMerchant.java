package de.guntram.mcmod.easiervillagertrading;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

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
 * EasierVillagerTrading shortcuts for Minecraft 26.4.
 */
public class BetterGuiMerchant extends MerchantScreen implements AutoTrade {
    private static final String TRADE_BUTTON_CLASS = "TradeOfferButton";
    private static final Method REPEAT_TRADE_METHOD = findRepeatTradeMethod();
    private int lastClickedOfferIndex = -1;

    public BetterGuiMerchant(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private static Method findRepeatTradeMethod() {
        try {
            Method method = MerchantScreen.class.getDeclaredMethod("tryRepeatTrade");
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int offerIndex = getClickedOfferIndex(event.x(), event.y());
        if (offerIndex < 0) {
            return super.mouseClicked(event, doubleClick);
        }

        lastClickedOfferIndex = offerIndex;
        int modifiers = event.modifiers();
        boolean control = (modifiers & InputConstants.MOD_CONTROL) != 0;
        boolean shift = (modifiers & InputConstants.MOD_SHIFT) != 0;

        // Vanilla click selects the offer and moves its ingredients into the menu.
        boolean handled = super.mouseClicked(event, doubleClick);

        // Ctrl-click prepares the offer but intentionally does not take the result.
        if (control) {
            return handled;
        }

        if (shift) {
            // 26.4 has a private vanilla repeat routine. Run it after selecting
            // the offer so its normal stock/material/limit checks remain intact.
            invokeRepeatTradeSafely();
            return true;
        }

        trade(offerIndex);
        return true;
    }

    private void invokeRepeatTradeSafely() {
        if (REPEAT_TRADE_METHOD == null) {
            // Safe fallback: perform one trade rather than crash the client.
            trade(lastClickedOfferIndex);
            return;
        }
        try {
            REPEAT_TRADE_METHOD.invoke(this);
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException exception) {
            // Avoid crashing the game if the target implementation changes.
            trade(menu.getSelectedIndex());
        }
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
