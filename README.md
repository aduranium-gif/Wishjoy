# Wishjoy
# WishJoy
## Build a test APK
- Android Studio: File > Open this folder, wait for sync, press Run.
- Or without a computer setup: push this folder (including .github) to a GitHub repo,
  open Actions, and download WishJoy-apk from the finished run.
## Before publishing
1. In AdMob, create an app and a Banner ad unit. Replace the App ID in AndroidManifest.xml
   and banner_id in res/values/strings.xml. Keep the test IDs while testing;
   tapping your own live ads can get the account suspended.
2. Change applicationId in app/build.gradle if you want your own (permanent once published).
3. Android Studio: Build > Generate Signed App Bundle, then upload the .aab to Play Console.
4. Add a privacy policy, and declare ads and the advertising ID in Play Console.

## Credits
Christmas tree and rose flower art: Arpita Tech AI (@arpita_techai), https://github.com/Argupta99/creative-code-reels
