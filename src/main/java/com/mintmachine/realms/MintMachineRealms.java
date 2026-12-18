package com.mintmachine.realms;

import org.slf4j.Logger;

import com.mintmachine.realms.air.client.BacktankAirOverlay;
import com.mintmachine.realms.locks.DestinationLocks;
import com.mintmachine.realms.locks.WaystoneLocks;
import com.mintmachine.realms.mixin.RealmsMixinPlugin;
import com.mojang.logging.LogUtils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Create: Mint &amp; Machine - Realms: the portals to the pack's Deep Ocean, Sky Islands and Caving Dimension, ships
 * through the first two and
 * through the Steamworks Realm portal, the Homeward Compass (also in the Steamworks Realm, the Twilight Forest, the
 * Aether and the Undergarden, 1.3.1), and where Cataclysm's Deeplings spawn. In place of the
 * KubeJS scripts mintmachine_portals.js, mintmachine_portal_logic.js, mintmachine_portal_travel.js and
 * deep_ocean_deeplings.js; the keys and the compass are still KubeJS items (kubejs/startup_scripts/portal_items.js),
 * so the ids in players' inventories stay the same.
 * <p>
 * Destination locks (1.1.0): an advancement a player needs before a Northstar rocket or a Waystones teleport takes them
 * to a dimension ({@link DestinationLocks}, config/mintmachine_realms/destination_locks.json).
 * <p>
 * Backtank air (1.2.0): a sealed Northstar suit whose own oxygen is used up breathes from a Create backtank, worn on
 * the chest or in a Curios slot ({@link com.mintmachine.realms.air.BacktankAir}).
 */
@Mod(MintMachineRealms.MOD_ID)
public final class MintMachineRealms {
    public static final String MOD_ID = "mintmachine_realms";
    public static final Logger LOG = LogUtils.getLogger();

    public MintMachineRealms(IEventBus modBus) {
        modBus.addListener(FMLCommonSetupEvent.class, e -> e.enqueueWork(() -> {
            if (ModList.get().isLoaded("portals")) {
                BblPortals.register();
            } else {
                LOG.warn("[Realms] BBL Portals is not installed: the Ocean and Sky portals will not work");
            }
            if (ModList.get().isLoaded("aeroportals")) {
                ShipPortals.register();
            }
            DestinationLocks.load();
            if (ModList.get().isLoaded("waystones")) {
                WaystoneLocks.register();
            }
            if (ModList.get().isLoaded("northstar")) {
                checkRocketHook();
            }
            if (spaceAir()) {
                checkAirHook();
            }
        }));
        if (spaceAir() && FMLEnvironment.dist == Dist.CLIENT) {
            BacktankAirOverlay.init(modBus);
        }
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, e -> DestinationLocks.load());
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickItem.class, HomewardCompass::onRightClick);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.Clone.class, ReturnPoint::onClone);
        NeoForge.EVENT_BUS.addListener(FinalizeSpawnEvent.class, Deeplings::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(EntityTravelToDimensionEvent.class, MintMachineRealms::onTravel);
    }

    /**
     * The other mods' realms ({@link OtherRealm}: the Steamworks Realm, the Twilight Forest, the Aether and the
     * Undergarden): their portals never call BBL Portals' callbacks, so the Homeward Compass's return point is saved
     * here, just before a player goes through one (NeoForge posts this before any dimension change). The player is
     * standing in the portal then, so they come back 1.5 blocks out of an upright portal on the side they walked in
     * from, as for the pack's own portals, or onto the rim of the Twilight Forest's pool next to where they stepped in.
     * Not covered: players who go another way (Waystones, a ship that carries them through), who aren't standing in
     * the portal; their compass keeps the return point of their last portal trip, or the world spawn.
     */
    static void onTravel(EntityTravelToDimensionEvent event) {
        OtherRealm to = OtherRealm.ofDimension(event.getDimension().location());
        if (to == null) {
            return;
        }
        try {
            if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)
                    || level.dimension().location().equals(to.dimension)) {
                return;
            }
            Block portal = PortalShapes.block(to.portal);
            if (to.flat) {
                PoolRim.Spot spot = PortalShapes.poolRim(player, portal);
                if (spot != null) {
                    ReturnPoint.rememberAt(player, level, spot.x() + 0.5, spot.y(), spot.z() + 0.5);
                }
            } else if (portal != Blocks.AIR) {
                PortalShapes.Rect rect = PortalShapes.rectNear(player, portal);
                if (rect != null) {
                    ReturnPoint.remember(player, level, rect);
                }
            }
        } catch (RuntimeException e) {
            LOG.error("[Realms] Return point for {}", to.displayName, e);
        }
    }

    private static boolean spaceAir() {
        return ModList.get().isLoaded("northstar") && ModList.get().isLoaded("create");
    }

    /** Northstar's oxygen class is loaded while its event handlers register, before setup, so the mixin has run. */
    private static void checkAirHook() {
        try {
            Class.forName("com.lightning.northstar.world.oxygen.NorthstarOxygen", false,
                    MintMachineRealms.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            LOG.error("[Realms] Northstar's oxygen class not found: space suits don't use backtank air", e);
            return;
        }
        if (RealmsMixinPlugin.airHooks() > 0) {
            LOG.info("[Realms] Backtank air for space suits in place");
        } else {
            LOG.error("[Realms] Backtank air hook did not land (NorthstarOxygen.onBreathe changed?): space suits "
                    + "don't use backtank air");
        }
    }

    /** The rocket hook's mixin applies when Northstar's rocket class loads; load it now to see whether it landed. */
    private static void checkRocketHook() {
        try {
            Class.forName("com.lightning.northstar.contraption.rocket.RocketContraptionEntity", false,
                    MintMachineRealms.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            LOG.error("[Realms] Northstar's rocket class not found: rockets are not locked", e);
            return;
        }
        if (RealmsMixinPlugin.rocketHooks() > 0) {
            LOG.info("[Realms] Rocket destination lock in place");
        } else {
            LOG.error("[Realms] Rocket destination lock did not land (RocketContraptionEntity.control changed?): "
                    + "rockets are not locked");
        }
    }
}
