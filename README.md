# Fold Console

A launch pad and live console for the F-Droid tools on a Samsung Galaxy Z Fold, inside one app.
Nothing goes on the home screen. No root, no network calls, no telemetry, no analytics.

- **Inner screen:** two panes. Tiles on the left, a shared timeline on the right.
- **Cover screen:** a quick glance (radio, network, control, latest event) with two quick actions.
- **Layouts:** Recon, Lockdown, Field, and Custom (mix any of the 12 tiles; saved on the phone).
- **Tabs:** All, Network, Radio, Control, Device.
- **Tiles:** each names its source app, opens it by package, says "not installed" when it is missing,
  and offers Stop (force-stop, freeze, unfreeze) through Shizuku.
- **Skins:** swappable looks (Night, Daylight). See [THEMING.md](THEMING.md).

Status: v0.1.0, first installable build. See [engineering/STATUS.md](engineering/STATUS.md).
Working on this repo as an agent or contributor: start with [HANDOFF.md](HANDOFF.md).

## Install

1. Open the repo's **Actions** tab, pick the latest green **build** run.
2. Download the artifact named `fold-console_v<version>_<UTC stamp>.apk` (GitHub zips it).
3. Unzip and install the APK on the phone (allow installs from your file manager when asked).

The APK is signed with the CI runner's throwaway debug key. Each CI run uses a fresh key, so to
move between builds from different runs, uninstall the old one first.

## What reads live and what is a placeholder

| Tile | Live on the phone (public APIs, no root) | Placeholder (only the source app has it) |
|---|---|---|
| Cell towers | Serving cell type, ID, PCI, signal dBm, operator | |
| Wi-Fi scan | Networks seen, busiest channel | |
| GPS fix | Satellites used of visible, accuracy | |
| Live traffic | Whole-phone rate in KB/s | Top talker (PCAPdroid) |
| Firewall and DNS | VPN firewall on/off, Private DNS host | Blocked today (RethinkDNS / NetGuard) |
| Trackers | | Both rows (TrackerControl) |
| Frozen apps | Frozen console apps (disabled or hidden) | Last frozen (Hail) |
| App permissions | | Both rows (App Manager) |
| Shizuku | Service state | ADB pairing |
| CPU and heat | Thermal status, battery temp, fastest core clock | |
| Sensors | Sensor count | Live reading (phyphox) |
| App audit | Console apps installed of 18 | Most trackers (Exodus) |

Placeholders are drawn in italics with the app's name, so they are never mistaken for readings.

## Build locally

```
./gradlew :core:test :app:assembleDebug
```

Needs JDK 17 and the Android SDK (platform 36). Without the Android SDK, test the pure-Kotlin core alone:

```
FC_CORE_ONLY=1 ./gradlew :core:test
```

## License

Not yet chosen. All rights reserved until a license file is added.
