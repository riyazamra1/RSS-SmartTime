# RSS SmartTime — RSS Kit App Standard

**Status:** Owner-approved product requirement  
**Applies to:** App shell, first-run experience, navigation, account screens, onboarding, shared settings and standard information pages  
**Precedence:** This document updates and overrides any conflicting earlier SmartTime-specific UI/authentication statements in `docs/PRODUCT_REQUIREMENTS.md`. The feature-specific product requirements remain in force unless explicitly superseded here.

## 1. RSS Kit compliance

RSS SmartTime must follow the shared RSS Kit application standard. This is a product requirement, not an optional design suggestion. Reuse existing RSS Kit components, conventions and integration points where available. Inspect the actual RSS Kit implementation/specification before integrating; do not invent APIs, duplicate shared systems, or add new external resources without owner approval.

## 2. Required first-run and account flow

Implement the following ordered experience:

1. **Native splash screen** — show the RSS SmartTime app identity and correctly proportioned app logo. Keep the splash fast, accessible and compliant with Android's splash-screen behavior.
2. **Login / registration entry** — provide distinct, polished Login and Create Account screens, plus navigation between them.
3. **Account registration** — support the configured RSS-approved authentication methods: email registration and Google sign-in where configured. Email registration must include verification and a clear pending/success/failure state. Never display a successful account state until the authentication provider confirms it.
4. **Required Terms acceptance** — registration must include a mandatory, initially unchecked Terms and Privacy acceptance checkbox and accessible links to the current documents. Block account creation until accepted. Record the applicable terms/privacy policy version and acceptance timestamp where supported.
5. **Welcome screen** — introduce RSS SmartTime and explain the next onboarding step.
6. **Animated App Features Flow** — present a full-screen, swipeable feature introduction before entering the main app for a new user.
7. **Main app** — after the required account/onboarding gates are completed, open the SmartTime home screen. Returning authenticated users should not be forced through the full onboarding again.

### Authentication requirements

- Login: email/password and Google sign-in when configured, followed by a fresh mandatory email OTP challenge for every new sign-in.
- Registration: email/password and Google sign-in when configured, followed by a mandatory six-digit email OTP challenge to verify the email address before account activation.
- The detailed **Mandatory real email OTP** rules below are authoritative; Firebase verification links alone are not sufficient.
- Include loading, validation, duplicate-account, invalid-credential, network, verification-pending, retry and success states.
- Include Forgot Password and password reset confirmation.
- Passwords must be handled by the authentication provider; never store plaintext passwords locally or in Firestore.
- Do not add Gmail SMTP, a new mail provider, or a new auth provider. Use the already approved RSS authentication/email configuration; if it is not configured, show a clear setup/error state rather than faking delivery.
- Keep authentication secrets out of the public repository.
- Preserve a safe session and provide sign-out/account state in settings.
- Do not silently bypass registration or Terms acceptance. Any guest/offline entry mode requires explicit owner approval before implementation.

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

## 3. Animated feature-flow page and automatic timer

The feature introduction must be a real onboarding screen, not a static screenshot or a collection of unrelated dialogs.

- Full-screen, polished, animated presentation with clear feature title, concise description and visual demonstration.
- Cover at least these chapters:
  1. AI Clock and natural-language time assistance.
  2. Smart Actions and time-based automation.
  3. Animated clock faces and widgets.
  4. Alarms, timers, stopwatch and world clock.
  5. Sleep, meditation, audio and wake-up tools.
- Include a visible progress/story indicator and current slide count.
- Automatically advance each chapter after **5 seconds** by default.
- Provide Next, Previous, Skip and Get Started controls.
- Support touch swipe navigation; use accessible controls and screen-reader labels.
- Pause the automatic timer while the user is interacting with the page or the app is not in the foreground; resume safely without skipping a chapter.
- Reset the per-slide timer when the user manually changes slides.
- Persist onboarding completion so it is not replayed on every launch. Provide a way to replay the feature tour from Settings/About.
- Respect reduced-motion/accessibility preferences and avoid battery-intensive continuous animation.
- Do not start the main app before the user completes or explicitly skips the tour.

## 4. Main app navigation — mandatory slide-out menu

A slide-out navigation drawer is required. This supersedes the previous SmartTime-specific no-drawer instruction.

The drawer must:
- Open from the app's primary navigation affordance and support standard Android back/close behavior.
- Show SmartTime app identity, app logo, account/profile state and relevant account actions.
- Provide clear destinations for Home/AI Clock, Alarms, Smart Actions, Timers, Stopwatch, World Clock, Widgets/Clock Studio, Sleep & Audio, and Settings.
- Include About, Contact, Privacy Policy and Terms of Service in suitable lower sections or linked settings pages.
- Highlight the current destination and close after navigation.
- Respect edge-to-edge insets, gesture navigation, accessibility, responsive layouts and light/dark/system themes.
- Avoid duplicate destinations, dead links and placeholder screens. If a destination is not implemented, label it honestly as planned/disabled rather than presenting fake functionality.

## 5. Shared RSS Kit visual and interaction conventions

- Premium, lightweight, professional UI; light theme is the default direction, with Light, Dark and System choices.
- Use the official RSS company logo unchanged in designated company-branding areas only. Do not stretch, crop, recolor, redraw or distort it.
- Use the RSS SmartTime app-specific logo on app surfaces. Do not replace it with the company logo.
- Keep original approved brand assets unchanged.
- Consistent typography, spacing, cards, buttons, form validation, empty states, loading states, error states and confirmation patterns.
- Colorful, coherent icons; accessible contrast; touch targets; responsive layouts; TalkBack labels.
- Subtle purposeful motion; animations must stop/reduce when not visible and honor reduced-motion preferences.
- Provide clear Light / Dark / System theme behavior across splash-adjacent app screens, onboarding, drawer and all features.
- Keep company branding in the designated footer/about/contact surfaces, not as a substitute for the app logo.

## 6. Required standard pages and settings

Provide functional pages/sections for:
- Settings: Appearance, Account, Notifications, Security, Backup & Restore, Cloud Sync, Premium (only when a real premium flow exists), About, Privacy Policy, Terms of Service and Contact.
- About: app name, version/build, developer Razeen Secure Solution, tagline **“Time. Triggers. Intelligence.”**, app information and company branding.
- Contact: approved support/contact channels only; never invent email addresses or phone numbers.
- Privacy Policy: clear data collection, account, permissions, local storage, sync, encryption, retention and deletion disclosures.
- Terms of Service: current applicable terms and version.
- Account: sign-in state, verified email status where applicable, sync status, sign-out and supported account actions.
- Security: privacy controls and honest encryption status; do not label the app fully encrypted until verified.
- Backup & Restore and Cloud Sync: show only capabilities that are actually implemented and configured.

## 7. RSS Core / RAY integration boundary

- Keep RSS SmartTime compatible with the wider RSS Kit ecosystem and future RSS Core/RAY integration.
- Inspect existing RSS Core/RAY contracts and available resources before integrating.
- Do not add a new server, domain, API, account, paid service, cloud resource or repository without explicit owner approval.
- Core app screens must not pretend that RSS Core/RAY is connected when it is not.
- Do not block local app functionality on an unavailable RSS Core/RAY service unless the owner explicitly approves that dependency.

## 8. Offline, account and security behavior

- The required account flow is part of the RSS Kit first-run experience. Do not silently replace it with guest access.
- Once authenticated, core time features should remain resilient during temporary network loss, using locally stored data and Android scheduling where supported.
- Clearly distinguish account authentication, local feature availability and cloud sync status.
- Never equate a signed-in session with successful cloud synchronization.
- Apply `docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md`; public source remains readable while private data and secrets are protected.
- No mock login, fake verification email, fake reset success, fake sync, fake account state or placeholder success.

## 9. Acceptance criteria

The RSS Kit app shell is accepted only when:
- Splash screen displays the correct app logo and branding proportions.
- Login and registration screens are reachable and fully validated.
- Terms/Privacy acceptance is mandatory during registration.
- Real six-digit email OTP verifies registration and is required for every new login (including after Google sign-in); OTP is server-validated, purpose-bound, expiring, single-use and rate-limited.
- Actual OTP email delivery, invalid/expired/replay/rate-limit behavior and session gating pass end-to-end tests; unavailable configuration is reported honestly.
- Forgot Password works end-to-end.
- First-run Welcome and animated feature flow are shown in the correct order.
- Feature flow auto-advances every five seconds, supports manual controls/swipes, pauses appropriately and persists completion.
- Mandatory slide-out drawer works and all implemented destinations navigate correctly.
- Settings, About, Contact, Privacy and Terms pages are present and their content/actions are real.
- Light, Dark and System themes apply consistently.
- Accessibility, responsive behavior, reduced motion and process recreation are tested.
- Existing SmartTime feature functionality is preserved.
- CI build and relevant automated/device tests pass before any completion claim.

## 10. Implementation status

This document records requirements only. It does not prove the splash, authentication, onboarding, timer, drawer, shared pages or RSS Kit integration are implemented. Inspect the current app and report each item as Not started, Partial, Implemented or Verified with evidence.
