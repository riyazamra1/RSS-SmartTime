# RSS SmartTime — Complete Product Requirements

**Product:** RSS SmartTime  
**Package:** `com.riyaz.rsssmarttime`  
**Developer:** Razeen Secure Solution  
**Tagline:** **Time. Triggers. Intelligence.**  
**Platform:** Native Android (Kotlin + Jetpack Compose)  
**Primary positioning:** AI Clock + Smart Actions/Automation + Animated Widgets

This document is the product source of truth for implementation, testing, and AI-assisted development. Requirements marked **Planned** or **Partial** must not be described as complete. Android/API restrictions must be surfaced honestly.

## 1. Product principles

- Deliver a reliable, battery-conscious, modern Android time assistant.
- The RSS Kit first-run account flow is mandatory: registration/login and the required real email OTP gates entry to the app; no guest bypass unless the owner explicitly approves it.
- After successful authentication, core clock, alarms, timers, stopwatch and local automations must remain usable offline wherever technically possible. Network loss must not disable locally available features.
- Authentication, local feature availability and cloud synchronization are separate states. A signed-in session does not imply successful cloud sync.
- Mandatory registration/login, Terms acceptance and real OTP requirements are defined by `docs/RSS_KIT_APP_STANDARD.md` and its OTP section; that document takes precedence over any older conflicting text here.
- Use clear permission/capability checks; never simulate success for an unsupported action.
- Persist user data, restore supported schedules after reboot/time changes, and provide useful execution history.
- Avoid unnecessary background services, persistent notifications, excessive animations and battery drain.
- Do not add paid services, new domains, accounts, APIs, repositories, cloud resources or third-party infrastructure without explicit owner approval.
- Use existing RSS infrastructure only after its availability and suitability are verified.
- GitHub source repository is public by owner decision. Keep public source free of secrets, private user data and confidential configuration; encrypt sensitive application data and backups.

## 2. Brand, design and UX

- App name: RSS SmartTime.
- Visual identity: premium, modern, clean, light-first; support light, dark and system themes.
- Brand direction: graphite/black with metallic gold or champagne-gold accents; restrained gradients and motion.
- App-specific SmartTime logo belongs on app surfaces. Razeen Secure Solution company logo is reserved for designated company-branding surfaces and must never be stretched, recolored, cropped, redrawn or distorted.
- Main home hero communicates **AI Clock • Smart Actions • Animated Widgets**.
- Main hero pillars: AI Clock, scheduled Smart Actions/automation, animated clock widgets.
- Use clear typography, consistent spacing, accessible contrast, colorful but coherent icons, useful cards and a polished navigation drawer/profile surface where applicable.
- Motion must be subtle, purposeful and battery-conscious; stop or reduce animation when not visible.
- Splash artwork must preserve correct logo proportions and sizing.

## 3. AI Clock and time intelligence

- Understand natural-language time and schedule requests.
- Create alarms and Smart Actions from natural language.
- Suggest sensible alarm/timer settings while requiring confirmation before saving.
- Answer timezone and world-time questions; calculate time differences.
- Detect conflicting schedules and explain the conflict.
- Summarize today's upcoming alarms, events and Smart Actions.
- Parse recurring instructions such as “Remind me every weekday at 8 AM.”
- Convert multi-step instructions into a reviewable automation, e.g. “At 10 PM, remind me, switch to silent mode if supported, and start a 30-minute sleep timer.”
- Flow: user request → AI interpretation → editable schedule/action plan → user confirmation → local Android execution → result/history.
- AI must not claim an action was created, sent, or executed unless the relevant operation actually succeeded.
- Cloud AI features must disclose backend/network requirements and must not be represented as free unless the actual service is free and configured.

## 4. Smart Actions and automation — core hero feature

### Builder and lifecycle
- Visual builder with **WHEN / REPEAT / DO THIS / Add Action**.
- Support one-time date/time and recurring schedules.
- Support ordered multi-step action sequences.
- Support conditions and device capability/permission checks.
- Allow actions to be enabled/disabled, edited, duplicated and reviewed.
- Show execution lifecycle: Scheduled → Running → Completed or Failed.
- Maintain per-action and per-step result, timestamp and meaningful failure reason.
- A failed step must not be recorded as successful. Continue/stop behavior must be explicit and predictable.
- Provide an execution history and a way to inspect individual step results.

### Recurrence
- One-time, daily, weekdays, weekends, weekly and selected custom weekdays.
- Repeating actions calculate and schedule the next occurrence after execution.
- Custom recurrence requires at least one selected day.
- Future enhancement: start/end dates, holiday exceptions, pause windows, templates, bulk enable/disable and duplicate workflows.
- Reboot, time changes and timezone changes must re-evaluate eligible schedules.

### Reminder notifications
- No always-on or persistent notification merely because an action is upcoming.
- Default reminders: **1 hour before** and **10 minutes before**.
- User can independently enable/disable and adjust each lead time.
- Execute the target action at the scheduled time.
- Clamp/validate lead times to sensible positive values (1–1440 minutes); avoid reminders at or after target time.
- If notification permission is unavailable, record the reminder failure honestly.

### Supported action catalogue
- Notification/reminder.
- Start timer.
- Start sleep meditation/audio session.
- Open app.
- Send SMS (subject to permissions, confirmation and Play policy).
- Ring / vibrate.
- Silent or Do Not Disturb (subject to policy, access and user-granted special permission).
- Wi-Fi/Bluetooth controls only where the Android version and permissions permit; otherwise provide a settings/user-confirmation route.
- Airplane mode must not be promised as a direct third-party app toggle on modern Android; use a supported user-mediated route.
- Brightness only where the Android API/permissions allow; otherwise open the appropriate settings.
- Action sequences and future capability adapters.

**Non-negotiable:** show an explicit unsupported/permission-required result. Never report success because a settings screen opened or an intent was launched.

## 5. Clock faces and customization

Provide multiple selectable faces:
- Classic analog, modern digital, minimal digital, premium/luxury, neon, flip, retro LED, dot-matrix, 24-hour/military, large bedside and immersive full-screen.

Customization:
- Second-hand sweep/tick/hidden; hand style, speed and smooth/mechanical/minimal behavior.
- Face, hand, background and accent colors; gradients/textures.
- Arabic/Roman/no numerals; date/day/seconds; analog + digital combination.
- Fonts, size, alignment and position; 12/24-hour format.
- Optional tick sound/haptic with user controls.
- Keep animation efficient and pause off-screen.

## 6. World clock

- Search cities/timezones.
- Display local time, date, UTC offset and day/night indication.
- Compare time differences.
- Add/remove/reorder saved cities.
- Provide useful home-screen widgets.
- Handle daylight-saving and timezone database changes through platform timezone data.

## 7. Animated widgets

A major product pillar, not a decorative afterthought:
- Animated analog and digital clocks.
- Dynamic time/date display.
- Alarm and upcoming Smart Action widgets.
- Timer/countdown widgets.
- Customizable size, face, color and appearance.
- Subtle hand motion, pulse, orbit/trigger ring and state transitions.
- Battery-conscious updates; no continuous high-frequency work when not visible.
- Widgets must refresh after reboot, time/timezone changes and relevant data updates.

## 8. Alarm system

- Create, edit, delete, enable/disable and label alarms.
- Normal alarm or alarm that triggers an action/sequence.
- One-time, daily, weekly, custom weekdays, workday/weekend and date-range schedules.
- Holiday exceptions and temporary pause as future enhancements.
- Custom sound or user-selected audio; individual volume, vibration, gradual volume, snooze duration/limit and dismiss method/challenge.
- Color and appearance customization.
- Gentle wake-up, optional pre-alarm, next-alarm display, snooze countdown, missed-alarm history and challenge.
- Templates, duplicate, bulk enable/disable and upcoming timeline.
- Use AlarmManager/exact-alarm APIs appropriate to Android version.
- Explain Android 12+ exact-alarm access, Android 13+ notification permission, Doze/battery restrictions, reboot/timezone/time changes and full-screen intent restrictions.
- App process closure must not silently cancel alarms. Be honest about force-stop and manufacturer-specific battery restrictions.

## 9. Timer

- Hours/minutes/seconds; start, pause, resume, reset.
- Multiple simultaneous named timers.
- Completion sound, vibration and notification.
- Background countdown and restore after supported process/device lifecycle events.
- Quick presets: 1, 3, 5, 10, 15, 30, 45 and 60 minutes.
- Custom presets, repeat, interval, multi-stage timer and timer groups.
- Add time while running; full-screen countdown; history.
- Persistent countdown notification only while a timer is actively running, with appropriate user controls.

## 10. Stopwatch

- Start/pause/resume/reset and lap/split recording.
- Best, slowest and average lap; compare laps.
- Scrollable lap list, share/export, milliseconds, full-screen and landscape.
- Keep-screen-on option and history.
- Restore ongoing session where appropriate.
- Measure elapsed time with a monotonic clock (e.g. elapsed realtime), not wall-clock timestamps.

## 11. SMS scheduling

- Select contact or enter number; compose message; schedule date/time and recurrence.
- Manual and supported automatic modes.
- Pending/sent/failed/cancelled history with actual outcome.
- Manual mode sends a notification with a clear Send Now action or opens the messaging app with recipient/message prefilled.
- Direct automatic sending requires runtime permissions, applicable Google Play policy compliance and platform support.
- Never claim sent merely because the messaging app opened.

## 12. WhatsApp scheduling

- Recipient/contact or number, message, schedule and recurrence.
- Manual workflow: notification or open WhatsApp with message/recipient prepared; user confirms sending.
- Do not promise arbitrary automatic sending through consumer WhatsApp.
- WhatsApp Business Platform/API may require approved setup, opt-in, templates and policy compliance.
- Record a message as sent only when a supported integration confirms it.

## 13. Device controls and capability handling

- Ring, vibrate, silent/DND, Wi-Fi, Bluetooth, airplane mode, brightness and open-app actions.
- At runtime, check Android version, permission, special access and device support.
- Display one of: Available, Permission required, User action required, Unsupported.
- Use settings/user mediation when direct control is restricted.
- Never bypass Android security boundaries or use hidden APIs.

## 14. Audio synthesizer

- Generate and customize original alarm/timer sound patterns.
- Nature, ambient, focus, sleep and wake sound categories.
- Adjust duration, intensity, fade-in and fade-out.
- Assign generated/custom presets to alarms, timers and Smart Actions.
- Save, rename, preview and delete custom presets.
- Audio playback must manage audio focus, lifecycle, stop behavior and background playback policy.
- Clearly distinguish synthesized tones from genuine recorded rain/ocean/piano audio assets.

## 15. Sleep and meditation

- Sleep meditation music/ambience, guided or unguided sessions.
- Built-in and user-created presets; duration, volume and fade controls.
- Sleep timer and automatic stop/fade-out.
- Evening routine: sleep schedule → wind-down reminder → audio/sleep timer → bedside mode → wake schedule.
- Do not imply generated tones are full recorded music tracks.
- Avoid medical claims.

## 16. AI Voice Briefings

- Optional morning briefing with upcoming alarms and Smart Actions, today's schedule, world clocks/timezone and user-selected topics.
- Weather/calendar details only when the corresponding integration is available and authorized.
- Voice selection, speed and duration.
- Optional scheduled playback.
- Android Text-to-Speech may provide local voice output; cloud AI/backend use must be disclosed and configured.

## 17. Sleep Cycle Calculator

- Wake time → suggested bedtimes/wind-down times.
- Bedtime → suggested wake times.
- Sleep-cycle-based estimates, wind-down reminder, recurring sleep schedule and sleep timer integration.
- Clearly label calculations as estimates, not medical advice or guaranteed sleep predictions.

## 18. Morning Wake-Up Challenges

- Math, memory, pattern, tap/sequence and configurable difficulty.
- Device movement/shake only where supported and appropriate.
- QR/barcode destination or step-based challenge only when supported by permissions/hardware and safety constraints.
- Challenge limits and accessible fallback/emergency dismiss.
- Do not trap users in an alarm or obstruct emergency/accessibility needs.

## 19. Bedside and premium features

- Bedside mode, optional always-on clock with battery-conscious behavior.
- Home-screen widgets and supported lock-screen/alarm surfaces.
- Clock Face Studio, sleep timer, quick actions, backup/restore, smart search and theme engine.
- RSS Kit account registration/login is mandatory for first-run access; do not implement guest bypass without explicit owner approval.
- After authentication, core local functions should continue working offline wherever technically possible.
- Cloud backup and multi-device sync remain separate capabilities and must be reported only when actually configured and verified.

## 20. Account and multi-device cloud sync

- Email/password and Google sign-in may be used as configured primary authentication methods through the approved provider.
- Every new sign-in must complete the mandatory server-verified six-digit email OTP challenge; Google sign-in does not bypass OTP.
- Registration must remain pending until the trusted backend validates its registration-purpose OTP.
- Follow `docs/RSS_KIT_APP_STANDARD.md` for the authoritative OTP, session and recovery requirements.
- User-scoped Firestore documents; strict ownership rules.
- Sync alarms, Smart Actions, timers, world clocks, stopwatch history, clock settings, sleep schedules, wake-up challenges, audio presets, AI briefings and app settings as implemented.
- Device-local AlarmManager schedules are recreated on each device after sync; Firestore is not an alarm execution engine.
- Conflict resolution must be deterministic and documented; deletion tombstones must prevent deleted records from resurrecting.
- Show signed-in/signed-out, sync progress, last sync and actionable errors.
- Sign-out must not erase local data unless user explicitly chooses.
- After the mandatory account/onboarding gates are completed, core app features remain useful offline wherever technically possible.
- Production-connected status requires actual Firebase configuration, provider setup, Firestore rules deployment and end-to-end tests.

## 21. Technical architecture

- Kotlin, Jetpack Compose, MVVM and modular feature separation.
- Room for relational/local structured data where appropriate; DataStore for preferences and small settings.
- AlarmManager for precision alarm/Smart Action delivery; WorkManager only for deferrable work, not exact-time execution.
- Android Keystore-backed cryptography for local encryption keys.
- Explicit permission/capability layer and execution adapters per action type.
- Suggested modules: core-ui/theme, core-time, feature-clock, feature-alarm, feature-automation, feature-timer, feature-stopwatch, feature-worldclock, feature-widgets, feature-ai, feature-audio, feature-sleep, feature-wakeup, account, sync, security, data.
- Unit tests for recurrence/time calculations, serialization, sync merge and execution state transitions; instrumentation tests for permissions, alarms, reboot/time changes and widget behavior.

## 22. Release quality gates

A feature is not complete until:
1. User-facing flow is implemented.
2. Data persists across process restart.
3. Permission/capability failures are handled.
4. Scheduled work behaves correctly across reboot/time/timezone changes where supported.
5. Execution history reflects the real outcome.
6. Unit/instrumentation tests pass.
7. Debug/release build succeeds in CI.
8. APK artifact is available and tested on a real device.
9. Privacy/security review is complete for data-handling features.

Never claim release-ready, production-connected, encrypted or build-verified without evidence.

## 23. Current implementation notes (must be kept current)

As of the requirements refresh:
- Smart Action model/store, scheduler, receiver, execution history and a first UI builder exist.
- Exact-alarm permission result handling has been added to the UI/scheduler.
- Notification steps are the only Smart Action execution type currently implemented in the receiver. Other selected action types must remain explicitly failed/not implemented until real adapters are delivered.
- Repeating schedule next-occurrence calculation has been added for daily, weekdays, weekends, weekly and custom-day rules; it still needs robust verification and handling of scheduler failure when rescheduling.
- Sleep audio currently synthesizes tones; it is not a complete recorded-music library.
- Firebase auth/cloud-sync architecture exists, but Firebase project credentials/configuration are not in the repository and production connection is not verified.
- Sync implementation is partial; do not imply every reserved collection is synchronized.
- Account/login UI and end-to-end cloud sync still require completion/verification.
- Build status must be reported only from an actual CI run or local build evidence.


## 24. Public repository and encrypted-data requirement

- The GitHub repository is intentionally **public** by owner decision. Do not change visibility without explicit approval.
- Public source code and public documentation are readable by anyone. Do not describe the entire source repository as encrypted.
- The required security model is **public source + encrypted sensitive data**:
  - Android local sensitive data encrypted using authenticated encryption and Android Keystore-protected keys.
  - Sensitive cloud-synced fields encrypted client-side before upload.
  - Backups and private exports encrypted before storage or transfer.
  - Confidential configuration and credentials kept outside Git; no secrets in source, history, workflows or build logs.
- Never commit real user data, plaintext backups, signing keys, API keys, OAuth secrets, service-account credentials or private keys.
- Encrypted artifacts, if ever approved for repository storage, remain downloadable ciphertext; their decryption keys must remain outside Git. Do not add them by default.
- Secret scanning and public-history review are required before releases and after any sensitive repository change.
- Current status: repository visibility has been verified as public. Application-level encryption, encrypted cloud sync, secure multi-device key provisioning and encrypted backup/restore are still implementation and test requirements, not completed features.


## 25. Mandatory RSS Kit email OTP for registration and every login — owner-approved override

This section overrides any earlier statement that account registration/login is optional or that a generic email-verification link is sufficient.

- **Registration:** after valid registration details and mandatory Terms/Privacy acceptance, send a real six-digit OTP to the submitted email. The account remains pending/unverified until the trusted backend validates the correct, unexpired OTP.
- **Login:** after primary authentication (email/password or configured Google sign-in), require a fresh email OTP for every new sign-in. Do not create the authenticated app session until server-side OTP validation succeeds. A valid existing session need not be challenged on every app launch; sign-out, expiry or a new sign-in requires a fresh OTP.
- Use the existing approved RSS Kit email delivery integration (Resend if configured there); no Gmail SMTP and no new mail provider. Inspect the real existing provider/backend configuration before implementation.
- OTPs must be generated, securely hashed, stored, validated and atomically consumed on a trusted backend. Never implement authoritative OTP validation only in Android.
- Six-digit code; cryptographically unpredictable; default five-minute expiry; one-time use; bound to user/email, purpose (registration/login) and challenge/session. Codes cannot be reused across purposes or accounts.
- Include resend cooldown, expiry feedback, masked email, input validation and clear invalid/expired/used/network/rate-limit/delivery-failure states.
- Enforce backend rate limits and abuse prevention. Use generic responses to avoid account enumeration. Never log OTP values.
- Never store OTPs in app preferences, local databases, source code, build config or analytics.
- Fail closed if backend or email delivery is unavailable; never mark registration/login successful.
- Google sign-in does not bypass email OTP. Forgot Password must use a separate purpose-bound secure recovery challenge.
- Test valid/invalid/expired/replayed/wrong-user/cross-purpose/rate-limited and delivery-failure cases, plus real end-to-end email and session behavior.
- Firebase email verification links alone do not satisfy this requirement.

**Infrastructure constraint:** inspect existing RSS Kit, RSS Core and RAY services for an approved OTP endpoint first. Reuse it if available. Creating a new server, domain, cloud resource or paid service requires explicit owner approval. Until a trusted backend and real mail delivery are configured and tested, report OTP as not implemented and fail closed.
