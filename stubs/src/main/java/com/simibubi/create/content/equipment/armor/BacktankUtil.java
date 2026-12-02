package com.simibubi.create.content.equipment.armor;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Stub of Create 6.0.10. */
public class BacktankUtil {
    /** Every worn #create:pressurized_air_sources item with air left (armour and, with Curios, any Curios slot), emptiest first. */
    public static List<ItemStack> getAllWithAir(LivingEntity entity) {
        throw new AssertionError("stub");
    }

    public static int getAir(ItemStack backtank) {
        throw new AssertionError("stub");
    }

    /** Takes air (1 = one second) and sends Create's low-air and empty warnings to a server player. */
    public static void consumeAir(LivingEntity entity, ItemStack backtank, int amount) {
        throw new AssertionError("stub");
    }

    public static int maxAir(ItemStack backtank) {
        throw new AssertionError("stub");
    }
}
