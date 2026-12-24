// A row "이미지 캐시" in Crack's settings, which opens a screen where the user chooses how much
// storage Crack keeps downloaded images in.
//
// Crack's native code sets that size when it builds its image loader, for the first image after a
// launch, and offers JavaScript no way to change it. So the choice goes in a file, which the Palace
// extension reads at that moment (ImageCache.kt), and applies from the next launch.
import { showToast } from '../../lib/crack.ts';
import { Note, Section, SelectRow } from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { h, useEffect, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import { errorMessage } from '../../lib/util.ts';

const TITLE = '이미지 캐시';

/** Holds the chosen size in MB, as text. ImageCache.kt reads it. */
const FILE = 'crack-inject/image-disk-cache-mb';

/** The size until the user chooses one, as in ImageCache.kt. */
const DEFAULT_MB = '2048';

/** The sizes to choose from, by their size in MB. */
const SIZES: Array<Option> = [
  ['512MB', '512'],
  ['1GB', '1024'],
  ['2GB (기본값)', DEFAULT_MB],
  ['4GB', '4096'],
  ['8GB', '8192'],
  ['16GB', '16384'],
  ['32GB', '32768'],
];

palace.plugin({
  id: 'image-cache',
  name: 'Image cache size',

  init({ onCleanup, logger }) {
    let writing: Promise<unknown> = Promise.resolve();

    async function readSize(): Promise<string> {
      await writing;
      return (await palace.native.fileExists(FILE)) ? palace.native.readFile(FILE) : DEFAULT_MB;
    }

    function writeSize(megabytes: string) {
      writing = writing
        .then(() => palace.native.writeFile(FILE, megabytes))
        .catch((error: unknown) => {
          logger.error(`Cannot save the size: ${errorMessage(error)}`);
          showToast('이미지 캐시 설정을 저장하지 못했습니다.', 'error');
        });
    }

    function ImageCacheScreen(props: ScreenProps<undefined>) {
      const [size, setSize] = useState<string | null>(null);
      useEffect(() => {
        void readSize()
          .catch((error: unknown) => {
            logger.error(`Cannot read the size: ${errorMessage(error)}`);
            return DEFAULT_MB;
          })
          .then(setSize);
      }, []);
      return (
        <ScreenPage title={TITLE} navigation={props.navigation}>
          {size === null ? null : (
            <Section>
              <SelectRow
                label="최대 저장 용량"
                desc="한 번 받은 이미지를 기기에 보관해 다시 받지 않습니다. 용량이 차면 오래 보지 않은 이미지부터 지웁니다."
                value={size}
                options={SIZES}
                onChange={(value) => {
                  setSize(value);
                  writeSize(value);
                }}
              />
              <Note text="바꾼 설정은 앱을 다시 시작하면 적용됩니다." />
            </Section>
          )}
        </ScreenPage>
      );
    }

    const screen = defineScreen('image-cache/settings', ImageCacheScreen);
    onCleanup(screen.register());
    onCleanup(registerSettingRow(TITLE, () => screen.open()));
  },
});
