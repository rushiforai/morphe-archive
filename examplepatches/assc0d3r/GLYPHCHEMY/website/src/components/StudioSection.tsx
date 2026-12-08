import { useState, type CSSProperties } from 'react';
import type { SkinId } from '../types/manifest';

const SKIN_NAMES: Record<SkinId, string> = {
  aurora: 'AURORA GLASS',
  obsidian: 'OBSIDIAN AMOLED',
  ice: 'ARCTIC GLOW',
  ember: 'EMBER DUSK',
};

const ROW_TOP = ['Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P'];
const ROW_MID = ['A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L'];
const ROW_BOT = ['Z', 'X', 'C', 'V', 'B', 'N', 'M'];

export function StudioSection() {
  const [skin, setSkin] = useState<SkinId>('aurora');
  const [roundness, setRoundness] = useState(14);

  const roundnessLabel =
    roundness < 10 ? 'Sharp' : roundness > 17 ? 'Rounded' : 'Soft';

  const keyboardStyle = {
    '--key-radius': `${roundness}px`,
  } as CSSProperties;

  return (
    <>
      <section className="intro shell">
        <div>
          <small>01 / THE COLLECTION</small>
          <h2>Not another all-or-nothing mod.</h2>
        </div>
        <p>
          Choose individual behaviours. Keep the features that matter, leave the
          rest alone, and check the exact target build before patching.
        </p>
      </section>

      <section className="section shell" id="studio">
        <div className="section-head">
          <div>
            <p className="eyebrow">
              <span className="heading-emoji">🎨</span> THE VISUAL PLAYGROUND
            </p>
            <h2>
              Find your
              <br />
              <span className="gradient">keyboard mood.</span>
            </h2>
          </div>
          <p>
            Change this illustrative keyboard preview. These controls affect the
            website mock-up only; they do not configure Gboard or apply patches to
            your device.
          </p>
        </div>

        <div className="studio">
          <div className="studio-controls">
            <small>LIVE STYLE PREVIEW</small>
            <h3>Make it feel like yours.</h3>
            <p>
              Explore visual directions, then use the patch library to see which
              real patches are present in the collection.
            </p>
            <label htmlFor="skin-select">Preview atmosphere</label>
            <select
              id="skin-select"
              value={skin}
              onChange={(e) => setSkin(e.target.value as SkinId)}
            >
              <option value="aurora">Aurora glass</option>
              <option value="obsidian">Obsidian AMOLED</option>
              <option value="ice">Arctic glow</option>
              <option value="ember">Ember dusk</option>
            </select>

            <label htmlFor="key-roundness">
              Key shape <output id="roundness-value">{roundnessLabel}</output>
            </label>
            <input
              id="key-roundness"
              type="range"
              min={5}
              max={22}
              value={roundness}
              onChange={(e) => setRoundness(Number(e.target.value))}
            />

            <div className="note">
              ⓘ Preview only. Actual theme support depends on installed Gboard,
              selected patches and target build.
            </div>
            <a href="#library" className="text-link">
              Browse theme and visual patches ↗
            </a>
          </div>

          <div className="studio-display">
            <div className="display-top">
              <span>● RENDER / KEYBOARD</span>
              <b id="skin-name">{SKIN_NAMES[skin]}</b>
            </div>
            <div
              className="preview-keyboard"
              id="preview-keyboard"
              data-skin={skin}
              style={keyboardStyle}
            >
              <div className="preview-screen">
                <small>Good ideas start with</small>
                <strong>
                  good input<span>▍</span>
                </strong>
              </div>
              <div className="preview-suggest">
                <span>good</span>
                <b>ideas</b>
                <span>great</span>
              </div>
              <div className="preview-row">
                {ROW_TOP.map((k) => (
                  <i key={k}>{k}</i>
                ))}
              </div>
              <div className="preview-row inset">
                {ROW_MID.map((k) => (
                  <i key={k}>{k}</i>
                ))}
              </div>
              <div className="preview-row">
                <i className="modifier">⇧</i>
                {ROW_BOT.map((k) => (
                  <i key={k}>{k}</i>
                ))}
                <i className="modifier">⌫</i>
              </div>
              <div className="preview-row bottom">
                <i className="modifier">?123</i>
                <i className="spacebar">English (US)</i>
                <i className="modifier">↵</i>
              </div>
            </div>
            <div className="display-foot">
              <span>ILLUSTRATIVE PREVIEW</span>
              <span>NOT A DEVICE EMULATOR</span>
            </div>
          </div>
        </div>
      </section>
    </>
  );
}
