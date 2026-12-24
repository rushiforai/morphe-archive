// Turns on Crack's own developer tools, whose Storybook shows the design system's example screens.
//
// In Crack:
//   - useIsInternalUser (module 1724) is true only on the dev environment or for an @wrtn.io email.
//   - DevToolsSection (module 6768), in the settings list, shows the "개발자 도구" row only when it is
//     true, and StackNavigator (module 5184) registers DevToolsScreen, FlagViewerScreen,
//     StorybookScreen, AlarmNudgeDebugScreen, DirectAdMissionDebugScreen,
//     MarkdownHighlightDebugScreen, PlotEventMapDebugScreen, WikiRenderTestScreen, and
//     WikiRenderTestDocumentScreen only when it is true.
//   - DevToolsScreen lists the tools, each row opening one of those screens. Its "Storybook" row
//     opens StorybookScreen, whose stories render the *ExampleScreen components (ButtonExampleScreen,
//     DialogExampleScreen, ...), and its "사건 지도 (RN 뷰어)" row opens PlotEventMapDebugScreen
//     (module 11125), a viewer of story chat's event map drawn from sample data.
//   - App, DevHubHost, and DevHubMenu also read it, but act only on switches in the developer tools
//     that are off by default (the DEV button, the event and API log panels).
//
// Analytics and feature flags call isInternalEmail from the same module instead, so they still see
// the account as it is.
import { defines } from '../../lib/modules.ts';
import { isFunction } from '../../lib/util.ts';

palace.plugin({
  id: 'developer-tools',
  name: 'Show developer tools',

  init({ onCleanup, logger }) {
    const { getModules } = palace.modules;
    const { after } = palace.patcher;

    onCleanup(
      getModules(
        defines<{ useIsInternalUser: () => boolean }>({
          useIsInternalUser: isFunction,
          isInternalEmail: isFunction,
        }),
        (exports, id) => {
          // After, not instead: the original's hooks still run, so stopping the plugin keeps every
          // component's hook order.
          onCleanup(after(exports, 'useIsInternalUser', () => true));
          logger.log(`Showing developer tools through module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
