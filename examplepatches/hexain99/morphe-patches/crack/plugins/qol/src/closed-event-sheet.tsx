// Keeps the closed event flow sheet (이벤트 흐름) of a story chat off the screen.
//
// In Crack, PlotEventFlowSheet (module 8319) is a bottom sheet that every story chat keeps mounted,
// empty until it first opens. The sheet library hides a closed sheet by its position alone: the height
// the screen had when Crack started, or the height the chat had when the sheet closed. On a foldable
// that was folded then, the unfolded screen is taller, and the sheet's top shows over the input.
//
// The sheet ignores a request to open before it has its layout, so it stays mounted, and laid out,
// while it is hidden.
import { h, native, useEffect, useState, wrapFunction } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';

/** Longer than the 250 ms the sheet takes to slide out. */
const CLOSE_MS = 400;

interface PlotScreen {
  usePlotScreenStore<T>(select: (state: { isEventFlowSheetOpen: boolean }) => T): T;
}

function HiddenWhileClosed(props: { plot: PlotScreen; children?: Node }) {
  const { StyleSheet, View } = native();
  const open = props.plot.usePlotScreenStore((state) => state.isEventFlowSheetOpen);
  const [closed, setClosed] = useState(!open);
  useEffect(() => {
    if (open) {
      setClosed(false);
      return undefined;
    }
    const timer = setTimeout(() => setClosed(true), CLOSE_MS);
    return () => clearTimeout(timer);
  }, [open]);
  const hidden = closed && !open;
  return (
    <View
      collapsable={false}
      pointerEvents={hidden ? 'none' : 'box-none'}
      style={[StyleSheet.absoluteFill, { opacity: hidden ? 0 : 1 }]}
    >
      {props.children}
    </View>
  );
}

export function installClosedEventSheet({ onCleanup }: PalacePluginApi) {
  onCleanup(
    wrapFunction('PlotEventFlowSheet', (PlotEventFlowSheet) => {
      return function ClosedEventSheet(props: object) {
        const [plot] = palace.modules.lookupModule(
          palace.modules.withProps<PlotScreen>('usePlotScreenStore'),
        );
        const sheet = <PlotEventFlowSheet {...props} />;
        return plot ? <HiddenWhileClosed plot={plot}>{sheet}</HiddenWhileClosed> : sheet;
      };
    }),
  );
}
