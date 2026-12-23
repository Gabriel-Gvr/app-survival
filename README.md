# app-survival

[![npm](https://img.shields.io/npm/v/capacitor-app-survival)](https://www.npmjs.com/package/capacitor-app-survival)
[![Test](https://github.com/Gabriel-Gvr/app-survival/actions/workflows/test.yml/badge.svg)](https://github.com/Gabriel-Gvr/app-survival/actions/workflows/test.yml)
[![license](https://img.shields.io/badge/license-AGPL--3.0%20or%20commercial-blue)](./LICENSING.md)

**Your Capacitor app restarts after the camera and the photo is gone? Android killed it.**

![Without App Survival the notes and the photo are lost; with it they come back](./docs/demo.gif)

When a Capacitor app opens the system camera, the camera app comes to the front and your app becomes
the "previous app". Android's low memory killer picks processes by priority (`oom_score_adj`), not by
size, and the previous app (700) is next in line. On a 4 GB phone the app was killed about 10 seconds
after the camera opened, with 800 MB free and no `OutOfMemoryError`. When the photo is taken, Android
starts a new process, the WebView loads the start page, and the user lands on the home screen without
the photo.

`capacitor-app-survival` fixes it in three layers:

1. **Guard:** a `shortService` foreground service runs only while the camera is open, so the app keeps a
   foreground priority (51–226 measured) instead of 700. No extra permission, exempt from Google Play's
   foreground service criteria.
2. **Restore:** if Android kills the app anyway, you get the photo back together with a context you saved
   before opening the camera (route, field), so the user returns to the same screen.
3. **Renderer recovery:** when only the WebView dies, the screen is recreated and the pending camera call
   survives, with no change to `MainActivity`.

It also reads Android's exit reasons (`ApplicationExitInfo`), so you can see these kills: they are not
crashes, so crash reporters never show them.

```sh
npm install capacitor-app-survival
npx cap sync android
```

```ts
AppSurvival.onRestored(({ context, result }) => {
  router.replace(context.route);
  if (result) fillPhoto(context.field, result);
});

const photo = await AppSurvival.guard(
  () => Camera.getPhoto({ source: CameraSource.Camera, resultType: CameraResultType.Base64 }),
  { context: { route: '/form/3', field: 'front_photo' } }
);
```

Capacitor 7 and 8, Android. Full documentation, API, configuration and limits:
[plugin/README.md](./plugin/README.md).

## Repository

| Folder | Content |
| --- | --- |
| `plugin/` | The npm package. |
| `example/` | Capacitor 7 example app. |
| `example-cap8/` | The same example on Capacitor 8. |
| `scripts/device/` | Scripts that reproduce each scenario on a real device (kill the app, crash the WebView, shorten the service timeout). |

`scripts/test.sh` runs the JS and Android unit tests.

## License

Dual licensed: [AGPL-3.0](./LICENSE) for open-source apps, or a commercial license for closed-source
apps. See [LICENSING.md](./LICENSING.md). Contributions require agreeing to the CLA in
[CONTRIBUTING.md](./CONTRIBUTING.md).
