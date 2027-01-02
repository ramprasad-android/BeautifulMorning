# GoodMorningAlarm Play releases

The workflow builds `online.ramprasad.goodmorningalarm` with JDK 17. Pull requests to main and manual runs only test and build. Every push to main also starts the production job, including the first push that adds this workflow. Configure the environment before merging. A completed production release requests full rollout, subject to Google Play review and managed publishing.

## One-time setup

1. Create or confirm the Play Console app and complete its first manual upload, signing enrollment and required declarations. Use the upload key registered for this package. Confirm the app is eligible for production.
2. Enable the Google Play Android Developer API in the service account's Cloud project. Invite the service account in Play Console with access to this app and permission to release to production.
3. In GitHub Settings → Environments, create `production`, restrict deployments to main and add required reviewers if desired. Set these environment secrets.

| Secret                          | Value                                                                                                    |
|---------------------------------|----------------------------------------------------------------------------------------------------------|
| SIGNING_KEY                     | Base64 of the upload keystore, single line. On macOS use `base64 -i upload.jks \| tr -d '\n' \| pbcopy`. |
| ALIAS                           | Upload key alias                                                                                         |
| KEY_STORE_PASSWORD              | Keystore password                                                                                        |
| KEY_PASSWORD                    | Private key password                                                                                     |
| SERVICE_ACCOUNT_JSON_PLAIN_TEXT | Entire service account JSON including braces, without Base64 encoding                                    |

Keep the keystore and service account file outside Git. No signing or Play credentials are needed for the build job.

## Repository variables

Under Settings → Secrets and variables → Actions → Variables, set `PLAY_VERSION_OFFSET` to the largest version code previously uploaded across all tracks (default 1). The workflow adds the GitHub run number. Increase the offset if other pipelines or manual uploads advance the code. Rerunning a workflow reuses its code. After a successful upload, use a new push for the next release. Change the user-facing version name in `app/build.gradle.kts` when needed.

Set `ADMOB_APP_ID` and `ADMOB_HOME_BANNER_ID` as repository variables for monetized releases. Without both, the home banner is disabled. These values are embedded in the app. Keep private credentials in environment secrets.

## Verification

Run `./gradlew --no-daemon testDebugUnitTest :app:bundleRelease -PPLAY_VERSION_CODE=42` for a local unsigned test build. The Actions artifact named `unsigned-release` is retained for seven days. Only the signed and verified bundle from the production job goes to Play.

## First submission for online.ramprasad.goodmorningalarm

- Use the existing release build type. Run `./gradlew testDebugUnitTest :app:lintRelease :app:bundleRelease` followed by `bash scripts/sign-release.sh` with JDK 17. Upload `app/build/outputs/bundle/production/GoodMorningAlarm.aab` to the new listing. The original bundle in the release directory is unsigned.
- The local signing script expects `upload.p12` (alias `upload`) and `upload.password` in `~/.android/online.ramprasad.goodmorningalarm/`. Back up the keystore securely and store the password separately. For CI use this same keystore, with the same password for both password secrets. Use Play App Signing and retain the upload certificate.
- Host PRIVACY.md publicly as an accessible web page, add the link to Play Console and set a monitored developer contact email. No login is required. The default release excludes the advertising SDK. Revisit the privacy policy, Data safety and ads declaration before enabling production ads.
- Declare the core alarm functionality, full-screen alarm use and foreground media playback. Provide a demonstration of alarm scheduling, ringing and dismissal. Explain optional activity recognition for walk-to-dismiss and review the health apps declaration. Complete required testing and production access checks in Play Console.
