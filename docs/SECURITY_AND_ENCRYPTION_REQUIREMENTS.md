# RSS SmartTime — Security, Privacy and Encryption Requirements

**Security classification:** User data and account data are private.  
**Repository visibility:** **Public by owner decision.** Keep the source repository public unless the owner explicitly changes this policy.  
**Source protection model:** Public source code + encrypted sensitive data + no secrets in Git.  
**Security objective:** Protect local user data, cloud-synced data, credentials, backups and release artifacts without weakening Android platform security.

This document is normative. Encryption is not considered implemented merely because this document exists or because HTTPS/Firebase is enabled.

## 1. Mandatory security principles

- Data minimization: collect and sync only what a feature needs.
- Least privilege: request Android permissions only when the user invokes the relevant feature.
- Defense in depth: platform encryption, application-level encryption for sensitive data, authenticated access, secure key storage and safe backups.
- No hard-coded secrets, private keys, OAuth client secrets, service-account JSON, API tokens, passwords, signing keys or production credentials in source control.
- Never log message bodies, recipient details, auth tokens, encryption keys, private schedule notes or other sensitive payloads.
- Never transmit secrets or personal data to unapproved third-party endpoints.
- No new cloud resource, paid provider, external API, account or service without explicit owner approval.
- Explain security limitations accurately; never advertise “end-to-end encrypted” unless the full protocol and key ownership actually meet that definition.

## 2. Public repository + encrypted data model

The GitHub repository is intentionally **public**. This means source code, public documentation, commit messages and tracked non-secret assets are readable by anyone.

**Do not attempt to claim that the whole Git repository is encrypted while simultaneously publishing readable source code.** These are incompatible goals unless the repository contains only ciphertext, in which case the source is not directly usable/readable by the public.

Apply encryption to the confidential material instead:

1. Public source code and general documentation may remain readable.
2. User data, personal schedules, message content, account data, private backups and confidential exports must be protected.
3. Sensitive local app data must use authenticated encryption with keys protected by Android Keystore.
4. Sensitive cloud-synced fields must be encrypted client-side before upload.
5. Backup/export files containing private data must be encrypted before writing or transfer.
6. Credentials, signing materials, private keys and production configuration must never be committed, even in encrypted form, unless a separately approved workflow specifically requires encrypted artifacts and the decryption key is stored outside Git.
7. Never store a master key, decryption password, recovery secret or private key in source code, GitHub Actions workflow YAML, public issues, commit messages or repository secrets exposed to build logs.
8. Do not commit ciphertext dumps of real user data. Use synthetic test fixtures only.
9. Do not add encrypted secret blobs to the repository by default. If a legitimate encrypted configuration artifact is required, document its owner, purpose, format, rotation and external key custody before adding it.
10. Run secret scanning and review tracked files, history, workflows, logs and release artifacts before each public release.

Public repository visibility is not a substitute for application encryption, access control or secret management.

## 3. Data classification

Treat the following as private/sensitive:
- Alarm labels, Smart Action names, action payloads and execution history.
- SMS/WhatsApp recipients, message content and delivery state.
- Sleep routines, wake-up settings and personal schedules.
- Voice briefing preferences and generated/private content.
- User account identifiers, email addresses, device identifiers and sync metadata.
- Custom audio presets and user-created configuration.
- Local backups and cloud backup contents.

Public/non-sensitive:
- Generic app documentation and feature descriptions after privacy review.
- Public release notes that contain no user data, credentials or internal operational details.
- Public source code intentionally published by the owner, provided it contains no secrets, personal data or confidential material.

## 4. Encryption in transit

- Use HTTPS/TLS for all network traffic.
- Firebase SDK traffic must use platform TLS validation; do not disable certificate validation or accept all certificates.
- Do not implement custom trust-all networking.
- If any future custom backend is added, require TLS and authenticated requests.
- Avoid placing tokens, passwords or private data in URLs, query strings or analytics events.

## 5. Local data encryption at rest

- Use Android Keystore to generate and protect non-exportable cryptographic keys.
- Use authenticated encryption (AES-256-GCM where supported by the selected Android crypto provider) for sensitive app-owned files and backup payloads.
- Use a unique random nonce/IV per encryption operation; never reuse a GCM nonce with the same key.
- Store ciphertext, nonce, version and required non-secret metadata; never store raw key material beside ciphertext.
- Use versioned envelopes so algorithms/keys can be rotated and old data migrated safely.
- Protect sensitive preferences, private action payloads, message drafts, execution details and exported backups.
- Do not claim all Room/DataStore data is encrypted until a concrete storage layer/migration is implemented and tested.
- Minimize plaintext lifetime in memory and clear temporary buffers where practical.
- Android full-device encryption is useful defense-in-depth but does not replace application-level encryption for app exports/backups.

## 6. Cloud sync encryption

- Firebase Authentication and Firestore Security Rules must enforce authenticated user ownership.
- Use user-scoped paths such as `users/{uid}/...`; clients may read/write only their own user data.
- For sensitive synced fields, implement client-side encryption before upload. Cloud should receive ciphertext, not plaintext sensitive payloads, where feasible.
- Use a per-user data-encryption key (DEK) protected by a key-encryption key (KEK) held in Android Keystore on each enrolled device, or a carefully designed authenticated key-recovery flow.
- Never upload a raw DEK/KEK or place keys in Firestore documents, Remote Config, source code or logs.
- Multi-device enrollment must securely provision access to the user's data key. A device must not gain decryption capability merely by knowing the Firebase UID.
- If no secure key-recovery/enrollment design is configured, encrypted cloud sync must fail closed or remain disabled; do not silently fall back to plaintext.
- Document metadata exposure (timestamps, collection identifiers, document sizes and device IDs) and minimize it.
- Firebase server-side rules are authorization controls, not field-level encryption.
- Do not call the system end-to-end encrypted until key provisioning, recovery, rotation and all client paths are verified.

## 7. Key lifecycle

- Generate keys using Android Keystore/approved cryptographic APIs and a cryptographically secure random source.
- Keys must be non-exportable where platform-supported.
- Separate encryption keys from authentication tokens and signing keys.
- Support key versioning and planned rotation.
- On logout, revoke local session tokens and remove account-specific cached plaintext according to the user's chosen keep-local/clear-local option; do not delete local data without consent.
- On account deletion, provide a documented process for cloud ciphertext and key material deletion; clarify backup retention behavior.
- If a key is lost, explain whether encrypted data is unrecoverable. Never invent a recovery mechanism.
- Do not derive encryption keys directly from a short password without a vetted password-based key derivation function and parameters.

## 8. Encrypted backup and export

- Encrypt backups before writing or uploading them.
- Use authenticated encryption and include format/version metadata.
- Support user-controlled export and restore; validate integrity before import.
- Do not write plaintext backups to shared storage or temporary files.
- A user-supplied passphrase, if offered, must be processed using a vetted KDF (for example Argon2id where available or PBKDF2-HMAC-SHA-256 with a strong iteration count) and unique salt.
- Clearly warn users that losing a backup passphrase/key may make the backup unrecoverable.
- Backup files must not include Firebase credentials, API keys, signing keys or other app secrets.

## 9. Repository and source-control protection

- Keep the repository public according to the owner's current decision; do not change visibility without explicit approval.
- Publicly readable source must contain no secrets, private user data, customer data, production signing material or confidential operational configuration.
- Never commit `google-services.json` when it contains project-specific configuration that the owner wants kept private, service-account credentials, OAuth secrets, Firebase private keys, signing keystores, passwords or API keys.
- Keep local secret files out of Git using `.gitignore`; use GitHub Actions Secrets for CI-only credentials, and never echo secrets in logs.
- Use a secret scanner and review repository history before public release. If a secret was ever committed, revoke/rotate it; deleting the current file is insufficient.
- Public source code is not encrypted. Encrypt sensitive app data and confidential artifacts separately.
- Encrypted files stored in a public repository remain downloadable ciphertext. Their confidentiality depends entirely on strong encryption and keys kept outside the repository.
- Do not commit real user-data ciphertext or backup samples.
- Do not add a new external secret manager or paid scanning provider without approval; use existing GitHub security capabilities where available.

## 10. Authentication and authorization

- Use Firebase Authentication for supported sign-in providers.
- Never store plaintext passwords. Delegate password handling to Firebase Authentication.
- Enforce Firestore ownership rules on every user document and collection.
- Validate document shape, field types, size and allowed collection names.
- Protect against insecure direct object references by deriving user scope from authenticated UID, not user-supplied UID fields.
- Handle expired/revoked sessions and sign-out correctly.
- Do not embed service-account credentials in the Android app; mobile clients must use Firebase client SDK and restrictive Security Rules.

## 11. Notifications, permissions and privacy

- Notifications should reveal minimal sensitive information on lock screens; allow privacy-conscious notification text.
- Request notification, exact alarm, contacts, SMS, DND and other permissions only at the point of need with a clear explanation.
- Respect Android permission revocation and special-access changes.
- Do not use Accessibility Service, overlays, hidden APIs or device-admin privileges to bypass restrictions.
- SMS/WhatsApp content and recipient data must not be sent to analytics or crash logs.
- Provide clear user controls for account sync, local data, backup and deletion.

## 12. Logging and diagnostics

- Logs may include non-sensitive event IDs, coarse status and error codes.
- Redact phone numbers, message text, emails, tokens, keys, precise user schedules and encrypted payloads.
- Crash reports must not capture secrets or plaintext sensitive state.
- Never print cryptographic key bytes, decrypted documents or auth tokens in debug logs.

## 13. Secure implementation requirements

- Prefer vetted Android/JCA cryptographic primitives; do not invent custom ciphers or protocols.
- Use authenticated encryption, not unauthenticated AES-CBC or XOR obfuscation.
- Verify authentication tags before exposing decrypted plaintext.
- Handle corrupt, tampered, truncated, wrong-key and old-version ciphertext safely.
- Use constant-time comparisons for secret verification where relevant.
- Add unit tests for encrypt/decrypt round trips, tamper detection, wrong key, nonce uniqueness, version migration and key loss.
- Add integration tests for encrypted sync, multi-device key enrollment, sign-out, restore and account deletion.
- Security tests must verify that Firestore stores ciphertext for fields designated client-encrypted.

## 14. Release security checklist

- [ ] Repository is public intentionally and public content/history have been reviewed.
- [ ] Secret scan passes; no credentials or signing material in Git history.
- [ ] TLS verification enabled; no cleartext network exceptions.
- [ ] Keystore-backed local encryption implemented for defined sensitive data.
- [ ] Cloud client-side encryption and multi-device key provisioning implemented before claiming encrypted cloud sync.
- [ ] Firestore Security Rules deployed and tested against cross-user access.
- [ ] Encrypted backup/export/restore tested.
- [ ] Sensitive logs and notifications redacted.
- [ ] Permission prompts are contextual and least-privilege.
- [ ] Key rotation, recovery and account deletion behavior documented.
- [ ] Build, tests and release artifacts verified.

## 15. Current verified state and gaps

- GitHub repository metadata confirms the repository is currently **public**.
- Firebase setup documentation says credentials/configuration are intentionally absent from source control.
- Existing Firestore rules are user-UID scoped, but must be tested after deployment.
- The current app architecture does **not** yet prove that all local data is encrypted at application level.
- The current cloud sync architecture does **not** yet prove client-side encryption or secure multi-device key provisioning.
- Encrypted backup/restore is not yet verified.
- Public source code itself is readable and is not encrypted; this is expected for a public repository.
- Therefore, do not describe RSS SmartTime as fully encrypted or end-to-end encrypted until the checklist above is implemented and tested.
