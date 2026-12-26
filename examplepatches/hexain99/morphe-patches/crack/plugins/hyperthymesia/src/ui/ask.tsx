// The screen where the player asks about what a chat remembers: the questions with their answers,
// each with the memories it rests on to open, and a box to ask in. The questions are the asker's
// (ask/asker.ts), so an answer goes on being worked out while another screen is on top.
import { QUESTION_LIMIT } from '../ask/asker.ts';
import type { Exchange } from '../ask/asker.ts';
import type { App } from '../app.ts';
import { SETTINGS_PLACE } from '../../../ai/src/api.ts';
import { crack, crackIcon, keyboardScreenLayout } from '../../../lib/crack.ts';
import type { IconProps } from '../../../lib/crack.ts';
import { ButtonRow, Note, Spinner } from '../../../lib/kit.tsx';
import {
  Fragment,
  h,
  native,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
} from '../../../lib/react.ts';
import type { Component } from '../../../lib/react.ts';
import { useVisits } from '../../../lib/screen.tsx';
import type { Navigation } from '../../../lib/screen.tsx';
import { errorMessage } from '../../../lib/util.ts';
import type { ScrollView } from 'react-native';

const INTRO =
  'AI가 이 채팅의 기억과 변경 기록, 기억을 배운 메시지를 찾아보고 답합니다. 기억을 바꾸지는 않습니다.';
const KEPT =
  '묻고 답한 내용은 스토리에 보내지 않고 기억으로 배우지도 않습니다. 앱을 닫으면 사라집니다.';
const NO_MEMORIES =
  '이 채팅에는 아직 기억이 없습니다. 대화에서 배우거나 규칙 모음을 켜면 물어볼 수 있습니다.';
const EXAMPLES = [
  '아직 지키지 않은 약속이 있어?',
  '등장인물들은 서로 어떤 사이야?',
  '최근에 바뀐 기억은 뭐야?',
];
/** How many of an answer's memories show before the player asks for the rest. */
const CITES = 5;
const PLACEHOLDER = '기억에 대해 물어보세요';

const SendIcon = crackIcon('arrowShortUpStroke');
const StopIcon = crackIcon('cancelStroke');
const ClearIcon = crackIcon('trashStroke');

/** What the model is doing, for the player, by the tool it called last. */
function doingOf(doing: Extract<Exchange, { state: 'asking' }>['doing']): string {
  switch (doing?.tool) {
    case 'search':
      return `‘${doing.query}’ 찾는 중`;
    case 'list':
    case 'read':
      return '기억을 읽는 중';
    case 'messages':
      return '기억을 배운 메시지를 읽는 중';
    case 'history':
    case 'changes':
      return '변경 기록을 보는 중';
    default:
      return '생각하는 중';
  }
}

function RoundButton(props: {
  icon: Component<IconProps>;
  label: string;
  variant: 'primary' | 'plain';
  disabled?: boolean;
  onPress: () => void;
}) {
  const { Button, IconButton, ThemedIcon } = crack();
  const { icon, label, variant, disabled, onPress } = props;
  return IconButton && ThemedIcon ? (
    <IconButton
      variant={variant}
      size="medium"
      Icon={<ThemedIcon icon={icon} />}
      accessibilityLabel={label}
      disabled={disabled}
      onPress={onPress}
    />
  ) : (
    <Button variant={variant} size="default" label={label} disabled={disabled} onPress={onPress} />
  );
}

/** What became of a question, under it. */
function Outcome(props: {
  exchange: Exchange;
  /** Whether another question can be asked now. */
  free: boolean;
  onOpen: (nodeId: string) => void;
  onRetry: () => void;
}) {
  const { Button, Pressable, Typo, View } = crack();
  const { exchange } = props;
  const [all, setAll] = useState(false);
  if (exchange.state === 'asking') {
    return (
      <View row items="center" gap={8}>
        <Spinner />
        <View flex>
          <Note text={doingOf(exchange.doing)} />
        </View>
      </View>
    );
  }
  if (exchange.state !== 'answered') {
    return (
      <Fragment>
        <Note
          text={
            exchange.state === 'stopped' ? '멈췄습니다.' : `답을 받지 못했습니다: ${exchange.why}`
          }
          tone={exchange.state === 'failed' ? 'error' : undefined}
        />
        <ButtonRow>
          <Button
            variant="outline"
            size="small"
            label="다시 묻기"
            disabled={!props.free}
            onPress={props.onRetry}
          />
        </ButtonRow>
      </Fragment>
    );
  }
  return (
    <Fragment>
      <Typo size="sm">{exchange.text}</Typo>
      {exchange.cutOff ? <Note text="답이 길이 제한으로 잘렸습니다." tone="error" /> : null}
      {exchange.cites.length ? (
        <View bg="secondary" rounded={12} ph={14} pv={8}>
          <Note text="근거로 든 기억" />
          {(all ? exchange.cites : exchange.cites.slice(0, CITES)).map(
            ({ nodeId, title }, index) => (
              <Pressable
                key={nodeId}
                row
                items="center"
                gap={8}
                pv={8}
                pressedEffect
                accessibilityRole="button"
                accessibilityLabel={`${title} 기억 열기`}
                onPress={() => props.onOpen(nodeId)}
              >
                <Typo size="xs" fontColor="mutedForeground">{`[${index + 1}]`}</Typo>
                <View flex>
                  <Typo size="sm" weight="medium" numberOfLines={1}>
                    {title}
                  </Typo>
                </View>
                <Typo size="sm" fontColor="mutedForeground">
                  ›
                </Typo>
              </Pressable>
            ),
          )}
          {!all && exchange.cites.length > CITES ? (
            <ButtonRow>
              <Button
                variant="outline"
                size="small"
                label={`${exchange.cites.length - CITES}개 더 보기`}
                onPress={() => setAll(true)}
              />
            </ButtonRow>
          ) : null}
        </View>
      ) : (
        <Note text="근거로 든 기억이 없습니다." />
      )}
    </Fragment>
  );
}

/** Why nothing can be asked now, or null, with the connection's name and model when it can. */
function readiness(app: App): { lacks: string } | { asks: string } {
  const connections = app.ai?.connections() || [];
  const model = app.learning.model();
  const connection = model && connections.find((each) => each.id === model.credential);
  if (!connections.length) {
    return {
      lacks: `AI 연결이 없습니다. ${SETTINGS_PLACE}에서 추가하고 공통 설정의 AI 학습에서 고르면 물어볼 수 있습니다.`,
    };
  }
  if (!model) {
    return {
      lacks: 'AI 연결을 아직 고르지 않았습니다. 공통 설정의 AI 학습에서 고르면 물어볼 수 있습니다.',
    };
  }
  if (!connection) {
    return { lacks: '고른 AI 연결이 없습니다. 공통 설정의 AI 학습에서 다시 골라 주세요.' };
  }
  const reason = connection.availability.generate;
  return reason
    ? { lacks: `${connection.name}: ${reason}` }
    : { asks: `${connection.name} · ${model.model || connection.defaultModel || '기본 모델'}` };
}

export function Ask(props: {
  app: App;
  chatId: string;
  title: string;
  navigation: Navigation;
  /** Opens a memory by its node. */
  onOpen: (nodeId: string) => void;
  /** Opens where the connection is chosen. */
  onSettings: () => void;
}) {
  const { app, chatId, navigation } = props;
  const { asker } = app;
  const { Button, Divider, NavigationHeader, Pressable, TextField, Typo, View } = crack();
  const { ScrollView } = native();
  const Layout = keyboardScreenLayout();
  const visits = useVisits(navigation);
  const [text, setText] = useState('');
  /** How many memories there are to ask about, or why they cannot be read. Null until they were read. */
  const [stored, setStored] = useState<number | string | null>(null);
  const scroll = useRef<ScrollView | null>(null);
  /** The questions the list last scrolled down for, so that showing more memories leaves it in place. */
  const followed = useRef<ReadonlyArray<Exchange> | null>(null);
  const exchanges = useSyncExternalStore(
    (onChange) => asker?.onChange(onChange) || (() => {}),
    () => asker?.of(chatId),
  );
  useSyncExternalStore(
    (onChange) => app.learning.onChange(onChange),
    () => app.learning.model(),
  );
  useEffect(() => {
    let shown = true;
    Promise.all([app.view(chatId), app.learning.loaded, app.ai?.ready]).then(
      ([{ rows }]) => shown && setStored(rows.length),
      (error: unknown) => shown && setStored(`기억을 읽지 못했습니다: ${errorMessage(error)}`),
    );
    return () => {
      shown = false;
    };
  }, [visits]);
  if (!asker || !exchanges) {
    return null;
  }
  const ready = readiness(app);
  const asking = exchanges.some((each) => each.state === 'asking');
  const lacks =
    stored === null
      ? null
      : 'lacks' in ready
        ? ready.lacks
        : typeof stored === 'string'
          ? stored
          : stored
            ? null
            : NO_MEMORIES;
  const free = stored !== null && !lacks && !asking;
  const send = () => {
    asker.ask(chatId, text);
    setText('');
  };
  return (
    <Layout>
      <NavigationHeader
        variant="modal"
        title={props.title}
        divider
        onBackPress={() => navigation.goBack()}
        RightSlot={
          exchanges.length ? (
            <RoundButton
              icon={ClearIcon}
              label="대화 지우기"
              variant="plain"
              onPress={() => asker.clear(chatId)}
            />
          ) : undefined
        }
      />
      <ScrollView
        ref={scroll}
        style={{ flex: 1 }}
        keyboardShouldPersistTaps="handled"
        contentContainerStyle={{ padding: 20, gap: 24 }}
        onContentSizeChange={() => {
          if (exchanges.length && followed.current !== exchanges) {
            followed.current = exchanges;
            scroll.current?.scrollToEnd({ animated: true });
          }
        }}
      >
        {exchanges.length ? null : (
          <View gap={12}>
            <Typo size="sm">{INTRO}</Typo>
            <Note text={KEPT} />
            {'asks' in ready && stored !== null ? (
              <Note
                text={`${ready.asks}에 묻습니다. AI가 답을 끝낼 때까지 요청 횟수 제한 없이 찾아보므로 그 연결의 요금이나 한도가 더 쓰일 수 있습니다. 멈추기를 누르면 중단합니다.`}
              />
            ) : null}
            {free
              ? EXAMPLES.map((example) => (
                  <Pressable
                    key={example}
                    border
                    rounded={12}
                    ph={14}
                    pv={10}
                    pressedEffect
                    accessibilityRole="button"
                    accessibilityLabel={example}
                    onPress={() => setText(example)}
                  >
                    <Typo size="sm">{example}</Typo>
                  </Pressable>
                ))
              : null}
          </View>
        )}
        {exchanges.map((exchange) => (
          <View key={exchange.id} gap={12}>
            <View row justify="end">
              <View bg="secondary" rounded={16} ph={14} pv={10} style={{ maxWidth: '85%' }}>
                <Typo size="sm">{exchange.question}</Typo>
              </View>
            </View>
            <Outcome
              exchange={exchange}
              free={free}
              onOpen={props.onOpen}
              onRetry={() => asker.retry(chatId, exchange.id)}
            />
          </View>
        ))}
      </ScrollView>
      <Divider />
      {lacks && !asking ? (
        <View ph={20} pv={12} gap={8}>
          <Note text={lacks} />
          {'lacks' in ready ? (
            <ButtonRow>
              <Button
                variant="outline"
                size="small"
                label="공통 설정 열기"
                onPress={props.onSettings}
              />
            </ButtonRow>
          ) : null}
        </View>
      ) : (
        <View row items="end" gap={8} ph={16} pv={10}>
          <View flex>
            <TextField
              value={text}
              placeholder={PLACEHOLDER}
              minHeight={40}
              textInputProps={{
                accessibilityLabel: PLACEHOLDER,
                multiline: true,
                maxLength: QUESTION_LIMIT,
                style: { maxHeight: 120 },
              }}
              onChangeText={setText}
            />
          </View>
          <View pb={6}>
            {asking ? (
              <RoundButton
                icon={StopIcon}
                label="멈추기"
                variant="primary"
                onPress={() => asker.stop(chatId)}
              />
            ) : (
              <RoundButton
                icon={SendIcon}
                label="묻기"
                variant="primary"
                disabled={!free || !text.trim()}
                onPress={send}
              />
            )}
          </View>
        </View>
      )}
    </Layout>
  );
}
