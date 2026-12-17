# CHAN MYAE MOBILE SERVICE

Android source project. Blue-and-white English UI. Phone Sales, Phone Repair, Accessories Sales, Expenses, Daily Reports and Monthly Reports. Sales and repair entries are stored locally on the device using SharedPreferences. Installment sales are intentionally not included.

## Build
Open this repository in GitHub and run the `Build CHAN MYAE Mobile Service APK` workflow from Actions, or push to `main`. The workflow uploads `app-debug.apk` as an artifact.

## Important current limitations
This source currently provides local/offline record storage only. Firebase Authentication, Google sign-in, Firestore multi-device synchronization, and scheduled/persistent repair notifications are not implemented in this version. Do not treat those features as complete. The existing `google-services.json` must be placed in `app/` before Firebase integration; do not upload private service-account keys.
