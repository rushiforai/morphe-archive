// Marks an unsafety (언세이프티) story on its page with the shield Crack draws on the story's card in
// lists, at the bottom right of the thumbnail, and the unsafety stories its 정보 tab lists.
//
// In Crack:
//   - StoryPreviewLayout (module 7562) is a story's page in the newer of its two layouts. Its prop
//     `character` is the story, whose `isAdult` says whether it is an unsafety one. The older layout
//     labels such a story 언세이프티 under the thumbnail, so the feature leaves it as it is.
//   - ContentDetailHero, inside that page, draws the thumbnail (lib/story-cover.ts) and is not told
//     about `isAdult`. Character pages draw theirs with it too.
//   - ContentBadge (module 6299) is the badge of the cards: ShieldWithPersonFill at 20 in a circle of
//     28, 8 from the corner. Its module may not have loaded when a story opens from a link, so the
//     feature draws its own.
//   - A video cover has a full-screen button of 28, 4 from the same corner (module 7643).
//   - The 정보 tab lists the stories of the series (StoryItem, module 7680) and similar stories
//     (SimilarStoriesSection, module 7685). Both draw their badges with StoryBadge (module 7682),
//     which has the shield but is not told `isAdult`.
import { crackIcon, findDesignSystem } from '../../lib/crack.ts';
import {
  cloneElement,
  createContext,
  h,
  isElement,
  isFunctionComponent,
  native,
  replaceElement,
  useContext,
} from '../../lib/react.ts';
import type { Component, Node, Style } from '../../lib/react.ts';
import { withCover } from '../../lib/story-cover.ts';
import type { HeroProps } from '../../lib/story-cover.ts';
import { useOn } from './settings.ts';

interface Story {
  isAdult?: boolean;
}

interface StoryPageProps {
  character?: Story | null;
}

interface StoryBadgeProps {
  isAdult?: boolean;
}

/** What a list draws for one of its items. */
type RenderItem = (info: { item?: Story | null }) => Node;

const isRenderItem = (value: unknown): value is RenderItem => typeof value === 'function';

const ShieldIcon = crackIcon('shieldWithPersonFill');

/** Where Crack puts the badge of a card. */
const ON_COVER = { right: 8, bottom: 8 };
/** Clears the full-screen button of a video, with the same gap of 4 that the button has. */
const ON_VIDEO = { right: 36, bottom: 4 };

function UnsafetyBadge({ at }: { at: Style }): Node {
  const design = findDesignSystem();
  if (!design?.ThemedIcon) {
    return null;
  }
  const { View, ThemedIcon } = design;
  return (
    <View
      accessible
      accessibilityRole="image"
      accessibilityLabel="언세이프티"
      pointerEvents="none"
      items="center"
      justify="center"
      width={28}
      height={28}
      rounded={14}
      bg="dimmed50"
      style={{ position: 'absolute', ...at }}
    >
      <ThemedIcon icon={ShieldIcon} color="whiteAllMode" size={20} />
    </View>
  );
}

export function installUnsafetyBadge({ onCleanup }: PalacePluginApi) {
  /** Whether the page a component is in is an unsafety story's, while the feature is on. */
  const UnsafetyStory = createContext(false);
  /** Whether the card a component is in shows an unsafety story, while the feature is on. */
  const UnsafetyCard = createContext(false);

  onCleanup(
    palace.react.wrapComponent<Component<StoryPageProps>>('StoryPreviewLayout', (Page) => {
      return function UnsafetyBadgeStoryPage(props: StoryPageProps) {
        const on = useOn('unsafetyBadge');
        return (
          <UnsafetyStory.Provider value={on && props.character?.isAdult === true}>
            {h(Page, props)}
          </UnsafetyStory.Provider>
        );
      };
    }),
  );
  onCleanup(
    palace.react.wrapComponent<Component<HeroProps>>('ContentDetailHero', (Hero) => {
      if (!isFunctionComponent<HeroProps>(Hero)) {
        return Hero;
      }
      return function UnsafetyBadgeHero(props: HeroProps) {
        // Crack's hero renders as part of this component, hooks and all, so its cover can be wrapped.
        const hero = Hero(props);
        if (!useContext(UnsafetyStory)) {
          return hero;
        }
        const { View } = native();
        return (
          withCover(hero, props.coverImage, (cover) => (
            <View>
              {cover}
              <UnsafetyBadge at={props.coverSlot ? ON_VIDEO : ON_COVER} />
            </View>
          )) ?? hero
        );
      };
    }),
  );
  onCleanup(
    palace.react.wrapComponent<Component<StoryBadgeProps>>('StoryBadge', (Badge) => {
      if (!isFunctionComponent<StoryBadgeProps>(Badge)) {
        return Badge;
      }
      return function UnsafetyBadgeStoryBadge(props: StoryBadgeProps) {
        const unsafety = useContext(UnsafetyCard);
        const badge = Badge(unsafety ? { ...props, isAdult: true } : props);
        // Similar stories draw the black bar of a Crack Original over their badges.
        return unsafety && isElement(badge) ? cloneElement(badge, { zIndex: 1 }) : badge;
      };
    }),
  );
  onCleanup(
    palace.react.wrapComponent<Component<{ story?: Story | null }>>('StoryItem', (Item) => {
      return function UnsafetyBadgeStoryItem(props: { story?: Story | null }) {
        const on = useOn('unsafetyBadge');
        return (
          <UnsafetyCard.Provider value={on && props.story?.isAdult === true}>
            {h(Item, props)}
          </UnsafetyCard.Provider>
        );
      };
    }),
  );
  onCleanup(
    palace.react.wrapComponent<Component<object>>('SimilarStoriesSection', (Section) => {
      if (!isFunctionComponent(Section)) {
        return Section;
      }
      return function UnsafetyBadgeSimilarStories(props: object) {
        // As with the hero, so the section's list can be changed: its cards are not exported.
        const section = Section(props);
        const on = useOn('unsafetyBadge');
        return (
          replaceElement(
            section,
            (element) => isRenderItem(element.props.renderItem),
            (list) => {
              const { renderItem } = list.props;
              if (!isRenderItem(renderItem)) {
                return list;
              }
              const withStory: RenderItem = (info) => (
                <UnsafetyCard.Provider value={on && info.item?.isAdult === true}>
                  {renderItem(info)}
                </UnsafetyCard.Provider>
              );
              return cloneElement(list, { renderItem: withStory });
            },
          ) ?? section
        );
      };
    }),
  );
}
