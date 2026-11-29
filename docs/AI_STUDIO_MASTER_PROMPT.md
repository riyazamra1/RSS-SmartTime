# RSS SmartTime — Google AI Studio Master Handoff

Use this document as the project implementation brief when working on RSS SmartTime.

## Identity
- Product: RSS SmartTime
- Package ID: `com.riyaz.rsssmarttime`
- Developer: Razeen Secure Solution
- Tagline: **Time. Triggers. Intelligence.**
- Platform: Native Android, Kotlin, Jetpack Compose
- Product pillars: **AI Clock + Smart Actions/Automation + Animated Widgets**
- GitHub repository: **Public by owner decision**.

## Mandatory working rules
1. Inspect the existing repository, current branch, files, dependencies, tests and CI before changing anything. Preserve working functionality; do not rebuild from scratch.
2. Treat `docs/PRODUCT_REQUIREMENTS.md` as the full product source of truth and `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md` as mandatory security policy.
3. Update these documents whenever the owner adds or changes a requirement. Keep implementation status accurate.
4. Implement only what can be verified. Never use mock success, fake send status, placeholder execution or simulated encryption.
5. Before modifying a file, read its current contents. Keep changes small, coherent and reviewable.
6. Do not introduce new accounts, domains, cloud resources, paid services, APIs, repositories or third-party dependencies without owner approval and a clear explanation.
7. Keep the repository **public** as currently requested. Do not change its visibility without explicit owner approval.
8. Public source code is readable; do not claim the whole Git repository is encrypted. Protect sensitive data and confidential artifacts using application-level encryption and secure key custody.
9. Never commit credentials, `google-services.json` if treated as private configuration, service-account keys, OAuth secrets, API keys, signing keystores, passwords, real user data or private backups.
10. Do not claim a build passed unless the actual CI/local build result is available. Do not claim a feature is complete until tested on a real Android device where relevant.
11. Preserve offline-first local functionality. Account login and cloud sync are optional.
12. Respect Android platform permissions, exact-alarm restrictions, notification policy, Play policy and user confirmation requirements. Never use hidden APIs or bypass security restrictions.
13. When a capability is unavailable, show a clear unsupported/permission-required/user-action-required result.

## Required feature scope
Deliver the complete feature set in `docs/PRODUCT_REQUIREMENTS.md`: AI Clock; Smart Actions; clock faces/customization; world clock; animated widgets; alarms; timers; stopwatch; SMS and WhatsApp scheduling; device controls; audio synthesizer; sleep/meditation; AI voice briefings; sleep-cycle calculator; morning wake-up challenges; bedside/premium features; optional account/cloud sync.

## Encryption and privacy requirements
- Follow `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md`.
- Use Android Keystore-protected keys and authenticated encryption for sensitive local data.
- Use TLS for network traffic.
- Enforce Firebase user ownership with Firestore Security Rules.
- Encrypt sensitive cloud-synced fields client-side before upload. Never upload raw encryption keys.
- Design secure multi-device key provisioning/recovery before enabling encrypted sync.
- Encrypt backups before export/upload; validate integrity on restore.
- Do not claim end-to-end encryption until key lifecycle and every data path are verified.
- Redact sensitive information from logs, notifications and analytics.
- Keep the public repository free of secrets and private user data.
- Keep encryption keys outside Git. Do not commit actual encrypted user backups/ciphertext dumps.

## Public repository and encryption clarification
Public source code is not encrypted and remains readable by anyone. Do not attempt to encrypt the source repository while also claiming its source is publicly readable. The requirement is: public source + protected/encrypted sensitive app data, cloud payloads, backups and confidential artifacts. Any encrypted artifact placed in a public repository is downloadable ciphertext; its keys must remain outside Git, and it must not contain real user data unless explicitly approved.

## Architecture expectations
- Kotlin, Jetpack Compose, MVVM and modular feature separation.
- Room/DataStore according to data shape.
- AlarmManager for exact-time work; WorkManager only for deferrable work.
- Capability/permission resolver and independent execution adapters for each Smart Action type.
- Robust, versioned serialization and sync conflict/deletion handling.
- Tests for scheduling, recurrence, persistence, encryption, tamper detection, sync and permission failures.

## Smart Action reliability rules
- No always-on upcoming-action notification.
- Default reminders at T−60 and T−10 minutes; user-configurable.
- Target action executes at the selected time.
- Record per-step Scheduled/Running/Completed/Failed state and real error reason.
- Recurring schedules must compute the next valid occurrence only after the current run and schedule it successfully.
- If exact-alarm permission is missing or scheduling fails, never show “Scheduled”.
- Validate target time and recurrence days; custom recurrence must contain at least one weekday.
- Keep local execution on each device; cloud sync only distributes configuration.

## Delivery process
For every work unit:
1. Inspect current implementation and requirements.
2. Identify the exact gap and affected files.
3. Implement without regressing existing features.
4. Add/update tests.
5. Run formatting, unit tests and Android build.
6. Verify the actual CI run/artifact.
7. Update implementation status in the docs.
8. Report changed files, commit/PR, test/build evidence and remaining gaps.

## Current known gaps to check before coding
- Smart Action receiver currently executes Notification steps only; other action types need real adapters.
- Recurring next-occurrence scheduling needs robust tests and explicit handling when next scheduling fails.
- Custom-day UI validation must ensure at least one day is selected.
- Firebase auth/cloud sync code exists but is not production-connected until project configuration and end-to-end tests are complete.
- Sync coverage is partial; reserved collections are not automatically proof of implemented sync.
- Account/login UI needs to be present and tested if optional cloud sync is offered.
- Client-side encryption, key provisioning, encrypted backup and key rotation are not verified yet.
- Current sleep audio synthesizes tones; do not call it a full recorded-music library.
- Verify the current build and CI state before reporting.

**Do not delete or weaken requirements to make a build pass.** If a requirement conflicts with Android platform limits, document the exact limitation and propose a compliant user-mediated alternative.
