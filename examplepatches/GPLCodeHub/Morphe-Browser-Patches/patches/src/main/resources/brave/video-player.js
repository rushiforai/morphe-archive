// brave-video-controls-v1
// Runs in Brave's isolated cosmetic-filter world, once per eligible frame.
(() => {
    'use strict';
    if (!/^https?:$/.test(location.protocol) || !(document instanceof HTMLDocument)) return;

    const clamp = (value, min, max) => Math.max(min, Math.min(max, value));
    const time = value => {
        if (!Number.isFinite(value)) return 'LIVE';
        const s = Math.floor(Math.max(0, value));
        const part = n => String(n).padStart(2, '0');
        return (s >= 3600 ? Math.floor(s / 3600) + ':' : '') + part(Math.floor(s / 60) % 60) + ':' + part(s % 60);
    };
    const videos = () => [...document.querySelectorAll('video')];
    const visible = v => {
        const r = v.getBoundingClientRect();
        return Math.min(innerWidth, r.right) - Math.max(0, r.left) >= 150 &&
            Math.min(innerHeight, r.bottom) - Math.max(0, r.top) >= 80 &&
            v.checkVisibility({ visibilityProperty: true, opacityProperty: true });
    };
    const fullscreen = () => document.fullscreenElement;
    const queue = new Set();
    let player;
    const cfg = {
        enabled: true,
        floatingBar: true,
        longPressSpeed: true,
        doubleTapSeek: true,
        fitToScreen: true,
    };
    // The embedder posts five flags to the main frame only after video starts.
    // No script evaluation or DOM preferences on navigation or session restore.
    let synced = false;
    const subscribers = new WeakMap();
    function sendCfg(child) {
        const origin = subscribers.get(child);
        if (!origin) return;
        try { child.postMessage({ bvpConfigV1: cfg }, origin); } catch {}
    }
    function applyCfg(raw) {
        if (!raw || !Object.keys(cfg).every(k => typeof raw[k] === 'boolean')) return;
        const prev = { ...cfg };
        for (const k of Object.keys(cfg)) cfg[k] = raw[k];
        const changed = Object.keys(cfg).some(k => prev[k] !== cfg[k]);
        if (!synced || changed) {
            for (let i = 0; i < frames.length; i++) sendCfg(frames[i]);
            synced = true;
        }
        if (!changed) return;
        if (!cfg.enabled) {
            player?.dispose();
            player = null;
        } else if (!prev.enabled) {
            if (fullscreen()) syncFullscreen();
            else if (cfg.floatingBar) showCurrentVideo();
        } else if (player) {
            player.updateConfig(prev);
        } else if (cfg.floatingBar && !prev.floatingBar && !fullscreen()) {
            showCurrentVideo();
        }
    }
    function requestCfgSync() {
        if (document.hidden) return;
        if (window !== top) {
            parent.postMessage('__bvp_request_v1', '*');
            return;
        }
        try { console.log('__bvp_sync'); } catch {}
    }

    function onPlayerMessage(e) {
        // Native MessagePortProvider sends no source frame. Ignore web pages,
        // untrusted dispatchEvent calls and all unrelated messages.
        if (!e.isTrusted) return;
        if (window === top && e.source === null && typeof e.data === 'string') {
            const match = /^__bvp_cfg_v3:([01]{5})$/.exec(e.data);
            if (!match) return;
            const bits = match[1];
            applyCfg({
                enabled: bits[0] === '1', floatingBar: bits[1] === '1',
                longPressSpeed: bits[2] === '1', doubleTapSeek: bits[3] === '1',
                fitToScreen: bits[4] === '1',
            });
        } else if (window !== top && e.source === parent) {
            if (e.data?.bvpConfigV1) applyCfg(e.data.bvpConfigV1);
        } else if (e.data === '__bvp_request_v1' && /^https?:\/\//.test(e.origin)) {
            for (let i = 0; i < frames.length; i++) {
                if (frames[i] !== e.source) continue;
                subscribers.set(e.source, e.origin);
                if (synced) sendCfg(e.source);
                requestCfgSync();
                return;
            }
        }
    }
    addEventListener('message', onPlayerMessage, true);
    document.addEventListener('visibilitychange', () => {
        if (!document.hidden && (player || document.querySelector('video'))) requestCfgSync();
    });

    function showCurrentVideo() {
        const candidates = videos().filter(v => v.readyState && visible(v));
        const video = candidates.find(v => !v.paused) || candidates[0];
        if (video) select(video).show();
    }

    function select(video) {
        if (player?.video !== video) {
            player?.dispose();
            player = createPlayer(video);
        }
        return player;
    }

    function onPlayback({ target }) {
        if (!(target instanceof HTMLVideoElement)) return;
        requestCfgSync();
        if (!cfg.enabled || player?.busy() || !visible(target)) return;
        if (fullscreen() && !fullscreen().contains(target)) return;
        select(target).show();
    }
    document.addEventListener('playing', onPlayback, true);
    document.addEventListener('pointerdown', event => {
        if (!cfg.enabled) return;
        if (event.target === player?.host || fullscreen()) return;
        if (player?.busy()) {
            if (event.target === player.video) player.show();
            else player.dismissInline();
            return;
        }
        const video = videos().find(v => {
            if (!v.readyState || !visible(v)) return false;
            const r = v.getBoundingClientRect();
            return event.clientX >= r.left && event.clientX <= r.right &&
                event.clientY >= r.top && event.clientY <= r.bottom;
        });
        if (video) select(video).show();
    }, { capture: true, passive: true });

    document.addEventListener('fullscreenchange', () => {
        if (player || document.querySelector('video')) requestCfgSync();
        syncFullscreen();
    });
    function syncFullscreen() {
        if (!cfg.enabled) return;
        const root = fullscreen();
        const video = root && (root.matches('video') ? root :
            videos().filter(v => root.contains(v) && visible(v)).sort((a, b) => a.paused - b.paused)[0]);
        if (video) select(video).enter();
        else player?.leave();
    }
    addEventListener('pageshow', () => {
        const video = videos().find(v => !v.paused && visible(v));
        if (!video) return;
        requestCfgSync();
        if (cfg.enabled) select(video).show();
    });
    addEventListener('pagehide', () => {
        player?.dispose();
        player = null;
        queue.clear();
    });

    const icons = {
        add: 'M5 3h14M3 7h18v14H3zM12 10v8M8 14h8',
        check: 'm4 12 5 5L20 6',
        panel: 'M9 20H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h13a2 2 0 0 1 2 2v4M8 8h7M8 12h3M17 11l2 4 4 2-4 2-2 4-2-4-4-2 4-2z',
        pip: 'M3 3l7 7M4 10h6V4M14 4h7v9M3 14v6h8M14 16h7v5h-7z',
        full: 'M3 9V3h6M15 3h6v6M21 15v6h-6M9 21H3v-6',
        back: 'm15 5-7 7 7 7',
        more: 'M12 5h.1M12 12h.1M12 19h.1',
        play: 'M6 3v18l15-9Z',
        pause: 'M7 4h2v16H7zM15 4h2v16h-2z',
        next: 'M5 5v14l10-7zM18 5v14',
        previous: 'M19 5v14L9 12zM6 5v14',
        lock: 'M5 10h14v11H5zM8 10V7a4 4 0 0 1 8 0v3M12 14v3',
        unlock: 'M4 10h14v11H4zM11 10V7a4 4 0 0 1 8 0M11 14v3',
        size: 'M2 4h20v16H2zM9 10l-2 2 2 2M15 10l2 2-2 2',
        audio: 'M3 17v-5a9 9 0 0 1 18 0v5M3 14h5v7H5q-2 0-2-2zM21 14h-5v7h3q2 0 2-2z',
        rotate: 'm3 14 11-11 7 7-11 11zM15 22q7 0 7-7M9 2Q2 2 2 9',
        cc: 'M2 5h20v14H2zM10 10q-4-3-4 2t4 2M18 10q-4-3-4 2t4 2',
        quality: 'M2 5h20v14H2zM6 10v4M10 10v4M6 12h4M14 10v4q6 0 3-4z',
        speed: 'M4 18a10 10 0 1 1 16 0H4M12 14l6-6M11 14h2',
        repeat: 'M5 14V9q0-4 4-4h10l-3-3M19 5l-3 3M19 10v5q0 4-4 4H5l3 3M5 19l3-3',
        sleep: 'M3 4h6l-6 6h6M5 15a9 9 0 0 0 16-5q-8 7-7-7',
        cast: 'M3 8V4h18v16h-6M3 12a8 8 0 0 1 8 8M3 16a4 4 0 0 1 4 4M3 20h.1',
        download: 'M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4',
    };

    function element(tag, parent, className = '', text = '') {
        const node = document.createElement(tag);
        node.className = className;
        node.textContent = text;
        parent.append(node);
        return node;
    }

    function icon(button, name, label) {
        button.title = label;
        button.setAttribute('aria-label', label);
        const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        svg.setAttribute('viewBox', '0 0 24 24');
        const path = document.createElementNS(svg.namespaceURI, 'path');
        path.setAttribute('d', icons[name]);
        if (name === 'more') path.setAttribute('stroke-width', 3.6);
        if (['play', 'pause', 'next', 'previous'].includes(name)) path.setAttribute('fill', 'currentColor');
        svg.append(path);
        button.replaceChildren(svg);
    }

    function button(parent, name, label, handler) {
        const b = element('button', parent);
        b.type = 'button';
        if (name) icon(b, name, label);
        else b.textContent = label;
        b.addEventListener('click', handler);
        return b;
    }

    function createPlayer(video) {
        const controller = new AbortController();
        const listen = (target, type, handler, capture = false) =>
            target.addEventListener(type, handler, { signal: controller.signal, capture });
        const host = document.createElement('div');
        host.popover = 'manual';
        host.style.cssText = 'all:initial!important;position:fixed!important;inset:auto!important;' +
            'margin:0!important;pointer-events:none!important;overflow:visible!important;z-index:2147483647!important';
        const root = host.attachShadow({ mode: 'closed' });
        const sheet = new CSSStyleSheet();
        sheet.replaceSync(STYLES);
        root.adoptedStyleSheets = [sheet];
        document.documentElement.append(host);

        let expanded = false, mini = false, locked = false, audio = false, rotated = false;
        let fit = 0, hideTimer, toastTimer, sleepTimer, sleepAt = 0, animation;
        let drag, lastTap, holdTimer, tapTimer, gestureTime, repeatList = false, menuNotified = false;
        function notifyMenu(open) {
            if (menuNotified === open) return;
            menuNotified = open;
            try { console.log(open ? '__bvp_menu:1' : '__bvp_menu:0'); } catch {}
        }
        const original = new Map();
        function style(name, value) {
            if (!original.has(name)) original.set(name, [video.style.getPropertyValue(name), video.style.getPropertyPriority(name)]);
            video.style.setProperty(name, value, 'important');
        }
        function restore() {
            for (const [name, args] of original) video.style.setProperty(name, ...args);
            original.clear();
        }

        const bar = element('div', root, 'bar');
        button(bar, 'panel', 'Video controls', () => { expanded = true; show(); });
        const miniButton = button(bar, 'pip', 'Picture-in-picture', picture);
        button(bar, 'full', 'Fullscreen', enterFullscreen);
        const stage = element('dialog', root, 'stage');
        listen(stage, 'cancel', e => { e.preventDefault(); back(); });
        const touch = element('div', stage, 'touch');
        const top = element('div', stage, 'top');
        button(top, 'back', 'Back', back);
        const title = element('span', top);
        button(top, 'more', 'Player settings', settings);
        const center = element('div', stage, 'center');
        const previous = button(center, 'previous', 'Previous video', () => switchVideo(-1));
        const play = button(center, 'play', 'Play', togglePlay);
        const next = button(center, 'next', 'Next video', () => switchVideo(1));
        function toggleLock() {
            locked = !locked;
            icon(lock, locked ? 'lock' : 'unlock', locked ? 'Unlock controls' : 'Lock controls');
            toast(locked ? 'Screen locked' : 'Unlocked');
            show();
        }
        // Touch drags can suppress the next synthesized click in Chromium.
        // Handle a direct touch release once and keep click for mouse/keyboard.
        const lock = button(stage, 'unlock', 'Lock controls', e => {
            if (e.pointerType !== 'touch') toggleLock();
        });
        listen(lock, 'pointerup', e => {
            if (e.pointerType === 'touch' && e.isPrimary) toggleLock();
        });
        lock.className = 'lock';
        const bottom = element('div', stage, 'bottom');
        const seek = element('input', bottom);
        seek.type = 'range';
        seek.step = 'any';
        seek.setAttribute('aria-label', 'Seek');
        const row = element('div', bottom, 'row');
        const clock = element('span', row);
        const speedButton = button(row, 'speed', 'Playback speed', () => openSpeedMenu(closeMenu));
        button(row, 'size', 'Video size', () => {
            fit = (fit + 1) % 3;
            style('object-fit', ['contain', 'cover', 'fill'][fit]);
            toast(['Fit to screen', 'Crop to fill', 'Stretch to fill'][fit]);
        });
        const headphones = button(row, 'audio', 'Audio mode', () => {
            audio = !audio;
            if (audio) video.muted = false;
            headphones.classList.toggle('active', audio);
            show();
            toast(audio ? 'Audio mode · Enable Background play in Brave for screen-off audio' : 'Video mode');
        });
        const rotate = button(row, 'rotate', 'Rotate', rotateScreen);
        const full = button(row, 'full', 'Fullscreen', enterFullscreen);
        const menu = element('div', stage, 'menu');
        const message = element('div', root, 'toast');
        message.setAttribute('role', 'status');
        // Scope native-control suppression to the selected video and restore it on exit.
        const native = new CSSStyleSheet();
        const controlAttribute = 'data-brave-video-overlay';
        const hideNative = !video.hasAttribute(controlAttribute);
        native.replaceSync('video[' + controlAttribute + ']::-webkit-media-controls {display:none!important}');
        stage.hidden = bar.hidden = menu.hidden = message.hidden = true;

        function toast(text) {
            message.textContent = text;
            message.hidden = false;
            clearTimeout(toastTimer);
            toastTimer = setTimeout(() => { message.hidden = true; }, 1500);
        }

        function label(v) {
            return v.title || v.getAttribute('aria-label') || (v === video && document.title) ||
                v.currentSrc.split('/').pop().split('?')[0] || 'Video';
        }

        function position() {
            animation = 0;
            if (controller.signal.aborted) return;
            if (!video.isConnected || !host.isConnected) {
                dispose();
                player = null;
                return;
            }
            const fs = fullscreen();
            const r = video.getBoundingClientRect();
            const fill = fs && fs.contains(video);
            if ((fs && !fill) || (!fill && !visible(video))) {
                host.hidePopover();
                return;
            }
            const x = fill ? 0 : r.left;
            const y = fill ? 0 : r.top;
            const w = fill ? innerWidth : r.width;
            const h = fill ? innerHeight : r.height;
            for (const [prop, px] of Object.entries({ left: x, top: y, width: w, height: h })) {
                if (host.style.getPropertyValue(prop) !== px + 'px') host.style.setProperty(prop, px + 'px', 'important');
            }
            bar.classList.toggle('inside', y + h + 57 > innerHeight || mini);
            stage.classList.toggle('small', h < 250 || w < 430);
            if (!host.matches(':popover-open') && (!bar.hidden || !stage.hidden)) host.showPopover();
        }
        function schedule() {
            if (!animation && (!stage.hidden || !bar.hidden)) animation = requestAnimationFrame(position);
        }
        function autoHide() {
            clearTimeout(hideTimer);
            hideTimer = setTimeout(() => {
                if (!expanded) {
                    bar.hidden = true;
                    if (host.matches(':popover-open')) host.hidePopover();
                } else if (menu.hidden && !drag && !seek.matches(':active') && (!video.paused || locked)) {
                    stage.classList.add('hidden');
                }
            }, 3400);
        }
        function updateConfig(prev) {
            if (!cfg.longPressSpeed) {
                clearTimeout(holdTimer);
                if (drag?.mode === 'speed') stopGesture();
            }
            if (prev.doubleTapSeek !== cfg.doubleTapSeek) {
                clearTimeout(tapTimer);
                lastTap = null;
            }
            if (prev.fitToScreen !== cfg.fitToScreen && fullscreen()?.contains(video)) {
                fit = 0;
                if (cfg.fitToScreen) style('object-fit', 'contain');
                else if (original.has('object-fit')) {
                    video.style.setProperty('object-fit', ...original.get('object-fit'));
                    original.delete('object-fit');
                }
            }
            if (prev.floatingBar !== cfg.floatingBar && !expanded && !mini) show();
        }
        function show() {
            if (controller.signal.aborted) return;
            if (!cfg.enabled) {
                bar.hidden = stage.hidden = true;
                if (host.matches(':popover-open')) host.hidePopover();
                return;
            }
            if (!expanded && !mini && !cfg.floatingBar) {
                bar.hidden = stage.hidden = true;
                if (host.matches(':popover-open')) host.hidePopover();
                return;
            }
            if (expanded && hideNative && !document.adoptedStyleSheets.includes(native)) {
                video.setAttribute(controlAttribute, '');
                document.adoptedStyleSheets.push(native);
            }
            stage.hidden = !expanded;
            bar.hidden = expanded;
            stage.classList.remove('hidden');
            stage.classList.toggle('locked', locked);
            stage.classList.toggle('audio', audio);
            rotate.hidden = !fullscreen();
            full.hidden = !!fullscreen();
            title.textContent = label(video);
            updateControls();
            position();
            autoHide();
        }

        function updateControls() {
            icon(play, video.paused ? 'play' : 'pause', video.paused ? 'Play' : 'Pause');
            speedButton.classList.toggle('active', video.playbackRate !== 1);
            const speedLabel = 'Playback speed (' + video.playbackRate + '×)';
            speedButton.title = speedLabel;
            speedButton.setAttribute('aria-label', speedLabel);
            previous.style.visibility = adjacent(-1) ? '' : 'hidden';
            next.style.visibility = adjacent(1) ? '' : 'hidden';
            updateTime();
        }
        function bounds() {
            if (Number.isFinite(video.duration)) return [0, video.duration];
            const ranges = video.seekable;
            return ranges.length ? [ranges.start(ranges.length - 1), ranges.end(ranges.length - 1)] : [0, 0];
        }
        function updateTime() {
            if (!expanded || stage.classList.contains('hidden')) return;
            const [start, end] = bounds();
            seek.disabled = end <= start;
            seek.min = start;
            seek.max = end;
            const now = gestureTime ?? video.currentTime;
            seek.value = now;
            const progress = (now - start) / (end - start || 1) * 100;
            seek.style.setProperty('--progress', clamp(progress, 0, 100) + '%');
            clock.textContent = time(now) + ' / ' + time(video.duration);
        }
        function togglePlay() {
            if (video.paused) video.play().catch(() => toast('Start playback on the website'));
            else video.pause();
            show();
        }
        listen(seek, 'input', () => {
            video.currentTime = seek.valueAsNumber;
            updateTime();
            autoHide();
        });


        function toggleQueue() {
            if (queue.has(video)) queue.delete(video);
            else queue.add(video);
            toast(queue.has(video) ? 'Added to page playlist' : 'Removed from playlist');
            show();
        }
        function adjacent(step) {
            for (const v of queue) if (!v.isConnected) queue.delete(v);
            if (queue.has(video) && queue.size > 1) {
                const items = [...queue];
                const i = items.indexOf(video) + step;
                return items[repeatList ? (i + items.length) % items.length : i];
            }
            const container = video.closest('.html5-video-player, #player, ytm-player');
            const link = container?.querySelector(step === 1 ?
                '.ytp-next-button, .player-controls-next-button' :
                '.ytp-prev-button, .player-controls-previous-button');
            if (link && !link.matches(':disabled,[aria-disabled=true]')) return link;
            const items = videos().filter(v => v.clientWidth >= 150 && v.clientHeight >= 80);
            return items[items.indexOf(video) + step];
        }
        async function switchVideo(step, target = adjacent(step)) {
            if (!target || target === video) return;
            const wasFull = !!fullscreen();
            await back();
            if (!(target instanceof HTMLVideoElement)) {
                target.click();
                return;
            }
            video.pause();
            target.scrollIntoView({ block: 'center' });
            const nextPlayer = select(target);
            nextPlayer.repeat(repeatList);
            if (target.ended) target.currentTime = 0;
            target.play().catch(() => nextPlayer.show());
            if (wasFull) nextPlayer.enterFullscreen();
            else nextPlayer.show();
        }
        function enterFullscreen() {
            if (mini) stopMini();
            video.requestFullscreen({ navigationUI: 'hide' }).catch(() => {
                expanded = true;
                show();
                toast('Fullscreen unavailable in this frame');
            });
        }
        function enter() {
            if (!cfg.enabled) return;
            if (mini) stopMini();
            if (cfg.fitToScreen) {
                fit = 0;
                style('object-fit', 'contain');
            }
            host.hidePopover();
            // Chromium makes siblings of a fullscreen video inert. A modal
            // dialog keeps the controls interactive without moving the video.
            if (!stage.open) stage.showModal();
            expanded = true;
            show();
            if (video.videoWidth > video.videoHeight && innerHeight > innerWidth) {
                orient('landscape', false);
            }
        }
        async function orient(direction, notify) {
            try {
                await screen.orientation.lock(direction);
                if (fullscreen() && !controller.signal.aborted) rotated = true;
                else screen.orientation.unlock();
            } catch {
                if (notify) toast('Enable auto-rotate on your device');
            }
        }
        function rotateScreen() {
            orient(innerWidth > innerHeight ? 'portrait' : 'landscape', true);
        }
        function resetStage() {
            stage.close();
            lastTap = null;
            clearTimeout(tapTimer);
            stopGesture();
            if (rotated) screen.orientation.unlock();
            rotated = locked = audio = expanded = false;
            fit = 0;
            headphones.classList.remove('active');
            icon(lock, 'unlock', 'Lock controls');
            menu.hidden = true;
            notifyMenu(false);
            const index = document.adoptedStyleSheets.indexOf(native);
            if (index !== -1) document.adoptedStyleSheets.splice(index, 1);
            if (hideNative) video.removeAttribute(controlAttribute);
            if (!mini) restore();
        }
        function leave() {
            resetStage();
            show();
        }
        async function back() {
            if (fullscreen()) {
                try { await document.exitFullscreen(); } catch { toast('Use the system Back button'); }
            } else {
                if (mini) stopMini();
                leave();
            }
        }
        function stopMini() {
            mini = false;
            if (video.matches(':popover-open')) video.hidePopover();
            video.removeAttribute('popover');
            restore();
            icon(miniButton, 'pip', 'Picture-in-picture');
        }
        async function picture() {
            if (mini) return back();
            if (document.pictureInPictureElement === video) {
                await document.exitPictureInPicture().catch(() => {});
                return;
            }
            if (document.pictureInPictureEnabled && !video.disablePictureInPicture) {
                try {
                    await video.requestPictureInPicture();
                    return;
                } catch { /* Some Android builds only support in-page playback. */ }
            }
            if (video.hasAttribute('popover')) return toast('Picture-in-picture unavailable');
            await back();
            if (controller.signal.aborted || fullscreen()) return;
            try {
                video.popover = 'manual';
                video.showPopover();
            } catch {
                video.removeAttribute('popover');
                return toast('Picture-in-picture unavailable');
            }
            mini = true;
            for (const [key, value] of Object.entries({
                position: 'fixed', inset: 'auto 12px 16px auto', margin: '0', padding: '0', border: '0',
                width: 'min(74vw, 340px)', height: 'auto', 'max-height': '55vh',
                'aspect-ratio': '16/9', 'object-fit': 'contain', transform: 'none', background: 'black',
            })) style(key, value);
            host.hidePopover();
            icon(miniButton, 'back', 'Return to page');
            show();
            toast('Mini player in this tab');
        }

        // The website retains its MediaSource, login, captions and adaptive streaming.
        // For a plain <video> with labeled <source> alternatives, preserve position on switch.
        function sources() {
            if (video.srcObject || !/^https?:/.test(video.currentSrc)) return [];
            const choices = [];
            for (const source of video.querySelectorAll('source[src]')) {
                const name = source.getAttribute('label') || source.getAttribute('size') ||
                    source.dataset.quality || source.dataset.res || source.getAttribute('res');
                if (!name || !/^https?:/.test(source.src) || (source.type && !video.canPlayType(source.type))) continue;
                choices.push({ name: /^\d+$/.test(name) ? name + 'p' : name, src: source.src });
            }
            return choices.some(c => c.src === video.currentSrc) ? choices : [];
        }
        function changeQuality(src) {
            if (src === video.currentSrc) return;
            const { currentTime, paused, playbackRate, currentSrc } = video;
            const cancel = () => {
                video.removeEventListener('loadedmetadata', resume);
                video.removeEventListener('error', failed);
            };
            const resume = () => {
                cancel();
                video.currentTime = currentTime;
                video.playbackRate = playbackRate;
                if (!paused) video.play().catch(() => {});
            };
            const failed = () => {
                video.removeEventListener('error', failed);
                video.src = currentSrc;
                toast('Quality unavailable · restoring video');
            };
            video.addEventListener('loadedmetadata', resume, { once: true, signal: controller.signal });
            video.addEventListener('error', failed, { once: true, signal: controller.signal });
            video.src = src;
        }
        // Some adaptive players expose their quality list as ordinary controls.
        // Delegate to them instead of replacing their MediaSource URL.
        function qualityOptions() {
            const container = video.closest('.html5-video-player, #player, ytm-player, .video-js, .plyr, .jwplayer');
            const options = [];
            const selector = '.ytp-quality-menu [role=menuitemradio], .vjs-quality-selector [role=menuitemradio], ' +
                '.plyr__menu [data-plyr=quality][value], .jw-settings-submenu-quality button';
            for (const entry of container?.querySelectorAll(selector) || []) {
                const name = entry.textContent.trim().match(/^(?:auto|[0-9]{3,4}p(?:[0-9]{2})?)/i)?.[0];
                if (!name || entry.matches(':disabled,[aria-disabled=true]')) continue;
                options.push({
                    name, active: entry.getAttribute('aria-checked') === 'true',
                    choose: () => entry.isConnected ? entry.click() : website('quality'),
                });
            }
            if (options.length > 1) return options;
            return sources().map(({ name, src }) => ({
                name, active: src === video.currentSrc, choose: () => changeQuality(src),
            }));
        }
        function siteControls(kind) {
            const container = video.closest('.html5-video-player, #player, ytm-player, .video-js, .plyr, .jwplayer');
            const target = container?.querySelector(kind === 'captions' ?
                '.ytp-subtitles-button, .player-controls-cc-button, .vjs-subs-caps-button button, [data-plyr="captions"]' :
                '.ytp-settings-button, .player-settings-icon, .player-controls-settings-button, [data-plyr="settings"], .jw-icon-settings');
            return target && !target.matches(':disabled,[aria-disabled=true]') ? target : null;
        }
        async function website(kind) {
            await back();
            bar.hidden = true;
            const control = kind && siteControls(kind);
            if (control) control.click();
            else if (kind) toast('Use the website’s ' + kind + ' controls');
        }
        function openMenu(name, close = settings) {
            clearTimeout(hideTimer);
            menu.replaceChildren();
            const header = element('div', menu, 'header');
            button(header, 'back', 'Close menu', close);
            element('strong', header, '', name);
            menu.hidden = false;
            menu.scrollTop = 0;
            notifyMenu(true);
        }
        function closeMenu() {
            menu.hidden = true;
            notifyMenu(false);
            show();
        }
        function option(name, value, handler, path) {
            const b = button(menu, path, name, handler);
            if (path) element('span', b, '', name);
            element('span', b, 'value', value);
            return b;
        }
        function choices(title, values, current, selectValue, close = settings) {
            openMenu(title, close);
            for (const [value, label] of values) {
                const b = option(label, current === value ? '✓' : '', () => {
                    closeMenu();
                    selectValue(value);
                });
                b.classList.toggle('active', current === value);
            }
        }
        function openSpeedMenu(close = settings) {
            choices('Playback speed', [0.25, 0.5, 0.75, 1, 1.25, 1.5, 1.75, 2, 2.5, 3, 4].map(v => [v, v + '×']),
                video.playbackRate, v => { video.playbackRate = v; updateControls(); }, close);
            const slider = element('input', menu);
            slider.type = 'range';
            slider.min = 0.25;
            slider.max = 4;
            slider.step = 0.05;
            slider.value = video.playbackRate;
            slider.setAttribute('aria-label', 'Fine-tune speed');
            slider.oninput = () => {
                video.playbackRate = slider.valueAsNumber;
                menu.querySelector('strong').textContent = video.playbackRate + '×';
                updateControls();
            };
            menu.children[0].after(slider);
        }
        function settings() {
            openMenu('Video player', closeMenu);
            const tracks = [...video.textTracks].filter(t => ['captions', 'subtitles'].includes(t.kind));
            const active = tracks.find(t => t.mode === 'showing');
            const trackLabel = t => t.label || t.language || 'CC';
            option('Subtitles', tracks.length ? active ? trackLabel(active) : 'Off' : 'Website', () => {
                if (!tracks.length) return website('captions');
                choices('Subtitles', [[null, 'Off'], ...tracks.map(t => [t, trackLabel(t)])], active || null,
                    selected => tracks.forEach(t => { t.mode = selected === t ? 'showing' : 'disabled'; }));
            }, 'cc');

            const variants = qualityOptions();
            if (variants.length > 1) {
                const line = element('div', menu, 'quality');
                element('span', line, '', 'Quality');
                for (const { name, active, choose } of variants) {
                    const b = button(line, null, name, () => { closeMenu(); choose(); });
                    b.classList.toggle('active', active);
                }
            } else {
                const value = video.videoHeight ? video.videoHeight + 'p · Website' : 'Website';
                option('Quality', value, () => website('quality'), 'quality');
            }
            option('Playback speed', video.playbackRate + '×', () => openSpeedMenu(settings), 'speed');
            const repeat = video.loop ? 'One' : repeatList ? 'List' : 'Off';
            option('Repeat', repeat, () => {
                const modes = [['Off', 'Off'], ['One', 'Repeat one']];
                if (queue.has(video) && queue.size > 1) modes.push(['List', 'Repeat playlist']);
                choices('Repeat', modes, repeat, value => {
                    video.loop = value === 'One';
                    repeatList = value === 'List';
                });
            }, 'repeat');
            const minutes = Math.max(0, Math.ceil((sleepAt - Date.now()) / 60000));
            option('Sleep timer', minutes ? minutes + ' min' : 'Off', () => {
                choices('Sleep timer', [0, 5, 10, 15, 20, 30, 45, 60, 90, 120].map(v => [v, v ? v + ' min' : 'Off']),
                    minutes, setSleep);
            }, 'sleep');
            option('Playlist', String(queue.size), () => {
                openMenu('Page playlist');
                option(queue.has(video) ? 'Remove this video' : 'Add this video', '', () => {
                    toggleQueue();
                    closeMenu();
                });
                for (const v of queue) option(label(v), v === video ? '✓' : '', () => {
                    closeMenu();
                    switchVideo(1, v);
                });
            }, 'add');
            if (video.remote && !video.disableRemotePlayback) {
                option('Cast', '', () => {
                    closeMenu();
                    video.remote.prompt().catch(() => toast('No cast device available'));
                }, 'cast');
            }
            if (/^https?:/.test(video.currentSrc) && new URL(video.currentSrc).origin === location.origin &&
                !video.mediaKeys && !video.controlsList.contains('nodownload')) {
                option('Download video', '', () => {
                    const link = document.createElement('a');
                    link.href = video.currentSrc;
                    link.download = '';
                    link.click();
                    closeMenu();
                }, 'download');
            }
            option('Website controls', '', () => website(), 'back');
        }
        function setSleep(minutes) {
            clearTimeout(sleepTimer);
            sleepAt = minutes ? Date.now() + minutes * 60000 : 0;
            if (minutes) sleepTimer = setTimeout(() => {
                sleepAt = 0;
                video.pause();
                toast('Sleep timer ended');
            }, minutes * 60000);
            toast(minutes ? 'Pause in ' + minutes + ' min' : 'Sleep timer off');
        }


        // Only the opt-in stage owns touch input. The floating bar leaves the
        // site's gestures and page scrolling alone.
        function stopGesture() {
            clearTimeout(holdTimer);
            if (drag?.mode === 'speed') {
                clearTimeout(toastTimer);
                message.hidden = true;
                message.textContent = '';
                video.playbackRate = drag.rate;
            }
            drag = null;
            gestureTime = null;
        }
        function tap(x) {
            const now = performance.now();
            const side = x < 0.35 ? -1 : x > 0.65 ? 1 : 0;
            clearTimeout(tapTimer);
            if (lastTap?.side === side && now - lastTap.time < 300) {
                lastTap = null;
                if (!side) return togglePlay();
                if (!cfg.doubleTapSeek) {
                    if (stage.classList.contains('hidden')) show();
                    else stage.classList.add('hidden');
                    return;
                }
                const [start, end] = bounds();
                if (end > start) {
                    video.currentTime = clamp(video.currentTime + side * 10, start, end);
                    toast(side === 1 ? '+10 s' : '−10 s');
                } else toast('Live stream');
                return;
            }
            lastTap = { time: now, side };
            tapTimer = setTimeout(() => {
                if (stage.classList.contains('hidden')) show();
                else stage.classList.add('hidden');
            }, 300);
        }
        listen(touch, 'contextmenu', e => e.preventDefault());
        listen(touch, 'pointerdown', e => {
            if (drag || e.button !== 0) return;
            clearTimeout(tapTimer);
            touch.setPointerCapture(e.pointerId);
            const r = touch.getBoundingClientRect();
            drag = {
                id: e.pointerId, x: e.clientX, y: e.clientY, fraction: (e.clientX - r.left) / r.width,
                time: video.currentTime, rate: video.playbackRate, width: r.width, height: r.height,
            };
            if (locked || !menu.hidden || video.paused || !cfg.longPressSpeed) return;
            holdTimer = setTimeout(() => {
                if (!cfg.longPressSpeed || !drag || drag.id !== e.pointerId) return;
                drag.rate = video.playbackRate;
                drag.mode = 'speed';
                video.playbackRate = 2;
                toast('2×  ▶▶');
            }, 420);
        });
        listen(touch, 'pointermove', e => {
            if (e.pointerId !== drag?.id || locked || !menu.hidden) return;
            const dx = e.clientX - drag.x;
            const dy = drag.y - e.clientY;
            if (!drag.mode) {
                if (Math.max(Math.abs(dx), Math.abs(dy)) < 9) return;
                clearTimeout(holdTimer);
                drag.mode = Math.abs(dx) > Math.abs(dy) ? 'seek' : 'ignore';
            }
            if (drag.mode === 'speed') {
                const rate = clamp(Math.round((2 + (dx + dy) * 0.01) * 10) / 10, 0.25, 4);
                video.playbackRate = rate;
                toast(rate + '×  ▶▶');
            } else if (drag.mode === 'seek') {
                const [start, end] = bounds();
                if (end <= start) return toast('Live stream');
                gestureTime = clamp(drag.time + dx / drag.width * Math.min(end - start, 180), start, end);
                updateTime();
                toast(time(gestureTime) + ' / ' + time(video.duration));
            }
        });
        listen(touch, 'pointerup', e => {
            if (e.pointerId !== drag?.id) return;
            if (locked) show();
            else if (!menu.hidden) closeMenu();
            else if (!drag.mode) tap(drag.fraction);
            else if (gestureTime != null) video.currentTime = gestureTime;
            stopGesture();
            autoHide();
        });
        for (const event of ['pointercancel', 'lostpointercapture']) {
            listen(touch, event, e => { if (e.pointerId === drag?.id) stopGesture(); });
        }
        listen(window, 'blur', stopGesture);
        listen(document, 'visibilitychange', () => { if (document.hidden) stopGesture(); });
        listen(stage, 'click', e => {
            if (menu.hidden && e.target !== touch) autoHide();
        });
        // Keep page-level video click handlers from interpreting a button press as a tap.
        for (const type of ['click', 'dblclick', 'pointerdown', 'pointerup', 'touchstart', 'touchend']) {
            listen(root, type, e => e.stopPropagation());
        }
        listen(video, 'timeupdate', () => {
            if (sleepAt && Date.now() >= sleepAt) {
                setSleep(0);
                video.pause();
            }
            updateTime();
            schedule();
        });
        listen(video, 'play', () => { updateControls(); autoHide(); });
        listen(video, 'pause', () => { if (expanded) show(); });
        listen(video, 'ended', () => {
            if (queue.has(video) && queue.size > 1) switchVideo(1);
        });
        listen(window, 'resize', schedule);
        listen(window, 'scroll', schedule, true);
        const resize = new ResizeObserver(() => {
            if (controller.signal.aborted) return;
            if (video.isConnected) schedule();
            else {
                queue.delete(video);
                dispose();
                player = null;
            }
        });
        resize.observe(video);
        function dispose() {
            controller.abort();
            resize.disconnect();
            cancelAnimationFrame(animation);
            clearTimeout(sleepTimer);
            clearTimeout(hideTimer);
            clearTimeout(toastTimer);
            if (mini) stopMini();
            resetStage();
            host.remove();
        }
        return {
            video, host, show, enter, enterFullscreen, leave, dispose, updateConfig,
            busy: () => mini || expanded,
            dismissInline: () => { if (!mini) leave(); },
            repeat: value => { repeatList = value; },
        };
    }

    const STYLES = `
        :host(:not(:popover-open)) { display:none!important; }
        * { box-sizing:border-box; color:#fff; font:500 14px/1.25 system-ui,sans-serif;
            -webkit-tap-highlight-color:transparent; user-select:none; direction:ltr; }
        [hidden] { display:none!important; }
        button { display:flex; flex:none; align-items:center; justify-content:center; cursor:pointer;
            border:none; background:transparent; padding:0; width:46px; height:46px;
            border-radius:24px; touch-action:manipulation; }
        button:active { background:#ffffff33; }
        button.active, button.active span { color:#ff836a; }
        svg { width:23px; height:23px; fill:none; stroke:currentColor; stroke-width:1.9;
            stroke-linejoin:round; stroke-linecap:round; pointer-events:none; color:inherit; }
        .bar,.stage,.menu,.toast { position:absolute; pointer-events:auto; }
        .bar { display:flex; right:8px; top:calc(100% + 8px); border-radius:32px; padding:0 7px;
            background:#282d31df; backdrop-filter:blur(12px); box-shadow:0 2px 8px #0003; }
        .bar.inside { top:8px; }
        .bar button { width:40px; height:44px; }
        .bar svg { width:21px; height:21px; }
        .toast { pointer-events:none; left:50%; top:13%; transform:translateX(-50%);
            padding:9px 18px; text-align:center; border-radius:24px; background:#292b30e8;
            width:max-content; max-width:85%; }
        .stage,.touch { position:absolute; inset:0; overflow:hidden; }
        .stage::backdrop { background:none; }
        .stage { margin:0; border:none; padding:0; display:block; max-width:none; max-height:none; width:100%; height:100%;
            background:linear-gradient(#000a,transparent 35%,transparent 60%,#000b);
            --edge:max(10px,env(safe-area-inset-left),env(safe-area-inset-right),3%); }
        .stage.hidden,.stage.locked { background:none; }
        .stage.audio { background:#09090a; }
        .touch { touch-action:none; }
        .top,.center,.row,.header,.quality { display:flex; align-items:center; }
        .top,.bottom { position:absolute; left:var(--edge); right:var(--edge); }
        .top { top:max(4px,env(safe-area-inset-top)); }
        .top span,.header strong { text-align:center; flex:1; font-size:16px; overflow:hidden;
            text-overflow:ellipsis; white-space:nowrap; }
        .center { position:absolute; left:50%; top:50%; transform:translate(-50%,-50%); gap:22px; }
        .center button { width:58px; height:58px; }
        .center svg { width:30px; height:30px; }
        .center button:nth-child(2) svg { width:35px; height:35px; }
        .lock { position:absolute; right:var(--edge); top:50%; transform:translateY(-50%);
            background:#0003; border:1px solid #fff2; }
        .bottom { bottom:max(5px,env(safe-area-inset-bottom)); }
        .row span { flex:1; font-variant-numeric:tabular-nums; }
        .row button { width:56px; }
        input { appearance:none; display:block; border:0; width:100%; height:26px; margin:0; cursor:pointer;
            background:linear-gradient(to right,#fff var(--progress,0%),#ffffff45 0) center/100% 5px no-repeat; touch-action:none; }
        input::-webkit-slider-thumb { appearance:none; width:16px; height:16px; background:white; border-radius:50%; }
        .stage:has(.menu:not([hidden])) > :not(.touch,.menu),
        .stage.hidden > :not(.touch), .stage.locked > :not(.touch,.lock) { display:none; }
        .small button { width:40px; height:40px; }
        .small .row span { font-size:12px; }
        .small .top span { font-size:14px; }
        .small .center { gap:10px; }
        .small .bottom { bottom:0; }
        .small input { height:20px; }
        .menu { inset:0 0 0 auto; width:min(350px,100%); background:#0b0c0ef2; overflow:auto;
            overscroll-behavior:contain; padding:0 12px 12px; scrollbar-width:none; }
        .header { padding-right:46px; min-height:48px; position:sticky; top:0; background:#0b0c0e; }
        .header strong { font-weight:600; }
        .menu > button,.quality { padding:0 10px; width:100%; min-height:46px; height:auto; gap:12px;
            justify-content:start; border-radius:8px; text-align:left; }
        .menu svg { flex:none; width:20px; height:20px; }
        .menu .value { margin-left:auto; color:#bbb; }
        .menu > button span { overflow:hidden; white-space:nowrap; text-overflow:ellipsis; }
        .quality { overflow-x:auto; scrollbar-width:none; gap:5px; }
        .quality button { background:#ffffff17; width:auto; padding:0 13px; height:34px; }
        .menu input { margin:10px 0; }
    `;
    if (videos().some(v => !v.paused && v.readyState)) requestCfgSync();
})();
