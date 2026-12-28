# MasGel Music Desktop

A separate, GPL-3.0 desktop continuation of MasGel Music Android, maintained by MasGel Project. It reuses the Kotlin Multiplatform/Compose Desktop player engine from the existing project, with its own visual identity, installation/data paths, release repository, and share links. This repository does not publish the Android app.

**Version:** 1.0.0 desktop development candidate.
**Product identification:** MasGel Music · `com.bogelproject.music.desktop`.

## Features in this candidate

- Home redesign, branded expanded navigation rail, violet/teal accents and rounded component shapes. Existing library, search, lyrics, playback, queue, settings, tray and other desktop player functions are retained in source.
- Optional QRIS donation dialog on every app start (after first-run onboarding) and on reopen from the system tray or a second launcher instance. The previous MasGel Android QRIS image is reused unchanged. There is no payment verification, tracking, or feature gating.
- Share tracks, albums, artists, playlists and podcasts via MasGel HTTPS links. A landing page attempts to open the registered `masgel-music://` URI, with an explicit Open button and Release download fallback. OS and browser confirmation may be required; portable builds must be launched once to register. Share links require GitHub Pages deployment.
- Independent desktop release discovery; manual updates from MasGel GitHub Releases until a tested/signed installer update path is ready.
- Upstream remote crash reporting disabled unless an owned `MASGEL_SENTRY_DSN` is configured and the user opts in.

## Build and test

Source contains Android and shared target modules needed by the existing Gradle graph; no copied Android publishing workflows are enabled. Use JDK **25.0.5.1 or a newer Java 25 update** as required by the existing desktop packaging script. Install Python 3, Android SDK, platform-specific build tools and native dependencies. On Windows, .NET 10 and WiX are used for the login helper and installers; on macOS this source requires macOS 15 or newer for native playback.

Restore exact pinned dependencies: `python masgel/scripts/fetch-dependencies.py`.

| Platform | Build tasks (use gradlew.bat on Windows) |
|---|---|
| Windows x64 | `:desktopApp:assembleWindowsRelease`, `:desktopApp:packageReleaseExe`, `:desktopApp:packageReleaseMsi` |
| Linux x64 | `:desktopApp:packageReleaseDeb`, `:desktopApp:packageReleaseRpm`, `:desktopApp:createAppImageLocal` |
| macOS ARM64 | `:desktopApp:packageReleaseDmg` |

GitHub Actions → **Build MasGel Music Desktop** → Run workflow. Choose Windows first. Artifacts are development builds, not automatically published releases, and may be unsigned. Install and test on real devices before release.

Tests: `node masgel/tests/deep-links.test.mjs` plus `./gradlew :desktopApp:jvmTest :shared:desktopTest`.

### Enable share links
Go to repository **Settings → Pages → Build and deployment → Source: GitHub Actions**. Run **Deploy share link page** in Actions. Example format:
`https://bogelproject.github.io/MasGel-Music-Desktop/open/?kind=song&id=VIDEO_ID`

The landing page is restricted to validated media IDs. It does not accept arbitrary redirect URLs or capture credentials. Older Metrolist-compatible URI parsing remains internal for legacy imports; the new registered product scheme is MasGel-owned. Timestamp seeking works on local playback paths; remote playback/casting requires testing.

## Current verification

The link-page tests and static repository checks passed locally. The Gradle wrapper could not download Gradle in the development environment, so native compilation, installer generation, desktop link registration, playback and visual/runtime testing are **not yet verified**. The workflow is intended to exercise those paths. Linux, macOS, signed distribution, third-party integrations, and any alternative upstream packaging formats still require platform-specific validation.

## License and source provenance
This is a derivative of Metrolist v14.2.0 (GPL-3.0), via MasGel Music Android. Preserve upstream copyright headers, dependencies, and contributor notices in [LICENSE](LICENSE), [credits](masgel/CREDITS.md), [source provenance](UPSTREAM_VERSION.json), and the in-app open-source credits. Product names and app artwork are MasGel-branded, but the legal credits and source compatibility identifiers are not erased. Only access music content with appropriate rights and permissions.

Android source reference: https://github.com/bogelproject/MasGelz-Music
Exact source snapshot: `c60054e2ef9372b67e221849f044739de7a2eb9bbcb395ed8836ce7b339ae5c1`.
