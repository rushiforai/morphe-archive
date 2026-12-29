// The manager's screen: a row "플러그인 관리" among the rows of Crack's own settings list, which opens
// a screen. There the user enters a manifest's URL, reads what it offers and what
// installing a plugin means, approves it, and switches off or removes what is installed. A Crack
// whose components cannot be found gets no row, and its settings list stays as it is.
import { crack } from '../../lib/crack.ts';
import { ButtonRow, Note, Section, TextRow } from '../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import { errorMessage } from '../../lib/util.ts';
import type { Installed, Manager, Offer } from './manager.ts';
import { hostOf } from './manifest.ts';

const TITLE = '플러그인 관리';
/** The ai plugin's row; this row goes after it, or first without that plugin. */
const AFTER = 'AI 연결 설정';

const WARNING =
  '플러그인은 이 앱이 할 수 있는 모든 것을 할 수 있음: 로그인된 계정으로 대화하고 크래커를 쓰며, 앱에 저장된 API 키와 파일을 읽을 수 있음. 앱을 설치하는 것과 같으니 만든 사람을 믿을 수 있을 때만 설치할 것.';
const UPDATE_WARNING =
  '설치한 뒤에는 앱을 켤 때마다 이 주소를 확인하고, 새 버전이 있으면 묻지 않고 받아 다음 실행부터 적용함. 즉 이 주소의 주인은 나중에 플러그인을 바꿀 수 있음.';

/** What a manifest offers, for the user to approve: nothing is downloaded before "설치". */
function Review(props: {
  offer: Offer;
  busy: boolean;
  onInstall: () => void;
  onCancel: () => void;
}) {
  const { manifest, build, manifestUrl } = props.offer;
  const { Button, Typo } = crack();
  return (
    <Section title="설치할 플러그인">
      <Typo size="sm" weight="medium">{`${manifest.name} ${manifest.version}`}</Typo>
      {manifest.description ? <Note text={manifest.description} /> : null}
      <Note
        text={`ID: ${manifest.id}\n받는 곳: ${hostOf(build.url)}${build.size === undefined ? '' : ` (${Math.ceil(build.size / 1024)} KB)`}\n매니페스트: ${manifestUrl}${manifest.homepage ? `\n홈페이지: ${manifest.homepage}` : ''}`}
      />
      <Note text={`SHA-256: ${build.sha256}`} />
      <Note text={WARNING} tone="error" />
      <Note text={UPDATE_WARNING} tone="error" />
      <ButtonRow>
        <Button label="설치" size="small" loading={props.busy} onPress={props.onInstall} />
        <Button
          label="취소"
          variant="outline"
          size="small"
          disabled={props.busy}
          onPress={props.onCancel}
        />
      </ButtonRow>
    </Section>
  );
}

/** Where the user enters a manifest's URL, and the review of what it names. */
function AddPlugin(props: { manager: Manager }) {
  const { manager } = props;
  const { Button } = crack();
  const [url, setUrl] = useState('');
  const [offer, setOffer] = useState<Offer | null>(null);
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);

  async function act(action: () => Promise<void>) {
    setBusy(true);
    setResult(null);
    try {
      await action();
    } catch (error) {
      setResult({ text: errorMessage(error), ok: false });
    }
    setBusy(false);
  }

  const fetchOffer = () => act(async () => setOffer(await manager.offer(url)));
  const install = (approved: Offer) =>
    act(async () => {
      await manager.install(approved);
      setOffer(null);
      setUrl('');
      const { id, name } = approved.manifest;
      // Whether it runs is the plugin's own row to say, which follows the switch; this note stays.
      setResult({
        text: manager.running(id)
          ? `${name} 설치됨.`
          : `${name} 설치됨. 앱을 다시 시작하면 실행됨.`,
        ok: true,
      });
    });

  return (
    <Fragment>
      <Section title="플러그인 추가">
        <TextRow
          label="매니페스트 주소"
          placeholder="https://example.com/plugin.json"
          value={url}
          onChange={setUrl}
          disabled={busy || !!offer}
        />
        {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
        {offer ? null : (
          <ButtonRow>
            <Button
              label="불러오기"
              size="small"
              loading={busy}
              disabled={!url.trim()}
              onPress={() => void fetchOffer()}
            />
          </ButtonRow>
        )}
      </Section>
      {offer ? (
        <Review
          offer={offer}
          busy={busy}
          onInstall={() => void install(offer)}
          onCancel={() => setOffer(null)}
        />
      ) : null}
    </Fragment>
  );
}

function InstalledPlugin(props: {
  manager: Manager;
  plugin: Installed;
  confirm: (message: string) => Promise<boolean>;
}) {
  const { manager, plugin } = props;
  const { Button, Switch } = crack();
  const [busy, setBusy] = useState(false);
  const running = manager.running(plugin.id);
  const state = !plugin.enabled
    ? '꺼짐'
    : !running
      ? '실행되지 않음. 앱을 다시 시작하면 실행됨.'
      : manager.updated(plugin.id)
        ? '실행 중. 새 버전을 받았고 앱을 다시 시작하면 적용됨.'
        : '실행 중';

  async function act(action: () => Promise<void>) {
    setBusy(true);
    try {
      await action();
    } catch (error) {
      void crack().showDialog({
        title: TITLE,
        description: errorMessage(error),
        primaryLabel: '확인',
      });
    }
    setBusy(false);
  }

  async function remove() {
    if (
      await props.confirm(
        `[${plugin.name}] 플러그인을 삭제할까요? 플러그인이 저장한 데이터는 남음.`,
      )
    ) {
      await act(() => manager.remove(plugin.id));
    }
  }

  return (
    <Section title={`${plugin.name} ${plugin.version}`}>
      <Note
        text={`${hostOf(plugin.manifestUrl)} · ${state}`}
        tone={plugin.enabled && running ? 'ok' : undefined}
      />
      <Switch
        accessibilityLabel={`${plugin.name} 사용`}
        label="사용"
        value={plugin.enabled}
        disabled={busy}
        onValueChange={(enabled) => void act(() => manager.setEnabled(plugin.id, enabled))}
      />
      <ButtonRow>
        <Button
          label="삭제"
          variant="outline"
          size="small"
          disabled={busy}
          onPress={() => void remove()}
        />
      </ButtonRow>
    </Section>
  );
}

function ManagerScreen(props: { manager: Manager; navigation: Navigation }) {
  const { manager } = props;
  const { showDialog } = crack();
  const [, setTick] = useState(0);
  // The rows show the index as stored, which may only now have loaded, and what runs.
  useEffect(() => manager.onChange(() => setTick((tick) => tick + 1)), []);
  const installed = manager.installed();

  const confirm = async (message: string) =>
    (await showDialog({
      title: TITLE,
      description: message,
      primaryLabel: '삭제',
      secondaryLabel: '취소',
    })) === 'primary';

  return (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      <Section>
        <Note text="주소로 플러그인을 설치함. 플러그인의 매니페스트 주소를 입력하면 내용을 확인한 뒤 설치할 수 있고, 설치한 플러그인은 바로 실행되며 앱을 켤 때마다 실행되고, 그때 새 버전이 있는지 확인해 자동으로 업데이트함." />
        {installed.length ? null : <Note text="설치된 플러그인 없음." />}
      </Section>
      {installed.map((plugin) => (
        <InstalledPlugin key={plugin.id} manager={manager} plugin={plugin} confirm={confirm} />
      ))}
      <AddPlugin manager={manager} />
    </ScreenPage>
  );
}

/** Adds the screen, and the row that opens it to Crack's settings list. Returns the undo. */
export function installSettingsUi(manager: Manager): () => void {
  const screen = defineScreen('plugin-manager/plugins', (props) => (
    <ManagerScreen manager={manager} navigation={props.navigation} />
  ));
  const unregister = screen.register();
  const unwrap = registerSettingRow(TITLE, () => screen.open(), { after: AFTER });
  return () => {
    unwrap();
    unregister();
  };
}
