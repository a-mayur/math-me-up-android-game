# Math Me Up

A free, open-source Android maths game for all ages. Fill the missing digit in an
addition or subtraction, see right or wrong, and the next puzzle appears after 2 seconds.

- **Level 1:** all 330 single-digit puzzles. Clear it by getting every one right.
- **Level 2:** endless two-digit puzzles, unlocked after clearing level 1.
- **Private by design:** the app has no permissions at all, not even `INTERNET`,
  so Android blocks every network call. No ads, analytics or accounts.

## Status

Phases 0 to 4 of the build spec are done: project setup, puzzle engine, game logic, the
screens (light and dark theme, level picker sheet, Level 1 cleared screen, two-column layout
on tablets and in landscape) and saving progress on the phone.

## Build

Requirements: JDK 17 or newer, Android SDK with platform 36.

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
scripts/check-no-permissions.sh app/build/outputs/apk/debug/app-debug.apk
```

The unit tests include Robolectric screenshot tests; they write PNGs of the main screens
(phone, small phone with large text, tablet landscape, light and dark) to
`app/build/outputs/roborazzi/`.

## Releases

GitHub Actions runs only when you push a version tag. It runs the unit tests and lint, builds
a signed release APK and app bundle (AAB), checks the APK has no permissions, and publishes a
GitHub Release with both files and their SHA-256 checksums. Upload the `.aab` to Google Play. Nothing runs on ordinary pushes or pull requests.

```bash
git tag v1.0.0
git push origin v1.0.0
```

Tags must look like `v1.2.3` (minor and patch 0 to 99). The tag sets `versionName` (`1.2.3`)
and `versionCode` (`major × 10000 + minor × 100 + patch`, so `10203`).

One-time setup: create a release key and add it as repository secrets
(Settings > Secrets and variables > Actions): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD`. The workflow stops with an error if any is missing.

```bash
keytool -genkeypair -v -keystore math-me-up-release.jks -alias mathmeup -keyalg RSA -keysize 4096 -validity 10000
```

```bash
base64 -w0 math-me-up-release.jks > keystore.b64
```

Keep the `.jks` file and its passwords backed up somewhere safe and never commit them. If the
key is lost, phones that installed the app cannot take updates signed with a new key.

## Code layout

| Package | Job |
| --- | --- |
| `engine` | Builds puzzles and checks answers. Pure Kotlin, no Android code. |
| `game` | `GameViewModel`: streaks, 2 s auto-advance, level unlock and switching. |
| `data` | `ProgressStore`: saves progress with DataStore, on this phone only. |
| `ui` | Compose screens, theme and keypad. Draws `GameState`; no game logic. |

## License

Copyright (C) 2026 a-mayur.

The source code is licensed under the GNU General Public License v3.0 or later
(`GPL-3.0-or-later`); see [LICENSE](LICENSE). Anyone who distributes a modified version
must publish its source under the same license.

The bundled Fredoka font is licensed under the SIL Open Font License 1.1; see
[fonts/OFL.txt](fonts/OFL.txt).

The Math Me Up name, logo, icon and store artwork are **not** covered by the GPL; see
[branding/LICENSE](branding/LICENSE). If you distribute a fork, give it your own name and logo.

Privacy policy: [PRIVACY.md](PRIVACY.md). Store listing text and images:
`fastlane/metadata/android/en-US/`; Play Console answers: [store/PLAY_CONSOLE.md](store/PLAY_CONSOLE.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).
