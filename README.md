# WolfForge BTW 1.12.2 (v2.0.0 — Full Better Than Wolves Overhaul)

Minecraft **Forge 1.12.2** (Java 8, RetroFuturaGradle 1.4.2, MCP `stable_39`) full Better Than Wolves gameplay overhaul with automated **Dual-JAR** GitHub Actions CI/CD:

- `wolfforge-1.12.2-2.0.0-client-slim.jar` — Lightweight player JAR (shared registries, recipes, network sync, BTW survival HUD, Gloom vignette, auto-generated 16x16 textures + 64x32 armor layers; strips `server/**`).
- `wolfforge-1.12.2-2.0.0-server-full.jar` — Dedicated server JAR (all 9 BTW server engines, 13 TileEntities, mechanical network, world/physics rules; strips `client/**` and assets).

## Implemented Better Than Wolves Systems (27 Blocks · 48 Items · 13 TileEntities · 45+ Recipes)
- **Age 1 (Stone & Hardcore Survival):** Vanilla recipe overhaul (1 Log -> 2 Planks, no wooden tools/instant bread/instant torches), no punching trees, Hardcore Stumps, 3-Tier Stone Strata (`Y<48`, `Y<24`), Loose Stone & Sharp Stone, Fire Plow & Bow Drill, Campfire spit-cooking & rain extinguish, Hardcore Torches burnout + permanent Nethercoal Torches, Hardcore Hunger/Injury/Melee/Jump/Healing penalties, Heavy Armor Weight, Hardcore Buoyancy, Hardcore Buckets, Hardcore Spawn, Hardcore Sleep, and 3-stage Gloom.
- **Age 2 (Pottery, Fire & Husbandry):** Mechanically powered Turntable clay shaping, multi-block Kiln on Stoked Fire, Brick Oven, Cauldron (Tallow, Glue, Potash, Tanned Leather, Hearty Stew, Kibble), Hemp Crop + Planter + Light Block, Cow kickback, herd panic, Wolf Dung, and Spider cobweb AI.
- **Age 3 (3D Mechanical Power & Automation):** Hand Crank, Windmill Anchor (storm overload!), Water Wheel Anchor, directional 3D Axles (classic 3-axle chain snap limit!), Gearbox with Redstone Clutch, Mill Stone, Saw (cuts wood & hurts entities), Bellows + Hibachi -> Stoked Fire, Filtered Hopper (Ground Netherrack -> Hellfire Dust + Soul Urn), Pulley + Platform + Rope elevator, and Block Dispenser.
- **Age 4 (Soulforged Steel & Endgame):** Stoked Crucible (Soulforged Steel, Concentrated Hellfire, Nethercoal, armor/tool recycling), Soul Urn, Soulforged Mattock, Soulforged Battle Axe, Tanned Leather Armor (zero weight), Soulforged Plate Armor, Companion Cube & Beacon sanctuary buffs, and Villager BTW trade exchanges.
