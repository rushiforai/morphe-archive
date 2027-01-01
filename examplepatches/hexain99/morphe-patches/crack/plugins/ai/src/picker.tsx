// The picker: the rows with which a plugin's settings screen has its user choose a connection and a
// model. The running plugin hands them out (getAi()), so every screen lists the same connections and
// models, says the same about a choice that cannot be asked, and follows the user's edits of the
// connections. A row shows what its plugin gives it and reports each choice: it stores nothing, so a
// screen that keeps a draft saves as it did.
import { LinkRow, Note, NumberRow, SelectRow, SliderRow, TextRow } from '../../lib/kit.tsx';
import type { Option, OptionGroup } from '../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import type { Ai } from './api.ts';
import { connectionGroups, defaultModelOf, noneFor } from './connections.ts';
import type { AiChoice, AiConnection, AiModelsOf, AiOperation } from './connections.ts';
import type { Provider } from './credentials.ts';
import { defaultModel } from './models.ts';
import type { AiModel } from './models.ts';
import { CONNECTIONS_TITLE } from './place.ts';
import { effectiveReasoning } from './reasoning.ts';

/**
 * Whom a row's setting chooses: a choice a call can resolve, or `inherited`, the setting's "the same
 * as" another, which its plugin works out and gives the row as `inherited.choice`.
 */
export type AiPickerChoice = AiChoice | { kind: 'inherited' };

/** A setting's "the same as" another: what the option reads, and the choice it stands for now. */
export interface AiInherited {
  label: string;
  choice: AiChoice;
}

export interface AiConnectionRowProps {
  operation: AiOperation;
  /** What the plugin's settings hold. An `automatic` choice shows the connection a call would take. */
  choice: AiPickerChoice;
  /**
   * The user chose another: `inherited`, or a connection, which comes along. A plugin stores the
   * choice, and for the models it keeps on the connection asks `offeredModel`.
   */
  onChange: (choice: AiPickerChoice, connection?: AiConnection) => void;
  label: string;
  desc?: string;
  /** Offers "the same as" another setting. Without it the row offers connections only. */
  inherited?: AiInherited;
  /** Lists only the connections of these providers. */
  providers?: ReadonlyArray<Provider>;
  /** Why the choice cannot be asked, in the plugin's own words, where its rule says more than the connection does. */
  problem?: string;
  /** What the feature does while the choice cannot be asked, added to the reason. */
  consequence?: string;
}

export interface AiModelRowProps {
  operation: AiOperation;
  /** The choice of the connection the model is asked on, with what a setting inherits worked out. */
  connection: AiChoice;
  /** The model's name, or '' for none. */
  model: string;
  /** The user chose or typed another. `listed` is false for a typed name. */
  onChange: (model: string, listed: boolean) => void;
  label: string;
  desc?: string;
  /** What the choice of no model reads, for a setting whose empty value means a default. Without it there is no such choice. */
  defaultLabel?: string;
  /** The models the feature recommends, which their labels then say. */
  recommended?: ReadonlyArray<string>;
  /** Whether a name can be typed where the connection lists models. Where it lists none, the model is always typed. */
  typed?: boolean;
  placeholder?: string;
}

/** What a picker chooses: who answers, which model, and for a writing model how hard it thinks. */
export interface AiSelection {
  connection: AiPickerChoice;
  model: string;
  /** The reasoning value, for a selection that has one: the picker then has a slider of the model's values. */
  reasoning?: string;
  reasoningBudget?: number;
}

export interface AiModelPickerProps
  extends
    Pick<AiConnectionRowProps, 'operation' | 'inherited' | 'providers' | 'problem' | 'consequence'>,
    Pick<AiModelRowProps, 'recommended' | 'typed'> {
  selection: AiSelection;
  /**
   * The selection after the user's change, with the connection it now asks when there is one. After
   * a change of connection its model is one that connection can be asked for, and its reasoning one
   * the model takes.
   */
  onChange: (selection: AiSelection, connection?: AiConnection) => void;
  labels: {
    connection: string;
    connectionDesc?: string;
    model: string;
    modelDesc?: string;
    /** As `defaultLabel` of the model's row. */
    defaultModel?: string;
    modelPlaceholder?: string;
    /** Default "추론 강도". */
    reasoning?: string;
  };
  /** The screen draws `AiReasoningRow` elsewhere: the reasoning still follows the model, with no slider here. */
  reasoningElsewhere?: boolean;
}

export interface AiReasoningRowProps {
  /** A selection as a writing model's picker has it. The row draws nothing while its model takes no reasoning value or cannot be told. */
  selection: AiSelection;
  onChange: (selection: AiSelection) => void;
  /** Default "추론 강도". */
  label?: string;
}

/** The picker's components, as the running plugin hands them out. */
export interface AiPicker {
  /** A connection and its model in one selection, kept valid together. */
  AiModelPicker: Component<AiModelPickerProps>;
  /** The choice of a connection alone, for a screen that keeps several models on one connection, or none. */
  AiConnectionRow: Component<AiConnectionRowProps>;
  /** The choice of one model of a connection chosen elsewhere on the screen. */
  AiModelRow: Component<AiModelRowProps>;
  /** How hard the model of a selection chosen elsewhere thinks. */
  AiReasoningRow: Component<AiReasoningRowProps>;
}

/** The values a row's dropdown shows for a choice that names no listed connection. No connection has such an ID. */
const INHERITED = '_inherited';
const NONE = '_none';
const UNLISTED = '_unlisted';
const TYPED = '_custom';
const OTHER_MODELS: OptionGroup = ['기타', [['모델명 직접 입력', TYPED]]];

const asked = (choice: AiPickerChoice, inherited: AiInherited | undefined): AiChoice =>
  choice.kind !== 'inherited' ? choice : (inherited?.choice ?? { kind: 'unselected' });

/** Models under their headings, in the order given, with the recommended ones marked. */
function groupsOf(
  models: ReadonlyArray<AiModel>,
  recommended: ReadonlyArray<string> = [],
): Array<OptionGroup> {
  const groups: Array<OptionGroup> = [];
  let last: OptionGroup | undefined;
  for (const model of models) {
    const option: Option = [
      model.label + (recommended.includes(model.id) ? ' (권장)' : ''),
      model.id,
    ];
    if (last?.[0] === model.group) {
      last[1].push(option);
    } else {
      groups.push((last = [model.group, [option]]));
    }
  }
  return groups;
}

type PickerAi = Pick<
  Ai,
  'ready' | 'connections' | 'resolve' | 'models' | 'describeModel' | 'offeredModel' | 'onChange'
>;

/** The picker of one running plugin. `openConnections` opens the screen where the user edits the connections. */
export function createPicker(ai: PickerAi, openConnections: () => void): AiPicker {
  let loaded = false;
  let version = 0;
  void ai.ready.then(() => (loaded = true));
  ai.onChange(() => version++);

  /**
   * A hook: draws the row again when the connections or the custom models change, as when the user
   * comes back from editing them, and once they have loaded. Returns whether they have: until then
   * a stored choice cannot be told from a removed one.
   */
  function useConnections(): boolean {
    const [, setTick] = useState(0);
    const drawn = version;
    useEffect(() => {
      let mounted = true;
      const redraw = () => setTick((tick) => tick + 1);
      const stop = ai.onChange(redraw);
      void ai.ready.then(() => {
        if (mounted) {
          redraw();
        }
      });
      // What changed between the first drawing and the subscription.
      if (drawn !== version) {
        redraw();
      }
      return () => {
        mounted = false;
        stop();
      };
    }, []);
    return loaded;
  }

  /**
   * Whose models a choice of connection offers: the connection's, or its provider's while it stands
   * for none. Nobody's for a connection without the operation, which no model of it can be asked for.
   */
  function modelsOf(operation: AiOperation, choice: AiChoice): AiModelsOf | null {
    const connection = ai.resolve(operation, choice).connection;
    if (connection) {
      return connection.supports.includes(operation) ? { connection: connection.id } : null;
    }
    return 'provider' in choice && choice.provider ? { provider: choice.provider } : null;
  }

  function Repair() {
    return (
      <LinkRow
        label={`${CONNECTIONS_TITLE} 열기`}
        desc="연결을 추가하거나 고치고 돌아오면 바로 반영됩니다."
        onPress={openConnections}
      />
    );
  }

  function AiConnectionRow(props: AiConnectionRowProps) {
    const { operation, choice, inherited, label } = props;
    if (!useConnections()) {
      return <Note text={`${label}: 연결을 불러오는 중…`} />;
    }
    const listed = ai
      .connections(operation)
      .filter((connection) => !props.providers || props.providers.includes(connection.provider));
    const choiceAsked = asked(choice, inherited);
    const resolution = ai.resolve(operation, choiceAsked);
    const suffix = props.consequence ? ` ${props.consequence}` : '';
    if (!listed.length && !inherited) {
      const providers =
        props.providers ??
        ('provider' in choiceAsked && choiceAsked.provider ? [choiceAsked.provider] : undefined);
      const removed = choice.kind === 'explicit' && !resolution.ok ? `${resolution.reason} ` : '';
      return (
        <Fragment>
          <Note
            text={`${label}: ${removed}${noneFor(operation, providers)}${suffix}`}
            tone={removed ? 'error' : undefined}
          />
          <Repair />
        </Fragment>
      );
    }

    const head: Array<Option> = inherited ? [[inherited.label, INHERITED]] : [];
    let value: string;
    if (choice.kind === 'inherited') {
      value = INHERITED;
    } else if (
      choice.kind === 'explicit' &&
      (resolution.ok || resolution.code !== 'missing-connection')
    ) {
      // A connection that is there and cannot be asked, such as one without the operation, shows by its name.
      value = choice.id;
      if (!listed.some((connection) => connection.id === choice.id)) {
        head.push([resolution.connection?.name ?? choice.id, choice.id]);
      }
    } else if (choice.kind === 'explicit') {
      // Not the connection's ID, so that choosing a connection of another kind again repairs the setting.
      value = UNLISTED;
      head.push([
        ai.connections().some((connection) => connection.id === choice.id)
          ? '다른 종류의 연결'
          : '삭제된 연결',
        UNLISTED,
      ]);
    } else if (
      choice.kind === 'automatic' &&
      listed.some((connection) => connection.id === resolution.connection?.id)
    ) {
      value = resolution.connection?.id ?? NONE;
    } else {
      value = NONE;
      head.push(['아직 고르지 않음', NONE]);
    }
    // Before the user chooses, the row itself says that nothing is chosen, and the repair is to choose.
    const unchosen = !resolution.ok && resolution.code === 'unselected';
    const reason =
      props.problem || (resolution.ok || (unchosen && !props.consequence) ? '' : resolution.reason);
    return (
      <Fragment>
        <SelectRow
          label={label}
          desc={props.desc}
          value={value}
          groups={[
            ...(head.length ? [['', head] satisfies OptionGroup] : []),
            ...connectionGroups(listed),
          ]}
          onChange={(next) => {
            if (next === INHERITED) {
              return props.onChange({ kind: 'inherited' });
            }
            const connection = listed.find((each) => each.id === next);
            if (connection) {
              props.onChange({ kind: 'explicit', id: connection.id }, connection);
            }
          }}
        />
        {reason ? <Note text={`${reason}${suffix}`} tone="error" /> : null}
        {reason && (props.problem || !unchosen) ? <Repair /> : null}
      </Fragment>
    );
  }

  function AiModelRow(props: AiModelRowProps) {
    const { operation, model, label } = props;
    const loaded = useConnections();
    const [typingFor, setTypingFor] = useState<string | null>(null);
    const of = loaded ? modelsOf(operation, props.connection) : null;
    if (!of) {
      return null;
    }
    /** Typing is for the models of one connection: another's list starts as a list. */
    const key = 'connection' in of ? of.connection : of.provider;
    const models = ai.models(operation, of);
    const type = (text: string) => {
      setTypingFor(key);
      props.onChange(text.trim(), false);
    };
    if (!models.length) {
      return (
        <TextRow
          label={label}
          desc={props.desc}
          placeholder={props.placeholder ?? '모델 이름'}
          value={model}
          onChange={type}
        />
      );
    }

    const listed = model
      ? models.some((each) => each.id === model)
      : props.defaultLabel !== undefined;
    const typing = !!props.typed && (typingFor === key || !listed);
    const fallback: Array<OptionGroup> =
      props.defaultLabel === undefined ? [] : [['', [[props.defaultLabel, '']]]];
    return (
      <Fragment>
        <SelectRow
          label={label}
          desc={props.desc}
          value={typing ? TYPED : model}
          groups={[
            ...fallback,
            ...groupsOf(models, props.recommended),
            ...(props.typed ? [OTHER_MODELS] : []),
          ]}
          onChange={(next) => {
            setTypingFor(next === TYPED ? key : null);
            if (next === TYPED) {
              props.onChange('', false);
            } else {
              props.onChange(next, true);
            }
          }}
        />
        {typing ? (
          <TextRow
            label={`${label} (직접 입력)`}
            placeholder={props.placeholder ?? '모델명 직접 입력'}
            value={model}
            onChange={type}
          />
        ) : null}
        {!typing && model && ai.describeModel(operation, of, model)?.available === false ? (
          <Note text="고른 연결의 계정이 부를 수 없는 모델. 다른 모델을 고를 것." tone="error" />
        ) : null}
      </Fragment>
    );
  }

  /** The writing model a selection asks, described, or undefined while none can be told. */
  function writerOf(selection: AiSelection, choice: AiChoice): AiModel | undefined {
    const of = modelsOf('generate', choice);
    if (!of) {
      return undefined;
    }
    const connection = ai.resolve('generate', choice).connection;
    const name =
      selection.model ||
      (connection
        ? defaultModelOf('generate', connection)
        : 'provider' in of
          ? defaultModel(of.provider)
          : '');
    return name ? ai.describeModel('generate', of, name) : undefined;
  }

  /** A selection with the reasoning its model takes, for one that has a reasoning. */
  function withReasoning(selection: AiSelection, choice: AiChoice): AiSelection {
    const model = selection.reasoning === undefined ? undefined : writerOf(selection, choice);
    if (!model) {
      return selection;
    }
    const reasoning = effectiveReasoning(model, selection.reasoning, selection.reasoningBudget);
    const reasoningBudget =
      selection.reasoningBudget === undefined || !model.budget
        ? selection.reasoningBudget
        : Math.min(model.budget.max, Math.max(model.budget.min, selection.reasoningBudget));
    return { ...selection, reasoning, reasoningBudget };
  }

  function Reasoning(props: {
    selection: AiSelection;
    choice: AiChoice;
    label: string;
    onChange: (selection: AiSelection) => void;
  }) {
    const { selection, label } = props;
    const model = writerOf(selection, props.choice);
    if (!model?.reasoning.length) {
      return null;
    }
    const value = effectiveReasoning(model, selection.reasoning, selection.reasoningBudget);
    return (
      <Fragment>
        <SliderRow
          label={label}
          value={value}
          options={model.reasoning}
          onChange={(reasoning) => props.onChange({ ...selection, reasoning })}
        />
        {value === 'budget' && model.budget ? (
          <NumberRow
            label={`${label} 예산(토큰)`}
            value={selection.reasoningBudget ?? 2048}
            min={model.budget.min}
            max={model.budget.max}
            onChange={(reasoningBudget) => props.onChange({ ...selection, reasoningBudget })}
          />
        ) : null}
      </Fragment>
    );
  }

  function AiReasoningRow(props: AiReasoningRowProps) {
    const { selection } = props;
    if (!useConnections()) {
      return null;
    }
    const choice = asked(selection.connection, undefined);
    return (
      <Reasoning
        selection={selection}
        choice={choice}
        label={props.label ?? '추론 강도'}
        onChange={(next) => props.onChange(withReasoning(next, choice))}
      />
    );
  }

  function AiModelPicker(props: AiModelPickerProps) {
    const { operation, selection, labels, inherited } = props;
    const choice = asked(selection.connection, inherited);
    const current = ai.resolve(operation, choice).connection;
    /** The provider the model was chosen under. When it cannot be told, a name may still be a typed one. */
    const from =
      current?.provider ??
      ('provider' in choice ? choice.provider : undefined) ??
      (props.typed ? undefined : null);
    return (
      <Fragment>
        <AiConnectionRow
          operation={operation}
          choice={selection.connection}
          label={labels.connection}
          desc={labels.connectionDesc}
          inherited={inherited}
          providers={props.providers}
          problem={props.problem}
          consequence={props.consequence}
          onChange={(next, chosen) => {
            const nextAsked = asked(next, inherited);
            const connection = chosen ?? ai.resolve(operation, nextAsked).connection;
            let model = selection.model;
            if (connection) {
              model = ai.offeredModel(operation, connection.id, model, from);
              // The connection's default is the setting's empty value, where the setting has one.
              if (
                model !== selection.model &&
                labels.defaultModel !== undefined &&
                model === defaultModelOf(operation, connection)
              ) {
                model = '';
              }
            }
            props.onChange(
              withReasoning(
                { ...selection, connection: next, model },
                connection ? { kind: 'explicit', id: connection.id } : nextAsked,
              ),
              connection,
            );
          }}
        />
        <AiModelRow
          operation={operation}
          connection={choice}
          model={selection.model}
          label={labels.model}
          desc={labels.modelDesc}
          defaultLabel={labels.defaultModel}
          recommended={props.recommended}
          typed={props.typed}
          placeholder={labels.modelPlaceholder}
          onChange={(model, listed) => {
            const next = { ...selection, model };
            // A name still being typed does not tell yet what its model takes.
            props.onChange(listed ? withReasoning(next, choice) : next, current);
          }}
        />
        {operation === 'generate' &&
        selection.reasoning !== undefined &&
        !props.reasoningElsewhere ? (
          <Reasoning
            selection={selection}
            choice={choice}
            label={labels.reasoning ?? '추론 강도'}
            onChange={(next) => props.onChange(withReasoning(next, choice), current)}
          />
        ) : null}
      </Fragment>
    );
  }

  return { AiModelPicker, AiConnectionRow, AiModelRow, AiReasoningRow };
}
