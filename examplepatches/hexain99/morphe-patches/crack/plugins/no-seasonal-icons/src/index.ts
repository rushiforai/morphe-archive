// Keeps Crack's usual launcher icon instead of its seasonal ones.
//
// In Crack 2.2.12, module 5173 exports APP_ICON_NAMES, the seasonal icons ['Christmas', 'Halloween'].
// useAppIconSync (module 5172) reads the server flag contents-app-alternate-icon and switches the
// launcher to the activity alias of the name it picks from that list, or back to MainActivityDefault
// when it picks none. Emptying the list makes it pick none, so a phone that already shows a seasonal
// icon gets the usual one back the next time it syncs.
import { ownExport } from '../../lib/modules.ts';

function iconNames(exports: unknown): string[] | undefined {
  const names = ownExport(exports, 'APP_ICON_NAMES');
  return Array.isArray(names) && names.every((name) => typeof name === 'string')
    ? names
    : undefined;
}

palace.plugin({
  id: 'no-seasonal-icons',
  name: 'No seasonal app icons',

  preInit({ onCleanup, logger }) {
    onCleanup(
      palace.modules.getModules(
        (exports) => (iconNames(exports)?.length ?? 0) > 0,
        (exports, id) => {
          const names = iconNames(exports) as string[];
          const removed = names.splice(0);
          onCleanup(() => void names.push(...removed));
          logger.log(`Removed the app icons ${removed.join(', ')} in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
