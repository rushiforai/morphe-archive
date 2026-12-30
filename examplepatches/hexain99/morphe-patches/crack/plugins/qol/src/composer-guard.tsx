// Keeps a tap on the empty space around a story chat's input from pressing what lies behind it, such as
// a suggested reply, which Crack sends at once.
//
// In Crack, the input (EpisodeChatInput, module 8242) floats over the list of messages. The views
// that make up the space below and beside its card, and between the chips plugins put above it, draw
// nothing, so React Native leaves them out of Android's views and a tap there finds the list. The plugin
// puts a view behind the input that takes those taps.
//
// That view hangs out of a parent without height. React Native looks for the view under a tap outside of
// parents too, but Android does not, so a drag that starts there still scrolls the list.
import { Fragment, h, native, useState, wrapFunction } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { useOn } from './settings.ts';

function Guarded(props: { children?: Node }) {
  const { View } = native();
  const [height, setHeight] = useState(0);
  const on = useOn('composerGuard');
  return (
    <View pointerEvents="box-none" onLayout={(event) => setHeight(event.nativeEvent.layout.height)}>
      {on ? (
        <View
          collapsable={false}
          pointerEvents="box-none"
          style={{ position: 'absolute', bottom: 0, left: 0, right: 0, height: 0 }}
        >
          <View
            collapsable={false}
            style={{ position: 'absolute', bottom: 0, left: 0, right: 0, height }}
          />
        </View>
      ) : null}
      <Fragment>{props.children}</Fragment>
    </View>
  );
}

export function installComposerGuard({ onCleanup }: PalacePluginApi) {
  onCleanup(
    wrapFunction('EpisodeChatInput', (EpisodeChatInput) => {
      return function GuardedEpisodeChatInput(props: object) {
        return (
          <Guarded>
            <EpisodeChatInput {...props} />
          </Guarded>
        );
      };
    }),
  );
}
