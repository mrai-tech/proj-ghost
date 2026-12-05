# Proj Ghost v1.0.3

WhatsApp ban checker for Android, in the Ghost theme from Mrai's screenshots.
A checker, not a ban tool — it only reports what the checker API returns.

## Theme (exact, from the screenshots)

- Background: near-black deep purple, `#060113` → `#241B2D` / `#2D2434`,
  white halftone dot texture fading in and out + thin horizontal scanlines.
  Recreated in CSS/SVG in `android/app/src/main/assets/ghost/index.html` —
  not a plain solid colour, and not a screenshot of the original.
- Top centre: white spiral/swirl logo (SVG, also the launcher icon).
- Cards: dark transparent, thin white border, ~28px rounded corners,
  white serif caps text (`CLOSE | NEXT`, `PROJ GHOST BOT`).
- Input: `+62` country-code field + number field, both underlined.
- Confirm: `+62 857 047… is this the correct number?` — `EDIT | YES`.
- Result: verdict in monospace + full details, `EXIT | SUPPORT`.
- Serif caps for buttons, monospace for numbers / result body.

## Screens / flow

1. **Enter** — country code + number, optional "Note / Reported by" field.
2. **Confirm** — "is this the correct number?" EDIT / YES.
3. **Checking** — live check runs.
4. **Result** — verdict + details (below) + appeal-status box + SUPPORT
   (official appeal route only: WhatsApp → Settings → Help → Contact Us,
   or in-app "Request a review"). EXIT returns to the start.
5. **Settings** — Malvryx API key, history clear, and full customisation
   (see below). **History** — past checks from this app only; tap one to
   re-check it.

## Customisation — everything, like Baron's checker

All stored on this phone only (SharedPreferences `proj-ghost`), applied
live everywhere in the app:

- **App title** — default `PROJ GHOST BOT`
- **Header line** — default `BAN BY MRAI`
- **Footer line** — default `REVENGE CAN BE DELAYED BUT CAN'T BE FORGOTTEN — MRAI`
- **Banned by** — default `Mrai`; shown on a banned result as `By Mrai`
  and in the result details as the "Banned by" row. This is Mrai's own
  attribution, not a WhatsApp verdict.
- **Default country code** — default `62`
- **Note / Reported by** — optional per-check user note, always labelled
  "User note — not WhatsApp".

Settings → "Save custom" applies them, "Reset" restores the Ghost defaults.
No custom reason is ever shown as a WhatsApp reason — a custom note is
only ever a user note.

## Result details (Banchecker fields)

Phone, Ban type (`hard_ban` / `perma_ban`), Violation, Category, Appeal, EU,
Banned at, Appeal filed, Checked at, Source — plus an appeal-status box:
Rejected — Permanent Ban / In Review / No Appeal Opened / Active / Unknown.

## Checker honesty — read this before trusting a result

- **Live source:** Malvryx wp-ban-checker,
  `GET https://apis.malvryx.dev/api/tools/wp-ban-checker`, auth required.
  Free plan: 50 checks/day, 5/min, no card. Get a key at
  https://apishare.malvryx.dev/tools/wp-ban-checker and paste it in
  Settings in the app.
- **Built-in default key (v1.0.3):** Mrai's own Malvryx key
  (account even.mrai.uses.gmail@gmail.com, Free $0/month, 50 checks/day,
  key label "wp-ban-checker", created 5 Dec 2026) is the default, injected
  at build time from the `MALVRYX_API_KEY` GitHub Actions repo secret
  into `BuildConfig` — **the key value is NOT in the public repo source,
  never in a README, commit message or log.** It IS in the built APK
  (unavoidable for an embedded default): free tier, shared 50/day quota,
  rotatable from the Malvryx dashboard (Dashboard → API Keys). Settings
  still lets the user paste their own key to override it, or Clear key
  to turn live checks off entirely.
- **No key = Unknown, never faked.** With no key available the app makes
  no check and reports Unknown, with Banned at / Appeal filed as "—".
- **Live source is Malvryx, not Baron's app.** Baron's BanChecker APK
  (v2.1.2, 2026-10-20) was downloaded from his public Apache-2.0
  distribution repo `7ucg/bannchecker-apk` and inspected 5 Dec 2026:
  the repo is **APK-distribution only — no source code** (root holds only
  `Apks/`, `releases/`, `CHANGELOG.md`, `LICENSE`, `README.md`). The APK
  itself is a Flutter app that checks over a **socket / Signal-protocol
  session** (`BanCheckService`, `BanCheckSockResult`, bundled
  `libsignal` Rust library) plus an optional **Panel API key with a
  daily quota** — there is **no public HTTP endpoint in it to reuse**
  (no URL in the app binary's strings; the panel host is not published
  in plain text). So no Baron endpoint was wired in, and no Baron code,
  assets or branding were copied. Malvryx is the live checker.
- **No free public API returns a ban date, time, or reason** — WhatsApp
  does not publish them. "Banned at" in this app is the first time *this
  app* saw the number banned (local history, `first_seen_banned_at`).
  Violation / Category / Appeal / Appeal filed show "—" unless the
  checker returns them. Add appeal dates from your own appeal reply.
- **"Reason: fake currency By @elonaraclne" in the reference screenshot is
  a custom note example, NOT a verified WhatsApp reason.** It is NOT
  hardcoded anywhere in this app. The optional Note field is labelled
  "User note — not WhatsApp" in the result.
- A user-pasted Malvryx API key is stored only on the phone
  (SharedPreferences `proj-ghost`, key `malvryx_key`), via the
  `GhostBridge` JS interface. Never logged, never committed to the repo,
  sent only to Malvryx. The built-in default key is separate: it lives
  in `BuildConfig` (from the Actions secret) and is used only when no
  key is saved and the user has not opted out with Clear key.
- **Live-tested 5 Dec 2026 (with the real key):** param is definitely
  `phone` with a leading `+`, header is `X-API-Key`. `?phoneNumber=`
  returns `{"code":"MISSING_PHONE","error":"Missing required parameter:
  phone"}` — there is no phoneNumber fallback any more. `?phone=234…`
  (no `+`) returns `INVALID_FORMAT`. With the key and
  `?phone=%2B2348108137910` the key was ACCEPTED (no 401) but the
  checker backend answered
  `{"status":"error","error":"WhatsApp checker service is unavailable —
  try again later","code":"SERVICE_ERROR"}` — the service itself is
  down right now. The app maps these codes explicitly:
  `SERVICE_ERROR` → Unknown ("checker service is unavailable right
  now — try again later", never treated as banned/active),
  `INVALID_FORMAT` → Unknown with the +country-code hint,
  `MISSING_PHONE` → Unknown (should never happen). Malvryx's public
  docs do not publish the success response fields, so a successful
  reply is still parsed defensively (banned / active / status under
  common names); if it has no clear banned/active field, the result is
  Unknown — the app does not guess.

## The app

- Native Kotlin + WebView. The whole UI is a self-contained local web page
  (`android/app/src/main/assets/ghost/index.html`, inline CSS/JS), loaded
  from `file:///android_asset/ghost/index.html` — it works offline.
  Only the checker call goes out, over HTTPS. No cleartext traffic.
- Package `app.mrai.ghost`, app name "Proj Ghost", versionName `1.0.3`,
  versionCode `4`, minSdk 24, targetSdk 35.
- In-app updater: checks the latest GitHub release on launch (silent
  unless an update exists), one-tap Update downloads the APK and opens the
  installer. `build-apk.yml` publishes a release (`vX.Y.Z`, asset
  `app-debug.apk`) on every successful build.
- Built by `.github/workflows/build-apk.yml` — Gradle 8.7, JDK 17,
  `assembleDebug`. Gradle cannot run on this VM, so the GitHub Actions
  build is the build route. Do not present a local build as the proof.

## Build the APK (through git)

1. Repo: `mrai-tech/proj-ghost` (public, created 5 Dec 2026 via the
   custom.github token, https://github.com/mrai-tech/proj-ghost),
   branch `main`. Push this project to it.
2. Go to **Actions → Build APK → Run workflow** (or just push — it runs on push).
3. Download the `proj-ghost-debug-apk` artifact, or the `v1.0.0` release
   asset. Install it on Android. Debug APK is installable as-is.

## Signing — OPEN, Mrai's call

Mrai's standing rule (1 Dec 2026): **one signing key for all his apps** so
every update installs over the last. This v1.0.0 is a **debug** build —
the GitHub runner signs it with a throwaway debug key, so a later release
build will NOT install over it (uninstall first, as with God's Eye
v1.1.0 → v1.1.1). **Do not treat the debug certificate as the final key.**

Open decision for Mrai: reuse the Buddy keystore (`mrai-buddy` alias,
verified live, backup at `~/workspace/your_files/mrai-buddy-keystore-backup.zip`)
as the one key for all apps, or create a fresh stable Ghost key and use it
for every app from now on. Once he picks, wire it into `build-apk.yml`
as GitHub secrets and switch the workflow to `assembleRelease`, then
record the certificate fingerprint here.

## What was verified

- UI rendered live in headless Chromium (screenshots in the project
  notes): input, confirm, and no-key result screens all render in the
  Ghost theme; no-key check returns Unknown with "—" fields, nothing faked.
  See `UI_CHECK.md`.
- JS syntax-checked with `node --check`.
- Baron's APK was downloaded (public Apache-2.0 distribution) and
  inspected for its checker method only — see the Baron note under
  "Checker honesty". No Baron code, assets or branding were copied into
  this project.

## Credits / field reference

- Banchecker field set follows Baron's BanChecker (`7ucg/bannchecker-apk`,
  Apache-2.0, v2.1.2, 2026-10-20) and his `7ucg/whatsapp-docs` WA Ban
  System report. No Baron code or APK is in this project.
- Live checker: Malvryx wp-ban-checker (free tier, see above).


## APK — v1.0.0 (debug)

- File: `~/workspace/your_files/Ghost-1.0.0.apk` — **5,636,917 bytes
  (5.4 MB)**, downloaded from the `v1.0.0` GitHub release.
- Verified with androguard: package `app.mrai.ghost`, versionName `1.0.0`,
  versionCode `1`, app name "Proj Ghost", APK validates.
- Certificate (debug, GitHub runner key):
  SHA-256 `F772BBE15A9D591F8A1F5F061ACD172E6C4646C8E850B8CEE572DE5F4A360605`,
  SHA-1 `5523EE91B0D99CC646ABCA9107B5B5538DF742E7`.
- Repo: https://github.com/mrai-tech/proj-ghost — Actions run
  `47537415304`, conclusion `success`; release `v1.0.0`, asset
  `app-debug.apk`.
- This v1.0.0 is a **debug** build — the GitHub runner signs it with a
  throwaway debug key, so a later release build will NOT install over it
  (uninstall first). The one-stable-key decision stays open for v1.0.1.

## v1.0.2 — Mrai's feedback (5 Dec 2026, ~18:50 WAT)

- **UI scaled down ~35%** (logo 52px, buttons 19px, inputs 21px, etc. — theme/colours/texture unchanged). Home screen fits a 390px phone with no scroll.
- **Logo is the button:** spiral opens a Settings / History / About menu. No Settings/History buttons on the home screen; the old topbar (About + API KEY) is gone. About and the empty-number warning are in-app cards now — v1.0.1's `alert()` never showed in the WebView.
- **Default country code fixed:** `applyCustom()` used to skip the cc input when it already had a value, and the HTML hardcodes `value="62"`, so a saved code never stuck. It now always applies the saved code (verified: 234 and 65 both stick across reload; Reset returns to 62).
- **API — why it was not in:** (1) the app sent `Authorization: Bearer`, Malvryx requires the **`X-API-Key` header** (verified live: 401 "API key required — provide X-API-Key header"); (2) the app tried `phoneNumber` first, the real param is **`phone`** with the `+` (e.g. `+2348055714323`, from Malvryx's own docs data). Both fixed; check path proven with a stubbed fetch. **No Malvryx key exists yet** — signup needs a live browser + email verification, which a background agent cannot do. Mrai's one step: sign up at https://apis.malvryx.dev (Google login, verify email — free key is auto-generated, 50/day, no card), then in the app tap the spiral → Settings → paste the key → Save key. No key is embedded in the app or the repo.
- All 17 buttons audited in headless Chromium: 38/38 checks passed, zero console errors. See `UI_CHECK.md`.

## APK — v1.0.2 (debug, Mrai's feedback)

- File: `~/workspace/your_files/Ghost-1.0.2.apk` — **5,716,084 bytes (5.5 MB)**,
  SHA-256 `25d52132bd4ca064c641cb9a7c7225bd50280c328aee98315c058d11af88ebf1`.
- Verified: apksigner v1+v2+v3 true (min-sdk 21 check), aapt: package
  `app.mrai.ghost`, versionCode `3`, versionName `1.0.2`, minSdk 24 / targetSdk 35.
- Build: Actions run `47550845497`, conclusion `success`; release `v1.0.2`
  (commit `9987c7ab`). Debug-signed on a fresh runner key, so it will NOT
  install over v1.0.1 — uninstall v1.0.1 first. The one-stable-key decision
  (Buddy keystore vs fresh Ghost key) still matters for v1.0.3+.
- Install with Universal Installer first, as before.

## APK — v1.0.1 (debug, install fix)

- **Why:** v1.0.0 downloaded fine on Mrai's A06 but the installer said
  "App not installed as package appears to be invalid". The v1.0.0 APK
  verified clean on this VM (`apksigner verify` exit 0, v2 TRUE) but had
  **v1 signing FALSE** (AGP default for the debug key). v1.0.1 signs with
  v1 + v2 + v3 all on, zipalign on, and the workflow now fails the build
  unless `apksigner verify` shows v1+v2 true and zipalign checks out.
  Signing is done explicitly with `apksigner` in the workflow (AGP
  8.5.2's SigningConfig has v1/v2 toggles but no v3 toggle — two failed
  builds proved it), using the standard Android debug key. No UI,
  checker or customisation change in this release.
- File: `~/workspace/your_files/Ghost-1.0.1.apk` — **5,716,084 bytes
  (5.5 MB)**, SHA-256
  `9e56a92df9fa4695ffaf1b96cab757759e6f9bc801ef99b59b0a98c4d167c2f5`,
  downloaded from the Actions artifact of run `47546058255`
  (commit `0eda4b8d`, conclusion `success`; release `v1.0.1`).
- Certificate (debug, GitHub runner key):
  SHA-256 `cd2f1f3be965e70b1cb35e8c1fce4c02f65e92290575a8b0f6eaed3c8fce1f73`,
  SHA-1 `9ba76e5efc47e1d05c29941413ec3888c75decfd`.
  Note: the runner generates a fresh debug keystore on every build, so
  this fingerprint differs from v1.0.0's (`F772BBE1…`) and will differ
  again on the next debug build — another reason the one-stable-key
  decision (Buddy keystore vs fresh Ghost key) still matters for v1.0.2+.
- Verified on this VM: `apksigner verify` exit 0, v2 TRUE, v3 TRUE,
  zipalign OK, `jarsigner -verify` = "jar verified", aapt badging =
  `app.mrai.ghost`, versionCode `2`, versionName `1.0.1`, sdk 24,
  target 35, label "Proj Ghost".
- **v1, read carefully:** plain `apksigner verify --verbose` reports
  "v1 scheme: false" — that is a reporting artifact, NOT a missing
  signature. apksigner's default check uses the manifest minSdk (24),
  for which v1 is inapplicable. Verified as API 21, v1 is **TRUE**
  (v2 TRUE, v3 TRUE), and `jarsigner -verify` confirms the JAR
  signature. The real v1.0.0 defect was worse: v1.0.0 had **no JAR
  signature at all** ("Missing META-INF/MANIFEST.MF" at API 21).
  The workflow now gates on the API-21 v1 check, so this cannot
  silently regress.
- Install on the A06: open the APK with **Universal Installer**
  (orange icon, `app.pwhs.universalinstaller`) — the stock Package
  Installer does not appear in "Open with" on his phone (known quirk,
  18 Nov 2026). v1.0.0 was never installed, so there is no old copy
  to uninstall first.

## v1.0.3 — Malvryx key embedded as the default (5 Dec 2026, ~21:56 WAT)

- **The key:** Mrai asked for it; the browser signed up at
  apis.malvryx.dev with his Google login (account
  even.mrai.uses.gmail@gmail.com, Free $0/month, 50 checks/day, key
  label "wp-ban-checker", created 5 Dec 2026). The key value is
  **never in this README, in any commit message, or in the public repo
  source** — it was stored as the `MALVRYX_API_KEY` GitHub Actions
  repo secret and is injected at build time into `BuildConfig`
  (`build.gradle.kts` reads `MALVRYX_API_KEY` from the environment;
  the workflow passes the secret to the Gradle step). The key IS in
  the built APK (unavoidable for an embedded default) — free tier,
  shared 50/day quota, rotatable from the Malvryx dashboard.
- **How the default works:** `GhostBridge.getDefaultKey()` returns
  `BuildConfig.MALVRYX_API_KEY`. The web UI uses it only when no key
  is saved and the user has not opted out. Settings still lets the
  user paste their own key (overrides the built-in one) or Clear key
  (sets an opt-out flag, so live checks turn off entirely until a key
  is saved again). The key is never shown on screen.
- **Live test (5 Dec 2026, curl, real key):** `GET
  …/wp-ban-checker?phone=%2B2348108137910` with `X-API-Key` → key
  ACCEPTED, but the checker backend answered `SERVICE_ERROR`
  ("WhatsApp checker service is unavailable — try again later").
  `?phone=2348108137910` (no +) → `INVALID_FORMAT`;
  `?phoneNumber=…` → `MISSING_PHONE`. The app now maps all three
  codes explicitly (see "Checker honesty") and the `phoneNumber`
  fallback is gone. `SERVICE_ERROR` is never treated as banned/active.
  **So: the API is now IN, but Malvryx's checker service itself was
  down at test time — a live check will report Unknown with "service
  unavailable, try again later" until Malvryx brings it back.**
- No UI / customisation change in this release, except the Settings
  hint and About text now say the built-in key is the default.
- **UI re-check (headless Chromium, 390×844, 5 Dec 2026): 24/24 checks
  passed, zero console/page errors** — built-in key active on home,
  logo menu opens, Settings shows the built-in state, custom cc 234
  sticks and Reset returns to 62, full flow with a stubbed
  `SERVICE_ERROR` reply shows Unknown with source "Malvryx — checker
  service unavailable" and the fetch used `?phone=%2B628108137910`
  with the default key, Clear key turns live checks off (no fetch,
  source "No API key — no live check made"), saving an own key
  overrides the built-in one. Screenshots:
  `docs/ui-check/ghost-v4-*.png`. See `UI_CHECK.md`.

## APK — v1.0.3 (debug, Malvryx key as default)

- File: `~/workspace/your_files/Ghost-1.0.3.apk` — **5,716,084 bytes
  (5.5 MB)**, SHA-256
  `416485acd2a6a564ebd429d0db6431e150626a71554e038fb68c7717b846672c`.
- Verified: `apksigner verify` v1+v2+v3 true (min-sdk 21 check),
  zipaligned; aapt: package `app.mrai.ghost`, versionCode `4`,
  versionName `1.0.3`, minSdk 24 / targetSdk 35.
- Certificate (debug, GitHub runner key):
  SHA-256 `cfeb4f401a7d6b846fb056c0e7f0fd0000e5b34d9c3b4f64bf21202a64be8021`.
  Fresh runner key again — it will NOT install over v1.0.2.
- Build: Actions run `47568671323`, conclusion `success`
  (commit `2c265733`); release `v1.0.3`. The key's presence in the
  built APK was verified on this VM (present in `classes4.dex` —
  BuildConfig — checked by byte search, value never printed).
- Install: uninstall v1.0.2 first, then install with Universal
  Installer first.
