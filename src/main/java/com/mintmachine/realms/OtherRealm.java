package com.mintmachine.realms;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * Other mods' dimensions the Homeward Compass also works in, each entered through that mod's own portal block. The
 * return point is saved just before a player goes through one of these portals (see
 * {@link MintMachineRealms#onTravel}). Every mod here is optional: an id that isn't registered is simply never seen.
 */
public enum OtherRealm {
    /** Create: Dimension 2.0.0. Its portal is an upright copy of the Nether portal. */
    STEAMWORKS(Realm.STEAMWORKS, Realm.STEAMWORKS_PORTAL, "the Steamworks Realm", false),
    /** The Twilight Forest: a flat portal, a pool lying in the ground. */
    TWILIGHT_FOREST(ResourceLocation.parse("twilightforest:twilight_forest"),
            ResourceLocation.parse("twilightforest:twilight_portal"), "the Twilight Forest", true),
    /** The Aether: an upright portal (in this pack, in a Starmetal frame). */
    AETHER(ResourceLocation.parse("aether:the_aether"), ResourceLocation.parse("aether:aether_portal"), "the Aether",
            false),
    /** The Undergarden: an upright portal in a frame of stone or deepslate bricks. */
    UNDERGARDEN(ResourceLocation.parse("undergarden:undergarden"),
            ResourceLocation.parse("undergarden:undergarden_portal"), "the Undergarden", false);

    public final ResourceLocation dimension;
    public final ResourceLocation portal;
    public final String displayName;
    /** Whether the portal lies flat (a pool) instead of standing upright in a frame. */
    public final boolean flat;

    OtherRealm(ResourceLocation dimension, ResourceLocation portal, String displayName, boolean flat) {
        this.dimension = dimension;
        this.portal = portal;
        this.displayName = displayName;
        this.flat = flat;
    }

    public static OtherRealm ofDimension(ResourceLocation dim) {
        for (OtherRealm r : values()) {
            if (r.dimension.equals(dim)) {
                return r;
            }
        }
        return null;
    }

    public static OtherRealm ofDimension(Level level) {
        return ofDimension(level.dimension().location());
    }
}
