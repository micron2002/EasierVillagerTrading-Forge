package de.guntram.mcmod.easiervillagertrading.event;

import de.guntram.mcmod.easiervillagertrading.BetterGuiMerchant;
import de.guntram.mcmod.easiervillagertrading.EasierVillagerTrading;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EasierVillagerTrading.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class OpenGuiEvent {
    private OpenGuiEvent() {}

    @SubscribeEvent
    public static void openGui(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof MerchantScreen original
                && !(original instanceof BetterGuiMerchant)) {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                event.setNewScreen(new BetterGuiMerchant(
                        original.getMenu(), player.getInventory(), original.getTitle()));
            }
        }
    }
}
