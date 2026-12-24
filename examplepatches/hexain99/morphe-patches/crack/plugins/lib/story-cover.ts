// The cover at the top of a story's page, and of a character's, for plugins that add to it.
//
// In Crack, ContentDetailHero (module 7537) is a plain function that renders the header, the
// cover, and the title. The cover is an element of a component the module keeps to itself, with the
// props `image`, `shape`, `slot`, `isOriginal`, and `isOnly`. `slot` is the looping video some
// stories have in place of the image.
import { replaceElement } from './react.ts';
import type { AnyElement, Element, Node } from './react.ts';

/** The addresses of an uploaded image: as uploaded, scaled to a width, and animated. */
export interface CrackImage {
  origin?: string | null;
  w600?: string | null;
  w200?: string | null;
  gif?: string | null;
  gif600?: string | null;
}

export interface HeroProps {
  coverImage?: CrackImage | null;
  coverSlot?: Node;
}

/** What the hero rendered, with `wrap` around its cover. Undefined when it has no cover. */
export function withCover(
  node: Node,
  image: HeroProps['coverImage'],
  wrap: (cover: AnyElement) => Element,
): Element | undefined {
  return replaceElement(node, ({ props }) => props.image === image && 'shape' in props, wrap);
}
