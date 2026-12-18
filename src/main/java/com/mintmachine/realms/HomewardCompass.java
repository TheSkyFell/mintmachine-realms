package com.mintmachine.realms;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The Homeward Compass (an item of the pack's KubeJS scripts; recipe in kubejs/data/kubejs/recipe/portals/): from
 * anywhere in the Deep Ocean, the Sky Islands, the Caving Dimension, the Steamworks Realm, the Twilight Forest, the
 * Aether or the Undergarden, back to where you left from, or to the Overworld's spawn if that isn't known. Was
 * mintmachine_portal_travel.js. The refusal elsewhere lists all seven, so it goes to chat, where it wraps (1.3.1; it
 * was on the action bar).
 */
final class HomewardCompass {
    private HomewardCompass() {}

    static final int COOLDOWN = 60;

    static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !Realm.HOMEWARD_COMPASS.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            return;
        }
        if (!Realm.isAway(player.level())) {
            player.displayClientMessage(Component.literal("The needle only moves in " + Realm.awayNames() + ".")
                    .withStyle(ChatFormatting.RED), false);
            return;
        }
        player.getCooldowns().addCooldown(stack.getItem(), COOLDOWN);
        ReturnPoint.Point p = ReturnPoint.get(player);
        ResourceLocation dim = p == null ? null : ResourceLocation.tryParse(p.dimension());
        ServerLevel level = dim == null ? null : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
        if (level != null) {
            player.teleportTo(level, p.x(), p.y(), p.z(), player.getYRot(), player.getXRot());
        } else {
            ServerLevel overworld = player.server.overworld();
            BlockPos s = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, player.getYRot(), player.getXRot());
        }
        player.resetFallDistance();
        player.setPortalCooldown();
    }
}
