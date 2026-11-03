<p align="center"><img src="images/smartertube_banner.jpg" alt="SmarterTube" width="720"></p>

# SmarterTube

SmarterTube is a fork of [SmartTube](https://github.com/yuliskov/SmartTube) by
[yuliskov](https://github.com/yuliskov): a free, open-source YouTube client for Android TV with no ads and
SponsorBlock built in. All the credit for the app goes to SmartTube and its contributors; this fork changes how it
is built, signed and updated, and is where new changes will land.

The original README, with the features, codecs and FAQ, is kept in [SMARTTUBE-README.md](SMARTTUBE-README.md).

## Screenshots

The Glass look, on a TCL Android TV (Android 12). In the player shots the video is black: Android keeps the
video layer out of screenshots.

| | |
|---|---|
| ![Home: the focused video's thumbnail, blurred, as the background](images/screens/home.jpg) | ![The side menu, translucent, with a glass pill](images/screens/side-menu.jpg) |
| **Home.** The focused video's thumbnail, blurred, fills the background; rounded cards lift when focused. | **Side menu.** Translucent over the background, the selected section in a glass pill. |
| ![The player: title, a capsule of buttons, the bar and the times](images/screens/player.jpg) | ![The gear's menu, a floating glass panel](images/screens/player-gear-menu.jpg) |
| **Player.** Only the basics (play, like, dislike, subscribe, subtitles) in a capsule of Liquid Glass, the current time under the playhead and the remaining time on the right. | **The gear.** Every other option in a floating glass panel above the buttons. |
| ![The subtitles menu in the same panel](images/screens/player-subtitles-menu.jpg) | |
| **Menus.** Subtitles, quality, speed and the rest open in the same panel; the video keeps its size. | |

## How it differs from SmartTube

- **Built from source and signed with your own key.** No APK from anyone else, so no update can replace it.
- **No self-updates.** The update checker, the "bridge" installer and the stable-restore installer are off, and the
  app doesn't ask for permission to install other APKs.
- **No remote config or code from upstream.** It doesn't fetch `constants.json` from SmartTube's releases, and the
  JS challenge solver only uses the copy bundled in the app (in the
  [media-service-core](https://github.com/joaotapparo/media-service-core) fork, branch `smarter-tube`).
- **The F-Droid flavor** (`stfdroid`): no Firebase or Crashlytics, and the official J2V8 from Maven Central.
- **A verified build.** The Gradle wrapper and its distribution are checked against Gradle's checksums, and every
  dependency against `gradle/verification-metadata.xml`.
- Package ID `app.smartertube`, so it installs next to SmartTube instead of over it.
- **The Glass look** (the default color scheme, Apple TV style): the focused video's thumbnail, blurred, as the
  background; rounded cards that lift when focused; a translucent side menu with glass pills; a tvOS-style player
  (the title, then a capsule of buttons on the right, the bar, the current time under the playhead and "-12:34"
  remaining) with only the basics on screen (play/pause, like, dislike, subscribe, subtitles) and a gear that opens
  every other option; and the menus as floating panels of Liquid Glass (a translucent body, a sheen and a lit rim,
  drawn by `LiquidGlassDrawable`: these TVs' compositors have background blur off). The other schemes are still in
  *Settings → Interface*.

Lost on the way: backup to Google Drive (it needed upstream's OAuth client). Local backup still works.

## Build

JDK 17 and the Android SDK (platform 34, build-tools 30.0.3).

```
git clone --recurse-submodules https://github.com/joaotapparo/smarter-tube.git
cd smarter-tube
echo "sdk.dir=$ANDROID_HOME" > local.properties
```

Make a signing key once and keep it: every update must be signed with the same one.

```
keytool -genkeypair -keystore smartertube.keystore -storetype PKCS12 -alias smartertube \
  -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=SmarterTube"
```

Then write `keystore.properties` next to `build.gradle` (both files are ignored by git):

```
storeFile=../smartertube.keystore
storePassword=<your password>
keyAlias=smartertube
keyPassword=<your password>
```

Build and install:

```
./gradlew :smarttubetv:assembleStfdroidRelease
adb install smarttubetv/build/outputs/apk/stfdroid/release/SmarterTube_fdroid_<version>_armeabi-v7a.apk
```

Pick the APK for the device's CPU (`adb shell getprop ro.product.cpu.abilist`), or the universal one.

## Updating from SmartTube

```
git fetch upstream
git merge upstream/master
```

Review what came in before building, the same way for `MediaServiceCore` (upstream is its `origin`, this fork is
`fork`). The internal names (`smarttubetv`, `com.liskovsoft.*`) stay as they are, so upstream's changes keep
merging cleanly.

## License

MIT, as SmartTube. See [LICENSE](LICENSE).
