import type { App } from '../app.ts';
import type { IndexProgress } from '../embed/semantic.ts';
import { crack } from '../../../lib/crack.ts';
import { h, useEffect, useState, useSyncExternalStore } from '../../../lib/react.ts';

const PULSE_MS = 500;

export function useLearning(app: App, chatId: string | null): boolean {
  return useSyncExternalStore(
    (onChange) => app.learner.onChange(onChange),
    () => chatId !== null && app.learner.status(chatId).state === 'working',
  );
}

/** How far the room's entries are in getting vectors of its encoder, while they are. */
export function useIndexing(app: App, chatId: string | null): IndexProgress | undefined {
  return useSyncExternalStore(
    (onChange) => app.semantic?.onChange(onChange) || (() => {}),
    () => (chatId !== null ? app.semantic?.state().indexing.get(chatId) : undefined),
  );
}

export const indexingLabel = (progress: IndexProgress) =>
  `의미 검색 준비 ${progress.done}/${progress.total}`;

/** A pulsing note of work the plugin does for the chat in the background. */
export function BusyPill(props: { label: string; first: boolean }) {
  const { Typo, View } = crack();
  const [on, setOn] = useState(true);
  useEffect(() => {
    const timer = setTimeout(() => setOn(!on), PULSE_MS);
    return () => clearTimeout(timer);
  }, [on]);
  return (
    <View
      pointerEvents="none"
      row
      items="center"
      gap={6}
      border
      borderColor="border"
      rounded={12}
      bg="card"
      style={{ marginLeft: props.first ? 'auto' : 0, paddingHorizontal: 10, paddingVertical: 4 }}
    >
      <View width={8} height={8} rounded={4} bg="green" style={{ opacity: on ? 1 : 0.35 }} />
      <Typo size="xs" leading="none" fontColor="mutedForeground" numberOfLines={1}>
        {props.label}
      </Typo>
    </View>
  );
}
