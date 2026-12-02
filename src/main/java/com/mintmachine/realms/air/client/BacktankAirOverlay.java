package com.mintmachine.realms.air.client;

import java.util.List;

import com.lightning.northstar.world.oxygen.NorthstarOxygen;
import com.mintmachine.realms.MintMachineRealms;
import com.mintmachine.realms.air.BacktankAir;
import com.simibubi.create.content.equipment.armor.BacktankUtil;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Backtank air left, shown like Northstar's suit oxygen (tank icon and time, right of the hotbar) whenever a sealed
 * suit would breathe from it: in the suit timer's place without a suit tank, one row above it with one.
 */
public final class BacktankAirOverlay implements LayeredDraw.Layer {
    private boolean off;

    public static void init(IEventBus modBus) {
        modBus.addListener(RegisterGuiLayersEvent.class, BacktankAirOverlay::registerLayer);
    }

    private static void registerLayer(RegisterGuiLayersEvent event) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MintMachineRealms.MOD_ID, "backtank_air");
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL, id, new BacktankAirOverlay());
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (off || mc.options.hideGui || player == null) {
            return;
        }
        try {
            List<ItemStack> tanks = BacktankAir.reserve(player);
            if (tanks.isEmpty()) {
                return;
            }
            int air = 0;
            for (ItemStack tank : tanks) {
                air += BacktankUtil.getAir(tank);
            }
            int x = graphics.guiWidth() / 2 + 95;
            int y = graphics.guiHeight() - (NorthstarOxygen.getOxygenTank(player).isEmpty() ? 40 : 58);
            int color = air <= 60 && air % 2 == 0 ? 0xFFFF5555 : 0xFFFFFFFF;
            graphics.renderItem(tanks.get(0), x, y);
            String time = StringUtil.formatTickDuration(Math.max(0, air - 1) * 20, 20f);
            graphics.drawString(mc.font, time, x + 18, y + 5, color);
        } catch (RuntimeException | LinkageError e) {
            off = true;
            MintMachineRealms.LOG.error("[Realms] Backtank air display switched off after an error", e);
        }
    }
}
