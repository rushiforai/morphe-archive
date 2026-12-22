// Settings screens are mostly rows that show and change one setting each. A screen describes its
// rows as data (FieldSection), which says what each row reads and writes without any React, and
// Fields renders them.
import type { Config, NumberSetting, TextSetting, ToggleSetting } from '../defaults.ts';
import type { Option, OptionGroup } from '../providers/models.ts';
import { crack } from '../../../lib/crack.ts';
import { Fragment, h, type Node } from '../../../lib/react.ts';
import { Note, NumberRow, Section, SelectRow, SliderRow, TextRow } from '../../../lib/kit.tsx';
import type { Ui } from './ui.ts';

export type Field =
  | {
      kind: 'toggle';
      label: string;
      desc?: string;
      get(config: Config): boolean;
      set(config: Config, value: boolean): void;
    }
  | {
      kind: 'select';
      label: string;
      desc?: string;
      options?: Option[];
      groups?: OptionGroup[];
      get(config: Config): string;
      set(config: Config, value: string): void;
      /** Told to the user after a change. */
      notice?: string;
    }
  /** A choice out of a few in order. */
  | {
      kind: 'slider';
      label: string;
      options: Option[];
      get(config: Config): string;
      set(config: Config, value: string): void;
    }
  | {
      kind: 'number';
      label: string;
      get(config: Config): number;
      set(config: Config, value: number): void;
      min?: number;
      max?: number;
    }
  | {
      kind: 'text';
      label?: string;
      desc?: string;
      placeholder?: string;
      secret?: boolean;
      disabled?: boolean;
      multiline?: boolean;
      get(config: Config): string;
      set(config: Config, value: string): void;
    }
  | { kind: 'note'; text: string }
  /** A row the screen draws itself, such as one of the ai plugin's picker. `key` tells it from the section's other rows. */
  | { kind: 'custom'; key: string; render(ui: Ui): Node };

export interface FieldSection {
  title?: string;
  fields: Field[];
}

/** A switch for a setting. */
export function toggle(label: string, desc: string, key: ToggleSetting): Field {
  return {
    kind: 'toggle',
    label,
    desc,
    get: (config) => config[key],
    set: (config, value) => void (config[key] = value),
  };
}

export function number(
  label: string,
  key: NumberSetting,
  limits: { min?: number; max?: number } = {},
): Field {
  return {
    kind: 'number',
    label,
    get: (config) => config[key],
    set: (config, value) => void (config[key] = value),
    ...limits,
  };
}

/** A choice for a setting. `fallback` is the choice shown while the setting is empty. */
export function select(
  label: string,
  key: TextSetting,
  fallback: string,
  options: Option[],
  extra: { desc?: string; notice?: string } = {},
): Field {
  return {
    kind: 'select',
    label,
    options,
    get: (config) => config[key] || fallback,
    set: (config, value) => void (config[key] = value),
    ...extra,
  };
}

export function text(
  label: string,
  key: TextSetting,
  extra: {
    desc?: string;
    placeholder?: string;
    secret?: boolean;
    multiline?: boolean;
    trim?: boolean;
  } = {},
): Field {
  const { trim, ...shown } = extra;
  return {
    kind: 'text',
    label,
    get: (config) => config[key],
    set: (config, value) => void (config[key] = trim ? value.trim() : value),
    ...shown,
  };
}

export const note = (message: string): Field => ({ kind: 'note', text: message });

export const custom = (key: string, render: (ui: Ui) => Node): Field => ({
  kind: 'custom',
  key,
  render,
});

function FieldRow(props: { ui: Ui; field: Field }) {
  const { ui, field } = props;
  const { Switch } = crack();
  const config = ui.app.store.settings.config;
  switch (field.kind) {
    case 'toggle':
      return (
        <Switch
          accessibilityLabel={field.label}
          label={field.label}
          description={field.desc}
          value={field.get(config)}
          onValueChange={(value) => ui.change((target) => field.set(target, value))}
        />
      );
    case 'select':
      return (
        <SelectRow
          label={field.label}
          desc={field.desc}
          options={field.options}
          groups={field.groups}
          value={field.get(config)}
          onChange={(value) => {
            ui.change((target) => field.set(target, value));
            if (field.notice) ui.alert(field.notice);
          }}
        />
      );
    case 'slider':
      return (
        <SliderRow
          label={field.label}
          options={field.options}
          value={field.get(config)}
          onChange={(value) => ui.change((target) => field.set(target, value))}
        />
      );
    case 'number':
      return (
        <NumberRow
          label={field.label}
          value={field.get(config)}
          min={field.min}
          max={field.max}
          onChange={(value) => ui.change((target) => field.set(target, value))}
        />
      );
    case 'text':
      return (
        <TextRow
          label={field.label}
          desc={field.desc}
          placeholder={field.placeholder}
          secret={field.secret}
          disabled={field.disabled}
          multiline={field.multiline}
          value={field.get(config)}
          onChange={(value) => ui.change((target) => field.set(target, value))}
        />
      );
    case 'note':
      return <Note text={field.text} />;
    case 'custom':
      return <Fragment>{field.render(ui)}</Fragment>;
  }
}

export function Fields(props: { ui: Ui; sections: FieldSection[] }) {
  return (
    <Fragment>
      {props.sections.map((section, sectionIndex) => (
        <Section key={section.title || sectionIndex} title={section.title}>
          {section.fields.map((field, index) => (
            <FieldRow
              key={`${field.kind}:${field.kind === 'custom' ? field.key : 'label' in field && field.label ? field.label : index}`}
              ui={props.ui}
              field={field}
            />
          ))}
        </Section>
      ))}
    </Fragment>
  );
}
