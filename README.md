# Create: Mint & Machine - Realms

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `mintmachine_realms`.

The portals to the pack's Deep Ocean (Copper Casing frame, Ocean Key), Sky Islands (Brass Casing frame, Sky Key) and Caving Dimension (Andesite Casing frame, Caving Key; 1.3.0), made with BBL Portals.

- The first trip builds the portal on the other side and pairs the two: on a raft at the Deep Ocean's surface, on the island below or the nearest Sky Island (found from the dimension's `site_distance` density function), in a small lit room carved out of the Caving Dimension's stone at the same X, Z and height (kept clear of its bedrock floor and roof; lava, water, sand and gravel around the room are turned to stone), on the ground or a raft in the Overworld.
- With AeroPortals, airships and submarines go through the Ocean and Sky portals (not the Caving portal: there's no sky to come out into) and the Steamworks Realm portal (Create: Dimension) with their crew, and come out in front of the paired portal.
- A player standing on a ship who reaches the portal before the ship does no longer goes alone: their own trip is stopped and the ship is sent through with everyone on it (1.0.1).
- The Homeward Compass takes a player from the Deep Ocean, Sky Islands, Caving Dimension, Steamworks Realm, Twilight Forest, Aether or Undergarden back to where they left from (saved on each trip out through a portal: 1.5 blocks out of an upright portal on the side they walked in from, or on the rim of the Twilight Forest's pool next to where they stepped in; survives death). The Twilight Forest, the Aether and the Undergarden are 1.3.1; those mods are optional.
- Cataclysm's Deeplings and Coral Golem don't spawn naturally in the five shallow ocean biomes outside the Deep Ocean.
- The keys and the compass are still KubeJS items (`kubejs:ocean_key`, `kubejs:sky_key`, `kubejs:caving_key`, `kubejs:homeward_compass`). The Caving Dimension's id is still `mintmachine:mines` (a pack data pack), so worlds that had the old Mines keep them. BBL Portals, AeroPortals, Create: Dimension, the Twilight Forest, the Aether and the Undergarden are optional.
- **Destination locks (1.1.0):** `config/mintmachine_realms/destination_locks.json` says which advancement a player needs before going to a dimension. A Create: Northstar rocket doesn't launch while anyone inside lacks it (checked when the pilot presses launch, after Northstar's own checks; everyone aboard is told who needs what). Waystones applies it to every teleport (waystones, sharestones, warp plates, scrolls, Twinbound Feathers) through the line `"[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()"` in its `warpRequirements`: the list shows the entry greyed out with "Locked: needs ...". Creative players are never stopped; entries for mods that aren't installed are skipped. Also adds the advancements `mintmachine:space/cleared_for_launch` (granted by the pack's quest), `mintmachine:space/mercury` and `mintmachine:space/venus` (with Northstar). Northstar and Waystones are optional.
- **Backtank air (1.2.0):** once a sealed Create: Northstar space suit's own oxygen is used up (or the sealed armour has no oxygen source, as with Create's netherite diving gear), the player breathes from the air in a Create backtank worn on the chest or in any Curios slot, 1 air a second, emptiest tank first, with Create's own low-air warnings. The armour must still seal and the suit's tank is always used first. While a sealed suit is somewhere airless, the backtank air left shows next to Northstar's oxygen timer. Northstar already keeps a placed backtank from filling where there's no air. Needs Northstar and Create; the log says `[Realms] Backtank air for space suits in place`.

**Settings:** none (ship portals can be switched off in AeroPortals' `travel_methods.disabled`: `mintmachine:portals`, `mintmachine:steamworks`)

## Reporting a problem

Open an issue at [TheSkyFell/mintmachine-realms/issues](https://github.com/TheSkyFell/mintmachine-realms/issues/new/choose). The form asks for the mod and NeoForge versions and a link to the game log (`logs/latest.log`) or crash report.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds every push; the latest jar and build log are pushed to the `ci-output` branch and attached to each run as an artifact.

The plain-Java rules have unit tests (`./gradlew test`, also run by `build`).

Other mods' classes come from `stubs/`: compile-only stand-ins whose signatures are copied from the exact versions in the modpack. They are never packaged, and CI fails if a stub class ends up in the jar. If a mod this depends on changes its API, update the matching stub.

MIT-licensed (`LICENSE`). Moved here from [TheSkyFell/mint-machine-mods](https://github.com/TheSkyFell/mint-machine-mods), with its history.
