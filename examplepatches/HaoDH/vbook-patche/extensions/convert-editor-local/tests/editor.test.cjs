const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const vm=require('node:vm');
const root=path.join(__dirname,'..','src');
// Local build default: a reachable local server so most tests run without extra setup.
function host(settings={}) {
  const state={settings:{local_base_url:'http://192.168.1.10:1234/v1',local_model:'qwen',...settings},rows:new Map(),calls:[],logs:[],book:'book-1',status:200,finish:'stop',bad:false,terms:[],
    toc:[{id:'a',position:0},{id:'s_section_1',position:1},{id:'b',position:2},{id:'c',position:4}],
    chapters:{0:'Đoạn một.',2:'Đoạn hai.',4:'Đoạn ba.'}};
  const context=vm.createContext({JSON,Math,Date,String,Number,Array,Object,RegExp,parseInt,isNaN, __:args=>state.bridge?state.bridge(args):null,
    Response:{success:data=>({code:0,data}),error:data=>({code:1,data})},
    localConfig:{getItem:k=>state.settings[k]??null},
    localBook:{getInfo:()=>({id:state.book,lastReadChapterIndex:0}),getTableOfContent:()=>state.toc,
      getChapterContent:p=>state.chapters[p]===undefined?null:{content:{raw:state.chapters[p]}},getNames:()=>state.names||{}},
    localDatabase:{get:(b,t,k)=>state.rows.get(b+'|'+t+'|'+k)??null,
      count:(b,t)=>[...state.rows.keys()].filter(key=>key.startsWith(b+'|'+t+'|')).length,
      list:(b,t)=>[...state.rows.entries()].filter(([key])=>key.startsWith(b+'|'+t+'|')).map(([key,value])=>({key:key.slice((b+'|'+t+'|').length),value})),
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
      const fullBody=state.fullBody!==undefined?state.fullBody:(status!==200?'{}':JSON.stringify({choices:[{finish_reason:finish,message:{content:content}}]}));
      return {ok:status===200,status:status,text:()=>fullBody};
    }});
  state.run=(name,...args)=>{
    const entry=fs.readFileSync(path.join(root,name),'utf8');
    const compiled=entry.replace(/load\(['"](.*?\.js)['"]\);?/g,(_,file)=>fs.readFileSync(path.join(root,file),'utf8'));
    vm.runInContext(compiled,context,{filename:name});
    return context.execute(...args);
  };
  return state;
}

test('edits the whole chapter via the local endpoint with JSON mode off by default',()=>{
  const h=host();h.rawContent='Đoạn đã biên tập.';  // plain text, no JSON envelope
  const result=h.run('translate.js','Nội dung gốc.','vi','qaa','chapterContent');
  assert.equal(result.data,'Đoạn đã biên tập.');
  assert.equal(h.calls.length,1);
  assert.equal(h.calls[0].url,'http://192.168.1.10:1234/v1/chat/completions');
  assert.equal(h.calls[0].body.response_format,undefined);
  assert.equal(h.calls[0].options.headers.Authorization,'Bearer local');  // placeholder key
  assert.equal(h.calls[0].options.timeout,600000);
});


test('no cloud fallback: a local server error fails the edit without a second call',()=>{
  const h=host();h.status=500;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);
  assert.equal(h.calls.length,3);  // 3 retries on the same local server, then give up
  assert.ok(h.calls.every(c=>/192\.168\.1\.10/.test(c.url)));
  assert.equal([...h.rows.keys()].filter(k=>k.includes("|edited_chapters|")).length,0);
});

test('a bare IP:port endpoint gets /v1 added automatically',()=>{
  const h=host({local_base_url:'http://192.168.1.10:1234'});h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.equal(h.calls[0].url,'http://192.168.1.10:1234/v1/chat/completions');
});

test('an explicit /v1 endpoint is kept, not doubled',()=>{
  const h=host({local_base_url:'http://192.168.1.10:1234/v1'});h.respond=input=>input;
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  assert.equal(h.calls[0].url,'http://192.168.1.10:1234/v1/chat/completions');
});

test('a 200 error body (wrong endpoint) surfaces the server message, no save',()=>{
  const h=host();h.fullBody=JSON.stringify({error:'Unexpected endpoint or method.'});
  const r=h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  assert.equal(r.code,1);
  assert.match(String(r.data),/Unexpected endpoint/);
  assert.equal([...h.rows.keys()].filter(k=>k.includes("|edited_chapters|")).length,0);
});

test('a 200 body with no choices surfaces the raw response',()=>{
  const h=host();h.fullBody='<html>not an API</html>';
  const r=h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  assert.equal(r.code,1);
  assert.match(String(r.data),/\/v1/);  // hint to check the /v1 path
});

test('missing endpoint fails before any network call',()=>{
  const h=host({local_base_url:''});
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,1);
  assert.equal(h.calls.length,0);
});

test('a truncated chapter is split in half on the same local server',()=>{
  const h=host();const text='Đoạn một dài hơn.\n\nĐoạn hai dài hơn.';
  h.finishFor=input=>input.length>text.length*0.7?'length':'stop';
  h.respond=input=>input;
  const result=h.run('translate.js',text,'vi','qaa','chapterContent');
  assert.equal(result.code,0);assert.equal(result.data,text);
  assert.equal(h.calls.length,3);
  assert.ok(h.calls.every(c=>/192\.168\.1\.10/.test(c.url)));
});

test('request_timeout overrides the default and JSON mode can be turned on',()=>{
  const h=host({local_json_mode:'true',request_timeout:'900',plain_output:'false'});h.respond=input=>input;
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').code,0);
  assert.deepEqual(h.calls[0].body.response_format,{type:'json_object'});
  assert.equal(h.calls[0].options.timeout,900000);
});

test('names are learned and only relevant memory is sent later',()=>{
  const h=host();h.terms=[['character','Lâm Phàm']];
  h.run('translate.js','Lâm Phàm đến.','vi','qaa','chapterContent');
  assert.equal(h.rows.get('book-1|ce_characters|Lâm Phàm'),'Lâm Phàm');
  h.terms=[];h.run('translate.js','Lâm Phàm quay lại.','vi','qaa','chapterContent');
  assert.match(h.calls[1].body.messages[0].content,/Lâm Phàm/);
});

test('config exposes only local fields (no DeepSeek/cloud keys)',()=>{
  const cfg=host().run('config.js').data;
  assert.equal(cfg.local_base_url.mode,'input');
  assert.equal(cfg.local_json_mode.mode,'toggle');
  assert.equal(cfg.request_timeout.format,'number');
  for(const gone of ['api_key','fallback_deepseek','gemini_api_key','cloudflare_api_key','custom_base_url','lan_base_url','batch_model'])
    assert.equal(cfg[gone],undefined,gone);
});

test('model picker offers a single local source',()=>{
  const ids=host().run('model.js').data.map(m=>m.id);
  assert.equal(ids.length,1);assert.equal(ids[0],'local');
});

test('genre style presets are still offered',()=>{
  const ids=host().run('style.js').data.map(s=>s.id);
  for(const id of ['natural','wuxia','ngontinh','cungdau','huyenhuyen','khoahuyen','trinhtham','modern'])
    assert.ok(ids.includes(id),id);
});

test('memory export/import works between stories',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm Phàm','Lâm Phàm');
  assert.equal(h.run('export-memory.js').code,0);
  assert.equal(h.rows.get('|ce_shared_memory|character|Lâm Phàm'),'Lâm Phàm');
  h.book='book-2';assert.equal(h.run('import-memory.js').code,0);
  assert.equal(h.rows.get('book-2|ce_characters|Lâm Phàm'),'Lâm Phàm');
});

test('Vietnamese editing target still passes the base-language gate',()=>{
  const h=host();const languages=h.run('language.js').data;
  assert.equal(languages.find(x=>x.type==='from').id,'vi');
  assert.equal(languages.find(x=>x.type==='to').id,'qaa');
  assert.equal(h.run('check-language.js').code,1);  // target not set yet
  h.settings.translate_to_language='qaa';assert.equal(h.run('check-language.js').code,0);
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
test('a failing lock bridge falls back to editing without the lock, and provider failures release the lease',()=>{
 const h=host();h.bridge=([cmd])=>{if(cmd==='HaoDH_AI_capabilities')return true;throw Error('lock failed');};assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);
 const p=host({fallback_deepseek:'false'});let released=0;p.status=400;p.bridge=([cmd])=>cmd==='HaoDH_AI_capabilities'?true:cmd==='HaoDH_AI_lock'?token:(released++,true);assert.equal(p.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(released,1);
});

test('old native capability null and unknown command preserve compatibility',()=>{
 for(const bridge of [()=>null,()=>{throw Error('Unknown function');}]){const h=host();h.bridge=bridge;assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);}
});
test('local cache write failure releases native lease without any cloud fallback',()=>{
 const h=host();let released=0;h.bridge=([cmd])=>cmd==='HaoDH_AI_capabilities'?true:cmd==='HaoDH_AI_lock'?token:(released++,true);h.rows.set=()=>{throw Error('disk full');};assert.equal(h.run('translate.js','Test.','vi','qaa','chapterContent').code,1);assert.equal(released,1);assert.ok(h.calls.every(c=>c.url.startsWith('http://192.168.1.10:1234/')));
});

test('native range flow replaces A–B while Local settings stay saved',()=>{
 const h=host({chapter_from:'2',chapter_to:'3',local_api_key:'dummy',system_prompt:'Saved prompt'}),before={...h.settings};
 const cfg=h.run('config.js').data;assert.ok(cfg.local_base_url);assert.ok(cfg.local_model);assert.ok(cfg.ce_advanced);
 assert.equal(cfg.chapter_from,undefined);assert.equal(cfg.chapter_to,undefined);assert.equal(h.run('action.js').data.edit_range,undefined);
 assert.equal(cfg.system_prompt,undefined);assert.deepEqual(h.settings,before);
 h.settings.ce_advanced='true';assert.ok(h.run('config.js').data.system_prompt);assert.ok(h.run('config.js').data.ce_shared_memory);
 assert.equal(h.settings.system_prompt,'Saved prompt');assert.equal(h.settings.local_api_key,'dummy');
});
test('advanced visibility preserves Local cache and the one-provider identity',()=>{
 const h=host();h.respond=x=>x;h.run('translate.js','Một chương.','vi','qaa','chapterContent');
 h.settings.ce_advanced='true';h.run('config.js');h.settings.ce_advanced='false';h.run('config.js');
 assert.equal(h.run('translate.js','Một chương.','vi','qaa','chapterContent').code,0);assert.equal(h.calls.length,1);
 assert.ok(h.calls.every(c=>/192\.168\.1\.10/.test(c.url)));assert.equal(h.run('model.js').data.length,1);
});

test('AI7 Local commands never invoke cloud and force edit reuses native model/style',()=>{
 const h=host({__native_ai_controls_version:'7'});h.respond=x=>x;
 assert.equal(h.run('translate.js','AI7','vi','qaa','haodhAiInfo').data,'HaoDH-AI7:1');
 assert.match(h.run('translate.js','AI7','vi','qaa','haodhUsage').data,/chưa ghi thống kê token/);assert.equal(h.calls.length,0);
 assert.equal(h.run('translate.js','Chương local.','vi','qaa','haodhReedit','local','wuxia').code,0);assert.equal(h.calls.length,1);
 assert.ok(!/deepseek|googleapis|openrouter/.test(h.calls[0].url));
});

 test('original chapter heading is excluded from AI and retained on save and cache hits',()=>{
 const h=host();h.reply='Văn đã biên tập.';
 const input='Chương 6: Luyện đan (2)\n\nTu vi từ nguyên anh trung kỳ.';
 const first=h.run('translate.js',input,'vi','qaa','chapterContent');
 assert.equal(first.code,0);assert.equal(first.data,'Chương 6: Luyện đan (2)\n\nVăn đã biên tập.');
 assert.equal(h.calls[0].body.messages[1].content,'Tu vi từ nguyên anh trung kỳ.');
 assert.equal(h.run('translate.js',input,'vi','qaa','chapterContent').data,first.data);assert.equal(h.calls.length,1);
 });

test('local model gets few-shot examples by default and the connection check uses one tiny call',()=>{
  const h=host();h.rawContent='Đã sửa.';
  h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.match(h.calls[0].body.messages[0].content,/VÍ DỤ CÁCH SỬA/);
  const c=host();c.rawContent='ok';const r=c.run('test-connection.js');
  assert.equal(r.code,0);assert.match(r.data,/Kết nối được/);assert.equal(c.calls.length,1);
  const down=host();down.status=500;assert.equal(down.run('test-connection.js').code,1);
  assert.ok(c.run('action.js').data.test_connection);
});

test('local cache rows are compact and clear-cache drops only saved edits',()=>{
  const h=host();h.rawContent='Đã sửa.';h.run('translate.js','Nội dung.','vi','qaa','chapterContent');
  const key=[...h.rows.keys()].find(k=>k.includes('|edited_chapters|'));assert.equal(JSON.parse(h.rows.get(key)).v,2);
  assert.match(h.run('clear-cache.js').data,/Đã xóa 1/);h.run('translate.js','Nội dung.','vi','qaa','chapterContent');assert.equal(h.calls.length,2);
  assert.ok(h.run('action.js').data.clear_cache);
});


// ---- 1.4.0: features synced from the cloud editor 1.10.0 ----
const run=(h,text)=>h.run('translate.js',text,'vi','qaa','chapterContent');
test('listening mode cleans text for TTS on display only',()=>{
  const h=host({tts_friendly:'true'});h.respond=()=>'Hắn hét！！！ Tăng 50% lực...... Đạt tầng IX 😀.';
  assert.equal(run(h,'Nội dung gốc.').data,'Hắn hét! Tăng 50 phần trăm lực… Đạt tầng 9.');
  h.settings.tts_friendly='false';assert.match(run(h,'Nội dung gốc.').data,/！！！/);assert.equal(h.calls.length,1);
});
test('plain output sends the plain contract, parses the terms block and shares the cache with JSON mode',()=>{
  const h=host();h.rawContent='Lâm Động lên núi.\n@@TERMS@@\n[["character","Lâm động","Lâm Động"]]';
  assert.equal(run(h,'Lâm động lên núi.').data,'Lâm Động lên núi.');
  const prompt=h.calls[0].body.messages[0].content;assert.ok(!prompt.includes('Trả JSON duy nhất'));assert.match(prompt,/@@TERMS@@/);
  assert.equal(h.rows.get('book-1|ce_characters|Lâm động'),'Lâm Động');
  const json=host({local_json_mode:'true'});run(json,'Nội dung.');assert.equal(json.calls[0].body.response_format,undefined);
  h.settings.plain_output='false';run(h,'Lâm động lên núi.');assert.equal(h.calls.length,1);
});
test('previous chapter tail is sent only to the next numbered chapter, memory after fixed instructions',()=>{
  const h=host();h.respond=input=>input;h.rows.set('book-1|ce_characters|Lâm Phàm','Lâm Phàm');
  run(h,'Chương 1: Mở\nĐoạn cuối chương một rất đặc biệt.');
  run(h,'Chương 2: Tiếp\nLâm Phàm đến.');const p=h.calls[1].body.messages[0].content;
  assert.match(p,/NGỮ CẢNH NGAY TRƯỚC[\s\S]*Đoạn cuối chương một rất đặc biệt/);assert.ok(p.indexOf('@@TERMS@@')<p.indexOf('BỘ NHỚ CỤC BỘ'));
  run(h,'Chương 5: Nhảy\nNội dung.');assert.ok(!h.calls[2].body.messages[0].content.includes('NGỮ CẢNH NGAY TRƯỚC'));
});
test('remembered names left in convert form are normalized without doubling',()=>{
  const h=host();h.rows.set('book-1|ce_characters|Lâm động','Lâm Động');h.rows.set('book-1|ce_characters|Vân','Vân Nhi');
  h.respond=()=>'Lâm động gặp Vân.';assert.equal(run(h,'Lâm động gặp Vân.').data,'Lâm Động gặp Vân.');
});

test('address memory works in the Local build too',()=>{
  const h=host();h.rawContent='Lâm Động nói với Tiêu Viêm.\n@@TERMS@@\n[["address","Lâm Động","Tiêu Viêm","ta – ngươi"]]';
  run(h,'Lâm động nói với Tiêu Viêm.');assert.equal(h.rows.get('book-1|ce_address|Lâm Động|Tiêu Viêm'),'ta – ngươi');
  h.rawContent=undefined;h.respond=input=>input;run(h,'Tiêu Viêm nhìn Lâm Động.');
  assert.match(h.calls[1].body.messages[0].content,/Lâm Động nói với Tiêu Viêm: ta – ngươi/);
});

test('listening mode is off by default: the edited text is shown exactly as the AI wrote it',()=>{
  const h=host();h.respond=()=>'Tăng 50% sức mạnh, tầng IX！！！';
  assert.equal(h.run('translate.js','Nội dung.','vi','qaa','chapterContent').data,'Tăng 50% sức mạnh, tầng IX！！！');
});

test('Local: name list import, gender/role memory, style sample, chapter titles and TOC names',()=>{
  const h=host({'name_list_book-1':'lâm động=Lâm Động'});h.names={'Ngô hạo':'Ngô Hạo'};
  assert.ok(h.run('action.js').data.import_names);assert.match(h.run('import-names.js').data,/thêm 1 tên, lấy 1 tên/);
  assert.equal(h.rows.get('book-1|ce_characters|lâm động'),'Lâm Động');
  assert.equal(h.run('translate.js','Chương 3: lâm động','vi','qaa','tableOfContent').data,'Chương 3: Lâm Động');assert.equal(h.calls.length,0);
  h.rawContent='Lâm Thanh cười.\n@@TERMS@@\n[["person","Lâm Thanh","nữ","sư tỷ"]]';run(h,'Lâm Thanh cười.');
  assert.equal(h.rows.get('book-1|ce_people|Lâm Thanh'),'nữ, sư tỷ');
  h.rawContent=undefined;h.respond=input=>input;h.settings['style_sample_book-1']='Gió lạnh lùa qua khe cửa.';run(h,'Lâm Thanh rút kiếm.');
  assert.match(h.calls[1].body.messages[0].content,/VĂN MẪU CỦA TRUYỆN/);assert.match(h.calls[1].body.messages[0].content,/Lâm Thanh: nữ, sư tỷ/);
  const t=host({edit_titles:'true'});t.respond=()=>'Chương 2: Tên mới\n\nNội dung.';assert.equal(run(t,'Chương 2: tên cũ\nNội dung.').data,'Chương 2: Tên mới\n\nNội dung.');
});
