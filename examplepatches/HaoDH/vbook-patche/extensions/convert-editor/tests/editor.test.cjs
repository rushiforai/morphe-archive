const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');
const root=path.join(__dirname,'..','src');
test('prepare-next starts after native reading position, excludes sections and stops at book end',()=>{
 const h=host({prepare_count:'3'});h.respond=input=>input;
 const actions=h.run('action.js').data;assert.ok(actions.prepare_next);assert.match(actions.prepare_next.description,/2 chương/);assert.equal(h.calls.length,0);
 h.position=0;assert.equal(h.run('prepare-next.js').code,0);assert.equal(h.calls.length,2);
 h.position=4;assert.match(h.run('prepare-next.js').data,/cuối truyện/);assert.equal(h.calls.length,2);
 h.position=99;assert.equal(h.run('prepare-next.js').code,1);assert.equal(h.calls.length,2);
 assert.deepEqual(h.calls.map(x=>x.body.messages[1].content),['Đoạn hai.','Đoạn ba.']);
 h.position=0;assert.equal(h.run('prepare-next.js').code,0);assert.equal(h.calls.length,2);
});
test('prepare-next validates count, reports missing local chapters and stops on request budget',()=>{
 for(const count of ['0','-1','11','3.5','NaN']) {const h=host({prepare_count:count});assert.equal(h.run('prepare-next.js').code,1);assert.equal(h.calls.length,0);}
 const missing=host({prepare_count:'2'});delete missing.chapters[2];assert.equal(missing.run('prepare-next.js').code,1);assert.equal(missing.calls.length,1);
 const limited=host({prepare_count:'3',daily_request_limit:'1'});assert.equal(limited.run('prepare-next.js').code,1);assert.equal(limited.calls.length,1);
 assert.match(limited.run('prepare-next.js').data,/Dừng sau 1/);assert.equal(limited.calls.length,1);
});
test('usage pagination counts older rows and malformed numeric usage remains unknown',()=>{
 const h=host({daily_request_limit:'501'});
 const day=new Date(),d=day.getFullYear()+'-'+('0'+(day.getMonth()+1)).slice(-2)+'-'+('0'+day.getDate()).slice(-2);
 for(let i=0;i<501;i++)h.rows.set('|ce_usage|'+i,JSON.stringify({day:d,provider:'deepseek',book:'book-1',tokens:1,input:1,output:0,cost:null}));
 h.rows.set('|ce_usage|bad',JSON.stringify({day:d,provider:'deepseek',book:'book-1'}));
 assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(h.calls.length,0);
 const stats=h.run('usage.js').data;assert.match(stats,/502 lượt/);assert.match(stats,/1 lượt thiếu token/);assert.ok(!stats.includes('NaN'));
});
test('OpenRouter free router is permitted with paid generation locked',()=>{
 const h=host({translate_model:'openrouter-free',openrouter_model:'openrouter/free',openrouter_api_key:'or-test',allow_paid:'false'});
 assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);
});
function host(settings={}) {
  const state={settings:{api_key:'test-key',translate_model:'deepseek-flash',allow_paid:'true',fallback_deepseek:'true',...settings},rows:new Map(),calls:[],logs:[],book:'book-1',status:200,finish:'stop',bad:false,terms:[],
    toc:[{id:'a',position:0},{id:'s_section_1',position:1},{id:'b',position:2},{id:'c',position:4}],
    chapters:{0:'Đoạn một.',2:'Đoạn hai.',4:'Đoạn ba.'}};
  const context=vm.createContext({JSON,Math,Date,String,Number,Array,Object,RegExp,parseInt,isNaN, __:args=>state.bridge?state.bridge(args):null,
    Response:{success:data=>({code:0,data}),error:data=>({code:1,data})},
    localConfig:{getItem:k=>state.settings[k]??null},
    localBook:{getInfo:()=>({id:state.book,lastReadChapterIndex:state.position??0}),getTableOfContent:()=>state.toc,
      getChapterContent:p=>state.chapters[p]===undefined?null:{content:{raw:state.chapters[p]}}},
    localDatabase:{get:(b,t,k)=>state.rows.get(b+'|'+t+'|'+k)??null,
      count:(b,t)=>[...state.rows.keys()].filter(key=>key.startsWith(b+'|'+t+'|')).length,
      list:(b,t,offset=0,limit=100000)=>[...state.rows.entries()].filter(([key])=>key.startsWith(b+'|'+t+'|')).slice(offset,offset+limit).map(([key,value])=>({key:key.slice((b+'|'+t+'|').length),value})),
      upsert:(b,t,k,v)=>{state.rows.set(b+'|'+t+'|'+k,v);return true;}},
    console:{log:s=>state.logs.push(s)},
    fetch:(url,options)=>{
      const body=JSON.parse(options.body);state.calls.push({url,options,body});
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
  const key=[...h.rows.keys()].find(k=>k.includes('|edited_chapters|'));const row=JSON.parse(h.rows.get(key));row.source='Sai chương';h.rows.set(key,JSON.stringify(row));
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
    const h=host();if(mode==='json')h.bad=true;else h.finish='length';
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
  const h=host();h.respond=input=>input;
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
  const h=host({translate_model:'custom',custom_api_key:'c',custom_base_url:'http://127.0.0.1:8080',custom_model:'local',api_key:''});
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
  const h=host({translate_model:'lan-local',lan_base_url:'http://127.0.0.1:8080',lan_model:'q',lan_json_mode:'true',request_timeout:'900',api_key:''});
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
 const missing=host({daily_token_limit:'100'});missing.run('translate.js','One.','vi','qaa','chapterContent');assert.equal(missing.run('translate.js','Two.','vi','qaa','chapterContent').code,1);assert.equal(missing.calls.length,1);assert.match(missing.run('usage.js').data,/1 lượt thiếu token/);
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
