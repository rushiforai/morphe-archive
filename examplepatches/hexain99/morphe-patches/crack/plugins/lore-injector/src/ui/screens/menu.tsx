// The first screen: where each part of the settings is. Grouped as the userscript groups its menu.
import { LinkRow, Section } from '../../../../lib/kit.tsx';
import { Fragment, h } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';
import { apiScreen } from './api.tsx';
import { backupScreen } from './backup.tsx';
import { consolidateScreen } from './consolidate.tsx';
import { extractScreen } from './extract.tsx';
import { homeScreen } from './home.tsx';
import { importScreen } from './import.tsx';
import { logScreen } from './log.tsx';
import { loreScreen } from './lore.tsx';
import { packsScreen } from './packs.tsx';
import { refinerScreen } from './refiner.tsx';
import { sessionScreen } from './session.tsx';
import { snapshotsScreen } from './snapshots.tsx';

const GROUPS: Array<{
  title?: string;
  rows: Array<{ label: string; desc?: string; screen: Screen }>;
}> = [
  {
    rows: [
      { label: '홈/주입 설정', desc: '현재 상태, 빠른 설정, 검색과 주입 방식', screen: homeScreen },
    ],
  },
  {
    title: '로어 관리',
    rows: [
      { label: '목록', desc: '저장된 로어 보기, 수정, 켜고 끄기', screen: loreScreen },
      {
        label: '로어팩 관리',
        desc: '채팅에서 쓸 로어팩 선택, 검색 준비, 내보내기, 삭제',
        screen: packsScreen,
      },
      {
        label: '로어팩 가져오기',
        desc: 'JSON 파일이나 직접 입력으로 로어팩 만들기, 로어 추가',
        screen: importScreen(),
      },
      {
        label: '중복 정리',
        desc: '비슷한 로어를 골라 AI로 하나로 병합, 직전 병합 취소',
        screen: consolidateScreen,
      },
      {
        label: '복원 지점',
        desc: '추출 전 자동 저장된 로어팩 상태 보기, 복원, 삭제',
        screen: snapshotsScreen,
      },
    ],
  },
  {
    rows: [
      {
        label: '로어 추출/변환',
        desc: '자동 추출 주기와 항목, 지금 추출, 전체 대화 추출, 과거 장면 불러오기 판단',
        screen: extractScreen,
      },
    ],
  },
  {
    rows: [
      {
        label: 'AI 응답 교정',
        desc: 'AI 응답을 로어로 검수하고 교정, 지금 검수',
        screen: refinerScreen,
      },
    ],
  },
  { rows: [{ label: '백업', desc: '서버 동기화, 로컬 데이터 삭제', screen: backupScreen }] },
  {
    title: 'API 설정',
    rows: [
      { label: 'API 및 모델', desc: '사용할 연결, 기능별 모델과 추론 강도', screen: apiScreen },
    ],
  },
  {
    title: '활동',
    rows: [
      { label: '실행 기록', desc: '주입 기록, 추출 기록, 교정 기록, API 비용', screen: logScreen },
      {
        label: '현재 대화 상태',
        desc: '로어별 쿨다운과 재주입 점수, 세션 초기화',
        screen: sessionScreen,
      },
    ],
  },
];

function Menu(props: { ui: Ui }) {
  const { ui } = props;
  return (
    <Fragment>
      {GROUPS.map((group, index) => (
        <Section key={group.title || index} title={group.title}>
          {group.rows.map((row) => (
            <LinkRow
              key={row.label}
              label={row.label}
              desc={row.desc}
              onPress={() => ui.open(row.screen)}
            />
          ))}
        </Section>
      ))}
    </Fragment>
  );
}

export const menuScreen: Screen = { title: '로어 인젝터', body: Menu };
