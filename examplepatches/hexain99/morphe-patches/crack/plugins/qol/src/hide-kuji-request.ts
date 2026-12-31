// Hides the button at the bottom of a story's page that asks Crack to open a Kuji for the story.
//
// In Crack, KujiStoryButton (module 5799) draws a story's Kuji button and the bubble above it. With a
// `kujiId` the button opens the story's Kuji, and without one it asks for a Kuji. While the banner of
// a new user's free day shows, the page (StoryInfoTabs, module 7557) draws the bubble itself, with
// KujiStoryTooltip of the same module. The feature takes away only what asks for a Kuji.
import { h } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { useOn } from './settings.ts';

interface KujiProps {
  kujiId?: string | null;
}

export function installHideKujiRequest({ onCleanup }: PalacePluginApi) {
  for (const name of ['KujiStoryButton', 'KujiStoryTooltip']) {
    onCleanup(
      palace.react.wrapComponent<Component<KujiProps>>(name, (Original) => {
        return function HideKujiRequest(props: KujiProps) {
          const hidden = useOn('hideKujiRequest') && !props.kujiId;
          return hidden ? null : h(Original, props);
        };
      }),
    );
  }
}
