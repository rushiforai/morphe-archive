function (vi, dark, mini) {
    'use strict';
    const doc = document;
    if (window.__nqlTuyaPanel) return true;
    if (!doc.documentElement) return false;
    // Never modify external sites opened from a panel.
    if (/^https?:$/.test(location.protocol) && !window.gzlConstant &&
        !/(^|\.)(tuya\.com|tuyaeu\.com|tuyaus\.com|tuyacn\.com|thingclips\.com|tuya\.cn)$/.test(location.hostname)) return;
    const labels = new Map([
        ['device settings', 'Cài đặt thiết bị'], ['general settings', 'Cài đặt chung'],
        ['split quick controls', 'Tách điều khiển nhanh'], ['accessory management', 'Quản lý phụ kiện'],
        ['display remote control', 'Hiển thị điều khiển từ xa'], ['device network', 'Mạng thiết bị'],
        ['device review', 'Đánh giá thiết bị'], ['all on', 'Bật tất cả'], ['all off', 'Tắt tất cả'],
        ['timer', 'Hẹn giờ'], ['setting', 'Cài đặt'], ['settings', 'Cài đặt'],
        ['on', 'Bật'], ['off', 'Tắt'], ['đây là phiên bản mới nhất', 'Đã cập nhật'],
        ['this is the latest version', 'Đã cập nhật'], ['offline notification', 'Thông báo ngoại tuyến'],
        ['device information', 'Thông tin thiết bị'], ['remove device', 'Gỡ bỏ thiết bị'],
        ['share device', 'Chia sẻ thiết bị'], ['check device network', 'Kiểm tra mạng thiết bị']
    ]);
    const firmware = /^(?:kiểm tra (?:bản )?(?:nâng cấp|ngâng cấp|cập nhật) (?:firmware|phần mềm|chương trình cơ sở)|(?:check (?:for )?)?firmware (?:upgrade|update)s?|(?:nâng cấp|cập nhật) firmware)$/;
    const skip = 'input,textarea,select,script,style,video,canvas,svg,img,[contenteditable=true]';
    let enabled = !mini;
    const seen = new WeakSet();
    const pending = new Set();
    let scheduled = false;
    function queue(node) {
        if (!node) return;
        pending.add(node);
        if (!scheduled) {
            scheduled = true;
            Promise.resolve().then(flush);
        }
    }
    const observer = new MutationObserver(changes => {
        for (const change of changes) {
            if (change.type === 'childList') {
                for (const node of change.addedNodes) queue(node);
            } else queue(change.target);
        }
    });
    function watch(root) {
        if (seen.has(root)) return;
        seen.add(root);
        if (dark) {
            const style = doc.createElement('style');
            style.textContent = `
                [data-nql-track="off"] {background-color:rgb(91,91,96)!important}
                [data-nql-track="on"] {background-color:rgb(35,134,92)!important}
                [data-nql-track] {border-radius:999px!important}
                [data-nql-thumb] {background-color:white!important;border-radius:50%!important}
                [data-nql-before]::before,[data-nql-after]::after {background-color:white!important}
            `;
            (root === doc.documentElement ? doc.head || root : root).appendChild(style);
        }
        observer.observe(root, {subtree:true, childList:true, characterData:true,
            attributes:true, attributeFilter:['class','style','aria-checked','data-state','checked','role']});
    }
    function pale(value) {
        const c = value.match(/[\d.]+/g);
        return c && c.length >= 3 && (c.length < 4 || +c[3] > .6) && Math.min(...c.slice(0,3)) >= 190;
    }
    function coversPanel(el) {
        return innerWidth > 0 && innerHeight > 0 &&
            el.offsetWidth >= innerWidth * .88 && el.offsetHeight >= innerHeight * .58;
    }
    let settings = false;
    function controls(el) {
        if (!el.style) return false;
        const name = [el.localName, el.id, el.getAttribute('class'), el.getAttribute('role'),
            el.getAttribute('aria-label')].join(' ').toLowerCase();
        const set = (key, value) => {
            if (el.style.getPropertyValue(key) !== value && el.style.getPropertyPriority(key) !== 'important')
                el.style.setProperty(key, value, 'important');
        };
        if (el.matches('img,svg,image,canvas,input') && /switch|toggle/.test(name)) return true;
        if (el.closest('svg') && el.localName !== 'svg') return true;
        const mark = (key,value) => {
            if (!value) el.removeAttribute(key);
            else if (el.getAttribute(key) !== value) el.setAttribute(key,value);
        };
        const parent = el.parentElement || el.getRootNode().host;
        const inside = parent && parent.closest('[data-nql-track]');
        const candidate = /switch|toggle/.test(name) || inside || el.hasAttribute('data-nql-track');
        if (candidate) {
            const w = el.offsetWidth, h = el.offsetHeight;
            const round = (x,y) => y >= 10 && y <= 48 && Math.abs(x-y) <= 3;
            const thumb = inside && round(w,h) && !el.childElementCount && !el.textContent.trim();
            mark('data-nql-thumb',thumb ? '1' : '');
            if (thumb) return true;
            const track = w >= 22 && w <= 90 && h >= 14 && h <= 48 && w/h >= 1.35 && w/h <= 2.6
                && /switch|toggle/.test(name) && !/wrapper|label|icon|row|cell/.test(name)
                && !el.textContent.trim() && !el.querySelector('img,svg,canvas');
            let state = '';
            if (track) {
                const flag = el.getAttribute('aria-checked') || el.getAttribute('data-state');
                if (flag) state = /^(true|on|checked)$/.test(flag) ? 'on' :
                    /^(false|off|unchecked)$/.test(flag) ? 'off' : '';
                else if (/(^|[-_ ])(off|unchecked|inactive)(\b|_)/.test(name)) state = 'off';
                else if (/(^|[-_ ])(on|checked|active)(\b|_)/.test(name)) state = 'on';
                else if (inside) state = inside.getAttribute('data-nql-track');
                else {
                    el.removeAttribute('data-nql-track');
                    const rgb = getComputedStyle(el).backgroundColor.match(/[\d.]+/g);
                    if (rgb && (rgb.length === 3 || +rgb[3] > 0) &&
                        Math.max(...rgb.slice(0,3))-Math.min(...rgb.slice(0,3)) < 16) state = 'off';
                }
            }
            mark('data-nql-track',state);
            for (const side of ['before','after']) {
                const css = track && getComputedStyle(el,'::'+side);
                mark('data-nql-'+side,css && css.content !== 'none' &&
                    round(parseFloat(css.width),parseFloat(css.height)) ? '1' : '');
            }
            if (track || inside) return true;
        }
        if (settings && /(?:^|[-_ ])(?:back|arrow|chevron|navback|return)(?:[-_ ]|$)/.test(name)
                && el.getBoundingClientRect().width <= 60 && el.getBoundingClientRect().height <= 60) {
            set('color','rgb(255, 255, 255)');
            if (/^(img|svg|image)$/.test(el.localName) || !el.children.length)
                set('filter','brightness(0) invert(1)');
            return true;
        }
        return false;
    }
    function tint(el) {
        const css = getComputedStyle(el);
        const bg = css.backgroundColor, ink = css.color, image = css.backgroundImage;
        const gradient = image.match(/rgba?\([^)]+\)/g);
        if (image.includes('url(') && coversPanel(el)) {
            // Keep labels, icons and the smaller switch illustrations outside the dimming layer.
            if (el.style.backgroundBlendMode !== 'multiply')
                el.style.setProperty('background-blend-mode','multiply','important');
            if (el.style.backgroundColor !== 'rgb(30, 36, 45)')
                el.style.setProperty('background-color','#1e242d','important');
        } else if (gradient && !image.includes('url(') && gradient.every(stop =>
                pale(stop) || /^rgba\([^)]*,\s*0(?:\.0+)?\)$/.test(stop))) {
            el.style.setProperty('background-image',settings ? 'linear-gradient(#000,#000)' :
                'linear-gradient(#162334,#000000)','important');
        }
        if (!image.includes('url(') && el === doc.documentElement && bg === 'rgba(0, 0, 0, 0)')
            el.style.setProperty('background-color', '#000000', 'important');
        if (!image.includes('url(') && pale(bg)) el.style.setProperty('background-color',
            bg.startsWith('rgb(255, 255, 255') && el !== doc.body && el !== doc.documentElement && !coversPanel(el) ? '#1b1b1b' : '#000000', 'important');
        const c = ink.match(/[\d.]+/g);
        if (settings && el.childElementCount === 0 &&
                /^(device settings|general settings|cài đặt thiết bị|cài đặt chung)$/i.test(el.textContent.trim())) {
            if (el.style.color !== 'rgb(158, 158, 162)')
                el.style.setProperty('color','rgb(158, 158, 162)','important');
            return;
        }
        if (image.includes('url(') && !coversPanel(el)) return;
        if (c && (c.length === 3 || +c[3] > .45) && Math.max(...c.slice(0,3)) < 160 &&
            Math.max(...c.slice(0,3)) - Math.min(...c.slice(0,3)) < 48)
            el.style.setProperty('color', +c[0] > 95 ? '#bec0c6' : '#f1f2f4', 'important');
        // Keep light labels legible over canvases and third-party artwork.
        if (mini && !settings && css.textShadow === 'none' && Array.from(el.childNodes).some(
                n => n.nodeType === 3 && n.data.trim()) && pale(css.color))
            el.style.setProperty('text-shadow','0 1px 3px #000, 0 0 2px #000','important');
    }
    function visit(el) {
        if (el.nodeType === 3) {
            if (!vi || el.length > 96 || !el.parentElement || el.parentElement.closest(skip)) return;
            const key = el.data.normalize('NFC').replace(/[\u200b-\u200f\ufeff]/g,'')
                .trim().replace(/\s+/g,' ').toLowerCase();
            const label = firmware.test(key) ? 'Cập nhật phần mềm' : labels.get(key);
            if (label && label !== el.data) {
                el.data = label;
                if (label === 'Cập nhật phần mềm') el.parentElement.style.setProperty('white-space','normal','important');
            }
            return;
        }
        if (el.nodeType === 1) {
            const control = dark && controls(el);
            if (control && /^(svg|img|image)$/.test(el.localName)) return;
            if (dark && el.tagName === 'IMG' && coversPanel(el) &&
                /^(absolute|fixed)$/.test(getComputedStyle(el).position) &&
                el.style.filter !== 'brightness(0.16)')
                el.style.setProperty('filter','brightness(0.16)','important');
            if (el.matches(skip) || el.isContentEditable) return;
            if (dark && !control) tint(el);
            if (el.shadowRoot) { watch(el.shadowRoot); visit(el.shadowRoot); }
        }
        for (const child of el.childNodes) visit(child);
    }
    function flush() {
        scheduled = false;
        if (!doc.body) return;
        if (!enabled) {
            const text = doc.body.textContent;
            enabled = /abnormal (temperature|humidity) alert|device settings|general settings|split quick controls|device network|firmware|gỡ bỏ thiết bị|cài đặt thiết bị|all on.*all off|alarm clock|đồng hồ báo thức|bật tất cả.*tắt tất cả/is.test(text)
                || /deviceId|devId|groupId/.test(Object.keys((window.gzlConstant || {}).initialProperties || {}).join(' '));
            if (enabled) pending.add(doc.documentElement);
        }
        if (enabled && dark) {
            const next = /device settings|general settings|cài đặt thiết bị|cài đặt chung|gỡ bỏ thiết bị|remove device/i.test(doc.body.textContent);
            if (next !== settings) {
                settings = next;
                pending.add(doc.documentElement);
            }
        }
        const batch = [...pending];
        pending.clear();
        if (!enabled) return;
        for (const node of batch) if (node.isConnected) visit(node);
    }
    window.__nqlTuyaPanel = true;
    watch(doc.documentElement);
    if (!doc.body) doc.addEventListener("DOMContentLoaded", () => queue(doc.documentElement), {once:true});
    pending.add(doc.documentElement);
    flush();
    // Images and style sheets can finish loading after the first DOM mutation.
    doc.addEventListener('load', event => {
        if (event.target.tagName === 'IMG') queue(event.target);
        if (event.target.tagName === 'LINK') queue(doc.documentElement);
    }, true);
    window.addEventListener('resize', () => queue(doc.documentElement));
    return true;
}
