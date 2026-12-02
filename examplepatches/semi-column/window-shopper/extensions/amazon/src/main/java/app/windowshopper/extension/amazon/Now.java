package app.windowshopper.extension.amazon;

final class Now {
    private Now() {}

    static String script(boolean hideAds, boolean allowSort) {
        return """
            (function(hideAds, allowSort) {
              if (location.protocol !== 'https:' || location.username || location.password ||
                  !['amazon.in', 'www.amazon.in', 'm.amazon.in'].includes(location.hostname) ||
                  !['/tez/browse', '/tez/browse/search'].includes(location.pathname) ||
                  window.__windowShopperNow) return;
              window.__windowShopperNow = true;
              const cardSelector = '[class*="ASINFaceOutstyles__ASINFaceOutContainer-"],' +
                '[role="button"][class*="sc-ab314ce-0"]';
              const tagSelector = '[class*="ATCOnImgLayoutstyles__ImageTag-"],[role="note"]';
              const toolbarId = 'window-shopper-now-controls';
              const sheetId = 'window-shopper-now-sheet';
              const chipProperties = ['box-sizing', 'height', 'min-height', 'padding', 'border',
                'border-radius', 'background-color', 'color', 'font', 'letter-spacing', 'display',
                'align-items', 'justify-content', 'gap', 'box-shadow', 'white-space'];
              const style = document.createElement('style');
              style.textContent =
                'html[data-window-shopper-now] [data-window-shopper-now-ad],' +
                'html[data-window-shopper-now] [data-window-shopper-now-quantity-hidden]{display:none!important}' +
                (hideAds ? 'html[data-window-shopper-now]:not([data-window-shopper-now-ready]) ' +
                  ':is(' + cardSelector + '){visibility:hidden!important}' : '') +
                'html[data-window-shopper-now][data-window-shopper-now-sorted] [data-window-shopper-now-order]' +
                  '{order:var(--window-shopper-now-order)!important}' +
                '#' + toolbarId + '{display:inline-flex;flex:none;gap:8px;align-items:center;' +
                  'margin:0 0 8px;vertical-align:middle}' +
                'html[data-window-shopper-now] [data-window-shopper-now-filters]{overflow-x:auto!important;' +
                  'white-space:nowrap;flex-wrap:nowrap!important;scrollbar-width:none}' +
                'html[data-window-shopper-now] [data-window-shopper-now-filters]::-webkit-scrollbar{display:none}' +
                'html[data-window-shopper-now] [data-window-shopper-now-filters] > *{flex-shrink:0}' +
                '[data-window-shopper-now-filters] #' + toolbarId + '{margin:0}' +
                '#' + toolbarId + ' .window-shopper-now-chip{position:relative;display:inline-flex;flex:none}' +
                '#' + toolbarId + ' select{display:none}' +
                '#' + toolbarId + ' button:focus-visible{outline:2px solid #007185!important;outline-offset:-2px!important}' +
                '#' + toolbarId + ' button:disabled{opacity:.5}' +
                '#' + toolbarId + ' .window-shopper-now-fallback{box-sizing:border-box;height:32px;' +
                  'display:inline-flex;align-items:center;gap:6px;padding:0 10px;border:1px solid #d5d9d9;' +
                  'border-radius:7px;background:#fff;color:#0f1111;font:400 12px/18px "Amazon Ember",Arial,sans-serif}' +
                '#' + toolbarId + ' .window-shopper-now-fallback svg{width:12px;height:12px;flex:none}' +
                '#' + sheetId + '{position:fixed;inset:0;width:100%;height:100%;max-width:none;max-height:none;' +
                  'margin:0;padding:0;border:0;overflow:clip;background:rgba(0,0,0,.5);' +
                  'backdrop-filter:blur(4px);' +
                  'font:14px/20px "Amazon Ember",Arial,sans-serif;color:#0f1111}' +
                '#' + sheetId + ' .window-shopper-now-sheet{position:absolute;bottom:var(--window-shopper-bottom-inset,0%);' +
                  'left:0;right:0;height:65%;max-height:calc(100% - var(--window-shopper-bottom-inset,0%) - 64px);' +
                  'display:flex;flex-direction:column;background:#fff;border-radius:16px 16px 0 0;' +
                  'box-shadow:0 -4px 20px rgba(0,0,0,.15);animation:window-shopper-now-slide-up 400ms ease-out}' +
                '@keyframes window-shopper-now-slide-up{from{transform:translateY(100%)}to{transform:translateY(0)}}' +
                '@media (prefers-reduced-motion:reduce){#' + sheetId +
                  ' .window-shopper-now-sheet{animation:none}}' +
                '#' + sheetId + ' header{padding:18px 20px;border-bottom:1px solid #d5d9d9;' +
                  'font-size:18px;font-weight:700}' +
                '#' + sheetId + ' button{font:inherit;cursor:pointer}' +
                '#' + sheetId + ' .window-shopper-now-close{position:absolute;bottom:calc(100% + 20px);' +
                  'left:50%;transform:translateX(-50%);width:40px;height:40px;border:0;border-radius:50%;' +
                  'background:#000;color:#fff;font-size:28px;line-height:40px;padding:0}' +
                '#' + sheetId + ' .window-shopper-now-sheet-body{display:flex;flex:1;min-height:0}' +
                '#' + sheetId + ' .window-shopper-now-section{box-sizing:border-box;flex:0 0 30%;' +
                  'border-right:1px solid #d5d9d9}' +
                '#' + sheetId + ' .window-shopper-now-section span{box-sizing:border-box;display:block;' +
                  'padding:24px;border-right:2px solid #006ce0;color:#006ce0;' +
                  'background:linear-gradient(90deg,#f7fbff,#e1f0ff);font-weight:500}' +
                '#' + sheetId + ' fieldset{flex:1;min-width:0;border:0;margin:0;padding:12px 20px;' +
                  'overflow-y:auto;overscroll-behavior:contain}' +
                '#' + sheetId + ' label{display:flex;align-items:center;gap:12px;min-height:40px;' +
                  'color:#565959;cursor:pointer}' +
                '#' + sheetId + ' label:has(input:checked){color:#0f1111}' +
                '#' + sheetId + ' input{width:18px;height:18px;flex:none;margin:0;accent-color:#0076d6}' +
                '#' + sheetId + ' footer{display:flex;gap:16px;padding:16px;box-shadow:0 -4px 24px rgba(0,0,0,.05)}' +
                '#' + sheetId + ' footer button{flex:1;min-height:50px;border-radius:999px;' +
                  'border:1px solid #0f1111;background:#fff;color:#0f1111;font-size:16px;font-weight:700}' +
                '#' + sheetId + ' footer button:last-child{background:#ffd814;border-color:#fcd200}' +
                '#' + sheetId + ' :focus-visible{outline:2px solid #007185!important;outline-offset:-2px!important}' +
                'html:not([data-window-shopper-now]) #' + toolbarId + '{display:none}';
              (document.head || document.documentElement).appendChild(style);
              let timer, toolbar, sortSelect, quantitySelect, sortChip, quantityChip, template, templateStyle, filterRow;
              let searchKey, sheet, sheetChip, sheetKeys, restoringHistory = false;
              function active() { return location.pathname === '/tez/browse/search'; }
              function wrapper(card) {
                const item = card.matches('[role="button"][class*="sc-ab314ce-0"]') ?
                  card : card.parentElement?.parentElement;
                return item && item.parentElement && getComputedStyle(item.parentElement).display === 'grid' &&
                  (item === card || item.querySelectorAll(cardSelector).length === 1) ? item : null;
              }
              function cards() {
                return Array.from(document.querySelectorAll(cardSelector))
                  .map(card => ({card, item:wrapper(card)})).filter(entry => entry.item);
              }
              function classify(entries) {
                if (!hideAds) return;
                for (const {card, item} of entries) {
                  const sponsored = Array.from(card.querySelectorAll(tagSelector))
                    .some(tag => /^sponsored$/i.test(tag.textContent.trim()));
                  if (item.hasAttribute('data-window-shopper-now-ad') !== sponsored)
                    item.toggleAttribute('data-window-shopper-now-ad', sponsored);
                }
              }
              function price(card) {
                const label = card.querySelector('[aria-label^="Current price:"]')?.getAttribute('aria-label') ||
                  card.querySelector('[role="group"] > [aria-label^="₹"]')?.getAttribute('aria-label') || '';
                const match = label.match(/^(?:Current price:\\s*)?₹\\s*(\\d[\\d,]*(?:\\.\\d{1,2})?)\\s*$/);
                if (!match) return Infinity;
                const value = Number(match[1].replaceAll(',', ''));
                return Number.isFinite(value) ? value : Infinity;
              }
              function quantities(card) {
                const values = new Set();
                for (const node of card.querySelectorAll('p,span,[role="note"]')) {
                  if (node.children.length) continue;
                  const text = node.textContent.trim().replace(/\\s+/g, ' ');
                  if (/^(?:\\d+(?:[.,]\\d+)?\\s*(?:kg|g|gm|gms|mg|l|litres?|liters?|ml|pcs?|pieces?|units?|packs?)|pack of \\d+)$/i.test(text))
                    values.add(text);
                }
                return values;
              }
              function quantityKey(value) { return value.toLowerCase().replace(/\\s+/g, ''); }
              function nativeRow() {
                const buttons = Array.from(document.querySelectorAll('button'));
                const find = name => buttons.find(button => button.textContent.trim().toLowerCase() === name &&
                  button.getBoundingClientRect().width > 0 && button.getBoundingClientRect().height > 0);
                const filters = find('filters'), brands = find('brands'), price = find('price');
                if (!filters || !brands || !price) return null;
                for (let node = filters.parentElement; node && node !== document.body; node = node.parentElement) {
                  if (node.contains(brands) && node.contains(price))
                    return node.querySelector(cardSelector) ? null : {row:node, price};
                }
                return null;
              }
              function makeChip(select) {
                const chip = document.createElement('div');
                chip.className = 'window-shopper-now-chip';
                chip.appendChild(select);
                return chip;
              }
              function drawChip(chip, label, source) {
                let visual = source?.cloneNode(true);
                if (visual) {
                  const walker = document.createTreeWalker(visual, NodeFilter.SHOW_TEXT);
                  let node, replaced = false;
                  while ((node = walker.nextNode())) {
                    if (node.nodeValue.trim().toLowerCase() === 'price') {
                      node.nodeValue = node.nodeValue.replace(/price/i, label);
                      replaced = true;
                      break;
                    }
                  }
                  if (replaced) {
                    const computed = getComputedStyle(source);
                    for (const property of chipProperties)
                      visual.style.setProperty(property, computed.getPropertyValue(property));
                  } else visual = null;
                }
                if (!visual) {
                  visual = document.createElement('button');
                  visual.className = 'window-shopper-now-fallback';
                  visual.innerHTML = '<span></span><svg aria-hidden="true" viewBox="0 0 12 12" fill="none">' +
                    '<path d="m3 4.5 3 3 3-3" stroke="currentColor" stroke-width="1.2" ' +
                    'stroke-linecap="round" stroke-linejoin="round"/></svg>';
                  visual.querySelector('span').textContent = label;
                }
                visual.removeAttribute('id');
                visual.removeAttribute('name');
                visual.removeAttribute('autofocus');
                visual.setAttribute('aria-label', chip === sortChip ?
                  'Sort Amazon Now results' : 'Filter by displayed product quantity');
                visual.setAttribute('aria-haspopup', 'dialog');
                visual.setAttribute('aria-expanded', sheetChip === chip ? 'true' : 'false');
                visual.setAttribute('aria-controls', sheetId);
                visual.type = 'button';
                visual.disabled = chip.querySelector('select').disabled;
                visual.addEventListener('click', event => {
                  event.stopPropagation();
                  openSheet(chip);
                });
                const ids = new Map();
                for (const element of visual.querySelectorAll('[id]')) {
                  const old = element.id, replacement = old + '-window-shopper-' + chip.id;
                  ids.set(old, replacement);
                  element.id = replacement;
                }
                for (const element of visual.querySelectorAll('*')) {
                  for (const attribute of Array.from(element.attributes)) {
                    let value = attribute.value;
                    for (const [old, replacement] of ids) {
                      value = value.replaceAll('url(#' + old + ')', 'url(#' + replacement + ')');
                      if (value === '#' + old) value = '#' + replacement;
                    }
                    if (value !== attribute.value) element.setAttribute(attribute.name, value);
                  }
                }
                const previous = chip.querySelector('button');
                if (previous) previous.remove();
                chip.appendChild(visual);
                chip.setAttribute('data-window-shopper-label', label);
              }
              function closeSheet(restoreFocus, unwindHistory = true) {
                if (!sheet) return;
                sheet.remove();
                document.removeEventListener('keydown', sheetKeys, true);
                const button = sheetChip?.querySelector('button');
                button?.setAttribute('aria-expanded', 'false');
                if (restoreFocus && button?.isConnected && !button.disabled)
                  button.focus({preventScroll:true});
                sheet = null;
                sheetChip = null;
                sheetKeys = null;
                if (unwindHistory) {
                  restoringHistory = true;
                  history.back();
                }
              }
              function openSheet(chip) {
                if (sheet || restoringHistory) return;
                const select = chip.querySelector('select');
                const isSort = chip === sortChip;
                sheetChip = chip;
                sheet = document.createElement('dialog');
                sheet.id = sheetId;
                sheet.setAttribute('aria-labelledby', 'window-shopper-now-sheet-title');
                sheet.innerHTML = '<div class="window-shopper-now-sheet">' +
                  '<button type="button" class="window-shopper-now-close" aria-label="Close">×</button>' +
                  '<header id="window-shopper-now-sheet-title">Filters</header>' +
                  '<div class="window-shopper-now-sheet-body"><div class="window-shopper-now-section">' +
                  '<span></span></div><fieldset></fieldset></div><footer><button type="button">Clear filters</button>' +
                  '<button type="button">Apply</button></footer></div>';
                sheet.querySelector('.window-shopper-now-section span').textContent = isSort ? 'Sort' : 'Quantity';
                const options = sheet.querySelector('fieldset');
                options.setAttribute('aria-label', isSort ? 'Sort by' : 'Quantity');
                for (const option of select.options) {
                  const label = document.createElement('label');
                  const text = document.createElement('span');
                  const input = document.createElement('input');
                  text.textContent = isSort && !option.value ? 'Amazon order' : option.textContent;
                  input.type = 'radio';
                  input.name = 'window-shopper-now-choice';
                  input.value = option.value;
                  input.checked = option.value === select.value;
                  label.append(input, text);
                  options.appendChild(label);
                }
                const [clear, apply] = sheet.querySelectorAll('footer button');
                clear.addEventListener('click', () => {
                  const first = options.querySelector('input');
                  if (first) first.checked = true;
                });
                apply.addEventListener('click', () => {
                  const chosen = options.querySelector('input:checked');
                  if (!chosen) return;
                  select.value = chosen.value;
                  select.dispatchEvent(new Event('change'));
                  closeSheet(true);
                });
                sheet.querySelector('.window-shopper-now-close').addEventListener('click', () => closeSheet(true));
                sheet.addEventListener('cancel', event => {
                  event.preventDefault();
                  closeSheet(true);
                });
                sheet.addEventListener('click', event => {
                  event.stopPropagation();
                  if (event.target === sheet) closeSheet(true);
                });
                sheetKeys = event => {
                  if (event.key === 'Escape') {
                    event.preventDefault();
                    event.stopPropagation();
                    closeSheet(true);
                  } else if (event.key === 'Tab') {
                    const focusable = Array.from(sheet.querySelectorAll('button,input'));
                    const index = focusable.indexOf(document.activeElement);
                    if ((event.shiftKey && index <= 0) || (!event.shiftKey && index === focusable.length - 1)) {
                      event.preventDefault();
                      focusable[event.shiftKey ? focusable.length - 1 : 0].focus();
                    }
                  }
                };
                document.addEventListener('keydown', sheetKeys, true);
                document.body.appendChild(sheet);
                sheet.showModal();
                history.pushState(history.state, '', location.href);
                chip.querySelector('button').setAttribute('aria-expanded', 'true');
                (options.querySelector('input:checked') || sheet.querySelector('.window-shopper-now-close'))
                  .focus({preventScroll:true});
              }
              function makeToolbar() {
                toolbar = document.createElement('div');
                toolbar.id = toolbarId;
                sortSelect = document.createElement('select');
                sortSelect.id = 'window-shopper-now-sort';
                sortSelect.setAttribute('aria-label', 'Sort Amazon Now results');
                sortSelect.add(new Option('Sort', ''));
                sortSelect.add(new Option('Price: low to high', 'price'));
                sortSelect.add(new Option('Price: high to low', 'price-desc'));
                quantitySelect = document.createElement('select');
                quantitySelect.id = 'window-shopper-now-quantity';
                quantitySelect.setAttribute('aria-label', 'Filter by displayed product quantity');
                quantitySelect.add(new Option('All quantities', ''));
                sortChip = makeChip(sortSelect);
                quantityChip = makeChip(quantitySelect);
                sortChip.id = 'window-shopper-now-sort-chip';
                quantityChip.id = 'window-shopper-now-quantity-chip';
                const changed = event => {
                  event.stopPropagation();
                  update();
                  const first = cards()[0];
                  if (first) scrollContainer(first.item).scrollTo({top:0, behavior:'instant'});
                };
                sortSelect.addEventListener('change', changed);
                quantitySelect.addEventListener('change', changed);
                toolbar.append(sortChip, quantityChip);
              }
              function scrollContainer(item) {
                for (let node = item.parentElement; node; node = node.parentElement) {
                  if (/(auto|scroll)/.test(getComputedStyle(node).overflowY) &&
                      node.scrollHeight > node.clientHeight) return node;
                }
                return document.scrollingElement;
              }
              function update() {
                clearTimeout(timer);
                const root = document.documentElement;
                root.toggleAttribute('data-window-shopper-now', active());
                if (!active()) {
                  closeSheet(false, false);
                  if (quantitySelect) quantitySelect.value = '';
                  if (sortSelect) sortSelect.value = '';
                  searchKey = undefined;
                  return;
                }
                const nextSearchKey = new URLSearchParams(location.search).get('searchKeyword') || '';
                if (searchKey !== undefined && searchKey !== nextSearchKey) {
                  closeSheet(false, false);
                  if (quantitySelect) quantitySelect.value = '';
                  if (sortSelect) sortSelect.value = '';
                }
                searchKey = nextSearchKey;
                const entries = cards();
                classify(entries);
                if (document.readyState !== 'loading') root.setAttribute('data-window-shopper-now-ready', '');
                const products = entries.filter(({item}) => !hideAds || !item.hasAttribute('data-window-shopper-now-ad'));
                if (!allowSort || !products.length) {
                  if (toolbar) toolbar.remove();
                  return;
                }
                if (!toolbar) makeToolbar();
                const native = nativeRow();
                const grid = products[0].item.parentElement;
                if (filterRow && filterRow !== native?.row)
                  filterRow.removeAttribute('data-window-shopper-now-filters');
                filterRow = native?.row || null;
                if (native && toolbar.parentElement !== native.row) native.row.appendChild(toolbar);
                else if (!native && toolbar.parentElement !== grid.parentElement) {
                  grid.parentElement.insertBefore(toolbar, grid.previousElementSibling || grid);
                }
                if (native) native.row.setAttribute('data-window-shopper-now-filters', '');
                const source = native?.price || null;
                const computed = source && getComputedStyle(source);
                const sourceStyle = computed ? chipProperties.map(property => computed.getPropertyValue(property)).join('\\n') : '';
                const changedTemplate = template !== source || templateStyle !== sourceStyle;
                template = source;
                templateStyle = sourceStyle;
                const sortLabel = sortSelect.value === 'price-desc' ? 'Sort: High to low' :
                  sortSelect.value === 'price' ? 'Sort: Price' : 'Sort';
                const quantityLabel = quantitySelect.value ? 'Quantity: ' + quantitySelect.value : 'Quantity';
                if (changedTemplate || sortChip.getAttribute('data-window-shopper-label') !== sortLabel)
                  drawChip(sortChip, sortLabel, template);
                if (changedTemplate || quantityChip.getAttribute('data-window-shopper-label') !== quantityLabel)
                  drawChip(quantityChip, quantityLabel, template);
                const selected = quantitySelect.value;
                const sizes = new Map();
                for (const {card, item} of products) {
                  const labels = quantities(card);
                  labels.forEach(label => {
                    const key = quantityKey(label);
                    if (!sizes.has(key)) sizes.set(key, label);
                  });
                  item.toggleAttribute('data-window-shopper-now-quantity-hidden', !!selected &&
                    !Array.from(labels).some(label => quantityKey(label) === quantityKey(selected)));
                }
                if (selected) sizes.set(quantityKey(selected), selected);
                const available = Array.from(sizes.values()).sort((a, b) => a.localeCompare(b, undefined, {numeric:true}));
                const existing = Array.from(quantitySelect.options).slice(1).map(option => option.value);
                if (available.join('\\n') !== existing.join('\\n')) {
                  quantitySelect.length = 1;
                  for (const size of available) quantitySelect.add(new Option(size, size));
                  quantitySelect.value = selected;
                }
                quantitySelect.disabled = available.length === 0;
                sortSelect.disabled = products.length < 2 || !products.some(({card}) => Number.isFinite(price(card)));
                quantityChip.querySelector('button').disabled = quantitySelect.disabled;
                sortChip.querySelector('button').disabled = sortSelect.disabled;
                const sorted = !!sortSelect.value;
                root.toggleAttribute('data-window-shopper-now-sorted', sorted);
                if (!sorted) return;
                const groups = new Map();
                for (const entry of products.filter(({item}) => !item.hasAttribute('data-window-shopper-now-quantity-hidden'))) {
                  const parent = entry.item.parentElement;
                  if (!groups.has(parent)) groups.set(parent, []);
                  groups.get(parent).push(entry);
                }
                for (const group of groups.values()) {
                  group.sort((a, b) => {
                    const first = price(a.card), second = price(b.card);
                    if (!Number.isFinite(first)) return Number.isFinite(second) ? 1 : 0;
                    if (!Number.isFinite(second)) return -1;
                    return sortSelect.value === 'price-desc' ? second - first : first - second;
                  });
                  group.forEach(({item}, index) => {
                    item.setAttribute('data-window-shopper-now-order', '');
                    item.style.setProperty('--window-shopper-now-order', String(index - group.length));
                  });
                }
              }
              function schedule() {
                clearTimeout(timer);
                timer = setTimeout(update, 150);
              }
              const observer = new MutationObserver(records => {
                if (records.every(record => record.target === toolbar || toolbar?.contains(record.target))) return;
                if (active()) classify(cards());
                else {
                  document.documentElement.removeAttribute('data-window-shopper-now');
                  closeSheet(false, false);
                }
                schedule();
              });
              observer.observe(document, {subtree:true, childList:true, characterData:true, attributes:true,
                attributeFilter:['class', 'aria-label']});
              document.addEventListener('DOMContentLoaded', update, {once:true});
              document.addEventListener('scroll', () => { if (sortSelect?.value) schedule(); }, true);
              window.addEventListener('resize', schedule);
              window.addEventListener('popstate', () => {
                if (restoringHistory) restoringHistory = false;
                else if (sheet) closeSheet(true, false);
                update();
              });
              update();
            })(
            """ + hideAds + "," + allowSort + ");";
    }
}
