// 활동 > 현재 대화 상태: where each entry stands in this chat (cooldown, turns since it was last
// injected, how much it needs injecting again), and forgetting that for one entry or the whole chat.
import { resetSession, sessionRows } from '../../lore/session.ts';
import type { SessionRow } from '../../lore/session.ts';
import { chatKeyOf } from '../../types.ts';
import { crack } from '../../../../lib/crack.ts';
import { Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

/** One entry's state as lines. `decay` is whether entries lose relevance over turns. */
function sessionLines(row: SessionRow, decay: boolean): Array<string> {
  const lines = [row.cooldownLeft > 0 ? `쿨다운 ${row.cooldownLeft}턴 남음` : '쿨다운 완료'];
  if (decay) {
    lines.push(`망각: ${row.turnsSince}턴 경과 (재주입 점수: ${Math.round(100 * row.score)}%)`);
  }
  if (row.eventTurn) {
    lines.push(`사건: t${row.eventTurn}${row.gap === null ? '' : ` / gap ${row.gap}턴`}`);
  }
  if (row.entities.length) {
    lines.push(`엔티티: ${row.entities.join(', ')}`);
  }
  return lines;
}

function Session(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button, Divider, Typo, View } = crack();
  const chatKey = chatKeyOf(ui.chat.chatId);
  const active = app.store.db.entries
    .all()
    .some((entry) => app.state.isEntryEnabled(chatKey, entry));
  const rows = sessionRows(app.store, app.state, chatKey);
  const decay = app.store.settings.config.decayEnabled;
  return (
    <Fragment>
      <Section title={`현재 세션 상태 (턴: ${app.state.turn(chatKey)})`}>
        <Note text="이 채팅에서 로어가 언제 다시 주입될지 정하는 쿨다운과 재주입 점수. 로어, 로어팩, 실행 기록은 초기화해도 남음." />
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="세션 전체 초기화"
          onPress={async () => {
            if (
              !(await ui.confirm(
                '이 채팅방의 모든 쿨다운, 시간감쇠(망각) 점수 및 턴 수를 초기화할 것?',
                '초기화',
              ))
            ) {
              return;
            }
            resetSession(app.store, app.state, chatKey);
            ui.refresh();
          }}
        />
      </Section>
      <Section>
        {rows.length ? null : (
          <Note
            text={
              active ? '표시할 상태(쿨다운/점수)가 없습니다.' : '현재 활성화된 로어가 없습니다.'
            }
          />
        )}
        {rows.map((row, index) => (
          <Fragment key={row.id}>
            {index ? <Divider /> : null}
            <View row items="center" gap={12}>
              <View flex gap={2}>
                <Typo size="sm" weight="medium">{`[${row.type}] ${row.name}`}</Typo>
                {sessionLines(row, decay).map((line, lineIndex) => (
                  <Typo
                    key={lineIndex}
                    size="xs"
                    fontColor={
                      lineIndex === 0 && row.cooldownLeft > 0 ? 'destructive' : 'mutedForeground'
                    }
                  >
                    {line}
                  </Typo>
                ))}
              </View>
              <Button
                variant="outline"
                size="small"
                label="리셋"
                onPress={() => {
                  app.state.forgetEntry(chatKey, row.id);
                  ui.refresh();
                }}
              />
            </View>
          </Fragment>
        ))}
      </Section>
    </Fragment>
  );
}

export const sessionScreen: Screen = { title: '현재 대화 상태', body: Session };
