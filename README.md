# Motion Lite

A minimal native Android client focused on the Motion Learning App's **My Exams → Test Series** workflow.

## Current status

The project contains a Material 3 Compose UI preview and an APK-derived backend transport/repository layer. The backend client is not yet a validated end-to-end replacement for the Motion app: request fields, authentication token extraction, and response DTOs still need runtime contract verification.

## Android stack

- Kotlin and Jetpack Compose
- Material 3 with moss-green theme
- Retrofit + OkHttp + Gson
- Android Keystore-backed AES-GCM encryption for the stored access token
- GitHub Actions APK build

## API backend

The production API host and these route paths were recovered from the supplied APK:

- `auth/verify-otp`
- `get/freepaidspt/tests`
- `get/instruction`
- `testdetails`
- `exam_single_save`
- `exam_submit`
- `exam_summary`

The network layer exposes these routes through `MotionApi` and `MotionRepository`. It attaches a Bearer token when one has been saved using `MotionRepository.storeAccessToken(...)`. The token is encrypted with Android Keystore rather than stored in plain text.

**Important:** The APK's Hermes bundle exposes route strings but not, by itself, complete request/response contracts. Do not assume the current method annotations or generic JSON bodies prove production compatibility. Login OTP dispatch, token extraction, typed response mapping, and screen/ViewModel wiring remain pending verification. See [the API contract notes](docs/MOTION_API_CONTRACT.md).

## Build

Pushes to `main` and manual workflow dispatch build an APK and upload it as a GitHub Actions artifact. A signed release requires the configured keystore Actions secrets.
