# RSS SmartTime — Account + Cloud Sync setup

RSS SmartTime now contains the application architecture for:

- Google account sign-in through Android Credential Manager + Firebase Authentication.
- Email/password account creation and sign-in through Firebase Authentication.
- Per-user Cloud Firestore storage.
- Device identity and two-way Smart Action synchronization.
- A collection map reserved for alarms, timers, world clocks, sleep schedules, wake-up challenges, audio presets, AI briefings and app settings.
- Local Android scheduling remains device-local. Cloud data is configuration/state; each phone schedules its own AlarmManager work after synchronization.

## Firebase project setup

1. Create a Firebase project and register Android package `com.riyaz.rsssmarttime`.
2. Add the Firebase Android configuration file as `app/google-services.json`.
3. Enable Authentication providers: Email/Password and Google.
4. Add the SHA-1 fingerprint for the Android signing certificate used by the app.
5. Create/enable Cloud Firestore.
6. Deploy the included `firestore.rules`.
7. Copy the Firebase OAuth Web client ID into `app/src/main/res/values/strings.xml` as `google_web_client_id`.

The repository deliberately does not contain `google-services.json` or OAuth credentials.

## Data model

Each account owns `users/{uid}/smartActions/{actionId}` and the architecture reserves:

- `alarms`
- `timers`
- `worldClocks`
- `stopwatchHistory`
- `clockSettings`
- `sleepSchedules`
- `wakeupChallenges`
- `audioPresets`
- `aiBriefings`
- `appSettings`

Each synced document carries an update timestamp, originating device ID and deletion marker.

## Multi-device behavior

Phone A signs in -> local data is synchronized to the user's Firestore space.

Phone B signs into the same Firebase account -> it reads the same user-scoped data and restores the configuration locally.

For Smart Actions, the current merge policy is last-write-wins using `updatedAtMillis`. Device-local AlarmManager scheduling is never delegated to Firestore.

## Important

The repository contains the client architecture and Firebase integration code, but cloud login/sync is not considered production-connected until the Firebase project, authentication providers, `google-services.json`, OAuth client ID and Firestore rules are configured.
