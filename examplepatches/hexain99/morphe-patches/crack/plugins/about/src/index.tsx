// The about page of Palace: a row "Palace 정보" among the rows of Crack's own settings list, which
// opens a screen listing the plugins in this build and the licenses of the open-source
// software they and Palace's extensions ship, Palace's own GPL first. build.mjs reads the license
// texts when it builds this plugin (palace:notices). A Crack whose components cannot be found gets
// no row.
import { NOTICES } from 'palace:notices';
import { crack } from '../../lib/crack.ts';
import { LinkRow, Note, Section } from '../../lib/kit.tsx';
import { Fragment, h, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';

const TITLE = 'Palace 정보';

/**
 * A license, a paragraph to a text: Android draws one very long text blank past a certain height,
 * which the GPL reaches. License files break their lines at about 72 columns, which on a phone
 * wraps every line twice, so a paragraph's lines are joined.
 */
function LicenseText(props: { text: string }) {
  const { Typo } = crack();
  return (
    <Fragment>
      {props.text.split(/\n\s*\n/).map((paragraph, index) => (
        <Typo key={index} size="xs" fontColor="mutedForeground">
          {paragraph.trim().replace(/\s*\n\s*/g, ' ')}
        </Typo>
      ))}
    </Fragment>
  );
}

function AboutScreen(props: ScreenProps<undefined>) {
  const { Typo, View } = crack();
  const [open, setOpen] = useState<string | null>(null);

  return (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      <Section>
        <Note text="Palace는 이 앱에 추가된 기능(플러그인)을 실행하는 런타임임. Palace는 GPL 3.0으로 배포되는 오픈소스 소프트웨어이며, Palace와 플러그인은 아래 오픈소스 라이브러리를 사용함." />
      </Section>
      <Section title="플러그인">
        {palace.plugins.list().map((plugin) => (
          <Typo key={plugin.id} size="sm">
            {plugin.stopped ? `${plugin.name} (중지됨)` : plugin.name}
          </Typo>
        ))}
      </Section>
      <Section title="오픈소스 라이선스">
        {NOTICES.map((notice) => {
          const label = notice.version ? `${notice.name} ${notice.version}` : notice.name;
          return (
            <View key={label} gap={12}>
              <LinkRow
                label={label}
                desc={notice.url ? `${notice.license} · ${notice.url}` : notice.license}
                expanded={open === label}
                onPress={() => setOpen(open === label ? null : label)}
              />
              {open === label ? <LicenseText text={notice.text} /> : null}
            </View>
          );
        })}
      </Section>
    </ScreenPage>
  );
}

const aboutScreen = defineScreen('about/about', AboutScreen);

palace.plugin({
  id: 'about',
  name: TITLE,

  init({ onCleanup }) {
    onCleanup(aboutScreen.register());
    onCleanup(registerSettingRow(TITLE, () => aboutScreen.open(), { after: '버전 정보' }));
  },
});
