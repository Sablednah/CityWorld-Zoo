# CLAUDE.md

Guidance for Claude Code working in this repository.

## What this is

**CityWorld: Zoo** — zoo animals from zombie media, as ordinary NeoForge `Animal`s: giraffe and rhesus
macaque (The Last of Us), zebra (TLOU Part II), deer (TLOU, I Am Legend), lion (I Am Legend, 12 Monkeys,
RE Outbreak), tiger (The Walking Dead's Shiva), elephant (RE Outbreak), brown bear. Released on its own
in Sable's CurseForge family, and shipping a datapack that fills CityWorld's zoos with them. CityWorld is
optional: without it the animals come from spawn eggs. Mod id `cityworld_zoo`, package
`com.sablednah.cityworldzoo`, MIT. `../Chronicler/CLAUDE.md` and `../SableCraft-Standards/CLAUDE.md`
carry the family conventions this repo follows without restating them; `../Cast` is the template it was
built from.

| | |
|---|---|
| Minecraft / NeoForge / Java | 26.2 / 26.2.0.72 (the ZARP pack runs .88) / 25 on `mc26.2`, the default branch and where the docs live; four more lines, see Versions |
| Dev server | port **25575**, RCON **25585** (`run-mc26.2/server.properties`, gitignored) |
| JAVA_HOME | `/home/sable/.gradle/jdks/eclipse_adoptium-25-amd64-linux.2` (no system Java) |

```bash
./gradlew compileJava              # the inner loop
./gradlew runServer -Pselftest     # neoforge/SelfTest on ServerStartedEvent; read "SelfTest:" and every FAILED
./deploy.sh                        # -> the CurseForge instance named for this line (1.21.11: "MobHealth - Forge"); never the ZARP one
python3 tools/textures/paint.py    # regenerate the placeholder textures from the box lists
```

Run the self-test in the FOREGROUND of one command (background the gradle call, poll the log for
`Zoo SelfTest: (ALL PASSED|FAILURES ABOVE)`), kill only the JVM whose command line has `build/classes`, and
never `pkill` on `java` or `fml.modFolders`. `pgrep -f` also matches the shell running that very command,
so check `/proc/<pid>/cmdline` starts with java before killing (a blind `head -1` killed its own shell,
2026-10-15). Boot checks print the ERROR lines (`grep -nE "ERROR|FATAL|RegistryDataLoader"`), never a count. Note **25575 is also Standards'
RCON port** in Chronicler's port table: the two dev servers cannot be up together.

## The rules everything follows from

**Constructors and `finalizeSpawn` never touch the real level.** CityWorld creates these entities on a
worldgen thread through the generation region (`SpawnProvider.placeEntity`, spawn reason
`CHUNK_GENERATION`) and then calls `EventHooks.finalizeMobSpawn`; a read of the real level there deadlocks
world creation at "Preparing spawn area". No species overrides `finalizeSpawn` and the self-test asserts
it by reflection. CityWorld's `"finalize": false` flag is the escape hatch if a species ever needs one.

**Keep them ordinary.** ZombieMod's GenusApplier makes infected versions through the normal entity
factory (the standard `(EntityType, Level)` constructor), sets attributes with `setBaseValue` and layers
melee goals on. So every species extends `entity/ZooAnimal` (an `Animal` with vanilla goals) and
registers **`ATTACK_DAMAGE`** -- vanilla's `Mob.doHurtTarget` throws without it -- plus `FOLLOW_RANGE`
and `MOVEMENT_SPEED`. The self-test checks all three on every species.

**The CityWorld contract is data, not code.** `data/cityworld_zoo/cityworld/zoo/animal/<id>.json` and
`.../habitat/<name>.json` are CityWorld's datapack registries, shipped in 6.4.0 (the released 6.3.0 has no zoo code; `worldgen/ZooCatalog`
in `../CityWorld-ReForged-worktrees/mc26.2`, schema in that class's comment). Nothing here imports
CityWorld; the self-test reads its catalog by reflection when the jar is in `run-mc26.2/mods`. An entry
is skipped quietly when its entity, habitat or `requires_mod` is missing. Change the schema with the
CityWorld session, never by guessing.

**Art comes from Blockbench, and the converter is the bridge.** Sable models and paints in Blockbench's
free format (per-face UVs on a big texture) and hands over the `.bbmodel` and PNG; they go in
`art/<animal>/` as the source of truth. `tools/blockbench/bbmodel_to_java.py <animal> <bbmodel> <png>`
repacks every element into a vanilla box net at the artist's pixels-per-unit, writes the entity texture, the
Java `mesh()` body (`blockbench/generated/`, pasted into the model class between the GENERATED markers) and
a box-UV `.bbmodel` in `blockbench/`. The rig (part names, pivots for animation, which elements belong to
which part) is the `RIGS` table in the converter; the animation is hand-written in the model class. The
coordinate and face rules are in the converter's docstring; the giraffe (2026-10-13) was the first through.
Self-contained `.java` model files for Blockbench to open were tried first and opened blank; do not go back
to that. `tools/textures/paint.py` skips any species in its `HANDMADE` set.

**Art and sound are original or licensed.** All eight models and textures are Sable's (`art/<animal>/`,
2026-10-13), and so are the spawn eggs (`art/eggs/`, generated by Sable with an image tool, 2026-10-14;
the 32x32 set ships), and so are the logo and wordmark (`docs/logo.png`, `docs/wordmark.png`, 2026-10-14): the
mods-menu icon and banner in `src/main/resources` and the page's `docs/wordmark-850.png` are resized from them.
`tools/textures/paint.py` is only for a placeholder on a new species. Sounds are cut from Sable's Pixabay
recordings by `tools/audio/clips.py` (its `CUTS` table is the record; the raw files live in `art/<animal>/sounds/` but are
gitignored and were purged from history on 2026-10-15, because Pixabay's licence allows the cut clips in the jar
but not redistributing its files; licence and sources in `assets/cityworld_zoo/sounds/credits.md`, never ship
them as a sound pack). `ZooSounds` registers the events; `sounds.json` mixes shipped takes with
vanilla events by reference. The self-test checks every event is registered, defined, subtitled and has
its files.

**Leg swing is chosen, cadence is maths.** `entity/Stride` holds each species' hip height and swing angle
(picked for looks, and under what the leg spacing allows so legs never cross); the entity overrides
`updateWalkAnimation` to set vanilla's walk position scale to `9.43 / (hip * sin(swing))`, so a planted
foot does not slide and short legs step faster. Models swing by `Stride.X.swing() * Gait.ramp(speed)`.
Two lessons paid for: multiply the angle by the walk speed (vanilla's quadrupeds do) and a slow heavy
animal glides (2026-10-13); and the no-slip angle is `asin(9.43 / L)` -- a planted foot sweeps
`2 L sin A`, and the first version dropped the 2, pegging every short-legged animal at 90 degrees (2026-10-14).

**Natural spawns come from the config, through one code-driven biome modifier.** `ZooConfig` holds, per
species, on/off, weight, herd size and a biome list (ids or `#tags`); `neoforge/ZooSpawns` registers the
`cityworld_zoo:natural_spawns` modifier type and `data/cityworld_zoo/neoforge/biome_modifier/natural_spawns.json`
is the one data file. Spawns are read as a world's biomes are built, so a config change is a restart. Hunting
(`entity/ai/HuntGoal`, lions and tigers) and cub defence (`ProtectYoungGoal`, cats and bear) are config
switches too, read live. Sable asked for all of it to be dials (2026-10-14).

## Versions

A branch per Minecraft line, the same code with the smallest diff that compiles (ported 2026-10-15, all five
self-tests at 319 passed with CityWorld 6.4.0's catalog taking 18 of 18). Worktrees in
`../CityWorld-Zoo-worktrees/mc<version>`; each has its own `run-mc<version>` (needs `eula.txt`, `server.properties`
with port 25575, and that line's CityWorld jar in `mods/`, all gitignored). Docs and the store page live on
`mc26.2`; the other branches carry only their port commits, so a feature lands on `mc26.2` and is cherry-picked.

| Branch | Minecraft / NeoForge / Java / MDG | What differs from `mc26.2` |
|---|---|---|
| `mc26.3` | 26.3 / 26.3.0.58-beta / 25 / 2.0.147 | `ModConfig.Type.LOCAL` for `COMMON`, registered with the explicit file name `cityworld_zoo-common.toml`; `BiomeModifier.modify` takes a `RegistryAccess` first; `MobSpawnSettingsBuilder.addSpawn(type, weight, min, max)` (category read from the type). |
| `mc26.1` | 26.1.2 / 26.1.2.95 / 25 / 2.0.144 | nothing but the version lines. |
| `main` | 1.21.11 / 21.11.42 / 21 / 2.0.141 | `CameraRenderState` is in `client.renderer.state`, not `state.level`; `SpawnEggItem.getType(stack)` is an instance method. Deploys to the `MobHealth - Forge` instance, the family's 1.21.11 test instance. |
| `mc1.21.1` | 1.21.1 / 21.1.251 / 21 / 2.0.141 | the big one (39 files): `ResourceLocation` for `Identifier`, jetbrains `@Nullable`, `DeferredRegister.create(Registries.ENTITY_TYPE)` + `EntityType.Builder`, `DeferredSpawnEggItem` with white tints over the same 32x32 egg models, `Mob.createMobAttributes()`, `type.create(level)`, `CompoundTag` save data, `hasImpulse`, `getEatingSound(stack)`, one-arg goal predicates, `addSpawn(cat, SpawnerData(type, weight, min, max))`, `FMLEnvironment.dist`. No render states: models extend `HierarchicalModel<Entity>` with the six-arg `setupAnim` and reset every part's pose themselves (26.2's `EntityModel` did it), reading tusked/climbing/sitting/browse off the entity; the four `*RenderState` classes and the special renderers are gone, `ZooRenderer` is a plain `MobRenderer` and babies are `poseStack.scale(0.5)` in `scale()`. `WalkAnimationState.update` has no position scale there, so the Stride cadence is applied in the models (`ZooAnimal.walkPosition`), and 1.21.1's renderer triples a baby's walk position where 26.2's does not, so each model divides it back. SnakeYAML must also be on `additionalRuntimeClasspath` for the dev run (the jar bundles it either way). |

**Fabric lines (since 1.1.0, ported by the CityWorld session 2026-12-24 at Sable's ask).** Five more branches,
`mc<version>-fabric`, each off its NeoForge line, in `../CityWorld-Zoo-worktrees/mc<version>-fabric`; the jar is
`cityworld_zoo-<v>+mc<mc>-fabric.jar`. Loom (`fabric-loom` with Mojang mappings on the 1.21 lines,
`net.fabricmc.fabric-loom` on 26.x); JDKs from `../CityWorld-ReForged/tools` (`tools/` here is art tools). The
entities, goals, models, sounds and data are the NeoForge line's, and the `neoforge` package keeps its name. What
differs: `ZooConfig` reads and writes `config/cityworld_zoo-common.toml` itself (same names; read at server start, so
every change is a restart); natural spawns go through Fabric's `BiomeModifications` instead of the biome modifier
JSON; registration is direct (`Registry.register`), so `EntityType.Builder.build()` takes no id on 1.21.1 (with one
it logs "No data fixer registered" per species). The self-test finds `Mob.finalizeSpawn` by its parameter types: a
production Fabric server runs intermediary names, and a lookup by name finds nothing. `scripts/selftest.sh [port]`
there runs a PRODUCTION Fabric server (`gradlew runSelfTest`, the jar as shipped, with that line's CityWorld Fabric
jar when it is built); a production client look is `gradlew prodClient` driven by the CityWorld Compass repo's
`devtools/shotmod-fabric` (rig on Vivo: `~/dev/CityWorld-addons-fabric`).

Before a release, `./gradlew runServer -Pselftest` in every worktree in turn (the port is shared) and `./deploy.sh` from each.

## Releasing

CurseForge project **1745522** (https://www.curseforge.com/minecraft/mc-mods/cityworld-zoo). The store page
is `CURSEFORGE.md`; its images are `docs/` on GitHub (`wordmark-850.png`, `screenshots/`, repo public since
2026-10-15). Release day (on every branch; `mod_version` is shared): `mod_version`, dated CHANGELOG heading, rot sweep (`grep -rn "not yet\|to come"`),
build, self-test, commit, `git tag -a vX.Y.Z`, `gh release create` with the ten jars (one per line and loader, named `+mc<version>` and `+mc<version>-fabric`; the upload script reads the loader from that suffix) and the CHANGELOG section as
notes; publishing fires `.github/workflows/curseforge.yml` (`CURSEFORGE_TOKEN` secret and
`CURSEFORGE_PROJECT_ID` variable are set), which runs `scripts/curseforge-upload.sh` per jar. A 200 is
acceptance, not publication; never handle the token. The workflow's `only` input re-uploads one line by the `+mc<version>` suffix (a substring
match once sent 1.21.11 twice for `only=mc1.21.1`; CurseForge rejects the duplicate). Then `./deploy.sh`. First release 1.0.0, 2026-10-15.

**1.1.0, 2026-12-25** (released by the CityWorld session at Sable's ask): tag `v1.1.0` (`3a02d1d` on `mc26.2`),
CurseForge files 10590096–10590106 (ten: NeoForge and Fabric on five versions). The first Fabric jars, and
`sounds/CREDITS.md` renamed `credits.md` on every line (a Fabric client logged "Invalid path in mod resource-pack"
for it; with 1.1.0 it does not). Ten self-tests pass (319 on NeoForge, 321 on Fabric), halt/exit scan 0. Not done:
`./deploy.sh` to the instances.

## Layout

```
ZooMod, BuildInfo, ZooEntities          mod entry, build stamp, the Species table (type + egg + attributes + placement)
entity/ZooAnimal + 8 species            vanilla-goal animals; fightsBack() = melee + hurt-by for cats, bear, elephant
client/ZooClient, ZooModelLayers        layer + renderer registration (loaded only on a client)
client/model/*, client/renderer/ZooRenderer   one adult + one baby layer each, one texture each
neoforge/Lang, Feedback, ZooCommands    messages.yml, '&' colours, /zoo status | count [radius] (operators)
neoforge/ZooEvents, SelfTest            Lang on ServerAboutToStart; the self-test on ServerStarted when -Pselftest
data/cityworld_zoo/cityworld/zoo/       the CityWorld datapack: 8 animals, 5 habitats
data/cityworld_zoo/tags/entity_type/zoo_animals.json   #cityworld_zoo:zoo_animals (Threadwork's spawn rules)
tools/blockbench/, tools/audio/, tools/textures/   the .bbmodel converter, the sound cutter, the placeholder painter
art/<animal>/, art/eggs/                Sable's sources (models, textures, egg art; raw sounds gitignored)
docs/                                   logo, wordmark, screenshots for the store page (raw GitHub links)
scripts/curseforge-upload.sh, .github/workflows/curseforge.yml   the release upload (see Releasing)
```

## Who consumes what

- **CityWorld** (`../CityWorld-ReForged-worktrees/mc26.2`, commit 99c48ca2 "Zoos are data", released as 6.4.0 on 2026-10-15): the zoo
  datapack. `size: "tall"` (giraffe) raises the fence; `"large"` (elephant) needs a big pen.
- **Threadwork / ZARP** (`../Threadwork`): spawns these wild near zoo lots by the entity tag; Kit's quest
  "Other City: Before" needs only `cityworld_zoo:giraffe` to exist. Ids are a promise once ZARP ships.
- **ZombieMod**: genus bases, see "Keep them ordinary".

## Known traps

- A model's box list lives twice: Java (`client/model`) and `tools/textures/paint.py`. Change one, change
  the other, or the new box renders pink. Sable's screenshots land in the CurseForge `26.2` instance's
  `screenshots/` folder; read them before guessing what a report means.
- `BabyModelTransform` keeps a "head part" at full size AND at its original pivot, so a head whose pivot
  is far from the body (elephant 14 units out, bear 16, cats 18 after scaling) floats clear of the half
  body -- seen in play on the first client look (2026-10-12). Only the macaque, whose head sits against
  its body like a cow's, is big-headed; every other baby is the whole mesh at half size. The zebra foal
  is vanilla's `BabyHorseModel` mesh, which lays its boxes out differently, so it has its own
  `zebra_baby.png` (vanilla foals do too). Vanilla's other babies with far-out heads (polar bear, cats)
  each have a hand-made baby mesh; that is the road if a big-headed cub is ever wanted.
- 26.2 names: `EntityTypes.X`, `Identifier`, models under `client/model/animal/<name>/`, renderers
  `submit(...)` with `SubmitNodeCollector`, `Item.Properties.spawnEgg(type)` (a per-mob egg texture, no
  tints). Vanilla sources: `build/moddev/artifacts/minecraft-patched-26.2.0.72-sources.jar` in each worktree
  after its first gradle run (1.21.1's is `neoforge-21.1.251-sources.jar`). Beware `ls *sources.jar`: it also
  matches `...-client-extra-aka-minecraft-resources.jar`.
- Entity types register before items (vanilla's registry order), which is what lets a spawn egg's
  properties call `type.get()`.
- Never edit a sibling's `CLAUDE.md`; raise it with Sable instead. Never touch the ZARP instance's
  `mods/` while the game runs, and only with Sable's OK (copy to `.new`, verify, rename).
