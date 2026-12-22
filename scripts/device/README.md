# Device test scripts

Scripts to reproduce, on a real Android device, every path the plugin handles. They drive the
Capacitor 7 example app (`dev.appsurvival.example`); use `PKG=dev.appsurvival.example8` for the
Capacitor 8 example, or set `PKG` to test another app built in debug mode.

Requirements: `adb` (on `PATH`, in `ANDROID_HOME`, or the default Android Studio SDK path),
Node 22+ for `cdp-call.mjs`, a debug build, and one device connected. With several devices,
export `ANDROID_SERIAL=<ip:port>`.

| Script | What it does |
| --- | --- |
| `monitor.sh [out] [seconds]` | Prints the app pid, its `oom_score_adj` and the top activity in a loop, and records the plugin logcat to `<out>.logcat`. |
| `kill-app.sh` | Kills the app process with `run-as ... kill -9`, the same effect as Android killing it. |
| `crash-renderer.sh` | Crashes the WebView renderer through DevTools (`Page.crash`) and prints the plugin log. |
| `short-timeout.sh on [ms] \| off` | Shortens the `shortService` timeout (default 15 s) or restores the system value. |
| `exit-info.sh [lines]` | Shows why Android ended the app's last processes. |

## Scenarios

Run `monitor.sh` in a second terminal during each scenario.

1. **Normal path.** Tap "Tirar foto". With the camera open, `adj` drops to about 50–250 (foreground
   service). Take the photo: it shows in the app, the process is the same and the guard stops.
2. **App killed with the camera open.** Open the camera, run `kill-app.sh`, take the photo. The app
   reopens with the green banner, the photo and the typed note.
3. **Only the WebView dies.** With the app on screen, run `crash-renderer.sh`. The log shows
   `renderer gone ... attempt=1` and the screen reloads in the same process.
4. **WebView dies with the camera open, then the app dies.** Open the camera, run
   `crash-renderer.sh` (the log shows `carrying over pending call` and `pending call written to the
   saved state`), then `kill-app.sh`, then take the photo. The photo comes back.
5. **Guard timeout.** Run `short-timeout.sh on`, open the camera and wait 30 s. The log shows
   `guard timed out` and no ANR follows. Take the photo, then run `short-timeout.sh off`.

`exit-info.sh` tells a kill by `kill-app.sh` (`SIGNALED`) from a real kill by Android (`LOW_MEMORY`).

## Known limits

- **Gallery (Android photo picker).** The photo picker opens over the app, which stays visible behind
  it (`TOP`), so Android does not save the activity state. If the process dies while the picker is
  open, Android logs `Force removing ActivityRecord ... app died, no saved state` and nothing can be
  restored, by the plugin or by Capacitor. A visible app is only killed under extreme memory
  pressure, so `kill-app.sh` with the picker open forces a case that rarely happens. Checked on a
  Galaxy A15, Android 16.
