package com.lightning.northstar.world.oxygen;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** Stub of Northstar Redux 0.6.6. */
public class NorthstarOxygen {
    /** Breathable atmosphere, or inside an oxygen sealer's sealed area. */
    public static boolean hasOxygen(Level level, Vec3 pos) {
        throw new AssertionError("stub");
    }

    /** The first armour piece in #northstar:oxygen_sources (the space suit chestpiece), or EMPTY. */
    public static ItemStack getOxygenTank(LivingEntity entity) {
        throw new AssertionError("stub");
    }

    /** False when the item holds no oxygen; with deplete, takes 1 (1 = one second of air). */
    public static boolean depleteOxygen(Level level, ItemStack stack, boolean deplete) {
        throw new AssertionError("stub");
    }

    public static void onBreathe(LivingBreatheEvent event) {
        throw new AssertionError("stub");
    }
}
