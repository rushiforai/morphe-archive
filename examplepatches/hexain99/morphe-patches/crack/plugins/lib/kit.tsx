// The building blocks of a plugin's settings screens: Crack's components (crack.ts) put together
// the way its own settings screens put them together, so a screen reads as rows and sections.
import { crack, type Color, findStepSlider, type TouchEvent } from './crack.ts';
import { Fragment, h, native, type Node, useRef, useState } from './react.ts';

/** A choice as [label, value]. */
export type Option = [label: string, value: string];
/** Choices under a heading. */
export type OptionGroup = [heading: string, options: Option[]];

/** A block of related rows with a heading, closed by a divider as in Crack's settings. */
export function Section(props: { title?: string; children?: Node }) {
  const { Divider, Typo, View } = crack();
  return (
    <Fragment>
      <View ph={20} pt={20} pb={16} gap={12}>
        {props.title ? (
          <Typo
            accessibilityRole="header"
            size="sm"
            weight="semibold"
            fontColor="lineGray2"
            leading="none"
          >
            {props.title}
          </Typo>
        ) : null}
        {props.children}
      </View>
      <Divider />
    </Fragment>
  );
}

const TONES: Record<'plain' | 'ok' | 'error', Color> = {
  plain: 'mutedForeground',
  ok: 'green',
  error: 'destructive',
};

/** Explanatory text, or with a tone the outcome of something. */
export function Note(props: { text: string; tone?: 'ok' | 'error' }) {
  const { Typo } = crack();
  return (
    <Typo size="xs" fontColor={TONES[props.tone || 'plain']}>
      {props.text}
    </Typo>
  );
}

/** A row's title with what it means underneath. */
function Label(props: { label: string; desc?: string; tone?: 'ok' | 'error' }) {
  const { Typo, View } = crack();
  return (
    <View flex gap={4}>
      <Typo size="sm" weight="medium">
        {props.label}
      </Typo>
      {props.desc ? <Note text={props.desc} tone={props.tone} /> : null}
    </View>
  );
}

/** Buttons side by side, wrapping onto more lines when they do not fit. */
export function ButtonRow(props: { children?: Node }) {
  const { View } = crack();
  return (
    <View row gap={8} style={{ flexWrap: 'wrap' }}>
      {props.children}
    </View>
  );
}

/**
 * A labeled text input: Crack's single-line box, or its text field for several lines. The label is
 * ours in both so that it reads like the labels of the other rows. Every edit is passed on, so
 * nothing typed is lost when the screen closes.
 */
export function TextRow(props: {
  label?: string;
  desc?: string;
  value: string;
  onChange(value: string): void;
  placeholder?: string;
  secret?: boolean;
  disabled?: boolean;
  multiline?: boolean;
  autoFocus?: boolean;
  onBlur?: () => void;
}) {
  const { Input, TextField, View } = crack();
  const [text, setText] = useState(props.value);
  const [seen, setSeen] = useState(props.value);
  // The value changed from outside, such as a format choice filling in the prefix.
  if (seen !== props.value) {
    setSeen(props.value);
    if (text !== props.value) setText(props.value);
  }
  const accessibilityLabel = props.label || props.placeholder;
  const state = props.disabled ? 'disabled' : 'enabled';
  const edit = (next: string) => {
    setText(next);
    props.onChange(next);
  };
  return (
    <View gap={8}>
      {props.label ? <Label label={props.label} desc={props.desc} /> : null}
      {props.multiline ? (
        <TextField
          value={text}
          state={state}
          placeholder={props.placeholder || ''}
          minHeight={120}
          textInputProps={{
            accessibilityLabel,
            multiline: true,
            autoCapitalize: 'none',
            autoCorrect: false,
            autoFocus: props.autoFocus,
            onBlur: props.onBlur,
          }}
          onChangeText={edit}
        />
      ) : (
        <Input
          accessibilityLabel={accessibilityLabel}
          value={text}
          state={state}
          placeholder={props.placeholder}
          secureTextEntry={props.secret}
          autoFocus={props.autoFocus}
          onBlur={props.onBlur}
          autoCapitalize="none"
          autoCorrect={false}
          onChangeText={edit}
        />
      )}
    </View>
  );
}

/** A labeled whole-number input. Passes on each edit that is a number within the limits. */
export function NumberRow(props: {
  label: string;
  value: number;
  onChange(value: number): void;
  min?: number;
  max?: number;
}) {
  const { Input, Typo, View } = crack();
  const [text, setText] = useState(String(props.value));
  const [seen, setSeen] = useState(props.value);
  // The value changed from outside, such as a preset.
  if (seen !== props.value) {
    setSeen(props.value);
    if (parseInt(text, 10) !== props.value) setText(String(props.value));
  }
  return (
    <View row items="center" gap={12}>
      <Typo flex={1} size="sm" weight="medium">
        {props.label}
      </Typo>
      <View width={104}>
        <Input
          accessibilityLabel={props.label}
          value={text}
          clearable={false}
          keyboardType="number-pad"
          textAlign="right"
          onChangeText={(next) => {
            setText(next);
            const value = parseInt(next, 10);
            if (isNaN(value)) return;
            if (props.min !== undefined && value < props.min) return;
            if (props.max !== undefined && value > props.max) return;
            props.onChange(value);
          }}
        />
      </View>
    </View>
  );
}

/** One choice out of a list, as Crack's dropdown. */
export function SelectRow(props: {
  label: string;
  desc?: string;
  value: string;
  options?: Option[];
  groups?: OptionGroup[];
  onChange(value: string): void;
}) {
  const { Select, Typo, View } = crack();
  const groups: OptionGroup[] = props.groups || [['', props.options || []]];
  const current = groups
    .flatMap(([, options]) => options)
    .find(([, value]) => value === props.value);
  return (
    <View gap={8}>
      <Label label={props.label} desc={props.desc} />
      {/* A value that is not in the list, such as a model the provider dropped, shows as it is. */}
      <Select.Root
        currentOption={{ value: props.value, label: current ? current[0] : props.value }}
        onChange={(option) => {
          if (option.value !== props.value) props.onChange(option.value);
        }}
      >
        <Select.Trigger />
        <Select.Content>
          {groups.map(([heading, options]) => (
            <Fragment key={heading}>
              {heading ? (
                <Typo size="xs" fontColor="mutedForeground" ph={12} pt={8}>
                  {heading}
                </Typo>
              ) : null}
              {options.map(([label, value]) => (
                <Select.Item key={value} value={value} label={label}>
                  <Select.ItemText>{label}</Select.ItemText>
                  <Select.ItemIndicator />
                </Select.Item>
              ))}
            </Fragment>
          ))}
        </Select.Content>
      </Select.Root>
    </View>
  );
}

/** The width of Crack's thumb, which stays within the ends of the track. */
const THUMB = 18;
/** How far a finger moves sideways before it drags the slider: less than Android's scroll views wait for. */
const DRAG_START = 4;

interface SliderRowProps {
  label: string;
  desc?: string;
  value: string;
  options: Option[];
  onChange(value: string): void;
}

/** With more steps than this, every other stop has a dot in place of its label, so none overlap. */
const MOST_LABELED = 6;

/** One choice out of a few in order, on Crack's slider with a stop for each. A Crack without the slider gets a dropdown. */
export function SliderRow(props: SliderRowProps) {
  const StepSlider = findStepSlider();
  return StepSlider ? <StopSlider {...props} StepSlider={StepSlider} /> : <SelectRow {...props} />;
}

function StopSlider(
  props: SliderRowProps & { StepSlider: NonNullable<ReturnType<typeof findStepSlider>> },
) {
  const { Typo, View } = crack();
  const { options, StepSlider } = props;
  const [value, setValue] = useState(props.value);
  const [seen, setSeen] = useState(props.value);
  const [dragged, setDragged] = useState<number | null>(null);
  const width = useRef(0);
  const touch = useRef({ left: 0, x: 0, y: 0 });
  // The value changed from outside, such as a model that does not take the one before.
  if (seen !== props.value) {
    setSeen(props.value);
    if (value !== props.value) setValue(props.value);
  }
  const last = options.length - 1;
  const chosen = options.findIndex(([, each]) => each === value);
  const at = Math.min(last, dragged ?? Math.max(0, chosen));
  const shown = dragged === null && chosen < 0 ? value : (options[at]?.[0] ?? value);

  /** The stop nearest to a finger. */
  const under = ({ nativeEvent }: TouchEvent): number => {
    const length = width.current - THUMB;
    if (length <= 0) return at;
    const from = nativeEvent.pageX - touch.current.left - THUMB / 2;
    return Math.max(0, Math.min(last, Math.round((from / length) * last)));
  };
  const drag = (event: TouchEvent) => setDragged(under(event));
  const choose = (stop: number) => {
    setDragged(null);
    const next = options[Math.max(0, Math.min(last, stop))][1];
    if (next === value) return;
    setValue(next);
    props.onChange(next);
  };
  const release = (event: TouchEvent) => choose(under(event));

  return (
    <View gap={8}>
      <View row items="center" gap={12}>
        <Label label={props.label} desc={props.desc} />
        <Typo size="sm" weight="medium" fontColor="lineGray1">
          {shown}
        </Typo>
      </View>
      {last > 0 ? (
        <View
          accessible
          accessibilityRole="adjustable"
          accessibilityLabel={props.label}
          accessibilityValue={{ text: shown }}
          accessibilityActions={[{ name: 'increment' }, { name: 'decrement' }]}
          onAccessibilityAction={({ nativeEvent }) =>
            choose(at + (nativeEvent.actionName === 'increment' ? 1 : -1))
          }
          onLayout={({ nativeEvent }) => {
            width.current = nativeEvent.layout.width;
          }}
          // The view inside takes a touch as it starts and lets a scroll have it. Once the finger
          // goes sideways this one takes it over and keeps it.
          onMoveShouldSetResponder={({ nativeEvent }) => {
            const across = Math.abs(nativeEvent.pageX - touch.current.x);
            return across > DRAG_START && across > Math.abs(nativeEvent.pageY - touch.current.y);
          }}
          onResponderGrant={(event) => {
            drag(event);
            return true;
          }}
          onResponderMove={drag}
          onResponderRelease={release}
          onResponderTerminate={() => setDragged(null)}
          onResponderTerminationRequest={() => false}
        >
          <View
            onStartShouldSetResponder={() => true}
            onResponderGrant={({ nativeEvent: { locationX, pageX, pageY } }) => {
              touch.current = { left: pageX - locationX, x: pageX, y: pageY };
            }}
            onResponderRelease={release}
          >
            <View pointerEvents="none" pt={4}>
              <StepSlider
                stepCount={options.length}
                step={at}
                renderMarker={({ step }) => (
                  <Typo size="xs" fontColor="mutedForeground" leading="none">
                    {last > MOST_LABELED && step % 2
                      ? '·'
                      : options[step][0].replace(/ ?\(.*\)$/, '')}
                  </Typo>
                )}
              />
            </View>
          </View>
        </View>
      ) : null}
    </View>
  );
}

/** How far to turn the square, and where to move it so that the two sides drawn are centered. */
const CHEVRONS = {
  right: { transform: [{ rotate: '45deg' }], left: -3 },
  down: { transform: [{ rotate: '135deg' }], top: -3 },
  up: { transform: [{ rotate: '-45deg' }], top: 3 },
};

/**
 * A chevron like the one on Crack's own rows. Crack's icons have no names to find them by, so this
 * draws one: two sides of a square, turned to point the way.
 */
function Chevron(props: { direction: keyof typeof CHEVRONS }) {
  const { View } = crack();
  return (
    <View width={24} height={24} items="center" justify="center">
      <View
        width={11}
        height={11}
        border={1.5}
        borderColor="lineGray1"
        style={{ borderLeftWidth: 0, borderBottomWidth: 0, ...CHEVRONS[props.direction] }}
      />
    </View>
  );
}

/** React Native's small spinner in the chevron's color, in the chevron's place. */
export function Spinner() {
  const { ActivityIndicator } = native();
  const { View } = crack();
  const theme = palace.modules.lookupModule(palace.modules.withProps('Typo', 'useColors'))[0] as
    | { useColors(): { colors: Record<Color, string> } }
    | undefined;
  const color = theme?.useColors().colors.lineGray1;
  return (
    <View width={24} height={24} items="center" justify="center">
      <ActivityIndicator size="small" color={color} />
    </View>
  );
}

/** A row to press. It leads to another screen, or with `expanded` set it shows or hides what is under it. */
export function LinkRow(props: {
  label: string;
  desc?: string;
  tone?: 'ok' | 'error';
  expanded?: boolean;
  /** Shows a spinner in place of the chevron, while what the row leads to loads. */
  loading?: boolean;
  onPress: () => void;
}) {
  const { Pressable } = crack();
  const direction = props.expanded === undefined ? 'right' : props.expanded ? 'up' : 'down';
  return (
    <Pressable
      row
      items="center"
      gap={12}
      pv={4}
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={props.label}
      onPress={props.onPress}
    >
      <Label label={props.label} desc={props.desc} tone={props.tone} />
      {props.loading ? <Spinner /> : <Chevron direction={direction} />}
    </Pressable>
  );
}

/** A row laid out as a LinkRow that leads nowhere, for the items of a list where only some lead somewhere. */
export function ItemRow(props: { label: string; desc?: string; tone?: 'ok' | 'error' }) {
  const { View } = crack();
  return (
    <View row items="center" gap={12} pv={4}>
      <Label label={props.label} desc={props.desc} tone={props.tone} />
    </View>
  );
}

/** A small labeled value, as the status overview shows them. */
export function Stat(props: { label: string; value: string; ok: boolean }) {
  const { Typo, View } = crack();
  return (
    <View width="48%" border rounded={8} ph={12} pv={10} gap={4}>
      <Typo size="xs" fontColor="mutedForeground" leading="none">
        {props.label}
      </Typo>
      <Typo
        size="sm"
        weight="semibold"
        fontColor={props.ok ? 'green' : 'yellowStroke'}
        numberOfLines={1}
      >
        {props.value}
      </Typo>
    </View>
  );
}
