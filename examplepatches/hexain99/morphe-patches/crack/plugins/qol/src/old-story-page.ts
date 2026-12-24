// Opens story and character pages in the older of Crack's two layouts.
//
// In Crack, StoryInfo (module 7495) and CharacterInfo (module 7738) draw the redesigned page
// when useFrozenExperimentArm (module 1851) answers 'B' for the experiment 26-11-story-detail-renewal,
// and the older one when it answers 'A'. The hook picks the group the server assigned from the
// experiment's `groups`, or 'A' when that is not among them, and keeps its answer while the page is
// open. So the feature leaves it only 'A' to pick: an open page never changes under the user, and
// Crack does not count the user as having seen the redesign.
import { defines } from '../../lib/modules.ts';
import { isFunction } from '../../lib/util.ts';
import { isOn } from './settings.ts';

const STORY_PAGE = '26-11-story-detail-renewal';
const OLD_ONLY = ['A'];

interface Experiment {
  name: string;
  groups: Array<string>;
}

interface Experiments {
  useFrozenExperimentArm(experiment: Experiment, serviceDetail: string): string;
}

export function installOldStoryPage({ onCleanup, logger }: PalacePluginApi) {
  onCleanup(
    palace.modules.getModules(
      defines<Experiments>({ useFrozenExperimentArm: isFunction }),
      (exports, id) => {
        onCleanup(
          palace.patcher.before(
            exports,
            'useFrozenExperimentArm',
            ([experiment, serviceDetail]):
              | Parameters<Experiments['useFrozenExperimentArm']>
              | undefined =>
              experiment.name === STORY_PAGE && isOn('oldStoryPage')
                ? [{ ...experiment, groups: OLD_ONLY }, serviceDetail]
                : undefined,
          ),
        );
        logger.log(`Hooked the story page's layout through module ${id}`);
      },
      { max: 1 },
    ),
  );
}
