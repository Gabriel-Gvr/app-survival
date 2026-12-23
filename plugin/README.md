# capacitor-app-survival

[![npm](https://img.shields.io/npm/v/capacitor-app-survival)](https://www.npmjs.com/package/capacitor-app-survival)
[![Test](https://github.com/Gabriel-Gvr/app-survival/actions/workflows/test.yml/badge.svg)](https://github.com/Gabriel-Gvr/app-survival/actions/workflows/test.yml)
[![license](https://img.shields.io/badge/license-AGPL--3.0%20or%20commercial-blue)](./LICENSING.md)

![Without App Survival the notes and the photo are lost; with it they come back](https://raw.githubusercontent.com/Gabriel-Gvr/app-survival/main/docs/demo.gif)

Keeps a Capacitor Android app alive while a system screen (the camera, the photo picker, a document
scanner) is open, and brings the user back to the same point with the result when Android kills the
app anyway.

When a Capacitor app opens the system camera, it becomes the "previous app" for Android
(`oom_score_adj` 700) and is the first process killed when memory runs low. The user comes back to
the home screen, without the photo and without what they were filling in. Capacitor only hands back
the photo (`appRestoredResult`); this plugin does the rest:

| Module | What it does |
| --- | --- |
| Guard | Runs a short foreground service while the system screen is open, so the app keeps a foreground priority (about 50–250) instead of 700. |
| Restore | Saves a context of your choice before opening the screen and gives it back with the result if the app was killed, also after two kills in a row. |
| Renderer recovery | Recreates the screen when only the WebView dies, and asks the user to reopen it after two losses within a minute. |
| Exit reports | Tells the app why Android ended its previous processes and whether a system screen was open. |

## Symptoms this fixes

- The Android app restarts, reloads or goes back to the home screen after taking a photo with
  `@capacitor/camera` (`CameraSource.Camera`).
- The photo is lost after the camera, and so is what the user was filling in.
- It happens again and again on some phones, and turning off the native camera makes it stop.
- `appRestoredResult` fires but the app does not know where to put the photo.
- The WebView goes blank or the app shows "needs to be reopened" after the camera
  (`onRenderProcessGone`).
- `dumpsys activity exit-info` shows `LOW_MEMORY` kills while the camera was open, with no crash and no
  `OutOfMemoryError`.

Android only. On iOS and the web, `guard()` simply runs the function you give it: there the camera
opens inside the app process.

## Install

```sh
npm install capacitor-app-survival
npx cap sync android
```

Requires Capacitor 7 or 8 and `@capacitor/app`. No change to `MainActivity` is needed.

## Use

```ts
import { Camera, CameraResultType, CameraSource } from '@capacitor/camera';
import { AppSurvival } from 'capacitor-app-survival';

AppSurvival.onRestored(({ context, result, error }) => {
  router.replace(context.route);
  if (result) fillPhoto(context.field, result);
});

await AppSurvival.requestNotificationPermission();

const photo = await AppSurvival.guard(
  () => Camera.getPhoto({ source: CameraSource.Camera, resultType: CameraResultType.Base64 }),
  {
    context: { route: '/form/3', field: 'front_photo' },
    notification: { title: 'Waiting for the photo', text: 'The form stays open.', channelName: 'Camera' }
  }
);
```

Register `onRestored` once, as early as possible: Capacitor keeps the restored result until a
listener exists.

## API

| Method | Description |
| --- | --- |
| `guard(run, { context?, notification? })` | Starts the guard, runs `run`, and ends the guard when it settles. Returns what `run` returns. If the app is killed meanwhile, the promise never settles and `onRestored` fires on the next start. |
| `onRestored(listener)` | Called once after a restart with `{ context, pluginId, methodName, result, error }`. `result` is `null` when the user cancelled. |
| `requestNotificationPermission()` | Asks for `POST_NOTIFICATIONS` (Android 13+) if needed. Without it the guard still works, but its notification stays hidden. |
| `getUnreportedExits()` | Process exits and WebView losses since the last acknowledge. The first call only sets the starting point. |
| `acknowledgeExits(until)` | Marks the exits up to `until` as reported. |
| `getStatus()` | `{ guarded, carryOver, rendererRecoveryActive, rendererRecoveries }`, for debugging. |

## Configuration

In `capacitor.config.json`:

```json
{
  "plugins": {
    "AppSurvival": {
      "notificationIcon": "ic_stat_guard",
      "reopenTitle": "The app needs to reopen",
      "reopenMessage": "The screen stopped working. Your data saved on this device is kept.",
      "reopenButton": "Reopen"
    }
  }
}
```

`notificationIcon` is the name of a monochrome drawable in your app. Without it the guard uses the app
icon, which Android shows as a white square when it is colored.

## Limits

- **About 3 minutes of guard.** Android 14+ ends a `shortService` after about 3 minutes and does not let
  the app extend it while the camera is on top. Below Android 14 the plugin stops the guard after
  3 minutes by itself. After that, Restore still brings the result back if the app is killed.
- **Two kills in a row need Android 10+.** The pending call is carried over with
  `onActivityPostCreated`, which does not exist on Android 7–9.
- **Photo picker.** It opens over the app, which stays visible, so Android saves no state. A kill while
  it is open cannot be restored, but a visible app is rarely killed.
- **Custom WebView client.** If the app replaces Capacitor's `BridgeWebViewClient`, renderer recovery is
  off; the plugin logs a warning and `getStatus().rendererRecoveryActive` is `false`.

## Google Play

The plugin declares a foreground service of type `shortService`. Google Play exempts this type from its
foreground service criteria ("foreground service types systemExempted or shortService"). No text says
whether an app that only uses `shortService` must fill in the foreground service declaration in Play
Console: check it on your first submission.

## License

Dual licensed: [AGPL-3.0](./LICENSE) for open-source apps, or a commercial license for closed-source
apps. See [LICENSING.md](./LICENSING.md).

## Development

`../scripts/test.sh` runs the JS tests (vitest) and the Android unit tests (JUnit and Robolectric).
`../scripts/device/` holds the scripts that reproduce every scenario on a device with the example apps.
