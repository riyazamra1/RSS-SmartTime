# RSS SmartTime — Owner Requirements and AI Handover Index

**Product:** RSS SmartTime  
**Package:** `com.riyaz.rsssmarttime`  
**Developer:** Razeen Secure Solution  
**Tagline:** Time. Triggers. Intelligence.  
**Platform:** Native Android — Kotlin + Jetpack Compose  
**Repository:** `riyazamra1/RSS-SmartTime` (public by owner decision)

This file is the agent's required starting point. It is a concise binding index, not a replacement for the detailed specifications linked below. Read every linked specification before implementation.

## 1. Authoritative project documents and precedence

Read in this order:

1. `AGENTS.md` — mandatory agent operating contract and completion gate.
2. This file — owner-approved top-level requirements and conflict rules.
3. `docs/RSS_KIT_APP_STANDARD.md` — mandatory app shell, first-run flow, authentication, OTP, feature tour, drawer and standard pages.
4. `docs/PRODUCT_REQUIREMENTS.md` — complete product feature scope and technical requirements.
5. `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md` — mandatory security, encryption, privacy and public-repository policy.
6. `docs/AI_STUDIO_MASTER_PROMPT.md` — Google AI Studio implementation handover and delivery procedure.
7. `FIREBASE_SETUP.md` — Firebase setup boundaries and configuration guidance.

**Conflict rule:** the latest explicit owner-approved requirements and `docs/RSS_KIT_APP_STANDARD.md` override older contradictory SmartTime statements. The mandatory RSS Kit account flow and OTP rules override any older statement that login is optional, guest access is allowed, or email verification links are sufficient. Product-specific features remain required unless explicitly superseded.

## 2. Mandatory first-run and authentication flow

Required order:

1. Native Android splash screen with correctly proportioned RSS SmartTime app logo.
2. Login / Create Account entry.
3. Registration with mandatory Terms and Privacy acceptance, initially unchecked.
4. Real six-digit email OTP verification for registration.
5. Welcome screen.
6. Full-screen animated feature tour, automatically advancing every **5 seconds** by default.
7. Main app after successful authentication and tour completion or explicit skip.

Returning users with a valid authenticated session must not repeat registration or the feature tour unnecessarily.

### Mandatory OTP — registration AND every new login

- A real six-digit OTP is required for registration and every new sign-in.
- For registration, keep the account pending/unverified until a trusted backend validates the registration-purpose OTP.
- For login, complete primary authentication first, then require a fresh OTP before establishing the app's authenticated session.
- This applies after email/password and after Google sign-in. Google is not an OTP bypass.
- A still-valid existing session does not need a new OTP on every app launch. Sign-out, session expiry or a new sign-in requires a fresh challenge.
- OTP generation, secure hashing, storage, expiry, rate limiting, validation and atomic single-use consumption must happen on a trusted backend, never solely in Android.
- Default OTP expiry is five minutes. Bind every challenge to user, email, purpose and session/challenge. Registration, login and password-recovery challenges must be purpose-separated.
- Use only the existing approved RSS Kit authentication and email-delivery integration (Resend only if that is the configured approved provider). No Gmail SMTP and no new provider.
- Never invent sender addresses, endpoints, secrets or credentials. Never commit secrets.
- Fail closed when the trusted backend or mail delivery is unavailable. No fake email, local-only OTP, fake success or verification-link substitute.
- Forgot Password must use the approved secure recovery flow and a separate purpose-bound challenge.
- Test invalid, expired, replayed, wrong-user, cross-purpose, rate-limited and delivery-failure cases, plus actual email delivery and session gating.
- Inspect existing RSS Kit, RSS Core and RAY services first. Reuse an approved existing endpoint if available. Creating new infrastructure requires explicit owner approval.

See the full mandatory rules and acceptance criteria in `docs/RSS_KIT_APP_STANDARD.md` and Section 25 of `docs/PRODUCT_REQUIREMENTS.md`.

## 3. Mandatory app shell and navigation

- Splash, Login, Create Account, Forgot Password, Welcome and timed animated feature tour.
- Feature tour covers AI Clock, Smart Actions, animated clock faces/widgets, alarms/timers/stopwatch/world clock, and sleep/audio/wake-up tools.
- Five-second default auto-advance; progress indicator; Next, Previous, Skip, Get Started; swipe; pause when backgrounded or user interaction requires it; persist completion; allow replay.
- Mandatory slide-out navigation drawer with Home/AI Clock, Alarms, Smart Actions, Timers, Stopwatch, World Clock, Widgets/Clock Studio, Sleep & Audio and Settings.
- Functional standard pages: Account, Appearance, Notifications, Security, Backup & Restore, Cloud Sync, About, Contact, Privacy Policy and Terms. Premium only when a real premium flow exists.
- No dead links, fake functionality or unlabelled placeholders. Mark incomplete capabilities as planned/disabled.
- Light, Dark and System themes; accessibility, responsive layouts and reduced-motion support.
- Use the SmartTime app-specific logo on app surfaces. Preserve the official RSS company logo unchanged in designated company-branding areas.

## 4. Core product scope

Implement and verify the complete detailed scope in `docs/PRODUCT_REQUIREMENTS.md`, including:

- AI Clock and natural-language time intelligence.
- Smart Actions with WHEN / REPEAT / DO THIS, multi-step execution and real execution history.
- Alarms, timers, stopwatch and world clock.
- Custom clock faces, Clock Studio and animated widgets.
- SMS/WhatsApp scheduling within Android and provider policy limits.
- Device controls through supported permissions and user-mediated flows.
- Audio synthesizer, sleep/meditation, AI voice briefings, sleep-cycle estimates and morning wake-up challenges.
- Account, cloud sync and multi-device sync only to the extent actually implemented and configured.

No unsupported capability may be reported as successful. Preserve existing working functionality.

## 5. Account, offline and sync rules

- The RSS Kit account and onboarding gates are mandatory; do not add guest bypass without explicit owner approval.
- After authentication, core local features must remain resilient during temporary network loss wherever technically possible.
- Authentication, local feature availability and cloud synchronization are separate states.
- Signing in does not prove cloud sync succeeded.
- Device-local alarms and scheduled actions must execute locally where supported; cloud storage is not an execution engine.
- Do not claim RSS Core/RAY is connected unless the real integration is configured and tested.

## 6. Security and repository policy

- Keep this repository public as currently directed. Do not change visibility without approval.
- Public source code is readable and is not encrypted. The required model is **public source + encrypted sensitive application data**.
- Protect sensitive local data with authenticated encryption and Android Keystore-backed keys.
- Encrypt sensitive cloud payloads client-side before upload; design secure multi-device key provisioning and recovery.
- Encrypt private backups/exports before storage or transfer.
- Never commit credentials, API keys, OAuth secrets, service-account keys, signing keys/keystores, passwords, real user data or plaintext backups.
- Do not claim full or end-to-end encryption until implementation, key lifecycle and tests verify it.
- Follow `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md`.

## 7. Infrastructure and cost boundary

- Prefer existing approved RSS infrastructure and $0/free options.
- Inspect RSS Kit, RSS Core and RAY contracts and available resources before integration.
- No new accounts, domains, servers, APIs, paid services, repositories, cloud resources or third-party infrastructure without explicit owner approval and a clear explanation of necessity.
- Do not invent integrations or credentials.

## 8. Existing implementation and verification status

Requirements are not proof of implementation. The existing repository contains an early Android implementation with Smart Action scheduling/storage/history and a synthesized-tone sleep audio engine. The current source and each feature must be inspected before coding.

Known limitations recorded in the detailed product/security documents include incomplete Smart Action execution adapters, incomplete authentication/onboarding UI, partial Firebase/cloud sync, unverified production configuration, unverified application-level encryption and encrypted backup/restore, and incomplete feature coverage.

**Build failure known at handover:** GitHub Actions run #88 (commit `701e394c1f7b304bcf63b7c1d4c6cb2b8fedd520`) failed at `:app:compileDebugKotlin` because Java compilation targeted JVM 1.8 while Kotlin compilation targeted JVM 17. Set Java and Kotlin compilation targets consistently to JVM 17, then run CI and inspect the resulting build evidence. Do not suppress target validation.

## 9. Required AI agent workflow

1. Read all authoritative documents above.
2. Inspect current branch, full source tree, tests, Gradle configuration, Firebase setup, integration contracts and latest CI logs.
3. Produce an implementation audit with Implemented / Partial / Missing / Blocked statuses.
4. Resolve requirement conflicts and build failures before broad feature work.
5. Implement small, reviewable changes without replacing the project.
6. Add or update tests for each behavior.
7. Run formatting, unit tests and Android build; fix failures.
8. Inspect the final diff and ensure no unrelated changes or secrets.
9. Update documentation and status based on actual evidence.
10. Commit only verified changes with descriptive messages.

A task is complete only when implementation exists, relevant tests/build pass and the final diff is reviewed. If something cannot be verified, state exactly what is missing. Never invent build, test, deployment, feature-completion or percentage claims.
