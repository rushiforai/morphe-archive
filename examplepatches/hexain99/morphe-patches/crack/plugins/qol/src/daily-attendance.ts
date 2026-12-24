// Checks in for the daily attendance crackers when the user opens Crack or comes back to it.
//
// In Crack:
//   - The 출석하기 button of the Cracker shop's free tab (useAttendance, module 6926) posts to
//     /attendance on ApiInstance.CrackCash (module 1841). A GET of the same path answers with
//     `attendanceStatus`: NOT_ATTENDED, ATTENDED, or ATTENDED_BY_ANOTHER_ACCOUNT.
//   - A day of attendance starts at midnight in Korea.
//   - An account that never verified its identity gets an error with the code
//     PASS_VERIFICATION_REQUIRED, for which the button opens the verification screen.
//   - useCurrentUserStore (module 1725) holds the signed-in user, or null. Crack sets it at launch
//     and login once the API client has the user's token.
//   - The shop reads the status and the balance through react-query, under keys that start with
//     '@superChat', from the client module 3893 exports as `queryClient`.
//
// The feature asks for the status first and checks in only on NOT_ATTENDED. Once a day is settled for
// a user it asks nothing more until the next day; after an error it tries again the next time the
// app comes to the foreground.
import type { QueryClient } from '@tanstack/query-core';
import type { StoreApi } from 'zustand';
import { showToast } from '../../lib/crack.ts';
import { native } from '../../lib/react.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';
import { isOn, onChange } from './settings.ts';

const PATH = '/attendance';
const KOREA_OFFSET_MS = 9 * 60 * 60 * 1000;

interface ApiModule {
  ApiInstance: {
    CrackCash: {
      get(path: string): Promise<{ attendanceStatus?: string } | undefined>;
      post(path: string): Promise<unknown>;
    };
  };
}

type CurrentUserStore = StoreApi<{ currentUser: { id: string } | null }>;

function koreanDay(): string {
  return new Date(Date.now() + KOREA_OFFSET_MS).toISOString().slice(0, 10);
}

/** Whether Crack's API refused because the user has yet to verify their identity. */
function needsVerification(error: unknown): boolean {
  const metadata = isRecord(error) ? error.metadata : undefined;
  const response = isRecord(metadata) ? metadata.response : undefined;
  const data = isRecord(response) ? response.data : undefined;
  const codes = [response, data].map((value) => (isRecord(value) ? value.code : undefined));
  return codes.includes('PASS_VERIFICATION_REQUIRED');
}

/** Has the shop, when it is open, show the new status and balance. */
function refreshShop() {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<{ queryClient: QueryClient }>('queryClient'),
  );
  return exports?.queryClient.invalidateQueries({ queryKey: ['@superChat'] });
}

export function installDailyAttendance({ onCleanup, logger }: PalacePluginApi) {
  const { getModules, lookupModule, withProps } = palace.modules;
  let users: CurrentUserStore | undefined;
  /** The user and day that need no more requests. */
  let settled = '';
  let busy = false;

  async function checkIn() {
    const user = users?.getState().currentUser;
    if (!isOn('dailyAttendance') || !user || busy || native().AppState.currentState !== 'active') {
      return;
    }
    const today = `${user.id} ${koreanDay()}`;
    if (settled === today) {
      return;
    }
    busy = true;
    try {
      const [api] = lookupModule(withProps<ApiModule>('ApiInstance'));
      if (!api) {
        throw new Error("Crack's API module was not found");
      }
      const { CrackCash } = api.ApiInstance;
      const status = (await CrackCash.get(PATH))?.attendanceStatus;
      if (status === 'NOT_ATTENDED') {
        await CrackCash.post(PATH);
        showToast('출석 크래커를 받았어요', 'ok');
      }
      settled = today;
      logger.log(`Attendance was ${status}`);
      if (status === 'NOT_ATTENDED') {
        await refreshShop();
      }
    } catch (error) {
      if (needsVerification(error)) {
        settled = today;
        showToast(
          '출석체크에 본인인증이 필요해요 — 크래커 화면에서 출석하기를 눌러 인증해 주세요',
          'error',
        );
      }
      logger.warn(`Cannot check in: ${errorMessage(error)}`);
    } finally {
      busy = false;
    }
  }

  onCleanup(
    getModules(
      withProps<{ useCurrentUserStore: CurrentUserStore }>('useCurrentUserStore'),
      ({ useCurrentUserStore }) => {
        const attempt = () => void checkIn();
        users = useCurrentUserStore;
        onCleanup(users.subscribe(attempt));
        // Also when the stored settings have loaded, which may be after the user is signed in.
        onCleanup(onChange(attempt));
        const subscription = native().AppState.addEventListener('change', attempt);
        onCleanup(() => subscription.remove());
        attempt();
      },
      { max: 1 },
    ),
  );
}
