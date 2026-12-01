(() => {
  'use strict';
  const REPO = 'assc0d3r/GLYPHCHEMY';
  const MANIFEST_URL = 'https://raw.githubusercontent.com/' + REPO + '/main/patches-list.json';
  const REFRESH_MS = 180000;
  const SNAPSHOT_KEY = 'glyphchemy.manifest.snapshot.v2';
  const THEME_KEY = 'glyphchemy.appearance.v1';
  const CATEGORIES = [
    {id:'typing',label:'Typing & gestures',re:/swipe|gesture|cursor|spacebar|keypress|typing|flick|glide|backspace|haptic|punctuation|trackpad|key repeat|multiglide/i},
    {id:'visuals',label:'Themes & visuals',re:/theme|visual|glass|colour|color|icon|shape|rounded|amoled|dark mode|animation|translucent|panel|emoji size|background|glow|trail/i},
    {id:'voice',label:'Voice & language input',re:/voice|speech|microphone|transcri|dictat|rambler|parakeet|ocr|scan text/i},
    {id:'writing',label:'Writing & suggestions',re:/writing|grammar|dictionary|dictionar|suggestion|autofill|prediction|calculator|translation|spell|text correction/i},
    {id:'tools',label:'Clipboard & tools',re:/clipboard|quick insert|toolbar|symbol|ftp|web search|server|productivity|utility|tasker event/i},
    {id:'layouts',label:'Layouts & languages',re:/layout|split keyboard|qwerty|zhuyin|bottom row|tab order|key arrangement|language switch/i},
    {id:'privacy',label:'Privacy & cleanup',re:/privacy|tracker|hijack|background sync|cloud backup|permission|offline only|remote update|signature bypass|play services|remove extra files/i},
    {id:'settings',label:'Settings & automation',re:/setting|automation|tasker|backup|developer|package name|branding|preference|configuration|profile/i},
    {id:'other',label:'Other / unclassified',re:null}
  ];
  const $ = id => document.getElementById(id);
  const state = {patches:[],version:'',fingerprint:'',ready:false,busy:false,category:'all'};
  const str = value => String(value == null ? '' : value);
  const clean = value => str(value).replace(/\s+/g,' ').trim();
  const node = (tag, cls, content) => {const n=document.createElement(tag);if(cls)n.className=cls;if(content!==undefined)n.textContent=content;return n;};
  const readStore = key => {try{return localStorage.getItem(key);}catch(_){return null;}};
  const writeStore = (key,value) => {try{localStorage.setItem(key,value);return true;}catch(_){return false;}};

  function initTheme(){let value=readStore(THEME_KEY)||'system';if(!['system','dark','light'].includes(value))value='system';document.documentElement.dataset.theme=value;setThemeLabel(value);}
  function setThemeLabel(value){const b=$('theme-toggle');const label={system:'System',dark:'Dark',light:'Light'}[value];b.innerHTML='<span aria-hidden="true">◐</span><span>'+label+'</span>';b.setAttribute('aria-label','Appearance: '+label+'. Activate to change.');}
  function cycleTheme(){const c=document.documentElement.dataset.theme||'system';const n=c==='system'?'dark':c==='dark'?'light':'system';document.documentElement.dataset.theme=n;writeStore(THEME_KEY,n);setThemeLabel(n);}
  function categoryOf(p){const s=clean(p.name)+' '+clean(p.description);for(const c of CATEGORIES){if(c.id!=='other'&&c.re.test(s))return c.id;}return 'other';}
  function categoryName(id){return (CATEGORIES.find(c=>c.id===id)||CATEGORIES[CATEGORIES.length-1]).label;}
  function validate(m){if(!m||typeof m!=='object'||!Array.isArray(m.patches))throw new Error('Manifest does not contain a patches array.');const seen=new Set();for(const p of m.patches){if(!p||typeof p.name!=='string'||!p.name.trim())throw new Error('A patch entry has no valid name.');if(seen.has(p.name))throw new Error('Duplicate patch name: '+p.name);seen.add(p.name);if(p.dependencies!=null&&!Array.isArray(p.dependencies))throw new Error('Invalid dependencies for '+p.name);if(p.options!=null&&!Array.isArray(p.options))throw new Error('Invalid options for '+p.name);if(p.compatiblePackages!=null&&(typeof p.compatiblePackages!=='object'||Array.isArray(p.compatiblePackages)))throw new Error('Invalid compatiblePackages for '+p.name);}return m;}
  async function fetchManifest(url){const r=await fetch(url+(url.includes('?')?'&':'?')+'v='+Date.now(),{cache:'no-store'});if(!r.ok)throw new Error(r.status+' '+r.statusText);return validate(await r.json());}
  async function loadManifest(){return {manifest:await fetchManifest(MANIFEST_URL),source:'LIVE GITHUB'};}
  function clock(){return new Intl.DateTimeFormat(undefined,{hour:'2-digit',minute:'2-digit',month:'short',day:'numeric'}).format(new Date());}
  function updateStats(patches){const enabled=patches.filter(p=>p.use!==false).length;const options=patches.filter(p=>Array.isArray(p.options)&&p.options.length).length;const deps=patches.filter(p=>Array.isArray(p.dependencies)&&p.dependencies.length).length;$('stat-total').textContent=patches.length;$('stat-enabled').textContent=enabled;$('stat-enabled-share').textContent=(patches.length?Math.round(enabled/patches.length*100):0)+'% of current inventory';$('stat-options').textContent=options;$('stat-dependencies').textContent=deps;$('footer-manifest').textContent='MANIFEST · '+state.version;return enabled;}
  function buildEntries(patches){const m=new Map();patches.forEach(p=>Object.entries(p.compatiblePackages||{}).forEach(([pkg,versions])=>(Array.isArray(versions)?versions:[]).forEach(v=>{const k=pkg+'|'+v;if(!m.has(k))m.set(k,{pkg,version:v,count:0});m.get(k).count++;})));return [...m.values()].sort((a,b)=>a.pkg.localeCompare(b.pkg)||a.version.localeCompare(b.version));}
  function renderCompatibility(patches){const host=$('compatibility-list');host.replaceChildren();const entries=buildEntries(patches);if(!entries.length){host.append(node('p','empty','No package/build signatures are listed in this manifest.'));return;}const max=Math.max(1,patches.length);const packages=[...new Set(entries.map(e=>e.pkg))];packages.forEach(pkg=>{host.append(node('h4','package-name',pkg));entries.filter(e=>e.pkg===pkg).forEach(e=>{const row=node('div','compat-row');const left=node('code','',e.version);const track=node('div','meter');const fill=node('i');fill.style.width=Math.max(2,e.count/max*100)+'%';track.append(fill);row.append(left,track,node('b','compat-count',e.count+' / '+patches.length));host.append(row);});});}
  const COMPARISON_GROUPS = [
    {id:'appearance', label:'Themes & appearance', re:/theme|icon pack|key shape|g logo on spacebar|amoled|emoji size/i},
    {id:'effects', label:'Glass & effects', re:/frosted glass|glass panel|glass press|translucent bottom bar|immersive keyboard|glide trail customization|typing effects/i},
    {id:'voice', label:'Voice & language input', re:/rambler|parakeet|voice typing|microphone|ocr|scan text/i},
    {id:'writing', label:'Writing & suggestions', re:/writing tools|grammar checker|inline suggestions|autofill|field adaptation|dictionary|translate limit|proactive suggestions|multilingual suggestion|suggestions/i},
    {id:'layouts', label:'Layouts & accessibility', re:/layout|split keyboard|zhuyin|tab order|emoji key on right/i},
    {id:'controls', label:'Privacy & app controls', re:/block app hijacking|cloud backup|play services|remove permissions|remove extra files|key mapper|per-app profiles|package name|custom branding|developer options|settings homepage|access points/i},
    {id:'productivity', label:'Clipboard & productivity', re:/clipboard|toolbar|quick insert|ftp server|floating web search|tasker event|top toolbar|custom top row|backup & restore/i},
    {id:'typing', label:'Typing & gestures', re:/swipe|flick|spacebar|backspace|multiglide|haptic|smart bar|keypress|punctuation|custom hold|thicc top bar|cursor trackpad/i},
    {id:'specialist', label:'Specialist & experimental', re:/.+/i}
  ];
  function renderComparison(patches){
    let totalMatched=0;
    const unassigned=new Set(patches);
    COMPARISON_GROUPS.forEach(group=>{
      const matches=patches.filter(p=>unassigned.has(p)&&group.re.test(clean(p.name)));
      matches.forEach(p=>unassigned.delete(p));
      totalMatched+=matches.length;
      const count=$('comparison-'+group.id+'-count');
      const list=$('comparison-'+group.id+'-list');
      const row=document.querySelector('[data-comparison-row="'+group.id+'"]');
      if(row)row.hidden=matches.length===0;
      count.textContent=String(matches.length);
      list.replaceChildren();
      if(!matches.length){list.append(node('span','comparison-empty','No matching patches in the current manifest.'));return;}
      matches.sort((a,b)=>a.name.localeCompare(b.name));
      matches.forEach(p=>{
        const chip=node('span','comparison-patch '+(p.use===false?'is-off':'is-on'),p.name);
        chip.title=(p.use===false?'Off by default. ':'Enabled by default. ')+clean(p.description);
        chip.setAttribute('aria-label',p.name+(p.use===false?' — off by default':' — enabled by default'));
        list.append(chip);
      });
    });
    const enabled=patches.filter(p=>p.use!==false).length;
    const disabled=patches.length-enabled;
    $('comparison-meta').textContent='Manifest '+(state.version||'current')+' · '+patches.length+' total entries · '+enabled+' enabled by default · '+disabled+' off by default';
    $('comparison-updated').textContent=totalMatched+' manifest matches across the feature rows · refreshed '+clock();
  }

  function fillCategories(patches){const counts=new Map();patches.forEach(p=>{const k=categoryOf(p);counts.set(k,(counts.get(k)||0)+1);});const select=$('category-filter');if(state.category!=='all'&&!counts.has(state.category))state.category='all';const previous=select.value||'all';select.replaceChildren(new Option('All categories ('+patches.length+')','all'));CATEGORIES.filter(c=>counts.has(c.id)).forEach(c=>select.add(new Option(c.label+' ('+counts.get(c.id)+')',c.id)));select.value=counts.has(previous)||previous==='all'?previous:'all';const pills=$('category-pills');pills.replaceChildren();[['all','All '+patches.length],...CATEGORIES.filter(c=>counts.has(c.id)).map(c=>[c.id,c.label+' '+counts.get(c.id)])].forEach(([id,label])=>{const b=node('button','pill'+(state.category===id?' active':''),label);b.type='button';b.dataset.category=id;pills.append(b);});}
  function appendDetail(parent,title,content){parent.append(node('h4','',title));parent.append(node('p','',content));}
  function patchCard(p){const card=node('article','patch-card');const top=node('div','patch-top');top.append(node('span','patch-category',categoryName(categoryOf(p)).toUpperCase()));top.append(node('span','state '+(p.use===false?'off':'on'),p.use===false?'OFF BY DEFAULT':'ON BY DEFAULT'));card.append(top,node('h3','',p.name),node('p','patch-description',clean(p.description)||'No description supplied in the manifest.'));const chips=node('div','chips');const builds=Object.values(p.compatiblePackages||{}).reduce((n,v)=>n+(Array.isArray(v)?v.length:0),0);chips.append(node('span','chip',builds+' build target'+(builds===1?'':'s')));if((p.dependencies||[]).length)chips.append(node('span','chip',p.dependencies.length+' dependenc'+(p.dependencies.length===1?'y':'ies')));if((p.options||[]).length)chips.append(node('span','chip',p.options.length+' option'+(p.options.length===1?'':'s')));card.append(chips);const d=node('details','patch-details');const summary=node('summary','', 'Inspect details');d.append(summary);const body=node('div','detail-body');if((p.dependencies||[]).length)appendDetail(body,'Dependencies',p.dependencies.join(' · '));if((p.options||[]).length){body.append(node('h4','','Configurable options'));p.options.forEach(o=>{const row=node('div','option');row.append(node('b','',o.title||o.key||'Option'));const bits=[];if(o.description)bits.push(clean(o.description));if(o.type)bits.push('Type: '+o.type);if(o.default!==undefined)bits.push('Default: '+(typeof o.default==='object'?JSON.stringify(o.default):String(o.default)));if(Array.isArray(o.values)&&o.values.length)bits.push('Values: '+o.values.map(String).join(', '));row.append(node('p','',bits.join(' · ')||'No additional option details.'));body.append(row);});}body.append(node('h4','','Compatible package builds'));const pkgs=Object.entries(p.compatiblePackages||{});if(!pkgs.length)body.append(node('p','','No signature listed.'));pkgs.forEach(([pkg,versions])=>appendDetail(body,pkg,Array.isArray(versions)&&versions.length?versions.join(', '):'No build listed'));d.append(body);d.addEventListener('toggle',()=>{summary.textContent=d.open?'Hide details':'Inspect details';});card.append(d);return card;}
  function renderPatches(){const q=$('patch-search').value.trim().toLowerCase(),status=$('status-filter').value,sort=$('sort-filter').value;let list=state.patches.filter(p=>{const cat=state.category==='all'||categoryOf(p)===state.category;const enabled=p.use!==false;const stat=status==='all'||(status==='enabled'?enabled:!enabled);const hay=[p.name,p.description,...(p.dependencies||[])].join(' ').toLowerCase();return cat&&stat&&(!q||hay.includes(q));});if(sort==='enabled')list.sort((a,b)=>Number(b.use!==false)-Number(a.use!==false)||a.name.localeCompare(b.name));else if(sort==='disabled')list.sort((a,b)=>Number(a.use!==false)-Number(b.use!==false)||a.name.localeCompare(b.name));else if(sort==='options')list.sort((a,b)=>(b.options||[]).length-(a.options||[]).length||a.name.localeCompare(b.name));else list.sort((a,b)=>a.name.localeCompare(b.name));const grid=$('patch-grid');grid.replaceChildren();grid.setAttribute('aria-busy','false');if(!list.length)grid.append(node('p','empty','No patches match those filters. Try another search or reset the filters.'));else{const f=document.createDocumentFragment();list.forEach(p=>f.append(patchCard(p)));grid.append(f);}$('results-count').textContent='Showing '+list.length+' of '+state.patches.length+' patches';$('results-context').textContent='Manifest '+state.version+' · '+state.patches.filter(p=>p.use===false).length+' disabled by default';}
  function snapshot(){try{const s=JSON.parse(readStore(SNAPSHOT_KEY)||'null');return s&&Array.isArray(s.patches)?s:null;}catch(_){return null;}}
  function renderChanges(manifest){const old=snapshot(),host=$('change-list');host.replaceChildren();if(!old){$('change-added').textContent='—';$('change-removed').textContent='—';$('change-modified').textContent='—';host.append(node('p','empty','This browser has no previous snapshot. The current inventory is now the baseline.'));}else{const before=new Map(old.patches.map(p=>[p.name,p]));const after=new Map(manifest.patches.map(p=>[p.name,p]));const added=manifest.patches.filter(p=>!before.has(p.name)).map(p=>p.name).sort();const modified=manifest.patches.filter(p=>before.has(p.name)&&JSON.stringify(before.get(p.name))!==JSON.stringify(p)).map(p=>p.name).sort();const removed=old.patches.filter(p=>!after.has(p.name)).map(p=>p.name).sort();$('change-added').textContent=added.length;$('change-removed').textContent=removed.length;$('change-modified').textContent=modified.length;let any=false;[['Added',added,'added'],['Removed',removed,'removed'],['Modified',modified,'modified']].forEach(([title,items,cls])=>{if(!items.length)return;any=true;const group=node('div','change-group '+cls);group.append(node('h4','',title));const ul=node('ul');items.slice(0,12).forEach(n=>ul.append(node('li','',n)));group.append(ul);if(items.length>12)group.append(node('small','',(items.length-12)+' more'));host.append(group);});if(!any)host.append(node('p','empty','No additions, removals or edits detected since the previous saved snapshot.'));$('change-window').textContent=(old.version||'previous')+' → '+(manifest.version||'current');}writeStore(SNAPSHOT_KEY,JSON.stringify({version:manifest.version||'',savedAt:new Date().toISOString(),patches:manifest.patches}));}
  async function refresh(initial){if(state.busy||(document.hidden&&!initial))return;state.busy=true;try{const loaded=await loadManifest(),m=loaded.manifest,fp=JSON.stringify(m.patches),changed=fp!==state.fingerprint;state.version=str(m.version||'CURRENT');if(changed){state.patches=m.patches;state.fingerprint=fp;state.ready=true;const enabled=updateStats(state.patches);fillCategories(state.patches);renderPatches();renderComparison(state.patches);renderCompatibility(state.patches);renderChanges(m);$('sync-status').textContent=loaded.source+' · '+state.patches.length+' PATCHES · CHECKED '+clock();$('manifest-version').textContent='VERSION '+state.version+' · '+enabled+' ON BY DEFAULT';$('sync-dot').className='live';$('catalogue-error').hidden=true;}else{$('sync-status').textContent=loaded.source+' · NO INVENTORY CHANGES · CHECKED '+clock();$('sync-dot').className='live';$('manifest-version').textContent='VERSION '+state.version;}$('footer-manifest').textContent='MANIFEST · '+state.version;}catch(e){$('sync-dot').className='error';if(!state.ready){$('sync-status').textContent='MANIFEST CONNECTION FAILED · '+clean(e.message);$('catalogue-error').hidden=false;$('patch-grid').setAttribute('aria-busy','false');$('patch-grid').replaceChildren(node('p','empty','Inventory unavailable. Reload once GitHub is reachable.'));}else $('sync-status').textContent='SYNC UNAVAILABLE · LAST VALID INVENTORY RETAINED · '+clock();}finally{state.busy=false;}}
  function initLibrary(){['patch-search','status-filter','sort-filter'].forEach(id=>$(id).addEventListener(id==='patch-search'?'input':'change',renderPatches));$('category-filter').addEventListener('change',e=>{state.category=e.target.value;$('category-pills').querySelectorAll('button').forEach(b=>b.classList.toggle('active',b.dataset.category===state.category));renderPatches();});$('category-pills').addEventListener('click',e=>{const b=e.target.closest('[data-category]');if(!b)return;state.category=b.dataset.category;$('category-filter').value=state.category;$('category-pills').querySelectorAll('button').forEach(x=>x.classList.toggle('active',x===b));renderPatches();});$('reset-filters').addEventListener('click',()=>{$('patch-search').value='';$('status-filter').value='all';$('sort-filter').value='name';$('category-filter').value='all';state.category='all';$('category-pills').querySelectorAll('button').forEach(b=>b.classList.toggle('active',b.dataset.category==='all'));renderPatches();});document.addEventListener('keydown',e=>{const tag=document.activeElement&&document.activeElement.tagName;if(e.key==='/'&&!['INPUT','TEXTAREA','SELECT'].includes(tag)){e.preventDefault();$('patch-search').focus();$('library').scrollIntoView({behavior:'smooth'});}if(e.key==='Escape'&&document.activeElement===$('patch-search'))$('patch-search').blur();});}
  function initStudio(){const p=$('preview-keyboard'),s=$('skin-select'),r=$('key-roundness'),names={aurora:'AURORA GLASS',obsidian:'OBSIDIAN AMOLED',ice:'ARCTIC GLOW',ember:'EMBER DUSK'};s.addEventListener('change',()=>{p.dataset.skin=s.value;$('skin-name').textContent=names[s.value]||'CUSTOM PREVIEW';});r.addEventListener('input',()=>{p.style.setProperty('--key-radius',r.value+'px');$('roundness-value').textContent=Number(r.value)<10?'Sharp':Number(r.value)>17?'Rounded':'Soft';});}
  function initNav(){const b=$('menu-toggle'),n=$('primary-nav');b.addEventListener('click',()=>{const open=b.getAttribute('aria-expanded')!=='true';b.setAttribute('aria-expanded',String(open));b.setAttribute('aria-label',open?'Close navigation':'Open navigation');n.classList.toggle('open',open);});n.addEventListener('click',e=>{if(!e.target.closest('a'))return;n.classList.remove('open');b.setAttribute('aria-expanded','false');b.setAttribute('aria-label','Open navigation');});}

  // Live typing sandbox: all text processing is local to the visitor's browser.
  function initTypingDemo(){
    const input=$('demo-input');
    const keyboard=$('demo-keyboard');
    const suggestions=$('demo-suggestions');
    const status=$('demo-status');
    let shifted=false;
    let symbols=false;
    const letterKeys=()=>keyboard.querySelectorAll('[data-key]:not(.function-key):not(.space-key):not(.enter-key)');
    const samples='A keyboard should feel like yours — one key at a time. Try typing with the on-screen keys, or use your own keyboard.';
    const words=['alchemy','amazing','beautiful','better','brilliant','build','custom','customize','design','flow','gesture','glass','glyphchemy','keyboard','keys','make','more','personal','preview','smooth','style','test','the','their','there','this','typing','unique','your'];
    function updateCounts(){
      const value=input.value;
      const count=value.length;
      const wordCount=(value.trim().match(/\S+/g)||[]).length;
      $('demo-count').textContent=count.toLocaleString()+' character'+(count===1?'':'s')+' · '+wordCount+' word'+(wordCount===1?'':'s');
      const token=(value.match(/[\p{L}\p{N}']+$/u)||[''])[0].toLowerCase();
      $('demo-predict-one').textContent=token||'the';
      $('demo-predict-two').textContent=token?'…':'your';
      $('demo-predict-three').textContent=token?'↵':'keys';
      suggestions.replaceChildren();
      if(!token){
        const hint=node('span','suggestion-hint','Start typing to see simple suggestions.');suggestions.append(hint);return;
      }
      const matches=words.filter(w=>w.startsWith(token)&&w!==token).slice(0,4);
      if(!matches.length){suggestions.append(node('span','suggestion-hint','No local match for “'+token+'”.'));return;}
      matches.forEach(word=>{
        const b=node('button','suggestion-chip',word);b.type='button';b.addEventListener('click',()=>replaceLastWord(word));suggestions.append(b);
      });
    }
    function setStatus(message){status.textContent=message;}
    function insert(value){
      input.focus();
      const start=input.selectionStart??input.value.length;
      const end=input.selectionEnd??start;
      input.setRangeText(value,start,end,'end');
      input.dispatchEvent(new Event('input',{bubbles:true}));
      pulseKey(value==='\n'?'enter':value===' '?'space':value.toLowerCase());
    }
    function backspace(){
      input.focus();
      const start=input.selectionStart??input.value.length;
      const end=input.selectionEnd??start;
      if(start===end&&start>0)input.setRangeText('',start-1,end,'end');
      else input.setRangeText('',start,end,'end');
      input.dispatchEvent(new Event('input',{bubbles:true}));
      pulseKey('backspace');
    }
    function replaceLastWord(word){
      const cursor=input.selectionStart??input.value.length;
      const before=input.value.slice(0,cursor);
      const match=before.match(/[\p{L}\p{N}']+$/u);
      if(!match)return;
      const start=cursor-match[0].length;
      input.focus();input.setRangeText(word,start,cursor,'end');
      input.dispatchEvent(new Event('input',{bubbles:true}));
      setStatus('Inserted local suggestion: '+word);
    }
    function pulseKey(key){
      const target=[...keyboard.querySelectorAll('[data-key]')].find(b=>b.dataset.key===key);
      if(!target)return;
      target.classList.remove('is-pressed');void target.offsetWidth;target.classList.add('is-pressed');
      window.setTimeout(()=>target.classList.remove('is-pressed'),150);
    }
    function refreshKeyLabels(){
      letterKeys().forEach(b=>{const key=b.dataset.key;b.textContent=shifted?key.toUpperCase():key;});
      keyboard.querySelector('[data-key="shift"]')?.classList.toggle('is-latched',shifted);
      keyboard.querySelector('[data-key="symbols"]')?.classList.toggle('is-latched',symbols);
      const symbolMap={q:'1',w:'2',e:'3',r:'4',t:'5',y:'6',u:'7',i:'8',o:'9',p:'0',a:'@',s:'#',d:'$',f:'%',g:'&',h:'-',j:'+',k:'(',l:')',z:'*',x:'"',c:"'",v:':',b:';',n:'!',m:'?'};
      letterKeys().forEach(b=>{const key=b.dataset.key;b.textContent=symbols?symbolMap[key]:shifted?key.toUpperCase():key;});
    }
    keyboard.addEventListener('click',e=>{
      const button=e.target.closest('button[data-key]');if(!button)return;
      const key=button.dataset.key;
      if(key==='shift'){shifted=!shifted;refreshKeyLabels();setStatus(shifted?'Shift enabled':'Shift disabled');return;}
      if(key==='symbols'){symbols=!symbols;shifted=false;refreshKeyLabels();setStatus(symbols?'Symbols and numbers enabled':'Letter keys enabled');return;}
      if(key==='backspace'){backspace();setStatus('Deleted character');return;}
      if(key==='space'){insert(' ');setStatus('Space inserted');return;}
      if(key==='enter'){insert('\n');setStatus('New line inserted');return;}
      const value=button.textContent;
      insert(value);
      if(shifted){shifted=false;refreshKeyLabels();}
      if(symbols){symbols=false;refreshKeyLabels();}
      setStatus('Typed “'+value+'”');
    });
    input.addEventListener('input',()=>{updateCounts();setStatus('Typing locally · not sent anywhere');});
    $('demo-clear').addEventListener('click',()=>{input.value='';input.focus();input.dispatchEvent(new Event('input',{bubbles:true}));setStatus('Text cleared');});
    $('demo-sample').addEventListener('click',()=>{input.value=samples;input.focus();input.setSelectionRange(input.value.length,input.value.length);input.dispatchEvent(new Event('input',{bubbles:true}));setStatus('Sample inserted');});
    $('demo-copy').addEventListener('click',async()=>{
      if(!input.value){setStatus('Nothing to copy yet');return;}
      try{if(navigator.clipboard&&window.isSecureContext){await navigator.clipboard.writeText(input.value);}else{input.focus();input.select();const ok=document.execCommand('copy');input.setSelectionRange(input.value.length,input.value.length);if(!ok)throw new Error('Clipboard unavailable');}setStatus('Copied to clipboard');}
      catch(_){setStatus('Copy was blocked by this browser. Select the text and copy it manually.');}
    });
    updateCounts();refreshKeyLabels();
  }

  initTheme();initNav();initLibrary();initStudio();initTypingDemo();$('theme-toggle').addEventListener('click',cycleTheme);refresh(true);setInterval(()=>refresh(false),REFRESH_MS);document.addEventListener('visibilitychange',()=>{if(!document.hidden)refresh(false);});window.addEventListener('focus',()=>refresh(false));
})();
