# Publishing on F-Droid

F-Droid builds Math Me Up from this repository's source and signs it with F-Droid's own key.
The F-Droid copy therefore updates only from F-Droid; switching between the F-Droid and the
GitHub/Google Play copy means uninstalling first, which deletes saved progress.

## Before the first submission

1. Release v1.1.0 the normal way (see "Releasing" in README.md). The recipe builds tag `v1.1.0`.
2. Check the recipe passes F-Droid's linter (already checked when it was written):
   `fdroid lint org.mathmeup.app` inside a checkout of fdroiddata.

## Submit (one time)

1. Create a GitLab account and fork https://gitlab.com/fdroid/fdroiddata.
2. In your fork, add `fdroid/org.mathmeup.app.yml` from this repository as
   `metadata/org.mathmeup.app.yml`.
3. Open a merge request titled "New app: Math Me Up". F-Droid's CI builds the app; a reviewer
   may ask questions in the merge request.

After it is merged, F-Droid checks for new `v*` tags and reads the version from
`version.properties`, so later releases reach F-Droid without another merge request.
Store text, screenshots and the changelog come from `fastlane/metadata/android/en-US/`.

## What F-Droid shows

- **Anti-feature "Non-free assets"**: the name, logo and icon are all rights reserved
  (see branding/LICENSE). F-Droid lists this warning on the app page.
- Categories: Educational Game, Puzzle Game. License: GPL-3.0-or-later.
