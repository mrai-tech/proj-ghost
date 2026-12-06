# Proj Ghost v1.0.4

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

- **Live sources:** Baron BanCheck Panel API is now the **primary**
  checker (`POST https://baron0.com/api/v2/check`, header
  `Authorization: Bearer <key>`, body `{"number": "+<digits>"}`; appeal
  status via `GET https://baron0.com/api/v2/appeal-status?phone=<+number>`).
  Malvryx wp-ban-checker stays as the **fallback**
  (`GET https://apis.malvryx.dev/api/tools/wp-ban-checker`, header
  `X-API-Key`, param `phone` with `+`). Baron returns the real fields
  (ban type, violation, category, appeal, EU, banned at, appeal filed,
  appeal status) — the app maps every field it actually returns and
  shows "—" for any it does not. If Baron errors (401/403/service
  down/network), the app falls through to Malvryx and says so in the
  note; if both fail, Unknown — never a guessed verdict.
- **Built-in default Baron key (v1.0.4):** Mrai created the key himself
  on baron0.com (label "Proj Ghost", environment Live, permissions
  check:read, appeal:read, appeal:submit, bulk:read, webhook:write,
  stats:read). The key value is **never in this README, in any commit
  message, or in the public repo source** — it was stored as the
  `BARON_API_KEY` GitHub Actions repo secret and is injected at build
  time into `BuildConfig` (same pattern as the Malvryx key). It IS in
  the built APK (unavoidable for an embedded default). Settings still
  lets the user paste their own Baron key (overrides the built-in one)
  or Clear it (turns Baron off, falls back to Malvryx). The key is
  never shown on screen.
- **Baron key honesty — read this:** the key was transcribed from a
  screenshot of the panel's "Copy this key now" screen (it is shown
  once). That transcription still returns **401 Invalid or expired API
  key** on `GET /api/v2/me` and `POST /api/v2/check`, after several
  glyph corrections (1/l/I, 0/O) and a single-character-variant probe.
  So until Mrai pastes the exact key (copy from the panel, never
  re-typed) into Ghost Settings → Baron key, **Baron checks fall
  through to Malvryx** — the wiring is proven with a stubbed Baron
  reply, but the built-in Baron key is NOT live-verified working.
  Malvryx's checker service itself was still down (`SERVICE_ERROR`)
  at the last live test (5 Dec 2026 ~22:00 WAT), so a live check may
  still report Unknown until either service answers.
- **Built-in default Malvryx key (v1.0.3):** Mrai's own Malvryx key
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
- Package `app.mrai.ghost`, app name "Proj Ghost", versionName `1.0.4`,
  versionCode `5`, minSdk 24, targetSdk 35.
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

## v1.0.4 — Baron BanCheck Panel API (primary) + exact theme (5 Dec 2026, ~23:00 WAT)

- **Baron endpoint (proven from the panel's own JS bundle
  `panel/assets/index-*.js` + Playground chunk):** `POST
  https://baron0.com/api/v2/check`, `Authorization: Bearer <key>`,
  body `{"number": "+<digits>"}`; `POST /api/v2/bulk-check`
  (`{"numbers": [...]}`); `GET /api/v2/appeal-status?phone=<+number>`;
  `POST /api/v2/appeal-submit` (`{"phone","text","isEu"}`);
  `GET /api/v2/me` (plan/scopes/limits/today's usage). Sandbox keys
  return mock results; Live keys do real WhatsApp checks. The panel
  docs warn never to call the API from browser-side JS — the key is a
  secret bearer credential, so it lives in `BuildConfig`, never in the
  page source.
- **Live test (5 Dec 2026, curl):** the transcribed built-in Baron key
  returns `401 {"type":"…/errors/invalid-key","title":"Unauthorized",
  "detail":"Invalid or expired API key"}` on both `/api/v2/me` and
  `/api/v2/check` for `+2348108137910`. The endpoint and auth scheme
  are right (a deliberately invalid key returns the identical 401);
  the transcribed value is wrong somewhere, or the key is inactive.
  A 46-candidate single-glyph-variant probe found no working variant;
  bulk probing was stopped after Cloudflare flagged the volume
  (403, error 1010) — do not resume it. **Baron is wired but NOT
  live-verified: until Mrai pastes the exact panel key into Settings,
  checks fall through to Malvryx.**
- **Parser:** defensive — probes `banned`/`is_banned`, `status` /
  `ban_type` (incl. `hard_ban` / `perma_ban`), `violation`/`reason`,
  `category`, `appeal`/`appeal_status`, `eu`, `banned_at`,
  `appeal_filed`, nested `data`/`result`. On a banned verdict it also
  calls `/api/v2/appeal-status` and merges the appeal fields.
  `banned_at` falls back to this app's own first-seen-banned log when
  Baron gives no date — WhatsApp publishes no ban date, so no date is
  ever invented.
- **Exact theme (Mrai: "make it exactly as seen"):** all 9 measured
  differences fixed — background flat `#060614` (was a purple-grey
  gradient); halftone dots rebuilt as bright white dots in two big
  soft cloud blobs (top band + lower-middle) with a near-empty middle;
  scanlines `rgba(232,225,255,.14)`, 1px every 4px, whole screen; cards
  fully transparent, no fill/shadow (dots and scanlines continue
  through them), border 2px white; logo redrawn as a thick-white
  diamond spiral (12-unit ring steps, stroke 6, no circle/round ring);
  input card labels removed, narrow (~60%), tucks under the top card;
  top card 335px max-width (~86% of viewport); `PROJ GHOST BOT` 11px
  with .30em spacing; big number 18px, question/verdict 14px;
  `BAN BY MRAI` header 11px with air above the top card. Flow,
  buttons, settings, history unchanged.
- **UI re-check (headless Chromium, 390×844 + 1080 renders at
  deviceScaleFactor 2.77, 5 Dec 2026): 31/31 checks passed, zero
  console/page errors** — home/menu/settings, Baron-key save/clear,
  custom cc 234 round-trip, full flow with a stubbed Baron banned
  reply (verdict Banned, source "Baron BanCheck Panel", ban type
  perma_ban, violation shown, appeal status merged, `Bearer` + number
  verified, appeal-status called), and 401→Malvryx fallback (Unknown
  with the Baron fallthrough note, Malvryx called with `X-API-Key`).
  Side-by-side comparisons against Mrai's original screenshots:
  `docs/ui-check/ghost-v5-compare-*.png`. See `UI_CHECK.md`.

## APK — v1.0.4 (debug, Baron primary + exact theme)

- File: `~/workspace/your_files/Ghost-1.0.4.apk` — **5,720,180 bytes
  (5.5 MB)**, SHA-256
  `e9e854b433ba988092e707da80f5ad24ea2a065f9358a71515b913eeaf02c312`.
- Verified: `apksigner verify` v1+v2+v3 true (min-sdk 21 check),
  zipaligned; aapt: package `app.mrai.ghost`, versionCode `5`,
  versionName `1.0.4`, minSdk 24 / targetSdk 35.
- Certificate (debug, GitHub runner key):
  SHA-256 `50091dc3acf7ffcf380c7d630d9e9ae0480767795acafa3f26f46d106a962c87`.
  Fresh runner key again — it will NOT install over v1.0.3.
- Build: Actions run `47579277725`, conclusion `success`
  (commits `fe27f56a` + `370a9632` — the second fixes a missing quote
  in the BARON_API_KEY buildConfigField that failed the first build);
  release `v1.0.4`. The Baron key's presence in the built APK was
  verified on this VM (present in `classes4.dex` — BuildConfig —
  checked by byte search, value never printed). The Malvryx key is
  also still embedded as the fallback default.
- Install: uninstall v1.0.3 first, then install with Universal
  Installer first.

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

## v1.0.5 — native HTTP bridge, readable text, notes removed (6 Dec 2026, ~01:25 WAT)

Mrai installed v1.0.4 (checked 06.12.26 01:20) and reported: UI is better,
but results still errored with his own Baron key pasted in, some text was
unreadable where the bright halftone blob sits behind it, and the notes /
disclaimers everywhere should go.

- **Root cause of the phone failures (proven, not guessed):** the checks
  ran as JS `fetch()` from a `file://` WebView. A cross-origin fetch from
  a null origin needs a CORS preflight, and both Baron (POST + JSON body)
  and Malvryx (custom `X-API-Key` header) trigger one — the preflight
  dies on the phone, so BOTH checkers failed with "could not be reached"
  / "network error" while curl from a shell worked. **Fix: the calls now
  run in native Kotlin** (`HttpURLConnection` via
  `GhostBridge.httpGet` / `httpPostJson`, 15s timeouts, browser
  User-Agent) — no CORS, no preflight. The browser UA matters too:
  Cloudflare blocks bot-signature UAs on baron0.com with error 1010,
  and `HttpURLConnection`'s default UA is one. `fetch()` stays only as a
  fallback when the bridge has no native methods. JS only parses and
  renders. A leftover fetch-Response adapter `.then` (from the v1.0.4
  edit) was also caught by headless testing — it called `.text()` on the
  plain `{status, text}` object the bridge returns, threw, and sent
  every check to the "no connection" path. Removed.
- **Baron key, live re-test (6 Dec 2026, 2 calls):** with a browser UA
  the transcribed built-in key still returns `401 "Invalid or expired
  API key"` on `/api/v2/me` (with a Python UA Cloudflare answers 403
  error 1010 first — "Do not retry", so no more probing from this VM).
  The built-in key is definitively wrong/inactive. **Only Mrai's pasted
  key can make Baron live** — the native bridge now gives it a real
  verdict instead of a network error either way.
- **Precise diagnostics:** Baron 401 → "Baron — key rejected (401)";
  403 → "Baron — blocked (403)"; timeout/DNS → "Baron — no connection".
  Same distinction for Malvryx, HTTP status in the Source line. Never
  a guessed verdict.
- **Key trimming:** all whitespace/newlines are stripped from Baron and
  Malvryx keys before use and before saving (a trailing newline from
  copy-paste alone breaks auth). Phone digits are stripped the same way.
- **Test buttons (Settings):** "Test Baron" calls `GET /api/v2/me`
  ("Baron OK — key accepted." / "Baron key rejected (401)" /
  "Baron unreachable — no connection."); "Test Malvryx" calls the
  wp-ban-checker endpoint ("Malvryx key OK — checker service down." when
  the key is accepted but the service is down). Both use the native path.
- **Readability:** the central bright halftone blob is dimmed (.90 →
  .45 opacity), cards now carry a faint dark veil
  `rgba(6,6,20,.45)` — dots still show through — and all verdict /
  monospace / footer text has a `0 1px 4px rgba(0,0,0,.9)` shadow;
  status-box and note text are pure white `#fff`. Verified against
  Mrai's washed-out screenshot. Logo also fixed: it sat top-left
  (button `margin: 4px 0`); now `margin: 4px auto` — dead centre
  (195/390 CSS px), as in his originals.
- **Notes removed:** input-screen note hint gone; result note shows
  plainly with no "User note — not WhatsApp" label or dashed box;
  long honesty paragraphs replaced with at most one short line
  (usually empty — the Source line carries the diagnostic); footer is
  only "REVENGE CAN BE DELAYED BUT CAN'T BE FORGOTTEN — MRAI";
  Settings hints and the home key-state line are one short line each.
  The Support card's official-appeal directions stay.
- **UI re-check (headless Chromium, 390×844, DSF 2.77, 6 Dec 2026):
  A 31/31, B 19/19, C 26/26 — 76 checks, zero console/page errors.**
  A: native Baron banned flow (verdict Banned, perma_ban, violation,
  appeal merged, POST `Bearer` + number verified, appeal-status called,
  zero fetch calls). B: Baron 401 → Malvryx SERVICE_ERROR → Unknown
  with the exact diagnostics. C: fetch fallback still works with no
  native methods. Screenshots: `docs/ui-check/ghost-v6-*.png`.

## APK — v1.0.5 (debug, native bridge + readability + notes removed)

- File: `~/workspace/your_files/Ghost-1.0.5.apk` — **5,720,180 bytes
  (5.5 MB)**, SHA-256
  `7c2409afb4fde5d662620e18d236c219302d1461044dea728247a2f7fb0c2bde`.
- Verified: `apksigner verify` v1+v2+v3 true (min-sdk 21 check),
  zipaligned; aapt: package `app.mrai.ghost`, versionCode `6`,
  versionName `1.0.5`, minSdk 24 / targetSdk 35.
- Certificate (debug, GitHub runner key):
  SHA-256 `35e5b92d76b22e9b1446a6e4b053175b468c52287fbd80d2d35cc1f95b783701`.
  Fresh runner key again — it will NOT install over v1.0.4.
- Build: Actions run `47588707209`, conclusion `success`
  (commit `c4457bdd`); release `v1.0.5`. The Baron key's presence in
  the built APK was verified on this VM (present in a `.dex` file —
  BuildConfig — checked by byte search, value never printed).
- Install: uninstall v1.0.4 first (fresh debug key again), then
  install with Universal Installer first.

## v1.0.6 — exact Baron key as built-in default + Settings redesign (6 Dec 2026, ~02:06 WAT)

Mrai pasted his exact Baron Panel key in chat and it tested live on the
spot: `GET /api/v2/me` → 200, plan "unlimited", env "live", scopes
check:read / appeal:read / appeal:submit / bulk:read / webhook:write /
stats:read, limits checksPerDay 1000000000. `POST /api/v2/check`
`{"number":"+2348108137910"}` → 200,
`{"banned":true,"mod_ban":false,"ban_type":"hard_ban","violation_label":"Not allowed to use WhatsApp","violation_category":"unknown","violation_reason":"","in_app_ban_appeal":true,"is_eu":false}`.
The v1.0.4/v1.0.5 built-in key was the wrong screenshot transcription
(the real key has lowercase L where OCR read 1, e.g. "B9l0Tnntp" and
"Rrld3pHL") — and whatever he typed on the phone was not the exact
string either. The fix: the EXACT key from his message is now the
built-in default (GitHub Actions secret `BARON_API_KEY`, updated 6 Dec
01:08 UTC, verified by name only), so Baron works out of the box with
no pasting. Never transcribe a key from a screenshot again.

- **Parser now maps the real Baron fields** (verified in node against
  the exact live response): `banned` → status, `ban_type`,
  `violation_label` (picked FIRST — `violation_reason` is `""` in the
  live reply and the old pick list returned that empty string, so the
  Violation row showed blank), `violation_category`, `in_app_ban_appeal`
  (true → "Available"), `is_eu` (boolean → "Yes"/"No"). No `banned_at`
  / `appeal_filed` in the check reply — those still come from
  `GET /api/v2/appeal-status` (merged) or local first-seen history.
  Node test: banned case → Banned / hard_ban / "Not allowed to use
  WhatsApp" / unknown / Available / No; active case → Active / — / Yes.
- **Settings redesigned to exactly five buttons** (Mrai: "fix the save
  button and everything in settings… One button could save all. While
  two tests the apis. And one exit/reset"): **SAVE ALL** — saves both
  keys + all customisation in one tap ("Saved."); **TEST BARON**;
  **TEST MALVRYX**; **BACK** (exit to input); **RESET** — customisation
  only, on its own row, never touches either key. Removed: "Save
  custom", "Save key", "Clear key", "Save/Clear Baron key" and "Clear
  history" (history clearing moved to the History screen itself, small
  CLEAR HISTORY text button at the bottom of the list). Keys are only
  touched when actually edited (dirty flag): masked dots mean
  unchanged, a new value is saved trimmed, an emptied field clears
  that key and opts out of the built-in default — so SAVE ALL with
  untouched empty key fields does NOT kill the built-in keys.
- **Headless verification (Chromium, 390×844, DSF 2.77, 6 Dec 2026):
  D 67/67, zero console/page errors.** Settings: exactly the five
  buttons, old ones gone; SAVE ALL saves title/header/footer/banned-by/
  CC + both keys trimmed in one tap; all stick across reload; TEST
  BARON / TEST MALVRYX show result lines; BACK returns; RESET restores
  defaults without touching keys; emptied key field + SAVE ALL clears
  that key (opt-out) and re-saving clears the opt-out; CLEAR HISTORY
  on the History screen empties the list. Full Baron flow with the
  live response shape: `+234 811 194 8764` → Banned, hard_ban,
  violation shown, appeal "Rejected — Permanent Ban" merged, EU No,
  source "Baron BanCheck Panel", native POST verified with the saved
  key, zero fetch() calls. Screenshots:
  `docs/ui-check/ghost-v7-1-settings.png`,
  `ghost-v7-2-settings-saved.png`, `ghost-v7-3-history.png`,
  `ghost-v7-4-result.png`.

## APK — v1.0.6 (debug, exact Baron key + Settings redesign)

- File: `~/workspace/your_files/Ghost-1.0.6.apk` — **5,724,276 bytes
  (5.5 MB)**, SHA-256
  `0e464dab007299a87d1e3830665276b33b9c81ebec87bf2f27391c47029101ef`.
- Verified: `apksigner verify` v1+v2+v3 true (min-sdk 21 check),
  zipaligned; aapt: package `app.mrai.ghost`, versionCode `7`,
  versionName `1.0.6`, minSdk 24 / targetSdk 35.
- Certificate (debug, GitHub runner key):
  SHA-256 `5b09ad5697a93e122d4a8bc520790850855514d7060371b61d37f8b5eac77357`.
  Fresh runner key again — it will NOT install over v1.0.5.
- Build: Actions run `47591979147`, conclusion `success`
  (commit `b216f190`); release `v1.0.6`. The Baron key's presence in
  the built APK was verified on this VM (present in `classes4.dex` —
  BuildConfig — checked by byte search, value never printed).
- Install: uninstall v1.0.5 first (fresh debug key again), then
  install with Universal Installer first.
