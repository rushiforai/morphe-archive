import { GITHUB_URL, MORPHE_ADD_URL } from '../utils/manifest';

const FAQ_ITEMS = [
  {
    q: 'Does this website apply patches to my keyboard?',
    a: 'No. It reads the repository manifest, displays patch information and offers a visual mock-up. Patch selection and application happen in Morphe.',
  },
  {
    q: 'How quickly does the catalogue update?',
    a: 'The site checks GitHub when opened, when you return to the tab and every three minutes while active. A valid previous inventory remains visible if the network temporarily fails.',
  },
  {
    q: 'Why is a patch “Other / unclassified”?',
    a: 'The manifest has no category field. The site classifies from patch names and descriptions; ambiguous patches remain visible in an unclassified group rather than being silently mislabelled.',
  },
  {
    q: 'Does “enabled by default” mean it is active on my device?',
    a: 'No. It is the default state recorded in the manifest. You still choose patches in Morphe and apply a patched build.',
  },
  {
    q: 'What does compatibility mean here?',
    a: 'It means the manifest lists that package/build signature for a patch. It is not a quality guarantee or a substitute for checking the exact Gboard build and testing the result.',
  },
];

export function InstallAndFaqSection() {
  return (
    <>
      <section className="section shell" id="install">
        <div className="section-head">
          <div>
            <p className="eyebrow">
              <span className="heading-emoji">🚀</span> 06 / GET STARTED
            </p>
            <h2>
              Bring the collection
              <br />
              <span className="gradient">to Morphe.</span>
            </h2>
          </div>
          <p>
            GLYPHCHEMY is a patch source. Morphe handles patch selection and
            application; this website is the catalogue and guide.
          </p>
        </div>

        <div className="start-layout">
          <div className="start-card">
            <small>READY WHEN YOU ARE</small>
            <h3>
              Your keyboard.
              <br />
              Your decisions.
            </h3>
            <p>
              Add the repository as a source, select your Gboard build, then
              choose the patches you actually want.
            </p>
            <a
              className="button primary"
              href={MORPHE_ADD_URL}
              target="_blank"
              rel="noreferrer"
            >
              Add GLYPHCHEMY to Morphe ↗
            </a>
            <a
              className="repo-text"
              href={GITHUB_URL}
              target="_blank"
              rel="noreferrer"
            >
              Or inspect the source on GitHub ↗
            </a>
          </div>

          <ol className="steps">
            <li>
              <b>01</b>
              <div>
                <strong>Add the source</strong>
                <p>
                  Open the one-tap Morphe link or add the repository from
                  Morphe’s source manager.
                </p>
                <code>{GITHUB_URL}</code>
              </div>
            </li>
            <li>
              <b>02</b>
              <div>
                <strong>Select the exact Gboard build</strong>
                <p>
                  Choose the build installed on your device. Compare its full
                  signature with live compatibility data.
                </p>
              </div>
            </li>
            <li>
              <b>03</b>
              <div>
                <strong>Review each patch</strong>
                <p>
                  Check its description, default state, dependencies, options and
                  side effects before enabling it.
                </p>
              </div>
            </li>
            <li>
              <b>04</b>
              <div>
                <strong>Patch, install and test</strong>
                <p>
                  Follow Morphe’s patching flow and Android’s package/signing
                  requirements. Test the result before relying on it.
                </p>
              </div>
            </li>
          </ol>
        </div>

        <div className="warning">
          <b>!</b>
          <p>
            <strong>Before applying:</strong> A patched APK is re-signed and may
            not update stock Gboard in place. Some patches change package
            identity, permissions, network behaviour or system integration. Read
            descriptions and understand the consequences first.
          </p>
        </div>
      </section>

      <section className="section shell faq-section">
        <div>
          <p className="eyebrow">
            <span className="heading-emoji">💡</span> 07 / QUICK ANSWERS
          </p>
          <h2>
            Know what
            <br />
            you’re changing.
          </h2>
        </div>
        <div className="faq">
          {FAQ_ITEMS.map((item) => (
            <details key={item.q}>
              <summary>{item.q}</summary>
              <p>{item.a}</p>
            </details>
          ))}
        </div>
      </section>
    </>
  );
}
