# Contributing to Math Me Up

Thanks for helping!

## License of contributions

By contributing, you agree your contribution is licensed under GPL-3.0-or-later, the same
as the project.

Sign off every commit to certify the [Developer Certificate of Origin](https://developercertificate.org/):

```bash
git commit -s
```

## Rules

- Start every new source file with `// SPDX-License-Identifier: GPL-3.0-or-later`.
- Never add a permission to the manifest. Run `scripts/check-no-permissions.sh` on your APK; the release workflow fails if the APK has any.
- No analytics, ads, crash reporting or any other library that can send data off the device.
- Keep puzzle logic in `engine` free of Android code, and cover changes with unit tests.
- Run `./gradlew assembleDebug testDebugUnitTest lintDebug` before opening a pull request.
