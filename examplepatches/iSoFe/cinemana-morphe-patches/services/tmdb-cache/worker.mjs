// Free-tier, read-only public TMDb artwork cache. No account, viewing or playback data.
const TMDB = "https://api.themoviedb.org/3";
const HOUR = 3600;
const MAX_BODY = 128 * 1024;
const MAX_UPSTREAM = 2 * 1024 * 1024;
const DAY_LIMIT = 5000, MINUTE_LIMIT = 240;
const flight = new Map();
const json = (obj, status = 200, seconds = 0) => new Response(JSON.stringify(obj), {
  status, headers: {"content-type":"application/json; charset=utf-8","cache-control":seconds ? "public, max-age="+seconds : "no-store"}
});
const arr = x => Array.isArray(x) ? x : [];
const str = (x,n=300) => typeof x === "string" ? x.slice(0,n) : "";
const pos = x => Number.isSafeInteger(x) && x>0;
const path = x => typeof x==="string" && /^\/[a-zA-Z0-9_.-]{1,180}$/.test(x) ? x : "";
const now = () => Math.floor(Date.now()/1000);
const norm = x => str(x).normalize("NFKD").replace(/\p{M}+/gu,"").toLowerCase().replace(/[^\p{L}\p{N}]/gu,"");
const pick = (x,keys) => Object.fromEntries(keys.filter(k=>x && Object.hasOwn(x,k)).map(k=>[k,x[k]]));
const language = s => /[\u0600-\u08ff]/.test(s)?"ar":"en-US";
class Limit extends Error {}
// Stable diagnostic categories only: never return credentials, URLs or raw exceptions.
class Unavailable extends Error {}
// Only routes that the existing Cinemana matching/artwork resolver uses. Canonicalize
// parameters; never accept a URL, API key, arbitrary endpoint or arbitrary headers.
export function parseRoute(input) {
  if(typeof input!=="string"||input.length>1200||!input.startsWith("/")||input.startsWith("//")||input.includes("\\"))
    throw new Error("invalid route");
  const u=new URL(input,"https://cache.invalid"), p=u.pathname, q=u.searchParams;
  if(u.origin!=="https://cache.invalid"||u.hash)throw new Error("invalid route");
  const keys = [...q.keys()];
  const exact = allowed => keys.length===new Set(keys).size && keys.every(k=>allowed.includes(k));
  let kind, canonical=new URLSearchParams(), ttl=3*HOUR;
  if(/^\/find\/tt[0-9]{1,14}$/.test(p)&&exact(["external_source"])&&q.get("external_source")==="imdb_id"){
    kind="find";canonical.set("external_source","imdb_id");ttl=600;
  } else if(/^\/search\/(tv|movie)$/.test(p)&&exact(["query","language",p.endsWith("tv")?"first_air_date_year":"year"])){
    const title=q.get("query"), lang=q.get("language");
    if(!title||title.length>200||!["ar","en-US"].includes(lang))throw new Error("invalid search");
    canonical.set("query",title);canonical.set("language",lang);
    const y=p.endsWith("tv")?"first_air_date_year":"year";
    if(q.has(y)){if(!/^(19|20)[0-9]{2}$/.test(q.get(y)))throw new Error("invalid year");canonical.set(y,q.get(y));}
    kind="search";ttl=600;
  } else if(/^\/(tv|movie)\/[1-9][0-9]{0,11}\/(alternative_titles|translations)$/.test(p)&&keys.length===0){
    kind=p.endsWith("translations")?"translations":"aliases";
  } else if(/^\/tv\/[1-9][0-9]{0,11}\/season\/[0-9]{1,3}$/.test(p)&&exact(["language"])&&q.get("language")==="en-US"){
    kind="season";canonical.set("language","en-US");
  } else if(/^\/(tv|movie)\/[1-9][0-9]{0,11}$/.test(p)&&exact(["language","append_to_response","include_image_language"])&&q.get("language")==="en-US"){
    if(q.has("append_to_response")||q.has("include_image_language")){
      if(q.get("append_to_response")!=="images"||q.get("include_image_language")!=="ar,en,null")throw new Error("invalid details");
      canonical.set("append_to_response","images");canonical.set("include_image_language","ar,en,null");
      kind="detail";ttl=12*HOUR;
    }else kind="span";
    canonical.set("language","en-US");
  }else throw new Error("unsupported route");
  return {route:p+(canonical.size?"?"+canonical:""),kind,ttl};
}
const summary = x => pick(x,["id","show_id","name","original_name","title","original_title","first_air_date","release_date"]);
function artwork(x) {
  const image = y => ({file_path:path(y?.file_path),iso_639_1:y?.iso_639_1??null});
  // Preserve original order/language fallback. Only the paths used by the existing UI.
  const logos=arr(x.images?.logos).filter(y=>["ar","en"].includes(y?.iso_639_1)).map(image);
  return {...pick(x,["id","last_air_date","number_of_seasons"]),backdrop_path:path(x.backdrop_path),
    images:{backdrops:arr(x.images?.backdrops).slice(0,10).map(image),logos}};
}
export function project(kind,x) {
  if(!x||typeof x!=="object"||Array.isArray(x))throw new Error("bad upstream");
  switch(kind){
    case "find": return {movie_results:arr(x.movie_results).map(summary),tv_results:arr(x.tv_results).map(summary),tv_episode_results:arr(x.tv_episode_results).map(summary)};
    case "search": return {total_results:x.total_results??arr(x.results).length,results:arr(x.results).map(summary)};
    case "aliases": return {results:arr(x.results).map(y=>({title:str(y?.title)})),titles:arr(x.titles).map(y=>({title:str(y?.title)}))};
    case "translations": return {translations:arr(x.translations).map(y=>({data:pick(y?.data,["name","title"])}))};
    case "season": return {season_number:x.season_number,episodes:arr(x.episodes).map(y=>({episode_number:y?.episode_number,still_path:path(y?.still_path)}))};
    case "span": return pick(x,["id","last_air_date","number_of_seasons"]);
    case "detail": return artwork(x);
    default: throw new Error("unknown kind");
  }
}
async function cached(env,key){
  try{
    const row=await env.DB.prepare("SELECT body,expires FROM cache WHERE key=?").bind(key).first();
    if(row&&row.expires>now())return JSON.parse(row.body);
  }catch{}return null;
}
async function save(env,key,value,ttl){
  const body=JSON.stringify(value);
  if(new TextEncoder().encode(body).length>MAX_BODY)return;
  try{await env.DB.prepare("INSERT INTO cache(key,body,expires) VALUES(?,?,?) ON CONFLICT(key) DO UPDATE SET body=excluded.body,expires=excluded.expires")
      .bind(key,body,now()+ttl).run();}catch{} // Free quota/storage errors must not prevent serving the fresh result.
}
async function reserve(env){
  // Fail closed for upstream calls when the free DB quota is unavailable.
  const t=now();
  for(const [key,limit] of [["d:"+Math.floor(t/86400),DAY_LIMIT],["m:"+Math.floor(t/60),MINUTE_LIMIT]]){
    const r=await env.DB.prepare("INSERT INTO budget(bucket,used) VALUES(?,1) ON CONFLICT(bucket) DO UPDATE SET used=used+1 WHERE used<? RETURNING used").bind(key,limit).first();
    if(!r)throw new Limit("budget");
  }
}
async function limitedBody(response) {
  if(!response.body)throw new Error("empty response");
  const reader=response.body.getReader(), chunks=[];let size=0;
  try{for(;;){const {value,done}=await reader.read();if(done)break;size+=value.byteLength;if(size>MAX_UPSTREAM)throw new Error("upstream too large");chunks.push(value);}
    const bytes=new Uint8Array(size);let offset=0;for(const chunk of chunks){bytes.set(chunk,offset);offset+=chunk.byteLength;}
    return JSON.parse(new TextDecoder().decode(bytes));
  }finally{try{await reader.cancel();}catch{}}
}
async function lookup(env,p){
  const key="route70|"+p.route;
  const hit=await cached(env,key);if(hit)return hit;
  if(flight.has(key))return flight.get(key);
  if(flight.size>=32)throw new Limit("busy");
  const task=(async()=>{
    try{await reserve(env);}catch(e){if(e instanceof Limit)throw e;throw new Unavailable("database");}
    const token=typeof env.TMDB_TOKEN==="string"?env.TMDB_TOKEN.trim():"";
    if(!token||/\s/.test(token))throw new Unavailable("configuration");
    let r,signal;
    try{
      signal=AbortSignal.timeout(4000);
      // Workers' native fetch must retain its global receiver.
      // Live Worker probe: "error" rejects immediately; manual returns the real HTTP status.
      // Never follow redirects or forward the authorization header to another host.
      r=await globalThis.fetch(TMDB+p.route,{headers:{accept:"application/json",authorization:"Bearer "+token},signal,redirect:"manual"});
    }catch(e){
      const msg=typeof e?.message==="string"?e.message:"";
      const reason=signal?.aborted||e?.name==="TimeoutError"||e?.name==="AbortError"?"upstream_timeout":
        /illegal invocation/i.test(msg)?"upstream_invocation":
        /header|bytestring/i.test(msg)?"upstream_header":"upstream_connection";
      throw new Unavailable(reason);
    }
    if(!r.ok){
      if(r.status===429)throw new Limit("upstream quota");
      throw new Unavailable(r.status===401||r.status===403?"upstream_auth":"upstream_http_"+r.status);
    }
    let data;
    try{data=project(p.kind,await limitedBody(r));}catch(e){throw new Unavailable(e?.name==="TimeoutError"||e?.name==="AbortError"?"upstream_timeout":"upstream_response");}
    await save(env,key,data,p.ttl);return data;
  })();
  flight.set(key,task);
  try{return await task;}finally{flight.delete(key);}
}
function parseBundle(q) {
  if(typeof q!=="string"||q.length>3000)throw new Error("invalid bundle");
  const o=JSON.parse(q);
  if(!o||!["movie","tv"].includes(o.type)||typeof o.title!=="string"||o.title.length>200||
      typeof o.year!=="string"||!(o.year===""||/^(19|20)[0-9]{2}$/.test(o.year))||
      !Number.isInteger(o.season)||o.season<0||o.season>999||
      !Array.isArray(o.aliases)||o.aliases.length>6||o.aliases.some(a=>typeof a!=="string"||a.length>200)||
      !Array.isArray(o.imdb)||o.imdb.length>2||o.imdb.some(a=>!/^tt[0-9]{1,14}$/.test(a)))throw new Error("invalid bundle");
  return {type:o.type,title:o.title,year:o.year,season:o.type==="tv"?o.season:0,aliases:o.aliases,imdb:o.imdb};
}
// Verified fast paths match Stage44 exactly: a unique IMDb mapping or a unique
// exact title/year search across a complete result set. Fall back to the existing
// Java resolver for every complicated/ambiguous match; never guess.
function imdbIdentity(type,x){
  const list=arr(type==="tv"?x.tv_results:x.movie_results);
  if(list.length===1&&pos(list[0].id))return {type,id:list[0].id};
  if(type==="tv"){
    const ids=[...new Set(arr(x.tv_episode_results).map(y=>y.show_id).filter(pos))];
    if(ids.length===1)return {type,id:ids[0]};
  }
  return null;
}
export async function identify(m,get,verified=async(type,imdb)=>imdbIdentity(type,await get("/find/"+imdb+"?external_source=imdb_id"))){
  for(const imdb of m.imdb){
    try{
      const identity=await verified(m.type,imdb);
      if(identity)return identity;
    }catch(e){if(e instanceof Limit)throw e;}
  }
  if(!m.title||!m.year)return null;
  const y=m.type==="tv"?"first_air_date_year":"year";
  const q=new URLSearchParams({query:m.title,language:language(m.title),[y]:m.year});
  const x=await get("/search/"+m.type+"?"+q), rows=arr(x.results);
  if((x.total_results??rows.length)>rows.length)return null;
  const names=new Set(m.aliases.map(norm).filter(Boolean));
  const ids=[...new Set(rows.filter(r=>{
    const date=r[m.type==="tv"?"first_air_date":"release_date"]||"";
    const a=r[m.type==="tv"?"name":"title"],b=r[m.type==="tv"?"original_name":"original_title"];
    return pos(r.id)&&date.startsWith(m.year+"-")&&(names.has(norm(a))||names.has(norm(b)));
  }).map(r=>r.id))];
  return ids.length===1?{type:m.type,id:ids[0]}:null;
}
async function bundle(env,m){
  const key="identity70|"+JSON.stringify([m.type,m.title,m.year,m.aliases,m.imdb]);
  let identity=await cached(env,key);
  const get=r=>lookup(env,parseRoute(r));
  if(!identity){
    identity=await identify(m,get,async(type,imdb)=>{
      const index="identity81|"+type+"|"+imdb;
      const known=await cached(env,index);
      if(known?.type===type&&pos(known.id))return known;
      const found=imdbIdentity(type,await get("/find/"+imdb+"?external_source=imdb_id"));
      if(found)await save(env,index,found,30*24*HOUR);
      return found;
    });
    if(!identity)return {identity:null};
    await save(env,key,identity,30*24*HOUR);
  }
  const base="/"+identity.type+"/"+identity.id;
  const tasks=[get(base+"?append_to_response=images&include_image_language=ar,en,null&language=en-US")];
  if(m.type==="tv"&&m.season>0)tasks.push(get(base+"/season/"+m.season+"?language=en-US"));
  const values=await Promise.allSettled(tasks);
  return {identity,detail:values[0].status==="fulfilled"?values[0].value:null,
    season:values[1]?.status==="fulfilled"?values[1].value:null};
}
export default {
  async fetch(request,env,ctx){
    const u=new URL(request.url);
    if(request.method!=="GET")return json({error:"method"},405);
    if(u.pathname==="/health")return json({ok:!!(env.DB&&env.TMDB_TOKEN),version:70},env.DB&&env.TMDB_TOKEN?200:503);
    if(!env.DB||!env.TMDB_TOKEN)return json({error:"not configured"},503);
    try{
      if(u.pathname==="/v1/lookup"){
        const p=parseRoute(u.searchParams.get("route"));
        // Edge cache keys use the canonical route, and never include credentials.
        const edgeKey=new Request(u.origin+"/v1/lookup?route="+encodeURIComponent(p.route));
        const edge=globalThis.caches?.default;
        if(edge){const hit=await edge.match(edgeKey);if(hit)return hit;}
        const result=json(await lookup(env,p),200,Math.min(p.ttl,600));
        if(edge)ctx.waitUntil(edge.put(edgeKey,result.clone()).catch(()=>{}));
        return result;
      }
      if(u.pathname==="/v1/bundle"){
        const m=parseBundle(u.searchParams.get("q"));
        // Same verified query, same region: skip repeated D1 identity/detail/season
        // reads. Never cache partial or failed bundles, nor change the image URLs.
        const edge=globalThis.caches?.default;
        const key=new Request(u.origin+"/v1/bundle?q="+encodeURIComponent(JSON.stringify(m)));
        if(edge)try{const hit=await edge.match(key);if(hit)return hit;}catch{}
        const value=await bundle(env,m);
        const complete=value.identity && value.detail?.id===value.identity.id &&
          (m.type!=="tv"||m.season===0||value.season?.season_number===m.season);
        const result=json(value,200,complete?300:0);
        if(edge&&complete)try{ctx.waitUntil(edge.put(key,result.clone()).catch(()=>{}));}catch{}
        return result;
      }
      return json({error:"not found"},404);
    }catch(e){return json({error:e instanceof Limit?"temporarily limited":"request unavailable",reason:e instanceof Unavailable?e.message:e instanceof Limit?"limit":"request"},e instanceof Limit?429:503);}
  },
  async scheduled(_event,env,ctx){
    // Indexed, bounded cleanup: no full-table scans or perpetual maintenance from a device.
    ctx.waitUntil((async()=>{
      await env.DB.prepare("DELETE FROM cache WHERE key IN (SELECT key FROM cache WHERE expires<=? ORDER BY expires LIMIT 2000)").bind(now()).run();
      await env.DB.prepare("DELETE FROM budget WHERE bucket < ? AND bucket LIKE 'd:%'").bind("d:"+Math.floor(now()/86400-2)).run();
      await env.DB.prepare("DELETE FROM budget WHERE bucket < ? AND bucket LIKE 'm:%'").bind("m:"+Math.floor(now()/60-120)).run();
    })().catch(()=>{}));
  }
};
