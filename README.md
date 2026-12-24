# MySchedule — Android app + home-screen widget

Native Android project (Java, no third-party libraries). Features:
- Add lessons by weekday, subject, classroom, start and end time.
- View and remove lessons (long-press a lesson).
- Home-screen widget shows the current lesson and the next lesson / upcoming lesson.
- Local storage; no account or internet required.
- Widget refreshes on lesson boundaries, boot/time changes, and Android's periodic widget refresh.

## Build APK
1. Install Android Studio (latest stable) on a computer.
2. Open this `MySchedule` folder as a project.
3. Let Android Studio install Android SDK Platform 35 and sync Gradle.
4. Choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

Install the APK on the Android phone. Then long-press the home screen → Widgets → MySchedule and place the widget. Open the app and add the timetable.

Package: `com.myschedule.app`
