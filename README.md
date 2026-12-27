# HyperOpt (Fabric, Minecraft 1.21.11, Java 21)

Build: `./gradlew build` -> `build/libs/hyperopt-1.0.0.jar` (not the -sources jar). Needs Fabric Loader + Fabric API.

Commands: `/hyperopt preset <low|balanced|normal|aggressive|max>`, `/hyperopt debug`, `/hyperopt hud` (key H), `/hyperopt reload`.
Config: `config/hyperopt.json` (auto-reloads within 2 seconds).

## Checklist
1. Log shows `HyperOpt loaded` and no mixin errors.
2. HUD line appears above the hotbar each second.
3. `/summon zombie` behind a solid wall 20+ blocks away: Culled Entities goes up (balanced or higher).
4. Chests behind a wall: Hidden BlockEntities goes up.
5. Singleplayer, `max`: mobs 30+ blocks away (over 5s old, idle, on ground): Frozen Mobs > 0.
6. `/particle minecraft:flame ~ ~1 ~ 1 1 1 0 200`: Skipped Particles goes up.
7. Join a remote server: Frozen Mobs reads n/a.
8. Compare F3 FPS / frame graph and MSPT on `low` vs `max` in the same spot.

## Limits
- Freezing changes gameplay: distant mob farms and iron farms can stall.
- Counts are unique objects affected in the last second.
- Commands are client-side; on a dedicated server edit the JSON (`freezeOnDedicatedServer`).
