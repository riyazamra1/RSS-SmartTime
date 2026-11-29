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
2. Treat `docs/PRODUCT_REQUIREMENTS.md` as the feature source of truth, `docs/RSS_KIT_APP_STANDARD.md` as the mandatory app-shell/onboarding/navigation/authentication standard, and `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md` as mandatory security policy.
3. The RSS Kit standard explicitly overrides conflicting earlier SmartTime UI/authentication statements. In particular, the slide-out navigation drawer is mandatory, and first-run splash → login/registration → Welcome → timed feature tour → main app is required.
4. Update the relevant requirements documents whenever the owner adds or changes a requirement. Keep implementation status accurate.
5. Implement only what can be verified. Never use mock success, fake send status, fake login, fake verification, fake password-reset success, placeholder execution or simulated encryption.
6. Before modifying a file, read its current contents. Keep changes small, coherent and reviewable.
7. Do not introduce new accounts, domains, cloud resources, paid services, APIs, repositories or third-party dependencies without owner approval and a clear explanation. Use existing approved RSS Kit/auth/email infrastructure after inspecting its actual contracts and configuration.
8. Keep the repository **public** as currently requested. Do not change its visibility without explicit owner approval.
9. Public source code is readable; do not claim the whole Git repository is encrypted. Protect sensitive data and confidential artifacts using application-level encryption and secure key custody.
10. Never commit credentials, `google-services.json` if treated as private configuration, service-account keys, OAuth secrets, API keys, signing keystores, passwords, real user data or private backups.
11. Account registration/login is part of the required RSS Kit first-run flow. Do not silently add guest bypass. Once authenticated, preserve local feature resilience during temporary network loss; do not equate login with cloud sync.
12. Respect Android platform permissions, exact-alarm restrictions, notification policy, Play policy and user confirmation requirements. Never use hidden APIs or bypass security restrictions.
13. When a capability is unavailable, show a clear unsupported/permission-required/user-action-required state rather than fake success.

## Required RSS Kit app shell
Implement and test all requirements in `docs/RSS_KIT_APP_STANDARD.md`:
- Correctly branded native splash screen with app-specific SmartTime logo.
- Separate Login and Create Account screens; mandatory real six-digit email OTP for registration and every new login (including Google sign-in), configured Google sign-in, Forgot Password and real provider-backed status handling.
- Mandatory Terms and Privacy acceptance during registration.
- Welcome screen and full-screen animated feature-introduction flow.
- Feature-flow automatic advance every **5 seconds** by default, visible progress, manual Next/Previous/Skip/Get Started, swipe navigation, timer pause/resume and persisted completion.
- Mandatory slide-out navigation drawer with working destinations for Home/AI Clock, Alarms, Smart Actions, Timers, Stopwatch, World Clock, Widgets/Clock Studio, Sleep & Audio and Settings.
- Functional Settings, Account, Appearance, Notifications, Security, Backup & Restore, Cloud Sync, About, Contact, Privacy Policy and Terms pages; do not expose fake or unimplemented actions as functional.
- Light, Dark and System themes, accessibility, responsive layouts and reduced-motion support.
- RSS SmartTime app logo on app surfaces; official RSS company logo unchanged and only in designated company-branding areas.
- Keep RSS Core/RAY integration compatible, but do not claim connectivity or add infrastructure without approval.

### Mandatory real email OTP — registration AND every login

**Owner clarification (mandatory):** RSS SmartTime must implement real, server-verified email one-time passcode (OTP) for both account registration and login. This is not optional and must not be replaced by a verification link, a local-only code, a fake loading screen or a success message.

- **Registration:** after the user submits valid registration details and accepts the current Terms and Privacy Policy, create a pending/unverified registration and send a six-digit OTP to the submitted email address. Activate/verify the account only after the correct, unexpired code is validated by the trusted server.
- **Login:** after valid primary credentials are accepted (email/password, or Google sign-in if enabled), require a fresh email OTP challenge for every new sign-in. Do not complete the login or establish the app's authenticated session until the server confirms the OTP. A still-valid existing session does not need to re-prompt on every app launch; signing out, session expiry or a new sign-in requires a new OTP.
- OTP delivery must use the already approved RSS Kit email-delivery integration (Resend if that is the configured RSS Kit provider). Do not use Gmail SMTP or introduce another provider. Inspect the existing integration and sender configuration before implementation; never invent credentials or sender addresses.
- OTP generation, storage, validation and consumption must happen on a trusted backend, never solely in Android client code. Store only a secure hash of each OTP server-side; compare safely and consume it atomically after one successful validation.
- OTP must be cryptographically unpredictable, single-use, short-lived (default expiry: 5 minutes), and bound to the exact user, email address, purpose (registration or login), and challenge/session. A registration code must not authorize login, and a login code must not verify a new email address.
- Provide Resend Code with a cooldown, expiry countdown, masked destination email, edit-email/back navigation where safe, and clear invalid/expired/used-code/network/rate-limit states.
- Enforce server-side limits for sends and guesses by account, email, IP/device signals and time window; add abuse controls and generic responses that do not reveal whether an account exists. Never log OTP values or include them in analytics/crash reports.
- Do not store OTPs in SharedPreferences, DataStore, Room, source code, build config or client logs. Do not send OTPs through push notifications or expose them in deep links.
- If the trusted OTP backend or email provider is unavailable, fail closed: show a retryable error and do not mark the account verified or the login successful.
- Google sign-in is an identity/primary-authentication option, not a bypass for the mandatory email OTP challenge.
- Forgot Password must use the approved secure account-recovery flow. Do not reuse a registration/login OTP for password reset unless the backend explicitly issues a separate purpose-bound reset challenge.
- Automated tests must cover valid, invalid, expired, replayed, cross-purpose, wrong-user, rate-limited and delivery-failure cases. Verify actual email delivery and end-to-end account/session behavior before claiming completion.

**Backend dependency:** Real email OTP requires a trusted server endpoint/service and secure email delivery. Before implementation, inspect existing RSS Kit / RSS Core / RAY services and reuse an approved existing endpoint if available. Do not create a new server, domain, cloud resource or paid service without the owner's explicit approval. Firebase email-verification links alone do not satisfy this six-digit OTP requirement.

## Required feature scope
Deliver the complete feature set in `docs/PRODUCT_REQUIREMENTS.md`: AI Clock; Smart Actions; clock faces/customization; world clock; animated widgets; alarms; timers; stopwatch; SMS and WhatsApp scheduling; device controls; audio synthesizer; sleep/meditation; AI voice briefings; sleep-cycle calculator; morning wake-up challenges; bedside/premium features; and account/cloud sync as defined by the RSS Kit standard.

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
- Tests for scheduling, recurrence, persistence, encryption, tamper detection, sync, authentication/onboarding and permission failures.

## Smart Action reliability rules
- No always-on upcoming-action notification.
- Default reminders at T−60 and T−10 minutes; user-configurable.
- Target action executes at the selected time.
- Record per-step Scheduled/Running/Completed/Failed state and real error reason.
- Recurring schedules must compute the next valid occurrence only after the current run and schedule it successfully.
- If exact-alarm permission is missing or scheduling fails, never show “Scheduled”.
- Validate target time and recurrence days; custom recurrence must contain at least one weekday.
- Keep local execution on each device; cloud sync only distributes configuration.

## Handover authority and known CI repair

- Start with the root `REQUIREMENTS.md`; it is the concise owner-approved handover index and links the full specifications.
- Read all linked documents before implementation. The RSS Kit app standard overrides older conflicting optional-login/guest-access statements in the feature specification.
- The mandatory account flow and server-verified six-digit OTP for registration and every new login are hard requirements. Do not implement guest bypass, verification-link-only flows or client-only OTP.
- The product specification has been aligned so offline resilience applies after authentication; it no longer makes account registration optional.
- The Android CI failure in workflow run #88 was diagnosed from the actual job log: `:app:compileDebugKotlin` failed because `compileDebugJavaWithJavac` targeted JVM 1.8 while Kotlin targeted JVM 17.
- The Gradle Android module has now been configured with Java source/target compatibility 17 and Kotlin `jvmTarget = "17"`. This is a source-level repair, not yet proof of a successful build. Run the Android CI workflow on the updated commit and verify the APK artifact.
- Do not assume the app shell, OTP backend, feature tour, drawer, cloud sync or encryption is implemented merely because the requirements are documented.

## Delivery process
For every work unit:
1. Inspect the current implementation, RSS Kit integration contracts, requirements, tests and CI.
2. Identify the exact gap and affected files.
3. Implement without regressing existing features.
4. Add/update unit, integration and UI tests.
5. Run formatting, unit tests and Android build.
6. Verify the actual CI run/artifact and relevant real-device flows.
7. Update implementation status in the docs.
8. Report changed files, commit/PR, test/build evidence and remaining gaps.

## Current known gaps to check before coding
- Smart Action receiver currently executes Notification steps only; other action types need real adapters.
- Recurring next-occurrence scheduling needs robust tests and explicit handling when next scheduling fails.
- Custom-day UI validation must ensure at least one day is selected.
- Firebase auth/cloud sync code exists but is not production-connected until project configuration and end-to-end tests are complete.
- Sync coverage is partial; reserved collections are not automatically proof of implemented sync.
- Inspect current UI before coding: splash, login/registration, Forgot Password, mandatory Terms acceptance, Welcome, animated timed feature tour, drawer and shared settings pages are requirements, not presumed implemented.
- Client-side encryption, key provisioning, encrypted backup and key rotation are not verified yet.
- Current sleep audio synthesizes tones; do not call it a full recorded-music library.
- Verify the current build and CI state before reporting.

**Do not delete or weaken requirements to make a build pass.** If a requirement conflicts with Android platform limits, document the exact limitation and propose a compliant user-mediated alternative.
