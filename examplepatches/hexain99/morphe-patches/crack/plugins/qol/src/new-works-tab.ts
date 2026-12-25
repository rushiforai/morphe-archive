// Puts a 신작 tab, the new works of the creators the user follows, in place of the 좋아요 tab of
// Crack's notifications.
//
// In Crack, AlarmScreen (module 8674) draws a tab for each entry of ALARM_TABS (module 8676),
// and an entry's `key` is the `type` its list asks getAlarms (module 8679) for, 20 at a time, until a
// page has fewer. The server takes only the types system, like, comment, and follow, and refuses any
// other. It sends new works as `follow`, among feed posts and new followers, and only their text tells
// them apart. So the feature gives the tab a type of its own, and answers that type with the new works
// among the `follow` notifications.
import { defines } from '../../lib/modules.ts';
import { isFunction, isRecord } from '../../lib/util.ts';
import { isOn, onChange } from './settings.ts';

const NEW_WORKS = { key: 'newWorks', title: '신작' };

/** How many `follow` notifications to read at a time. The server gives at least this many. */
const FOLLOW_LIMIT = 200;

interface Alarm {
  push: { title: string; body: string };
}

interface AlarmPage {
  alarms: Array<Alarm>;
}

interface AlarmApi {
  getAlarms(query: { limit: number; page: number; type?: string }): Promise<AlarmPage>;
}

type AlarmTab = typeof NEW_WORKS;

const isAlarmTabs = (value: unknown) =>
  Array.isArray(value) && value.some((tab) => isRecord(tab) && tab.key === 'like');

/**
 * Whether a `follow` notification is about a new work: "팔로우한 …님의 새 스토리", or, as the server
 * worded it until December 2026, "내가 팔로우 하는 …님의 새로운 캐릭터가 올라왔어요".
 */
const isNewWork = ({ push }: Alarm) =>
  /^팔로우한 .+님의 새 /.test(push.title) ||
  /^내가 팔로우 하는 .+님의 새로운 .+ 올라왔어요$/.test(push.body);

/** One page of the new works. Reads from the newest notification each time, so any page can be asked again. */
async function newWorks(
  getAlarms: AlarmApi['getAlarms'],
  { limit, page }: { limit: number; page: number },
): Promise<AlarmPage> {
  const end = page * limit;
  const works: Array<Alarm> = [];
  for (let from = 1; works.length < end; from++) {
    const { alarms } = await getAlarms({ limit: FOLLOW_LIMIT, page: from, type: 'follow' });
    works.push(...alarms.filter(isNewWork));
    if (alarms.length < FOLLOW_LIMIT) {
      break;
    }
  }
  return { alarms: works.slice(end - limit, end) };
}

export function installNewWorksTab({ onCleanup, logger }: PalacePluginApi) {
  const { getModules } = palace.modules;

  onCleanup(
    getModules(
      defines<{ ALARM_TABS: Array<AlarmTab> }>({ ALARM_TABS: isAlarmTabs }),
      ({ ALARM_TABS: tabs }, id) => {
        const at = tabs.findIndex((tab) => tab.key === 'like');
        const likes = tabs[at];
        const update = () => void (tabs[at] = isOn('newWorksTab') ? NEW_WORKS : likes);
        update();
        onCleanup(() => void (tabs[at] = likes));
        onCleanup(onChange(update));
        logger.log(`Found the notification tabs in module ${id}`);
      },
      { max: 1 },
    ),
  );

  onCleanup(
    getModules(
      defines<AlarmApi>({ getAlarms: isFunction }),
      (exports) => {
        onCleanup(
          palace.patcher.instead(exports, 'getAlarms', ([query], getAlarms) =>
            query.type === NEW_WORKS.key ? newWorks(getAlarms, query) : getAlarms(query),
          ),
        );
      },
      { max: 1 },
    ),
  );
}
