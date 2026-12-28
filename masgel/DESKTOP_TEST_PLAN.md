# Desktop v1.0.0 candidate acceptance plan

## Windows 10/11
- Launch fresh portable build; complete onboarding; QRIS must appear once. Dismiss, quit, launch again; it must appear again. Minimize to tray and reopen, or launch a second instance: QRIS appears again. Confirm "I have donated" shows thanks without making a payment or storing donor data.
- Check desktop/start menu/tray/installer/helper and About labels for MasGel identity. Legal credits remain accurate.
- Verify light/dark modes, 800px minimum width, sidebar, Home, library, search, playback, lyrics, settings, and media keys.
- Verify share song, playlist, album, artist, podcast: link begins with the MasGel HTTPS landing page; with app closed and open, select Open and verify intended media. Browser may require user confirmation. Test one malformed ID, duplicate parameters, and a missing app.
- Test timestamp on local playback, and log cast/remote limitations. Verify no arbitrary redirect URL is accepted.
- Check sign-in, backup/restore, Discord, and updates from this desktop repo; ensure upstream app preferences and installation are untouched.
- Build installer (unsigned development artifact until configured signing). Verify uninstall and upgrade paths separately; check file signatures and hashes before distribution.

## Linux / macOS
Repeat donation, visual, link, playback, package and OS registration checks on native hosts. Linux: test XDG desktop handler. macOS: test Launch Services scheme and Gatekeeper; configure notarization/signing for release.

## Current local result
- PASS: JavaScript link validation, including rejected malformed and injected redirects.
- BLOCKED: Gradle wrapper download (network unreachable); no compilation or real-device results claimed.
