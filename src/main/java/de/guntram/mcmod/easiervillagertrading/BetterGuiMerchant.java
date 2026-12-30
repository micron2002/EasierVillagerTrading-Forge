package de.guntram.mcmod.easiervillagertrading;

import java.lang.reflect.Method;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import org.lwjgl.glfw.GLFW;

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

        long window = Minecraft.getInstance().getWindow().getWindow();
        boolean control = isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                || isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
        boolean shift = isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean repeat = shift != ConfigData.shiftSwapped;

        boolean handled = super.mouseClicked(event, doubleClick);
        if (control) {
            // Ctrl-click leaves the selected offer prepared in the payment slots.
            return handled;
        }

        trade(offerIndex, repeat);
        return true;
    }

    private static boolean isKeyDown(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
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

        // Vanilla's helper performs the repeated trade loop using synchronized
        // menu state. Invoke it once; it owns its internal termination checks.
        try {
            Method repeatMethod = MerchantScreen.class.getDeclaredMethod("tryRepeatTrade");
            repeatMethod.setAccessible(true);
            repeatMethod.invoke(this);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            // Keep the UI usable if Mojang changes the private helper in a later release.
            slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
        }
    }
}