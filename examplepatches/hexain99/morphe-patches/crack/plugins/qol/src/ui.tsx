// A row in Crack's settings that opens a screen with a switch for each feature, and the settings other
// plugins added to it.
import { crack } from '../../lib/crack.ts';
import { Section } from '../../lib/kit.tsx';
import { h } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import type { SectionTitle } from './api.ts';
import { useOn } from './settings.ts';
import type { Feature } from './settings.ts';

const TITLE = '편의 기능';

type SetOn = (feature: Feature, on: boolean) => void;

interface FeatureText {
  feature: Feature;
  label: string;
  desc: string;
}

const GROUPS: Array<{ title: SectionTitle; features: Array<FeatureText> }> = [
  {
    title: '하단 탭',
    features: [
      {
        feature: 'homeSwitch',
        label: '홈 탭 전환 막기',
        desc: '홈 탭을 다시 눌러도 스토리 홈과 캐릭터 홈이 바뀌지 않습니다.',
      },
    ],
  },
  {
    title: '스토리 페이지',
    features: [
      {
        feature: 'unsafetyBadge',
        label: '언세이프티 배지 표시',
        desc: '언세이프티 스토리의 썸네일과 정보 탭의 스토리 목록에 방패 배지를 표시합니다.',
      },
      {
        feature: 'thumbnailPreview',
        label: '썸네일 크게 보기',
        desc: '스토리나 캐릭터 페이지의 썸네일을 누르면 원본 크기로 엽니다.',
      },
      {
        feature: 'swipeTabs',
        label: '밀어서 탭 넘기기',
        desc: '스토리나 캐릭터 페이지의 내용을 좌우로 밀면 옆 탭으로 넘어갑니다.',
      },
      {
        feature: 'hideKujiRequest',
        label: '쿠지 요청 버튼 숨기기',
        desc: '스토리 페이지 아래의 쿠지 오픈 요청 버튼과 말풍선을 숨깁니다. 이미 쿠지가 있는 스토리의 쿠지 버튼은 그대로 표시됩니다.',
      },
    ],
  },
  {
    title: '채팅',
    features: [
      {
        feature: 'modelStatus',
        label: '대화 모드에 모델 상태 표시',
        desc: '대화 모드를 고를 때 모델의 현재 상태를 표시합니다. IGX Radiosonde(rs.igx.kr)가 모델 제공사의 API를 측정한 참고용 정보로, 크랙에서의 상태와 다를 수 있습니다. 모델이 공개되지 않은 모드에는 표시되지 않습니다.',
      },
      {
        feature: 'hideDefaultChatSets',
        label: '기본 대화 세트 숨기기',
        desc: '크랙이 만든 기본 대화 세트를 대화 모드 선택 창과 대화 세트 관리에서 숨깁니다. 직접 만든 세트는 그대로 표시됩니다.',
      },
      {
        feature: 'hideChatSets',
        label: '모든 대화 세트 숨기기',
        desc: '대화 모드 선택 창과 채팅방 설정에서 직접 만든 세트까지 모든 대화 세트를 숨깁니다. 이미 세트를 적용한 채팅은 대화 모드를 고를 때까지 그 세트를 계속 사용합니다.',
      },
      {
        feature: 'svgParams',
        label: '이미지 쿼리 파라미터 편집',
        desc: '채팅에서 주소에 쿼리 파라미터가 두 개 이상 있는 이미지를 길게 누르면 그 값을 바꿀 수 있습니다. 바꾼 주소는 메시지에 저장됩니다.',
      },
      {
        feature: 'composerGuard',
        label: '입력창 주변 잘못 눌림 막기',
        desc: '스토리 채팅에서 입력창 주변의 빈 곳을 눌러도 뒤에 있는 추천 답변이 전송되지 않습니다.',
      },
    ],
  },
  {
    title: '앱',
    features: [
      {
        feature: 'scrolledPress',
        label: '스크롤한 뒤에도 탭 눌리게 하기',
        desc: '제작자 프로필의 작품, 시리즈, 피드 탭처럼 스크롤한 뒤에 버튼이 눌리지 않는 문제를 고칩니다.',
      },
      {
        feature: 'newWorksTab',
        label: '좋아요 알림 대신 신작 알림',
        desc: '알림의 좋아요 탭 자리에 팔로우한 제작자의 신작 알림을 모은 신작 탭을 놓습니다.',
      },
      {
        feature: 'dailyAttendance',
        label: '자동 출석체크',
        desc: '크랙을 열 때 하루 한 번 출석체크를 하고 무료 크래커를 받습니다. 자동으로 받은 크래커는 취소되거나 계정이 제재될 수 있습니다.',
      },
      {
        feature: 'seasonalIcons',
        label: '시즌 앱 아이콘 막기',
        desc: '크리스마스나 핼러윈에도 기본 앱 아이콘을 유지합니다. 바꾼 설정은 앱을 다시 시작하면 적용됩니다.',
      },
    ],
  },
];

/** The settings other plugins added, in the order they came. */
const added = new Set<{ section: SectionTitle; Setting: Component<object> }>();

export function addSetting(section: SectionTitle, Setting: Component<object>): PalaceUndo {
  const setting = { section, Setting };
  added.add(setting);
  return () => void added.delete(setting);
}

function FeatureSwitch(props: FeatureText & { setOn: SetOn }) {
  const { Switch } = crack();
  const on = useOn(props.feature);
  return (
    <Switch
      label={props.label}
      description={props.desc}
      value={on}
      onValueChange={(next) => props.setOn(props.feature, next)}
    />
  );
}

export function installSettingsUi(setOn: SetOn, onCleanup: PalacePluginApi['onCleanup']) {
  const screen = defineScreen('qol/settings', (props: ScreenProps<undefined>) => (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      {GROUPS.map((group) => (
        <Section key={group.title} title={group.title}>
          {group.features.map((text) => (
            <FeatureSwitch key={text.feature} {...text} setOn={setOn} />
          ))}
          {[...added]
            .filter(({ section }) => section === group.title)
            .map(({ Setting }, at) => (
              <Setting key={at} />
            ))}
        </Section>
      ))}
    </ScreenPage>
  ));
  onCleanup(screen.register());
  onCleanup(registerSettingRow(TITLE, () => screen.open()));
}
