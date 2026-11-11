# Release runbook

**Target:** Expressive Files 1.1.0-alpha01 (versionCode 2), minSdk 24, targetSdk 36,
compileSdk 37.

## Prerequisites

- JDK 21 (`JAVA_HOME` must point to it)
- Android SDK 37, build-tools 37.0.0, NDK 27.2.12479018
- Initialized submodules
- Material3 is pinned to `1.5.0-rc01`; do not rely on the Compose BOM for it. The
  Compose backend tracks the alpha BOM (`compose-bom-alpha:2026.11.00`).

## Versioning

`versionCode` and `versionName` live in `app/build.gradle`. Every published build
must increment `versionCode`. The fastlane changelog is
`fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.

## Signing

Never commit keystores or passwords. The release config reads, in order:

1. `signing.properties` in the repository root (gitignored)
2. Environment variables `STORE_FILE`, `STORE_PASSWORD`, `KEY_ALIAS`,
   `KEY_PASSWORD`
3. An interactive prompt

Example `signing.properties`:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

CI should provide the same values as encrypted environment secrets and must not
print them.

## Build and verify

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

# Fast feedback
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug

# Release APK
./gradlew :app:assembleRelease

# Play Store bundle
./gradlew :app:bundleRelease
```

Artifacts:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

Verify the release signature before publishing:

```bash
$ANDROID_HOME/build-tools/37.0.0/apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
```

The certificate must match the Play Console upload key. A debug or self-signed
test key is acceptable only for local smoke builds.

## Release checklist

- [ ] `:app:testDebugUnitTest` passes.
- [ ] `:app:lintDebug` passes with no errors.
- [ ] `:app:assembleRelease` and `:app:bundleRelease` pass.
- [ ] Release APK installs and launches on API 24 and API 36.
- [ ] Light, dark, true black and dynamic color checked.
- [ ] 200% font scale, RTL and TalkBack smoke test.
- [ ] Version code and fastlane changelog match.
- [ ] `README.md` and `PRIVACY.md` are current.
- [ ] The GPLv3 attribution to Material Files remains visible in About/licenses.

## Verification record

Local verification on 2026-11-07 for 1.1.0-alpha01 (versionCode 2):

- `:app:testDebugUnitTest` — 34 tests, 0 failures (added `CreateFabMenuTest`).
- `:app:lintDebug` — 0 errors.
- `:app:assembleDebug`, `:app:assembleRelease`, `:app:bundleRelease` — passed.
- Release APK (`versionCode 2`, `1.1.0-alpha01`) V2-signed with the local test key;
  12 MB vs 38 MB debug.
- API 24 (`expressive-api24`): German file list renders, folder navigation and
  empty states work, 0 fatals.
- API 35: file list (16 folders, 110 files), permission rationale sheet, folder
  navigation, and the full reworked FAB flow (expand → staggered menu → New folder
  sheet → created `AlphaTest`, list refreshed) verified with screenshots,
  0 fatals.

Local verification on 2026-11-07 (after the release-hardening pass):

- `:app:testDebugUnitTest` — 33 tests, 0 failures (added `FileGridTest` and
  `SettingsStateBuilderTest`; previously 28).
- `:app:lintDebug` — 0 errors.
- `:app:assembleDebug` — passed.
- `:app:assembleRelease` — passed, V2-signed test APK verified with `apksigner`.
- `:app:bundleRelease` — passed.
- Release APK installs and launches on emulator `sdk_gphone64_arm64`, API 35.
- Files, Favorites, Settings, selection, FAB menu, true black, 200% font scale and
  medium rail were smoke-tested.
- Release APK installs and launches on API 24 (`expressive-api24`, Android 7.0).
- Arabic (`ar-SA`) run is RTL: mirrored navigation, RTL system bar, Arabic Compose
  strings and correct selected-row check icon. All back/chevron icons now use the
  auto-mirrored variants, and `ar`/`de` locale coverage is complete.
- German (`de-DE`) run renders long labels without clipping the file rows.
- UIAutomator accessibility tree: 29/29 clickable nodes have a text or content
  description; the selected row exposes `selected=true`.
- Expanded two-pane layout verified at 1920x1200 (1920dp wide): selection shows
  properties in the right pane.
- Store phone screenshots were replaced with 1080x1920 captures; tablet screenshots
  were captured at 1920x1200.
- Image preview decodes with `inSampleSize` downsampling (max 2048px) so large
  photos cannot OOM the viewer.
- `FavoritesStore` marks itself loaded even when the disk read fails, so one bad
  read cannot cause repeated disk IO.
- All supported locales now have complete Compose translations; native review is
  still recommended.
- File-row screenshot goldens run in `:app:testDebugUnitTest`.

Local verification on 2026-11-08 for 1.1.0-alpha02 (versionCode 3):

- `:app:testDebugUnitTest` — 47 tests, 0 failures (added
  `RouteTransitionDirectionTest` and `BreadcrumbMapperTest`; expanded
  `SettingsStateBuilderTest`).
- `:app:lintDebug` — 0 errors.
- `:app:assembleDebug`, `:app:assembleRelease`, `:app:bundleRelease` — passed.
- Release APK (`versionCode 3`, `1.1.0-alpha02`, 12 MB) V2-signed with the local
  test key, verified with `apksigner`; AAB produced alongside.
- All 33 locales carry the full `strings_compose` key set (140 strings each);
  XML parses clean and `MissingTranslation` stays a warning-only fallback.
- Fastlane changelogs added for versionCode 3 (`en-US`, `zh-CN`).
- One environment note: a long-lived Gradle daemon hit heap OOM in
  `:app:packageDebug`; a fresh daemon (`./gradlew --stop` first) builds clean on
  the repo's 2 GB heap. Retry with a fresh daemon before touching heap settings.

The local test key is not a store key. Replace it with the Play upload key before
publishing.

## Known release constraints

- Material3 `1.5.0-rc01` is a release candidate. Pin it, review the diff on each
  upgrade, and keep the Compose BOM at 2026.11.00 until the next coordinated bump.
- Coordinated Compose bump procedure (all three move together or not at all):
  1. `androidx.compose:compose-bom-alpha`, `material3`, and the
     `activity-compose` / `lifecycle-*-compose` alphas in `app/build.gradle`.
  2. Keep the `material3` explicit pin (deliberately newer than any BOM); never
     add a stable `compose-bom` platform line alongside the alpha BOM.
  3. Verify with `./gradlew :app:testDebugUnitTest :app:lintDebug
     :app:assembleRelease` plus the API 24 and API 35 smoke runs from
     `docs/TESTING.md`. `StaticGuardTest.bomTriple_staysCoordinated` locks the
     pinned set against accidental drift.
- All shipping Compose strings are externalized in
  `app/src/main/res/values/strings_compose.xml`. All 33 locales carry the full
  key set (draft translations; native review still recommended).
