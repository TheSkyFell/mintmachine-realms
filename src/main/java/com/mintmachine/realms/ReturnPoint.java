package com.mintmachine.realms;

import java.lang.reflect.Method;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Where a player left from on their last trip to the Deep Ocean, the Sky Islands, the Caving Dimension, the Steamworks
 * Realm, the Twilight Forest, the Aether or the Undergarden, for the Homeward Compass: the spot 1.5 blocks out of the
 * portal on the side they walked in from (for the Twilight Forest's flat pool, the spot on its rim closest to where
 * they stood in it). Kept in the player's
 * persistent data (copied to the new player on respawn). The KubeJS scripts kept it in KubeJS's own persistent data
 * (mmp_dim, mmp_x, mmp_y, mmp_z), which is read once if there's none here yet.
 */
public final class ReturnPoint {
    private ReturnPoint() {}

    static final String KEY = "mintmachine_realms";

    public record Point(String dimension, double x, double y, double z) {}

    public static void remember(Player player, Level level, PortalShapes.Rect rect) {
        double yaw = Math.toRadians(player.getYRot());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double x = rect.corner().getX() + 0.5;
        double z = rect.corner().getZ() + 0.5;
        if (rect.axis() == Direction.Axis.X) {
            z -= (fz >= 0 ? 1 : -1) * 1.5;
        } else {
            x -= (fx >= 0 ? 1 : -1) * 1.5;
        }
        CompoundTag t = new CompoundTag();
        t.putString("dim", level.dimension().location().toString());
        t.putDouble("x", x);
        t.putDouble("y", rect.corner().getY());
        t.putDouble("z", z);
        player.getPersistentData().put(KEY, t);
    }

    /** A return point at this exact spot (feet at y), for portals that aren't upright frames. */
    public static void rememberAt(Player player, Level level, double x, double y, double z) {
        CompoundTag t = new CompoundTag();
        t.putString("dim", level.dimension().location().toString());
        t.putDouble("x", x);
        t.putDouble("y", y);
        t.putDouble("z", z);
        player.getPersistentData().put(KEY, t);
    }

    public static Point get(Player player) {
        CompoundTag d = player.getPersistentData();
        if (d.contains(KEY)) {
            CompoundTag t = d.getCompound(KEY);
            return new Point(t.getString("dim"), t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
        }
        CompoundTag kjs = kubeJsData(player);
        if (kjs != null && kjs.contains("mmp_dim")) {
            return new Point(kjs.getString("mmp_dim"), kjs.getDouble("mmp_x"), kjs.getDouble("mmp_y"),
                    kjs.getDouble("mmp_z"));
        }
        return null;
    }

    private static CompoundTag kubeJsData(Player player) {
        try {
            Method m = player.getClass().getMethod("kjs$getPersistentData");
            return m.invoke(player) instanceof CompoundTag t ? t : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    static void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData();
        if (old.contains(KEY)) {
            event.getEntity().getPersistentData().put(KEY, old.getCompound(KEY).copy());
        }
    }
}
