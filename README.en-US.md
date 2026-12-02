# HideClanBySemi

[Português (Brasil)](README.md) · [English (US)](README.en-US.md) · [Validation report](docs/VALIDATION.md)

![Version 1.0.0](https://img.shields.io/badge/version-1.0.0-39c6ad)
![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-62b748)
![Fabric](https://img.shields.io/badge/loader-Fabric-ccaa88)
![Java 17](https://img.shields.io/badge/Java-17-orange)

**Control the visibility of allies and reduce visual clutter during clan battles.** HideClanBySemi is a client-side Fabric mod for Minecraft Java Edition **1.20.1**, version **1.0.0**. It combines conservative ally detection, manual lists, four render modes, configurable Hold to Reveal, and optional ally attack protection.

The mod does not need server installation or a clan plugin. It changes local rendering without removing entities, changing hitboxes/collisions, modifying network packets, automating combat, or adding telemetry or remote services. Use it only where server rules permit it.

**Repository:** [Semi7708s/HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi). Publication of an installable release is pending. See [Downloads](#downloads-and-release-types) before looking for a release.

## Requirements for players

| Component | Requirement / recommendation |
|---|---|
| Edition and version | Minecraft **Java Edition 1.20.1**, exactly |
| Mod loader | Fabric Loader **0.15.11**, the declared minimum and recommended tested version; older versions were not assessed |
| Required library mod | Fabric API **0.92.2+1.20.1**, the version used for this build |
| Java runtime | **Java 17**; the launcher's bundled compatible runtime is sufficient |
| Installation side | Client only; no server component |
| Other required mods | None |
| Optional mods | None needed. Sodium, Iris, Lithium, and Mod Menu have not been validated |

You do **not** need a JDK, Gradle, Loom, Yarn, or JUnit to play. Development requirements are listed separately below. Fabric API for another Minecraft version is not a substitute for the version above.

Official downloads: [Minecraft Launcher](https://www.minecraft.net/download), [Fabric Installer](https://fabricmc.net/use/installer/), [Fabric API](https://modrinth.com/mod/fabric-api), [Java 17 / Adoptium](https://adoptium.net/). On the Java download page, select version 17 if you need to install a runtime separately.

## Installation for beginners

1. Open the Minecraft Launcher. Under **Minecraft: Java Edition → Installations → New installation**, select release **1.20.1**. Launch it once and close the game.
2. Download the [Fabric Installer](https://fabricmc.net/use/installer/). Choose **Client**, Minecraft **1.20.1**, and Loader **0.15.11**. Check the destination game directory and install the launcher profile. Installation may require a separate Java installation if the installer cannot use the launcher's bundled runtime.
3. Download Fabric API **0.92.2+1.20.1** from its [official project page](https://modrinth.com/mod/fabric-api). Filter by Minecraft 1.20.1 and confirm the file's full version.
4. Once HideClanBySemi is published, download **`HideClanBySemi-1.0.0-mc1.20.1.jar`** from the [project Releases page](https://github.com/Semi7708s/HideClansBySemi/releases). Release publication is pending; no release asset is available yet. For a local source build, use the JAR generated in `build/libs/`.
5. Locate the `mods` folder in the game directory. Create a folder named `mods` if it does not exist.
6. Place both JAR files in that folder. **Do not extract them.** Remove the old **HideClanLula JAR** if present; never load the two mods together. Preserve its configuration folder for migration.
7. Select the **Fabric 1.20.1** installation in the launcher and start it.
8. Enter a world and press **Right Shift**. The HideClanBySemi configuration screen should open. The native Controls screen also contains the **HideClanBySemi** category. If it does not load, check `logs/latest.log` for the mod ID `hideclanbysemi`.

Default folders:

| Platform | Mods folder |
|---|---|
| Windows | `%appdata%\.minecraft\mods` |
| Linux | `~/.minecraft/mods` |
| macOS | `~/Library/Application Support/minecraft/mods` |

Alternative launchers and separate installations may use different game directories. Use that installation's folder, not necessarily the paths above.

```text
.minecraft/
└── mods/
    ├── fabric-api-0.92.2+1.20.1.jar
    └── HideClanBySemi-1.0.0-mc1.20.1.jar
```

There is nothing to install on the server, and Gradle is not needed to play.

## Updating from HideClanLula

This release changes both the name (**HideClanLula → HideClanBySemi**) and Minecraft target (**1.20.2 → 1.20.1**). Install a matching Fabric 1.20.1 profile and Fabric API; do not reuse a 1.20.2 API JAR.

1. Close Minecraft and back up `config/hideclanlula/`, `config/hideclanbysemi/` if present, and `options.txt` in the game directory.
2. Remove the old mod JAR from `mods`; keep the old configuration files. Add the new mod and matching Fabric API JARs.
3. Start the new Fabric installation. If it uses a different game directory, copy the old `config/hideclanlula/` into that installation's `config/` folder first. Migration only sees files in the current installation.
4. Review the active profile, ally list, exceptions, HUD, and controls before activating the mod.

### What migration actually does

- Runs before normal profile loading. If **`config/hideclanbysemi` already exists, even if empty, it wins entirely**. No automatic merge or overwrite occurs.
- If the new directory is absent and `config/hideclanlula/` exists, copies its regular files into a staging directory, then moves the completed directory into place without replacing an existing destination.
- Preserves the v1 JSON format and all profile data: general settings, allies, exceptions, UUIDs, tags, regex, server associations, render modes, distances, reveal settings, HUD, notifications, and advanced settings. User data is copied as bytes; names inside user profiles are not rewritten.
- Never deletes or modifies the legacy directory. A `.legacy-migration-v1.json` marker records the completed copy. The existence of the new directory prevents unnecessary repeat migrations.
- Copies corrupted JSON too, preserving its bytes; the normal configuration loader recovers invalid active files with defaults and keeps `.invalid-<timestamp>` copies in the new directory. The legacy originals remain intact. Unsupported file types/symbolic links cause a safe migration failure rather than copying outside the legacy directory.
- Logs copy counts, invalid JSON counts, and failures locally. A failure does not abort Minecraft startup. A failed staging copy is not published as a partial configuration.

### Native keybindings

The six previous `key.hideclanlula.*` bindings in the current installation's `options.txt` are read when the new bindings register. Each existing `key.hideclanbysemi.*` entry has priority, including an explicitly unbound key. Supported old keyboard and mouse bindings are applied after client startup and saved using Minecraft's native options system.

Before migration, a backup named **`options.txt.hideclanbysemi-legacy.bak`** is created alongside `options.txt`; an existing backup is never replaced. Malformed or unsupported key names are ignored. Custom keys can only be recovered if the old entries are still present when the new mod starts. Across separate launcher instances, use a backed-up native options file only if you intentionally want to transfer its other Minecraft preferences too; otherwise remap through the GUI.

If migration fails, close the game, inspect `logs/latest.log`, and keep backups of both configuration folders. To deliberately retry from the legacy directory, move the new directory aside **after backing it up**, then restart with the legacy directory available. This replaces your choice of active configuration; it does not merge newer changes. Do not discard the old folder or edit JSON to configure settings available in the GUI.

## First use and interface

The mod starts **disabled**, in **HIDDEN** mode. Auto-enable on connection is off by default. Use a private test world/server with a teammate before a battle.

1. Press **Right Shift** in a world. The dark interface retains the original layout, accent colors, nine tabs, scrollable panels, sliders, fields, tooltips, and status buttons.
2. Under **Detection**, review the enabled sources. For conservative automatic matching, enter your clan's actual identifier in **Own clan manual tag**. If evidence is insufficient, use manual allies.
3. Under **Players → Manage players and lists**, enter a real nickname and choose **Add nickname as ally**, or select online players and choose **Add selected allies**. Search, filters, sorting, and multiple selection are supported. Offline entries remain manageable at the bottom of the list.
4. Use **Never hide selected** or **Never hide this nickname** for exceptions. Exceptions override every automatic and manual ally rule.
5. Activate under **General → Enable HideClanBySemi**, or press **H**. Use **J** to cycle modes.
6. Hold **Left Alt** to reveal eligible allies temporarily; release to restore the current main mode.
7. Under **Keybindings**, click a binding and press a key or mouse button. **Esc/Backspace** clears it; `⚠` marks a native conflict. The category is also available in Minecraft's own Controls screen. Chat and open screens suppress mod shortcuts.
8. Under **Visual**, customize CUSTOM elements and HUD appearance; **Edit HUD position** opens the drag editor.
9. Under **Profiles**, enter a name, create/duplicate a profile, and use **Bind to current server** for automatic selection on future connections.
10. Reset actions exist for the current profile, HUD, reveal settings, and keys. Destructive resets/deletions require confirmation.

Changes save automatically. Scroll the main panel for additional options. Hover a truncated label or player row to read its full text or classification reason.

| Tab | Available controls |
|---|---|
| General | Enable, mode, opacity, distance/proximity, ally counters, tag, active profile |
| Detection | Automatic detection, individual sources, tag, confidence, sensitivity, regex, ignored text, refresh |
| Players | Online list, locally observed heads, search, filters, sorting, multiple selection, saved allies/exceptions |
| Visual | CUSTOM elements, optional HUD, colors, scale, opacity, position, drag editor |
| Hold to reveal | Enable, reveal modes, opacity, binding, HUD indicator, sound, reset |
| Combat Protection | NORMAL/BLOCK/PASSTHROUGH, suspension, notifications, sound, HUD, profiles, defaults |
| Keybindings | Seven native bindings, removal, mouse input, conflict warnings, defaults |
| Profiles | Create, select, rename, duplicate, delete, server associations, JSON import/export |
| Advanced | Update interval, notification events/channel, sound, connection behavior, diagnostic mode, cache, animation, spectator behavior, reset |

## Ally identification

Detection uses only information already available to Minecraft: scoreboard team IDs and decorations, formatted TAB names, and available nametags. It strips formatting codes/invisible characters, normalizes Unicode NFKC, and searches outside the real account name. Players without a team are not automatically teammates. Color alone is never evidence.

Recognized formats include `[ABC] Player`, `(ABC) Player`, `{ABC} Player`, `ABC » Player`, `ABC | Player`, `ABC - Player`, `Player [ABC]`, and `Player (ABC)`.

| Confidence | Meaning |
|---|---|
| CONFIRMED | Manual ally, or a matching user-configured clan tag; STRICT also requires a shared team for tag confirmation |
| PROBABLE | Matching automatically discovered tag, or a shared scoreboard team in BALANCED/PERMISSIVE |
| UNKNOWN | Missing, conflicting, ambiguous, or insufficient information; this does not mean enemy |

The default threshold is **CONFIRMED**. TAB, nametags, and team decorations may derive from the same server data, so matching sources are **not counted as independent votes**. Conflicting tags or multiple candidates keep a player visible unless the user explicitly registers an ally. Manual exceptions always win. UUIDs are primary identifiers; offline nickname entries resolve to UUIDs when the player appears online.

STRICT ignores team-only evidence. BALANCED accepts the delimited formats above. PERMISSIVE also recognizes a plain prefix such as `ABC Player`, with the same confidence and conflict safeguards. Common ranks/VIP/staff tags are ignored by default, case-insensitively even with case-sensitive clan comparisons. Customize ignored tags and affixes using comma-separated lists.

Custom regex uses capture group 1 for the tag, compiled once per detection update. For stability, only a restricted Java-regex subset is accepted: **no repetition, alternation, lookarounds, or backreferences**. Example: `<([A-Z][A-Z][A-Z])>`. Invalid expressions show a warning and are not executed. Text input is bounded. If a server exposes no useful clan information, manual allies are the fallback; the mod does not invent affiliations.

## Ally Attack Protection

The ninth tab, **Combat Protection**, adds optional protection for the direct target of manual melee attacks. It has its own enable switch: keep allies visible and protected, hide them without protection, use both features, or disable both. **H and the General switch control visual rendering; disable protection in its own tab.** Hold to Reveal does not change combat protection.

| Mode | Behavior |
|---|---|
| NORMAL | Original behavior, even if the protection switch is enabled. No attack target filtering or blocking |
| BLOCK | Does not execute the direct attack against a CONFIRMED ally. Does not choose another target |
| PASSTHROUGH | When the original target is a CONFIRMED ally, repeats selection for that attack only, skipping confirmed allies. Allows the first unprotected entity on the same aim ray, before any block and within vanilla reach |

Classification reuses the current UUID cache, including tags, teams, TAB, nametags, regex, and manual allies. **Only CONFIRMED is protected**, even if the visual threshold accepts PROBABLE. Probable, unknown, ambiguous, and exception players keep original behavior; PASSTHROUGH does not skip exceptions.

To configure:

1. Open **Combat Protection**, enable **Enable ally attack protection**, and choose BLOCK or PASSTHROUGH.
2. Optionally enable notifications, sound, and **Show protection HUD indicator**. All start off; notices and sounds are limited to one per second per event. Visual notifications also respect the global setting and channel.
3. To use **Hold to Disable Protection**, enable it and assign a key or mouse button. It is disabled and unbound by default.
4. Hold the key to suspend protection only; release to restore the current configured protection mode. Changing the mode during suspension preserves the new choice. This key is independent of Left Alt reveal.
5. Menus/chat, focus loss, disconnect, world/profile changes, or toggling visual activation cancel suspension. If the key is still held, release it and press again to suspend in the new context.
6. Use **Configure per server → Profiles** to create/duplicate and associate profiles. Each profile owns protection state, mode, notices, sound, indicator, and suspension option; the physical binding remains global in Minecraft's native controls.
7. **Restore combat protection and key defaults?** asks for confirmation and restores disabled protection, NORMAL mode, disabled suspension/feedback/HUD, and an unbound key.

The existing HUD shows **OFF**, **BLOCK**, **PASSTHROUGH**, or **TEMPORARILY DISABLED**. OFF also represents NORMAL mode. HUD filters still apply; “only when active” considers either visual rendering or enabled protection. Diagnostics include the combat mode and suspension state.

### Reach, obstacles, and limits

PASSTHROUGH uses the 1.20.1 block raycast and `ProjectileUtil.raycast`, with the same aim direction and vanilla entity predicates/selection bounding boxes. The expanded search volume is vanilla broad phase, **not hitbox expansion**. The first block caps selection, and survival entity range stays at 3 blocks measured to the vanilla intersection. Creative keeps vanilla segment and block-distance limits without adding reach.

Original selection is checked before filtering. A camera other than the local player, unsupported reach, an original target that does not match the checked selection, a raycast failure, or no permitted target produces **BLOCK**, without selecting an alternative through another method. The first exceptional targeting failure is logged once; blocked notices remain throttled.

Filtering occurs only at Minecraft's manual attack invocation. **Persistent crosshair highlighting/targeting, item use, and block interactions are not replaced**. A blocked attack can still show the vanilla arm swing. Allowed attacks pass once through the original method; no generated clicks, periodic attacks, cooldown changes, or custom packets are introduced.

This protects the **primary melee target only**. It does not prevent server-calculated sword sweep damage, explosions, area damage, or projectiles. It does not protect custom attack paths in other mods that bypass the intercepted flow. The server still decides whether to accept the attack; universal multiplayer compatibility is not guaranteed. Use BLOCK if server rules do not permit PASSTHROUGH.

Sodium, Iris, Lithium, Mod Menu, and camera/entity-picking/combat mods **have not been tested** with this feature. Mods replacing the same attack call can conflict with the Mixin; switching the option off does not unload an already-applied Mixin. No restriction or anticheat bypass is implemented.

Older settings remain valid: an absent/invalid added `combat` section receives safe defaults, retaining format v1 and mod version 1.0.0. Import, export, duplication, and server profile selection automatically include the section.

**Troubleshooting:** if attacks are not blocked, check BLOCK/PASSTHROUGH, enabled protection, CONFIRMED status, exceptions, and suspension. If PASSTHROUGH only blocks, check reach, walls, camera/picking mods, and whether an unprotected entity is exactly on the aim ray. If the indicator is missing, check the main HUD, F1, and filters. Release and press the suspension key again after focus/profile/world changes.

## Render modes and distance

| Mode | Behavior and example |
|---|---|
| NORMAL | Vanilla rendering for everyone; useful while configuring the mod |
| HIDDEN | Suppresses eligible allies' model, feature layers, equipment, nametags, shadows, and attached fire; useful for crowded battles |
| TRANSPARENT | Applies **5%–90%** alpha through supported entity/item translucent buffers; useful for retaining silhouettes |
| CUSTOM | Chooses which supported elements remain visible; for example, keep nametags while hiding equipment and the model |

In **Visual**, **ON means keep visible in CUSTOM**. Controls cover model, armor/head equipment, held items, shields, cape, elytra, nametag, shadow, stuck arrows, and other supported layers/fire. Skin overlays share the vanilla model draw and follow the model control. Other feature layers include ears, stuck stingers, shoulder features, and supported entity effects drawn through the vanilla feature chain.

The local player is never hidden. Unknown players and players below the configured threshold retain vanilla rendering. No entities are removed, and vanilla debug hitboxes are not changed. Nametag visibility continues to respect vanilla rules; no new through-wall information is added.

**Maximum distance** and **proximity zone** start disabled. OFF on the maximum-distance toggle means unlimited distance. When enabled, the maximum affects allies at or inside its boundary. The proximity radius is inclusive and can retain full or partial visibility, using the main opacity for partial visibility.

Priority: disabled mod/local player/spectator excluded by settings/manual exception/insufficient confidence → NORMAL mode → temporary reveal → proximity → maximum distance → main mode. Reveal overrides both distance rules.

## Hold to Reveal

Hold the configured key (default **Left Alt**) to temporarily reveal eligible allies. Release it to restore the **current main mode**, including a mode changed during reveal. Detection and permanent activation are not changed or recalculated by this operation.

| Reveal mode | Effect |
|---|---|
| FULL | Default; restores full vanilla rendering, including equipment and normally visible nametags |
| TRANSPARENT | Uses the separate reveal opacity, **50%** by default |
| NAMETAG_ONLY | Keeps only nametags that vanilla would normally allow |

The dedicated tab controls enable/disable, binding, mode, opacity, HUD indicator, optional start/end sound, and defaults. The opacity slider is disabled when not applicable. Disable **Enable hold to reveal** to turn off the feature completely. It only has an effect with the mod active and a main mode other than NORMAL.

Current registered key state is checked, with additional native polling to guard against lost release events. Opening a menu/chat, losing focus, disconnecting, changing worlds, or disabling the mod ends the override. Rendering also checks release/focus/screen state. Movement is not interrupted. Reveal notifications start disabled, avoiding chat noise on every use.

## Default shortcuts

| Key | Action |
|---|---|
| Right Shift | Open GUI |
| H | Toggle visual rendering |
| J | Cycle main render mode |
| Left Alt, hold | Temporarily reveal allies |
| Unassigned | Refresh detection |
| Unassigned | Toggle HUD |
| Unassigned, hold | Temporarily disable combat protection (optional) |

All seven are configurable. Use **Keybindings** or Minecraft **Options → Controls → HideClanBySemi** to change them. Clear or remap conflicting keys in either mod's controls; a warning does not resolve a conflict automatically. Native `options.txt` remains the authoritative keybinding store.

## HUD and local feedback

The optional HUD can display name/ON-OFF status, mode, tag, eligible ally count, affected loaded-player count, profile, and reveal status. Each item is independently configurable. Change position, drag it in the editor, set scale/opacity/text and background colors, toggle background/border, or show only while active or revealing. F1 hides the normal HUD display. Hex colors determine RGB; HUD opacity determines final alpha.

The affected count includes TRANSPARENT/CUSTOM, not just fully hidden allies, and only counts entities loaded by the client. Detection can include additional online players from TAB.

Advanced settings offer screen overlay, **local** chat, or no visual notification, with per-event switches and optional sound. Events cover activation/deactivation, mode, discovered tag, insufficient information, profile, and reveal start/end. Repeated messages are throttled. No chat message or command is sent to the server.

## Configurations and profiles

All paths below are relative to the selected game directory:

```text
config/hideclanbysemi/
├── config.json                   # format version, active profile, server associations
├── profiles/
│   ├── default.json
│   └── <profile-id>.json          # independent profile data
├── .legacy-migration-v1.json      # only after successful legacy migration
├── export.json                   # created by Export
└── import.json                   # supplied by the user for Import
```

Each profile owns detection, lists, render, distance, reveal, combat protection, HUD, notifications, and advanced preferences. Server association uses the exact lowercase connection address, including a port if present. `singleplayer` represents local worlds. Associations are applied on connection, not every dimension change.

**Export to config/hideclanbysemi/export.json** writes the current profile. Back up an earlier export before exporting again. To import an exported configuration, place it at `config/hideclanbysemi/import.json` and select the Import action; it creates a new profile. There is no external file picker. The default profile is protected from deletion. Configure through the GUI rather than editing JSON.

Settings use v1 JSON, validation, range limits, temporary files, flush, and atomic replacement where supported. Invalid/future-format active files are backed up as `.invalid-<timestamp>` before recovery. Write errors appear in the interface. For manual backups, close the game and copy the whole configuration directory plus native `options.txt`.

Activation is session state: a new session begins disabled. Explicit **Enable automatically on join** is required to activate on connection; it starts off. **Disable on disconnect** starts on.

## Client commands

The GUI is the primary interface. All commands below are registered locally through Fabric. The arguments/examples are illustrative nicknames/tags, not preloaded data.

| Command / syntax | Arguments | Description | Example |
|---|---|---|---|
| `/hideclanbysemi` | None | Open settings | `/hideclanbysemi` |
| `/hideclanbysemi toggle` | None | Toggle activation | `/hideclanbysemi toggle` |
| `/hideclanbysemi add <player>` | Real nickname | Add manual ally, using UUID when online | `/hideclanbysemi add Teammate` |
| `/hideclanbysemi remove <player>` | Real nickname | Remove manual ally | `/hideclanbysemi remove Teammate` |
| `/hideclanbysemi exclude <player>` | Real nickname | Never hide that player | `/hideclanbysemi exclude Teammate` |
| `/hideclanbysemi list` | None | Show saved allies locally | `/hideclanbysemi list` |
| `/hideclanbysemi refresh` | None | Invalidate detection for refresh | `/hideclanbysemi refresh` |
| `/hideclanbysemi tag <tag>` | Tag; quoted string allowed | Set own clan reference | `/hideclanbysemi tag ABC` |
| `/hideclanbysemi mode <mode>` | `normal`, `hidden`, `transparent`, `custom` | Set main mode | `/hideclanbysemi mode hidden` |
| `/hideclanbysemi hud` | None | Toggle HUD | `/hideclanbysemi hud` |
| `/hideclanbysemi debug` | None | Open diagnostic screen | `/hideclanbysemi debug` |
| `/hideclanlula …` | Same subcommands/arguments | Legacy local alias for the new command tree | `/hideclanlula toggle` |

Use the GUI to remove exceptions. Diagnostics require enabling **Diagnostic mode** to show details; `debug` opens the screen without silently enabling it.

## Diagnostics and performance

Diagnostics start disabled. The screen shows current server/profile, local tag/team/decorations/TAB, enabled sources, per-player results/reasons/confidence, analyzed/cache counts, update time, reveal state, key conflicts, invalid regex, and contradictory distance settings. **Copy diagnostics** copies the displayed report, including player names and server address, without authentication credentials or tokens.

Detection runs on the client thread at a configurable interval (default **20 ticks**) and is invalidated by team/TAB/player-list updates and configuration changes. Regex is compiled outside rendering. Drawing uses UUID cache lookups, with no file I/O, regex, or full TAB scan per frame. HUD counters update per tick/detection update. World/disconnection changes clear caches. The GUI only reuses skins already requested by vanilla; it initiates no additional skin request. No FPS benchmark is claimed.

## Compatibility and known limits

| Category | Status |
|---|---|
| Target | Fabric client, Minecraft Java **1.20.1**, Java 17 |
| Build/tests | See the measured results in [VALIDATION.md](docs/VALIDATION.md) |
| GUI, multiplayer rendering, combat, visual alpha | Require the manual checks documented in the validation matrix; compilation alone does not validate them |
| Sodium, Iris, Lithium, Mod Menu | Not tested; not required; no confirmed integration |
| Forge / NeoForge / other Minecraft versions | No artifact or compatibility validation provided |
| Known version mismatch | The previous Minecraft 1.20.2 JAR is not the 1.20.1 artifact |
| Both old/new mods together | Unsupported installation; remove the old JAR |

Automatic detection depends entirely on information normally exposed by the server. It can remain UNKNOWN/PROBABLE on servers without usable data. Rank teams can be misleading, which is why the default threshold stays conservative.

Transparency applies to supported vanilla entity/item buffers. Nametags, shadows, enchantment glint, and other vertex formats retain their vanilla treatment; uniform alpha across every shader or third-party pipeline is not guaranteed. Features drawn outside intercepted vanilla chains may require separate compatibility work. NORMAL and HIDDEN remain the priority stability modes; TRANSPARENT has not been replaced with HIDDEN.

General particles, potion particles, airborne projectiles, and effects without reliably identifiable ownership are not filtered. There are no nonfunctional options pretending to support them. UI languages are PT-BR and EN-US, selected through Minecraft's language setting; the mod does not change that global preference.

## Troubleshooting

| Symptom | What to check |
|---|---|
| Minecraft will not start / missing dependency | Use Minecraft 1.20.1, Fabric Loader 0.15.11, Fabric API 0.92.2+1.20.1, and Java 17. Read the first relevant exception in the log |
| Wrong API or Loader version | Check full JAR versions and launcher profile. An API for 1.20.2 is incompatible with this target |
| Wrong Java | Check the installation's runtime setting; a compatible launcher-supplied Java 17 is enough |
| Mod not loaded | Verify the instance-specific `mods` folder and log entry `hideclanbysemi`; do not use a sources/development JAR |
| GUI does not open | Enter a world; check Right Shift in native Controls. Try `/hideclanbysemi` |
| Key conflicts | Remap or clear conflicting bindings; inspect the `⚠` warnings |
| Automatic detection fails | Inspect real TAB/team/nametag data in diagnostics. Set your actual manual clan tag or register allies |
| Incorrect suggestions | Keep CONFIRMED, review exceptions, ignore server ranks, or disable the misleading source |
| Allies remain visible | Enable the mod, select a hiding mode, check confidence, exceptions, proximity, distance, spectator settings, and whether reveal is held |
| Transparency looks wrong | Test HIDDEN/NORMAL, then reproduce without shaders/other visual mods; record exact versions |
| Reveal does not work | Check activation, non-NORMAL main mode, feature toggle, focus, closed menus, eligible allies, and binding conflicts |
| Corrupt settings | Keep the originals and `.invalid-*` backups. Use GUI resets when possible; preserve a backup before moving damaged files aside |
| Old settings did not migrate | Check the correct installation directory, presence of old folder, migration log, and whether any new directory already exists |
| Both mods installed / conflicts | Remove the legacy JAR, use matching dependencies, and test without optional mods before adding them back individually |

Find `logs/latest.log`, `crash-reports/`, and `config/hideclanbysemi/` under the active installation's game directory. Before sharing logs publicly, remove personal information, private server addresses, credentials, and tokens. Do not upload full personal configuration folders unnecessarily.

## Development and project structure

| Development component | Version |
|---|---|
| JDK | 17 |
| Gradle Wrapper | 8.7 |
| Fabric Loom | 1.6.12 |
| Yarn mappings | 1.20.1+build.10, v2 |
| Fabric Loader / API | 0.15.11 / 0.92.2+1.20.1 |
| SpongePowered Mixin | 0.8.5, Fabric distribution 0.13.3, provided by Loader |
| Gson | 2.10, provided by Minecraft |
| SLF4J API | 2.0.1, provided by Minecraft; local migration logging |
| JUnit Jupiter | 5.10.2, tests only |

Use a **JDK 17** and set `JAVA_HOME` if necessary. No private machine files, `.tools` directory, or local dependency JARs are required by the build. The Wrapper downloads Gradle/dependencies on first use; this is build-tool traffic, not runtime mod communication.

Windows:

```bat
gradlew.bat clean test build
gradlew.bat test
gradlew.bat runClient
```

Linux/macOS:

```bash
chmod +x gradlew
./gradlew clean test build
./gradlew test
./gradlew runClient
```

The POSIX wrapper uses LF and the Windows wrapper uses CRLF through `.gitattributes`. The executable bit for `gradlew` is recorded in Git; for local copies without Git metadata, use `chmod +x gradlew`, since NTFS alone does not record a POSIX executable bit. No Linux/macOS execution is claimed from the Windows validation.

The build produces:

- **Installable, Loom-remapped:** `build/libs/HideClanBySemi-1.0.0-mc1.20.1.jar`.
- **SHA-256:** the same filename followed by `.sha256`, generated by the `sha256` task included in `build`.
- **Sources:** `build/libs/HideClanBySemi-1.0.0-mc1.20.1-sources.jar`; not installable as the mod.
- **Development JARs:** may appear in build subdirectories; do not distribute them as the release.
- **JUnit HTML report:** `build/reports/tests/test/index.html`.

`dev.hideclanbysemi` contains `client`, `config`, `profile`, `combat`, `detection`/`detection.strategy`, `rendering`, `reveal`, `gui.components`/`gui.screen`, `hud`, `keybind`, `command`, `notification`, `diagnostic`, `mixin`, and `util`. Business rules remain separate from Minecraft integration. Main settings are in `gradle.properties`; the Gradle project is **HideClanBySemi**. Tests and fixtures are excluded from the installable JAR. The remote repository is [Semi7708s/HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi). No CI, Jenkins, release automation, or publication service is configured.

Official technical references: [Fabric API artifact](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.92.2%2B1.20.1/), [Yarn artifact](https://maven.fabricmc.net/net/fabricmc/yarn/1.20.1%2Bbuild.10/), and [Yarn 1.20.1 method signatures](https://maven.fabricmc.net/docs/yarn-1.20.1%2Bbuild.10/). Actual test results, API changes, and pending checks are in [VALIDATION.md](docs/VALIDATION.md).

## Downloads and release types

Publishing to GitHub Releases is pending. Follow the [Releases page](https://github.com/Semi7708s/HideClansBySemi/releases) in the [HideClansBySemi repository](https://github.com/Semi7708s/HideClansBySemi). When a version is published, verify **Minecraft 1.20.1**, **Fabric**, and the full artifact filename before downloading.

- **Stable releases:** versions explicitly published as stable after their stated validation.
- **Pre-releases:** experimental releases, with limitations described in the release notes.
- **Development builds:** local/in-progress artifacts; a successful build does not make them a validated stable release.

Version `1.0.0` is the project version; it does not by itself establish public release or complete in-game validation.

## Download integrity

SHA-256 detects whether the downloaded bytes differ from the owner's published file. Compare the full calculated hash with the `.sha256` file from the same release. A matching hash verifies bytes, not publisher identity when both files come from an untrusted source.

PowerShell:

```powershell
Get-FileHash .\HideClanBySemi-1.0.0-mc1.20.1.jar -Algorithm SHA256
```

Linux:

```bash
sha256sum HideClanBySemi-1.0.0-mc1.20.1.jar
```

macOS:

```bash
shasum -a 256 HideClanBySemi-1.0.0-mc1.20.1.jar
```

## License and credits

**A project license has not been selected.** No license grant or open-source status is claimed. The owner must decide the license before public distribution. Existing Gradle Wrapper notices and third-party identifiers/attributions are preserved; dependencies retain their respective licenses. No authors, contributors, or organizations have been invented or added as project credits.
