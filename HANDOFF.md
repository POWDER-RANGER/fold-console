# Fold Console: handoff for outside agents

This file is self-contained. It can be pasted into another app as one block.

**Who this is for**
- **Dee Dee (red team):** review the app for security and privacy problems, try to break it, and design skins.
- **Obsidian (repo and implementation):** pick backlog items, implement them on branches, and design skins.

**Repo:** https://github.com/POWDER-RANGER/fold-console (public)
**Design mockup:** https://claude.ai/artifact/8mqrpszmyw2m6nC2f4hphc (may not open for you; the screens are described below)

---

## 1. What the app is

Fold Console is one Android app that acts as a launch pad and live console for 18 F-Droid tools on a
Samsung Galaxy Z Fold (Android 17, One UI 9, locked bootloader, **no root**). It shows live readings the
phone exposes through public APIs, launches each tool by package ID, and can force-stop or freeze tools
through Shizuku. It makes **no network calls**: the manifest has no INTERNET permission.

Apps it knows (name, package ID):
App Manager `io.github.muntashirakon.AppManager`, Termux `com.termux`, Termux:API `com.termux.api`,
Hail `com.aistra.hail`, Shelter `net.typeblog.shelter`, Activity Launcher `de.szalkowski.activitylauncher`,
PCAPdroid `com.emanuelef.remote_capture`, RethinkDNS `com.celzero.bravedns`, NetGuard `eu.faircode.netguard`,
WiFiAnalyzer `com.vrem.wifianalyzer`, Network Survey `com.craxiom.networksurvey`,
Tower Collector `info.zamojski.soft.towercollector`, TrackerControl `net.kollnig.missioncontrol.fdroid`,
CPU Info `com.kgurgul.cpuinfo`, GPSTest `com.android.gpstest.osmdroid`, phyphox `de.rwth_aachen.phyphox`,
Exodus `org.eu.exodus_privacy.exodusprivacy`, Shizuku `moe.shizuku.privileged.api`.

## 2. The screens (plain description of the mockup)

Dark theme by default: near-black background (#0E1116), dark tiles (#151A22) with thin borders,
light text, blue accent (#5AA9F2), orange for Stop and warnings (#F2A65A).

**Inner screen (unfolded, 600dp and wider)**
- Header: "Fold Console", under it "Layout: <name>". On the right, a Skin button.
- Layout pills: **Recon** (Cell towers, Wi-Fi scan, GPS fix, Live traffic), **Lockdown** (Firewall and DNS,
  Trackers, Frozen apps, App permissions), **Field** (GPS fix, Sensors, CPU and heat, Cell towers),
  **Custom** (any mix of the 12 tiles, saved on the phone).
- Tabs under the header: **All, Network, Radio, Control, Device**. A tab filters the current layout.
- Left pane: tiles in a 2-column grid. In Custom, a box above the grid holds 12 toggle chips, one per tile.
  Each tile: title and category at the top, 2 or 3 readout lines in monospace, then "via <app>" and two
  buttons, **Open** and **Stop**. Empty tab: "No tiles for this tab in this layout. Pick All, or switch layouts."
- Right pane (320dp): **Shared timeline**, events from every tile newest first, each with a colored left
  bar by category (Radio blue, Network orange, Control green, Device purple).

**Cover screen (folded, under 600dp)**
- "Fold Console", "Quick glance. Open the phone for the full view."
- Four cards: RADIO (cell and signal), NETWORK (firewall on/off and traffic), CONTROL (Shizuku state,
  frozen count), LATEST EVENT (newest timeline line).
- Two buttons: **Lockdown now** and **Start recon** (each switches the layout and shows the tiles),
  and a "Show all tiles here" link for a single-column full view on the cover screen.

The 12 tiles: Cell towers, Wi-Fi scan, GPS fix (Radio); Live traffic, Firewall and DNS, Trackers (Network);
Frozen apps, App permissions, Shizuku (Control); CPU and heat, Sensors, App audit (Device).

## 3. How the repo is laid out, and why

```
core/   Pure Kotlin, no Android imports. All logic lives here so it is unit tested on any machine.
  Catalog.kt       apps, 12 tiles, categories
  Console.kt       presets, tabs, ConsoleState (layout + tab + Custom picks + skin), Custom codec
  Readings.kt      Snapshot (one poll of the phone), TileRows (snapshot -> tile lines), Glance (cover lines)
  Timeline.kt      TimelineRecorder: records only changes between snapshots
  WifiChannels.kt  frequency -> channel, busiest channel
  Skin.kt          skin model, registry, WCAG contrast math
  src/test/...     unit tests for all of the above
app/    Android app (Kotlin, Jetpack Compose, minSdk 29, target 36)
  MainActivity.kt          polling loop (every 2 s, only while on screen), permission and Shizuku hooks
  ConsoleController.kt     screen state, persistence calls, timeline feed
  data/AppLauncher.kt      installed / frozen / missing checks, launch by package
  data/Readouts.kt         battery, thermal, CPU clock, GNSS, serving cell, Wi-Fi scan, traffic, VPN, Private DNS
  data/ShizukuBridge.kt    force-stop, freeze, unfreeze through Shizuku, allow-listed
  data/Prefs.kt            SharedPreferences for layout, tab, Custom picks, skin
  ui/ConsoleScreen.kt      inner two-pane console, cover glance, tiles, timeline
  ui/SkinTheme.kt          turns a core Skin into Compose colors and sizes (S.*)
.github/workflows/build.yml   CI: tests, APK, lint, artifacts
engineering/STATUS.md    what is built and how it was verified
engineering/BACKLOG.md   next work, highest value first, with how to verify each item
THEMING.md               how to add a skin
CLAUDE.md                standing rules for coding agents
```

Why the split: the Android layer is thin and hard to test without a device; the core is where bugs would
hide, so it carries the tests. An agent without an Android SDK can still change and test the core.

## 4. Branch and pull request rules

- Never push to `main`. Never force-push. One branch per change, named `<agent>/<short-topic>`
  (for example `obsidian/stable-signing`, `deedee/skin-ember`).
- Open a pull request into `main`. The PR description says: what changed (before and after), how it was
  verified (unit test, CI, on device, or not verified), and anything left open.
- CI must be green before merge. A human merges.
- Never commit signing keys, credentials, tokens, device identifiers (IMEI, EID, phone numbers) or
  personal data. The repo is public.
- Keep the invariants: no INTERNET permission, no telemetry or analytics, Shizuku actions only on the
  18 listed apps and never on Shizuku itself, placeholder rows always marked as placeholders.

## 5. Build and test

Local, with JDK 17 and the Android SDK (platform 36):
```
./gradlew :core:test            # unit tests
./gradlew :app:assembleDebug    # APK at app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:lintDebug        # lint report at app/build/reports/
```
Local, without the Android SDK (core only):
```
FC_CORE_ONLY=1 ./gradlew :core:test
```
In GitHub Actions (`build` workflow): runs on every push to any branch, every pull request, and on demand
(Actions tab, "Run workflow"). Steps: core tests, debug APK, lint, rename, upload.

## 6. APK naming

Every CI build is named `fold-console_v<versionName>_<UTC stamp>.apk`, for example
`fold-console_v0.1.0_20261220T031500Z.apk`. The stamp is the build time in UTC, so no two builds share
a name. `versionName` comes from `app/build.gradle.kts`; bump it for each release. Local builds stamp
"local" into the app's BuildConfig and keep Gradle's default file name.

## 7. What each build ships with

Artifact `fold-console_v<version>_<stamp>.apk` (a zip from GitHub) contains:
- the APK (debug-signed with the runner's throwaway key; uninstall before installing a build from another run)
- `build-info_<stamp>.txt`: version, stamp, APK SHA-256, signing note, commit, branch, link to the CI run

Artifact `reports_<stamp>` contains the core unit test report and the Android lint report.
The run's summary page shows the APK name and its SHA-256.

## 8. Device checklist (nobody has run this yet)

Install the APK, then on the phone:
1. Unfolded: two panes show; each layout pill switches tiles; each tab filters; Custom chips add and remove
   tiles and survive an app restart.
2. Allow location from the banner: Cell towers, Wi-Fi scan and GPS fix fill in within a few seconds outdoors.
3. Open on a tile launches its app; a missing app shows "not installed" and Open is disabled.
4. With Shizuku running: Shizuku tile shows "running, needs permission", Grant asks, then "ready".
   Stop > Force stop on CPU Info closes it; Freeze makes the tile say "(frozen)"; Unfreeze restores it.
   Each action appears in the timeline.
5. Folded: the cover glance shows four cards; Lockdown now and Start recon switch layouts.
6. Skin button switches Night and Daylight; the choice survives a restart.
Record results with the date in engineering/STATUS.md.

## 9. For Dee Dee: red-team starting points

- `ShizukuBridge.run`: can any input reach `am`/`pm` other than the 18 allow-listed packages? Is there a
  path to act on Shizuku itself or on Fold Console?
- Exported components: only the launcher activity and the Shizuku provider (permission-guarded) should be exported.
- Data at rest: only layout, tab, Custom picks and skin are stored (SharedPreferences, app-private,
  `allowBackup=false`). The timeline is in memory only. Confirm nothing else is written.
- Permissions requested: location (fine/coarse), Wi-Fi state, network state. Confirm no INTERNET.
- Report findings as GitHub issues or a PR with a failing test where possible.

## 10. Invitation: design the visuals

The look is swappable. A **skin** sets colors, type sizes, tile corner and border, and spacing density,
and every screen reads it. Two ship today: **Night** (the mockup) and **Daylight** (light, high contrast).

You are invited to design new skins. Each skin is one Kotlin value in
`core/src/main/kotlin/dev/powderranger/foldconsole/core/Skin.kt`, added to `Skins.ALL`. A unit test rejects any
skin whose text is hard to read (WCAG AA). THEMING.md has every field, the rules, and a minimal example.
Proposals for new skin fields (glow, icons, fonts, header styles) are welcome as PRs that add the field
with a default, so existing skins keep working.
