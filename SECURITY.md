# Security policy

## Supported versions

Only the latest release on the
[Releases page](https://github.com/a-mayur/math-me-up-android-game/releases) gets security fixes.

## Reporting a vulnerability

Please report privately, not in a public issue:
[report a vulnerability](https://github.com/a-mayur/math-me-up-android-game/security/advisories/new).

Include what you found, how to reproduce it, and the app version (Settings > Apps > Math Me Up).
You will get a reply on the report. Once a fix is released, the advisory is published.

## Scope

Math Me Up has no network access (it requests no Android permissions) and stores only game
progress on the device. Reports about these are especially welcome:

- anything that lets the app send or receive data, or read data outside its own storage;
- a release APK or app bundle not signed with the project's key
  (certificate SHA-256 `9E:F7:34:02:3F:A4:4E:AF:D9:E9:F5:9A:88:B3:1B:3B:62:73:9F:A7:12:F0:BB:F1:C5:49:E1:85:3D:1F:8A:B4`);
- problems in the release workflow that could leak the signing key or publish altered files.
