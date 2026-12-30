package de.guntram.mcmod.easiervillagertrading;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;

/**
 * EasierVillagerTrading shortcuts for Minecraft 26.4.
 */
public class BetterGuiMerchant extends MerchantScreen implements AutoTrade {
    private static final Field SELECTED_OFFER_FIELD = findSelectedOfferField();

    private int autoTradeOffer = -1;
    private int autoTradeRemaining;
    private int autoTradeWait;
    private int autoTradeEmptyChecks;

    public BetterGuiMerchant(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private static Field findSelectedOfferField() {
        // The selected offer is the only non-static int field in
        // MerchantScreen in 26.4. Locate it by type so runtime name
        // remapping does not break the lookup.
        for (Field field : MerchantScreen.class.getDeclaredFields()) {
            if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
                try {
                    field.setAccessible(true);
                    return field;
                } catch (RuntimeException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private int getSelectedOfferIndex() {
        if (SELECTED_OFFER_FIELD == null) {
            return -1;
        }
        try {
            return SELECTED_OFFER_FIELD.getInt(this);
        } catch (IllegalAccessException | RuntimeException exception) {
            return -1;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int modifiers = event.modifiers();
        boolean control = (modifiers & InputConstants.MOD_CONTROL) != 0;
        boolean shift = (modifiers & InputConstants.MOD_SHIFT) != 0;

        boolean clickedOfferList = isInsideOfferList(event.x(), event.y());
        boolean handled = super.mouseClicked(event, doubleClick);

        if (!clickedOfferList || control) {
            return handled;
        }

        int offerIndex = getSelectedOfferIndex();
        if (offerIndex < 0 || offerIndex >= menu.getOffers().size()) {
            return handled;
        }

        if (shift) {
            startAutoTrade(offerIndex);
            return true;
        }

        stopAutoTrade();
        trade(offerIndex);
        return true;
    }

    private boolean isInsideOfferList(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos;
        double y = mouseY - this.topPos;
        // The 26.4 merchant offer list occupies the left 88px and seven
        // 20px rows, beginning 18px below the top of the menu.
        return x >= 5.0 && x < 93.0 && y >= 18.0 && y < 158.0;
    }

    private void startAutoTrade(int offerIndex) {
        this.autoTradeOffer = offerIndex;
        this.autoTradeRemaining = Math.max(1, ConfigData.tradeLimit);
        this.autoTradeWait = 0;
        this.autoTradeEmptyChecks = 0;
    }

    private void stopAutoTrade() {
        this.autoTradeOffer = -1;
        this.autoTradeRemaining = 0;
        this.autoTradeWait = 0;
        this.autoTradeEmptyChecks = 0;
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        if (autoTradeOffer < 0) {
            return;
        }
        if (autoTradeOffer >= menu.getOffers().size()
                || menu.getOffers().get(autoTradeOffer).isOutOfStock()
                || autoTradeRemaining <= 0) {
            stopAutoTrade();
            return;
        }

        if (autoTradeWait > 0) {
            autoTradeWait--;
            return;
        }

        // Take one completed trade. Waiting a couple of client ticks between
        // clicks lets the server synchronize the merchant inventory/result.
        if (!menu.getSlot(2).getItem().isEmpty()) {
            slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
            autoTradeRemaining--;
            autoTradeWait = 2;
            autoTradeEmptyChecks = 0;
            return;
        }

        // No result yet: ask the menu to refill the payment slots from the
        // player's inventory for the selected offer.
        menu.setSelectionHint(autoTradeOffer);
        menu.tryMoveItems(autoTradeOffer);
        autoTradeWait = 2;

        autoTradeEmptyChecks++;
        if (autoTradeEmptyChecks >= 4) {
            stopAutoTrade();
        }
    }

    @Override
    public void trade(int tradeIndex) {
        if (tradeIndex < 0 || tradeIndex >= menu.getOffers().size()) {
            return;
        }
        slotClicked(null, 2, 0, ContainerInput.QUICK_MOVE);
    }
}
