package app.mcpengu.extension.sbrextensions;

/**
 * Markup of the {@code internet://extensions} page: a port of Chromium's
 * chrome://extensions (list, details view, keyboard shortcuts, developer mode with Load
 * unpacked / Pack extension / Update, Chrome Web Store and file installs) drawn in
 * One UI style to match Samsung Internet.
 *
 * Everything the page knows comes from {@link SbxPageBridge.Bridge}; extension names,
 * descriptions and manifest strings are untrusted and only ever reach the DOM through
 * textContent. Routing is hash based ({@code #/details/<id>}, {@code #/shortcuts}) so the
 * browser's back gesture walks the views; Chromium's own deep links
 * ({@code ?id=<id>}, {@code /shortcuts}) arrive from Java as the initial route.
 *
 * Text blocks: no backslashes anywhere below, so nothing is escaped by javac.
 */
final class SbxPageHtml {
    private SbxPageHtml() { }

    /**
     * The page; {@code dark} follows Samsung's own Dark mode, which web content never sees as
     * prefers-color-scheme (it force-darkens pages instead). An explicit dark color-scheme
     * also keeps that filter off the page.
     */
    static String page(String token, String route, boolean dark) {
        if (token == null || !token.matches("[0-9a-f]{32}")) {
            throw new IllegalArgumentException("invalid bridge token");
        }
        String safeRoute = (route != null && route.matches("^(|shortcuts|details/[a-p]{32})$"))
                ? route : "";
        String head = HEAD.replace("%DARK%", DARK);
        if (dark) head = head.replace("<html>", "<html class=dark>");
        return head + BODY + "<script>const T='" + token + "',R='" + safeRoute + "';"
                + SCRIPT + "</script></body></html>";
    }

    private static final String DARK = "--bg:#010101;--card:#171717;--fg:#fafafa;--fg2:#a1a1a1;"
            + "--div:#2b2b2b;--acc:#3e91ff;--accbg:rgba(62,145,255,.16);--red:#ff5245;--field:#262626;"
            + "--trk:#4a4a4a;--thumb:#171717;--shadow:0 8px 28px rgba(0,0,0,.6);--snack:#e8e8e8;"
            + "--chip:#262626";

    private static final String HEAD = """
<!DOCTYPE html><html><head><meta charset=utf-8>
<meta name=viewport content="width=device-width,initial-scale=1,viewport-fit=cover">
<meta name=color-scheme content="light dark">
<title>Extensions</title><style>
:root{color-scheme:light dark;--bg:#f2f2f2;--card:#fcfcfc;--fg:#000;--fg2:#6e6e6e;--div:#e3e3e3;
--acc:#0381fe;--accbg:rgba(3,129,254,.1);--red:#e2382c;--field:#e6e6e6;--trk:#d4d4d4;--thumb:#fcfcfc;
--shadow:0 8px 28px rgba(0,0,0,.18);--snack:#3a3a3a;--chip:#ebebeb}
@media (prefers-color-scheme:dark){:root{%DARK%}}
:root.dark{color-scheme:dark;%DARK%}
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;background:var(--bg);color:var(--fg)}
body{font:15px/1.4 system-ui,"SamsungOne",Roboto,sans-serif;min-height:100vh;overflow-x:hidden}
button{font:inherit;color:inherit;background:none;border:0;padding:0;cursor:pointer}
.wrap{max-width:760px;margin:0 auto;padding:0 12px 20px}
.hero{display:flex;flex-direction:column;padding:0 12px 20px}
.hero h1{font-size:34px;font-weight:700;margin:0;letter-spacing:-.2px;line-height:1.15}
.hero .sub{color:var(--fg2);font-size:14px;margin-top:4px}
.bar{position:sticky;top:0;z-index:5;height:56px;display:flex;align-items:center;gap:4px;
padding:0 6px;background:var(--bg)}
.bar .t{flex:1;font-size:19px;font-weight:700;opacity:0;transition:opacity .15s;
white-space:nowrap;overflow:hidden;text-overflow:ellipsis;padding-left:6px}
.bar.solid .t,.bar.always .t{opacity:1}
.ib{width:44px;height:44px;border-radius:50%;display:grid;place-items:center;flex:none}
.ib:active{background:var(--field)}
.ib svg{width:24px;height:24px;fill:none;stroke:var(--fg);stroke-width:1.8;stroke-linecap:round;
stroke-linejoin:round}
.search{flex:1;display:none;align-items:center;height:42px;border-radius:21px;background:var(--field);
padding:0 14px;gap:8px}
.search input{flex:1;border:0;background:none;font:inherit;font-size:16px;color:var(--fg);outline:0;
min-width:0}
.bar.searching .t,.bar.searching .hide-s{display:none}.bar.searching .search{display:flex}
.card{background:var(--card);border-radius:26px;margin:0 0 12px;overflow:hidden}
.sect{font-size:14px;font-weight:700;color:var(--fg2);margin:20px 18px 8px}
.row{display:flex;align-items:center;gap:14px;padding:16px 22px;min-height:60px;position:relative}
.row+.row:before,.ext+.ext:before{content:"";position:absolute;top:0;left:22px;right:22px;
border-top:1px solid var(--div)}
.row.tap:active,.lnk:active{background:var(--field)}
.row .tx{flex:1;min-width:0}.row .ti{font-size:17px}.row .su{font-size:14px;color:var(--fg2);
margin-top:2px;overflow-wrap:anywhere}
.row .su.acc{color:var(--acc)}
.vd{width:1px;align-self:stretch;background:var(--div);margin:6px 0}
.sw{position:relative;width:48px;height:28px;flex:none;display:inline-block}
.sw input{position:absolute;inset:0;opacity:0;margin:0;z-index:1;cursor:pointer}
.sw i{position:absolute;left:2px;right:2px;top:5px;bottom:5px;border-radius:9px;background:var(--trk);
transition:background .18s}
.sw b{position:absolute;top:2px;left:0;width:24px;height:24px;border-radius:50%;background:var(--thumb);
border:2px solid var(--trk);transition:transform .18s,border-color .18s}
.sw input:checked~i{background:var(--acc)}
.sw input:checked~b{transform:translateX(24px);border-color:var(--acc)}
.sw input:disabled~i,.sw input:disabled~b{opacity:.4}
.ext{padding:18px 20px 12px;position:relative}
.ext.focus{box-shadow:inset 0 0 0 2px var(--acc);border-radius:26px}
.eh{display:flex;gap:14px;align-items:flex-start}
.ico{width:44px;height:44px;border-radius:12px;flex:none;object-fit:contain;background:var(--chip);
display:grid;place-items:center;font-weight:700;font-size:19px;color:var(--fg2);overflow:hidden}
img.ico{background:none}
.en{flex:1;min-width:0}
.nm{font-size:17px;font-weight:600;overflow-wrap:anywhere}
.vr{font-size:13px;color:var(--fg2);font-weight:400;margin-left:6px}
.ds{font-size:14px;color:var(--fg2);margin-top:3px;display:-webkit-box;-webkit-line-clamp:2;
-webkit-box-orient:vertical;overflow:hidden;overflow-wrap:anywhere}
.idl{font-size:12px;color:var(--fg2);margin-top:4px;font-family:monospace;overflow-wrap:anywhere}
.warn{font-size:13px;color:var(--red);margin-top:4px}
.ef{display:flex;align-items:center;gap:2px;margin-top:10px}
.tb{color:var(--acc);font-weight:600;font-size:15px;padding:9px 12px;border-radius:20px}
.tb:active{background:var(--accbg)}.tb:disabled{color:var(--fg2);opacity:.5}
.tb.red{color:var(--red)}
.sp{flex:1}
.devbar{display:flex;flex-wrap:wrap;gap:8px;padding:4px 16px 16px}
.pill{background:var(--accbg);color:var(--acc);font-weight:600;font-size:14px;padding:10px 16px;
border-radius:22px}
.pill:active{filter:brightness(.92)}
.master{display:flex;align-items:center;padding:18px 24px;border-radius:26px;margin-bottom:12px;
background:var(--card);font-size:18px;font-weight:700}
.master.on{background:var(--acc);color:#fff}
.master.on .sw input:checked~i{background:rgba(255,255,255,.55)}
.master.on .sw input:checked~b{border-color:#fff;background:#fff}
.dh{display:flex;flex-direction:column;align-items:center;text-align:center;padding:20px 12px 22px}
.dh .ico{width:72px;height:72px;border-radius:18px;font-size:30px}
.dh .nm{font-size:22px;margin-top:12px}.dh .vr{margin:4px 0 0}
.kv{padding:14px 22px;position:relative}
.kv+.kv:before{content:"";position:absolute;top:0;left:22px;right:22px;border-top:1px solid var(--div)}
.kv .k{font-size:14px;color:var(--fg2)}.kv .v{font-size:16px;margin-top:2px;overflow-wrap:anywhere}
.kv ul{margin:6px 0 0;padding-left:20px}.kv li{margin:3px 0;overflow-wrap:anywhere}
.chips{display:flex;flex-wrap:wrap;gap:6px;margin-top:8px}
.chip{background:var(--chip);border-radius:12px;padding:3px 10px;font-size:13px;font-family:monospace}
.lnk{display:flex;align-items:center;padding:17px 22px;font-size:17px;position:relative;width:100%;
text-align:left}
.lnk+.lnk:before{content:"";position:absolute;top:0;left:22px;right:22px;border-top:1px solid var(--div)}
.lnk span{flex:1}.lnk.red{color:var(--red)}
.lnk svg{width:18px;height:18px;stroke:var(--fg2);fill:none;stroke-width:2}
kbd{font:600 13px system-ui;background:var(--chip);border-radius:8px;padding:4px 10px;white-space:nowrap}
.note{font-size:14px;color:var(--fg2);padding:4px 18px 14px}
.empty{text-align:center;padding:56px 24px;color:var(--fg2)}
.empty svg{width:64px;height:64px;stroke:var(--fg2);fill:none;stroke-width:1.4;margin-bottom:12px}
.empty .ti{font-size:19px;color:var(--fg);font-weight:600;margin-bottom:6px}
.task{display:flex;align-items:center;gap:12px;padding:16px 22px}
.spin{width:22px;height:22px;border-radius:50%;border:3px solid var(--accbg);border-top-color:var(--acc);
animation:r .8s linear infinite;flex:none}@keyframes r{to{transform:rotate(360deg)}}
.scrim{position:fixed;inset:0;background:rgba(0,0,0,.32);z-index:20;display:flex;align-items:flex-end;
justify-content:center;padding:12px;animation:f .15s}
@keyframes f{from{opacity:0}}
.dlg{background:var(--card);border-radius:26px;width:100%;max-width:420px;padding:24px 24px 10px;
box-shadow:var(--shadow);margin-bottom:max(12px,env(safe-area-inset-bottom))}
.dlg h2{font-size:19px;margin:0 0 10px;font-weight:700;overflow-wrap:anywhere}
.dlg p{margin:0 0 8px;color:var(--fg2);font-size:15px;overflow-wrap:anywhere}
.dlg input{width:100%;font:inherit;font-size:16px;color:var(--fg);background:var(--field);border:0;
border-radius:14px;padding:12px 14px;margin:8px 0;outline:0}
.dlg .btns{display:flex;margin-top:12px}.dlg .btns button{flex:1;padding:14px;font-weight:700;
font-size:16px;color:var(--acc);border-radius:20px}
.dlg .btns button:active{background:var(--field)}
.dlg .btns button.red{color:var(--red)}
.dlg .btns .vd{margin:10px 0}
.menu{position:fixed;top:52px;right:10px;z-index:21;background:var(--card);border-radius:22px;
box-shadow:var(--shadow);min-width:230px;padding:8px 0;animation:f .12s}
.menu button{display:flex;align-items:center;width:100%;text-align:left;padding:13px 22px;font-size:16px;
gap:12px}
.menu button:active{background:var(--field)}
.mscrim{position:fixed;inset:0;z-index:20}
.snack{position:fixed;left:50%;bottom:max(24px,env(safe-area-inset-bottom));transform:translateX(-50%);
background:var(--snack);color:var(--bg);border-radius:22px;padding:12px 20px;font-size:15px;z-index:30;
max-width:calc(100% - 32px);box-shadow:var(--shadow);animation:f .2s}
.rad{display:flex;align-items:center;gap:14px;padding:14px 22px;position:relative;width:100%;text-align:left}
.rad+.rad:before{content:"";position:absolute;top:0;left:62px;right:22px;border-top:1px solid var(--div)}
.rad i{width:22px;height:22px;border-radius:50%;border:2px solid var(--trk);flex:none;position:relative}
.rad.on i{border-color:var(--acc)}.rad.on i:after{content:"";position:absolute;inset:3px;border-radius:50%;background:var(--acc)}
.rad .tx{flex:1}.rad .su{font-size:13px;color:var(--fg2)}
.site{display:flex;align-items:center;gap:8px;padding:8px 22px 8px 62px;font-size:15px}
.site span{flex:1;overflow-wrap:anywhere;font-family:monospace;font-size:14px}
.banner{display:flex;align-items:center;gap:12px;padding:14px 18px 14px 22px;border-radius:26px;margin-bottom:12px;
background:var(--accbg);color:var(--fg)}.banner .tx{flex:1;font-size:15px}
.banner.stick{position:sticky;top:60px;z-index:4;
background:linear-gradient(0deg,var(--accbg),var(--accbg)),var(--card)}
.badge{display:inline-block;min-width:20px;padding:0 6px;border-radius:10px;background:var(--red);color:#fff;font-size:12px;
font-weight:700;text-align:center;line-height:20px;margin-left:6px}
.err{padding:14px 58px 14px 22px;position:relative}.err+.err:before{content:"";position:absolute;top:0;left:22px;right:22px;
border-top:1px solid var(--div)}
.err .m{font-family:monospace;font-size:13px;white-space:pre-wrap;overflow-wrap:anywhere}
.err.error .m{color:var(--red)}.err.warning .m{color:#c77700}
.err .meta{font-size:12px;color:var(--fg2);margin-top:4px;overflow-wrap:anywhere}
.err .cnt{display:inline-block;padding:0 6px;border-radius:10px;background:var(--chip);color:var(--fg2);font-size:11px;font-weight:700;margin-right:6px}
.err pre{font-size:12px;color:var(--fg2);white-space:pre-wrap;overflow-wrap:anywhere;margin:6px 0 0}
.err .x{position:absolute;right:10px;top:8px}
.con{font-family:monospace;font-size:12.5px;background:var(--card);border-radius:20px;padding:6px 0;min-height:40vh;
margin-bottom:70px}
.cl{padding:5px 14px;white-space:pre-wrap;overflow-wrap:anywhere;border-bottom:1px solid var(--div)}
.cl:last-child{border-bottom:0}.cl.error{color:var(--red);background:rgba(226,56,44,.07)}
.cl.warning{color:#c77700;background:rgba(255,170,0,.08)}.cl.info,.cl.debug{color:var(--fg2)}
.cl.input{color:var(--acc)}.cl.input:before{content:"› "}.cl.result:before{content:"‹ ";color:var(--fg2)}
.cl .src{float:right;color:var(--fg2);font-size:11px;margin-left:8px}
.cl pre{margin:4px 0 0;font-size:11.5px;color:var(--fg2);white-space:pre-wrap}
.cin{position:fixed;left:0;right:0;bottom:0;z-index:6;display:flex;gap:8px;align-items:center;padding:10px 12px;
padding-bottom:max(10px,env(safe-area-inset-bottom));background:var(--bg)}
.cin input{flex:1;font:13px monospace;color:var(--fg);background:var(--field);border:0;border-radius:18px;padding:11px 14px;
outline:0;min-width:0}
.rec{display:block;width:100%;text-align:center;font:600 18px system-ui;padding:18px;border-radius:16px;
background:var(--field);margin:8px 0;outline:2px solid var(--acc)}
.dlg .hint{font-size:13px;color:var(--fg2)}.dlg .bad{color:var(--red);font-size:13px;min-height:18px}
[hidden]{display:none!important}
</style></head>
""";

    private static final String BODY = """
<body>
<div class=bar id=bar>
<button class="ib" id=back hidden aria-label="Back"><svg viewBox="0 0 24 24"><path d="M15 5l-7 7 7 7"/></svg></button>
<div class=t id=bartitle>Extensions</div>
<div class=search><svg viewBox="0 0 24 24" width=20 height=20 style="stroke:var(--fg2);fill:none;stroke-width:2"><circle cx=11 cy=11 r=6.5></circle><path d="M16 16l4 4"/></svg>
<input id=q type=search placeholder="Search extensions" autocomplete=off enterkeyhint=search></div>
<button class="ib hide-s" id=sbtn aria-label="Search"><svg viewBox="0 0 24 24"><circle cx=11 cy=11 r=6.5></circle><path d="M16 16l4 4"/></svg></button>
<button class="ib hide-s" id=mbtn aria-label="More options"><svg viewBox="0 0 24 24"><circle cx=12 cy=5.5 r=.6></circle><circle cx=12 cy=12 r=.6></circle><circle cx=12 cy=18.5 r=.6></circle></svg></button>
</div>
<div class=wrap id=main></div>
""";

    private static final String SCRIPT = """
const B=window.sbxExtensions;
const $=s=>document.querySelector(s);
const main=$('#main'),bar=$('#bar'),q=$('#q');
let S={extensions:[],devMode:false,ready:false},D=null,seen=0,polling=null,query='',err=null;
function call(m,...a){if(!B)return{error:'bridge'};try{return JSON.parse(B[m](T,...a))}catch(e){return{error:String(e)}}}
function h(tag,props,...kids){const e=document.createElement(tag);
 if(props)for(const k in props){const v=props[k];if(v==null||v===false)continue;
  if(k==='class')e.className=v;else if(k==='text')e.textContent=v;else if(k.startsWith('on'))e.addEventListener(k.slice(2),v);
  else if(k==='html')e.innerHTML=v;else e.setAttribute(k,v===true?'':v)}
 for(const c of kids.flat(9)){if(c==null||c===false)continue;e.appendChild(typeof c==='string'?document.createTextNode(c):c)}
 return e}
const ICON={
 chev:'<svg viewBox="0 0 24 24"><path d="M9 5l7 7-7 7"/></svg>',
 ext:'<svg viewBox="0 0 24 24"><path d="M10 3.5a2 2 0 0 1 4 0V5h4a1 1 0 0 1 1 1v4h-1.5a2 2 0 0 0 0 4H19v4a1 1 0 0 1-1 1h-4v-1.5a2 2 0 0 0-4 0V19H6a1 1 0 0 1-1-1v-4h1.5a2 2 0 0 0 0-4H5V6a1 1 0 0 1 1-1h4z"/></svg>',
 close:'<svg viewBox="0 0 24 24"><path d="M7 7l10 10M17 7L7 17"/></svg>',
 clear:'<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="8"></circle><path d="M6.5 17.5l11-11"/></svg>',
 play:'<svg viewBox="0 0 24 24"><path d="M8 5.5v13l10-6.5z"/></svg>',
 reload:'<svg viewBox="0 0 24 24" width=22 height=22 style="fill:none;stroke:currentColor;stroke-width:2;stroke-linecap:round"><path d="M19 12a7 7 0 1 1-2.05-4.95"/><path d="M19 4v4h-4"/></svg>'};
function sw(on,fn,label,dis){const i=h('input',{type:'checkbox','aria-label':label,disabled:!!dis});i.checked=!!on;
 i.addEventListener('click',ev=>ev.stopPropagation());i.addEventListener('change',()=>fn(i.checked));
 return h('label',{class:'sw',onclick:ev=>ev.stopPropagation()},i,h('i'),h('b'))}
function icon(e,cls){if(e.icon&&e.icon.startsWith('data:image/'))return h('img',{class:'ico'+(cls?' '+cls:''),src:e.icon,alt:''});
 return h('div',{class:'ico'},(e.name||'?').trim().charAt(0).toUpperCase())}
function snack(t){const old=$('.snack');if(old)old.remove();const s=h('div',{class:'snack',role:'status',text:t});
 document.body.appendChild(s);setTimeout(()=>s.remove(),3200)}
function dialog(title,body,buttons,input){const sc=h('div',{class:'scrim'});const close=()=>sc.remove();
 sc.addEventListener('click',ev=>{if(ev.target===sc)close()});
 const inp=input?h('input',{type:'text',placeholder:input,autocomplete:'off',autocapitalize:'off',spellcheck:'false'}):null;
 const row=h('div',{class:'btns'});buttons.forEach((b,i)=>{if(i)row.appendChild(h('div',{class:'vd'}));
  row.appendChild(h('button',{class:b.red?'red':null,text:b.text,onclick:()=>{if(b.fn&&b.fn(inp&&inp.value)===false)return;close()}}))});
 sc.appendChild(h('div',{class:'dlg',role:'dialog'},h('h2',{text:title}),body?h('p',{text:body}):null,inp,row));
 document.body.appendChild(sc);if(inp)setTimeout(()=>inp.focus(),50)}
function menu(items){const ms=h('div',{class:'mscrim',onclick:()=>{ms.remove();m.remove()}});
 const m=h('div',{class:'menu',role:'menu'},items.map(it=>h('button',{role:'menuitem',text:it.text,onclick:()=>{ms.remove();m.remove();it.fn()}})));
 document.body.append(ms,m)}
function cur(){return history.state&&history.state.h||location.hash||''}
function route(){const x=cur().replace(/^#[/]?/,'').split('/');
 if(x[0]==='details'&&/^[a-p]{32}$/.test(x[1]||''))return{v:'details',id:x[1]};
 if(x[0]==='errors'&&/^[a-p]{32}$/.test(x[1]||''))return{v:'errors',id:x[1]};
 if(x[0]==='inspect'&&/^[a-p]{32}$/.test(x[1]||'')&&/^(worker|[0-9A-Fa-f-]{1,64})$/.test(x[2]||''))return{v:'inspect',id:x[1],t:x[2]};
 if(x[0]==='shortcuts')return{v:'shortcuts'};return{v:'list'}}
function abs(hash){return location.href.split('#')[0]+hash}
function go(hash){if(cur()===hash)return render();try{history.pushState({sbx:1,h:hash},'',abs(hash));render()}catch(e){location.hash=hash}}
function load(){const d=call('state');if(d.error){err=d.error;S.extensions=[]}else{err=null;S=d}
 if(d.taskSeq!=null&&!seen)seen=d.taskSeq}
function act(r,okMsg){if(r&&r.error){snack(r.error==='token'?'This page is out of date. Reload it.':'Failed: '+r.error);return false}
 if(r&&r.ok===false){snack('Samsung Browser could not do that');return false}if(okMsg)snack(okMsg);return true}
function findExt(id){return S.extensions.find(e=>e.id===id)}
function sourceText(e){return{webstore:'Chrome Web Store',unpacked:'Unpacked extension',user:'Not from Chrome Web Store',
 samsung:'Built into Samsung Browser',other:'Added outside this page'}[e.source]||'Unknown'}
function confirmRemove(e,after){dialog('Remove “'+e.name+'”?','It will be removed from Samsung Browser, together with its settings.',
 [{text:'Cancel'},{text:'Remove',red:true,fn:()=>{if(act(call('uninstall',e.id),'Removed '+e.name)){load();after?after():render()}}}])}
function webStore(){dialog('Install from Chrome Web Store','Paste a Chrome Web Store link or a 32-letter extension ID.',
 [{text:'Cancel'},{text:'Install',fn:v=>{const r=call('installWebStore',v||'');if(r.error){snack(r.error==='bad id'?'That is not a Chrome Web Store link or ID':'Failed: '+r.error);return false}poll()}}],
 'chromewebstore.google.com/detail/…')}
function pick(mode){act(call('pick',mode));poll()}
function setEnabled(e,on){if(act(call('setEnabled',e.id,on))){e.enabled=on;setTimeout(()=>{load();render()},400)}}
function reload(e){if(act(call('reload',e.id)))poll(e.source==='unpacked'?null:'Reloaded '+e.name)}
function renderTasks(){const run=(S.tasks||[]).filter(t=>t.state==='running');if(!run.length)return null;
 return h('div',{class:'card'},run.map(t=>h('div',{class:'task'},h('div',{class:'spin'}),h('div',{text:t.label+'…'}))))}
function restartBanner(stick){return h('div',{class:'banner'+(stick?' stick':'')},
 h('div',{class:'tx',text:'Restart Samsung Browser to apply your changes.'}),
 h('button',{class:'pill',text:'Restart',onclick:restartNow}))}
function restartNow(){dialog('Restart Samsung Browser?','Samsung Browser closes and opens again. Your tabs are reopened.',
 [{text:'Cancel'},{text:'Restart',fn:()=>{act(call('restart'))}}])}
function devBar(){return h('div',{class:'card'},
 h('div',{class:'row tap',onclick:()=>{toggleDev(!S.devMode)}},h('div',{class:'tx'},h('div',{class:'ti',text:'Developer mode'}),
  h('div',{class:'su',text:'Load unpacked folders, pack and update extensions'})),sw(S.devMode,toggleDev,'Developer mode')),
 S.devMode?h('div',{class:'devbar'},h('button',{class:'pill',text:'Load unpacked',onclick:()=>pick('folder')}),
  h('button',{class:'pill',text:'Install from file',onclick:()=>pick('file')}),
  h('button',{class:'pill',text:'Pack extension',onclick:()=>pick('pack')}),
  h('button',{class:'pill',text:'Update',onclick:()=>{if(act(call('updateAll')))poll()}})):null)}
function toggleDev(on){if(act(call('setDevMode',on))){S.devMode=on;render()}}
function extCard(e){const focus=R0&&R0===e.id;
 const meta=h('div',{class:'en'},h('div',{class:'nm'},e.name,h('span',{class:'vr',text:e.version||''})),
  e.description?h('div',{class:'ds',text:e.description}):null,
  S.devMode?h('div',{class:'idl',text:'ID: '+e.id}):null,
  !e.installed?h('div',{class:'warn',text:S.ready?'Not loaded. It will be installed again when Samsung Browser restarts.':'Waiting for Samsung Browser to start extensions…'}):null);
 return h('div',{class:'ext'+(focus?' focus':''),id:'x-'+e.id},
  h('div',{class:'eh'},icon(e),meta),
  h('div',{class:'ef'},h('button',{class:'tb',text:'Details',onclick:()=>go('#/details/'+e.id)}),
   e.removable?h('button',{class:'tb',text:'Remove',onclick:()=>confirmRemove(e)}):null,
   S.devMode&&e.errors?h('button',{class:'tb red',onclick:()=>go('#/errors/'+e.id)},'Errors',h('span',{class:'badge',text:String(e.errors)})):null,
   S.devMode&&e.installed?h('button',{class:'ib',style:'color:var(--acc)','aria-label':'Reload',html:ICON.reload,onclick:()=>reload(e)}):null,
   h('div',{class:'sp'}),sw(e.enabled,on=>setEnabled(e,on),'Turn '+e.name+' on or off',!e.installed||e.locked)))}
let R0=null;
function renderList(){bar.classList.remove('always');$('#back').hidden=true;$('#sbtn').hidden=false;$('#bartitle').textContent='Extensions';
 const n=S.extensions.length,on=S.extensions.filter(e=>e.enabled).length;
 const hero=h('div',{class:'hero'},h('h1',{text:'Extensions'}),h('div',{class:'sub',text:err?'Unavailable':n?(n+(n>1?' extensions':' extension')+' · '+on+' on'):'No extensions'}));
 const items=S.extensions.filter(e=>!query||(e.name+' '+e.description+' '+e.id).toLowerCase().includes(query));
 const kids=[hero,S.restartNeeded?restartBanner():null,renderTasks()];
 if(err){kids.push(h('div',{class:'empty'},h('div',{class:'ti',text:'Extensions are unavailable'}),
  h('div',{text:err==='bridge'?'This page lost its connection to Samsung Browser. Reload the page.':'Error: '+err})))} 
 else{kids.push(devBar());
  if(!S.ready)kids.push(h('div',{class:'note',text:'Samsung Browser is still starting its extension service. The list updates automatically.'}));
  if(!n)kids.push(h('div',{class:'empty'},h('div',{html:ICON.ext}),h('div',{class:'ti',text:'No extensions yet'}),
   h('div',{text:'Find extensions on the Chrome Web Store or install a .crx or .zip file.'}),
   h('div',{style:'margin-top:18px;display:flex;gap:8px;justify-content:center;flex-wrap:wrap'},
    h('button',{class:'pill',text:'Chrome Web Store',onclick:webStore}),h('button',{class:'pill',text:'Install from file',onclick:()=>pick('file')}))));
  else if(!items.length)kids.push(h('div',{class:'empty'},h('div',{class:'ti',text:'No results found'}),h('div',{text:'No extensions match “'+query+'”.'})));
  else{const mine=items.filter(e=>e.source!=='samsung'),sams=items.filter(e=>e.source==='samsung');
   if(mine.length){kids.push(h('div',{class:'sect',text:'My extensions'}),h('div',{class:'card'},mine.map(extCard)))}
   if(sams.length){kids.push(h('div',{class:'sect',text:'Built into Samsung Browser'}),h('div',{class:'card'},sams.map(extCard)))}}}
 main.replaceChildren(...kids.filter(Boolean));
 if(R0){const f=document.getElementById('x-'+R0);if(f)f.scrollIntoView({block:'center'});R0=null}}
const PERM={tabs:'Read your browsing history',webNavigation:'Read your browsing history',history:'Read and change your browsing history',
 bookmarks:'Read and change your bookmarks',downloads:'Manage your downloads','downloads.open':'Open downloaded files',
 notifications:'Display notifications',clipboardRead:'Read data you copy and paste',clipboardWrite:'Modify data you copy and paste',
 geolocation:'Detect your physical location',management:'Manage your apps, extensions, and themes',privacy:'Change your privacy-related settings',
 proxy:'Read and change all your data on all websites',debugger:'Access the page debugger backend',declarativeNetRequest:'Block content on any page',
 declarativeNetRequestWithHostAccess:'Block content on pages you allow',topSites:'Read a list of your most frequently visited websites',
 nativeMessaging:'Communicate with cooperating native applications',contentSettings:'Change your settings that control websites’ access to features such as cookies, JavaScript, camera and microphone',
 pageCapture:'Read and change all your data on all websites',tabCapture:'Capture page content',desktopCapture:'Capture content of your screen',
 sessions:'Read your recently closed tabs',readingList:'Read and change entries in the reading list',cookies:'Read and change cookies on sites you allow',
 webRequestBlocking:'Block network requests on sites you allow',userScripts:'Run user scripts on websites',tts:'Read all text spoken using synthesized speech',
 ttsEngine:'Read all text spoken using synthesized speech',system:'Read information about your device',idle:'Detect when you are idle',
 power:'Keep your device awake',favicon:'Read the icons of the websites you visit',search:'Change your search settings'};
function allSites(hosts){return hosts.some(x=>x==='<all_urls>'||/^[*a-z-]+:[/][/][*][/]/.test(x)||x==='*://*/*')}
function hostName(x){const m=/^[^:]+:[/][/]([^/]*)/.exec(x);return m?m[1]:x}
function kv(k,v){return h('div',{class:'kv'},h('div',{class:'k',text:k}),typeof v==='string'?h('div',{class:'v',text:v}):v)}
function lnk(t,fn,red){return h('button',{class:'lnk'+(red?' red':''),onclick:fn},h('span',{text:t}),red?null:h('i',{html:ICON.chev}))}
function size(b){return b>=1048576?(b/1048576).toFixed(1)+' MB':b>=1024?Math.round(b/1024)+' KB':b+' B'}
function renderDetails(id){let e=findExt(id);if(!e){load();e=findExt(id)}bar.classList.add('always');$('#back').hidden=false;$('#sbtn').hidden=true;
 if(!e){$('#bartitle').textContent='Extensions';main.replaceChildren(h('div',{class:'empty'},h('div',{class:'ti',text:'Extension not found'}),
  h('div',{text:'It may have been removed.'})));return}
 if(!D||D.id!==id){const r=call('details',id);D=r.error?{id,error:r.error}:r}
 $('#bartitle').textContent=e.name;
 const perms=(D.warnings&&D.warnings.length?D.warnings:(D.permissions||[]).map(p=>PERM[p])).filter((v,i,a)=>v&&a.indexOf(v)===i);
 const hosts=D.hosts||[];const sites=allSites(hosts)?null:[...new Set(hosts.map(hostName))];
 if(hosts.length&&!perms.some(p=>/your data/i.test(p)))perms.unshift(!sites?'Read and change all your data on all websites':
  sites.length<=3?'Read and change your data on '+sites.join(sites.length===2?' and ':', ').replace(/, ([^,]*)$/,' and $1'):'Read and change your data on '+sites.length+' websites');
 const m=h('div',{class:'master'+(e.enabled?' on':'')},h('div',{class:'tx',style:'flex:1',text:e.enabled?'On':'Off'}),sw(e.enabled,on=>setEnabled(e,on),'On',!e.installed||e.locked));
 const about=h('div',{class:'card'},
  kv('Description',e.description||D.description||'No description'),
  kv('Version',e.version||'Unknown'),
  D.size?kv('Size',size(D.size)):null,
  kv('ID',h('div',{class:'v',style:'font-family:monospace;font-size:14px',text:e.id})),
  kv('Source',sourceText(e)+(D.unpackedPath?' · '+D.unpackedPath:'')),
  D.manifestVersion?kv('Manifest version',String(D.manifestVersion)):null);
 const pcard=h('div',{class:'card'},kv('Permissions',perms.length?h('ul',null,perms.map(p=>h('li',{text:p}))):'This extension requires no special permissions'),
  hosts.length?kv('Requested sites',allSites(hosts)?'On all sites':h('ul',null,sites.map(s=>h('li',{text:s})))):null,
  (D.optionalPermissions||[]).length||(D.optionalHosts||[]).length?kv('Optional permissions',h('div',{class:'chips'},[...(D.optionalPermissions||[]),...(D.optionalHosts||[])].map(p=>h('span',{class:'chip',text:p})))):null,
  S.devMode&&(D.permissions||[]).length?kv('Requested API permissions',h('div',{class:'chips'},D.permissions.map(p=>h('span',{class:'chip',text:p})))):null);
 const toggles=h('div',{class:'card'},
  h('div',{class:'row'},h('div',{class:'tx'},h('div',{class:'ti',text:'Allow in Secret mode'}),
   h('div',{class:'su',text:e.incognitoAvailable?'Warning: Samsung Browser cannot prevent extensions from recording your browsing history.':'This extension cannot run in Secret mode.'})),
   sw(e.incognito,on=>{if(act(call('setIncognito',e.id,on))){e.incognito=on}},'Allow in Secret mode',!e.incognitoAvailable||!e.installed)),
  e.userScriptsSupported?h('div',{class:'row'},h('div',{class:'tx'},h('div',{class:'ti',text:'Allow user scripts'}),
   h('div',{class:'su',text:'Lets the extension run user scripts it manages. Takes effect after you restart Samsung Browser.'})),
   sw(e.userScripts,on=>{if(e.userScripts===on)return;const r=call('setUserScripts',e.id,on);
    if(act(r)){e.userScripts=on;D=null;afterSetting(r)}},'Allow user scripts')):null);
 const links=h('div',{class:'card'},
  e.hasOptions?lnk('Extension options',()=>act(call('openOptions',e.id))):null,
  (D.commands||[]).length?lnk('Keyboard shortcuts',()=>go('#/shortcuts')):null,
  D.homepage?lnk('Open extension website',()=>act(call('openUrl',D.homepage))):null,
  e.source==='webstore'||D.fromStore?lnk('View in Chrome Web Store',()=>act(call('openUrl','https://chromewebstore.google.com/detail/'+e.id))):null);
 const danger=h('div',{class:'card'},S.devMode&&e.installed?lnk('Reload',()=>reload(e)):null,
  e.removable?lnk('Remove extension',()=>confirmRemove(e,goBack),true):null);
 main.replaceChildren(h('div',{class:'dh'},icon(e),h('div',{class:'nm',text:e.name}),h('div',{class:'vr',text:'Version '+(e.version||'?')})),
  D.restartNeeded?restartBanner(true):'',m,renderTasks()||'',about,pcard,accessCard(e)||'',toggles,links.childNodes.length?links:'',danger.childNodes.length?danger:'');
 if(D.error)snack('Some details are unavailable: '+D.error)}
function accessCard(e){if(e.locked)return null;const kids=[];
 if((D.hosts||[]).length){const opt=(mode,t,su)=>h('button',{class:'rad'+(D.siteAccess===mode?' on':''),role:'radio','aria-checked':String(D.siteAccess===mode),
   onclick:()=>{if(D.siteAccess!==mode)setAccess(e,mode,mode==='specific'?D.sites:[])}},h('i'),h('div',{class:'tx'},h('div',{text:t}),su?h('div',{class:'su',text:su}):null));
  kids.push(h('div',{class:'kv'},h('div',{class:'k',text:'Site access'}),h('div',{class:'v',style:'font-size:14px;color:var(--fg2)',text:'Allow this extension to read and change all your data on websites you visit:'})),
   opt('click','On click','Only when you run the extension from its menu row or shortcut'),
   opt('specific','On specific sites',null),
   D.siteAccess==='specific'?[...(D.sites||[]).map(st=>h('div',{class:'site'},h('span',{text:st}),
     h('button',{class:'tb red',text:'Remove',onclick:()=>setAccess(e,'specific',D.sites.filter(x=>x!==st))}))),
    h('div',{class:'site'},h('button',{class:'tb',text:'Add a site',onclick:()=>addSite(e)}))]:null,
   opt('all','On all sites',null))}
 if(D.wantsFileAccess)kids.push(h('div',{class:'row'},h('div',{class:'tx'},h('div',{class:'ti',text:'Allow access to file URLs'})),
  sw(D.fileAccess,on=>{const r=call('setFileAccess',e.id,on);if(act(r)){D=null;afterSetting(r)}},'Allow access to file URLs')));
 return kids.length?h('div',{class:'card'},kids):null}
function setAccess(e,mode,sites){const r=call('setSiteAccess',e.id,mode,JSON.stringify(sites||[]));
 if(r.error){snack(r.error==='site'?'“'+(r.site||'')+'” is not a website':'Failed: '+r.error);return false}
 if(!act(r))return false;D=null;afterSetting(r);return true}
function afterSetting(r){if(r.restartNeeded)S.restartNeeded=true;render()}
function addSite(e){dialog('Add a site','Enter a website, such as example.com or https://example.com.',
 [{text:'Cancel'},{text:'Add',fn:v=>setAccess(e,'specific',[...(D.sites||[]),v||''])}],'example.com')}
function viewName(x){const p=(x.url||'').replace(/^chrome-extension:[/][/][a-p]+[/]/,'');
 return x.type==='service_worker'?'service worker'+(x.inactive?' (Inactive)':''):x.type==='background_page'?'background page':p||x.title||x.type}
let errFor=null;
function renderErrors(id){load();const e=findExt(id);bar.classList.add('always');$('#back').hidden=false;$('#sbtn').hidden=true;
 $('#bartitle').textContent='Errors';const r=call('errors',id);const list=(r.errors||[]).slice().reverse();
 if(e)e.errors=list.length;
 const pfx='chrome-extension://'+id+'/';const rel=s=>s&&s.startsWith(pfx)?s.slice(pfx.length):s||'';
 const kids=[h('div',{class:'dh',style:'padding-bottom:8px'},e?icon(e):null,h('div',{class:'nm',style:'font-size:18px',text:e?e.name:id}))];
 if(!e)kids.push(h('div',{class:'note',text:'This extension is no longer installed. Go back to refresh the list.'}));
 if(r.collect===false)kids.push(h('div',{class:'note',text:'Error collection is turned off for this extension.'}));
 if(!list.length)kids.push(h('div',{class:'empty'},h('div',{class:'ti',text:'No errors'}),
  h('div',{text:'Errors from the extension’s service worker, background page and extension pages appear here.'})));
 else kids.push(h('div',{style:'display:flex;justify-content:flex-end;padding:0 6px 8px'},
   h('button',{class:'pill',text:'Clear all',onclick:()=>{if(act(call('clearErrors',id,''))){load();render()}}})),
  h('div',{class:'card'},list.map(x=>{const st=x.stack?h('pre',{text:x.stack,hidden:true}):null;
   const src=rel(x.source),ctx=rel(x.context);
   const meta=[src,ctx&&!src.startsWith(ctx)?'Context: '+ctx:'',new Date(x.time).toLocaleString()].filter(Boolean).join(' · ');
   return h('div',{class:'err '+x.level,onclick:()=>{if(st)st.hidden=!st.hidden}},h('div',{class:'m',text:x.text}),
    h('div',{class:'meta'},x.count>1?h('span',{class:'cnt',text:'×'+x.count}):null,meta),st,
    h('button',{class:'ib x','aria-label':'Clear this error',html:ICON.close,onclick:ev=>{ev.stopPropagation();if(act(call('clearErrors',id,x.key))){load();render()}}}))})));
 main.replaceChildren(...kids);
 if(errFor!==id){errFor=id;setTimeout(()=>{if(route().v==='errors'&&errFor===id)render()},1900)}}
let I=null,hist=[],hi=0;
function renderInspect(id,t){bar.classList.add('always');$('#back').hidden=false;$('#sbtn').hidden=true;$('#bartitle').textContent='Console';
 if(!I||I.id!==id||I.t!==t){closeInspect();const r=call('inspectOpen',id,t);
  if(r.error){main.replaceChildren(h('div',{class:'empty'},h('div',{class:'ti',text:'This view cannot be inspected'}),h('div',{text:'Error: '+r.error})));return}
  I={id,t,sid:r.sid,seen:0,timer:null}}
 I.seen=0;const head=h('div',{class:'note',style:'padding-top:10px;font-family:monospace;overflow-wrap:anywhere',text:'Connecting…'});
 const log=h('div',{class:'con'});
 const inp=h('input',{type:'text',placeholder:'Evaluate JavaScript',autocomplete:'off',autocapitalize:'off',spellcheck:'false',enterkeyhint:'send','aria-label':'Evaluate JavaScript'});
 const send=()=>{const v=inp.value;if(!v.trim()||!I)return;hist.push(v);hi=hist.length;inp.value='';call('inspectEval',I.sid,v);setTimeout(pollInspect,200)};
 inp.addEventListener('keydown',ev=>{if(ev.key==='Enter'){ev.preventDefault();send()}else if(ev.key==='ArrowUp'&&hi>0){ev.preventDefault();inp.value=hist[--hi]}
  else if(ev.key==='ArrowDown'&&hi<hist.length){ev.preventDefault();hi++;inp.value=hist[hi]||''}});
 const cin=h('div',{class:'cin'},inp,h('button',{class:'pill',text:'Run',onclick:send}),
  h('button',{class:'ib','aria-label':'Clear console',html:ICON.clear,onclick:()=>{if(I)call('inspectClear',I.sid);log.replaceChildren()}}));
 I.head=head;I.log=log;main.replaceChildren(head,log,cin);pollInspect();if(!I.timer)I.timer=setInterval(pollInspect,700)}
function pollInspect(){if(!I||!I.log)return;const r=call('inspectPoll',I.sid,I.seen);
 if(r.error){I.head.textContent='Disconnected';clearInterval(I.timer);I.timer=null;return}
 I.head.textContent=viewName({type:r.type,url:''})+(r.url?' · '+r.url:'')+(r.state==='closed'?' · disconnected':r.state==='connecting'?' · connecting…':'');
 const atEnd=innerHeight+scrollY>=document.body.scrollHeight-60;
 for(const x of r.entries||[]){I.seen=Math.max(I.seen,x.seq);
  I.log.appendChild(h('div',{class:'cl '+x.level},x.source?h('span',{class:'src',text:x.source.replace(/^chrome-extension:[/][/][a-p]+[/]/,'')}):null,
   x.text,x.stack&&x.level==='error'?h('pre',{text:x.stack}):null))}
 if((r.entries||[]).length&&atEnd)scrollTo(0,document.body.scrollHeight);
 if(r.state==='closed'&&I.timer){clearInterval(I.timer);I.timer=null}}
function closeInspect(){if(!I)return;if(I.timer)clearInterval(I.timer);call('inspectClose',I.sid);I=null}
function keyName(code){if(/^Key[A-Z]$/.test(code))return code.slice(3);if(/^Digit[0-9]$/.test(code))return code.slice(5);
 return{Comma:'Comma',Period:'Period',Home:'Home',End:'End',PageUp:'PageUp',PageDown:'PageDown',Space:'Space',Insert:'Insert',Delete:'Delete',
  ArrowUp:'Up',ArrowDown:'Down',ArrowLeft:'Left',ArrowRight:'Right',MediaTrackNext:'MediaNextTrack',MediaPlayPause:'MediaPlayPause',
  MediaTrackPrevious:'MediaPrevTrack',MediaStop:'MediaStop'}[code]||null}
function editShortcut(e,c){call('suspendShortcuts',true);const sc=h('div',{class:'scrim'});
 const close=()=>{call('suspendShortcuts',false);sc.remove()};sc.addEventListener('click',ev=>{if(ev.target===sc)close()});
 let val=c.shortcut||'';const bad=h('div',{class:'bad'});
 const rec=h('button',{class:'rec',text:val||'Press keys…','aria-label':'Shortcut recorder'});
 const inp=h('input',{type:'text',placeholder:'Ctrl+Shift+Y',autocomplete:'off',autocapitalize:'off',spellcheck:'false','aria-label':'Shortcut'});inp.value=val;
 rec.addEventListener('keydown',ev=>{ev.preventDefault();ev.stopPropagation();const k=keyName(ev.code);
  const m=(ev.ctrlKey?'Ctrl+':'')+(ev.altKey?'Alt+':'')+(ev.shiftKey?'Shift+':'')+(ev.metaKey?'Command+':'');
  if(!k){rec.textContent=m?m+'…':'Press keys…';return}val=m+k;rec.textContent=val;inp.value=val;bad.textContent=''});
 inp.addEventListener('input',()=>{val=inp.value.trim();rec.textContent=val||'Press keys…';bad.textContent=''});
 const save=v=>{const r=call('setShortcut',e.id,c.command,v);
  if(r.error){bad.textContent=r.error==='conflict'?'This shortcut is already used by '+r.with+'.':r.error==='invalid'?'Use Ctrl or Alt with a letter, digit or key, such as Ctrl+Shift+Y.':'Failed: '+r.error;return}
  close();render();snack(r.shortcut?'Shortcut set to '+r.shortcut:'Shortcut removed')};
 const row=h('div',{class:'btns'},h('button',{class:'red',text:'Remove',onclick:()=>save('')}),h('div',{class:'vd'}),
  h('button',{text:'Cancel',onclick:close}),h('div',{class:'vd'}),h('button',{text:'Save',onclick:()=>save(val)}));
 sc.appendChild(h('div',{class:'dlg',role:'dialog'},h('h2',{text:c.description||c.command}),
  h('div',{class:'hint',text:'Press the shortcut on your keyboard, or type it.'}),rec,inp,bad,row));
 document.body.appendChild(sc);setTimeout(()=>rec.focus(),50)}
function renderShortcuts(){bar.classList.add('always');$('#back').hidden=false;$('#sbtn').hidden=true;$('#bartitle').textContent='Keyboard shortcuts';
 const r=call('shortcuts');const cmds=r.commands||[];const by={};cmds.forEach(c=>(by[c.id]=by[c.id]||[]).push(c));
 const kids=[h('div',{class:'note',style:'padding-top:12px',text:'Shortcuts work with a hardware keyboard while Samsung Browser is open. Tap a shortcut to change it.'})];
 for(const id in by){const e=findExt(id)||{id,name:id};
  kids.push(h('div',{class:'card'},h('div',{class:'row'},icon(e),h('div',{class:'tx'},h('div',{class:'ti',style:'font-weight:600',text:e.name}),
    e.enabled===false?h('div',{class:'su',text:'Off. Its shortcuts do nothing until you turn it on.'}):null)),
   by[id].map(c=>h('div',{class:'row'},h('div',{class:'tx'},h('div',{class:'ti',style:'font-size:16px',text:c.description||c.command})),
    h('button',{class:'tb',style:'padding:6px','aria-label':'Change shortcut',onclick:()=>editShortcut(e,c)},
     c.shortcut?h('kbd',{text:c.shortcut}):h('span',{style:'font-size:14px',text:'Not set'})),
    h('button',{class:'ib','aria-label':'Run now',html:ICON.play,onclick:()=>{if(act(call('runCommand',id,c.command)))snack('Ran “'+(c.description||c.command)+'”')}})))))}
 if(!cmds.length)kids.push(h('div',{class:'empty'},h('div',{class:'ti',text:'No keyboard shortcuts'}),h('div',{text:'None of your extensions define keyboard shortcuts.'})));
 main.replaceChildren(...kids)}
let lastView='';
function render(){const r=route();if(r.v!=='details')D=null;if(r.v!=='inspect')closeInspect();if(r.v!=='errors')errFor=null;closeSearch(r.v!=='list');
 const key=r.v+'/'+(r.id||'');if(key!==lastView){if(lastView)scrollTo(0,0);lastView=key}
 if(r.v==='details')renderDetails(r.id);else if(r.v==='shortcuts')renderShortcuts();else if(r.v==='errors')renderErrors(r.id);
 else if(r.v==='inspect')renderInspect(r.id,r.t);else renderList()}
function closeSearch(force){if(force&&bar.classList.contains('searching')){bar.classList.remove('searching');q.value='';query=''}}
function poll(msg){if(msg)snack(msg);if(polling)return;polling=setInterval(()=>{const t=call('tasks',seen);if(t.error){clearInterval(polling);polling=null;return}
 let changed=false;for(const x of t.tasks){if(x.state==='running')continue;if(x.seq>seen){seen=x.seq;changed=true;
  snack(x.state!=='done'?'Failed: '+x.result:x.kind==='install'||x.kind==='webstore'?'Extension installed':
   x.kind==='unpacked'?(x.label.startsWith('Reloading')?'Reloaded':'Extension loaded'):x.result||'Done')}}
 const running=t.tasks.some(x=>x.state==='running');load();if(changed||running||!document.querySelector('.task')===running)render();
 if(!running){clearInterval(polling);polling=null;setTimeout(()=>{load();render()},1500)}},900)}
function goBack(){if(history.state&&history.state.sbx)history.back();else try{history.replaceState({sbx:1,h:'#/'},'',abs('#/'));render()}catch(e){location.replace('#/')}}
$('#back').onclick=goBack;
$('#sbtn').onclick=()=>{bar.classList.add('searching');q.focus()};
q.addEventListener('input',()=>{query=q.value.trim().toLowerCase();renderList()});
q.addEventListener('blur',()=>{if(!q.value)bar.classList.remove('searching')});
$('#mbtn').onclick=()=>menu([
 {text:'Install from Chrome Web Store',fn:webStore},
 {text:'Install from file',fn:()=>pick('file')},
 {text:'Keyboard shortcuts',fn:()=>go('#/shortcuts')},
 {text:'Open Chrome Web Store',fn:()=>act(call('openUrl','https://chromewebstore.google.com/category/extensions'))},
 {text:(S.devMode?'Turn off':'Turn on')+' developer mode',fn:()=>toggleDev(!S.devMode)}]);
addEventListener('hashchange',render);
// Back/forward in a loadDataWithBaseURL document restores the entry's state but not its URL
// (location falls back to the base URL), so the route lives in history.state and the URL is put back.
addEventListener('popstate',ev=>{const h=ev.state&&ev.state.h;if(h&&location.hash!==h)try{history.replaceState(ev.state,'',abs(h))}catch(e){}render()});
addEventListener('scroll',()=>bar.classList.toggle('solid',scrollY>90),{passive:true});
document.addEventListener('visibilitychange',()=>{if(!document.hidden){const th=call('theme');if(!th.error)document.documentElement.classList.toggle('dark',!!th.dark);load();render();const t=call('tasks',seen);if(t.tasks&&t.tasks.length)poll()}});
if(R&&!location.hash){if(R.startsWith('details/'))R0=R.slice(8);try{history.replaceState({h:'#/'+R},'',abs('#/'+R))}catch(e){location.replace('#/'+R)}}
load();render();
if((S.tasks||[]).some(t=>t.state==='running'))poll();
if(!S.ready){const w=setInterval(()=>{load();if(S.ready){clearInterval(w)}render()},2000)}
""";
}
