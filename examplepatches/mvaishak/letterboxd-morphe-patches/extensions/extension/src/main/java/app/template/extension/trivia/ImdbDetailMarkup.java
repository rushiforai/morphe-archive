package app.template.extension.trivia;

/** Page-specific snapshots for the IMDb detail tabs. */
final class ImdbDetailMarkup {
    private ImdbDetailMarkup() {}

    static final String TECHNICAL = """
            (() => {
              const root = document.querySelector('main [data-testid="title-techspecs-section"]');
              const sections = [];
              for (const item of root?.children || []) {
                const key = item.querySelector('.ipc-metadata-list-item__label')?.textContent.trim();
                const texts = [...item.querySelectorAll('.ipc-metadata-list-item__list-content > li')]
                  .map(value => {
                    const main = value.querySelector('.ipc-metadata-list-item__list-content-item');
                    const note = main ? value.querySelector('.ipc-metadata-list-item__list-content-item--subText')
                      ?.textContent.trim() : '';
                    return {text: (main || value).textContent.trim(), note: note || ''};
                  }).filter(value => value.text);
                if (key && texts.length) sections.push({key, texts});
              }
              const empty = !!root && root.children.length === 0;
              return JSON.stringify({sections, empty, done: sections.length > 0 || empty});
            })()
            """;

    static final String PARENTS = """
            (() => {
              const root = document.querySelector('main');
              const summaries = [];
              const scenes = [];
              const rating = root?.querySelector('[data-testid="certificate-box-rating"]')?.textContent.trim();
              const reason = root?.querySelector('[data-testid="certificate-box-reason"]')?.textContent.trim();
              if (rating || reason) summaries.push({key: 'Certification', summary: true, texts: [reason || rating]});
              const state = window.__morpheParentsGuide ||= {attempts: new Map(), clicks: 0};
              const buttons = [];
              const counts = new Map();
              for (const area of root?.querySelectorAll('[data-testid="category-submissions"]') || []) {
                const category = area.closest('section');
                const key = category?.querySelector('h2')?.textContent.trim();
                if (!key) continue;
                const severity = category.querySelector('[data-testid="severity_component"]')
                  ?.firstElementChild?.textContent.trim();
                const votes = category.querySelector('[data-testid="severity-summary"]')?.textContent.trim();
                if (severity) {
                  summaries.push({key, summary: true, texts: [{text: severity, note: votes || ''}]});
                }
                for (const group of area.querySelectorAll('[data-testid^="sub-section-"]')) {
                  const spoiler = group.dataset.testid.startsWith('sub-section-spoiler-');
                  const texts = [...group.querySelectorAll('[data-testid="item-id"] .ipc-html-content-inner-div')]
                    .map(card => card.textContent.trim()).filter(Boolean);
                  counts.set(area.id + ':' + spoiler, texts.length);
                  if (texts.length) scenes.push({key: key + (spoiler ? '--spoilers' : ''), texts});
                }
                for (const button of area.querySelectorAll('button.ipc-see-more__button')) {
                  const label = button.textContent.trim();
                  if (!/^(See all [0-9,]+|Spoilers)$/i.test(label)) continue;
                  const group = button.closest('[data-testid^="sub-section-"]');
                  const spoiler = /^Spoilers$/i.test(label)
                    || !!group?.dataset.testid.startsWith('sub-section-spoiler-');
                  buttons.push([area.id + ':' + spoiler, button]);
                }
              }

              // IMDb can replace a See all or Spoilers button with a spinner while its request runs.
              // Keep waiting for the corresponding rows even when the button's label disappears.
              const now = Date.now();
              for (const [key, attempt] of state.attempts) {
                if ((counts.get(key) || 0) > attempt.count) state.attempts.delete(key);
              }
              for (const [key, button] of buttons) {
                if (!window.__morpheParentsMayClick || state.attempts.has(key)
                    || button.disabled || state.clicks >= 24) continue;
                state.attempts.set(key, {count: counts.get(key) || 0, at: now});
                state.clicks++;
                button.click();
              }
              const waiting = [...state.attempts.values()].some(attempt => now - attempt.at < 8000);
              const empty = !!root && !summaries.length && !scenes.length
                && /no parents guide|does not have a parents guide/i.test(root.innerText);
              return JSON.stringify({
                sections: summaries.concat(scenes),
                empty,
                partial: buttons.length > 0 || state.attempts.size > 0,
                done: empty || ((summaries.length > 0 || scenes.length > 0)
                  && window.__morpheParentsMayClick && !waiting)
              });
            })()
            """;

    static final String SOUNDTRACK = """
            (() => {
              const main = document.querySelector('main');
              const root = main?.querySelector('[data-testid="sub-section"]');
              const tracks = [];
              for (const row of root?.querySelectorAll('li[data-testid="list-item"]') || []) {
                const text = row.querySelector('.ipc-metadata-list-item__label')?.textContent.trim();
                if (!text) continue;
                const credits = [...row.querySelectorAll('.ipc-html-content-inner-div')]
                  .map(credit => credit.innerText.trim()).filter(Boolean);
                tracks.push({text, note: credits.join('\\n')});
              }

              const state = window.__morpheSoundtrack ||= {clicks: 0, pending: null};
              const button = root?.querySelector('.pagination-container button.ipc-see-more__button');
              const now = Date.now();
              if (state.pending && tracks.length > state.pending.count) state.pending = null;
              if (window.__morpheSoundtrackMayClick && button && !button.disabled
                  && !state.pending && state.clicks < 24) {
                state.pending = {count: tracks.length, at: now};
                state.clicks++;
                button.click();
              }
              const waiting = !!state.pending && now - state.pending.at < 8000;
              const partial = !!(button || state.pending);
              const empty = !root && /don't have any soundtracks for this title/i.test(main?.innerText || '');
              return JSON.stringify({
                sections: tracks.length ? [{key: 'Soundtrack', texts: tracks}] : [],
                empty,
                partial,
                done: empty || (tracks.length > 0 && !!window.__morpheSoundtrackMayClick
                  && !waiting && (!button || !!state.pending || state.clicks >= 24))
              });
            })()
            """;
}
