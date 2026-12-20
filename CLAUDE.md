# Standing engineering assignment

Implement substantive, tested improvements to Fold Console. Read [HANDOFF.md](HANDOFF.md),
[engineering/STATUS.md](engineering/STATUS.md) and [engineering/BACKLOG.md](engineering/BACKLOG.md) first,
pick the highest-value actionable item, implement it, verify it, and record it in STATUS.md.

Rules:
- Work on a feature branch and open a pull request. Never push to `main`. Never force-push.
- Keep `:core` free of Android imports; put logic there and unit test it.
- Preserve: no INTERNET permission, no telemetry or analytics, Shizuku actions limited to the console's
  app list and never aimed at Shizuku itself, placeholders always marked as placeholders.
- Every CI build produces a uniquely named APK `fold-console_v<versionName>_<UTC stamp>.apk`. Keep it that way.
- Never commit signing keys, credentials, device identifiers (IMEI, EID, phone numbers) or personal data.
- Report results honestly: say what CI verified, what was tested on a device, and what is untested.
- Budget: take the smallest step that proves progress. With 25% of a usage window left, finish only the
  current item; with 10% left, update STATUS.md and stop. No unattended loops.
