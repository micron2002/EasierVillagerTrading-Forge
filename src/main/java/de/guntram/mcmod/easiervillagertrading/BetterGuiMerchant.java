package de.guntram.mcmod.easiervillagertrading;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class BetterGuiMerchant extends MerchantScreen implements AutoTrade {
    public BetterGuiMerchant(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void postButtonClick() {
        super.postButtonClick();
        if (Screen.hasControlDown()) return;
        slotClicked(null, 0, 0, ClickType.QUICK_MOVE);
        slotClicked(null, 1, 0, ClickType.QUICK_MOVE);
        trade(this.shopItem);
    }

    @Override
    public void trade(int tradeIndex) {
        MerchantOffers offers = menu.getOffers();
        if (tradeIndex < 0 || tradeIndex >= offers.size()) return;
        MerchantOffer offer = offers.get(tradeIndex);
        int count = 0;
        do {
            if (offer.isOutOfStock() || !inputsEmpty() ||
                    !hasItems(offer.getCostA()) || !hasItems(offer.getCostB()) ||
                    !canReceive(offer.getResult())) break;
            transact(offer);
            count++;
            if (hasShiftDown() == ConfigData.shiftSwapped || count >= ConfigData.tradeLimit) break;
        } while (true);
    }

    private boolean inputsEmpty() {
        return menu.getSlot(0).getItem().isEmpty()
                && menu.getSlot(1).getItem().isEmpty()
                && menu.getSlot(2).getItem().isEmpty();
    }

    private int inventoryStart() { return Math.max(0, menu.slots.size() - 36); }

    private boolean hasItems(ItemStack wanted) {
        int remaining = wanted.getCount();
        for (int i = inventoryStart(); i < menu.slots.size(); i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            if (same(wanted, stack)) remaining -= stack.getCount();
            if (remaining <= 0) return true;
        }
        return false;
    }

    private boolean canReceive(ItemStack output) {
        int remaining = output.getCount();
        for (int i = inventoryStart(); i < menu.slots.size(); i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            if (stack.isEmpty()) return true;
            if (same(output, stack)) remaining -= Math.max(0, stack.getMaxStackSize() - stack.getCount());
            if (remaining <= 0) return true;
        }
        return false;
    }

    private boolean same(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
    }

    private void transact(MerchantOffer offer) {
        int back0 = fill(0, offer.getCostA());
        int back1 = fill(1, offer.getCostB());
        placeResult(2, offer.getResult(), back0, back1);
        if (back0 >= 0) { click(0); click(back0); }
        if (back1 >= 0) { click(1); click(back1); }
        // Trigger server-side container synchronization after the client-side sequence.
        slotClicked(null, 0, 99, ClickType.SWAP);
    }

    private int fill(int target, ItemStack wanted) {
        if (wanted.isEmpty()) return -1;
        int remaining = wanted.getCount();
        for (int i = inventoryStart(); i < menu.slots.size(); i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            if (!same(wanted, stack)) continue;
            int before = remaining;
            remaining -= stack.getCount();
            click(i);
            click(target);
            if (remaining <= 0) return remaining < 0 ? i : -1;
            if (before == remaining) break;
        }
        return -1;
    }

    private void placeResult(int target, ItemStack output, int... forbidden) {
        int remaining = output.getCount();
        click(target);
        for (int i = inventoryStart(); i < menu.slots.size(); i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            if (same(output, stack) && stack.getCount() < stack.getMaxStackSize()) {
                remaining -= stack.getMaxStackSize() - stack.getCount();
                click(i);
                if (remaining <= 0) return;
            }
        }
        for (int i = inventoryStart(); i < menu.slots.size(); i++) {
            boolean blocked = false;
            for (int slot : forbidden) if (slot == i) blocked = true;
            if (!blocked && menu.getSlot(i).getItem().isEmpty()) { click(i); return; }
        }
    }

    private void click(int slot) {
        slotClicked(null, slot, 0, ClickType.PICKUP);
    }
}
