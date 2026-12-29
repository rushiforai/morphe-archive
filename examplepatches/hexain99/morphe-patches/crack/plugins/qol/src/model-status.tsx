// Shows how the model behind each chat mode (대화 모드) is doing, before the mode's description where the
// user picks one, as IGX Radiosonde (https://rs.igx.kr) measures it.
//
// In Crack:
//   - ChatModelChoiceRow (module 8293) is a mode in the newer picker of story chats
//     (StoryChatModelSheet), in the list that pins modes to its top, and in a chat set's editor.
//   - ChatModelBottomSheetItemContent (module 7418) is a mode in the older picker
//     (ChatModelSelectBottomSheet), which one group of Crack's experiment still gets in story chats,
//     and in the default mode's settings.
//   - Both draw `item.description` as the content of a Typo.
//   - Crack's API names a mode's model only in that description, such as "살아 숨쉬는 캐릭터 · Opus5.5".
//     Modes whose description names none, such as 파워챗, show no status.
//
// Radiosonde calls the providers' own APIs every five minutes and grades their speed and failures. It
// asks its users to call it at most about once a minute. The states are read when the player sends a
// message, so a picker opened later in the chat has recent ones, and when a picker opens.
import { RadiosondeApi } from '@team-igx/radiosonde-api';
import { getChat } from '../../chat/src/api.ts';
import { crack } from '../../lib/crack.ts';
import type { Color } from '../../lib/crack.ts';
import { Fragment, h, useEffect, useSyncExternalStore } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';
import { isOn, useOn } from './settings.ts';

interface ModeRowProps {
  item: { description?: Node };
}

const ROWS = ['ChatModelChoiceRow', 'ChatModelBottomSheetItemContent'];

const REFRESH_MS = 60_000;
/** The most models Radiosonde takes in one request. */
const MAX_MODELS = 20;

/** Radiosonde's states, in the words the row shows. */
const STATES: Record<string, { label: string; color: Color } | undefined> = {
  OPERATIONAL: { label: '정상', color: 'green' },
  DEGRADED: { label: '저하', color: 'yellowStroke' },
  IMPACTED: { label: '나쁨', color: 'destructive' },
  CRITICAL: { label: '심각', color: 'destructive' },
  UNSTABLE: { label: '불안정', color: 'destructive' },
  INACTIVE: { label: '오프라인', color: 'lineGray2' },
};

/** What Crack calls a model that its description names by less than its name, from its release notice. */
const SHORT_NAMES: Record<string, string | undefined> = {
  'gemini-4-argon': 'Gemini 4',
};

const compact = (text: string) => text.toLowerCase().replace(/[\s-]/g, '');

/** Whether a compact description names a model, and not a longer name: "opus5.5" does not name Opus 5. */
function hasName(description: string, name: string): boolean {
  const at = description.indexOf(name);
  return at !== -1 && !/[a-z\d.]/.test(description.charAt(at + name.length));
}

/** Whether a mode's description names the model with this Radiosonde ID, such as "claude-opus-5.5". */
function namesModel(description: string, id: string): boolean {
  const text = compact(description);
  const short = SHORT_NAMES[id];
  return (
    hasName(text, compact(id.replace(/^claude-|-preview$/g, ''))) ||
    (short !== undefined && hasName(text, compact(short)))
  );
}

async function fetchStates(): Promise<Map<string, string>> {
  // One unknown name fails a whole request, so ask only for the models Radiosonde lists now.
  const models = await RadiosondeApi.listModels();
  const requests = [];
  for (let at = 0; at < models.length; at += MAX_MODELS) {
    requests.push(RadiosondeApi.bulkSimpleStatisticsOf(models.slice(at, at + MAX_MODELS)));
  }
  const answers = await Promise.all(requests);
  return new Map(
    answers.flatMap((answer) => [...answer].map(([id, { status }]) => [id, status] as const)),
  );
}

export function installModelStatus({ onCleanup, logger }: PalacePluginApi) {
  /** The last state read of each model by its Radiosonde ID. Empty while unknown. */
  let states: ReadonlyMap<string, string> = new Map();
  let askedAt = 0;
  const listeners = new Set<() => void>();

  function setStates(next: ReadonlyMap<string, string>) {
    states = next;
    listeners.forEach((listener) => listener());
  }

  /**
   * Asks again when it last asked over a minute ago. The last answer stays until a new one comes, so
   * it may be hours old when Radiosonde cannot be reached.
   */
  async function refresh() {
    const now = Date.now();
    if (now - askedAt < REFRESH_MS) {
      return;
    }
    askedAt = now;
    try {
      const next = await fetchStates();
      // Crack's fetch has no time limit, so a request may end after a later one.
      if (askedAt === now) {
        setStates(next);
      }
    } catch (error) {
      logger.warn(`Cannot read the models' status: ${errorMessage(error)}`);
    }
  }

  function subscribe(listener: () => void): PalaceUndo {
    listeners.add(listener);
    return () => void listeners.delete(listener);
  }

  /** The state of the model a description names, or undefined. */
  function stateOf(description: string): string | undefined {
    const id = [...states.keys()].find((model) => namesModel(description, model));
    return id === undefined ? undefined : states.get(id);
  }

  function Description({ text }: { text: string }): Node {
    const on = useOn('modelStatus');
    const state = STATES[useSyncExternalStore(subscribe, () => stateOf(text)) ?? ''];
    useEffect(() => {
      if (on) {
        void refresh();
      }
    }, [on]);
    if (!on || !state) {
      return text;
    }
    const { Typo } = crack();
    return (
      <Fragment>
        <Typo size="xs" weight="medium" leading="none" fontColor={state.color}>
          {`● ${state.label}`}
        </Typo>
        {` · ${text}`}
      </Fragment>
    );
  }

  onCleanup(
    getChat().onSend(() => {
      // Not returned, since the message would wait for it.
      if (isOn('modelStatus')) {
        void refresh();
      }
    }),
  );

  ROWS.forEach((name) =>
    onCleanup(
      palace.react.wrapComponent<Component<ModeRowProps>>(name, (Row) => {
        return function ModelStatusRow(props: ModeRowProps) {
          const { item } = props;
          const { description } = item;
          return typeof description === 'string'
            ? h(Row, {
                ...props,
                item: { ...item, description: <Description text={description} /> },
              })
            : h(Row, props);
        };
      }),
    ),
  );
}
