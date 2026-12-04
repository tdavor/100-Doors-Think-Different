# 100 Doors: Think Different

**Version 0.7.4 — All 100 doors implemented**

The obvious answer is rarely the answer.

A small offline puzzle game in which all 100 doors are implemented across five chapters. The game has no lives, energy, account or backend. Original vector/canvas graphics are rendered at runtime.

## Included

- 100 doors: 79 interactive multi-stage rooms and 21 retained introductory/gesture rooms. Every redesigned room requires a sequence of actions ending with a physical key-to-lock drag.
- Tap, drag, swipe, simultaneous two-finger touch, accelerometer shake, upside-down orientation, timed puzzles, an in-game brightness control and interactive lock panels.
- Three increasingly explicit hints for every puzzle (2 coins for the first hint, 3 for the second and 5 for the full solution; all three cost 10 coins. Start with 10 coins, earn one per first completion; existing balances and unlocked hints persist).
- Sequential unlocking, replay, restart, local progress persistence and reset confirmation.
- Five local achievements: first door, ten doors, all one hundred, five distinct doors without hints, and a sub-three-second solve.
- English and Swedish interface, local-only game storage; network permission is limited to the debug updater. Fallback controls for missing sensors and accessible alternatives in device-awareness levels. Chapter 3 uses local battery, time, media volume, light, proximity, accelerometer and Android settings snapshots without requesting sensitive permissions.
- GitHub Actions build for a debug APK and unsigned release AAB, and unit tests.

## Escape-room redesign

79 rooms now use a common drawn door and interactive mechanics: symbol sequences, switch circuits, memory, sliding tiles, route boards, actual ferry crossings, clock hands, water-jug measurement, tool selection and key delivery. The remaining 21 introductory doors retain their full canvas room. No active level uses keyboard code entry. Microphone challenges use short local PCM amplitude/noise detection only after explicit user activation and Android permission. No recordings are saved, uploaded or transcribed. Alternatives are available for missing sensors or permission refusal. Music is paused for microphone rooms. The microphone detector needs calibration on real devices.

## Language and door grid

Settings → Language: English or Svenska. The choice is saved, defaulting to Swedish for Swedish system locales. All 100 level clues and all 300 hints have Swedish versions. The door grid uses drawn door icons instead of font glyphs, with open, available and locked states. English wordplay retains its English answer identifiers.

## Solve

Open a stuck door for 15 coins, minus the current prices of hints already unlocked for that door (15/13/10/5). Confirmation is required. Solve unlocks progression but grants no coin, hint-free achievement or speed record. Developer mode and already completed doors are free; genuine replays can still earn normal hint-free/speed recognition but no extra coin. The home awards button is labeled Awards / Medaljer.

## Door 9 and Paper Storm (26)

Door 9 now has no handle. Door 26 draws six individual folded paper sheets in the room, which move away progressively with detected breath. The microphone session automatically starts when previously authorized, otherwise offers explicit permission. It has no timeout and stays active until the door opens, except when the app is backgrounded or the player chooses the accessibility alternative. PCM samples are processed locally and discarded; no recordings or network transmission.

## Animated microphone rooms

All eight breath levels (26, 38, 60, 75, 83, 92, 98, 100) use a shared foreground microphone session and breath-reactive room graphics: flying sheets, dust clouds uncovering a plaque, a flickering shrinking candle flame and spinning fans. Microphone permission and accessibility fallback are preserved. No timeout or saved audio.

## Background music

Original 24-second ambient instrumental loop, synthesized locally once and cached. Enabled by default; Settings → Background music remembers your choice. Music pauses when the app is backgrounded, respects audio focus and is muted in doors 45–46 (media volume challenges).

## Developer Mode

Settings → Developer Mode is available only in debuggable APKs. It starts disabled, persists on the device, and unlocks all 100 doors for testing, with free hints. Developer attempts never change normal completion, coin balance or achievements. Free developer hints are temporary for the current attempt; already purchased hints are preserved. Release AABs do not expose this switch.

## In-game test updates

Debug APKs check GitHub Releases automatically at launch. Settings → Check for updates also checks manually. A newer stable-signed build is downloaded into the private app cache, checked against its SHA-256, package, version and signing certificate, then opened in Android's installer. Users must confirm installation. The Play AAB has neither the GitHub installer nor its permissions.

This repository is private. Until a public release feed is chosen, use Settings → Set up private GitHub access with a fine-grained token restricted to this repository (Contents: read-only). The token is stored encrypted by Android Keystore and is never embedded in the APK.

### One-time persistent test signing setup

Generate or reuse a **private** test keystore with alias androiddebugkey. Do not commit the keystore or password. Set GitHub Actions secrets DOORS_DEBUG_KEYSTORE_B64 and DOORS_DEBUG_KEYSTORE_PASSWORD. For example, on a machine with gh and keytool:

    bash scripts/setup-test-signing.sh

Use the same password for key and store. Re-run Android CI after configuration. Keep a safe backup of the key; all future test versions require it. Older ephemeral-signed CI APKs may require a one-time reinstall, which can erase game data. Builds without the secret are labeled bootstrap-only and intentionally excluded from the automatic update feed. Every published build includes update.json metadata.

## Download

[Android test builds (APK)](https://github.com/tdavor/100-Doors-Think-Different/releases) — choose the newest pre-release and download `ThinkDifferent-debug.apk`. Repository access is required. The unsigned AAB is not an installable APK.

## Build

Use JDK 17, Android SDK Platform 36 and Gradle 8.13. The minimum Android version is 8.0 (API 26). Open the folder in Android Studio and select a compatible local Gradle installation (this source package does not include the Gradle wrapper binary). Or run:

    gradle :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease

In a GitHub repository, the included .github/workflows/android.yml automatically runs on push and can also be started in the [Actions tab](https://github.com/tdavor/100-Doors-Think-Different/actions). Successful builds on main publish the APK and unsigned AAB directly to a versioned GitHub pre-release (v0.5.0 etc.) instead of Actions artifacts. A tag is created only after successful tests and compilation. The release AAB is unsigned and must be signed with the project's release/upload key before distribution.

## Verification

The dependency-free puzzle rules were compiled and executed locally using Kotlin. All first 20 correct solutions in v0.1.0, wrong code rejection, three-hint availability, hidden-key ordering, leading-zero handling and prevention of repeat completion passed. To reproduce:

    kotlinc app/src/main/java/com/kutija/thinkdifferent/{Puzzle,MindRules,MasterRules}.kt scripts/Smoke.kt -include-runtime -d /tmp/doors-smoke.jar
    java -jar /tmp/doors-smoke.jar

GitHub Actions successfully compiled v0.2.0 and published the test release (run 46959372774). v0.4.1 compiled and published successfully (run 46965826354). v0.5.0 compiled, passed CI and published (run 46969020458). v0.5.2 passed CI (run 46970317332). v0.6.0 passed CI (run 46972723699). v0.7.0 passed CI (run 47036610098). v0.7.1 failed CI due to a JVM setter naming clash; v0.7.2 fixes it and adds Solve. CI verification is pending. Device testing is still pending. Test on a real phone: multitouch, shake/rotation sensitivity, timer pause/resume, screen sizes, touch targets, accessibility, and persistence after process death. The app is currently an English-only development prototype, not a Play Store-ready release.

## Scope and next steps

- Level 7 uses a room-only brightness control; no device settings permission is necessary.
- Levels 2 and 11 require dragging the covering object, collecting the revealed key, then tapping the door.
- Master Challenge levels 81–100 combine two or more sequential locks; the final door includes a drag, reverse-code and timing challenge.
- Ads, Google Play Billing, premium skins and paid entitlement are not connected in this prototype. Coin shop previews $1.99/10 and $4.99/40; purchasing is disabled until Google Play Billing is configured. Settings links to GitHub Releases (private repository requires login) and Buy Me a Coffee. Integrate test ad units first, then configure age-appropriate ads, consent and Google Play target-audience compliance before release (the GDD includes 12-year-olds).
- Localize the room text and UI; add sound, door-opening animation, accessibility alternatives, adaptive layout and device QA.
- Verify title availability and branding before publication. The development package ID is com.kutija.thinkdifferent.

## Close-range breath detection (0.7.5)

All eight microphone rooms use 100 ms PCM windows, an 800 ms ambient calibration, low-frequency energy, autocorrelation, crest factor and continuity checks, and 15 consecutive matching frames (1.5 s). Rejected frames reset the gesture. Unprocessed audio is requested on supporting devices. This is a conservative signal heuristic, not a physical distance sensor; real-device testing is required.

## Language audit (0.7.6)

All 100 level clues and 300 hints plus interactive prompts, device labels, options, logic-circuit lines and updater messages were audited. Explicit Swedish translations replace partial circuit phrase substitutions. Canonical answer IDs remain in English; intentionally English word/cipher puzzles retain their necessary tokens, with Swedish explanations. A JVM test checks every active MasterStep text and the level-42 circuit.

## Fantasy Edition (0.8.0)

Native illustrated wooden doors, stone arches, gold highlights and a warm color scheme unify home, door grid and puzzle rooms. The launch screen lasts 1500 ms plus 500 ms dissolve; it uses vector art offline, and automatically prefers an optional approved GIF at `app/src/main/assets/splash.gif`. First-time genuine wins retain the existing +1 coin reward; the persisted balance updates immediately, while the coin pill animates and displays the previous balance until the coins arrive. Solve, replays and developer mode do not award coins. Sound effects can be disabled independently.

Coin counter is now in the top-right of the play screen, and actual door center positions are used as flight origins. The opening begins first; reward coins leave the door 250 ms later. No changes to the reward amount.

## Stable signed test channel (0.8.1)

Publishing on main now requires persistent test signing secrets and verifies the APK signer against the configured keystore before uploading. The public certificate SHA-256 fingerprint is recorded in update.json and the build summary. No unsigned or ephemeral-key APK may replace a signed release. Existing installations signed with an earlier temporary key require a one-time reinstall; subsequent APKs must retain the same signing identity.

## Fantasy icon & consistent key gestures (0.8.2)

New wooden arch/coin launcher icon with adaptive Android foreground. All active physical keys are dragged to the lock. Doors 1, 2, 11, 13 and 15 now require a drag; hiding-sign and phone-rotation prerequisites remain. The tiny key is magnified during dragging. All 79 multi-stage rooms retain a final drag and now use the same validated drag geometry as legacy rooms. Tapping the key or door, or dropping away from the lock, does not complete these levels. English and Swedish hints are updated. The app ID and persistent signing workflow remain unchanged.

## Public in-app updates (0.8.3)

The repository is public. Debug builds no longer require a GitHub account or personal access token. The app removes legacy locally stored updater credentials and uses public release metadata and HTTPS browser download URLs. The installed certificate is compared with the release certificate before download; SHA-256, byte length, package, version and APK signing certificate are checked before installation. Android confirmation remains required. Release builds continue to use their store-managed update channel.

## Adventure expansion (0.9.0)

Five chapter-specific environments and original ambient variations; boss doors 20/40/60/80/100 include mechanical wiring or gear puzzles and award five coins on first genuine completion. Daily challenges, hidden coins, secret rooms, collection, daily bonus, statistics, sharing and local backup are built into the adventure/settings screens. No three-star rating system.

AdMob production ads are deliberately not active. The shop displays a disabled optional-rewarded-ad entry; live integration requires the publisher's AdMob app ID, rewarded ad unit ID and privacy/consent setup. The game has no ad SDK/network requests for ads in this build. The local backup is user-editable and intended for personal offline progress, not a tamper-proof paid-currency ledger.

## Rewarded ad sandbox (0.9.1)

Debug APK uses Google Mobile Ads SDK 25.5.0 and UMP 4.0.0 with Google's official demo application and rewarded unit IDs only. The optional shop control requests privacy consent before loading, then requires an explicit Watch action. A completed SDK reward callback grants 2 coins, max 3 times per local day; dismissal alone grants nothing. Release AAB has no ads SDK and no live ads. To enable monetization later, supply your AdMob App ID and rewarded ad unit ID, configure Privacy & messaging, determine audience/age treatment and complete store disclosures and device testing. No credentials or live advertising IDs are required for testing.

### Build compatibility fix (0.9.1)

Google Mobile Ads 25.5.0 contains Kotlin 2.3 metadata. The build toolchain is aligned to Kotlin/Compose compiler 2.3.10, Android Gradle Plugin 8.13.2 (R8 8.13.19) and Gradle 8.13, retaining Java 17 and compile/target SDK 36. See https://developer.android.com/build/releases/agp-8-13-0-release-notes and https://kotlinlang.org/docs/gradle-configure-project.html. The persistent signing identity and test-only advertising configuration remain unchanged.

## 0.9.2 – spoiler-free microphone puzzles

The eight microphone puzzles (26, 38, 60, 75, 83, 92, 98, 100) no longer display the required blowing action, microphone status, airflow text or permission request in the normal room. Visual prop reactions and the general clue remain. The explicit microphone instructions are in tier-three hints only. A one-time optional permission introduction appears after the splash on the first launch, including the first launch after upgrading if permission is not already granted. Android requests RECORD_AUDIO only after the player chooses Allow access. Denying it, missing hardware, recorder failure, or selecting the touch alternative in Settings keeps all rooms playable via a neutral alternative control. Permission settings are independent of game progress/backup. Audio remains local and the microphone session is limited to the foreground microphone room.

## 0.9.3 – opt-in accessibility alternatives

Settings → Device access → Accessibility alternatives is the sole opt-in switch for touch alternatives in microphone, accelerometer, light, proximity and physical-volume challenges. Defaults to off and preserves any previous explicit touch-alternative preference. No per-level activation button or automatic substitute controls when permission or hardware is missing; a neutral Settings notice is shown when a device feature is unavailable. Enabling the setting uses the alternative rather than listening to the corresponding sensor. Permission denial does not automatically enable alternatives. The settings switch is separate from game progress.

## 0.9.4 – advanced logic

Every door from 41 onward contains at least one reasoning board. Rooms without an existing reasoning board receive a deterministic deduction lock, Latin number grid or linked-gear mechanism before the key. Code clues are generated to uniquely identify a secret using exact and misplaced digits; number grids have one valid completion. Linked gears now rotate neighbours in the opposite direction, with three or four gears, both directions, a shortest-path-derived move budget, Undo and Reset. Difficulty increases by chapter. Existing sensor and item stages remain intact. Added pure rule tests for unique solutions and minimum gear distance.

Advanced route boards use 5×5 or 6×6 layouts, ordered checkpoints, decoy paths and exact move counts. All generated routes include a validated legal path. Lights use a minimum of five or more moves, with 4×4 boards at 81+. Sliding puzzles use exhaustively selected 14/18/22/24-move states. Early door mechanics remain unchanged except the linked gears.

## 0.9.5 – unlimited gear moves

All linked-gear challenges, including secret rooms and boss doors, allow unlimited rotations. The move counter is informational only; Undo and Reset remain available. Linked-neighbour rotations, starting difficulty and simultaneous alignment requirements are unchanged. Other puzzle mechanics are unchanged.

## 0.10.0 – Workshop expansion, phase 1

21 existing later doors gain new deterministic mechanisms: rotating pipe connections with leak checks, mirror-beam tracing, concentric numeric rings with simultaneous equations, draggable balance weights, and collecting/combining two inventory objects. No rotation or time limit for the new boards. Three paid hint tiers retain the existing per-door prices, now showing hints for the current lock stage; purchased tiers remain available for other stages of the same door. English/Swedish UI. Pure rule tests validate generated solutions and new hints. Story, additional gesture puzzles, tangram, sliding blocks, endless/challenge modes, weekly challenges and full mid-board autosave are separate later work.

## 0.10.1 – spatial puzzles and multitouch

31 existing later doors receive an additional spatial or gesture mechanism: rail-constrained 6×6 sliding blocks (8–11 optimal moves, unlimited attempts), seven-piece classical tangram with quarter-turn rotation, drag and snap, two-finger frozen seals, simultaneous dual switches and pinch-out expansion. No explicit gesture solutions are shown outside hints. Gesture fallback controls are only visible when Accessibility alternatives is enabled in Settings. Dynamic hints include a validated sliding-block solution. English and Swedish text, Undo and Reset for spatial boards. Tests cover legal non-overlapping block moves, solution lengths, tangram area and placements, and gesture predicates. No real device multitouch test has been performed.

## 0.11.0 – The Architect's Secret

Ten original bilingual story letters unlock after each consecutive ten completed doors. Collect them under Adventure or Awards; new letters are announced in the victory dialog. Each letter carries one marked word, and the complete hidden message is revealed only after all 100 doors. Completion with purchased Solve counts as normal progression; developer-mode solves do not unlock story fragments. Existing progress and backups automatically grant earned letters; reset removes access. No new purchases, reward currency or separate migration. A new achievement celebrates finding all ten letters. Tests verify all 101 progression states, nonconsecutive completion, both languages and the final message.

## 0.11.1 – one puzzle per door

The 80 master rooms now have exactly one main mechanism; the other 20 native rooms remain single puzzles. No follow-up key drag after a mechanism. Five difficulty bands: introductory 1–20, simple deduction and gestures 21–40, intermediate 41–60, advanced 61–80, hardest 81–100. Four-gear and four-number-grid puzzles are reserved for the last chapter. Existing completed doors, coins, story and purchased hints are retained; hints refer to the current mechanism. Other reusable mechanisms remain in source.

## 0.12.0 – Endless & Challenge

Challenge mode replays completed doors without hints or Solve, no campaign rewards or records; completions saved separately. Endless unlocks after all 100 campaign doors; deterministic per-round seeds and seven rotating generated board families, no lives, timer or move limit. Endless count and challenge completions included in compatible backups. Debug mode can preview without changing progress. Endless currently generates configurations from seven board families, not unlimited unique puzzle types. New modes are accessible through Adventure.

## 0.12.1 – Curiosity Edition

Removed all clock-setting and balance-scale rooms from the campaign, and balance from Endless. Tangram appears once; number grids, numbered rings and route puzzles each appear twice. Nine new original mechanisms: hidden optical lens, fractured mural edge matching, rotating and translating stencils, directional rune fusion, double-ended rune tablets, boolean output circuits, guardian placement deduction, crate pushing, simultaneous sliding gravity gems. Authored crate and gravity solutions and generated puzzle validation tests. The campaign still has one puzzle per door and five difficulty bands, with all new text and three hint tiers in Swedish/English. Endless rotates twelve generated board families. Existing progress, story, coins and signing are unchanged. General design inspiration: The Room (Fireproof Games), Gorogoa (Buried Signal), and Baba Is You (Hempuli); no third-party graphics, code, or levels copied.

## 0.12.2 – authored single-door variety

Level 51 now has independently selectable rune tablets and a large explicit Rotate tablet control. Add tablet is enabled only for the matching end. Undo returns the last tablet for rotation. Reworked 45 campaign doors with bespoke rules, including optical observation, rubbing soot, acrostic, Euler bridges, paper folding, tents, colour filters, flood fill, bolts, skyline, tic-tac-toe, mirrored walkers, robot programming, train shunting, rolling die, expression stack, nonogram, Braille, Nim, map colouring, battleship, frogs, matchsticks, knight collection, mines, wave interference, changing rules, finite-state machine, reversing stones, Hanoi, Hashi, exact cover and peg solitaire. All 81 master-room mechanism IDs are distinct; 19 native rooms remain. The authored boards share a lightweight interaction renderer, and some use familiar touch controls. Endless and replay modes intentionally reuse mechanisms. Existing coins, story and solved-door progress are retained. Unit tests replay the authored solution for every new room and check duplicate master IDs. Swedish/English instructions and hints. Design references: A Little to the Left, Railbound, Human Resource Machine, The Witness, and Rusty Lake; no third-party art, levels or code copied.

## 0.12.3 – skyline clarity

Door 53 now displays row maxima (2,3) and column maxima (3,2) directly beside a visual 2×2 tower board. Stacked blocks and numeric heights replace horizontal glyphs. Shorter English/Swedish instructions, unambiguous hint 2 and explicit corner constraints. Clues and validation share the same rule constants. The door scene and scrolling puzzle area are clipped to their bounds, with a smaller door image at 53. Exhaustive test checks all 256 configurations for exactly one valid solution. Existing progress and signing unchanged.

## 0.12.4 – clarity and hint audit

Clarified corner, footprints, key teeth, tent adjacency, vessel commands, cord swap, skyline hint progression, tic-tac-toe, packing, robot commands, railway abbreviations, nonogram, Braille, trap counts and rule-switch controls. Final hints for gears, lights and sliding tiles use actual solver paths; tangram includes initial rotation counts. Tool and truth-label hints explain the specific operation. Tests replay solution paths and check all 100 doors have three nonempty distinct hints in both languages. Device interactions and visual comprehension still require on-phone testing.

## 0.12.5 – Resource efficiency

Static native rooms no longer poll redraws (previously ~6.7 per second); reaction door schedules only its next state boundary, wait door schedules its deadline. Release sensors on successful interaction, lower sampling rate for proximity/light only, and keep motion thresholds unchanged. Reuse FFT buffers per microphone session and skip autocorrelation only for frames already ineligible by existing thresholds; microphone exits on completion and cancellation. Release background music resources outside the foreground and cancel unfinished WAV generation; use unique temporary files with cleanup. Splash decoder is scoped to the splash. Adventure date checks only in foreground, once per minute; hints calculated once per dialog and fewer repeated rule allocations. Gear BFS uses packed integers and lamp BFS precomputes XOR masks. No changes to campaign, progress, accessibility alternatives, signing or ads. Added reusable detector equivalence test. Actual RAM and battery savings require device profiling.
