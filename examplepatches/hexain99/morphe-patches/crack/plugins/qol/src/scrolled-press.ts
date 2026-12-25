// Makes buttons work that React has misplaced after a scroll, such as the 작품, 시리즈, and 피드 tabs of
// a creator's page, which stay pinned while the page scrolls.
//
// In Crack, React Native's Pressability (module 285) runs every press. As a press starts, it measures
// the button, and as soon as the finger moves at all, it cancels the press unless the finger is within
// that region or a little beyond. But React Native 0.83 measures where React thinks the button is, not
// where Android draws it, and after a scroll the two can differ. The native side moves a pinned header
// without telling React (React Native's issue 51763), and React's scroll position is now and then
// behind by some tens of points. A press starts only when Android finds the finger on the button, so a
// region without the point where the press started is wrong, and the plugin moves it there.
import { isFunction, isRecord } from '../../lib/util.ts';
import { isOn } from './settings.ts';

interface Point {
  pageX: number;
  pageY: number;
}

interface Region {
  top: number;
  bottom: number;
  left: number;
  right: number;
}

interface Pressability {
  /** Where the finger was as the press started. */
  _touchActivatePosition?: Point | null;
  /** Whether a finger is within the button's region or close enough to it to go on with the press. */
  _isTouchWithinResponderRegion(touch: Point, region: Region): boolean;
}

/** A region of the same size with a point in its middle. */
function movedTo({ pageX, pageY }: Point, { top, bottom, left, right }: Region): Region {
  const halfWidth = (right - left) / 2;
  const halfHeight = (bottom - top) / 2;
  return {
    top: pageY - halfHeight,
    bottom: pageY + halfHeight,
    left: pageX - halfWidth,
    right: pageX + halfWidth,
  };
}

function isPressability(exports: unknown): exports is { prototype: Pressability } {
  const prototype: unknown = typeof exports === 'function' ? exports.prototype : undefined;
  return isRecord(prototype) && isFunction(prototype._isTouchWithinResponderRegion);
}

export function installScrolledPress({ onCleanup, logger }: PalacePluginApi) {
  onCleanup(
    palace.modules.getModules(
      isPressability,
      ({ prototype }, id) => {
        onCleanup(
          palace.patcher.instead(
            prototype,
            '_isTouchWithinResponderRegion',
            function ([touch, region], isWithin) {
              const start = this._touchActivatePosition;
              return isOn('scrolledPress') && start && !isWithin(start, region)
                ? isWithin(touch, movedTo(start, region))
                : isWithin(touch, region);
            },
          ),
        );
        logger.log(`Hooked presses through module ${id}`);
      },
      { max: 1 },
    ),
  );
}
