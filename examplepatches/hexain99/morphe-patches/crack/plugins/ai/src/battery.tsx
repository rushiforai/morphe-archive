import { crack } from '../../lib/crack.ts';
import { ButtonRow, Note, Section } from '../../lib/kit.tsx';
import { h, native, useEffect, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';

export const BATTERY_TITLE = '배터리 최적화 해제';

/** A hook: whether Android exempts the app from battery optimization, read again whenever the app comes back. */
export function useBatteryExempt(): boolean {
  const { AppState } = native();
  const [exempt, setExempt] = useState(() => palace.native.ignoresBatteryOptimizations());
  useEffect(() => {
    const subscription = AppState.addEventListener('change', (state) => {
      if (state === 'active') {
        setExempt(palace.native.ignoresBatteryOptimizations());
      }
    });
    return () => subscription.remove();
  }, []);
  return exempt;
}

function BatteryScreen(props: { navigation: Navigation }) {
  const { Button } = crack();
  const { Linking } = native();
  const exempt = useBatteryExempt();
  const [problem, setProblem] = useState('');

  function request() {
    setProblem('');
    try {
      palace.native.requestIgnoreBatteryOptimizations();
    } catch (error) {
      setProblem(`설정 화면을 열지 못함: ${errorMessage(error)}`);
    }
  }

  return (
    <ScreenPage title={BATTERY_TITLE} navigation={props.navigation}>
      <Section>
        <Note text="AI 응답 대기처럼 시간이 걸리는 작업은 앱을 나가도 알림을 띄운 채 계속 진행됨. 하지만 배터리 최적화가 켜져 있으면 안드로이드가 앱을 멈춰 작업이 끊길 수 있음." />
        {exempt ? (
          <Note text="이 앱은 배터리 최적화에서 제외되어 있음." tone="ok" />
        ) : (
          <Note
            text="이 앱에 배터리 최적화가 켜져 있음. 아래 버튼을 누르고 '허용'을 고를 것."
            tone="error"
          />
        )}
        {exempt ? null : (
          <ButtonRow>
            <Button label={BATTERY_TITLE} size="small" onPress={request} />
          </ButtonRow>
        )}
        {problem ? <Note text={problem} tone="error" /> : null}
      </Section>
      <Section title="제조사 절전 기능">
        <Note text="삼성, 샤오미 등 일부 휴대폰은 자체 절전 기능이 따로 있음. 앱 정보의 배터리 항목에서 '제한 없음'을 고르고, 절전 앱·초절전 앱 목록에서 이 앱을 빼고, 자동 시작이나 백그라운드 실행을 허용할 것." />
        <ButtonRow>
          <Button
            label="앱 정보 열기"
            variant="outline"
            size="small"
            onPress={() => void Linking.openSettings()}
          />
        </ButtonRow>
      </Section>
    </ScreenPage>
  );
}

export const batteryScreen = defineScreen('ai/battery', (props) => (
  <BatteryScreen navigation={props.navigation} />
));
