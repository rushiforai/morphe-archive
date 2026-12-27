// The libraries Crack moves things with under a finger: Reanimated and the gesture handler.
import type * as GestureHandler from 'react-native-gesture-handler';
import type * as Reanimated from 'react-native-reanimated';

export interface Motion {
  reanimated: typeof Reanimated;
  gestures: Pick<typeof GestureHandler, 'Gesture' | 'GestureDetector'>;
}

/** Both libraries, or undefined while Crack has not loaded one or when this version lacks it. */
export function findMotion(): Motion | undefined {
  const { lookupModule, withProps } = palace.modules;
  const [reanimated] = lookupModule(
    withProps<Motion['reanimated']>(
      'useSharedValue',
      'withDecay',
      'withRepeat',
      'withTiming',
      'cancelAnimation',
    ),
  );
  const [gestures] = lookupModule(withProps<Motion['gestures']>('Gesture', 'GestureDetector'));
  return reanimated && gestures && { reanimated, gestures };
}
