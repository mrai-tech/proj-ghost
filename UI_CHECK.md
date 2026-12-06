# UI check — Proj Ghost v1.0.0 (live browser, 5 Dec 2026)

Rendered `android/app/src/main/assets/ghost/index.html` in real headless
Chromium (Puppeteer, phone viewport 390x844 @2x) and drove the full flow
with the keyboard/mouse, exactly as a user would:

1. Input screen — spiral logo, CLOSE | NEXT + PROJ GHOST BOT card, +62 /
   number underlined fields, note field, Settings / History, no-key notice.
   Screenshot: `docs/ui-check/ghost-1-input.png`
2. Typed `8570471234` → Next → confirm screen shows
   `+62 857 047 1234 — is this the correct number?` with EDIT | YES.
   Screenshot: `docs/ui-check/ghost-2-confirm.png`
3. YES with no Malvryx key saved → result screen:
   verdict "ban status is unknown.", status box "Unknown — No verified
   verdict. Nothing was guessed.", all Banchecker fields present,
   Ban type / Violation / Category / Appeal / EU / Banned at / Appeal
   filed = "—", Checked at = check time, Source = "No API key — no live
   check made". Screenshot: `docs/ui-check/ghost-3-result.png`

Console/page errors during the whole flow: **none**.
JS syntax: `node --check` passes.
Phone grouping fixed after first pass: `857 047 1234` (was `857 047 123 4`).

What was NOT verified live: a real Malvryx check (no API key exists yet),
and the Android APK itself (Gradle cannot run on this VM — the GitHub
Actions build is the build route; see README).


## Re-check after customisation (5 Dec 2026, ~16:30 WAT)

Re-rendered after the Settings customisation was added, same headless
Chromium flow: Settings shows all five custom fields with the right
defaults (PROJ GHOST BOT / BAN BY MRAI / REVENGE… — MRAI / Mrai / 62);
"Save custom" reports "Custom look saved — it shows everywhere now" and
the header updates to BAN BY MRAI; confirm shows `+62 857 047 1234`;
YES with no key → "ban status is unknown", status "Unknown", "Banned by"
row "—" (not banned, so no attribution). Console/page errors: **none**.
Screenshots: `docs/ui-check/ghost-v2-1-input.png`,
`ghost-v2-2-settings.png`, `ghost-v2-3-confirm.png`,
`ghost-v2-4-result.png`.


## Re-check v1.0.2 — Mrai's feedback, 5 Dec 2026 ~18:50 WAT

Headless Chromium, 390×844, full button audit. **38/38 checks passed, zero console/page errors.**

1. **UI too big — scaled down ~35%, theme unchanged.** Logo 74→52px, split buttons 26→19px, cardtitle 19→15px, inputs 28→21px, big-number 30→22px, question/verdict 21/20→16px, hint 14→12px, detail rows 15→13px, ghostbtn 17→14px, card radius 28→20px, #app max-width 520→440px, padding 26→16px. Home screen now fits exactly 390×844 with no vertical scroll (scrollHeight 844 = innerHeight 844).
2. **Logo is the button.** Home screen has no Settings/History buttons (`#btnSettings`, `#btnHistory`, `#lnkAbout`, `#lnkSettings2` all absent). Tapping the spiral (`<button id="btnLogo">`, visible pressed state) toggles a menu card: Settings / History / About. About is now an in-app card (v1.0.1's `alert()` never showed in the WebView — MainActivity sets no WebChromeClient — same for the empty-number alert, now an inline `#inputMsg` warning).
3. **Default country code bug — found and fixed.** Root cause: `applyCustom()` only set the cc input `if (!el.value)`, but the HTML hardcodes `value="62"`, so a saved custom cc never applied. Worse, the first v1.0.2 patch attempt left the logo as `<div>` with a `</button>` close, so `$("btnLogo")` was null and the whole script died before `applyCustom()` ran — caught by the audit, fixed. Now `applyCustom()` always sets cc from the saved value. Round-trip verified: save 234 → home cc 234; reload with `ghost:custom_cc=65` → cc 65; reload with 234 → cc 234; Reset → cc 62. History rows now split the stored phone using the saved default cc first.
4. **All buttons audited (38 checks):** btnLogo, menuSettings, menuHistory, menuAbout, btnAboutClose, btnClose, btnNext (empty → inline message, stays on input), btnEdit, btnYes, btnExit, btnSupport, btnSupportClose, btnSaveCustom, btnResetCustom, btnSaveKey, btnClearKey, btnBackSettings, btnClearHistory, history-row tap. All functional.
5. **API — why it was not in.** Two real bugs, both fixed, plus one missing key:
   - The app sent `Authorization: Bearer <key>`; Malvryx actually requires the **`X-API-Key` header** — verified live: no key → `401 {"error":"API key required — provide X-API-Key header"}`; bad key → `401 {"error":"Invalid API key"}`. The app now sends `X-API-Key` (plus Bearer as a fallback).
   - The app tried `phoneNumber` first; Malvryx's own docs data says the real param is **`phone`** (query, required, e.g. `+2348055714323`). The app now calls `?phone=%2B<digits>` first, `phoneNumber` only as a 400/422 fallback.
   - **No key exists yet, so no live Malvryx check has been run against a real number.** Signup needs a live browser + email verification (sign up at apis.malvryx.dev, verify email, key is auto-generated) — a generic subagent cannot do that step. No key was faked, none is embedded, no repo secret was set. Mrai's one step: sign up, paste the key in the app (logo → Settings → Malvryx API key → Save key).
   - Check path proven end-to-end with a stubbed fetch: request `GET …/wp-ban-checker?phone=%2B2348108137910` with `X-API-Key: TESTKEY123`, fake reply `{banned:true, ban_type:"perma_ban", violation:"Not allowed to use WhatsApp"}` → result "Banned", Ban type perma_ban, "By Mrai". Screenshots: `docs/ui-check/ghost-v3-1-home.png` … `ghost-v3-5-result.png`.


## Re-check v1.0.3 — Malvryx key as default (5 Dec 2026, ~21:56 WAT)

Headless Chromium, 390×844, GhostBridge mocked (getDefaultKey returns a
fake TESTDEFAULTKEY — never the real key) and fetch stubbed to return the
exact live SERVICE_ERROR reply. **24/24 checks passed, zero console/page
errors.**

1. Home shows "Mrai's built-in Malvryx key is active"; no Settings/History
   buttons on the home screen; home fits 390×844 with no scroll.
2. Logo menu opens; Settings shows the built-in key state; Back returns.
3. Custom cc round-trip still good: save 234 → home cc 234; Reset → 62.
4. Full flow `+62 810 813 7910` → confirm → Yes → stubbed SERVICE_ERROR:
   verdict Unknown, source "Malvryx — checker service unavailable", note
   "try again later", status box Unknown, and the fetch really used
   `?phone=%2B628108137910` with the default key header.
5. Clear key (opt-out): live checks off, next check makes no fetch at all,
   source "No API key — no live check made".
6. Saving an own key overrides the built-in one ("Your own Malvryx API
   key is saved…").

Screenshots: `docs/ui-check/ghost-v4-1-home.png` … `ghost-v4-6-result-nokey.png`.


## Re-check v1.0.4 — Baron primary + exact theme (5 Dec 2026 ~23:00 WAT)

Headless Chromium (`/opt/meta-chromium/chrome`, launched with the Hatch
WebGL domain-policy flags from `/var/lib/hatch-browser/.../webgl-allowed-domains.txt`
— without them Chrome refuses to start: "Hatch WebGL domain policy is required
for browser startup"), 390×844, GhostBridge mocked (getDefaultKey →
TESTDEFAULTKEY, getDefaultBaronKey → TESTBARONKEY, getVersion → 1.0.4),
fetch stubbed. **31/31 checks passed, zero console/page errors.**

1. Home: key-state line mentions Baron; no Settings/History buttons on the
   bare home; input has no COUNTRY/NUMBER labels; fits 390×844 no scroll;
   card bg transparent; body bg #060614; cardtitle 11px; header 11px;
   logo SVG is a diamond spiral (no circle path).
2. Logo menu opens; Settings shows the Baron key field + Save/Clear;
   saving a Baron key stores it; Clear sets the opt-out; Back works.
3. Custom cc round-trip still good: save 234 → home cc 234.
4. Full flow `+62 857 047 1234` → confirm (big number 18px, question
   14px) → Yes → stubbed Baron banned reply `{banned:true,
   ban_type:'perma_ban', violation:'Not allowed to use WhatsApp',
   category:'unknown', appeal:'Available', eu:'No',
   banned_at:'2026-11-27T23:43:00Z', appeal_filed:'2026-11-28T09:58:00Z'}`
   + appeal-status stub → verdict Banned, source "Baron BanCheck Panel",
   ban type perma_ban, violation shown, appeal status merged, fetch
   really called `POST https://baron0.com/api/v2/check` with
   `Authorization: Bearer <test key>` and `{"number":"+628570471234"}`,
   and `GET /api/v2/appeal-status?phone=...` was called.
5. Fallback: Baron 401 → Malvryx SERVICE_ERROR → Unknown, note mentions
   the Baron fallthrough, Malvryx called with `X-API-Key`.
   (Fix found by this run: the Baron fallthrough note was previously
   lost on the Malvryx SERVICE_ERROR path — now carried through.)

Theme — the 9 points from Mrai's "make it exactly as seen", each
verified against his original screenshots (`1000115258_7_p075.jpg`,
`1000115259_9_2etw.jpg`, 1080×1920), renders shot at 390×844 with
deviceScaleFactor 2.77 so one CSS px = 2.77 device px, exactly like
his phone:

1. **Background base:** flat #060614 — matches (was #241B2D gradient).
2. **Halftone dots:** bright white, ~5px CSS spacing, big soft blobs
   (dense top band, large lower-middle blob, near-empty middle) — matches.
   (First pass: dots were a uniform mesh at scale 1; the 1080 renders
   must be shot at deviceScaleFactor 2.77, not scale 1, or the dots
   read 2.77× too dense.)
3. **Scanlines:** 1px every 4px, rgba(232,225,255,.14), whole screen — matches.
4. **Cards:** fully transparent, no fill/shadow; dots/scanlines continue
   through every card — matches. Top card now 335px max-width (~86% of
   viewport, as in the originals).
5. **Logo:** diamond spiral, thick white, no circle/round ring — matches
   in shape/proportion. (First pass: 8-unit ring steps with stroke 7
   merged into a solid diamond; fixed to 12-unit steps, stroke 6 —
   turns are visibly separate now. The original's spiral is slightly
   rougher/hand-drawn; ours is clean geometric.)
6. **Input card:** no COUNTRY/NUMBER labels, narrow (~60%), tucks under
   the top card — matches.
7. **Top card title:** PROJ GHOST BOT 11px, .30em spacing; CLOSE/NEXT
   19px — matches.
8. **Confirm/result text:** big number 18px, question/verdict 14px,
   line-height 1.5 — matches.
9. **BAN BY MRAI header:** 11px, .30em spacing, clear air above the top
   card (first pass it sat on the card's top border; margin fixed) — kept
   as his custom header, not in the originals.

Side-by-side comparisons: `docs/ui-check/ghost-v5-compare-input.png`,
`ghost-v5-compare-confirm.png`, `ghost-v5-compare-result.png`.
Single-screen renders: `docs/ui-check/ghost-v5-1-home.png` …
`ghost-v5-9-result-1080.png` (1080 files are 1080×2338 at DSF 2.77).

## Re-check v1.0.5 — native bridge, readability, notes removed (6 Dec 2026 ~00:35 WAT)

Headless Chromium (`/opt/meta-chromium/chrome`, Hatch WebGL
domain-policy flags `--hatch-webgl-allowed-domains-file` +
`--hatch-webgl-allowed-domains-sha256`), 390×844, DSF 2.77,
GhostBridge mocked (getDefaultKey → TESTMALVRYXKEY,
getDefaultBaronKey → TESTBARONKEY, getVersion → 1.0.5),
httpGet/httpPostJson mocked per scenario, fetch stubbed.
**A 31/31, B 19/19, C 26/26 — 76 checks, zero console/page errors.**

- A (native Baron success): Test Baron → "Baron OK — key accepted.";
  Test Malvryx → "Malvryx key OK — checker service down."; saving a
  Baron key with leading/trailing whitespace + newline stores it
  trimmed; full flow `+234 811 194 8764` (note "Hi") → confirm →
  Yes → verdict Banned, source "Baron BanCheck Panel", ban type
  perma_ban, violation shown, appeal "Rejected — Permanent Ban" merged,
  note shown plain ("Hi", no label), honesty note empty, status-box
  text pure white, card veil rgba(6,6,20,.45); native POST verified
  (`POST https://baron0.com/api/v2/check`, `Authorization: Bearer
  TESTBARON`, `{"number":"+2348111948764"}`), appeal-status native GET
  called, zero fetch calls.
- B (Baron 401 → Malvryx SERVICE_ERROR): Unknown, source
  "Malvryx — checker service unavailable", note starts
  "Baron — key rejected (401)."
- C (no native methods): fetch fallback works, same banned result.
- Readability (vs Mrai's washed-out v1.0.4 screenshot): dots2 blob
  dimmed to .45, card veil added, text-shadow on verdict/mono/footer,
  status-box pure white — result screenshot
  `ghost-v6-1-result.png` is readable everywhere, dots still visible.
- Logo: was top-left (margin `4px 0`); now `margin: 4px auto`,
  centre x = 195/390 CSS px — matches his originals.
- Bug found by this run (would have shipped broken): the v1.0.4
  fetch-Response adapter `.then(r => r.text()...)` was left in
  runBaron/runMalvryx after the doRequest swap — it called `.text()`
  on the plain `{status, text}` object, threw, and sent every check
  to the "no connection" catch. Removed in both functions; the
  adapter stays only inside doRequest's own fetch fallback, where
  `r` really is a Response.
- Notes removed, verified: no "User note" / "never a WhatsApp
  verdict" / "a checker, not a ban tool" in visible text; footer is
  the revenge line only; key-state line is one short line.

Screenshots: `docs/ui-check/ghost-v6-1-result.png`,
`ghost-v6-2-home.png`, `ghost-v6-3-confirm.png`,
`ghost-v6-4-result-1080.png`.

## Re-check v1.0.6 — exact Baron key + Settings redesign (6 Dec 2026 ~02:10 WAT)

Headless Chromium (`/opt/meta-chromium/chrome`, Hatch WebGL
domain-policy flags), 390×844, DSF 2.77, GhostBridge mocked
(getDefaultKey → TESTMALVRYXKEY, getDefaultBaronKey → TESTBARONKEY,
getVersion → 1.0.6), httpGet/httpPostJson mocked per scenario, fetch
stubbed to fail loudly. **D 67/67, zero console/page errors.**

- Settings has exactly five buttons — SAVE ALL / TEST BARON /
  TEST MALVRYX / BACK / RESET — and the old Save custom / Save key /
  Clear key / Save+Clear Baron key / Clear history buttons are gone.
- SAVE ALL saves title, header, footer, banned-by, default CC and
  both keys (whitespace/newline stripped) in one tap ("Saved."); all
  stick across a reload; key fields show masked dots; the effective
  Baron key after reload is the SAVED one (native /me call carries it,
  not the built-in). SAVE ALL with untouched key fields leaves both
  keys alone. An emptied key field + SAVE ALL clears that key and
  opts out of the built-in default; re-saving clears the opt-out.
- TEST BARON → "Baron OK — key accepted."; TEST MALVRYX →
  "Malvryx key OK — checker service down." BACK returns to input with
  the saved header/title/CC showing. RESET restores title/CC/fields
  to the Ghost defaults and does not touch either key (TEST BARON
  still OK afterwards).
- CLEAR HISTORY moved to the History screen (small text button at the
  bottom of the list); it empties the list and the store. No Clear
  History button in Settings any more.
- Full Baron flow with the exact live response shape
  (`violation_label`, `violation_category`, `in_app_ban_appeal`,
  `is_eu`, empty `violation_reason`): `+234 811 194 8764` → Banned,
  hard_ban, "Not allowed to use WhatsApp", category unknown, appeal
  "Rejected — Permanent Ban" merged from appeal-status, EU No,
  banned at "—", source "Baron BanCheck Panel", native POST verified
  with the saved key, zero fetch() calls. No "User note" disclaimer
  text anywhere.
- The two first-run failures were test-assertion bugs, not app bugs:
  the mock records the full "Authorization: Bearer …" header value,
  and the checks compared against the bare token. Fixed in the
  harness; the app code was correct.

Screenshots: `docs/ui-check/ghost-v7-1-settings.png`,
`ghost-v7-2-settings-saved.png`, `ghost-v7-3-history.png`,
`ghost-v7-4-result.png`.

## Re-check v1.0.7 — Source gone, note in Settings, smart paste, CC 234, brand-free, frozen-check fix, updater, news, iOS motion (6 Dec 2026 ~02:45 WAT)

Headless Chromium (`/opt/meta-chromium/chrome`, Hatch WebGL
domain-policy flags), 390×844, DSF 2.77, GhostBridge mocked
(getDefaultKey → TESTBACKUPKEY, getDefaultBaronKey → TESTMAINKEY,
getVersion → 1.0.7, getClipboardText configurable, downloadUpdate
recorded), fetch stubbed to fail loudly except in the delayed/never
scenarios. **E 72/72, zero console/page errors.**

- **Frozen-checking cause (proven):** v1.0.6 called `runCheck()` in the
  same tick as `show("screen-checking")`, and the native bridge call
  is SYNCHRONOUS — it blocks the JS thread for up to 15s, so the
  checking screen never got a paint and the app looked frozen on the
  confirm screen. Fix: the screen paints first (80ms setTimeout),
  the ring spins, and a hard 20s JS watchdog guarantees the result
  screen ALWAYS appears. Verified: delayed (1.5s) check shows the
  checking screen alive (ring spinning, number pulsing) then lands on
  Banned; a synchronously-throwing bridge still reaches a result
  (Unknown); a never-resolving check hits the watchdog at ~1.5s
  (test override) → Unknown + RETRY, and RETRY re-runs the whole
  thing. RETRY button is on the result screen.
- **Source row gone:** no `#dSource` element, no "Source" text
  anywhere in the result. Diagnostics live only in the Settings test
  lines now.
- **Note moved:** no `#note` field on the home screen. Note is a
  Settings field, saved with SAVE ALL, shown plainly on the result
  with no label and no disclaimer ("my plain note" verified).
- **Smart paste:** 7 formats verified — `+234 811 194 8764`,
  `2348111948764`, `08111948764`, `811 194 8764`, `(+62) 857-047-1234`,
  `wa.me/2348111948764`, `+1 555 123 4567` — all split correctly.
  One real bug caught by the run: bare `811 194 8764` first matched
  country code `81` (Japan). Fixed: in the no-`+` branch a guessed CC
  must now leave >= 9 digits behind, otherwise it is a local number
  in the default country. No-number clipboard shows one short line;
  pasted fields flash to confirm what got filled.
- **Default CC 234:** fresh load shows 234; a stored `62` (the old
  default) migrates to 234 via a `defaults_v` flag; a deliberately
  saved `44` is kept.
- **Brand-free UI:** no Baron / Malvryx / baron0 / malvryx in any
  visible text — home, result, Settings, About all checked. Settings
  labels are MAIN CHECKER KEY / BACKUP CHECKER KEY; test buttons are
  TEST CHECKER / TEST BACKUP with brand-free result lines; key-state
  line is one short line ("Live checks are on."). Remaining brand
  mentions in `index.html` are code identifiers, comments and URLs
  only. README user-facing sections rewritten brand-free; internals
  live in a marked "For developers" section.
- **Settings:** exactly six visible buttons — SAVE ALL / TEST CHECKER /
  TEST BACKUP / CHECK FOR UPDATES / BACK / RESET. SAVE ALL saves both
  keys (trimmed) + title/header/footer/banned-by/CC/note in one tap;
  all stick. TEST CHECKER → "Checker OK — key accepted."; TEST BACKUP
  → "Backup key OK — service down."
- **Updater:** CHECK FOR UPDATES against the GitHub releases API —
  v1.0.8 available shows "Update available: v1.0.8 — tap Download."
  + Download button, which calls the native bridge with the APK URL;
  on v1.0.7 it says "You're on the latest version (v1.0.7)."; no
  connection gives "Couldn't check — no connection." No automatic
  check on launch any more (removed from MainActivity).
- **News:** logo menu → News renders the latest releases (version +
  date + notes), cached in SharedPreferences; offline with cache shows
  the cached news, offline with an empty cache shows "No news yet —
  check your connection." Never a frozen screen.
- **Full flow:** `+234 811 194 8764` → Banned, hard_ban, violation
  from `violation_label`, appeal merged, native POST verified, zero
  fetch() calls.

### Motion (v1.0.7) — iOS-style, transform/opacity only

- Screen changes: outgoing fades + slides ~8px out over ~220ms,
  incoming fades + slides up over ~320ms,
  `cubic-bezier(0.22, 1, 0.36, 1)`; screens stay in the DOM during the
  animation (visibility + opacity, not display:none mid-transition).
  Verified mid-transition: confirm-screen opacity is mid-flight at
  ~100ms and exactly 1 by ~350ms — no flash, no stuck mid-state.
- Cards: soft pop-in, scale 0.97 → 1 + fade, ~340ms,
  `cubic-bezier(0.34, 1.56, 0.64, 1)` (subtle spring).
- Buttons: press state scale(0.96) + slight opacity dip, springing
  back over ~180ms; logo button scale(0.92) on tap.
- Checking: continuously rotating ring (CSS keyframes, 1s linear,
  transform-only) + pulsing number + blinking dots.
- Menu: opens with fade + slide-down, items stagger in 30ms apart.
- Inputs: focus underline grows (border-color + box-shadow
  transition); pasted fields flash once.
- Reduced motion: a `prefers-reduced-motion` media query shortens
  everything to a plain fade; the JS `show()` also skips the slide
  when the query matches.

Screenshots: `docs/ui-check/ghost-v8-1-input.png`,
`ghost-v8-2-confirm-mid.png`, `ghost-v8-3-checking.png`,
`ghost-v8-4-result.png`, `ghost-v8-5-settings.png`,
`ghost-v8-6-news.png`, `ghost-v8-7-transition-100ms.png`,
`ghost-v8-8-transition-300ms.png`, `ghost-v8-9-updater.png`
("Update available: v1.0.8 — tap Download.").

## Re-check v1.0.8 — context-aware UI, red-dot paste, back guard, confirm pop-up, custom verdict texts, minimal Active, async bridge, cleaned News, universal onboarding, RETRY fix (6 Dec 2026 ~03:40–04:10 WAT)

Headless Chromium (`/opt/meta-chromium/chrome`, Hatch WebGL
domain-policy flags), 390×844, DSF 2.77, GhostBridge mocked
(getDefaultKey → bk-test main key, getDefaultBaronKey → bk-test,
getVersion → 1.0.8, getClipboardText configurable, downloadUpdate
recorded, async http routes with configurable delay/status),
fetch stubbed to fail loudly. **99/99, zero console/page errors.**

- **Onboarding (universal splash, same gene):** the old native splash
  was the odd one out — background `#060113` (not `#060614`),
  bold system-sans "PROJ GHOST", a grey sans tagline and a spinner.
  Fixed both layers: the native layout now uses `#060614`, the
  diamond-spiral asset (redrawn from the round spiral), serif
  "BAN BY MRAI" + the custom footer line read from prefs, no
  spinner; and the WebView shows a web onboarding overlay with the
  same CSS gene (halftone blobs + scanlines show through it, same
  spiral SVG, same Georgia serif stack as the home header —
  computed font-family verified identical), ~1.2s then a 300ms
  fade/slide into home, tap anywhere skips instantly. Verified:
  visible at open, font == home header font, body `#060614`,
  fade observed (`.closing` → `.hidden`), tap-skip works, shows
  again on reload.
- **Home clean, no loads:** no "Loading" text, no spinner, no
  network call and no fetch on home load; clipboard read runs after
  first paint.
- **NEXT dead until real:** empty/short number → NEXT dimmed +
  disabled + one inline hint ("Number looks too short."); valid
  length → live. Typing `+2348111948764` auto-detects CC 234.
- **Red dot paste:** grey/dead with an empty or number-less
  clipboard (dead tap changes nothing); red + glowing when the
  clipboard holds a number; tap smart-fills CC + number. Verified:
  `+234 811 194 8764`, `wa.me/628570471234` → CC 62, `08111948764`
  → CC 234.
- **Confirm pop-up:** NEXT opens the sheet over home (home still
  visible behind it, big number shown); backdrop tap and EDIT close
  it; YES closes it then opens checking. No `screen-confirm` page
  remains.
- **Checking stages:** real stage text ("Asking the checker…"),
  spinning ring, CANCEL aborts; 20s watchdog (500ms test override)
  → Unknown + RETRY.
- **Banned result (Mrai's correction):** FULL details table exactly
  as v1.0.7 — Phone, Ban type, Violation, Category, Appeal, EU,
  Banned at, Appeal filed, Checked at — including the "—" rows.
  "Banned by Mrai" only on banned. Appeal status merged from the
  appeal-status call ("Rejected — Permanent Ban"). Checked at shows
  the timestamp + relative time ("06.12.26 · 03:04 · just now").
  Buttons: Appeal + Exit, no Retry.
- **Active result minimal:** number + active text + "Checked just
  now · 06.12.26 · 03:04" only. No details table, no status box,
  no notes. Just Exit. Custom banned/active texts from Settings are
  used verbatim on the result (verified with "is toast.").
- **Settings:** SAVE ALL dimmed until something changes, RESET
  dimmed at defaults and live after a change (restores defaults,
  never touches keys); TEST CHECKER / TEST BACKUP dead when their
  key is empty, live with built-ins; key fields show masked dots
  whenever a key is effectively available (fixed: they used to look
  empty when only the built-in key was in use); TEST CHECKER →
  "Checker OK — key accepted." / "Checker key rejected (401) —
  re-copy the key." with the tested state remembered in prefs;
  emptying a key field opts OUT of the built-in by design (next
  check skips the main checker entirely, backup only).
- **Updater freeze (root cause, proven):** v1.0.7's CHECK FOR
  UPDATES froze because the native bridge calls were SYNCHRONOUS
  on the JS thread — the tap blocked the whole app for up to 15s
  and "Checking for updates…" could not even paint. v1.0.8 runs
  ALL bridge network calls on a background thread and returns
  asynchronously via `window.__ghostHttpDone`. Verified with a
  3s-delayed releases response: the UI stays responsive (evaluate
  round-trip fast, "Checking for updates…" paints at once), then
  "Update available: v1.0.9 — tap Download." + Download calls the
  native downloader with the APK URL; same version → "You're on
  the latest version (v1.0.8).", no Download.
- **News cleaned:** raw release notes with a SHA, a URL, a markdown
  header and a `- feat:` line render as version + date + "Real human
  note here. More words." only; a release with no notes shows
  "Update available." The news dot actually works now: CHECK FOR
  UPDATES finding v1.0.9 lights it, opening News clears it.
  Offline + empty cache → "No news yet — check your connection."
- **Back guard:** `__ghostHandleBack()` returns false only on the
  home input screen; true from settings, pop-up, checking (cancels
  the check — and the cancelled check lands no result later),
  result, menu and news.
- **RETRY bug (Mrai, 6 Dec ~03:46 WAT):** tapping RETRY dropped
  onto a half-rendered home (logo + quote only). Root cause: `show()`
  hid the leaving section with a 230ms setTimeout, but a second
  `show()` inside those 230ms (RETRY → checking → fast check
  resolves → result) let the stale timeout fire after the section
  had become the visible screen again and hide it — ending with NO
  section visible. Fix: a generation token (`showSeq`) — a
  hide-timeout only fires when its token is still current and its
  element is not the visible screen; the incoming screen cancels
  any pending hide; a 450ms repair check forces the current screen
  visible. Verified: RETRY with a 0ms check lands on a fresh result
  (no stale hide), RETRY with an 800ms check shows the checking
  screen (never home) then a fresh result, and home after Exit
  renders whole (card + CLOSE/NEXT + title, non-empty boxes,
  opacity 1).
- **Stale-check generation (found by this run):** cancelling a slow
  check and starting a new one let the cancelled check's late
  response hijack the screen — `checkCancelled` is one shared flag
  and `goCheck` resets it, so the stale `.then` passed the guard.
  Fix: a check generation token (`checkSeq` / `checkAlive(seq)`) —
  every continuation and `finish()` drops a stale generation.
  Verified: cancel a 3s check, run a fast Active check, wait past
  the slow check's resolution — the Active result stays, no hijack.
- **Brand-free UI:** no Baron / Malvryx in any visible text
  (home, result, Settings, About, news, updater all checked);
  zero fetch() calls in the whole run.

Screenshots: `docs/ui-check/ghost-v9-1-onboarding.png`,
`ghost-v9-2-onboarding-fade.png`, `ghost-v9-3-home.png`,
`ghost-v9-4-popup-mid.png`, `ghost-v9-5-checking.png`,
`ghost-v9-6-result-banned.png`, `ghost-v9-7-home-after-exit.png`,
`ghost-v9-8-result-active.png`, `ghost-v9-9-settings.png`,
`ghost-v9-10-updater.png`, `ghost-v9-11-news.png`.
