# FocusLearn — Personal Self-Study Android App

Native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, **Android Do Not Disturb APIs**, and **Text-to-Speech**.

## What Is Built

| Module | Key Features |
|---|---|
| **Module 1: Smart Focus Mode** | Up to 3 trusted contacts (`READ_CONTACTS` picker + manual fallback), durations `30 min / 1 hr / 2 hr / 4 hr / Custom`, live countdown timer (in-app + foreground service notification), exact backup & restoration of previous DND settings, alarm fallback if process is killed. |
| **Module 2: Daily Vocabulary** | 10 new English words/day offline via Room (30 high-yield starter words included across 3 days), English & Hindi meanings, synonyms, antonyms, bilingual example sentences, native `TextToSpeech` pronunciation, favourites, SM-2 spaced repetition revision queue, learned/difficult tracking, and interactive daily MCQ quiz. |
| **Module 3: Daily Current Affairs** | Categories (`National`, `International`, `Economy`, `Science & Tech`, `Govt Schemes`, `Sports`, `Awards`, `Appointments`), exam tags (`SSC CGL`, `SSC CHSL`, `SSC MTS`, `Railway`, `Banking`, `Bihar Govt`), English & Hindi summaries, key facts/dates/stats box, grounded MCQ with explanation, original source links, SHA-256 deduplication, bookmarking, and live sync (verified JSON backend or official PIB RSS fallback). |
| **Module 4: Dashboard & Progress** | Live Focus Mode status banner, today's 10 vocab & current affairs progress, daily quiz score, streak counter, 7-day activity bar chart, total learned words, saved words & bookmarked news shortcuts, and Light/Dark theme toggle. |

## Build & Run (Android Studio)

Because this Windows machine does not currently have **Android Studio / Android SDK** installed:
1. Install **Android Studio Ladybug (2024.2+)** or newer (includes JDK 17/21 and Android SDK 35).
2. Open `c:\Users\Himanshu\Desktop\New_App` in Android Studio and let Gradle sync.
3. Connect your **Motorola Edge 60 Fusion** (Android 15) with **USB Debugging** enabled, or start an API 35 Emulator.
4. Click **Run** (`app`).

## Testing Checklist for Motorola Edge 60 Fusion (Android 15 / Hello UI)

1. **DND Policy Access:** Open **Focus** tab -> tap **Grant DND Access** -> enable FocusLearn in Android Settings -> verify status switches from `Access Needed` to `All Allowed (Normal)`.
2. **Trusted Contacts:** Add 2–3 trusted contacts via **Pick Contact** (verifies runtime `READ_CONTACTS` prompt) and tap **Star** to mark them as starred in Motorola Contacts.
3. **Focus Session & Restore:**
   - Start a **30 min** (or custom **5 min**) session.
   - Confirm notification countdown appears (verifies Android 13+ `POST_NOTIFICATIONS` and Android 14+ `FOREGROUND_SERVICE_SPECIAL_USE`).
   - Confirm calls from a starred contact ring normally while other callers are silenced.
   - Tap **End & Restore Previous DND** (and also test letting the timer finish) and verify your exact prior DND state is restored.
4. **Hello UI Battery Optimization:** In Settings -> Apps -> FocusLearn -> Battery, set to **Unrestricted** so long 2–4 hour sessions stay exact.
5. **Vocabulary & TTS:** Tap the speaker icon on a word to test English pronunciation, favourite a word, rate words with SM-2 buttons, and complete the Daily Quiz.
6. **Current Affairs Sync:** Tap **Refresh** to test official PIB RSS fetching and deduplication, then configure `CURRENT_AFFAIRS_API_URL` in `app/build.gradle.kts` when your backend feed (see [backend/current_affairs_pipeline.md](backend/current_affairs_pipeline.md)) is deployed.

## Unit Tests

Run `.\gradlew.bat testDebugUnitTest` inside Android Studio terminal once the SDK/wrapper is synced to verify `Sm2SchedulerTest`.
