const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');
const root=path.join(__dirname,'..','src');
test('prepare-next starts after native reading position, excludes sections and stops at book end',()=>{
 const h=host({prepare_count:'3',batch_short:'false'});h.respond=input=>input;
 const actions=h.run('action.js').data;assert.ok(actions.prepare_next);assert.match(actions.prepare_next.description,/2 chương/);assert.equal(h.calls.length,0);
 h.position=0;assert.equal(h.run('prepare-next.js').code,0);assert.equal(h.calls.length,2);
 h.position=4;assert.match(h.run('prepare-next.js').data,/cuối truyện/);assert.equal(h.calls.length,2);
 h.position=99;assert.equal(h.run('prepare-next.js').code,1);assert.equal(h.calls.length,2);
 assert.deepEqual(h.calls.map(x=>x.body.messages[1].content),['Đoạn hai.','Đoạn ba.']);
 h.position=0;assert.equal(h.run('prepare-next.js').code,0);assert.equal(h.calls.length,2);
});
test('prepare-next validates count, reports missing local chapters and stops on request budget',()=>{
 for(const count of ['0','-1','11','3.5','NaN']) {const h=host({prepare_count:count});assert.equal(h.run('prepare-next.js').code,1);assert.equal(h.calls.length,0);}
 const missing=host({prepare_count:'2',batch_short:'false'});delete missing.chapters[2];assert.equal(missing.run('prepare-next.js').code,1);assert.equal(missing.calls.length,1);
 const limited=host({prepare_count:'3',daily_request_limit:'1',batch_short:'false'});assert.equal(limited.run('prepare-next.js').code,1);assert.equal(limited.calls.length,1);
 assert.match(limited.run('prepare-next.js').data,/Dừng sau 1/);assert.equal(limited.calls.length,1);
});
test('usage pagination counts older rows and malformed numeric usage remains unknown',()=>{
 const h=host({daily_request_limit:'501'});
 const day=new Date(),d=day.getFullYear()+'-'+('0'+(day.getMonth()+1)).slice(-2)+'-'+('0'+day.getDate()).slice(-2);
 for(let i=0;i<501;i++)h.rows.set('|ce_usage|'+i,JSON.stringify({day:d,provider:'deepseek',book:'book-1',tokens:1,input:1,output:0,cost:null}));
 h.rows.set('|ce_usage|bad',JSON.stringify({day:d,provider:'deepseek',book:'book-1'}));
 assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(h.calls.length,0);
 const stats=h.run('usage.js').data;assert.match(stats,/502 lượt, 501 xong, 0 lỗi, 1 thiếu usage/);assert.ok(!stats.includes('NaN'));
});
test('OpenRouter free router is permitted with paid generation locked',()=>{
 const h=host({translate_model:'openrouter-free',openrouter_model:'openrouter/free',openrouter_api_key:'or-test',allow_paid:'false'});
 assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);
});
function host(settings={}) {
  const state={settings:{api_key:'test-key',translate_model:'deepseek-flash',allow_paid:'true',fallback_deepseek:'true',...settings},rows:new Map(),calls:[],logs:[],book:'book-1',status:200,finish:'stop',bad:false,terms:[],
    toc:[{id:'a',position:0},{id:'s_section_1',position:1},{id:'b',position:2},{id:'c',position:4}],
    chapters:{0:'Đoạn một.',2:'Đoạn hai.',4:'Đoạn ba.'}};
  const context=vm.createContext({JSON,Math,Date,String,Number,Array,Object,RegExp,parseInt,parseFloat,isNaN,isFinite, __:args=>state.bridge?state.bridge(args):null,
    // Host timer is opt-in per test: without it ceSleep reports no wait and callers keep instant behaviour.
    sleep:ms=>{if(!state.sleeps)throw new Error('no timer');state.sleeps.push(ms);},
    Response:{success:data=>({code:0,data}),error:data=>({code:1,data})},
    localConfig:{getItem:k=>state.settings[k]??null},
    localBook:{getInfo:()=>({id:state.book,lastReadChapterIndex:state.position??0}),getTableOfContent:()=>state.toc,
      getChapterContent:p=>state.chapters[p]===undefined?null:{content:{raw:state.chapters[p]}},getNames:()=>state.names||{}},
    localDatabase:{get:(b,t,k)=>state.rows.get(b+'|'+t+'|'+k)??null,
      count:(b,t)=>[...state.rows.keys()].filter(key=>key.startsWith(b+'|'+t+'|')).length,
      list:(b,t,offset=0,limit=100000)=>[...state.rows.entries()].filter(([key])=>key.startsWith(b+'|'+t+'|')).slice(offset,offset+limit).map(([key,value])=>({key:key.slice((b+'|'+t+'|').length),value})),
      upsert:(b,t,k,v)=>{state.rows.set(b+'|'+t+'|'+k,v);return true;}},
    console:{log:s=>state.logs.push(s)},
    fetch:(url,options)=>{
      // GET without body = remote catalog download; offline unless a test supplies one.
      if(!options.body){state.gets=(state.gets||0)+1;if(state.catalog)return {ok:true,status:200,text:()=>JSON.stringify(state.catalog)};throw new Error('offline');}
      const body=JSON.parse(options.body);state.calls.push({url,options,body});
      if(state.netError && state.netError(url,state.calls.length))throw new Error('offline');
      if(state.errorBody && (state.statusFor?state.statusFor(url,state.calls.length):state.status)!==200)return {ok:false,status:state.statusFor?state.statusFor(url,state.calls.length):state.status,headers:state.headers||{},text:()=>state.errorBody};
      const input=body.messages[1].content;
      const reply=state.respond?state.respond(input):state.reply===undefined?'Đã sửa: '+input:state.reply;
      const payload=state.payload?state.payload(input):{text:reply,terms:state.terms};
      const content=state.rawContent!==undefined?state.rawContent:(state.bad?'invalid':JSON.stringify(payload));
      const status=state.statusFor?state.statusFor(url,state.calls.length):state.status;
      const finish=state.finishFor?state.finishFor(input,state.calls.length,url):state.finish;
      return {ok:status===200,status:status,text:()=>JSON.stringify({usage:state.usage,choices:[{finish_reason:finish,message:{content:content}}]})};
    }});
  // vBook 1.2.9 inlines only the entry script's imports; it has no runtime load().
  state.run=(name,...args)=>{
    const entry=fs.readFileSync(path.join(root,name),'utf8');
    const compiled=entry.replace(/load\(['"](.*?\.js)['"]\);?/g,(_,file)=>fs.readFileSync(path.join(root,file),'utf8'));
    vm.runInContext(compiled,context,{filename:name});
    return context.execute(...args);
  };
  return state;
}

test('whole chapter is sent once; AI can join broken sentences and freely reflow paragraphs',()=>{
  const h=host();const source='tu vi\ntừ nguyên anh trung kỳ\nHắn bước ra.\nHắn nói: “Đi thôi.”';
  const edited='Tu vi từ Nguyên Anh trung kỳ.\n\nHắn bước ra và nói:\n“Đi thôi.”';
  h.respond=()=>edited;
  assert.equal(h.run('translate.js',source,'vi','qaa','chapterContent').data,edited);
  assert.equal(h.calls.length,1);assert.equal(h.calls[0].body.messages[1].content,source);
  assert.ok(!h.calls[0].body.messages[0].content.includes('giữ đủ và đúng từng id'));
  assert.match(h.calls[0].body.messages[0].content,/tự nối.*tách đoạn/i);
});

test('153-line long chapter is never split, including when old batch preference is one',()=>{
  const h=host({paragraph_batch_size:'1'});
  const text=Array.from({length:153},(_,i)=>'Đoạn '+i+': '+('nội dung '.repeat(25))).join('\n').trim();
  assert.ok(text.length>12000);h.respond=input=>input;
  assert.equal(h.run('translate.js',text,'vi','qaa','chapterContent').data,text.replace(/ +\n/g,'\n'));
  assert.equal(h.calls.length,1);
  const manifest=JSON.parse(fs.readFileSync(path.join(root,'..','plugin.json'),'utf8'));
  assert.equal(manifest.config.max_length,0);assert.equal(manifest.config.max_line,0);
  assert.equal(h.calls[0].body.thinking.type,'disabled');
});

test('complete result is cached as a whole and original line boundaries are not guessed locally',()=>{
  const h=host();h.respond=input=>input;
  const text='tu vi\ntừ nguyên anh trung kỳ\n\n“Ta đi đây.”';
  h.run('translate.js',text,'vi','qaa','chapterContent');
  assert.equal(h.calls[0].body.messages[1].content,text);
  assert.equal(h.run('translate.js',text,'vi','qaa','chapterContent').data,text);
  assert.equal(h.calls.length,1);assert.ok([...h.rows.keys()].some(k=>k.includes('|edited_chapters|')));
});

test('model, prompt and book changes cannot reuse the wrong full chapter',()=>{
  const h=host();const run=()=>h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  run();h.settings.instructions='Giữ ta/ngươi';run();h.settings.translate_model='deepseek-v4-pro';run();h.book='book-2';run();
  assert.equal(h.calls.length,4);
});

test('corrupt cache and exact-input collisions do not display another chapter',()=>{
  const h=host();h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  const key=[...h.rows.keys()].find(k=>k.includes('|edited_chapters|'));const row=JSON.parse(h.rows.get(key));row.h='0-0-0-0';h.rows.set(key,JSON.stringify(row));
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,2);
  h.rows.set(key,'broken');h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,3);
});

test('missing API key fails before a paid request and never logs the saved key',()=>{
  const h=host({api_key:''});assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);assert.equal(h.calls.length,0);
  for(const status of [400,401,402,403,429,500]) {
    const a=host();a.status=status;const result=a.run('translate.js','Nội dung.','vi','qaa','chapterContent');
    assert.equal(result.code,1);assert.equal(a.calls.length,1);assert.ok(![...a.rows.keys()].some(k=>k.includes('|edited_chapters|')));
    assert.ok(!result.data.includes('test-key'));assert.ok(!a.logs.join('').includes('test-key'));
  }
});

test('malformed, empty, old paragraph envelopes and cut-off results are never cached or retried',()=>{
  for(const payload of [{},{text:''},{text:12},{text:'   '},{paragraphs:['a','b']}]) {
    const h=host();h.payload=()=>payload;
    assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);
    assert.equal(h.calls.length,1);assert.ok(![...h.rows.keys()].some(k=>k.includes('|edited_chapters|')));
  }
  for(const mode of ['json','length']) {
    const h=host({plain_output:'false'});if(mode==='json')h.bad=true;else h.finish='length';
    assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);
    assert.equal(h.calls.length,1);assert.ok(![...h.rows.keys()].some(k=>k.includes('|edited_chapters|')));
  }
});

test('obvious summary of a long chapter is rejected without using paragraph counts',()=>{
  const h=host();h.respond=()=> 'Tóm tắt ngắn.';
  assert.equal(h.run('translate.js','Nội dung cả chương. '.repeat(100),'vi','qaa','chapterContent').code,1);
  assert.ok(![...h.rows.keys()].some(k=>k.includes('|edited_chapters|')));assert.equal(h.calls.length,1);
});

test('nonchapter content passes through and empty chapters never spend tokens',()=>{
  const h=host();assert.equal(h.run('translate.js','Tên truyện.','vi','qaa','detail').data,'Tên truyện.');
  assert.equal(h.run('translate.js','  \n ','vi','qaa','chapterContent').data,'');assert.equal(h.calls.length,0);
});

test('HTML, entities and Unicode are normalized without a 4000-character paragraph split',()=>{
  const h=host({tts_friendly:'false'});h.respond=input=>input;
  const text='A'.repeat(5000);
  const result=h.run('translate.js','<p>'+text+'</p><script>ignore()</script><p>&#x1F600; &amp; &quot;B&quot;</p>','vi','qaa','chapterContent');
  assert.equal(result.data,text+'\n😀 & "B"');assert.equal(h.calls.length,1);
});

test('custom prompt variables stay usable and whole-chapter format overrides old line constraints',()=>{
  const h=host({system_prompt:'{source_language} → {target_language}\n{style_prompt}\n{source_prompt}\n{custom_instruction}\n{memory_prompt}',
    'instructions_book-1':'Giữ ta/ngươi','glossary_book-1':'Giữ Trúc Cơ'});
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');const prompt=h.calls[0].body.messages[0].content;
  assert.match(prompt,/Giữ ta\/ngươi/);assert.match(prompt,/Giữ Trúc Cơ/);assert.match(prompt,/nguyên chương/);
  assert.ok(!/\{(?:source_language|target_language|style_prompt|source_prompt|custom_instruction|memory_prompt)\}/.test(prompt));
});

test('custom styles still appear and editing a style invalidates the chapter cache',()=>{
  const h=host({translate_style:'cung-dau'});h.rows.set('|editing_prompts|cung-dau','Cổ phong tiết chế');
  assert.ok(h.run('style.js').data.some(x=>x.id==='cung-dau'));
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');h.rows.set('|editing_prompts|cung-dau','Giữ vai vế');
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,2);
});

test('names are learned from the same chapter call and only relevant memory is sent later',()=>{
  const h=host();h.terms=[['character','Lâm Phàm'],['place','Thanh Vân Sơn']];
  h.run('translate.js','Lâm Phàm đến Thanh Vân Sơn.','vi','qaa','chapterContent');
  assert.equal(h.rows.get('book-1|ce_characters|Lâm Phàm'),'Lâm Phàm');assert.equal(h.calls.length,1);
  h.terms=[];h.run('translate.js','Lâm Phàm quay lại.','vi','qaa','chapterContent');
  assert.match(h.calls[1].body.messages[0].content,/Lâm Phàm/);assert.ok(!h.calls[1].body.messages[0].content.includes('Thanh Vân Sơn'));
  h.book='book-2';h.run('translate.js','Lâm Phàm quay lại.','vi','qaa','chapterContent');
  assert.ok(!h.calls[2].body.messages[0].content.includes('Lâm Phàm'));
});

test('auto learning never overwrites manual names or invalidates paid chapter results',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm Phàm','Tên chuẩn');h.terms=[['character','Lâm Phàm']];
  const run=()=>h.run('translate.js','Lâm Phàm đến.','vi','qaa','chapterContent');
  run();assert.equal(h.rows.get('book-1|ce_characters|Lâm Phàm'),'Tên chuẩn');run();assert.equal(h.calls.length,1);
  h.settings.memory_revision='2';run();assert.equal(h.calls.length,2);
});

test('memory switches, literal-name validation and per-table cap remain enforced',()=>{
  for(const setting of ['auto_memory','use_memory']) {
    const h=host({[setting]:'false'});h.terms=[['character','Lâm Phàm']];
    h.run('translate.js','Lâm Phàm đến.','vi','qaa','chapterContent');assert.ok(!h.rows.has('book-1|ce_characters|Lâm Phàm'));
  }
  const h=host();h.terms=[['character','Không Có'],['character','Hắn'],['url','Lâm Phàm'],['place','A'.repeat(100)]];
  h.run('translate.js','Lâm Phàm đến.','vi','qaa','chapterContent');assert.equal([...h.rows.keys()].filter(k=>/\|ce_(characters|places|terms)\|/.test(k)).length,0);
  for(let i=0;i<200;i++)h.rows.set('book-1|ce_characters|Nhân Vật '+i,'Nhân Vật '+i);
  h.terms=[['character','Lâm Phàm']];h.run('translate.js','Lâm Phàm về.','vi','qaa','chapterContent');assert.ok(!h.rows.has('book-1|ce_characters|Lâm Phàm'));
});




test('native single-pass settings keep API input visible without obsolete paragraph controls',()=>{
  const h=host({api_key:'',ce_advanced:'true'});
  for(const book of ['', 'book-1']) {
    h.book=book;const cfg=h.run('config.js');assert.equal(cfg.code,0);assert.equal(cfg.data.api_key.mode,'input');
    assert.equal(cfg.data.paragraph_batch_size,undefined);assert.ok(cfg.data.system_prompt);
  }
  assert.equal(h.calls.length,0);
});

test('Vietnamese editing target still passes the native base-language gate',()=>{
  const h=host();const languages=h.run('language.js').data;
  assert.equal(languages.find(x=>x.type==='from').id,'vi');assert.equal(languages.find(x=>x.type==='to').id,'qaa');
  const a=h.run('check-language.js');assert.equal(a.code,1);
  h.settings.translate_to_language='qaa';assert.equal(h.run('check-language.js').code,0);assert.equal(h.calls.length,0);
});


test('model picker exposes DeepSeek plus the free providers',()=>{
  const ids=host().run('model.js').data.map(m=>m.id);
  for(const id of ['deepseek-flash','deepseek-v4-pro','gemini-flash-lite','openrouter-free','groq-free','custom'])
    assert.ok(ids.includes(id),id);
});

test('a free provider routes to its own endpoint without DeepSeek-only fields',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,1);assert.match(h.calls[0].url,/generativelanguage\.googleapis\.com/);
  assert.equal(h.calls[0].options.headers.Authorization,'Bearer g-key');
  assert.equal(h.calls[0].body.model,'gemini-flash-lite-latest');assert.equal(h.calls[0].body.thinking,undefined);
});

test('a free provider over quota falls back once to paid DeepSeek Flash',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,2);assert.match(h.calls[0].url,/googleapis/);assert.match(h.calls[1].url,/api\.deepseek\.com/);
  assert.equal(h.calls[1].body.model,'deepseek-flash');assert.equal(h.calls[1].body.thinking.type,'disabled');
  assert.ok([...h.rows.keys()].some(k=>k.includes('|edited_chapters|')));
});

test('fallback is skipped when turned off or when no DeepSeek key is set',()=>{
  const off=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key',fallback_deepseek:'false'});off.status=429;
  assert.equal(off.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);assert.equal(off.calls.length,1);
  const noKey=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key',api_key:''});noKey.status=429;
  assert.equal(noKey.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);assert.equal(noKey.calls.length,1);
});

test('a wrong/missing free-provider key (401/403) surfaces instead of silently billing DeepSeek',()=>{
  for(const status of [401,403]) {
    const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'bad-key'});
    h.statusFor=url=>url.includes('deepseek')?200:status;
    const result=h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent');
    assert.equal(result.code,1,status);              // surfaced as an error
    assert.equal(h.calls.length,1,status);           // only the free provider, no DeepSeek call
    assert.match(h.calls[0].url,/googleapis/);
    assert.ok(h.calls.every(c=>!/api\.deepseek\.com/.test(c.url)),status);
    assert.ok(![...h.rows.keys()].some(k=>k.includes('|edited_chapters|')),status);
  }
});


test('with no model set, the reader uses the configured default instead of hardcoded DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');  // vBook passes no model arg
  assert.match(h.calls[0].url,/generativelanguage\.googleapis\.com/);
});

test('custom provider normalizes the base URL and requires an explicit model id',()=>{
  const h=host({translate_model:'custom',custom_api_key:'c-key',custom_base_url:'https://host/v1',custom_model:'glm-4.6-flash',api_key:''});
  h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls[0].url,'https://host/v1/chat/completions');assert.equal(h.calls[0].body.model,'glm-4.6-flash');
  const noModel=host({translate_model:'custom',custom_api_key:'c-key',custom_base_url:'https://host/v1',api_key:''});
  assert.equal(noModel.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);assert.equal(noModel.calls.length,0);
});

test('free and DeepSeek results cache separately so switching provider does not reuse the other',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.run('translate.js','Cùng một chương.','vi','qaa','chapterContent');assert.equal(h.calls.length,1);
  h.settings.translate_model='deepseek-flash';h.run('translate.js','Cùng một chương.','vi','qaa','chapterContent');
  assert.equal(h.calls.length,2);assert.match(h.calls[1].url,/api\.deepseek\.com/);
});

test('a transient 503 retries the SAME free provider before touching DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.statusFor=(url,n)=>n===1?503:200;   // busy once, then OK
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,2);assert.ok(h.calls.every(c=>/googleapis/.test(c.url)));
});

test('a persistent 503 falls back to DeepSeek only after retrying the free provider',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.statusFor=url=>url.includes('deepseek')?200:503;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,4);   // 3 Gemini attempts + 1 DeepSeek
  assert.ok(h.calls.slice(0,3).every(c=>/googleapis/.test(c.url)));assert.match(h.calls[3].url,/api\.deepseek\.com/);
});

test('a quota 429 does not waste free-provider retries, falls straight to DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,2);assert.match(h.calls[0].url,/googleapis/);assert.match(h.calls[1].url,/api\.deepseek\.com/);
});

test('Cloudflare Workers AI builds a per-account endpoint and uses its default model',()=>{
  const h=host({translate_model:'cloudflare-free',cloudflare_api_key:'cf-key',cloudflare_account_id:'acc123'});h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls[0].url,'https://api.cloudflare.com/client/v4/accounts/acc123/ai/v1/chat/completions');
  assert.equal(h.calls[0].options.headers.Authorization,'Bearer cf-key');
  assert.equal(h.calls[0].body.model,'@cf/meta/llama-3.3-70b-instruct-fp8-fast');
  const noAcc=host({translate_model:'cloudflare-free',cloudflare_api_key:'cf-key',api_key:''});
  assert.equal(noAcc.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);assert.equal(noAcc.calls.length,0);
});

test('custom JSON mode off omits response_format and accepts a plain-text reply',()=>{
  const h=host({translate_model:'custom',custom_api_key:'c',custom_base_url:'http://127.0.0.1:8080',custom_model:'local',custom_json_mode:'false',api_key:''});
  h.rawContent='Đoạn văn đã biên tập.';   // raw text, not a JSON envelope
  assert.equal(h.run('translate.js','Nội dung gốc.','vi','qaa','chapterContent').data,'Đoạn văn đã biên tập.');
  assert.equal(h.calls[0].body.response_format,undefined);assert.equal(h.calls[0].url,'http://127.0.0.1:8080/chat/completions');
});

test('custom JSON mode on still requires a valid JSON envelope',()=>{
  const h=host({translate_model:'custom',custom_api_key:'c',custom_base_url:'http://127.0.0.1:8080',custom_model:'local',api_key:'',plain_output:'false'});
  h.rawContent='văn bản thuần, không JSON';
  assert.equal(h.run('translate.js','Nội dung gốc.','vi','qaa','chapterContent').code,1);
  assert.deepEqual(h.calls[0].body.response_format,{type:'json_object'});
});

test('genre style presets are offered in the style picker',()=>{
  const ids=host().run('style.js').data.map(s=>s.id);
  for(const id of ['natural','wuxia','modern','ngontinh','cungdau','huyenhuyen','khoahuyen','trinhtham'])
    assert.ok(ids.includes(id),id);
});

test('shared glossary applies to every book while per-book glossary stays story-specific',()=>{
  const h=host({shared_glossary:'Giữ ta/ngươi',['glossary_book-1']:'Giữ Trúc Cơ'});
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  const prompt=h.calls[0].body.messages[0].content;
  assert.match(prompt,/DÙNG CHUNG/);assert.match(prompt,/Giữ ta\/ngươi/);
  assert.match(prompt,/RIÊNG CHO TRUYỆN/);assert.match(prompt,/Giữ Trúc Cơ/);
  h.book='book-2';h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  const prompt2=h.calls[1].body.messages[0].content;
  assert.match(prompt2,/Giữ ta\/ngươi/);assert.ok(!prompt2.includes('Giữ Trúc Cơ'));
});

test('a chapter that overruns the output budget is split in half on the same source, not sent to DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});
  const text='Đoạn một dài hơn.\n\nĐoạn hai dài hơn.';
  h.finishFor=input=>input.length>text.length*0.7?'length':'stop';  // full chapter truncates; a half completes
  h.respond=input=>input;
  const result=h.run('translate.js',text,'vi','qaa','chapterContent');
  assert.equal(result.code,0);assert.equal(result.data,text);
  assert.equal(h.calls.length,3);   // 1 full (cut off) + 2 halves
  assert.ok(h.calls.every(c=>/googleapis/.test(c.url)));
});

test('auto-split off lets a truncated chapter fall back to DeepSeek instead of splitting',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key',auto_split:'false'});h.respond=input=>input;
  h.finishFor=(input,n)=>n===1?'length':'stop';
  const result=h.run('translate.js','Đoạn một.\n\nĐoạn hai.','vi','qaa','chapterContent');
  assert.equal(result.code,0);assert.equal(h.calls.length,2);
  assert.match(h.calls[0].url,/googleapis/);assert.match(h.calls[1].url,/api\.deepseek\.com/);
});

test('a truncated chapter with no interior break cannot be split and falls back',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.finishFor=(input,n)=>n===1?'length':'stop';
  const result=h.run('translate.js','Một dòng không thể chia.','vi','qaa','chapterContent');
  assert.equal(result.code,0);assert.equal(h.calls.length,2);
  assert.match(h.calls[1].url,/api\.deepseek\.com/);
});

test('memory export shares learned names and import adds them to another story without overwriting',()=>{
  const h=host();
  h.rows.set('book-1|ce_characters|Lâm Phàm','Lâm Phàm');
  h.rows.set('book-1|ce_places|Thanh Vân Sơn','Thanh Vân Sơn');
  assert.equal(h.run('export-memory.js').code,0);
  assert.equal(h.rows.get('|ce_shared_memory|character|Lâm Phàm'),'Lâm Phàm');
  assert.equal(h.rows.get('|ce_shared_memory|place|Thanh Vân Sơn'),'Thanh Vân Sơn');
  h.book='book-2';h.rows.set('book-2|ce_characters|Lâm Phàm','Tên đã có');
  assert.equal(h.run('import-memory.js').code,0);
  assert.equal(h.rows.get('book-2|ce_characters|Lâm Phàm'),'Tên đã có');       // existing not overwritten
  assert.equal(h.rows.get('book-2|ce_places|Thanh Vân Sơn'),'Thanh Vân Sơn');  // new one added
});

test('export with no learned memory and import from an empty clipboard both report cleanly',()=>{
  const empty=host();assert.equal(empty.run('export-memory.js').code,1);
  const noClip=host();assert.equal(noClip.run('import-memory.js').code,1);
  const noBook=host();noBook.book='';assert.equal(noBook.run('export-memory.js').code,1);assert.equal(noBook.run('import-memory.js').code,1);
});

test('shared-memory clipboard and genre/split settings appear in config',()=>{
  const cfg=host({ce_advanced:'true'}).run('config.js');
  assert.equal(cfg.data.shared_glossary.mode,'input');
  assert.equal(cfg.data.auto_split.mode,'toggle');
  assert.equal(cfg.data.ce_shared_memory.mode,'database');
});

test('action offers memory export/import without spending API calls',()=>{
  const h=host({chapter_from:'2',chapter_to:'3'});const result=h.run('action.js');
  assert.ok(result.data.export_memory);assert.ok(result.data.import_memory);
  assert.equal(result.data.export_memory.script,'export-memory.js');
  assert.equal(h.calls.length,0);
});

test('PC local (LAN) routes to the LAN endpoint, needs no key, defaults JSON mode off with a longer timeout',()=>{
  const h=host({translate_model:'lan-local',lan_base_url:'http://192.168.1.10:8080',lan_model:'qwen',api_key:''});
  h.rawContent='Đoạn đã biên tập.';   // plain text, no JSON envelope
  const result=h.run('translate.js','Nội dung gốc.','vi','qaa','chapterContent');
  assert.equal(result.data,'Đoạn đã biên tập.');
  assert.equal(h.calls[0].url,'http://192.168.1.10:8080/chat/completions');
  assert.equal(h.calls[0].body.response_format,undefined);
  assert.equal(h.calls[0].options.headers.Authorization,'Bearer local');   // placeholder key, none entered
  assert.equal(h.calls[0].options.timeout,600000);
});

test('request_timeout overrides the per-request timeout and LAN JSON mode can be turned on',()=>{
  const h=host({translate_model:'lan-local',lan_base_url:'http://127.0.0.1:8080',lan_model:'q',lan_json_mode:'true',request_timeout:'900',api_key:'',plain_output:'false'});
  h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.deepEqual(h.calls[0].body.response_format,{type:'json_object'});
  assert.equal(h.calls[0].options.timeout,900000);
});

test('PC local (LAN) without an endpoint fails before any call and does not fall back without a DeepSeek key',()=>{
  const h=host({translate_model:'lan-local',lan_model:'q',api_key:''});
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);
  assert.equal(h.calls.length,0);
});

test('LAN preset, timeout field appear in config and the model picker',()=>{
  const cfg=host({__native_translate_model:'lan-local',ce_advanced:'true'}).run('config.js');
  assert.equal(cfg.data.lan_base_url.mode,'input');
  assert.equal(cfg.data.lan_json_mode.mode,'toggle');
  assert.equal(cfg.data.request_timeout.format,'number');
  assert.ok(host().run('model.js').data.map(m=>m.id).includes('lan-local'));
});





test('new defaults choose free provider and lock paid generation but allow existing cache',()=>{
 const h=host({translate_model:'',allow_paid:'false',fallback_deepseek:'',gemini_api_key:'g'});h.respond=x=>x;
 assert.equal(h.run('translate.js','Free.','vi','qaa','chapterContent').code,0);assert.match(h.calls[0].url,/googleapis/);
 const paid=host();paid.run('translate.js','Cached.','vi','qaa','chapterContent');paid.settings.allow_paid='false';paid.settings.daily_request_limit='1';
 assert.equal(paid.run('translate.js','Cached.','vi','qaa','chapterContent').code,0);assert.equal(paid.calls.length,1);
 assert.equal(paid.run('translate.js','New.','vi','qaa','chapterContent').code,1);assert.equal(paid.calls.length,1);
 const quota=host({translate_model:'gemini-flash-lite',gemini_api_key:'g',allow_paid:'false',fallback_deepseek:''});quota.status=429;
 assert.equal(quota.run('translate.js','Quota.','vi','qaa','chapterContent').code,1);assert.equal(quota.calls.length,1);
});
test('usage records returned tokens/cost on failed and successful attempts without content or keys',()=>{
 const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'secret'});h.usage={prompt_tokens:11,completion_tokens:4,total_tokens:15,cost:0.001};h.statusFor=(url,n)=>n===1?503:200;
 assert.equal(h.run('translate.js','PRIVATE CHAPTER','vi','qaa','chapterContent').code,0);
 const rows=[...h.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v));assert.equal(rows.length,2);assert.ok(rows.every(r=>r.tokens===15 && r.cost===0.001));
 assert.ok(rows.every(r=>!JSON.stringify(r).includes('PRIVATE') && !JSON.stringify(r).includes('secret')));
 const stats=h.run('usage.js');assert.match(stats.data,/30 token/);assert.match(stats.data,/Truyện này/);
});
test('request limits count retries; token limits stop on missing usage and after observed total',()=>{
 const h=host({daily_request_limit:'1'});h.run('translate.js','One.','vi','qaa','chapterContent');assert.equal(h.run('translate.js','Two.','vi','qaa','chapterContent').code,1);assert.equal(h.calls.length,1);
 const missing=host({daily_token_limit:'100'});missing.run('translate.js','One.','vi','qaa','chapterContent');assert.equal(missing.run('translate.js','Two.','vi','qaa','chapterContent').code,1);assert.equal(missing.calls.length,1);assert.match(missing.run('usage.js').data,/1 thiếu usage/);
 const used=host({daily_token_limit:'10'});used.usage={total_tokens:12};used.run('translate.js','One.','vi','qaa','chapterContent');assert.equal(used.run('translate.js','Two.','vi','qaa','chapterContent').code,1);assert.equal(used.calls.length,1);
});
test('re-edit selects one-based TOC item, retains cache on failure, replaces only after success',()=>{
 const h=host({reedit_chapter:'2'});h.respond=x=>'Old '+x;h.run('translate.js',h.chapters[2],'vi','qaa','chapterContent');const before=new Map([...h.rows.entries()].filter(([k])=>k.includes('|edited_chapters|')));
 const preview=h.run('action.js');assert.match(preview.data.reedit.description,/Mục 2/);h.status=402;assert.equal(h.run('reedit.js').code,1);
 assert.deepEqual(new Map([...h.rows.entries()].filter(([k])=>k.includes('|edited_chapters|'))),before);
 h.status=200;h.respond=x=>'New '+x;const n=h.calls.length;assert.equal(h.run('reedit.js').code,0);assert.equal(h.calls.length,n+1);assert.equal(h.calls.at(-1).body.messages[1].content,h.chapters[2]);
 assert.match(h.run('translate.js',h.chapters[2],'vi','qaa','chapterContent').data,/New/);assert.equal(h.calls.length,n+1);
});

test('re-edit current chapter maps native position, never filtered TOC array index',()=>{
 const h=host();h.toc[0].position=2;h.toc[2].position=4;h.toc[3].position=6;
 assert.match(h.run('action.js').data.reedit.description,/Không xác định/);
 const n=h.calls.length;assert.equal(h.run('reedit.js').code,1);assert.equal(h.calls.length,n);
 const normal=host();assert.match(normal.run('action.js').data.reedit.description,/Mục 1/);
 assert.equal(normal.run('reedit.js').code,0);assert.equal(normal.calls[0].body.messages[1].content,normal.chapters[0]);
});
test('new configuration defaults never authorize paid fallback',()=>{
 const cfg=host().run('config.js').data;assert.equal(cfg.allow_paid.default,'false');assert.equal(cfg.fallback_deepseek.default,'false');
});

const token='12345678-1234-1234-1234-123456789abc';
test('lock rechecks cache populated by another runtime before acquisition',()=>{
 const h=host();let unlocks=0;
 h.bridge=([cmd,b,key])=>{if(cmd==='HaoDH_AI_capabilities')return true;if(cmd==='HaoDH_AI_lock'){h.rows.set(b+'|edited_chapters|'+key,JSON.stringify({source:'Hello.',signature:'unused',text:'other'}));return token;}unlocks++;return true;};
 // Capture the actual signature from the saved row using an earlier identical run.
 h.run('translate.js','Hello.','vi','qaa','chapterContent');const entry=[...h.rows].find(([k])=>k.includes('|edited_chapters|'));assert.ok(entry);h.rows.clear();h.calls.length=0;
 h.bridge=([cmd,b,key])=>{if(cmd==='HaoDH_AI_capabilities')return true;if(cmd==='HaoDH_AI_lock'){h.rows.set(entry[0],entry[1]);return token;}unlocks++;return true;};
 assert.equal(h.run('translate.js','Hello.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,0);assert.equal(unlocks,2);
});
test('supported lock failures fail closed and provider failures release lease',()=>{
 const h=host();h.bridge=([cmd])=>{if(cmd==='HaoDH_AI_capabilities')return true;throw Error('lock failed');};assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(h.calls.length,0);
 const p=host({fallback_deepseek:'false'});let released=0;p.status=400;p.bridge=([cmd])=>cmd==='HaoDH_AI_capabilities'?true:cmd==='HaoDH_AI_lock'?token:(released++,true);assert.equal(p.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(released,1);
});

test('cache write failure releases native lease; force re-edit bypasses cache under lease',()=>{
 const h=host();let releases=0,locks=0;h.bridge=([cmd])=>cmd==='HaoDH_AI_capabilities'?true:cmd==='HaoDH_AI_lock'?(locks++,token):(releases++,true);
 assert.equal(h.run('translate.js','Đoạn một.','vi','qaa','chapterContent').code,0);
 assert.equal(h.run('reedit.js').code,0);assert.equal(h.calls.length,2);assert.equal(locks,2);assert.equal(releases,2);
 const bad=host();let freed=0;bad.bridge=([cmd])=>cmd==='HaoDH_AI_capabilities'?true:cmd==='HaoDH_AI_lock'?token:(freed++,true);
 bad.rows.set=()=>{throw Error('disk full');};assert.equal(bad.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(freed,1);
});
test('old native capability null and unknown command preserve compatibility',()=>{
 for(const bridge of [()=>null,()=>{throw Error('Unknown function');}]){const h=host();h.bridge=bridge;assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);}
});

test('native model governs provider settings and preparation despite legacy overrides',()=>{
 const h=host({__native_translate_model:'gemini-flash-lite',translate_model:'deepseek-flash',batch_model:'lan-local',gemini_api_key:'dummy',fallback_deepseek:'false'});h.respond=x=>x;
 const before={...h.settings};const cfg=h.run('config.js').data;
 assert.ok(cfg.gemini_api_key);assert.equal(cfg.api_key,undefined);assert.equal(cfg.lan_base_url,undefined);
 for(const key of ['translate_model','batch_model','chapter_from','chapter_to'])assert.equal(cfg[key],undefined);
 assert.equal(cfg.system_prompt,undefined);assert.ok(cfg.ce_advanced);assert.equal(h.run('action.js').data.edit_range,undefined);
 assert.equal(h.run('prepare-next.js').code,0);assert.ok(h.calls.every(c=>/googleapis/.test(c.url)));
 assert.deepEqual(h.settings,before);
 h.settings.ce_advanced='true';assert.ok(h.run('config.js').data.system_prompt);
});
test('provider schema switching preserves credentials and chapter cache',()=>{
 const h=host({__native_translate_model:'gemini-flash-lite',gemini_api_key:'dummy',fallback_deepseek:'false'});h.respond=x=>x;
 assert.equal(h.run('translate.js','Chương thử.','vi','qaa','chapterContent').code,0);
 h.settings.__native_translate_model='lan-local';assert.ok(h.run('config.js').data.lan_base_url);
 h.settings.__native_translate_model='gemini-flash-lite';assert.ok(h.run('config.js').data.gemini_api_key);
 assert.equal(h.run('translate.js','Chương thử.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);assert.equal(h.settings.gemini_api_key,'dummy');
});

test('native queue capability hides duplicated prepare UI only on validated hosts',()=>{
 for(const cap of ['3','6','10']) {
  const h=host({__native_ai_controls_version:cap,prepare_count:'7'});
  assert.equal(h.run('config.js').data.prepare_count,undefined);assert.equal(h.run('action.js').data.prepare_next,undefined);
  assert.equal(h.settings.prepare_count,'7');assert.equal(!!h.run('action.js').data.reedit,Number(cap)<7);
 }
 for(const cap of ['',null,'2','3garbage','true','3.5']) {
  const h=host({__native_ai_controls_version:cap});assert.ok(h.run('config.js').data.prepare_count);assert.ok(h.run('action.js').data.prepare_next);
 }
});

test('settings identify the selected native model without exposing credentials or A–B controls',()=>{
 const h=host({__native_translate_model:'lan-local',lan_api_key:'dummy-secret',__native_ai_controls_version:'6'});
 const cfg=h.run('config.js').data;
 assert.match(cfg.ce_advanced.subtitle,/PC local/);
 assert.ok(!JSON.stringify(cfg).includes('dummy-secret'));
 assert.ok(!JSON.stringify(cfg).includes('A–B'));
 assert.equal(cfg.prepare_count,undefined);
});

test('AI7 menu handshake and usage do not spend API; re-edit bypasses only matching chapter cache',()=>{
 const h=host({__native_ai_controls_version:'7'});h.respond=x=>x;
 assert.equal(h.run('translate.js','AI7','vi','qaa','haodhAiInfo').data,'HaoDH-AI7:1');
 const usage=h.run('translate.js','AI7','vi','qaa','haodhUsage');assert.equal(usage.code,0);assert.match(usage.data,/token/);assert.equal(h.calls.length,0);
 const normal=()=>h.run('translate.js','Chương menu.','vi','qaa','chapterContent','deepseek-flash','natural');
 assert.equal(normal().code,0);assert.equal(normal().code,0);assert.equal(h.calls.length,1);
 assert.equal(h.run('translate.js','Chương menu.','vi','qaa','haodhReedit','deepseek-flash','natural').code,0);assert.equal(h.calls.length,2);
 assert.equal(normal().code,0);assert.equal(h.calls.length,2);
});
test('AI7 last-error summary keeps no provider response text or secret',()=>{
 const h=host({__native_ai_controls_version:'7',fallback_deepseek:'false'});h.status=401;
 assert.equal(h.run('translate.js','Chương lỗi.','vi','qaa','chapterContent').code,1);
 const summary=h.run('translate.js','AI7','vi','qaa','haodhUsage');assert.equal(summary.code,0);assert.match(summary.data,/Lỗi gần nhất/);
 assert.ok(!JSON.stringify([...h.rows]).includes('body.message'));assert.ok(h.calls.length===1);
});

test('AI7 hides only the redundant re-edit action and older hosts reject native commands before API',()=>{
 const h=host({__native_ai_controls_version:'7',reedit_chapter:'9'});
 assert.equal(h.run('action.js').data.reedit,undefined);assert.equal(h.run('config.js').data.reedit_chapter,undefined);assert.equal(h.settings.reedit_chapter,'9');
 for(const cap of ['','6','7junk']){const old=host({__native_ai_controls_version:cap});assert.equal(old.run('translate.js','Text.','vi','qaa','haodhReedit').code,1);assert.equal(old.calls.length,0);}
});

 test('original chapter heading is excluded from AI and retained on save and cache hits',()=>{
 const h=host();h.reply='Văn đã biên tập.';
 const input='Chương 6: Luyện đan (2)\n\nTu vi từ nguyên anh trung kỳ.';
 const first=h.run('translate.js',input,'vi','qaa','chapterContent');
 assert.equal(first.code,0);assert.equal(first.data,'Chương 6: Luyện đan (2)\n\nVăn đã biên tập.');
 assert.equal(h.calls[0].body.messages[1].content,'Tu vi từ nguyên anh trung kỳ.');
 assert.equal(h.run('translate.js',input,'vi','qaa','chapterContent').data,first.data);assert.equal(h.calls.length,1);
 });

test('target picker offers one Vietnamese editing choice; legacy vi still executes',()=>{const h=host();const targets=h.run('language.js').data.filter(x=>x.type==='to');assert.equal(targets.length,1);assert.equal(targets[0].id,'qaa');assert.equal(h.run('translate.js','Một chương.','vi','vi','chapterContent').code,0);});

test('missing free-provider key, endpoint or model never falls back to paid DeepSeek',()=>{
  for(const settings of [{translate_model:'gemini-flash-lite',gemini_api_key:''},{translate_model:'custom',custom_api_key:'c',custom_model:'m'},{translate_model:'openrouter-free',openrouter_api_key:'o'}]) {
    const h=host(settings);h.respond=input=>input;
    const result=h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
    assert.equal(result.code,1,JSON.stringify(settings));assert.equal(h.calls.length,0,JSON.stringify(settings));
  }
});

test('a per-minute 429 waits the API-given delay and retries the same free source, not DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;h.sleeps=[];
  h.errorBody=JSON.stringify({error:{code:429,details:[{violations:[{quotaId:'GenerateRequestsPerMinutePerProjectPerModel-FreeTier'}]},{'@type':'type.googleapis.com/google.rpc.RetryInfo',retryDelay:'17s'}]}});
  h.statusFor=(url,n)=>n===1?429:200;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,2);assert.ok(h.calls.every(c=>/googleapis/.test(c.url)));assert.deepEqual(h.sleeps,[17000]);
});

test('a daily-quota 429 skips waiting and falls back to DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;h.sleeps=[];
  h.errorBody=JSON.stringify({error:{code:429,details:[{violations:[{quotaId:'GenerateRequestsPerDayPerProjectPerModel-FreeTier'}]}]}});
  h.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(h.run('translate.js','Nội dung chương.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,2);assert.match(h.calls[1].url,/api\.deepseek\.com/);assert.deepEqual(h.sleeps,[]);
});

test('per-minute 429 waits at most twice, then falls back; long or Retry-After delays are honoured',()=>{
  const h=host({translate_model:'groq-free',groq_api_key:'g'});h.respond=input=>input;h.sleeps=[];
  h.errorBody='{"error":{"message":"Rate limit reached for model on tokens per minute (TPM). Please try again in 7.5s."}}';
  h.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.deepEqual(h.sleeps,[8000,8000]);assert.equal(h.calls.length,4);assert.match(h.calls[3].url,/api\.deepseek\.com/);
  const far=host({translate_model:'groq-free',groq_api_key:'g'});far.respond=input=>input;far.sleeps=[];
  far.errorBody='{"error":{"message":"Rate limit reached on requests per minute. Please try again in 5m10s."}}';far.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(far.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);assert.deepEqual(far.sleeps,[]);assert.equal(far.calls.length,2);
  const header=host({translate_model:'openrouter-free',openrouter_model:'x:free',openrouter_api_key:'o'});header.respond=input=>input;header.sleeps=[];
  header.errorBody='{}';header.headers={'retry-after':'3'};header.statusFor=(url,n)=>n===1?429:200;
  assert.equal(header.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);assert.deepEqual(header.sleeps,[3000]);
});

test('without a host timer a 429 keeps the old immediate fallback and 503 retries still happen',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;
  h.errorBody='{"error":{"message":"per minute"}}';h.statusFor=url=>url.includes('deepseek')?200:429;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,2);
});

test('a transient 503 backs off before retrying when the host has a timer',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key'});h.respond=input=>input;h.sleeps=[];
  h.statusFor=url=>url.includes('deepseek')?200:503;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);assert.deepEqual(h.sleeps,[2000,5000]);
});

test('network failures and HTTP errors without usage do not block the day under a token limit',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g-key',daily_token_limit:'1000',fallback_deepseek:'false'});h.respond=input=>input;h.usage={total_tokens:10};
  h.netError=(url,n)=>n<=3;   // three attempts all drop
  assert.equal(h.run('translate.js','Một.','vi','qaa','chapterContent').code,1);
  h.status=500;h.netError=null;h.usage=undefined;
  assert.equal(h.run('translate.js','Hai.','vi','qaa','chapterContent').code,1);
  h.status=200;h.usage={total_tokens:10};
  assert.equal(h.run('translate.js','Ba.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls.length,7);
  const stats=h.run('usage.js').data;assert.match(stats,/Tổng: \d+ lượt, \d+ xong, 6 lỗi, \d+ token/);
  const ok=host({daily_token_limit:'100'});ok.run('translate.js','One.','vi','qaa','chapterContent');   // success without usage still blocks
  assert.equal(ok.run('translate.js','Two.','vi','qaa','chapterContent').code,1);
});

test('a chapter clearly over the output budget is split before sending and the second half gets read-only context',()=>{
  const h=host({translate_model:'cloudflare-free',cloudflare_account_id:'acc',cloudflare_api_key:'cf'});h.respond=input=>input;
  const para='Câu chuyện tiếp diễn với nhiều chi tiết. '.repeat(120);
  const text=[para+'A',para+'B',para+'C',para+'D'].join('\n\n');
  assert.ok(text.length/2.5>8192*0.8);
  const result=h.run('translate.js',text,'vi','qaa','chapterContent');
  assert.equal(result.code,0);assert.equal(result.data,text);
  assert.ok(h.calls.length>=2 && h.calls.every(c=>(c.body.messages[1].content.length/2.5+200)<=8192*0.8));
  assert.ok(!h.calls[0].body.messages[0].content.includes('NGỮ CẢNH NGAY TRƯỚC'));
  assert.ok(h.calls.slice(1).every(c=>c.body.messages[0].content.includes('NGỮ CẢNH NGAY TRƯỚC')));
  const small=host({translate_model:'cloudflare-free',cloudflare_account_id:'acc',cloudflare_api_key:'cf'});small.respond=input=>input;
  small.run('translate.js','Ngắn.','vi','qaa','chapterContent');assert.equal(small.calls.length,1);
});

test('memory learns how a convert name was rendered and still accepts old two-item replies',()=>{
  const h=host();h.terms=[['character','Lâm động','Lâm Động'],['place','Thanh Vân Sơn']];h.respond=()=>'Lâm Động lên Thanh Vân Sơn.';
  h.run('translate.js','Lâm động lên Thanh Vân Sơn.','vi','qaa','chapterContent');
  assert.equal(h.rows.get('book-1|ce_characters|Lâm động'),'Lâm Động');assert.equal(h.rows.get('book-1|ce_places|Thanh Vân Sơn'),'Thanh Vân Sơn');
  assert.match(h.calls[0].body.messages[0].content,/dạng trong bản convert","dạng đã dùng/);
  const miss=host();miss.terms=[['character','Lâm động','Lâm Đông']];miss.respond=()=>'Lâm Động lên núi.';   // edited form not in output
  miss.run('translate.js','Lâm động lên núi.','vi','qaa','chapterContent');assert.ok(!miss.rows.has('book-1|ce_characters|Lâm động'));
});

test('memory sends the names this chapter uses most, not the first rows of the table',()=>{
  const h=host();h.respond=input=>input;
  for(let i=0;i<20;i++)h.rows.set('book-1|ce_characters|Phụ '+i,'Phụ '+i);
  h.rows.set('book-1|ce_characters|Chính Nhân','Chính Nhân');
  const text=Array.from({length:20},(_,i)=>'Phụ '+i+' đứng.').join(' ')+' Chính Nhân nói. Chính Nhân cười. Chính Nhân đi.';
  h.run('translate.js',text,'vi','qaa','chapterContent');
  const memory=h.calls[0].body.messages[0].content.split('BỘ NHỚ CỤC BỘ')[1].split('\n').filter(l=>l.includes('=>'));
  assert.equal(memory.length,16);assert.match(memory[0],/^Chính Nhân =>/);
});

test('output checks reject runaway, looping, Chinese and diacritic-less replies but accept a normal edit',()=>{
  const source=('Hắn bước vào đại điện, nhìn quanh một vòng rồi chậm rãi ngồi xuống ghế đá lạnh lẽo. ').repeat(12);
  const cases={long:source.repeat(4),loop:Array(6).fill('Hắn ngồi xuống ghế đá lạnh lẽo mà không nói gì.').join('\n'),
    han:'他走进大殿，环顾四周，然后慢慢地坐在冰冷的石椅上。'.repeat(20),plain:'He walked into the great hall, looked around and slowly sat down on the cold stone chair. '.repeat(12)};
  for(const [name,reply] of Object.entries(cases)) {
    const h=host();h.reply=reply;const r=h.run('translate.js',source,'vi','qaa','chapterContent');
    assert.equal(r.code,1,name);assert.ok(![...h.rows.keys()].some(k=>k.includes('|edited_chapters|')),name);
  }
  const ok=host();ok.reply=source.replace(/Hắn/g,'Y');assert.equal(ok.run('translate.js',source,'vi','qaa','chapterContent').code,0);
});

test('chapter titles in Hán Việt, number words and Chinese stay out of the AI call; prose openings do not',()=>{
  for(const title of ['Đệ nhất bách linh nhị chương: Gặp lại','Chương mười hai - Trở về','第12章 重逢','Phiên ngoại 3: Ngày cũ','Tập 5']) {
    const h=host();h.respond=input=>input;const r=h.run('translate.js',title+'\nNội dung chương.','vi','qaa','chapterContent');
    assert.equal(h.calls[0].body.messages[1].content,'Nội dung chương.',title);assert.equal(r.data,title+'\n\nNội dung chương.',title);
  }
  for(const line of ['Chương này kể về hắn.','Tập luyện suốt đêm, hắn mệt mỏi.']) {
    const h=host();h.respond=input=>input;h.run('translate.js',line+'\nTiếp.','vi','qaa','chapterContent');
    assert.equal(h.calls[0].body.messages[1].content,line+'\nTiếp.',line);
  }
});

test('few-shot examples go to small models only and toggling them keeps the cache',()=>{
  const groq=host({translate_model:'groq-free',groq_api_key:'g'});groq.respond=input=>input;
  groq.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.match(groq.calls[0].body.messages[0].content,/VÍ DỤ CÁCH SỬA/);
  groq.settings.few_shot='false';groq.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(groq.calls.length,1);
  groq.run('translate.js','Khác.','vi','qaa','chapterContent');assert.ok(!groq.calls[1].body.messages[0].content.includes('VÍ DỤ CÁCH SỬA'));
  const gem=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});gem.respond=input=>input;
  gem.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.ok(!gem.calls[0].body.messages[0].content.includes('VÍ DỤ CÁCH SỬA'));
});

test('temperature is configurable, validated, and only a non-default value changes the cache signature',()=>{
  const h=host();h.respond=input=>input;
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls[0].body.temperature,0.2);
  h.settings.temperature='0.2';h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,1);
  h.settings.temperature='0.6';h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,2);assert.equal(h.calls[1].body.temperature,0.6);
  for(const bad of ['3','-1','abc']){const b=host({temperature:bad});b.respond=input=>input;b.run('translate.js','X.','vi','qaa','chapterContent');assert.equal(b.calls[0].body.temperature,0.2,bad);}
});

test('connection check sends one tiny request, respects the paid lock and is offered as an action',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});h.reply='ok';
  const r=h.run('test-connection.js');assert.equal(r.code,0);assert.match(r.data,/Kết nối được Gemini Flash-Lite/);assert.equal(h.calls.length,1);
  assert.ok(h.calls[0].body.messages[1].content.length<20);
  const locked=host({allow_paid:'false'});const l=locked.run('test-connection.js');assert.equal(l.code,1);assert.equal(locked.calls.length,0);assert.match(l.data,/DeepSeek Flash/);
  const bad=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});bad.status=401;assert.match(bad.run('test-connection.js').data,/không hợp lệ/);
  assert.ok(h.run('action.js').data.test_connection);
});

test('shared helpers stay byte-identical with the Local extension',()=>{
  const read=p=>fs.readFileSync(p,'utf8');
  const cloud=read(path.join(root,'common.js')),local=read(path.join(root,'..','..','convert-editor-local','src','common.js'));
  function fn(s,name){const i=s.indexOf('function '+name+'(');assert.ok(i>=0,name);let j=s.indexOf('{',i),d=0,k=j;for(;k<s.length;k++){if(s[k]==='{')d++;else if(s[k]==='}'&&!--d)break;}return s.slice(i,k+1);}
  function v(s,name){const m=new RegExp('^var '+name+' = [\\s\\S]*?;\\n(?=\\n|\\S)','m').exec(s);assert.ok(m,name);return m[0];}
  for(const name of ['ceLoadMemory','ceHasTerm','ceCountTerm','ceMemoryContext','ceTermOk','ceRemember','ceExportMemory','ceImportMemory','ceConfig','ceBook',
    'ceStylePrompt','cePlainText','ceKey','ceCached','ceDefaultSystemPrompt','cePrompt','ceError','ceCheckOutput','ceFewShot','ceTemperature','ceSplitText',
    'ceAcquire','ceRowHash','ceCacheRow','ceCached','ceClearCache','ceChapterHeading','ceKeepHeading','ceNativeMenuSupported','ceRecordError','ceLastErrorSummary',
    'ceParsePlain','ceSendPrompt','ceSendTermsHint','ceTts','ceNormalizeNames','ceReplaceTerm','ceHeadingNumber','ceChapterContext','ceStoreTail','ceLoadAddress','ceAddressContext','ceRememberAddress',
    'ceLoadPeople','ceNameInText','cePeopleContext','ceRememberPerson','ceParseNameList','ceMemoryHas','ceImportNameList','ceBookExtras','ceTitleHeading','ceTocNames','ceApplyNames'])
    assert.equal(fn(local,name),fn(cloud,name),'diverged: '+name+' — apply the same change to both extensions');
  for(const name of ['CE_ADDRESS_TABLE','CE_ADDRESS_HINT','CE_PEOPLE_TABLE','CE_PEOPLE_HINT','CE_NAME_KINDS','CE_SAMPLE_MAX','CE_TERMS_MARK','CE_JSON_CONTRACT','CE_PLAIN_CONTRACT','CE_TAIL_SIZE','CE_MEMORY_TABLES','CE_STYLES','CE_STYLE_NAMES','CE_NUMBER_WORDS','CE_HEADING','CE_FEW_SHOT','CE_SMALL_MODEL_PROVIDERS'])
    assert.equal(v(local,name),v(cloud,name),'diverged: '+name);
});

test('new cache rows store no source or prompt copy',()=>{
  const h=host();h.respond=input=>input;const text='Chương dài. '.repeat(500).trim();
  h.run('translate.js',text,'vi','qaa','chapterContent');
  const key=[...h.rows.keys()].find(k=>k.includes('|edited_chapters|'));const row=JSON.parse(h.rows.get(key));
  assert.equal(row.v,2);assert.equal(row.source,undefined);assert.equal(row.signature,undefined);assert.equal(row.n,text.length);
  assert.ok(h.rows.get(key).length<text.length*1.2);
  // a 1.8-style row from a different prompt is not served; the fresh result replaces it in compact form
  h.rows.set(key,JSON.stringify({source:text,signature:'x',text:'cũ'}));h.run('translate.js',text,'vi','qaa','chapterContent');assert.equal(h.calls.length,2);
  assert.equal(JSON.parse(h.rows.get(key)).v,2);
});

test('legacy full rows with the matching signature are served without an API call',()=>{
  const h=host();h.respond=input=>input;h.run('translate.js','Một chương.','vi','qaa','chapterContent');
  const key=[...h.rows.keys()].find(k=>k.includes('|edited_chapters|'));
  let captured;
  // Recover the signature by making ceCacheRow visible: run a tiny script in the same context.
  fs.writeFileSync(path.join(root,'__sig.js'),"load('common.js');function execute(){return ceSettings().signature;}");
  try{captured=h.run('__sig.js');}finally{fs.unlinkSync(path.join(root,'__sig.js'));}
  h.rows.set(key,JSON.stringify({source:'Một chương.',signature:captured,text:'Bản cũ.'}));
  assert.equal(h.run('translate.js','Một chương.','vi','qaa','chapterContent').data,'Bản cũ.');assert.equal(h.calls.length,1);
  assert.equal(JSON.parse(h.rows.get(key)).v,2);
  assert.equal(h.run('translate.js','Một chương.','vi','qaa','chapterContent').data,'Bản cũ.');assert.equal(h.calls.length,1);
});

test('clear-cache removes only this book\'s saved edits and is offered as an action',()=>{
  const h=host();h.respond=input=>input;h.terms=[['character','Lâm Phàm']];
  h.run('translate.js','Lâm Phàm đi.','vi','qaa','chapterContent');h.book='book-2';h.run('translate.js','Khác.','vi','qaa','chapterContent');h.book='book-1';
  const r=h.run('clear-cache.js');assert.equal(r.code,0);assert.match(r.data,/Đã xóa 1/);
  h.run('translate.js','Lâm Phàm đi.','vi','qaa','chapterContent');assert.equal(h.calls.length,3);
  assert.ok(h.rows.has('book-1|ce_characters|Lâm Phàm'));
  h.book='book-2';h.run('translate.js','Khác.','vi','qaa','chapterContent');assert.equal(h.calls.length,3);
  const empty=host();assert.match(empty.run('clear-cache.js').data,/chưa có/);
  assert.ok(h.run('action.js').data.clear_cache);
});

test('DeepSeek cost is estimated from list prices with cache-hit tokens; reported cost still wins',()=>{
  const h=host();h.respond=input=>input;h.usage={prompt_tokens:1000000,prompt_cache_hit_tokens:400000,prompt_cache_miss_tokens:600000,completion_tokens:500000,total_tokens:1500000};
  h.run('translate.js','Một.','vi','qaa','chapterContent');
  const row=[...h.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v))[0];
  const peak=0.4*0.006+0.6*0.3+0.5*1.2;assert.ok([peak,peak/2].some(x=>Math.abs(row.estimate-x)<1e-9),String(row.estimate));
  assert.equal(row.model,'deepseek-flash');assert.equal(row.cost,null);
  assert.match(h.run('usage.js').data,/DeepSeek 1 lượt \(1 xong\), 1\.500\.000 token, ~\$0\.\d+\n/);
  const pro=host({translate_model:'deepseek-v4-pro'});pro.respond=input=>input;pro.usage={prompt_tokens:100,completion_tokens:100,total_tokens:200};
  pro.run('translate.js','Một.','vi','qaa','chapterContent');
  const prow=[...pro.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v))[0];
  assert.ok([(100*1.32+100*3.96)/1e6,(100*1.32+100*3.96)/2e6].some(x=>Math.abs(prow.estimate-x)<1e-12));
  const reported=host();reported.respond=input=>input;reported.usage={prompt_tokens:1,completion_tokens:1,total_tokens:2,cost:0.5};
  reported.run('translate.js','Một.','vi','qaa','chapterContent');
  const rrow=[...reported.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v))[0];assert.equal(rrow.estimate,null);
  const free=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});free.respond=input=>input;free.usage={prompt_tokens:5,completion_tokens:5,total_tokens:10};
  free.run('translate.js','Một.','vi','qaa','chapterContent');
  assert.equal([...free.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v))[0].estimate,null);
});


// ---- 1.10.0 upgrades ----
const run=(h,text)=>h.run('translate.js',text,'vi','qaa','chapterContent');
const cacheRows=h=>[...h.rows.entries()].filter(([k])=>k.includes('|edited_chapters|')).map(([,v])=>JSON.parse(v));

test('listening mode cleans text for TTS on display only and can be turned off',()=>{
  const h=host({tts_friendly:'true'});h.respond=()=>'Hắn hét！！！ Tăng 50% sức mạnh, đi 3~5 km...... Thật sao???\n=====\nĐạt tầng IX 😀 & cấp V.';
  const shown=run(h,'Nội dung gốc.').data;
  assert.equal(shown,'Hắn hét! Tăng 50 phần trăm sức mạnh, đi 3 đến 5 ki-lô-mét… Thật sao?\n\nĐạt tầng 9 và cấp 5.');
  assert.match(cacheRows(h)[0].text,/！！！/);   // cache keeps the AI text
  h.settings.tts_friendly='false';assert.match(run(h,'Nội dung gốc.').data,/！！！/);assert.equal(h.calls.length,1);
});

test('reasoning effort is lowered for thinking models only and dropped when a model rejects it',()=>{
  const g=host({translate_model:'gemini-flash',gemini_api_key:'g',allow_paid:'false'});run(g,'Nội dung.');assert.equal(g.calls[0].body.reasoning_effort,'low');
  const lite=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});run(lite,'Nội dung.');assert.equal(lite.calls[0].body.reasoning_effort,undefined);
  const groq=host({translate_model:'groq-free',groq_api_key:'q'});run(groq,'Nội dung.');assert.equal(groq.calls[0].body.reasoning_effort,'low');
  const qwen=host({translate_model:'groq-free',groq_api_key:'q',groq_model:'qwen/qwen3-32b'});run(qwen,'Nội dung.');assert.equal(qwen.calls[0].body.reasoning_effort,'none');
  const ds=host();run(ds,'Nội dung.');assert.equal(ds.calls[0].body.reasoning_effort,undefined);
  const off=host({translate_model:'gemini-flash',gemini_api_key:'g',reasoning_effort:'off'});run(off,'Nội dung.');assert.equal(off.calls[0].body.reasoning_effort,undefined);
  const rej=host({translate_model:'gemini-flash',gemini_api_key:'g',fallback_deepseek:'false'});rej.errorBody='{"error":{"message":"Unknown field reasoning_effort"}}';
  rej.statusFor=(url,n)=>n===1?400:200;
  assert.equal(run(rej,'Nội dung.').code,0);assert.equal(rej.calls.length,2);assert.equal(rej.calls[1].body.reasoning_effort,undefined);
});

test('plain output: no JSON mode, plain contract sent, terms block parsed, cache shared with JSON mode',()=>{
  const h=host();h.rawContent='Lâm Động lên núi.\n@@TERMS@@\n[["character","Lâm động","Lâm Động"]]';
  assert.equal(run(h,'Lâm động lên núi.').data,'Lâm Động lên núi.');
  assert.equal(h.calls[0].body.response_format,undefined);
  const prompt=h.calls[0].body.messages[0].content;assert.ok(!prompt.includes('Trả JSON duy nhất'));assert.match(prompt,/@@TERMS@@/);
  assert.equal(h.rows.get('book-1|ce_characters|Lâm động'),'Lâm Động');
  h.settings.plain_output='false';assert.equal(run(h,'Lâm động lên núi.').data,'Lâm Động lên núi.');assert.equal(h.calls.length,1);
  const fenced=host();fenced.rawContent='```\nBản sửa.\n```';assert.equal(run(fenced,'Bản gốc.').data,'Bản sửa.');
});

test('per-chapter memory comes after the fixed instructions so the prompt prefix stays cacheable',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm Phàm','Lâm Phàm');run(h,'Lâm Phàm đến.');
  const prompt=h.calls[0].body.messages[0].content;
  assert.ok(prompt.indexOf('@@TERMS@@')<prompt.indexOf('BỘ NHỚ CỤC BỘ'));
});

test('previous chapter tail is sent only to the next numbered chapter',()=>{
  const h=host();h.respond=input=>input;
  run(h,'Chương 1: Mở đầu\nĐoạn cuối chương một rất đặc biệt.');
  run(h,'Chương 2: Tiếp\nNội dung hai.');assert.match(h.calls[1].body.messages[0].content,/NGỮ CẢNH NGAY TRƯỚC[\s\S]*Đoạn cuối chương một rất đặc biệt/);
  run(h,'Chương 5: Nhảy\nNội dung năm.');assert.ok(!h.calls[2].body.messages[0].content.includes('NGỮ CẢNH NGAY TRƯỚC'));
  h.settings.chapter_context='false';run(h,'Chương 3: Ba\nNội dung ba.');assert.ok(!h.calls[3].body.messages[0].content.includes('NGỮ CẢNH NGAY TRƯỚC'));
});

test('remembered names left in convert form are normalized, but never doubled up',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm động','Lâm Động');h.rows.set('book-1|ce_characters|Vân','Vân Nhi');
  h.respond=()=>'Lâm động gặp Vân. Lâm độngx không đổi.';
  assert.equal(run(h,'Lâm động gặp Vân.').data,'Lâm Động gặp Vân. Lâm độngx không đổi.');
  const off=host({normalize_names:'false'});off.rows.set('book-1|ce_characters|Lâm động','Lâm Động');off.respond=()=>'Lâm động đi.';
  assert.equal(run(off,'Lâm động đi.').data,'Lâm động đi.');
});

test('remote catalog remaps fixed model ids, is validated and fetched at most once a day',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g'});
  h.catalog={version:1,models:{'gemini-flash-lite':'gemini-new-lite','groq-free':'evil','deepseek-flash':'bad id!'},deepseek_peak_utc:[[0,24]]};
  run(h,'Nội dung.');assert.equal(h.calls[0].body.model,'gemini-new-lite');
  run(h,'Nội dung khác.');assert.equal(h.gets,1);
  const stored=JSON.parse(h.rows.get('|ce_runtime|catalog'));assert.equal(stored.data.models['groq-free'],undefined);assert.equal(stored.data.models['deepseek-flash'],undefined);
  const off=host({remote_catalog:'false'});run(off,'Nội dung.');assert.equal(off.gets,undefined);
  const down=host();run(down,'Nội dung.');assert.equal(down.gets,1);assert.equal(down.calls[0].body.model,'deepseek-flash');
});

test('off-peak option blocks DeepSeek batch preparation during peak hours only',()=>{
  const weekend=[0,6].includes(new Date().getUTCDay());
  const h=host({prepare_count:'3',offpeak_batch:'true'});h.catalog={version:1,deepseek_peak_utc:[[0,24]]};
  const result=h.run('prepare-next.js');
  if(weekend){assert.equal(result.code,0);}else{assert.equal(result.code,1);assert.match(result.data,/cao điểm/);assert.equal(h.calls.length,0);}
  assert.match(h.run('usage.js').data,/Giờ cao điểm DeepSeek/);
});

test('short chapters are batched into one call and fall back to single edits when markers break',()=>{
  const h=host({prepare_count:'3'});h.respond=input=>input;
  assert.equal(h.run('prepare-next.js').code,0);assert.equal(h.calls.length,1);
  assert.match(h.calls[0].body.messages[1].content,/@@CHUONG 1@@\nĐoạn hai\.\n\n@@CHUONG 2@@\nĐoạn ba\./);
  assert.equal(cacheRows(h).length,2);
  run(h,'Đoạn hai.');run(h,'Đoạn ba.');assert.equal(h.calls.length,1);   // reader hits the batch cache
  const broken=host({prepare_count:'3'});broken.respond=input=>input.replace(/@@CHUONG \d+@@\n/g,'');
  assert.equal(broken.run('prepare-next.js').code,0);assert.equal(broken.calls.length,3);assert.equal(cacheRows(broken).length,2);
});

test('review pass re-reads only suspicious drafts and keeps the closer result',()=>{
  const source='Câu văn gốc khá dài. '.repeat(60);
  const h=host({review_pass:'true'});let n=0;h.respond=input=>++n===1?source.slice(0,500):input.split('BẢN NHÁP:')[0].replace('NGUỒN:\n','').trim();
  const out=run(h,source).data;assert.equal(h.calls.length,2);assert.match(h.calls[1].body.messages[1].content,/^NGUỒN:/);assert.ok(out.length>1000);
  const normal=host({review_pass:'true'});normal.respond=input=>input;run(normal,source);assert.equal(normal.calls.length,1);
  const off=host();let m=0;off.respond=()=>++m===1?source.slice(0,500):'x';run(off,source);assert.equal(off.calls.length,1);
});


test('usage report: one line per day, old DeepSeek rows priced as an upper bound, totals and per-call cost',()=>{
  const h=host();
  h.rows.set('|ce_usage|a',JSON.stringify({day:'2026-11-29',provider:'deepseek',model:'deepseek-flash',book:'book-1',input:1000000,output:1000000,tokens:2000000,cost:null}));
  h.rows.set('|ce_usage|b',JSON.stringify({day:'2026-11-29',provider:'gemini',book:'book-1',failed:true,tokens:null}));
  h.rows.set('|ce_usage|c',JSON.stringify({day:'2026-12-01',provider:'gemini',book:'other',input:5,output:5,tokens:10,cost:null}));
  const lines=h.run('usage.js').data.split('\n');
  const d1=lines.find(l=>l.startsWith('01/12:')),d29=lines.find(l=>l.startsWith('29/11:'));
  assert.ok(lines.indexOf(d1)<lines.indexOf(d29));
  assert.equal(d29,'29/11: DeepSeek 1 lượt (1 xong), 2.000.000 token, ~$1.50 (≤) · Gemini 1 lượt (0 xong, 1 lỗi), 0 token');
  assert.match(lines.find(l=>l.startsWith('Tổng:')),/3 lượt, 2 xong, 1 lỗi, 2\.000\.010 token, DeepSeek ~\$1\.50 \(≤\)/);
  assert.match(lines.find(l=>l.startsWith('Truyện này:')),/2 lượt, 1 xong, 1 lỗi/);
  assert.equal(h.calls.length,0);
});

// ---- 1.11.0: error reasons, free chain, monthly budget, address memory ----
test('usage records why calls failed and lists reasons; rejected replies are not counted as done',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g',fallback_deepseek:'false',free_chain:'false'});
  h.errorBody='{"error":{"details":[{"quotaId":"GenerateRequestsPerDayPerProject"}]}}';h.status=429;run(h,'Một.');
  h.errorBody='{}';h.status=401;run(h,'Hai.');
  h.errorBody=undefined;h.status=200;h.bad=false;h.payload=()=>({});run(h,'Ba.');
  const rows=[...h.rows.entries()].filter(([k])=>k.includes('|ce_usage|')).map(([,v])=>JSON.parse(v));
  assert.deepEqual(rows.map(r=>r.reason),['quota_day','auth','bad']);
  const report=h.run('usage.js').data;
  assert.match(report,/Lý do lỗi 7 ngày: .*Gemini: hết hạn mức ngày \(429\) 1/);assert.match(report,/sai key\/không có quyền/);assert.match(report,/1 bị loại/);
  assert.match(report,/Tổng: 3 lượt, 0 xong, 2 lỗi, 1 bị loại/);
});

test('free chain tries other configured free sources before paid DeepSeek',()=>{
  const h=host({translate_model:'gemini-flash-lite',gemini_api_key:'g',groq_api_key:'q',cloudflare_api_key:'c'});   // no Cloudflare account id
  h.errorBody='{"error":"PerDay quota"}';h.statusFor=url=>url.includes('generativelanguage')?429:200;
  assert.equal(run(h,'Nội dung.').code,0);
  assert.deepEqual(h.calls.map(c=>c.url.includes('groq')?'groq':c.url.includes('generativelanguage')?'gemini':'other'),['gemini','groq']);
  const off=host({translate_model:'gemini-flash-lite',gemini_api_key:'g',groq_api_key:'q',free_chain:'false'});
  off.errorBody='{"error":"PerDay quota"}';off.statusFor=url=>url.includes('generativelanguage')?429:200;run(off,'Nội dung.');
  assert.ok(off.calls.some(c=>c.url.includes('deepseek')));assert.ok(!off.calls.some(c=>c.url.includes('groq')));
  const auth=host({translate_model:'gemini-flash-lite',gemini_api_key:'g',groq_api_key:'q'});auth.errorBody='{}';auth.statusFor=url=>url.includes('generativelanguage')?401:200;
  assert.equal(run(auth,'Nội dung.').code,1);assert.equal(auth.calls.length,1);   // bad key is surfaced, not chained
});

test('monthly DeepSeek budget stops calls once this month reaches it and shows in the report',()=>{
  const h=host({monthly_budget_usd:'1'});const month=new Date().toISOString().slice(0,7);
  const d=new Date(),day=d.getFullYear()+'-'+('0'+(d.getMonth()+1)).slice(-2)+'-'+('0'+d.getDate()).slice(-2);
  h.rows.set('|ce_usage|old',JSON.stringify({day:day,provider:'deepseek',model:'deepseek-flash',book:'x',input:1,output:1,tokens:2,cost:null,estimate:1.2}));
  const r=run(h,'Nội dung.');assert.equal(r.code,1);assert.match(r.data,/ngân sách DeepSeek/);assert.equal(h.calls.length,0);
  assert.match(h.run('usage.js').data,/Ngân sách DeepSeek tháng này: ~\$1\.20 \/ \$1\.00/);
  const ok=host({monthly_budget_usd:'5'});ok.rows.set('|ce_usage|old',JSON.stringify({day:day,provider:'deepseek',book:'x',tokens:2,input:1,output:1,estimate:1.2}));
  assert.equal(run(ok,'Nội dung.').code,0);
  const gem=host({monthly_budget_usd:'1',translate_model:'gemini-flash-lite',gemini_api_key:'g'});gem.rows.set('|ce_usage|old',JSON.stringify({day:day,provider:'deepseek',book:'x',tokens:2,input:1,output:1,estimate:1.2}));
  assert.equal(run(gem,'Nội dung.').code,0);   // free sources are not limited by the DeepSeek budget
  assert.ok(month);
});

test('address memory is learned from the reply and sent only when both characters appear',()=>{
  const h=host();h.rawContent='Lâm Động nói với Tiêu Viêm.\n@@TERMS@@\n[["address","Lâm Động","Tiêu Viêm","ta – ngươi"],["address","Lâm Động","Lâm Động","x"],["address","A","B","quá: dài"]]';
  run(h,'Lâm động nói với Tiêu Viêm.');assert.equal(h.rows.get('book-1|ce_address|Lâm Động|Tiêu Viêm'),'ta – ngươi');
  assert.equal([...h.rows.keys()].filter(k=>k.includes('|ce_address|')).length,1);
  assert.match(h.calls[0].body.messages[0].content,/"address"/);
  h.rawContent=undefined;h.respond=input=>input;
  run(h,'Lâm Động gặp Tiêu Viêm lần nữa.');assert.match(h.calls[1].body.messages[0].content,/XƯNG HÔ ĐÃ DÙNG[\s\S]*Lâm Động nói với Tiêu Viêm: ta – ngươi/);
  run(h,'Lâm Động đi một mình.');assert.ok(!h.calls[2].body.messages[0].content.includes('XƯNG HÔ ĐÃ DÙNG'));
});

test('listening mode is off by default: the edited text is shown exactly as the AI wrote it',()=>{
  const h=host();h.respond=()=>'Tăng 50% sức mạnh, tầng IX！！！';
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').data,'Tăng 50% sức mạnh, tầng IX！！！');
});

// ---- 1.12.0: name list import, gender/role memory, style sample, chapter titles, TOC names ----
test('name list import overwrites learned names, fills gaps from vBook Names and reports bad lines',()=>{
  const h=host({'name_list_book-1':'lâm động=Lâm Động; thanh vân tông => Thanh Vân Tông = place\n# ghi chú\ndòng sai\nTiêu viêm=Tiêu Viêm=xyz'});
  h.rows.set('book-1|ce_characters|lâm động','Lâm Đông');h.rows.set('book-1|ce_characters|Mục trần','Mục Trần');
  h.names={'Mục trần':'Mục Thần','Ngô hạo':'Ngô Hạo','萧炎':'Tiêu Viêm'};
  assert.ok(h.run('action.js').data.import_names);
  const r=h.run('import-names.js');assert.equal(r.code,0);
  assert.match(r.data,/thêm 1 tên, sửa 1 tên đã có, lấy 1 tên từ từ điển Names của vBook, bỏ qua 2 dòng sai dạng/);
  assert.equal(h.rows.get('book-1|ce_characters|lâm động'),'Lâm Động');assert.equal(h.rows.get('book-1|ce_places|thanh vân tông'),'Thanh Vân Tông');
  assert.equal(h.rows.get('book-1|ce_characters|Mục trần'),'Mục Trần');assert.equal(h.rows.get('book-1|ce_characters|Ngô hạo'),'Ngô Hạo');
  assert.equal(h.rows.get('book-1|ce_characters|萧炎'),undefined);assert.equal(h.calls.length,0);
  assert.match(h.run('import-names.js').data,/2 tên đã đúng sẵn/);
  const empty=host();assert.equal(empty.run('import-names.js').code,1);
  assert.ok(h.run('config.js').data['name_list_book-1']);
});

test('gender/role memory is learned once and sent only for characters in the chapter',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm thanh','Lâm Thanh');
  h.rawContent='Lâm Thanh mỉm cười.\n@@TERMS@@\n[["person","Lâm Thanh","Nữ","sư tỷ của Tiêu Viêm"],["person","Lâm Thanh","nam",""],["person","Ai Đó","nam",""],["person","Mộ Dung","không rõ",""]]';
  run(h,'Lâm thanh mỉm cười.');assert.equal(h.rows.get('book-1|ce_people|Lâm Thanh'),'nữ, sư tỷ của Tiêu Viêm');
  assert.equal([...h.rows.keys()].filter(k=>k.includes('|ce_people|')).length,1);
  assert.match(h.calls[0].body.messages[0].content,/"person"/);
  h.rawContent=undefined;h.respond=input=>input;
  run(h,'Lâm thanh rút kiếm.');assert.match(h.calls[1].body.messages[0].content,/NHÂN VẬT ĐÃ BIẾT[\s\S]*Lâm Thanh: nữ, sư tỷ của Tiêu Viêm/);
  run(h,'Tiêu Viêm đi một mình.');assert.ok(!h.calls[2].body.messages[0].content.includes('NHÂN VẬT ĐÃ BIẾT'));
  assert.ok(h.run('config.js').data.ce_people===undefined);assert.ok(host({ce_advanced:'true'}).run('config.js').data.ce_people);
});

test('style sample goes into the prompt only when set, before the output contract, and keys its own cache',()=>{
  const h=host();h.respond=input=>input;run(h,'Một chương.');assert.ok(!h.calls[0].body.messages[0].content.includes('VĂN MẪU'));
  h.settings['style_sample_book-1']='Gió lạnh lùa qua khe cửa. '+'x'.repeat(3000);
  run(h,'Một chương.');assert.equal(h.calls.length,2);const sys=h.calls[1].body.messages[0].content;
  assert.match(sys,/VĂN MẪU CỦA TRUYỆN[\s\S]*Gió lạnh lùa qua khe cửa\./);assert.ok(!sys.includes('x'.repeat(1600)));
  assert.ok(sys.indexOf('VĂN MẪU')<sys.indexOf('Chỉ trả toàn văn')||sys.indexOf('VĂN MẪU')<sys.indexOf('Trả JSON'));
  delete h.settings['style_sample_book-1'];run(h,'Một chương.');assert.equal(h.calls.length,2);
});

test('edit_titles sends the title and keeps the AI title only when the chapter number matches',()=>{
  const src='Chương 12: Lâm động xuất quan\nNội dung.';
  const off=host();off.respond=input=>input;run(off,src);assert.equal(off.calls[0].body.messages[1].content,'Nội dung.');
  const h=host({edit_titles:'true'});h.respond=()=>'Chương 12: Lâm Động xuất quan\n\nNội dung đã sửa.';
  assert.equal(run(h,src).data,'Chương 12: Lâm Động xuất quan\n\nNội dung đã sửa.');assert.equal(h.calls[0].body.messages[1].content,src);
  assert.match(h.calls[0].body.messages[0].content,/biên tập cả tiêu đề/);
  assert.equal(run(h,src).data,'Chương 12: Lâm Động xuất quan\n\nNội dung đã sửa.');assert.equal(h.calls.length,1);
  const bad=host({edit_titles:'true'});bad.respond=()=>'Chương 13: Sai số\n\nNội dung đã sửa.';
  assert.equal(run(bad,src).data,'Chương 12: Lâm động xuất quan\n\nNội dung đã sửa.');
  const none=host({edit_titles:'true'});none.respond=()=>'Nội dung đã sửa.';
  assert.equal(run(none,src).data,'Chương 12: Lâm động xuất quan\n\nNội dung đã sửa.');
});

test('table of contents gets remembered names without an AI call',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm động','Lâm Động');h.rows.set('book-1|ce_terms|đấu khí','Đấu Khí');
  assert.equal(h.run('translate.js','Chương 1: Lâm động xuất quan, luyện đấu khí','vi','qaa','tableOfContent').data,'Chương 1: Lâm Động xuất quan, luyện đấu khí');
  assert.equal(h.calls.length,0);
  h.settings.toc_names='false';assert.equal(h.run('translate.js','Chương 1: Lâm động','vi','qaa','tableOfContent').data,'Chương 1: Lâm động');
});
