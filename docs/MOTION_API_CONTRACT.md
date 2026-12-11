# Motion API integration notes

## Source inspected

- APK supplied in this conversation: `Motion_Learning_App-v4.2.18-Rpatches-v1.0.0.apk`
- Bundled React Native asset: `assets/index.android.bundle`
- Bundle format: Hermes bytecode, version 96
- APK metadata reports release build date 2 July 2025.
- Production API base URL string found in the bundle:
  `https://learning.motion.ac.in/motioneducation/api/v1/`

## Core route strings recovered

These exact route strings are present in the Hermes bundle:

| Route | Current Retrofit declaration | What is actually verified |
|---|---|---|
| `/api/v1/auth/verify-otp` | POST JSON | Route string only; method and payload are not verified |
| `/api/v1/get/freepaidspt/tests` | GET query parameters | Route string only; query keys and response are not verified |
| `/api/v1/get/instruction` | GET query parameters | Route string only; query keys and response are not verified |
| `/api/v1/testdetails` | GET query parameters | Route string only; query keys and response are not verified |
| `/api/v1/exam_single_save` | POST JSON | Route string only; method and payload are not verified |
| `/api/v1/exam_submit` | POST JSON | Route string only; method and payload are not verified |
| `/api/v1/exam_summary` | GET query parameters | Route string only; query keys and response are not verified |

The Retrofit verbs above are provisional implementation choices. Static string extraction does not establish the HTTP method, request body, query parameters, response envelope, or required headers.

## Additional related route strings

The bundle also contains these strings. They may serve other test, practice, or analysis flows; their relationship to the requested My Exams workflow has not yet been established:

- `/api/user/send-otp` — candidate OTP-send path string; its full host/base path and request contract are not established.
- `/api/v1/exam_singlesave_practice`
- `/api/v1/exam_submit_practice`
- `exam_single_question?paper_id=` — question route fragment; the complete URL composition is not established.
- `/api/v1/examtest_summary`
- `/api/v1/UserTestList`
- `/api/v1/allTestsList`
- `/api/v1/aits_test_list?package_id=`
- `/api/v1/attempted/paper/list?`
- `/api/v1/allquestionlist_practice?`
- `/api/v1/getquestionwisedata`
- `/api/v1/getsinglequestion`
- `/api/v1/InsertOMRDetails`

Strings such as `mobileNumberText`, `mobile_number`, `mobile_no`, `phone_number`, `paper_id`, `test_id`, `adaptive_question_id`, and `questionid` also occur in the bundle. They are not yet attributable to particular requests, so they must not be treated as confirmed payload keys.

## Implemented in this project

- Retrofit and Gson for JSON HTTP requests/responses.
- OkHttp with connection/read/write timeouts.
- Standard TLS certificate validation.
- Optional `Authorization: Bearer <token>` header when a session token is present.
- AES-GCM encrypted token storage with an Android Keystore-managed key.
- Automatic local session clearing after an HTTP 401 response.
- Repository methods for OTP verification, test listing, instructions, test details, answer saving, exam submission, and summary retrieval.
- Response bodies remain `JsonElement` until the exact backend schemas are verified.

The Bearer authorization scheme, token response field, and 401 session behavior are implementation assumptions, not facts recovered from the APK.

## Static-analysis limit and remaining verification

The APK contains a compiled Hermes bytecode bundle rather than readable application source, and no source map was found in the APK archive. The current static extraction confirms route strings and some field-name strings, but it does not recover enough call-site logic to prove request methods, parameter mapping, token handling, or response parsing.

To finish the integration safely, the following still need verification:

1. Exact OTP send and verify request methods, fields, and response.
2. How the app stores and sends its authenticated session.
3. Exact test-list query fields and response structure.
4. Exact instructions and test-details request/response structures.
5. How questions are fetched and how question IDs/options are represented.
6. Exact answer-save and submit payloads, including whether practice and My Exams use different routes.
7. Summary/result response structure and any additional required headers or device/session values.
8. Live end-to-end behavior with a real Motion account.

No password, OTP, token, or account credentials are stored in this repository. The Compose screens still use preview data; the backend repository is not yet connected to the UI. Do not treat a successful Android build as proof that authentication or exam execution works.
