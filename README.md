# Math Me Up

A free, open-source Android maths game for all ages. Fill the missing digit in an
addition or subtraction, see right or wrong, and the next puzzle appears after 2 seconds.

- **Level 1:** all 330 single-digit puzzles. Clear it by getting every one right.
- **Level 2:** endless two-digit puzzles, unlocked after clearing level 1.
- **Private by design:** the app has no permissions at all, not even `INTERNET`,
  so Android blocks every network call. No ads, analytics or accounts.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" width="720" alt="Math Me Up: fill the gap, level up">
</p>

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Fill the gap: a level 1 puzzle waiting for an answer">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Know right away: a right answer shown in green">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Level 2: a two-digit puzzle with a wrong answer shown in red">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="Clear all 330: the Level 1 cleared screen with a trophy">
</p>
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="200" alt="Cosy dark mode: a level 2 puzzle in the dark theme">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="200" alt="Switch levels anytime: the level picker sheet">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="200" alt="Just the game: no ads, no tracking, works offline, open source">
</p>

On tablets, the puzzle and keypad sit side by side:

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/1.png" width="420" alt="Tablet in landscape, light theme">
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/2.png" width="420" alt="Tablet in landscape, dark theme">
</p>

## Status

All 7 phases of the build spec are done: project setup, puzzle engine, game logic, the
screens (light and dark theme, level picker sheet, Level 1 cleared screen, two-column layout
on tablets and in landscape), saving progress on the phone, layouts checked on every
screen size, and the app icon, splash screen, About screen and short animations.

## Build

Requirements: JDK 17 or newer, Android SDK with platform 36.

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
scripts/check-no-permissions.sh app/build/outputs/apk/debug/app-debug.apk
```

The unit tests include Robolectric screenshot tests; they write PNGs of the main screens to
`app/build/outputs/roborazzi/`. `ScreenSizesTest` draws 16 screen sizes (320 × 568 dp phones
to 10" tablets, foldables, landscape, system text at 130 % and 200 %) into
`app/build/outputs/roborazzi/sizes/` and fails if any key or button is cut off.

## Releases

GitHub Actions runs only when you push a version tag. It runs the unit tests, lint and a CodeQL
security scan (results in the repository's Security tab), builds
a signed release APK and app bundle (AAB), checks the APK has no permissions, and publishes a
GitHub Release with both files and their SHA-256 checksums. Upload the `.aab` to Google Play. Nothing runs on ordinary pushes or pull requests.

1. Set the new version in `version.properties` (for example `versionName=1.2.3` and
   `versionCode=10203`; the build fails if they do not match) and add
   `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` with the release notes.
2. Commit and push.
3. Tag and push the tag; it must be `v` + `versionName`, or the workflow stops:

```bash
git tag v1.2.3
```

```bash
git push origin v1.2.3
```

`versionCode` is `major × 10000 + minor × 100 + patch`. F-Droid reads the same file; see
[store/FDROID.md](store/FDROID.md).

One-time setup: create a release key, then in Settings > Environments create an environment
named `release` with yourself as **required reviewer** and a deployment rule limited to tags
`v*`. Add the key there as environment secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD`. Every tag push then waits for your approval in the Actions tab
before anything is built or signed. The workflow stops with an error if a secret is missing.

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

Privacy policy: [PRIVACY.md](PRIVACY.md). Security issues: see [SECURITY.md](SECURITY.md). Store listing text and images:
`fastlane/metadata/android/en-US/`; Play Console answers: [store/PLAY_CONSOLE.md](store/PLAY_CONSOLE.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).
