# Status

## v0.1.0 (first build)

Built and verified:
- `:core` (pure Kotlin): tile catalog (12 tiles, 18 apps), presets, tabs, Custom picks and their codec,
  tile row mapping (live, placeholder, needs permission, waiting), cover glance lines, shared timeline
  with change detection, Wi-Fi channel math, skin model with WCAG contrast checks.
  31 unit tests, run locally (JDK 21, core-only mode) and in CI.
- `:app` (Android, Compose): two-pane inner screen at 600dp and wider; cover glance below 600dp with
  "Show all tiles here"; layout pills; tabs; Custom picker; tiles with Open and Stop; Shizuku force-stop,
  freeze, unfreeze; location permission banner; skin switcher; 2-second polling only while on screen.
- CI: `.github/workflows/build.yml` runs core tests, builds the debug APK, runs lint (report only),
  names the APK `fold-console_v<version>_<UTC stamp>.apk` and uploads it with a build-info file.

Verification levels (update as they change):
- Core tests: verified (local and CI).
- App compile and APK build: verified in CI on 2026-12-20 (PR #1, first run green; APK
  `fold-console_v0.1.0_20261220T045302Z.apk`, sha256 741140c6376d13d9cf1b281f32008b8a4690b90daa48c94f6bef78ee1323758a).
  The authoring machine has no Android SDK, so the app layer is only built in CI.
- Lint: runs in CI as a report; findings not yet triaged (backlog).
- On-device behavior: **not yet tested on a Galaxy Z Fold.** Everything in the app layer is unverified
  until someone installs the APK and walks through HANDOFF.md's device checklist.

Known limits:
- The APK is signed with each CI runner's throwaway debug key. Installing a build from a different run
  over an older one fails with a signature mismatch; uninstall first. Fix is backlog item 1.
- Shizuku actions call Shizuku's private `newProcess` by reflection (Shizuku 13 hides it). Works today;
  backlog item 3 moves it to a bound UserService.
- Cell readings use the cached `allCellInfo`; they can lag the modem by a few seconds.
