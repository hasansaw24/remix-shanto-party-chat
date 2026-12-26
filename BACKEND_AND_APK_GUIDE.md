# SHANTO PARTY — Backend, Database & APK Build Guide

**Owner:** SHANTO (`hasansaw.c@gmail.com`)  
**Default Language:** Bengali + English (`বাংলা + EN`)  
**Platform:** Android (Kotlin + Jetpack Compose + Material 3)  
**Backend:** Firebase Authentication (Google Sign-In via Credential Manager) + Cloud Firestore (Enterprise)

---

## 1. Security & Role-Based Permissions Model

All role permissions are enforced on the backend inside `firestore.rules` (not just the UI):
- **Owner / Super Admin Bootstrap**: Verified via `request.auth.token.email == 'hasansaw.c@gmail.com' && request.auth.token.email_verified == true`. Only the verified Owner can appoint or approve another `SUPER_ADMIN`.
- **Trusted Role Storage**: Elevated roles (`SUPER_ADMIN`, `ADMIN`, `BD_MANAGER`, `VD_MANAGER`, `AGENCY_MANAGER`) are stored in `/admins/{userId}`. Users cannot escalate their own role in `/users/{userId}`.
- **PII Isolation**: Email addresses live exclusively in `/users_private/{userId}` and are readable only by the account owner or Admins.
- **Free Coin System (No Real Money / No Cash Withdrawal)**:
  - New User Welcome Bonus: `10,000` free coins + VIP Level `1`.
  - Daily Login Bonus: `+1,000` free coins once per UTC day (`lastDailyClaimDay`).
  - Every coin movement is recorded in the immutable `/coin_transactions/{txId}` ledger.
  - Mini games & virtual gifts are bounded in Firestore security rules.

---

## 2. Cloud Firestore Database Structure (`firebase-blueprint.json`)

| Collection Path | Purpose | Access |
|---|---|---|
| `/users/{userId}` | Public profile, unique ID (`SP-...`), coins, VIP level/frame, role | Signed-in read (non-blocked); Owner edit profile/privacy; Super Admin full control |
| `/users_private/{userId}` | Private email PII | Owner or Admin `get` only; `list` denied |
| `/admins/{userId}` | Backend-verified role authority records | Super Admin write; only Owner grants `SUPER_ADMIN` |
| `/rooms/{roomId}` | Voice, Video Live, DJ, Karaoke, VIP rooms | Live rooms readable by signed-in users; Host/VD Manager/Admin control |
| `/rooms/{roomId}/messages/{msgId}` | Live room chat & virtual gift feed | Signed-in create/read |
| `/rooms/{roomId}/seats/{seatId}` | 8-seat audio/video mic stage | Signed-in seat toggle |
| `/gifts/{giftId}` | Virtual gift catalog | Admin/Super Admin manage |
| `/coin_transactions/{txId}` | Immutable free coin ledger | Owner/Admin read; no edits/deletes |
| `/role_applications/{appId}` | Forms for all 5 roles | Applicant create & view own; authorized role reviews |
| `/agencies/{agencyId}` & `/hosts/{hostId}` | Agency IDs, manager profiles & host lists | BD Manager / Agency Manager manage |
| `/friends/{edgeId}` | Friends & block list | Owner only |
| `/chats/{chatId}` & `/messages/{msgId}` | Private 1-on-1 messages | Strictly participants only |
| `/reports/{reportId}` | User & room moderation reports | User create; Admin resolve/dismiss |
| `/admin_logs/{logId}` | Immutable admin audit activity log | Admin read; staff create |
| `/music_tracks/{trackId}` | Searchable official YouTube DJ/Karaoke catalog | Signed-in read/add |
| `/vip_config/{tierId}` & `/game_config/{gameId}` | Super Admin VIP & mini game configuration | Super Admin write |

---

## 3. Running Rules Tests Locally

```bash
firebase emulators:start --only firestore --project demo-no-project
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## 4. Building the Android APK

1. Open the project in Android Studio (Meerkat or newer) or run via terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   The debug APK is generated at:
   `app/build/outputs/apk/debug/app-debug.apk`
2. For a signed release APK/AAB:
   - In Android Studio: **Build → Generate Signed App Bundle / APK**
   - Register your release keystore's SHA-1 and SHA-256 fingerprints in Firebase Console → Project Settings so Google Sign-In works in production.
3. No API keys are hardcoded in source code; Firebase config is read from `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`.
