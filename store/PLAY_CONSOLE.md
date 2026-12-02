# Google Play Console: what to enter

Everything below matches the app as built. Text and images live in
`fastlane/metadata/android/en-US/` (the same folder F-Droid reads).

## Upload

- Upload `math-me-up-<version>.aab` from the GitHub Release to Play Console (Play accepts only
  app bundles for new apps). The `.apk` is for GitHub and F-Droid users.
- The app targets Android 16 (API level 36), as Play requires for new apps and updates from
  2026-08-31.
- Turn on Play App Signing when asked. The key in the repository secrets then becomes your
  upload key; keep it backed up.

## Main store listing

| Field | Value | Limit |
| --- | --- | --- |
| App name | `title.txt`: Math Me Up: Fill the Gap | 30 |
| Short description | `short_description.txt` | 80 |
| Full description | `full_description.txt` | 4000 |
| App icon | `images/icon.png`, 512 × 512 PNG | required |
| Feature graphic | `images/featureGraphic.png`, 1024 × 500 PNG | required |
| Phone screenshots | `images/phoneScreenshots/1.png` to `7.png`, 1080 × 1920 (9:16) | 2 to 8 |
| 10-inch tablet screenshots | `images/tenInchScreenshots/1.png`, `2.png`, 2560 × 1440 (16:9) | up to 8 |

The phone frames are drawn in a Pixel 11 Pro style in the orange Canyon colour. They are an
illustration, not Google's official device art, and carry no Google or Pixel branding.

## App category and contact

- App or game: **Game**
- Category: **Educational** (alternative: Puzzle)
- Tags: Math, Brain games, Educational
- Email: your support address (required, shown publicly)
- Website: https://github.com/a-mayur/math-me-up-android-game

## App content

| Section | Answer |
| --- | --- |
| Privacy policy | https://github.com/a-mayur/math-me-up-android-game/blob/main/PRIVACY.md (change `main` if your branch differs) |
| Ads | No, the app contains no ads |
| App access | All functionality is available without special access |
| Content rating (IARC questionnaire) | Category: Game. Violence, fear, sexuality, language, drugs, gambling, user interaction, sharing location, digital purchases: all **No**. Expected rating: Everyone / PEGI 3 |
| Target audience | All ages. Choosing ages under 13 puts the app under the **Families policy**; it complies (no ads, no data collection, no third-party SDKs) |
| Data safety | Collects data: **No**. Shares data: **No**. (No data is collected, so the encryption and deletion questions do not apply) |
| Government, financial, health, news app | No |

## Release notes

`changelogs/<versionCode>.txt`, for example `changelogs/10100.txt` for 1.1.0.
