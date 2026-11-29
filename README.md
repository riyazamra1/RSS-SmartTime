# RSS SmartTime

**Time. Triggers. Intelligence.**

RSS SmartTime is a native Android AI time assistant by **Razeen Secure Solution**. Its primary pillars are AI Clock, Smart Actions/Automation and Animated Widgets.

- **Package ID:** `com.riyaz.rsssmarttime`
- **Platform:** Android
- **Technology:** Kotlin, Jetpack Compose
- **Repository visibility:** Public
- **Source policy:** Public source code; private data, credentials and sensitive payloads must remain protected and encrypted where required.

## Project source of truth

- [Complete Product Requirements](docs/PRODUCT_REQUIREMENTS.md)
- [RSS Kit App Standard — onboarding, authentication, drawer and shared pages](docs/RSS_KIT_APP_STANDARD.md)
- [Security, Privacy & Encryption Requirements](docs/SECURITY_AND_ENCRYPTION_REQUIREMENTS.md)
- [Google AI Studio Master Handoff](docs/AI_STUDIO_MASTER_PROMPT.md)
- [Firebase Account and Cloud Sync Setup](FIREBASE_SETUP.md)

## Required RSS Kit experience

The app must follow the shared RSS Kit first-run experience: splash → login/registration → Welcome → animated feature tour (five-second automatic slide timer with manual controls) → main app. A slide-out navigation drawer is mandatory. Registration includes required Terms/Privacy acceptance and real account verification. See the complete standard document for behavior and acceptance criteria.

## Public repository and encryption policy

This repository is intentionally public. Public source code and documentation are readable by anyone; encrypting the Git repository as a whole is not compatible with making its source publicly readable.

The project must instead protect confidential material:
- Never commit API keys, passwords, OAuth secrets, Firebase service-account credentials, `google-services.json` when it contains project-specific sensitive configuration, signing keystores, private keys, customer data or user records.
- Encrypt sensitive app data locally and sensitive cloud-synced payloads client-side.
- Encrypt backups and confidential exported configuration before storage or transfer.
- Keep decryption keys outside the public repository, protected by Android Keystore or an approved secure key-management flow.
- Do not commit encrypted secret blobs unless there is a documented need, owner approval, and a secure external key-distribution design.
- Public code must not include hidden backdoors, embedded master keys or secret recovery shortcuts.

## Development rules

Inspect the current implementation before editing. Preserve working features. Never claim functionality, encryption, production connectivity, CI success or release readiness without implementation and test evidence. Respect Android permissions and platform restrictions.

## Current status

Requirements are documented comprehensively. This does not mean every feature is implemented. The RSS Kit app shell and onboarding requirements are documented; implementation and verification remain separate tasks. Application-level encryption and encrypted cloud sync also remain implementation and verification tasks.
