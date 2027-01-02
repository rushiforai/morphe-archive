// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

// Stored with the two palettes. No bridge, page content or remote dependencies.
internal val webStyle = """
(() => {
    const root = document.documentElement;
    if (!root || !document.body || root.hasAttribute('data-nql-dark') ||
        document.querySelector('input[type=password],input[autocomplete^=cc-]')) return;
    root.setAttribute('data-nql-dark', '');
    const black = __THEME__ === 1;
    const base = black ? '#000' : '#161616', card = black ? '#161616' : '#212121';
    const line = black ? '#303030' : '#3c3c3c';
    const set = (e,k,v) => e.style.setProperty(k,v,'important');
    const rgb = str => (str.match(/[0-9.]+/g) || []).map(Number);
    const neutral = ([r,g,b,a=1]) => a > .55 && Math.max(r,g,b)-Math.min(r,g,b) < 35;
    const style = document.createElement('style');
    style.textContent = 'html[data-nql-dark]{color-scheme:dark} ' +
        'html[data-nql-dark] ::placeholder{color:#bcbfc3!important;opacity:1}';
    (document.head || root).appendChild(style);

    // Only invert white-paper line drawings. Skip photos, translucent artwork,
    // third-party images without CORS, canvases and all video elements.
    function diagram(img) {
        if (!img.complete || img.naturalWidth < 240 || img.naturalHeight < 110 ||
            img.hasAttribute('data-nql-paper') || getComputedStyle(img).filter !== 'none') return;
        try {
            const canvas = document.createElement('canvas');
            canvas.width = canvas.height = 32;
            const ctx = canvas.getContext('2d');
            ctx.drawImage(img,0,0,32,32);
            const data = ctx.getImageData(0,0,32,32).data;
            let white=0, ink=0, color=0;
            for (let i=0; i<data.length; i+=4) {
                const r=data[i],g=data[i+1],b=data[i+2];
                if (data[i+3]<245 || Math.max(r,g,b)-Math.min(r,g,b)>26) color++;
                else if (r>240) white++;
                else if (r<190) ink++;
            }
            if (white>650 && ink>6 && color<12) {
                img.setAttribute('data-nql-paper','');
                set(img,'filter','invert(1) hue-rotate(180deg) brightness(1.4)');
            }
        } catch (_) {}
    }
    function paint(e) {
        if (!e.style || e.matches('video,canvas,iframe,script,style,svg,svg *,picture,source,object,embed')) return;
        if (e.tagName==='IMG') { diagram(e); return; }
        const css=getComputedStyle(e);
        const bg=rgb(css.backgroundColor), fg=rgb(css.color);
        const isRoot=e===root || e===document.body;
        const control=e.matches('input,button,select,textarea,header,nav,footer,[role=button],[role=toolbar]');
        const light=neutral(bg) && bg[0]>120;
        const surface=light || (isRoot && (bg[3]===0 || neutral(bg)));
        if (surface) set(e,'background-color',isRoot ? base : control || bg[0]>246 ? card : base);
        const accent=!neutral(bg) && (bg[3]===undefined || bg[3]>.55);
        if (accent && bg[1]>155 && neutral(fg)) set(e,'color','#102022');
        else if (!accent && neutral(fg) && fg[0]<176)
            set(e,'color',e.matches('a,[role=link]') ? '#50dacf' : fg[0]<95 ? '#f5f5f5' : '#c3c6ca');
        if (css.borderTopStyle!=='none' && neutral(rgb(css.borderTopColor))) set(e,'border-color',line);
        if (e.tagName==='HR') set(e,'background-color',line);
    }
    function visit(node) {
        if (node.nodeType!==1) return;
        paint(node);
        node.querySelectorAll('*').forEach(paint);
    }
    visit(root);
    document.addEventListener('load',ev => {
        if (ev.target.tagName==='IMG') diagram(ev.target);
    },true);
    // Watch new help sections and client-side routes without watching our own style writes.
    new MutationObserver(changes => {
        for (const change of changes) change.addedNodes.forEach(visit);
    }).observe(root,{childList:true,subtree:true});
})();
""".trimIndent()
