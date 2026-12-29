// The sections of a chat's screen where the player follows the chat's summary: they start one, look over
// and edit its draft, set its range, and put back the cards it replaced.
import type { Room } from '../../chat/src/api.ts';
import { crack, showToast } from '../../lib/crack.ts';
import { ButtonRow, Note, NumberRow, Section, TextRow } from '../../lib/kit.tsx';
import { h, useEffect, useState, useStored } from '../../lib/react.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { errorMessage, fileStamp } from '../../lib/util.ts';
import type { Backup } from './records.ts';
import { BODY_LIMITS, CARD_NAMES, problemsOf, TITLE_LIMIT } from './summary.ts';
import type { Card } from './summary.ts';
import type { Summarizer } from './summarizer.ts';

function CountRow(props: { disabled: boolean; onSet: (count: number) => void }) {
  const { Button } = crack();
  const [count, setCount] = useState(15);
  return [
    <NumberRow
      key="count"
      label="다음에 요약할 턴 수"
      value={count}
      min={1}
      max={999}
      onChange={setCount}
    />,
    <ButtonRow key="buttons">
      <Button
        label="이 턴 수로 지정"
        variant="outline"
        size="default"
        disabled={props.disabled}
        onPress={() => props.onSet(count)}
      />
      <Button
        label="지금부터 새로 세기"
        variant="outline"
        size="default"
        disabled={props.disabled}
        onPress={() => props.onSet(0)}
      />
    </ButtonRow>,
  ];
}

function CardEditor(props: { card: Card; onChange: (after: Card['after']) => void }) {
  const { View } = crack();
  const { card, onChange } = props;
  const label = `${CARD_NAMES[card.type]} ${card.key.toUpperCase()}`;
  const titled = card.type !== 'goal';
  const problems = problemsOf(card);
  const { title, summary } = card.after;
  return (
    <View gap={8}>
      {titled ? (
        <TextRow
          label={`${label} 제목`}
          value={title}
          onChange={(next) => onChange({ title: next.trim(), summary })}
        />
      ) : null}
      <TextRow
        label={`${label} 본문`}
        multiline
        value={summary}
        onChange={(next) => onChange({ title, summary: next.trim() })}
      />
      <Note
        text={[
          ...problems,
          `${titled ? `제목 ${title.length}/${TITLE_LIMIT} · ` : ''}본문 ${summary.length}/${BODY_LIMITS[card.type]}`,
        ].join('\n')}
        tone={problems.length ? 'error' : undefined}
      />
      <Note
        text={`교체 전 원문: ${card.before.title ? `${card.before.title}\n` : ''}${card.before.summary}`}
      />
    </View>
  );
}

const PHASES: Record<Backup['phase'], string> = {
  pending: '저장이 중단됨',
  complete: '교체함',
  restored: '원복함',
};

async function saveBackup(chatId: string, backup: Backup) {
  try {
    const place = await nativeUserFiles().saveText(
      `re-member-${fileStamp(new Date(backup.at))}.json`,
      JSON.stringify({ chatId, ...backup }, null, 2),
      'application/json',
    );
    showToast(`${place}에 저장했습니다.`, 'ok');
  } catch (error) {
    showToast(`백업을 저장하지 못했습니다 — ${errorMessage(error)}`, 'error');
  }
}

/** What the chat's summary is doing, the draft to look over, its range, and the backup. */
export function SummarySections(props: { summarizer: Summarizer; room: Room }) {
  const { Button } = crack();
  const { summarizer, room } = props;
  const { chatId } = room;
  const { status, busy, draft, backup } = useStored(summarizer, () => summarizer.state(chatId));
  useEffect(() => void summarizer.open(chatId), [chatId]);
  const idle = busy === null;
  return [
    <Section key="status" title="요약 상태">
      <Note
        text={status ? [status.title, status.detail].filter(Boolean).join('\n') : '알림 대기 중'}
        tone={status && status.tone !== 'plain' ? status.tone : undefined}
      />
      <ButtonRow>
        <Button
          label="감지 점검"
          variant="outline"
          size="default"
          disabled={!idle}
          onPress={() => void summarizer.check(room)}
        />
        <Button
          label="1회 초안"
          size="default"
          disabled={!idle}
          loading={busy === 'writing'}
          onPress={() => void summarizer.draft(room)}
        />
        {busy === 'reading' || busy === 'writing' ? (
          <Button
            label="중단"
            variant="outline"
            size="default"
            onPress={() => summarizer.stop(chatId)}
          />
        ) : null}
      </ButtonRow>
      <Note text="크랙이 요약한 뒤 다음 메시지를 보내기 전까지만 크래커 없이 바꿀 수 있어, 그때가 아니면 쓰지 않습니다. 저장하는 동안 보낸 메시지는 저장이 끝난 뒤 나갑니다." />
    </Section>,
    draft ? (
      <Section key="draft" title="검토할 초안">
        {draft.cards.map((card) => (
          <CardEditor
            key={card.key}
            card={card}
            onChange={(after) => summarizer.edit(chatId, card.key, after)}
          />
        ))}
        <ButtonRow>
          <Button
            label="이 내용으로 교체"
            size="default"
            disabled={!idle || draft.cards.some((card) => problemsOf(card).length > 0)}
            onPress={() => void summarizer.apply(room)}
          />
        </ButtonRow>
      </Section>
    ) : null,
    <Section key="range" title="요약 범위">
      <CountRow disabled={!idle} onSet={(count) => void summarizer.setCount(room, count)} />
      <Note text="최근 5턴은 언제나 다음 요약으로 미룹니다. 범위를 바꾸면 검토 중인 초안은 사라집니다." />
    </Section>,
    backup ? (
      <Section key="backup" title="교체 전 백업">
        <Note
          text={`${new Date(backup.at).toLocaleString()} · 카드 ${backup.cards.length}개 · ${PHASES[backup.phase]}`}
          tone={backup.phase === 'pending' ? 'error' : undefined}
        />
        <ButtonRow>
          <Button
            label="원복"
            variant="outline"
            size="default"
            disabled={!idle || backup.phase === 'restored'}
            onPress={() => void summarizer.restore(room)}
          />
          <Button
            label="백업 파일 저장"
            variant="outline"
            size="default"
            onPress={() => void saveBackup(chatId, backup)}
          />
        </ButtonRow>
      </Section>
    ) : null,
  ];
}
