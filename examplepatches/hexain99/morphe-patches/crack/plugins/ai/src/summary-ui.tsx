// The rows the settings screens draw for the features that use the connections and for the
// session's usage, with summary.ts's wording.
import { crack } from '../../lib/crack.ts';
import { ItemRow, LinkRow, Note, Section } from '../../lib/kit.tsx';
import { Fragment, h, native } from '../../lib/react.ts';
import type { AiResolution } from './connections.ts';
import type { FeatureUse, RegisteredFeature } from './features.ts';
import {
  askerName,
  COVERAGE,
  featureDetails,
  featureName,
  REMOVAL_UNCHECKED,
  REMOVAL_UNUSED,
  removalOutcomes,
  removalTitle,
  usageLine,
} from './summary.ts';
import type { RemovalOutcome } from './summary.ts';
import { sumUsage, usageByModel } from './usage.ts';
import type { UsageRow } from './usage.ts';

/** A feature as a row, which opens its plugin's settings when they open without a chat. */
function FeatureRow(props: { use: FeatureUse }) {
  const { feature, resolution } = props.use;
  const open = feature.settings?.open;
  if (open) {
    return <LinkRow label={featureName(feature)} desc={featureDetails(props.use)} onPress={open} />;
  }
  return (
    <ItemRow
      label={featureName(feature)}
      desc={featureDetails(props.use)}
      tone={resolution.ok ? undefined : 'error'}
    />
  );
}

const NO_FEATURES = '이 연결을 쓰는 등록된 기능 없음.';

/** Under the connection's own rows: how many features it answers, as a row that opens their list. */
export function ConnectionFeaturesRow(props: {
  uses: ReadonlyArray<FeatureUse>;
  onPress: () => void;
}) {
  if (!props.uses.length) {
    return <Note text={NO_FEATURES} />;
  }
  return (
    <LinkRow
      label={`이 연결을 쓰는 기능 ${props.uses.length}개`}
      desc={props.uses.map((use) => featureName(use.feature)).join(', ')}
      onPress={props.onPress}
    />
  );
}

/** The features one connection answers, each opening its settings when they open without a chat. */
export function ConnectionFeatures(props: { name: string; uses: ReadonlyArray<FeatureUse> }) {
  return (
    <Section title={props.name}>
      <Note text={COVERAGE} />
      {props.uses.length ? null : <Note text={NO_FEATURES} />}
      {props.uses.map((use, index) => (
        <FeatureRow key={`${use.feature.plugin.id}/${use.feature.id}/${index}`} use={use} />
      ))}
    </Section>
  );
}

/** The features whose choice stands for no connection: none chosen yet, none to take, or one that is gone. */
export function UnconnectedFeatures(props: { uses: ReadonlyArray<FeatureUse> }) {
  if (!props.uses.length) {
    return null;
  }
  return (
    <Section title="연결이 없는 기능">
      <Note text="아래 기능은 연결을 고를 때까지 AI를 부르지 않음." />
      {props.uses.map((use, index) => (
        <FeatureRow key={`${use.feature.plugin.id}/${use.feature.id}/${index}`} use={use} />
      ))}
    </Section>
  );
}

function Outcome(props: { outcome: RemovalOutcome }) {
  const { Typo, View } = crack();
  const { outcome } = props;
  return (
    <View gap={8}>
      <View gap={2}>
        <Typo size="sm" weight="semibold">
          {outcome.title}
        </Typo>
        <Note text={outcome.note} />
      </View>
      <View bg="secondary" rounded={8} p={12} gap={8}>
        {outcome.plugins.map((group) => (
          <View key={group.plugin} gap={2}>
            <Typo size="xs" weight="medium" fontColor="mutedForeground">
              {group.plugin}
            </Typo>
            {group.features.map((label, index) => (
              <Typo key={index} size="sm">
                {label}
              </Typo>
            ))}
          </View>
        ))}
      </View>
    </View>
  );
}

const REMOVAL_CONTENT_HEIGHT = 420;

/** Asks before a connection is removed, naming the features that stop and those that move to another connection. */
export async function confirmRemoval(
  name: string,
  affected: ReadonlyArray<{ feature: RegisteredFeature; after: AiResolution }>,
): Promise<boolean> {
  const { View, showDialog } = crack();
  const { ScrollView } = native();
  const outcomes = removalOutcomes(affected);
  const answer = await showDialog({
    title: removalTitle(name),
    size: 'medium',
    children: outcomes.length ? (
      <ScrollView style={{ maxHeight: REMOVAL_CONTENT_HEIGHT }}>
        <View gap={20}>
          {outcomes.map((outcome) => (
            <Outcome key={outcome.title} outcome={outcome} />
          ))}
        </View>
      </ScrollView>
    ) : undefined,
    description: outcomes.length ? REMOVAL_UNCHECKED : REMOVAL_UNUSED,
    descriptionAlign: 'left',
    primaryLabel: '삭제하기',
    secondaryLabel: '취소',
    backdropDismiss: false,
  });
  return answer === 'primary';
}

/** The session's usage: each connection and model with its totals, and under them what each feature asked for. */
export function UsageContent(props: {
  rows: ReadonlyArray<UsageRow>;
  features: ReadonlyArray<RegisteredFeature>;
}) {
  const { rows, features } = props;
  return (
    <Fragment>
      <Section>
        <Note text="앱을 시작한 뒤 AI 연결이 받은 응답의 합계. 실패한 시도의 응답도 포함하며, 앱을 끄면 지워짐. 횟수와 토큰 수만 세고 프롬프트, 답변, 채팅은 기록하지 않음. 비용은 제공자가 알려준 것만 더하고, 알려주지 않은 응답은 0으로 치지 않고 따로 셈." />
        {rows.length ? null : <Note text="아직 받은 응답 없음." />}
      </Section>
      {usageByModel(rows).map((group) => (
        <Section
          key={`${group[0].connection}/${group[0].model}`}
          title={`${group[0].name} · ${group[0].model}`}
        >
          <Note text={usageLine(sumUsage(group))} />
          {group.map((row) => (
            <Note
              key={`${row.plugin}/${row.feature}`}
              text={`${askerName(features, row)}: 응답 ${row.answers}회`}
            />
          ))}
        </Section>
      ))}
    </Fragment>
  );
}
