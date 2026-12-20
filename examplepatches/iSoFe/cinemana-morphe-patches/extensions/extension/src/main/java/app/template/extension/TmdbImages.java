package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import android.view.View;
import android.view.ViewParent;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** A single resolver and image cache shared by the hero, logo and every episode. */
final class TmdbImages {
    private static final String CDN = "https://image.tmdb.org/t/p/";
    private static final String PREFS = "cinemana_tmdb_v34";
    private static final long HOUR = 3600000L;
    private static final ArtworkQueue81 HERO = new ArtworkQueue81(2,8);
    // Keep dedicated visible-episode workers; never compete with native downloads.
    private static final ArtworkQueue81 EPISODES = new ArtworkQueue81(4,32);
    private static final ArtworkQueue81 WARM = new ArtworkQueue81(1,1);
    private static final ArtworkQueue81 REFRESH = new ArtworkQueue81(1,8);
    private static final java.util.Set<String> REFRESHING=java.util.Collections.newSetFromMap(new ConcurrentHashMap<String,Boolean>());
    private static Future<?> warmTask;
    private static String warmKey="";
    private static final long DETAIL_TTL = 12*HOUR, SEASON_TTL = 3*HOUR;
    private static final long STALE_ARTWORK = 7*24*HOUR;
    private static final java.util.concurrent.atomic.AtomicLong PREF_TRIM = new java.util.concurrent.atomic.AtomicLong();
    private static final ConcurrentHashMap<String, FutureTask<Object>> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final LruCache<String, Bitmap> MEMORY = new LruCache<String, Bitmap>(32 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Bitmap v) { return v.getByteCount(); }
    };
    // Small in-memory negative cache only; successful identities keep the existing cache.
    private static final LruCache<String, Long> RESOLVE_MISSES = new LruCache<>(128);
    private static volatile Media recentDetails86;
    private static final WeakHashMap<View, Media> PAGES = new WeakHashMap<>();
    private static final Pattern IMDB = Pattern.compile("tt[0-9]+");
    private static final Pattern YEAR = Pattern.compile("(?:19|20)[0-9]{2}");

    static final class Media {
        final String key, title, alt, year, imdb, root, poster, nativeId;
        final int season;
        final boolean tv;
        final List<String> aliases;
        final List<String> imdbIds;
        Media(Object model) {
            title = first(field(model, "enTitle"), field(model, "arTitle"), field(model, "title"));
            alt = field(model, "arTitle");
            LinkedHashSet<String> names = new LinkedHashSet<>();
            for (String name : new String[]{title,alt,field(model,"customEnTitle"),field(model,"customArTitle")})
                if (!name.isEmpty()) names.add(name);
            aliases = new ArrayList<>(names);
            Matcher y = YEAR.matcher(field(model, "year"));
            year = y.find() ? y.group() : "";
            Matcher m = IMDB.matcher(field(model, "imdbUrlRef"));
            imdb = m.find() ? m.group() : "";
            imdbIds = imdb.isEmpty()?Collections.emptyList():Collections.singletonList(imdb);
            root = field(model, "rootSeries");
            nativeId = field(model, "nb");
            season = number(field(model, "season"));
            tv = !"1".equals(field(model, "kind")) || number(field(model, "episodeNummer")) > 0;
            poster = first(field(model, "imgObjUrl"), field(model, "imgMediumThumbObjUrl"), field(model, "imgThumbObjUrl"));
            String name = norm(title);
            if (name.isEmpty()) name = norm(alt);
            key = (tv ? "tv:" : "movie:") + (!name.isEmpty() ? name + ":" + year
                    : first(root, imdb, field(model, "nb")));
        }
        Media(Media page, Media item) {
            key=page.key; title=page.title; alt=page.alt; year=page.year;
            imdb=first(page.imdb,item.imdb); root=page.root; poster=page.poster;
            nativeId=page.nativeId; tv=page.tv; season=Math.max(page.season,item.season);
            LinkedHashSet<String> names=new LinkedHashSet<>(page.aliases);
            names.addAll(item.aliases); aliases=new ArrayList<>(names);
            if(aliases.size()>6) aliases.subList(6,aliases.size()).clear();
            LinkedHashSet<String> ids=new LinkedHashSet<>(page.imdbIds);
            ids.addAll(item.imdbIds); imdbIds=new ArrayList<>(ids);
            if(imdbIds.size()>2) imdbIds.subList(2,imdbIds.size()).clear();
        }
        String identityKey() {
            // Cinemana's series ID is not a TMDb ID; use it only as a cache namespace.
            String local = tv && root.matches("[1-9][0-9]*") ? root
                    : (!tv && nativeId.matches("[1-9][0-9]*") ? nativeId : "");
            return "id44|" + key + "|" + local
                    + (local.isEmpty() && title.isEmpty() ? "|" + imdb : "");
        }
        boolean valid() { return !title.isEmpty() || !imdb.isEmpty() || !root.isEmpty(); }
        boolean same(Media other) {
            return other != null && tv == other.tv && (key.equals(other.key)
                    || (tv && root.matches("[1-9][0-9]*") && root.equals(other.root)));
        }
    }

    static Media page(View page, Object model) {
        Media next = new Media(model);
        Media old = PAGES.get(page);
        if (!next.valid()) return old;
        if (next.same(old)) {
            Media merged = new Media(old,next);
            PAGES.put(page,merged);recentDetails86=merged;
            return merged;
        }
        PAGES.put(page, next);recentDetails86=next;
        return next;
    }

    static void copyPage(View source, View target) {
        Media media = PAGES.get(source);
        if (media != null && media.tv) PAGES.put(target, media);
    }

    static Media forItem(View item, Object model) {
        ViewParent p = item.getParent();
        while (p instanceof View) {
            Media m = PAGES.get((View)p);
            if (m != null && m.tv) {
                Media episode=new Media(model);
                return m.same(episode)?new Media(m,episode):m;
            }
            p = p.getParent();
        }
        return new Media(model);
    }

    static Future<?> hero(Runnable action) { return HERO.submit(action); }
    static Future<?> episode(Runnable action) { return EPISODES.submit(action); }
    static void cancelEpisode(Future<?> task) { ArtworkQueue81.cancel(task); }
    // Only the actual details page, not every list item. The same single-flight
    // resolver serves the logo and backdrop, so this cannot duplicate a request.
    static synchronized void warmPage(Context context,Media media){
        if(media==null||!media.valid())return;
        if(!Preferences84.enabled(context,Preferences84.Option.SHOW_BACKDROP)&&!Preferences84.enabled(context,Preferences84.Option.SHOW_LOGO)&&!Preferences84.enabled(context,Preferences84.Option.SHOW_STILLS))return;
        String key=media.identityKey();
        if(key.equals(warmKey)&&warmTask!=null&&!warmTask.isDone())return;
        ArtworkQueue81.cancel(warmTask);warmKey=key;
        Context app=context.getApplicationContext();
        warmTask=WARM.submit(()->{
            if(ArtworkQueue81.cancelled())return;
            long start=android.os.SystemClock.elapsedRealtime();
            try {
                JSONObject found=resolve(app,media,true);
                if(found!=null&&!ArtworkQueue81.cancelled())
                    artworkRequestUi(app,detailRoute(found.optString("type"),found.optLong("id")),DETAIL_TTL,x->!backdrop(x).isEmpty()||hasLogo(x));
                CrashLog.note("Stage81 prefetch "+(android.os.SystemClock.elapsedRealtime()-start)+"ms");
            }catch(Exception ignored){}
        });
    }

    static String field(Object o, String name) {
        if (o == null) return "";
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(o);
            return v == null ? "" : String.valueOf(v).trim();
        } catch (NoSuchFieldException absent) {} catch (Throwable e) { return ""; }
        return "";
    }
    static int number(String value) { try { return Integer.parseInt(value); } catch (Exception e) { return 0; } }
    static String first(String... values) { for (String v : values) if (v != null && !v.trim().isEmpty()) return v; return ""; }
    static String norm(String s) { return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", ""); }
    private static String enc(String s) throws Exception { return URLEncoder.encode(s, "UTF-8"); }
    private static String path(JSONObject o, String field) {
        String v = o == null ? "" : o.optString(field, "");
        return v.startsWith("/") && v.length() > 1 ? v : "";
    }
    private static JSONObject id(String type, long id) throws Exception {
        return new JSONObject().put("type", type).put("id", id);
    }
    private static JSONObject findResult(JSONObject j, boolean tv) throws Exception {
        JSONArray list = j.optJSONArray(tv ? "tv_results" : "movie_results");
        if (list != null && list.length() == 1) {
            JSONObject row = list.optJSONObject(0);
            long id = row == null ? 0 : row.optLong("id", 0);
            if (id > 0) return id(tv ? "tv" : "movie", id);
        }
        if (tv) {
            list = j.optJSONArray("tv_episode_results");
            long found = 0;
            if (list != null) for (int i=0;i<list.length();i++) {
                JSONObject row = list.optJSONObject(i);
                long sid = row == null ? 0 : row.optLong("show_id", 0);
                if (sid <= 0) continue;
                if (found != 0 && found != sid) return null;
                found = sid;
            }
            if (found > 0) return id("tv", found);
        }
        return null;
    }

    // Match accent and punctuation variants, without accepting a merely similar title.
    private static String matchNorm(String value) {
        return norm(java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFKD)
                .replaceAll("\\p{M}+", ""));
    }
    private static boolean nameMatches(Media m, String value) {
        String n = matchNorm(value);
        if (n.isEmpty()) return false;
        for (String candidate : m.aliases) if (n.equals(matchNorm(candidate))) return true;
        return false;
    }
    private static boolean yearMatches(Media m, JSONObject row) {
        String date = row.optString(m.tv ? "first_air_date" : "release_date", "");
        return m.year.isEmpty() || date.startsWith(m.year + "-");
    }
    private static boolean titleMatches(Media m, JSONObject row) {
        return nameMatches(m, row.optString(m.tv ? "name" : "title", ""))
                || nameMatches(m, row.optString(m.tv ? "original_name" : "original_title", ""));
    }
    private static LinkedHashSet<String> queryNames(Media m) {
        LinkedHashSet<String> queries = new LinkedHashSet<>(m.aliases);
        for (String q : m.aliases) {
            String cleaned = java.text.Normalizer.normalize(q,java.text.Normalizer.Form.NFKC)
                    .replaceAll("['’‘ʼ]", "")
                    .replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
            if (!cleaned.isEmpty()) queries.add(cleaned);
        }
        return queries;
    }
    private static boolean aliasMatches(Media m, JSONObject listing) {
        JSONArray rows = listing.optJSONArray(m.tv ? "results" : "titles");
        if (rows == null) return false;
        for (int i=0;i<rows.length();i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row != null && nameMatches(m,row.optString("title",""))) return true;
        }
        return false;
    }

    /** A localized title can be in translations instead of alternative_titles. */
    private static boolean translationMatches(Media m, JSONObject listing) {
        JSONArray rows = listing.optJSONArray("translations");
        if (rows == null) return false;
        for (int i=0;i<rows.length();i++) {
            JSONObject row=rows.optJSONObject(i);
            JSONObject data=row==null?null:row.optJSONObject("data");
            if (data != null && nameMatches(m,data.optString(m.tv?"name":"title",""))) return true;
        }
        return false;
    }
    private static int releaseYear(Media m, JSONObject row) {
        String date = row.optString(m.tv ? "first_air_date" : "release_date","");
        Matcher y=YEAR.matcher(date);
        return y.find()?number(y.group()):0;
    }
    private static boolean distinctive(Media m) {
        // Do not relax dates for very short or generic titles.
        for(String n:m.aliases) if(matchNorm(n).length()>=12) return true;
        return false;
    }
    private static boolean yearNear(Media m, JSONObject row) {
        int expected=number(m.year), actual=releaseYear(m,row);
        return expected>0 && actual>0 && Math.abs(expected-actual)<=1;
    }
    private static String language(String q) {
        for(int i=0;i<q.length();i++) {
            char c=q.charAt(i);
            if(c>=0x0600 && c<=0x08ff) return "ar";
        }
        return "en-US";
    }
    interface Lookup { JSONObject get(String route,long ttl) throws Exception; }
    static final class Resolution {
        final JSONObject identity;
        final String method;
        final boolean incomplete;
        Resolution(JSONObject i,String m,boolean e) { identity=i; method=m; incomplete=e; }
    }
    private static Resolution resolved(Media m,long n,String method) throws Exception {
        return new Resolution(id(m.tv?"tv":"movie",n),method,false);
    }
    /** Pure lookup policy, shared by runtime and deterministic response fixtures. */
    static Resolution resolveUncached(Media m,Lookup lookup) throws Exception {
        boolean incomplete=false;
        for(String external:m.imdbIds) try {
            JSONObject found=findResult(lookup.get("/find/"+external+"?external_source=imdb_id",10*60*1000L),m.tv);
            if(found!=null) return new Resolution(found,"IMDb",false);
        } catch(Exception ignored) { incomplete=true; }

        String type=m.tv?"tv":"movie";
        // The release-year filter makes broad titles cheaper and distinguishes remakes.
        if(!m.year.isEmpty() && !m.title.isEmpty()) try {
            String route="/search/"+type+"?query="+enc(m.title)+"&language="+language(m.title)
                    +(m.tv?"&first_air_date_year=":"&year=")+m.year;
            JSONObject response=lookup.get(route,10*60*1000L);
            JSONArray rows=response.optJSONArray("results");
            LinkedHashSet<Long> matches=new LinkedHashSet<>();
            if(rows!=null && response.optInt("total_results",rows.length())<=rows.length()) {
                for(int i=0;i<rows.length();i++) {
                    JSONObject row=rows.optJSONObject(i);
                    if(row!=null && yearMatches(m,row) && titleMatches(m,row) && row.optLong("id",0)>0)
                        matches.add(row.optLong("id",0));
                }
                if(matches.size()==1) return resolved(m,matches.iterator().next(),"title/year filter");
                if(matches.size()>1) return new Resolution(null,"ambiguous",incomplete);
            }
        } catch(Exception ignored){ incomplete=true; }
        LinkedHashMap<Long,JSONObject> candidates=new LinkedHashMap<>();
        LinkedHashSet<Long> direct=new LinkedHashSet<>(), exactYear=new LinkedHashSet<>();
        int attempts=0;
        boolean truncated=false;
        for(String q:queryNames(m)) {
            if(++attempts>6) { truncated=true; break; }
            try {
                JSONObject response=lookup.get("/search/"+type+"?query="+enc(q)+"&language="+language(q),10*60*1000L);
                JSONArray rows=response.optJSONArray("results");
                int total=response.optInt("total_results",rows==null?0:rows.length());
                if(rows!=null && total>rows.length()) truncated=true;
                if(rows!=null) for(int i=0;i<rows.length();i++) {
                    JSONObject row=rows.optJSONObject(i);
                    if(row==null) continue;
                    long n=row.optLong("id",0);
                    if(n<=0) continue;
                    candidates.put(n,row);
                    if(titleMatches(m,row)) {
                        direct.add(n);
                        if(yearMatches(m,row)) exactYear.add(n);
                    }
                }
                // Exact same title/year is the fast path; multiple same-year matches
                // are not broken by popularity. Unknown year requires more checking.
                if(exactYear.size()==1 && !m.year.isEmpty() && !truncated)
                    return resolved(m,exactYear.iterator().next(),"title/year");
                if(exactYear.size()>1) return new Resolution(null,"ambiguous",incomplete);
            } catch(Exception ignored){ incomplete=true; }
        }
        if(exactYear.size()==1 && !truncated && (!m.year.isEmpty() || (!incomplete && direct.size()==1)))
            return resolved(m,exactYear.iterator().next(),"exact title");

        // Alternative/localized titles are authoritative matching evidence. Limit
        // lookups to a small candidate set, and never accept a partial candidate scan.
        LinkedHashSet<Long> verified=new LinkedHashSet<>(direct);
        LinkedHashSet<Long> aliasYear=new LinkedHashSet<>();
        ArrayList<Long> eligible=new ArrayList<>();
        for(Map.Entry<Long,JSONObject> entry:candidates.entrySet())
            if(yearMatches(m,entry.getValue()) || yearNear(m,entry.getValue()))
                if(!direct.contains(entry.getKey())) eligible.add(entry.getKey());
        boolean complete=eligible.size()<=5 && !truncated;
        if(complete) for(Long n:eligible) {
            try {
                JSONObject titles=lookup.get("/"+type+"/"+n+"/alternative_titles",3*HOUR);
                boolean match=aliasMatches(m,titles);
                if(!match) match=translationMatches(m,lookup.get("/"+type+"/"+n+"/translations",3*HOUR));
                if(match) {
                    verified.add(n);
                    if(yearMatches(m,candidates.get(n))) aliasYear.add(n);
                }
            } catch(Exception ignored){ complete=false; incomplete=true; }
        }
        LinkedHashSet<Long> strict=new LinkedHashSet<>(exactYear);
        strict.addAll(aliasYear);
        if(complete && strict.size()==1) return resolved(m,strict.iterator().next(),"verified localized title/year");
        if(strict.size()>1 || verified.size()>1) return new Resolution(null,"ambiguous",incomplete);

        // Year values can differ around release boundaries; only a unique, distinctive
        // exact/verified name with a +/-1 year difference qualifies. Never guess if
        // search results are truncated, network requests failed, or names collide.
        if(complete && !incomplete && verified.size()==1 && distinctive(m)) {
            long n=verified.iterator().next();
            JSONObject row=candidates.get(n);
            if(yearNear(m,row)) return resolved(m,n,"unique title/near year");
            // A later-season episode may carry its own air year rather than the
            // series premiere. Verify the show's actual span and season count.
            if(m.tv && m.season>1 && releaseYear(m,row)>0 && number(m.year)>releaseYear(m,row)) try {
                JSONObject detail=lookup.get("/tv/"+n+"?language=en-US",3*HOUR);
                Matcher end=YEAR.matcher(detail.optString("last_air_date",""));
                if(end.find() && number(m.year)<=number(end.group())
                        && detail.optInt("number_of_seasons",0)>=m.season)
                    return resolved(m,n,"series air span");
            } catch(Exception ignored){ incomplete=true; }
        }
        return new Resolution(null,"no unambiguous match",incomplete);
    }

    private static JSONObject resolve(Context c, Media m) throws Exception {return resolve(c,m,false);}
    private static JSONObject resolve(Context c, Media m,boolean heroFirst) throws Exception {
        if(m==null || !m.valid()) return null;
        String key=m.identityKey(), missKey=key+"|"+m.imdbIds;
        JSONObject cached=read(c,key,30*24*HOUR);
        if(cached!=null) { CrashLog.note("Stage73 identity local"); return cached; }
        Long missed=RESOLVE_MISSES.get(missKey);
        if(missed!=null && missed>System.currentTimeMillis()) return null;
        return once(key,()->{
            JSONObject again=read(c,key,30*24*HOUR);
            if(again!=null) return again;
            Long recent=RESOLVE_MISSES.get(missKey);
            if(recent!=null && recent>System.currentTimeMillis()) return null;
            if(TmdbRemote70.enabled()) try {
                long started=android.os.SystemClock.elapsedRealtime();
                JSONObject bundle=TmdbRemote70.bundle(m,heroFirst);
                JSONObject identity=bundle.optJSONObject("identity");
                if(identity!=null && (m.tv?"tv":"movie").equals(identity.optString("type"))
                        && identity.optLong("id",0)>0) {
                    String type=identity.optString("type"); long n=identity.optLong("id");
                    JSONObject d=bundle.optJSONObject("detail"), season=bundle.optJSONObject("season");
                    if(d!=null && d.optLong("id",0)==n)
                        save(c,"json|"+detailRoute(type,n),d);
                    if(m.tv && m.season>0 && season!=null && season.optInt("season_number",-1)==m.season)
                        save(c,"json|"+seasonRoute(n,m.season),season);
                    save(c,key,identity); RESOLVE_MISSES.remove(missKey);
                    log(c,"Stage70 bundle "+(android.os.SystemClock.elapsedRealtime()-started)+"ms");
                    CrashLog.note("Stage81 "+(heroFirst?"hero-first":"full")+" identity/detail ready"); return identity;
                }
            } catch(TmdbRemote70.Failure unavailable) {
                // Respect explicit quota failure; never multiply requests for this title.
                if(unavailable.status==429) throw unavailable;
            } catch(Exception ignored) { /* local/native fallback remains available */ }
            // One failed lookup stops further network attempts for THIS resolution,
            // not for other titles. The existing exact matching rules are unchanged.
            final boolean[] failed={false};
            Resolution result=resolveUncached(m,(route,ttl)->{
                if(failed[0]) {
                    JSONObject local=read(c,"json|"+route,ttl);
                    if(local!=null)return local;
                    throw new IOException("resolution interrupted");
                }
                try { return request(c,route,ttl); }
                catch(Exception e) { failed[0]=true; throw e; }
            });
            JSONObject found=result.identity;
            if(found!=null) {
                save(c,key,found);
                RESOLVE_MISSES.remove(missKey);
            } else if(result.incomplete || failed[0]) {
                // A transport failure is not evidence that an artwork is absent.
                // Exact request cooldown handles retries, not a negative identity.
                throw new IOException("resolution incomplete");
            } else RESOLVE_MISSES.put(missKey,System.currentTimeMillis()+120000L);
            log(c,"resolve "+m.title+" ("+m.year+", "+(m.tv?"TV":"movie")+") -> "+
                    (found==null?result.method+(result.incomplete?" (lookup incomplete)":""):
                    found.optString("type")+"/"+found.optLong("id")+" ["+result.method+"]"));
            return found;
        });
    }

    private static String detailRoute(String type,long id) {
        return "/"+type+"/"+id+"?append_to_response=images&include_image_language=ar,en,null&language=en-US";
    }
    private static String seasonRoute(long id,int season) {
        return "/tv/"+id+"/season/"+season+"?language=en-US";
    }
    private interface Usable81 {boolean test(JSONObject data);}
    private static final class Metadata81 {
        final JSONObject data;final boolean stale;
        Metadata81(JSONObject d,boolean s){data=d;stale=s;}
    }
    private static boolean hasLogo(JSONObject data){
        JSONObject images=data==null?null:data.optJSONObject("images");
        JSONArray rows=images==null?null:images.optJSONArray("logos");
        if(rows!=null)for(int i=0;i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&("ar".equals(row.optString("iso_639_1"))||"en".equals(row.optString("iso_639_1")))&&!path(row,"file_path").isEmpty())return true;
        }
        return false;
    }
    private static String stillPath(JSONObject data,int episode){
        JSONArray rows=data==null?null:data.optJSONArray("episodes");
        if(rows!=null)for(int i=0;i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&row.optInt("episode_number",-1)==episode)return path(row,"still_path");
        }
        return "";
    }
    private static Metadata81 artworkRequestUi(Context c,String route,long ttl,Usable81 usable)throws Exception{
        String key="json|"+route;
        JSONObject fresh=read(c,key,ttl);
        if(fresh!=null)return new Metadata81(fresh,false);
        JSONObject old=read(c,key,STALE_ARTWORK);
        if(old!=null&&usable.test(old)){
            if(REFRESHING.add(route)){
                Context app=c.getApplicationContext();
                Future<?> refresh=REFRESH.submit(()->{
                    try{request(app,route,ttl);}catch(Exception ignored){}finally{REFRESHING.remove(route);}
                });
                if(refresh==null)REFRESHING.remove(route);
            }
            CrashLog.note("Stage81 stale artwork served");
            return new Metadata81(old,true);
        }
        try{return new Metadata81(request(c,route,ttl),false);}
        catch(Exception e){if(old!=null&&usable.test(old))return new Metadata81(old,true);throw e;}
    }
    private static Metadata81 detailUi(Context c,Media m,Usable81 usable)throws Exception{
        JSONObject id=resolve(c,m,true);
        if(id==null||ArtworkQueue81.cancelled())return new Metadata81(null,false);
        return artworkRequestUi(c,detailRoute(id.optString("type"),id.optLong("id")),DETAIL_TTL,usable);
    }
    private static String backdrop(JSONObject d) {
        if (d == null) return "";
        String p = path(d,"backdrop_path");
        if (!p.isEmpty()) return p;
        JSONObject images = d.optJSONObject("images");
        JSONArray rows = images == null ? null : images.optJSONArray("backdrops");
        if (rows != null) for (int i=0;i<rows.length();i++) {
            p = path(rows.optJSONObject(i),"file_path");
            if (!p.isEmpty()) return p;
        }
        return "";
    }

    static final class Artwork {
        final Bitmap bitmap;
        final boolean retry;
        Artwork(Bitmap bitmap,boolean retry) { this.bitmap=bitmap; this.retry=retry; }
    }
    static Artwork heroImage(Context c, Media m) throws Exception {
        String p = "";boolean retry=false;
        try { if(Preferences84.enabled(c,Preferences84.Option.SHOW_BACKDROP)){Metadata81 d=detailUi(c,m,x->!backdrop(x).isEmpty());p=backdrop(d.data);retry=d.stale;} }
        catch (Exception e) { retry=true; log(c,"hero lookup: "+e.getClass().getSimpleName()); }
        if(ArtworkQueue81.cancelled())return new Artwork(null,false);
        if(!p.isEmpty())try { Bitmap b=image(c,CDN+"w1280"+p,1280);if(b!=null)return new Artwork(b,retry);retry=true; }
        catch(Exception ignored){retry=true;}
        if(ArtworkQueue81.cancelled())return new Artwork(null,false);
        if(m!=null&&(m.poster.startsWith("https://")||m.poster.startsWith("http://")))
            try{return new Artwork(image(c,m.poster,1280),retry);}catch(Exception ignored){retry=true;}
        return new Artwork(null,retry);
    }
    static Artwork logo(Context c, Media m) throws Exception {
        if(!Preferences84.enabled(c,Preferences84.Option.SHOW_LOGO))return new Artwork(null,false);
        Metadata81 d=detailUi(c,m,TmdbImages::hasLogo);
        JSONObject images=d.data==null?null:d.data.optJSONObject("images");
        JSONArray logos=images==null?null:images.optJSONArray("logos");
        if(logos==null||ArtworkQueue81.cancelled())return new Artwork(null,false);
        boolean failed=false;
        for(String language:Preferences84.get(c,Preferences84.Option.LOGO_LANGUAGE)==1?new String[]{"en","ar"}:new String[]{"ar","en"})for(int i=0;i<logos.length();i++){
            if(ArtworkQueue81.cancelled())return new Artwork(null,false);
            JSONObject row=logos.optJSONObject(i);
            if(row==null||!language.equals(row.optString("iso_639_1","")))continue;
            String p=path(row,"file_path");
            if(p.endsWith(".svg"))p=p.substring(0,p.length()-4)+".png";
            if(p.isEmpty())continue;
            try{Bitmap b=image(c,CDN+"w500"+p,700);if(b!=null)return new Artwork(b,d.stale);failed=true;}
            catch(Exception ignored){failed=true;}
        }
        if(failed)throw new IOException("logo image unavailable");
        log(c,"logo absent: "+m.title);return new Artwork(null,d.stale);
    }
    static Artwork still(Context c, Media m,int season,int episode)throws Exception{
        if(!Preferences84.enabled(c,Preferences84.Option.SHOW_STILLS))return new Artwork(null,false);
        JSONObject id=resolve(c,m,true);
        if(id==null||ArtworkQueue81.cancelled())return new Artwork(null,false);
        String p="";boolean retry=false;
        if("tv".equals(id.optString("type")))try{
            Metadata81 d=artworkRequestUi(c,seasonRoute(id.optLong("id"),season),SEASON_TTL,x->!stillPath(x,episode).isEmpty());
            p=stillPath(d.data,episode);retry=d.stale;
        }catch(Exception e){retry=true;log(c,"season "+season+": "+e.getClass().getSimpleName());}
        if(ArtworkQueue81.cancelled())return new Artwork(null,false);
        if(!p.isEmpty()){
            try{Bitmap b=image(c,CDN+"w780"+p,780);if(b!=null)return new Artwork(b,retry);}catch(Exception ignored){}
            if(ArtworkQueue81.cancelled())return new Artwork(null,false);
            try{Bitmap b=image(c,CDN+"original"+p,780);if(b!=null)return new Artwork(b,retry);}catch(Exception ignored){}
            retry=true;
        }
        Metadata81 d=detailUi(c,m,x->!backdrop(x).isEmpty());p=backdrop(d.data);
        return new Artwork(p.isEmpty()||ArtworkQueue81.cancelled()?null:image(c,CDN+"w780"+p,780),retry||d.stale);
    }

    /** Home shelf only: read already-verified identity/metadata. No resolve(), no D1/API
     * lookup or refresh. Reuse the normal CDN image and disk/memory cache, not downloads art. */
    static Bitmap shelfArtwork97(Context c,Media m,int season,int episode)throws Exception {
        if(m==null||!m.valid()||ArtworkQueue81.cancelled())return null;
        JSONObject id=read(c,m.identityKey(),30*24*HOUR);
        if(id==null||!(m.tv?"tv":"movie").equals(id.optString("type"))||id.optLong("id")<=0)return null;
        long n=id.optLong("id");
        if(m.tv&&season>0&&episode>0&&Preferences84.enabled(c,Preferences84.Option.SHOW_STILLS)){
            JSONObject data=read(c,"json|"+seasonRoute(n,season),STALE_ARTWORK);
            if(data!=null&&data.optInt("season_number",-1)==season){
                String p=stillPath(data,episode);
                if(!p.isEmpty()){
                    try{Bitmap b=image(c,CDN+"w780"+p,780);if(b!=null)return b;}catch(Exception ignored){}
                    if(!ArtworkQueue81.cancelled())try{Bitmap b=image(c,CDN+"original"+p,780);if(b!=null)return b;}catch(Exception ignored){}
                }
            }
        }
        if(ArtworkQueue81.cancelled()||!Preferences84.enabled(c,Preferences84.Option.SHOW_BACKDROP))return null;
        JSONObject data=read(c,"json|"+detailRoute(id.optString("type"),n),STALE_ARTWORK);
        if(data==null||data.optLong("id")!=n)return null;
        String p=backdrop(data);
        return p.isEmpty()?null:image(c,CDN+"w1280"+p,1280);
    }

    // Downloads artwork must be a real low-resolution still, never a backdrop.
    static byte[] downloadStill65(Context c,Media m,int season,int episode)throws Exception {
        JSONObject id=resolve(c,m);
        if(id==null||!"tv".equals(id.optString("type"))||season<0||episode<=0)return null;
        JSONObject data=request(c,"/tv/"+id.optLong("id")+"/season/"+season+"?language=en-US",3*HOUR);
        JSONArray rows=data==null?null:data.optJSONArray("episodes");
        if(rows!=null)for(int i=0;i<rows.length();i++){
            JSONObject row=rows.optJSONObject(i);
            if(row!=null&&row.optInt("episode_number",-1)==episode){
                String p=path(row,"still_path");return p.isEmpty()?null:bytes(CDN+"w300"+p,512*1024);
            }
        }
        return null;
    }

    static long imageCacheSize86(Context c){
        try{File[] files=c.getCacheDir().listFiles((dir,name)->name.matches("tmdb34_[0-9a-f]{64}"));
        long bytes=0;if(files!=null)for(File file:files)if(file.isFile())bytes+=file.length();return bytes;}catch(Throwable e){return -1;}
    }
    static synchronized int clearImages86(Context c){
        MEMORY.evictAll();File[] files=c.getCacheDir().listFiles((dir,name)->name.matches("tmdb34_[0-9a-f]{64}"));
        int removed=0;if(files!=null)for(File file:files)if(file.isFile()&&file.delete())removed++;return removed;
    }
    static String recentTitle86(){Media m=recentDetails86;return m==null?"":first(m.alt,m.title);}
    static String recentToken86(){Media m=recentDetails86;return m==null?"":m.identityKey();}
    static synchronized boolean refreshRecent86(Context c,String shownToken){
        Media m=recentDetails86;if(m==null||!m.valid()||!m.identityKey().equals(shownToken))return false;
        JSONObject identity=read(c,m.identityKey(),30*24*HOUR);
        if(identity==null)return false;
        long id=identity.optLong("id",0);String type=identity.optString("type");
        if(id<=0||!(m.tv?"tv":"movie").equals(type))return false;
        String detail="json|"+detailRoute(type,id),seasonPrefix="json|/tv/"+id+"/season/";
        SharedPreferences p=prefs(c);SharedPreferences.Editor edit=p.edit();edit.remove(detail);
        if(m.tv)for(String key:p.getAll().keySet())if(key.startsWith(seasonPrefix))edit.remove(key);
        edit.apply();
        return true;
    }
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS,0); }
    private static JSONObject read(Context c,String key,long age) {
        try {
            String v=prefs(c).getString(key,null);
            if(v==null) return null;
            int split=v.indexOf('|');
            if(split<1 || System.currentTimeMillis()-Long.parseLong(v.substring(0,split))>age) return null;
            return new JSONObject(v.substring(split+1));
        } catch(Exception ignored) { return null; }
    }
    private static synchronized void save(Context c,String k,JSONObject j) {
        prefs(c).edit().putString(k,System.currentTimeMillis()+"|"+j).apply();
        trimMetadata(c);
    }
    // Only our metadata prefs. Never touch native Cinemana or persistent downloads art.
    private static void trimMetadata(Context c) {
        long now=System.currentTimeMillis(), next=PREF_TRIM.get();
        if(now<next||!PREF_TRIM.compareAndSet(next,now+60000L))return;
        SharedPreferences p=prefs(c);
        ArrayList<Map.Entry<String,?>> entries=new ArrayList<>(p.getAll().entrySet());
        long total=0; SharedPreferences.Editor edit=p.edit();
        ArrayList<Map.Entry<String,?>> retained=new ArrayList<>();
        for(Map.Entry<String,?> e:entries){
            if(!(e.getValue() instanceof String))continue;
            if(!e.getKey().startsWith("json|")&&!e.getKey().startsWith("id44|"))continue;
            String v=(String)e.getValue();
            long timestamp=timestamp(v);
            long maxAge=e.getKey().startsWith("id44|")?30*24*HOUR:STALE_ARTWORK;
            if(timestamp<=0||now-timestamp>maxAge){edit.remove(e.getKey());continue;}
            total+=2L*(e.getKey().length()+v.length());retained.add(e);
        }
        // Bound metadata independently of the existing 128 MiB encoded image cache.
        if(total>8L*1024*1024||retained.size()>2500){
            retained.sort(Comparator.comparingLong(e->timestamp((String)e.getValue())));
            int left=retained.size();
            for(Map.Entry<String,?> e:retained){
                if(total<=6L*1024*1024&&left<=2000)break;
                edit.remove(e.getKey());total-=2L*(e.getKey().length()+((String)e.getValue()).length());left--;
            }
        }
        edit.apply();
    }
    private static long timestamp(String v){
        try{return Long.parseLong(v.substring(0,v.indexOf('|')));}catch(Exception e){return 0;}
    }
    private static JSONObject request(Context c,String route,long ttl) throws Exception {
        String k="json|"+route;
        JSONObject cached=read(c,k,ttl);
        if(cached!=null) return cached;
        return once(k,()->{
            JSONObject a=read(c,k,ttl);
            if(a!=null) return a;
            long started=android.os.SystemClock.elapsedRealtime();
            JSONObject j=TmdbRemote70.lookup(route);
            save(c,k,j);
            log(c,"Stage70 metadata "+(android.os.SystemClock.elapsedRealtime()-started)+"ms");
            return j;
        });
    }
    @SuppressWarnings("unchecked")
    private static <T> T once(String k,Callable<T> call) throws Exception {
        FutureTask<Object> mine=new FutureTask<>(()->call.call());
        FutureTask<Object> existing=IN_FLIGHT.putIfAbsent(k,mine);
        try {
            if(existing==null) { mine.run(); return (T)mine.get(); }
            return (T)existing.get();
        } finally { if(existing==null) IN_FLIGHT.remove(k,mine); }
    }
    private static Bitmap image(Context c,String url,int width) throws Exception {
        long startedLocal=android.os.SystemClock.elapsedRealtime();
        String k="img|"+url;
        Bitmap mem=MEMORY.get(k);
        if(mem!=null) { CrashLog.note("Stage73 image memory "+(android.os.SystemClock.elapsedRealtime()-startedLocal)+"ms"); return mem; }
        return once(k,()->{
            Bitmap a=MEMORY.get(k);
            if(a!=null) return a;
            byte[] hash=MessageDigest.getInstance("SHA-256").digest(url.getBytes("UTF-8"));
            StringBuilder name=new StringBuilder("tmdb34_");
            for(byte x:hash) name.append(String.format(Locale.ROOT,"%02x",x&255));
            File f=new File(c.getCacheDir(),name.toString());
            if(f.isFile()) {
                a=decode(f,width);
                if(a!=null) { f.setLastModified(System.currentTimeMillis()); MEMORY.put(k,a); CrashLog.note("Stage73 image disk "+(android.os.SystemClock.elapsedRealtime()-startedLocal)+"ms"); return a; }
                f.delete();
            }
            File tmp=File.createTempFile("tmdb34tmp_",".part",c.getCacheDir());
            try {
                long started=android.os.SystemClock.elapsedRealtime();
                byte[] data=bytes(url,12*1024*1024);
                log(c,"Stage70 image "+(android.os.SystemClock.elapsedRealtime()-started)+"ms "+data.length+"B");
                try(FileOutputStream out=new FileOutputStream(tmp)) { out.write(data); }
                long decodeStart=android.os.SystemClock.elapsedRealtime();
                a=decode(tmp,width);
                CrashLog.note("Stage81 image decode "+(android.os.SystemClock.elapsedRealtime()-decodeStart)+"ms");
                if(a!=null) {
                    tmp.renameTo(f); MEMORY.put(k,a); trim(c);
                }
                return a;
            } finally { tmp.delete(); }
        });
    }
    private static Bitmap decode(File f,int width) {
        BitmapFactory.Options o=new BitmapFactory.Options();
        o.inJustDecodeBounds=true; BitmapFactory.decodeFile(f.getPath(),o);
        if(o.outWidth<=0 || o.outHeight<=0) return null;
        int n=1; while(o.outWidth/n>width*2 || o.outHeight/n>width*2) n*=2;
        o.inSampleSize=n; o.inJustDecodeBounds=false;
        return BitmapFactory.decodeFile(f.getPath(),o);
    }
    private static synchronized void trim(Context c) {
        File[] files=c.getCacheDir().listFiles((dir,name)->name.startsWith("tmdb34_"));
        if(files==null) return;
        long total=0; for(File f:files) total+=f.length();
        if(total<=128L*1024*1024) return;
        Arrays.sort(files,Comparator.comparingLong(File::lastModified));
        for(File f:files) { long length=f.length(); if(f.delete()) total-=length; if(total<=100L*1024*1024) break; }
    }
    private static byte[] bytes(String url,int max) throws Exception {return bytes(url,max,5000,8000);}
    static final class HttpStatus extends IOException {
        final int status;
        HttpStatus(int status) { super("HTTP "+status); this.status=status; }
    }
    static byte[] bytes(String url,int max,int connectTimeout,int readTimeout) throws Exception {
        HttpURLConnection conn=(HttpURLConnection)new URL(url).openConnection();
        conn.setConnectTimeout(connectTimeout); conn.setReadTimeout(readTimeout);
        try {
            int status=conn.getResponseCode();
            if(status!=200) throw new HttpStatus(status);
            if(conn.getContentLength()>max) throw new IOException("response too large");
            try(InputStream in=conn.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
                byte[] b=new byte[8192]; int n;
                while((n=in.read(b))!=-1) { if(out.size()+n>max) throw new IOException("response too large"); out.write(b,0,n); }
                return out.toByteArray();
            }
        } finally { conn.disconnect(); }
    }
    static void log(Context c,String s) { try { CrashLog.note("TMDb34: "+s); } catch(Throwable ignored) {} }
}
