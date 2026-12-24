# Kagaz

Sarkari kaam ke documents ki checklist. Offline, no login, no ads.

Unofficial guide — official portal se verify karein.

## Build (GitHub Actions)

Push to `main` → Actions → "Build debug APK" → artifact download → install.

Local: `bash tools/sync-content.sh && ./gradlew assembleDebug`

## Content update

1. `docs/content/*.json` edit karo, `version` badhao
2. `bash tools/sync-content.sh`
3. push

App 12 ghante me naya content khud le lega.

## Release

`release.yml` manually chalao. Secrets: `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
