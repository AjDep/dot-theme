# Dot Theme

![Dot Theme](docs/banner.png)

A small Android app that gives your home screen a retro dot-matrix look: round dotted app icons, dotted widgets and matching wallpapers. It works with the phone's own home screen (made on a Samsung Galaxy), so you don't need a new launcher.

## What's inside

- **Icons:** 30 dotted icons in dark, light and red. Pick an app, pick an icon, and it is added to your home screen, either as an icon or as a one-cell widget (widgets avoid the small corner badge some phones add).
- **Widgets:** search bar, storage and memory, clock, savings goal, today's screen time, tasks, and places (Maps search plus Home and Work directions).
- **Wallpapers:** four dotted wallpapers, set from inside the app.

## Install

1. On your phone, download [DotTheme.apk](https://github.com/AjDep/dot-theme/raw/main/download/DotTheme.apk).
2. Open it. If asked, allow installing apps from that source.
3. Google Play Protect may warn that the app is from an unknown developer, because it isn't on the Play Store. Tap **More details › Install anyway**.
4. Open **Dot Theme**. Use the Icons, Widgets and Walls tabs.

Screen time needs one permission: in the Widgets tab tap **Allow screen time access** and turn on Dot Theme.

## Build it yourself

No Gradle needed. You need a JDK, Android build-tools 35.0.1 and platform 34 from the Android SDK.

```bash
ANDROID_HOME=/path/to/sdk ./build.sh          # signs with a throwaway debug key
KEYSTORE=my.jks KS_PASS=secret ./build.sh     # signs with your own key
```

The APK lands in `build/DotTheme.apk`. `tools/make_icons.py` (needs Pillow) redraws the icons.

## Credits

Dotted lettering uses [Doto](https://github.com/oliverlalan/Doto) by the Doto Project Authors, under the SIL Open Font License.

## License

MIT for the code and artwork in this repository; see [LICENSE](LICENSE).
