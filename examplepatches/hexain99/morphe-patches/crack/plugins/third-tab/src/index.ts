// Lets the user choose the third tab of Crack's bottom tab bar, between 채팅 and MY: Crack's own 쿠지,
// 내 작품 (my-content.tsx), or 피드, the posts of every creator they follow (feed.tsx). The dropdown is
// on the screen 편의 기능 of the qol plugin.
import { openChoice } from './choice.ts';
import { installFeedTab } from './feed.tsx';
import { installMyContentTab } from './my-content.tsx';
import { installSetting } from './setting.tsx';
import { installTabs } from './tab.tsx';

palace.plugin({
  id: 'third-tab',
  name: 'Third tab',

  // The tab bar's navigator is made during Crack's entry module.
  preInit(api) {
    installTabs(api, { myContent: installMyContentTab(api), feed: installFeedTab(api) });
  },

  init(api) {
    installSetting(openChoice(api), api.onCleanup);
  },
});
