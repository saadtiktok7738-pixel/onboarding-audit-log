# onboarding-audit-log — audit trail for hires

Logs every decision for the hires to an append-only file, with no images, and can purge by age.

## When to use this

- HR matches a new starter to the photo they supplied during onboarding.
- You want everything on the phone, with no server round trip
- You are happy to read and change about a dozen small Kotlin files

## When not to

- You need to check ID documents as well. Use https://github.com/faceonlive/idv-agent instead.
- You need central matching across many sites. This keeps its data on one device.
- You need a security-certified product. This is example code.

## Setup

`app/libs/` needs the FaceOnLive aar; it comes from https://github.com/FaceOnLive/Face-Recognition-SDK-Android. You need a licence key. The machine code comes from `FaceSdk.machineCode(context)`; put the key you get back in `local.properties` as `face.license`. Import the project in Android Studio. It builds with compileSdk 34 and minSdk 24. Plug in an arm64 phone and run the `app` configuration. Identify a few photos, then watch the history fill. *Purge* removes old entries.

## Under the hood

`AuditLog` appends one JSON line per decision (time, person id, similarity, liveness, outcome) to the app's private storage, rotates the file by size, and offers `purgeOlderThan(days)`. Images are never written; the log stores numbers and ids only.

Uses the FaceOnLive Android SDK for detection, templates, liveness and the on-device gallery. SDK repo: https://github.com/FaceOnLive/Face-Recognition-SDK-Android
