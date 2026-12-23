import { Camera, CameraResultType, CameraSource } from '@capacitor/camera';
import { AppSurvival } from 'capacitor-app-survival';

const note = document.getElementById('note');
const photo = document.getElementById('photo');
const banner = document.getElementById('banner');
const logBox = document.getElementById('log');
const survival = document.getElementById('survival');

const DRAFT_KEY = 'draft';
const MODE_KEY = 'useSurvival';

function log(message, data) {
  const time = new Date().toLocaleTimeString('en-GB');
  const line = data === undefined ? message : `${message} ${JSON.stringify(data)}`;
  logBox.textContent = `${time} ${line}\n${logBox.textContent}`;
  console.log('[example]', line);
}

function saveDraft() {
  localStorage.setItem(DRAFT_KEY, JSON.stringify({ note: note.value }));
}

function restoreDraft() {
  const draft = JSON.parse(localStorage.getItem(DRAFT_KEY) || '{}');
  note.value = draft.note || '';
}

function showPhoto(result) {
  if (!result || !result.base64String) return;
  photo.src = `data:image/${result.format || 'jpeg'};base64,${result.base64String}`;
}

const useSurvival = localStorage.getItem(MODE_KEY) !== 'off';
survival.checked = useSurvival;
survival.addEventListener('change', () => {
  localStorage.setItem(MODE_KEY, survival.checked ? 'on' : 'off');
  location.reload();
});

if (useSurvival) {
  restoreDraft();
  note.addEventListener('input', saveDraft);

  AppSurvival.onRestored(event => {
    log('restored', {
      plugin: `${event.pluginId}.${event.methodName}`,
      context: event.context,
      hasResult: !!event.result,
      error: event.error
    });
    restoreDraft();
    showPhoto(event.result);
    banner.style.display = 'block';
    banner.textContent = event.result
      ? 'Android closed the app. Your notes and the photo are back.'
      : 'Android closed the app. The camera was cancelled.';
    window.scrollTo(0, 0);
  });
}

function openCamera(source) {
  return Camera.getPhoto({ source, resultType: CameraResultType.Base64, quality: 80 });
}

async function getPhoto(source, field) {
  banner.style.display = 'none';
  try {
    const result = useSurvival
      ? await AppSurvival.guard(() => openCamera(source), {
          context: { field, startedAt: new Date().toISOString() },
          notification: {
            title: 'Waiting for the photo',
            text: 'The inspection stays open until the photo comes back.',
            channelName: 'Camera'
          }
        })
      : await openCamera(source);
    showPhoto(result);
    log('photo returned normally', { field });
  } catch (error) {
    log('photo ended', { field, message: error && error.message });
  }
}

document.getElementById('take').addEventListener('click', () => getPhoto(CameraSource.Camera, 'camera'));
document.getElementById('pick').addEventListener('click', () => getPhoto(CameraSource.Photos, 'gallery'));

document.getElementById('status').addEventListener('click', async () => {
  log('status', await AppSurvival.getStatus());
});

document.getElementById('exits').addEventListener('click', async () => {
  const report = await AppSurvival.getUnreportedExits();
  log('exits', report);
  if (report) await AppSurvival.acknowledgeExits(report.until);
});

log(useSurvival ? 'app started with App Survival' : 'app started without App Survival');
if (useSurvival) AppSurvival.requestNotificationPermission().then(state => log('notifications', state));
