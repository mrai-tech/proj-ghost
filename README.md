# Proj Ghost v1.0.8

WhatsApp ban checker for Android, in the Ghost theme from Mrai's screenshots.
A checker, not a ban tool — it only reports what the checker returns.

## Theme (exact, from the screenshots)

- Background: near-black `#060614`, bright white halftone dot texture in
  two big soft cloud blobs (top band + lower-middle) + thin horizontal
  scanlines across the whole screen. Recreated in CSS/SVG in
  `android/app/src/main/assets/ghost/index.html` — not a plain solid
  colour, and not a screenshot of the original.
- Top centre: white diamond-spiral logo (SVG, also the launcher icon).
  The logo IS the button — tap it for Settings / History / News / About.
- Cards: transparent (dots and scanlines continue through them, with a
  faint dark veil inside so text stays readable), thin white border,
  large rounded corners, white serif caps text
  (`CLOSE | NEXT`, `PROJ GHOST BOT`).
- Input: `+234` country-code field + number field, both underlined,
  plus a **PASTE** button that reads the clipboard and fills country
  code + number correctly (`+234 811 194 8764`, `2348111948764`,
  `08111948764`, `wa.me/2348111948764`, spaces/dashes included).
- Confirm: `+234 811 194 8764 is this the correct number?` — `EDIT | YES`.
- Checking: an animated ring + pulsing number. The checking screen
  always advances to the result — success, rejected key, no connection,
  or a 20-second timeout — never a frozen screen. A **RETRY** button on
  the result re-runs the check for the same number.
- Result: verdict in monospace + details, `EXIT | SUPPORT`.
- Serif caps for buttons, monospace for numbers / result body.
- Motion: every screen fades + slides in (iOS-style ease-out), cards
  pop in softly, buttons spring on press. Animations use transform and
  opacity only, and shorten to a plain fade with reduced-motion on.

## Screens / flow

1. **Enter** — country code (default `234`) + number, PASTE button.
2. **Confirm** — "is this the correct number?" EDIT / YES.
3. **Checking** — live check runs, animated.
4. **Result** — verdict + details (below) + appeal-status box + SUPPORT
   (official appeal route only: WhatsApp → Settings → Help → Contact Us,
   or in-app "Request a review"). EXIT returns to the start. RETRY
   re-runs the check.
5. **Settings** — exactly six buttons: **SAVE ALL** (both checker keys +
   all customisation in one tap), **TEST CHECKER**, **TEST BACKUP**,
   **CHECK FOR UPDATES**, **BACK**, **RESET** (custom look only, never
   touches either key). **News** — the latest release notes, from the
   logo menu; cached on the phone, works offline.
6. **History** — past checks from this app only; tap one to re-check it.
   Clear History lives at the bottom of the History list.

## Customisation — everything

All stored on this phone only (SharedPreferences `proj-ghost`), applied
live everywhere in the app:

- **App title** — default `PROJ GHOST BOT`
- **Header line** — default `BAN BY MRAI`
- **Footer line** — default `REVENGE CAN BE DELAYED BUT CAN'T BE FORGOTTEN — MRAI`
- **Banned by** — default `Mrai`; shown on a banned result as `By Mrai`
  and in the result details as the "Banned by" row. This is Mrai's own
  attribution, not a WhatsApp verdict.
- **Default country code** — default `234` (changed from `62` in v1.0.7;
  a stored `62` from an older install is treated as the old default and
  flips to `234` — a deliberately saved code is never wiped).
- **Note** — a Settings field now, not on the home screen. It is saved
  with SAVE ALL, applies to every check until changed, and shows plainly
  on the result with no label and no disclaimer.

Settings → "SAVE ALL" applies everything at once. An emptied key field
+ SAVE ALL clears that key; masked dots mean a saved key is unchanged.
"Reset" restores the Ghost defaults for the look only.

## Result details

Phone, Ban type (`hard_ban` / `perma_ban`), Violation, Category, Appeal,
EU, Banned at, Appeal filed, Checked at, Banned by — plus an appeal-status
box: Rejected — Permanent Ban / In Review / No Appeal Opened / Active /
Unknown. No "Source" row: which checker answered is not part of the
result — the Settings test buttons are the place to check a key.

## Checker honesty — read this before trusting a result

- **Two checkers, main first, backup second.** If the main checker
  errors (key rejected, blocked, no connection), the app falls through
  to the backup; if both fail, Unknown — never a guessed verdict.
- **No key = Unknown, never faked.** With no key available the app makes
  no check and reports Unknown, with Banned at / Appeal filed as "—".
- **No free public checker returns a ban date, time, or reason** —
  WhatsApp does not publish them. "Banned at" in this app is the first
  time *this app* saw the number banned (local history,
  `first_seen_banned_at`). Violation / Category / Appeal / Appeal filed
  show "—" unless the checker returns them. Add appeal dates from your
  own appeal reply.
- **A note is never a verdict.** The optional Note is shown plainly on
  the result. It is a user note, never a WhatsApp reason.
- **"Reason: fake currency By @elonaraclne" in the reference screenshot
  is a custom note example, NOT a verified WhatsApp reason.** It is NOT
  hardcoded anywhere in this app.
- **Keys are never shown on screen.** A saved key shows as masked dots.
  Keys pasted from a panel often carry a trailing newline or spaces —
  the app strips all whitespace before use and before saving, because
  that alone breaks auth. Copy a key, never re-type it: the key is
  full of 1-vs-l traps.
- **Diagnostics are precise, not vague.** A failed check says whether
  the key was rejected (401), the request was blocked (403), or there
  was no connection — for each checker separately. The Settings test
  buttons give the same answer in one tap.

## The app

- Native Kotlin + WebView. The whole UI is a self-contained local web page
  (`android/app/src/main/assets/ghost/index.html`, inline CSS/JS), loaded
  from `file:///android_asset/ghost/index.html` — it works offline.
  Only the checker call goes out, over HTTPS. No cleartext traffic.
- Package `app.mrai.ghost`, app name "Proj Ghost", versionName `1.0.8`,
  versionCode `8`, minSdk 24, targetSdk 35.
- Checker calls run in native Kotlin (`HttpURLConnection` via the
  `GhostBridge`, 15s timeouts, browser User-Agent) — not as JS fetch()
  from the `file://` page, which the phone blocks before the request
  leaves (that was the v1.0.4/v1.0.5 failure: both checkers died with
  "could not be reached" / "network error" while curl worked).
- In-app updater: Settings → CHECK FOR UPDATES only — nothing checks on
  launch. It reads the latest GitHub release, and DOWNLOAD fetches the
  APK and opens the system installer.
- Built by `.github/workflows/build-apk.yml` — Gradle 8.7, JDK 17,
  `assembleDebug`. Gradle cannot run on this VM, so the GitHub Actions
  build is the build route. Do not present a local build as the proof.

## Build the APK (through git)

1. Repo: `mrai-tech/proj-ghost` (public, created 5 Dec 2026),
   branch `main`. Push this project to it.
2. Go to **Actions → Build APK → Run workflow** (or just push — it runs on push).
3. Download the `proj-ghost-debug-apk` artifact, or the `v1.0.8` release
   asset. Install it on Android. Debug APK is installable as-is.

## Signing — OPEN, Mrai's call

Mrai's standing rule (1 Dec 2026): **one signing key for all his apps** so
every update installs over the last. This v1.0.8 is a **debug** build —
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
  notes): input, confirm, checking, result, settings, news screens all
  render in the Ghost theme. See `UI_CHECK.md`.
- JS syntax-checked with `node --check`.
- Full flow verified with the exact live response shape (see
  "For developers" below for the fields).

---

## For developers — internals (checker brand names live here only)

Everything below is implementation detail. None of these names appear in
the app UI.

### Checkers

- **Main checker (primary):** POST `https://baron0.com/api/v2/check`,
  header `Authorization: Bearer <key>`, body `{"number": "+<digits>"}`;
  appeal status via `GET https://baron0.com/api/v2/appeal-status?phone=<+number>`;
  key test via `GET https://baron0.com/api/v2/me`; also
  `POST /api/v2/bulk-check`, `POST /api/v2/appeal-submit`. Endpoints
  proven from the panel's own JS bundle. Live response (6 Dec 2026):
  `{"banned":true,"mod_ban":false,"ban_type":"hard_ban","violation_label":"Not allowed to use WhatsApp","violation_category":"unknown","violation_reason":"","in_app_ban_appeal":true,"is_eu":false}`.
  Parser picks `violation_label` FIRST (`violation_reason` is `""`).
  No `banned_at` / `appeal_filed` in the check reply — those come from
  appeal-status or local first-seen history.
- **Backup checker (fallback):** GET
  `https://apis.malvryx.dev/api/tools/wp-ban-checker`, header `X-API-Key`,
  param `phone` with `+`. Error codes (live-tested): `SERVICE_ERROR` →
  Unknown, `INVALID_FORMAT` → Unknown with the +country-code hint,
  `MISSING_PHONE` → Unknown. Its checker service was down
  (`SERVICE_ERROR`) at the last live tests — the main checker is the
  live path; the backup only matters if the main one fails.
- **Keys:** built-in defaults are injected at build time from the
  GitHub Actions repo secrets `BARON_API_KEY` and `MALVRYX_API_KEY`
  into `BuildConfig` (`build.gradle.kts` reads them from the
  environment). Key values are NEVER in this README, in any commit
  message, or in the public repo source. They ARE in the built APK
  (unavoidable for an embedded default). Settings lets the user paste
  their own key (overrides the built-in one) or clear it (opt-out).
  The main key is Mrai's own, created by him on the panel (label
  "Proj Ghost", Live, unlimited plan, scopes check:read / appeal:read /
  appeal:submit / bulk:read / webhook:write / stats:read). It was first
  transcribed from a screenshot and 401d; the EXACT text pasted in chat
  (6 Dec 02:06 WAT) tested live 200 on `/api/v2/me` and on
  `/api/v2/check` for `+2348108137910`, and is the built-in default
  since v1.0.6. Never transcribe a key from a screenshot again.
- **Field reference:** the result field set follows the reference
  checker's field set (`7ucg/bannchecker-apk`, Apache-2.0, v2.1.2,
  2026-10-20) and its `7ucg/whatsapp-docs` WA Ban System report. No
  code, assets or branding from that app are in this project — the
  reference APK is distribution-only (no source) and checks over a
  socket / Signal session, which is why this app uses the panel API
  instead.

### Version history (condensed)

- **v1.0.0** — first build. Rejected on Mrai's A06 ("package appears to
  be invalid"): v1 signing was off. **v1.0.1** — v1+v2+v3 signing, fixed.
- **v1.0.2** — UI scaled down ~35%; logo is the button (tap spiral →
  Settings/History/About); default-CC bug fixed; backup checker header
  (`X-API-Key`) and `phone` param fixed; 38/38 buttons tested.
- **v1.0.3** — backup key embedded as the default (GitHub secret,
  build-time injection); `SERVICE_ERROR` handling.
- **v1.0.4** — main checker wired as primary; exact theme rebuilt
  (flat `#060614`, bright halftone blobs, transparent cards,
  diamond-spiral logo, no input labels); 31/31 checks.
- **v1.0.5** — checks moved to the native Kotlin bridge (CORS
  preflight was killing both checkers on the phone); precise
  diagnostics (401/403/no-connection); key trimming; TEST buttons;
  readability (blob dimmed, dark veil in cards, text-shadow, logo
  re-centred); notes removed.
- **v1.0.6** — exact main key as built-in default (live-tested 200
  before building); parser maps the real main-checker fields;
  Settings cut to five buttons (SAVE ALL / TEST / TEST / BACK /
  RESET); 67/67 checks.
- **v1.0.7** — Source row removed; note moved from the home screen
  to Settings; smart PASTE (native clipboard); default country code
  `234` (was `62`, with one-time migration); all checker brand names
  removed from the UI (internals only); checking screen fixed (was
  frozen — the synchronous native call blocked the paint; now paints
  first + 20s watchdog + RETRY); Settings CHECK FOR UPDATES; NEWS
  screen (latest releases, cached offline); iOS-style motion
  throughout (screen fade/slide, card pop, button spring, animated
  checking ring).
- **v1.0.8** — this release: context-aware UI throughout (dead
  buttons look dead, real key states, live validation, CC
  auto-detect); PASTE is one small red dot (Mrai Red) next to the
  number input, red/live only when the clipboard holds a number;
  Android back never closes the app from an inner page; confirm is
  an iOS-style pop-up over home, not a page; BANNED and ACTIVE texts
  are customisable in Settings; Active results are minimal (number +
  text + checked time only); banned results keep the FULL details
  table including "—" rows (Mrai's call); updater freeze fixed — ALL
  bridge network calls are now async (background thread + callback),
  never blocking the JS thread; News is cleaned (no SHAs, markdown,
  links or URLs — version + date + human lines only, "Update
  available." when there are no notes); the news dot actually works
  now (an update found by CHECK FOR UPDATES lights it until News is
  opened); one universal onboarding splash in the same gene as the
  app (same `#060614`, same halftone/scanlines, same diamond spiral,
  same serif — native splash restyled to match, no spinner, no sans);
  RETRY re-runs the check for the same number (never drops to a
  half-rendered home — the stale-hide bug is fixed with a generation
  token); plus a check-generation guard found by the headless run —
  a cancelled slow check's late response can no longer hijack a
  newer check's result. 99/99 headless checks, zero console/page
  errors.

### APK — v1.0.8 (debug)

- File: `~/workspace/your_files/Ghost-1.0.8.apk` — 5,736,564 bytes
  (5.5 MB), SHA-256
  `bd5f6626b234bb88332d73cce6f332c38aac9a44d8abe68c3718844b8ccfc8aa`.
  Verified: `apksigner verify` v1+v2+v3 true (min-sdk 21 check),
  zipaligned; aapt: package `app.mrai.ghost`, versionCode `9`,
  versionName `1.0.8`, minSdk 24 / targetSdk 35. The APK's bundled
  `index.html` was checked: it contains the v1.0.8 code
  (`checkSeq`/`checkAlive`, onboarding, red-dot paste,
  `news_latest_tag`, `finish(r, seq)`; zero `screen-confirm` refs).
  Release: https://github.com/mrai-tech/proj-ghost/releases/tag/v1.0.8
- Debug-signed on a fresh runner key — it will NOT install over
  v1.0.7. Uninstall v1.0.7 first, then install with Universal
  Installer first (the stock Package Installer is flaky on Mrai's A06).
