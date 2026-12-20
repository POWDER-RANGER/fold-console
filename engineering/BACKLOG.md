# Backlog

Highest value first. Each item names how to verify it.

1. **Stable signing key.** Keep a debug keystore as a GitHub Actions secret so every build installs over
   the last one. Verify: two CI builds install in sequence without uninstalling.
2. **Device test pass on the Z Fold.** Walk the HANDOFF.md checklist on the inner and cover screens;
   record results here. Verify: checklist filled in with dates.
3. **Shizuku UserService.** Replace the reflective `newProcess` call with a bound UserService that only
   accepts force-stop, disable-user and enable for allow-listed packages. Verify: actions still work; unit
   test the allow-list.
4. **Real data from source apps where they expose it.** Candidates: Termux:API (via `termux-*` intents),
   RethinkDNS and TrackerControl exported logs, Network Survey's exported files. Each must stay local and
   opt-in. Verify per app, and mark rows LIVE only when read.
5. **Cover-screen quick actions that act.** "Lockdown now" could turn on the VPN firewall app and freeze a
   chosen set through Shizuku, after a confirm. Verify on device.
6. **Timeline export.** Save the timeline to a local file the user picks (Storage Access Framework).
7. **More skins** (see THEMING.md), and a skin preview grid.
8. **Instrumented UI tests** (Compose test rules on an emulator in CI) for layout switching, tabs and the
   Custom picker.
9. **Release build** with R8 and a signed release artifact once item 1 lands.
