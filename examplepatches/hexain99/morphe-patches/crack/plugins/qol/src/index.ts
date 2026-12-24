// Small changes to Crack, each in a file of its own and with a switch of its own under "편의 기능" in
// the app's settings (ui.tsx). settings.ts says which are on until the user changes them.
import { installCrackerShop } from './cracker-shop.tsx';
import { installDailyAttendance } from './daily-attendance.ts';
import { installHomeSwitch } from './home-switch.ts';
import { installMyContentTab } from './my-content-tab.tsx';
import { installNewWorksTab } from './new-works-tab.ts';
import { installOldStoryPage } from './old-story-page.ts';
import { installSeasonalIcons } from './seasonal-icons.ts';
import { openSettings } from './settings.ts';
import { installThumbnailPreview } from './thumbnail-preview.tsx';
import { installSettingsUi } from './ui.tsx';
import { installUnsafetyBadge } from './unsafety-badge.tsx';

palace.plugin({
  id: 'qol',
  name: 'Quality of life',

  // These hook modules that load during Crack's entry module.
  preInit(api) {
    installHomeSwitch(api);
    installMyContentTab(api);
    installSeasonalIcons(api);
  },

  init(api) {
    installSettingsUi(openSettings(api), api.onCleanup);
    installUnsafetyBadge(api);
    installThumbnailPreview(api);
    installOldStoryPage(api);
    installNewWorksTab(api);
    installCrackerShop(api);
    installDailyAttendance(api);
  },
});
