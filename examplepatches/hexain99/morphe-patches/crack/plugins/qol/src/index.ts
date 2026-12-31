// Small changes to Crack, each in a file of its own and with a switch of its own under "편의 기능" in
// the app's settings (ui.tsx). settings.ts says which are on until the user changes them. Other plugins
// can add settings of their own to that screen (api.ts).
import type { Qol } from './api.ts';
import { installClosedEventSheet } from './closed-event-sheet.tsx';
import { installComposerGuard } from './composer-guard.tsx';
import { installCrackerShop } from './cracker-shop.tsx';
import { installDailyAttendance } from './daily-attendance.ts';
import { installHideChatSets } from './hide-chat-sets.ts';
import { installHideKujiRequest } from './hide-kuji-request.ts';
import { installHomeSwitch } from './home-switch.ts';
import { installModelStatus } from './model-status.tsx';
import { installNewWorksTab } from './new-works-tab.ts';
import { installQueryParams } from './query-params.tsx';
import { installScrolledPress } from './scrolled-press.ts';
import { installSeasonalIcons } from './seasonal-icons.ts';
import { openSettings, storedSwitch } from './settings.ts';
import { installSingleComment } from './single-comment.ts';
import { installSwipeTabs } from './swipe-tabs.tsx';
import { installThumbnailPreview } from './thumbnail-preview.tsx';
import { addSetting, installSettingsUi } from './ui.tsx';
import { installUnsafetyBadge } from './unsafety-badge.tsx';

palace.plugin({
  id: 'qol',
  name: 'Quality of life',

  // These hook modules that load during Crack's entry module.
  preInit(api) {
    installHomeSwitch(api);
    installSeasonalIcons(api);
  },

  init(api) {
    installSettingsUi(openSettings(api), api.onCleanup);
    api.expose({ addSetting, storedSwitch } satisfies Qol);
    installUnsafetyBadge(api);
    installThumbnailPreview(api);
    installSwipeTabs(api);
    installHideKujiRequest(api);
    installNewWorksTab(api);
    installCrackerShop(api);
    installDailyAttendance(api);
    installModelStatus(api);
    installHideChatSets(api);
    installQueryParams(api);
    installComposerGuard(api);
    installScrolledPress(api);
    installSingleComment(api);
    installClosedEventSheet(api);
  },
});
