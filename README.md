# Motion Lite

A minimal Android client focused on the Motion Learning App's **My Exams → Test Series** online-test workflow.

## Status

Initial project bootstrap is in progress. The first build will provide the native Material 3 Expressive UI shell and GitHub Actions Android build pipeline. Live authentication and test-session integration require verified request/response contracts from the original app before the exam flow can be considered functional.

## Design

- Native Android with Kotlin and Jetpack Compose
- Material 3 Expressive components and motion
- Moss-green color system
- Focused flow: sign in → My Exams → Test Series → instructions → online test → submit → result

## Build

Pushes to main and manual workflow dispatch build a debug APK and upload it as a GitHub Actions artifact.
