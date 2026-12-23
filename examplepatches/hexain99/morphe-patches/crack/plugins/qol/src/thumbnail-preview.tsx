// Opens a story's thumbnail at full size when it is tapped on the story's page, as Crack's website does.
//
// In Crack 2.2.12:
//   - ContentDetailHero draws the cover (lib/story-cover.ts). A tap anywhere on a video cover pauses
//     it and it has a full-screen button, so the feature leaves it as it is.
//   - ImageViewerScreen (module 10920) is the screen of the root stack that a chat's images open in:
//     the image at `params.imageUrl` on black, with pinch to zoom and a close button.
import { h, isFunctionComponent, native } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { withCover } from '../../lib/story-cover.ts';
import type { CrackImage, HeroProps } from '../../lib/story-cover.ts';
import { useOn } from './settings.ts';

interface NavigationModule {
  navigationRef: { navigate(screen: string, params: object): void };
}

/** The largest version of an image, animated when it has one, as the cover is. */
function largestUrl(image: CrackImage | null | undefined): string | undefined {
  return image?.gif || image?.gif600 || image?.origin || image?.w600 || image?.w200 || undefined;
}

function openViewer(imageUrl: string) {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<NavigationModule>('navigationRef'),
  );
  exports?.navigationRef.navigate('ImageViewerScreen', { imageUrl });
}

export function installThumbnailPreview({ onCleanup }: PalacePluginApi) {
  onCleanup(
    palace.react.wrapComponent<Component<HeroProps>>('ContentDetailHero', (Hero) => {
      if (!isFunctionComponent<HeroProps>(Hero)) {
        return Hero;
      }
      return function ThumbnailPreviewHero(props: HeroProps) {
        // Crack's hero renders as part of this component, hooks and all, so its cover can be wrapped.
        const hero = Hero(props);
        const on = useOn('thumbnailPreview');
        const { coverImage, coverSlot } = props;
        const url = largestUrl(coverImage);
        if (!on || !coverImage || !url || coverSlot) {
          return hero;
        }
        const { Pressable } = native();
        return (
          withCover(hero, coverImage, (cover) => (
            <Pressable
              accessibilityRole="imagebutton"
              accessibilityLabel="썸네일 크게 보기"
              onPress={() => openViewer(url)}
            >
              {cover}
            </Pressable>
          )) ?? hero
        );
      };
    }),
  );
}
