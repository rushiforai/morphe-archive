// The dropdown that chooses the tab, on the screen 편의 기능.
import { getQol } from '../../qol/src/api.ts';
import { SelectRow } from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { h } from '../../lib/react.ts';
import { useThirdTab } from './choice.ts';
import type { ThirdTab } from './choice.ts';

const OPTIONS: Array<Option<ThirdTab>> = [
  ['쿠지', 'kuji'],
  ['내 작품', 'myContent'],
  ['피드', 'feed'],
];

export function installSetting(
  choose: (tab: ThirdTab) => void,
  onCleanup: PalacePluginApi['onCleanup'],
) {
  const undo = getQol()?.addSetting('하단 탭', function ThirdTabSetting() {
    return (
      <SelectRow
        label="세 번째 탭"
        desc="하단의 채팅과 MY 사이에 놓을 탭입니다. 피드 탭은 팔로우한 모든 제작자의 피드를 모아 보여 줍니다."
        value={useThirdTab()}
        options={OPTIONS}
        onChange={choose}
      />
    );
  });
  if (undo) {
    onCleanup(undo);
  }
}
