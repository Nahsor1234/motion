# Motion API integration notes

## Source inspected

- APK supplied in this conversation: `Motion_Learning_App-v4.2.18-Rpatches-v1.0.0.apk`
- Bundled React Native asset: `assets/index.android.bundle`
- Bundle format: Hermes bytecode, version 96
- APK metadata asset: app build metadata reports release build date 2 July 2025.
- Production API base URL found in the bundle:
  `https://learning.motion.ac.in/motioneducation/api/v1/`

## Endpoint paths recovered from the APK

The following route strings are present in the app bundle:

| Route | Integration method currently declared | Contract confidence |
|---|---|---|
| `auth/verify-otp` | POST JSON | Path confirmed; method and payload schema need runtime verification |
| `get/freepaidspt/tests` | GET query parameters | Path confirmed; query keys and response schema need verification |
| `get/instruction` | GET query parameters | Path confirmed; query keys and response schema need verification |
| `testdetails` | GET query parameters | Path confirmed; query keys and response schema need verification |
| `exam_single_save` | POST JSON | Path confirmed; method and payload schema need runtime verification |
| `exam_submit` | POST JSON | Path confirmed; method and payload schema need runtime verification |
| `exam_summary` | GET query parameters | Path confirmed; query keys and response schema need verification |

The route names do not reveal request-field names, response envelopes, required IDs, or the exact HTTP verb. The Retrofit declarations are a transport integration baseline, not a claim that all contracts have been validated against the production service.

## Implemented in this project

- Retrofit and Gson for JSON HTTP requests/responses.
- OkHttp with connection/read/write timeouts.
- Standard TLS certificate validation.
- Optional `Authorization: Bearer <token>` header when a session token is present.
- AES-GCM encrypted token storage with an Android Keystore-managed key.
- Automatic local session clearing after an HTTP 401 response.
- Repository methods for OTP verification, test listing, instructions, test details, answer saving, exam submission, and summary retrieval.
- Typed transport result states for success, HTTP errors, and network errors. Response bodies remain `JsonElement` until the exact backend schemas are verified.

## Not yet verified / not yet connected to screens

1. The exact send-OTP route on the same API host.
2. Required JSON/query fields for each endpoint.
3. Whether the authentication response returns a bearer token, its exact JSON field, and any additional session metadata.
4. Response shapes for the exam list, instructions, test questions, saving answers, submission, and summary.
5. Whether the production service requires additional headers or per-device/session values.
6. Live end-to-end behavior with a real Motion account.

No password, OTP, token, or account credentials are stored in this repository. The Compose screens still use preview data until these remaining contracts are verified and mapped into DTOs/ViewModels.
