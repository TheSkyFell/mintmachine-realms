package com.mintmachine.realms.air;

import java.util.List;

import com.lightning.northstar.world.oxygen.NorthstarOxygen;
import com.mintmachine.realms.MintMachineRealms;
import com.simibubi.create.content.equipment.armor.BacktankUtil;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/**
 * Space suits and Create's backtanks (1.2.0). Northstar Redux 0.6.6 lets a player breathe somewhere airless only when
 * all four armour pieces are in #northstar:oxygen_sealing and the oxygen source among them (#northstar:oxygen_sources,
 * the space suit chestpiece) still holds oxygen. This adds one more source: once the suit's own oxygen is used up, or
 * when the sealed armour has no oxygen source at all (Create's netherite diving gear), the player breathes from the air
 * in a Create backtank, worn on the chest or in a Curios slot (the pack's Air Tank slot). It takes 1 air a second, the
 * rate of the suit and of Create's diving helmet underwater, emptiest tank first, and Create's own "air low" and "out
 * of air" warnings apply. The armour must still seal and the suit's tank is always used first. Northstar keeps a
 * placed backtank from filling where there's no air (except inside a sealer's room, which it drains), so backtanks
 * refill at a base.
 */
public final class BacktankAir {
    static final TagKey<Item> SEALING = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("northstar", "oxygen_sealing"));
    static final TagKey<Item> SOURCES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("northstar", "oxygen_sources"));

    private static volatile boolean off;

    private BacktankAir() {}

    /**
     * Run first in Northstar's breathe handler. True when the player breathes from a backtank this tick; Northstar's
     * handler is then skipped (it would otherwise hurt them for having no oxygen).
     */
    public static boolean breathe(LivingBreatheEvent event) {
        if (off || !(event.getEntity() instanceof Player player)) {
            return false;
        }
        try {
            List<ItemStack> tanks = inUse(player);
            if (tanks.isEmpty()) {
                return false;
            }
            event.setCanBreathe(true);
            Level level = player.level();
            if (!level.isClientSide && level.getGameTime() % 20 == 0) {
                BacktankUtil.consumeAir(player, tanks.get(0), 1);
            }
            return true;
        } catch (RuntimeException | LinkageError e) {
            off = true;
            MintMachineRealms.LOG.error("[Realms] Backtank air for space suits switched off after an error", e);
            return false;
        }
    }

    /** The backtanks the player is breathing from right now: empty whenever Northstar's own rules decide. */
    public static List<ItemStack> inUse(Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return List.of();
        }
        Level level = player.level();
        if (NorthstarOxygen.hasOxygen(level, player.getEyePosition())) {
            return List.of();
        }
        ItemStack source = sealedSource(player);
        if (source == null) {
            return List.of();
        }
        if (!source.isEmpty() && NorthstarOxygen.depleteOxygen(level, source, false)) {
            return List.of();
        }
        return BacktankUtil.getAllWithAir(player);
    }

    /** Backtank air that would keep the player breathing here: airless place, sealed armour (for the HUD). */
    public static List<ItemStack> reserve(Player player) {
        if (off || player.isCreative() || player.isSpectator()) {
            return List.of();
        }
        if (NorthstarOxygen.hasOxygen(player.level(), player.getEyePosition())) {
            return List.of();
        }
        if (sealedSource(player) == null) {
            return List.of();
        }
        return BacktankUtil.getAllWithAir(player);
    }

    /** Null when the armour doesn't seal; otherwise its oxygen source piece, or EMPTY when it has none. */
    static ItemStack sealedSource(Player player) {
        ItemStack source = ItemStack.EMPTY;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.isEmpty() || !armor.is(SEALING)) {
                return null;
            }
            if (armor.is(SOURCES)) {
                source = armor;
            }
        }
        return source;
    }
}
