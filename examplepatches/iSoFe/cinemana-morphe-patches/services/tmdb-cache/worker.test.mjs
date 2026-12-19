import assert from "node:assert/strict";
import {test} from "node:test";
import worker,{parseRoute,identify,project} from "./worker.mjs";
test("route allowlist and canonicalization",()=>{
  assert.equal(parseRoute("/search/tv?language=en-US&query=Test&first_air_date_year=2024").route,
    "/search/tv?query=Test&language=en-US&first_air_date_year=2024");
  for(const p of ["https://evil.test/x","//evil.test/","/account/123","/tv/1?api_key=foo","/search/tv?query=X&query=Y&language=ar","/tv/1?language=en-US&include_image_language=ar","/tv/1/season/-1?language=en-US"])
    assert.throws(()=>parseRoute(p));
});
test("verified identity, ambiguous and incomplete results",async()=>{
  const m={type:"tv",title:"Test",year:"2024",aliases:["Test"],imdb:[]};
  const row={id:10,name:"Test",first_air_date:"2024-01-01"};
  assert.deepEqual(await identify(m,async()=>({total_results:1,results:[row]})),{id:10,type:"tv"});
  assert.equal(await identify(m,async()=>({total_results:2,results:[row,{...row,id:11}]})),null);
  assert.equal(await identify(m,async()=>({total_results:99,results:[row]})),null);
  assert.deepEqual(await identify({...m,imdb:["tt123"]},async()=>({tv_episode_results:[{show_id:77},{show_id:77}]})),{id:77,type:"tv"});
});
test("projection preserves paths and language order, excludes unrelated fields",()=>{
  const d=project("detail",{id:1,backdrop_path:"/a.jpg",overview:"remove",images:{logos:[{file_path:"/b.svg",iso_639_1:"ar"},{file_path:"/c.png",iso_639_1:"en"}]}});
  assert.equal(d.overview,undefined);assert.deepEqual(d.images.logos.map(x=>x.file_path),["/b.svg","/c.png"]);
  assert.deepEqual(project("season",{season_number:2,episodes:[{episode_number:1,still_path:"/s.jpg",name:"unused"}]}),
    {season_number:2,episodes:[{episode_number:1,still_path:"/s.jpg"}]});
});
function fakeDB(){
  const cache=new Map(),budgets=new Map();
  return {cache,budgets,prepare(sql){return {bind(...args){return {
    async first(){if(sql.startsWith("SELECT"))return cache.get(args[0]);
      if(sql.includes("INSERT INTO budget")){let n=budgets.get(args[0])||0;if(n>=args[1])return null;budgets.set(args[0],n+1);return {used:n+1};}
      throw new Error(sql);},
    async run(){if(sql.includes("INSERT INTO cache"))cache.set(args[0],{body:args[1],expires:args[2]});return {};}
  };}};}};
}
test("two devices reuse shared identity, artwork and season; no repeated upstream",async()=>{
  const DB=fakeDB(),env={DB,TMDB_TOKEN:"fixture"},ctx={waitUntil(){}};
  const original=globalThis.fetch;let count=0;
  globalThis.fetch=async url=>{count++;const p=new URL(url).pathname;
    const response=p.includes("/find/")?{tv_results:[{id:42}]}:
      p.includes("/season/")?{season_number:1,episodes:[{episode_number:1,still_path:"/still.jpg"}]}:
      {id:42,backdrop_path:"/bg.jpg",images:{logos:[]}};
    return Response.json(response);};
  try{
    const q={type:"tv",title:"Test",year:"2024",season:1,aliases:["Test"],imdb:["tt123"]};
    const req=()=>new Request("https://test.workers.dev/v1/bundle?q="+encodeURIComponent(JSON.stringify(q)));
    const first=await (await worker.fetch(req(),env,ctx)).json();
    assert.equal(first.identity.id,42);assert.equal(first.season.episodes[0].still_path,"/still.jpg");
    assert.equal(count,3);
    assert.deepEqual(await (await worker.fetch(req(),env,ctx)).json(),first);
    assert.equal(count,3);
    // Hard free-budget cap blocks fresh upstream work.
    DB.budgets.set("d:"+Math.floor(Date.now()/86400000),5000);
    const r=await worker.fetch(new Request("https://test.workers.dev/v1/lookup?route="+encodeURIComponent("/tv/999?language=en-US")),env,ctx);
    assert.equal(r.status,429);assert.equal(count,3);
  }finally{globalThis.fetch=original;}
});

test("failure diagnostics expose only fixed categories, not credentials",async()=>{
  const original=globalThis.fetch, ctx={waitUntil(){}};
  const req=()=>new Request("https://test.workers.dev/v1/lookup?route="+encodeURIComponent("/tv/999?language=en-US"));
  try{
    for(const [fetcher,reason] of [
      [async()=>new Response("secret", {status:401}),"upstream_auth"],
      [async()=>{throw new DOMException("secret","TimeoutError");},"upstream_timeout"],
      [async()=>{throw new Error("secret");},"upstream_connection"],
      [async()=>new Response("secret",{status:502}),"upstream_http_502"],
      [async()=>new Response("secret"),"upstream_response"]
    ]){
      globalThis.fetch=fetcher;
      const r=await worker.fetch(req(),{DB:fakeDB(),TMDB_TOKEN:"secret"},ctx);
      assert.equal(r.status,503);
      assert.deepEqual(await r.json(),{error:"request unavailable",reason});
    }
    const r=await worker.fetch(req(),{DB:{prepare(){throw new Error("secret");}},TMDB_TOKEN:"secret"},ctx);
    assert.deepEqual(await r.json(),{error:"request unavailable",reason:"database"});
  }finally{globalThis.fetch=original;}
});

test("Workers receiver and secret whitespace",async()=>{
  const original=globalThis.fetch,ctx={waitUntil(){}};
  try{
    globalThis.fetch=async function(url,options){
      if(this!==globalThis)throw new TypeError("Illegal invocation");
      assert.equal(options.headers.authorization,"Bearer fixture");
      assert.equal(new URL(url).hostname,"api.themoviedb.org");
      return Response.json({id:55});
    };
    const req=()=>new Request("https://test.workers.dev/v1/lookup?route="+encodeURIComponent("/tv/55?language=en-US"));
    const r=await worker.fetch(req(),{DB:fakeDB(),TMDB_TOKEN:"  fixture\n"},ctx);
    assert.equal(r.status,200);
    assert.deepEqual(await r.json(),{id:55});
    const invalid=await worker.fetch(req(),{DB:fakeDB(),TMDB_TOKEN:"bad token"},ctx);
    assert.equal(invalid.status,503);
    assert.equal((await invalid.json()).reason,"configuration");
  }finally{globalThis.fetch=original;}
});

test("Cloudflare manual redirect mode serves normal responses and never follows redirects",async()=>{
  const original=globalThis.fetch,ctx={waitUntil(){}};
  try{
    let calls=0;
    globalThis.fetch=async (url,options)=>{
      calls++;
      assert.equal(options.redirect,"manual");
      assert.equal(new URL(url).hostname,"api.themoviedb.org");
      return new Response(null,{status:302,headers:{location:"https://example.com/untrusted"}});
    };
    const req=()=>new Request("https://test.workers.dev/v1/lookup?route="+encodeURIComponent("/movie/550?language=en-US"));
    const env={DB:fakeDB(),TMDB_TOKEN:"fixture"};
    const r=await worker.fetch(req(),env,ctx);
    assert.equal(r.status,503);
    assert.equal((await r.json()).reason,"upstream_http_302");
    assert.equal(calls,1);
    globalThis.fetch=async (url,options)=>{
      assert.equal(options.redirect,"manual");
      return Response.json({id:550});
    };
    const good=await worker.fetch(req(),env,ctx);
    assert.equal(good.status,200);
    assert.deepEqual(await good.json(),{id:550});
  }finally{globalThis.fetch=original;}
});

test("stage73 complete canonical bundles reuse edge without D1 or upstream; partial bundles do not",async()=>{
  const oldFetch=globalThis.fetch, original=Object.getOwnPropertyDescriptor(globalThis,"caches");
  const hits=new Map(),pending=[];
  Object.defineProperty(globalThis,"caches",{configurable:true,value:{default:{
    async match(req){return hits.get(req.url)?.clone();},
    async put(req,res){hits.set(req.url,res.clone());}
  }}});
  const DB=fakeDB(),prepare=DB.prepare;let reads=0,calls=0,broken=false;
  DB.prepare=function(sql){if(sql.startsWith("SELECT"))reads++;return prepare.call(this,sql);};
  const ctx={waitUntil(p){pending.push(p);}},env={DB,TMDB_TOKEN:"fixture"};
  globalThis.fetch=async url=>{
    calls++;
    const p=new URL(url).pathname;
    if(p.includes("/find/"))return Response.json({tv_results:[{id:42}]});
    if(p.includes("/season/")){
      if(broken)return new Response("",{status:503});
      return Response.json({season_number:Number(p.split("/").pop()),episodes:[{episode_number:1,still_path:"/still.jpg"}]});
    }
    return Response.json({id:42,backdrop_path:"/bg.jpg",images:{logos:[{file_path:"/logo.png",iso_639_1:"ar"}]}});
  };
  const q={type:"tv",title:"Test",year:"2024",season:1,aliases:["Test"],imdb:["tt123"]};
  const req=x=>new Request("https://test.workers.dev/v1/bundle?q="+encodeURIComponent(JSON.stringify(x)));
  try{
    const first=await worker.fetch(req(q),env,ctx),value=await first.json();
    assert.equal(first.headers.get("cache-control"),"public, max-age=300");
    assert.equal(value.detail.images.logos[0].file_path,"/logo.png");
    await Promise.all(pending);const before=[reads,calls];
    const reordered={season:1,imdb:q.imdb,aliases:q.aliases,year:q.year,title:q.title,type:q.type};
    assert.deepEqual(await (await worker.fetch(req(reordered),env,ctx)).json(),value);
    assert.deepEqual([reads,calls],before);
    broken=true;
    const partial=await worker.fetch(req({...q,season:2}),env,ctx);
    assert.equal(partial.headers.get("cache-control"),"no-store");
    assert.equal((await partial.json()).season,null);
    await Promise.all(pending);assert.equal(hits.size,1);
    broken=false;
    const recovered=await worker.fetch(req({...q,season:2}),env,ctx);
    assert.equal((await recovered.json()).season.season_number,2);
    await Promise.all(pending);assert.equal(hits.size,2);
  }finally{
    globalThis.fetch=oldFetch;
    if(original)Object.defineProperty(globalThis,"caches",original);else delete globalThis.caches;
  }
});

test("stage81 hero-only bundle skips season and verified IMDb reuse is typed",async()=>{
  const DB=fakeDB(),env={DB,TMDB_TOKEN:"fixture"},ctx={waitUntil(){}};
  const original=globalThis.fetch,paths=[];
  globalThis.fetch=async url=>{
    const p=new URL(url).pathname;paths.push(p);
    if(p.includes("/find/"))return Response.json({tv_results:[{id:42}],movie_results:[{id:55}]});
    if(p.includes("/season/"))return Response.json({season_number:1,episodes:[{episode_number:1,still_path:"/still.jpg"}]});
    return Response.json({id:p.endsWith("/55")?55:42,backdrop_path:"/bg.jpg",images:{logos:[{file_path:"/logo.svg",iso_639_1:"ar"}]}});
  };
  const q={type:"tv",title:"Test",year:"2024",season:0,aliases:["Test"],imdb:["tt123"]};
  const req=x=>new Request("https://test.workers.dev/v1/bundle?q="+encodeURIComponent(JSON.stringify(x)));
  try{
    const first=await (await worker.fetch(req(q),env,ctx)).json();
    assert.equal(first.identity.id,42);assert.equal(first.season,null);
    assert.equal(first.detail.images.logos[0].file_path,"/logo.svg");
    assert.equal(paths.length,2);assert.ok(paths.every(p=>!p.includes("/season/")));
    // Even when the former raw find entry has expired, the verified index works.
    for(const key of DB.cache.keys())if(key.includes("/find/"))DB.cache.delete(key);
    const result=await (await worker.fetch(req({...q,title:"Other alias",aliases:["Other alias"],season:1}),env,ctx)).json();
    assert.equal(result.identity.id,42);assert.equal(result.season.episodes[0].still_path,"/still.jpg");
    assert.equal(paths.length,3);
    const movie=await (await worker.fetch(req({...q,type:"movie"}),env,ctx)).json();
    assert.equal(movie.identity.id,55);assert.equal(paths.filter(p=>p.includes("/find/")).length,2);
  }finally{globalThis.fetch=original;}
});
test("stage81 ambiguous IMDb mappings never populate verified index",async()=>{
  const DB=fakeDB(),env={DB,TMDB_TOKEN:"fixture"},ctx={waitUntil(){}};
  const original=globalThis.fetch;
  globalThis.fetch=async url=>new URL(url).pathname.includes("/find/")
    ?Response.json({tv_results:[{id:42},{id:43}],tv_episode_results:[{show_id:42},{show_id:43}]})
    :Response.json({total_results:0,results:[]});
  const q={type:"tv",title:"Test",year:"2024",season:0,aliases:["Test"],imdb:["tt123"]};
  try{
    const result=await (await worker.fetch(new Request("https://test.workers.dev/v1/bundle?q="+encodeURIComponent(JSON.stringify(q))),env,ctx)).json();
    assert.equal(result.identity,null);
    assert.ok([...DB.cache.keys()].every(k=>!k.startsWith("identity81|")));
  }finally{globalThis.fetch=original;}
});
