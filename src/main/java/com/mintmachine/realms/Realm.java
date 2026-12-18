package com.mintmachine.realms;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The pack's three dimensions with portals of their own, and the names of everything else the portals touch. */
public enum Realm {
    OCEAN("create:copper_casing", "kubejs:ocean_key", "mintmachine:deep_ocean", "the Deep Ocean",
            Blocks.SPRUCE_PLANKS, 0x2E9CCA, true),
    SKY("create:brass_casing", "kubejs:sky_key", "mintmachine:sky_islands", "the Sky Islands",
            Blocks.SMOOTH_STONE, 0xF2C14E, true),
    /**
     * The Caving Dimension: all stone between a bedrock floor and roof (the dimension's id is still mintmachine:mines,
     * from the Mine Gate it had before, so existing worlds keep what they dug). Arrivals get a small room carved out.
     * No ships: there is no open sky to come out into.
     */
    CAVES("create:andesite_casing", "kubejs:caving_key", "mintmachine:mines", "the Caving Dimension",
            Blocks.POLISHED_ANDESITE, 0x9AA39E, false);

    /** Every BBL portal is this one block; the frame under it says which portal it is. */
    public static final ResourceLocation PORTAL = ResourceLocation.parse("portals:custom_portal");
    /** Create: Dimension's Steamworks Realm (2.0.0): its own portal block and dimension. */
    public static final ResourceLocation STEAMWORKS_PORTAL =
            ResourceLocation.parse("create_dimension:steamworks_realm_portal");
    public static final ResourceLocation STEAMWORKS = ResourceLocation.parse("create_dimension:steamworks_realm");
    public static final ResourceLocation HOME = ResourceLocation.parse("minecraft:overworld");
    public static final ResourceLocation HOMEWARD_COMPASS = ResourceLocation.parse("kubejs:homeward_compass");

    public final ResourceLocation frame;
    public final ResourceLocation key;
    public final ResourceLocation dimension;
    public final String displayName;
    /** The floor under a portal built in this dimension (in the Overworld it's spruce planks). */
    public final Block floor;
    public final int tint;
    /** Whether airships and submarines go through this realm's portals (with AeroPortals). */
    public final boolean ships;

    Realm(String frame, String key, String dimension, String displayName, Block floor, int tint, boolean ships) {
        this.frame = ResourceLocation.parse(frame);
        this.key = ResourceLocation.parse(key);
        this.dimension = ResourceLocation.parse(dimension);
        this.displayName = displayName;
        this.floor = floor;
        this.tint = tint;
        this.ships = ships;
    }

    public Block frameBlock() {
        return BuiltInRegistries.BLOCK.get(frame);
    }

    public static Realm ofFrame(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        for (Realm r : values()) {
            if (r.frame.equals(id)) {
                return r;
            }
        }
        return null;
    }

    public static Realm ofDimension(ResourceLocation dim) {
        for (Realm r : values()) {
            if (r.dimension.equals(dim)) {
                return r;
            }
        }
        return null;
    }

    public static Realm ofDimension(Level level) {
        return ofDimension(level.dimension().location());
    }

    /**
     * Where the Homeward Compass works: the Deep Ocean, Sky Islands and Caving Dimension, and the other mods' realms in
     * {@link OtherRealm} (the Steamworks Realm, the Twilight Forest, the Aether and the Undergarden).
     */
    public static boolean isAway(Level level) {
        return ofDimension(level) != null || OtherRealm.ofDimension(level) != null;
    }

    /** Where the Homeward Compass works, for messages: "the Deep Ocean, the Sky Islands, ... or the Undergarden". */
    public static String awayNames() {
        List<String> names = new ArrayList<>();
        for (Realm r : values()) {
            names.add(r.displayName);
        }
        for (OtherRealm r : OtherRealm.values()) {
            names.add(r.displayName);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " or " + names.get(names.size() - 1);
    }
}
