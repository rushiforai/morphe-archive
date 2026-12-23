// 로어 관리 > 로어팩 가져오기: lore from a JSON file or typed JSON, into a new pack or one that exists,
// without a model. The pack goes on for the chat, as in the userscript.
import { importPack } from '../../lore/library.ts';
import { chatKeyOf } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, Note, Section, TextRow } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

const EXAMPLE =
  '[{"name":"이름","triggers":["키워드"],"type":"character","summary":{"full":"설명"}}]';

/** The screen, with the pack name filled in when it is opened from that pack. */
export function importScreen(packName = ''): Screen {
  function Import(props: { ui: Ui }) {
    const { ui } = props;
    const { app } = ui;
    const { Button } = crack();
    const [name, setName] = useState(packName);
    const [json, setJson] = useState('');
    const [busy, setBusy] = useState(false);

    /** Imports what `text` holds into the pack named, or `fallback` when no name was typed. */
    function run(text: string, fallback: string): boolean {
      try {
        const report = importPack(app.store, JSON.parse(text), name.trim() || fallback);
        app.state.setPackEnabled(chatKeyOf(ui.chat.chatId), report.packName, true);
        ui.alert(
          `로어팩 가져오기 완료: ${report.total}개 처리 / 새로 추가 ${report.added}개 / 갱신 ${report.updated}개`,
        );
        return true;
      } catch (error) {
        ui.alert(`로어팩 가져오기 실패: ${errorMessage(error)}`);
        return false;
      }
    }

    async function fromFile() {
      if (!app.userFiles) {
        return;
      }
      setBusy(true);
      try {
        const file = await app.userFiles.openText();
        if (file) {
          run(file.text, file.name.replace(/\.json$/i, ''));
        }
      } catch (error) {
        ui.alert(`로어팩 가져오기 실패: ${errorMessage(error)}`);
      }
      setBusy(false);
    }

    return (
      <Fragment>
        <Section>
          <Note text="입력한 이름의 로어팩이 없으면 새로 만듭니다. 이미 있으면 같은 이름의 로어는 가져온 내용으로 갱신하고, 새로운 로어는 기존 팩에 추가한 뒤 현재 채팅에서 켭니다." />
          <TextRow
            label="저장할 로어팩 이름"
            placeholder="비워 두면 파일 이름 또는 '수동 추가' 사용"
            value={name}
            onChange={setName}
          />
          {app.userFiles ? (
            <ButtonRow>
              <Button
                variant="primary"
                size="default"
                label={busy ? '가져오는 중...' : '로어 JSON 파일 선택'}
                disabled={busy}
                onPress={() => void fromFile()}
              />
            </ButtonRow>
          ) : null}
        </Section>
        <Section title="JSON 직접 입력">
          <Note text="로어 하나는 JSON 객체 하나, 여러 개는 배열로 입력합니다. 로어팩 이름을 비워 두면 '수동 추가' 팩에 저장합니다." />
          <TextRow multiline placeholder={EXAMPLE} value={json} onChange={setJson} />
          <ButtonRow>
            <Button
              variant="primary"
              size="default"
              label="입력한 JSON 가져오기"
              onPress={() => {
                if (!json.trim()) {
                  ui.alert('가져올 JSON을 입력해 주세요.');
                } else if (run(json, '수동 추가')) {
                  setJson('');
                }
              }}
            />
          </ButtonRow>
        </Section>
      </Fragment>
    );
  }
  return { title: '로어팩 가져오기', body: Import };
}
