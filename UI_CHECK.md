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
