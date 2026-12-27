package app.morphe.extension.chmate;

import java.io.IOException;
import java.net.URI;
import java.util.*;
import java.util.regex.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.safety.Safelist;

/** Independent public-page adapters. Native state and network I/O belong to the gateway. */
final class SiteBoardProtocol {
    static final String FUTABA_RANKING="https://futapo.futakuro.com/ranking/index.html";
    static final class Board {
        final String kind,url,host,path,thread;
        Board(String kind,String url,String host,String path,String thread){
            this.kind=kind;this.url=url;this.host=host;this.path=path;this.thread=thread;
        }
        String threadUrl(String id){
            if(!THREAD_NUMBER.matcher(id).matches())throw new IllegalArgumentException("Invalid thread");
            if(kind.equals("animanch"))return AnimanchProtocol.ORIGIN+"/board/"+id+"/";
            if(kind.equals("2ch2"))return "https://"+host+"/test/read.cgi/"+path+"/"+id+"/i";
            if(kind.equals("futaba"))return url+"res/"+id+".htm";
            if(kind.equals(TanukiProtocol.KIND))return TanukiProtocol.threadUrl(this,id);
            return "https://bakusai.com/thr_res/"+path+"tid="+id+"/";
        }
        String dataUrl(String id){
            if(!THREAD_NUMBER.matcher(id).matches())throw new IllegalArgumentException("Invalid thread");
            return kind.equals("2ch2")?"https://"+host+"/"+path+"/dat/"+id+".dat":threadUrl(id);
        }
        String indexUrl(){
            if(kind.equals(TanukiProtocol.KIND))return url+"i/";
            return kind.equals("futaba")?url+"futaba.php?mode=cat":url;
        }
        String replyFormUrl(String id){return kind.equals(TanukiProtocol.KIND)?threadUrl(id)+"1-":threadUrl(id);}
    }
    private static final Pattern THREAD_NUMBER = Pattern.compile("[1-9][0-9]{0,11}");
    private static final Pattern RESPONSE_COUNT = Pattern.compile("[0-9]{1,6}");
    private static final Pattern FORMATTED_COUNT = Pattern.compile("(?:[0-9]{1,6}|[0-9]{1,3}(?:,[0-9]{3}){1,2})");
    private static final Pattern BAKUSAI_COUNT = Pattern.compile("[0-9]{1,5}");
    private static final Pattern BAKUSAI_TITLE_COUNT = Pattern.compile("[｜|]([0-9]{1,5}|[0-9]{1,3}(?:,[0-9]{3})+)[ ]*レス[｜|]");
    private static final Pattern BAKUSAI_REPLY_DESKTOP = Pattern.compile("res([1-9][0-9]{0,5})");
    private static final Pattern BAKUSAI_REPLY_MOBILE = Pattern.compile("res([1-9][0-9]{0,5})_block");
    private static final Pattern FUTABA_REPLY_NUMBER = Pattern.compile("No\\.([1-9][0-9]{0,11})");
    private static final Pattern FUTABA_PLAIN_URL = Pattern.compile("https?://[^\\s<>\"']{1,512}");
    private static final Pattern FUTABA_MEDIA_PATH = Pattern.compile("/([a-zA-Z0-9_-]+)/(?:src|thumb)/[A-Za-z0-9_-]{1,100}\\.(?i:jpg|jpeg|png|gif|webp|webm|mp4)");
    private static final Pattern FUTABA_MIRROR = Pattern.compile("/(img|may)(/b/(?:futaba\\.(?:htm|php)|res/[1-9][0-9]{0,11}\\.htm)?)");
    private static final Pattern FUTABA_MIRROR_DAT = Pattern.compile("/(img|may)/b/dat/([1-9][0-9]{0,11})\\.dat");
    private static final Pattern FUTABA_MIRROR_READ = Pattern.compile("/test/read\\.cgi/(img|may)/b/([1-9][0-9]{0,11})(?:/[0-9ln-]*)?");
    private static final Pattern FUTABA_PATH = Pattern.compile("/([a-zA-Z0-9_-]+)/(?:futaba\\.(?:htm|php)|res/([1-9][0-9]{0,11})\\.htm)?");
    private static final Pattern BAKUSAI_PATH = Pattern.compile("/thr_(?:tl|res)/(acode=[0-9]{1,3}/ctgid=[0-9]{1,6}/bid=[0-9]{1,8}/)(?:tid=([1-9][0-9]{0,11})/)?(?:p=[1-9][0-9]{0,2}/)?(?:tp=[0-9]+/)?");
    private static final Pattern FUTABA_HOST = Pattern.compile("[a-z0-9-]+\\.2chan\\.net");
    private static final Pattern ANIMANCH_CATEGORY = Pattern.compile("/category[1-9][0-9]{0,3}/");

    static Board savedBoardAddress(String raw) throws IOException {
        final String prefix = "https://bakusai.com/thr_tl/";
        final String area = "acode=", category = "ctgid=", board = "bid=";
        if (raw.startsWith(prefix + area)) {
            int end = savedNumericSegment(raw, prefix.length() + area.length(), 3);
            if (end >= 0 && raw.startsWith(category, end)) {
                end = savedNumericSegment(raw, end + category.length(), 6);
                if (end >= 0 && raw.startsWith(board, end)
                        && savedNumericSegment(raw, end + board.length(), 8) == raw.length()) {
                    return new Board("bakusai", raw, "bakusai.com", raw.substring(prefix.length()), null);
                }
            }
        }
        return address(raw);
    }

    private static int savedNumericSegment(String raw, int start, int maxDigits) {
        int end = start;
        while (end < raw.length() && end - start < maxDigits) {
            char value = raw.charAt(end);
            if (value < '0' || value > '9') break;
            end++;
        }
        return end > start && end < raw.length() && raw.charAt(end) == '/' ? end + 1 : -1;
    }

    static Board address(String raw)throws IOException{
        try{
            URI u=URI.create(raw.trim());String host=u.getHost(),path=u.getRawPath();
            String tanukiBoard=TanukiProtocol.boardForHost(host);
            if(tanukiBoard!=null&&u.getUserInfo()==null&&u.getPort()==-1
                    &&("http".equalsIgnoreCase(u.getScheme())||"https".equalsIgnoreCase(u.getScheme()))){
                String thread=TanukiProtocol.threadId(path,tanukiBoard);
                if(thread!=null||path.matches("/"+tanukiBoard+"(?:/i)?/?")){
                    String canonicalHost=host.toLowerCase(Locale.ROOT);
                    return new Board(TanukiProtocol.KIND,"https://"+canonicalHost+"/"+tanukiBoard+"/",canonicalHost,tanukiBoard,thread);
                }
            }
            if("die-or.work".equalsIgnoreCase(host)&&u.getUserInfo()==null&&u.getPort()==-1
                    &&("http".equalsIgnoreCase(u.getScheme())||"https".equalsIgnoreCase(u.getScheme()))){
                Matcher mirror=FUTABA_MIRROR.matcher(path);
                if(mirror.matches())return address("https://"+mirror.group(1)+".2chan.net"+mirror.group(2)+(u.getRawQuery()==null?"":"?"+u.getRawQuery()));
                if(u.getRawQuery()==null){
                    Matcher dat=FUTABA_MIRROR_DAT.matcher(path);
                    Matcher read=FUTABA_MIRROR_READ.matcher(path);
                    Matcher thread=dat.matches()?dat:read.matches()?read:null;
                    if(thread!=null)return address("https://"+thread.group(1)+".2chan.net/b/res/"+thread.group(2)+".htm");
                }
            }
            if(!"https".equalsIgnoreCase(u.getScheme())||host==null||u.getUserInfo()!=null||u.getPort()!=-1)throw new IllegalArgumentException();
            host=host.toLowerCase(Locale.ROOT);
            if(FUTABA_RANKING.equals(u.toASCIIString()))
                return new Board("futaba",FUTABA_RANKING,host,"ranking",null);
            if(host.equals("bbs.animanch.com")&&u.getRawQuery()==null){
                String thread=AnimanchProtocol.threadId(raw.trim());if(!(path.equals("/")||ANIMANCH_CATEGORY.matcher(path).matches()||thread!=null))throw new IllegalArgumentException();
                String category=thread==null?path:"/";
                return new Board("animanch",AnimanchProtocol.ORIGIN+category,host,category,thread);
            }
            boolean twochQuery=u.getRawQuery()==null||u.getRawQuery().equals("guid=on");
            if(twochQuery&&((host.equals("v.2ch2.net")&&path.equals("/nohara/")
                    ||host.equals("b.2ch2.net")&&path.equals("/zatsudan/"))))
                return new Board("2ch2","https://"+host+path,host,path.substring(1,path.length()-1),null);
            if(twochQuery&&(host.equals("v.2ch2.net")||host.equals("b.2ch2.net"))){
                Matcher twoch=Pattern.compile("/test/read\\.cgi/(nohara|zatsudan)/([1-9][0-9]{0,11})(?:/(?:[0-9ln,-]*|i))?").matcher(path);
                if(twoch.matches()&&(host.equals("v.2ch2.net")&&twoch.group(1).equals("nohara")
                        ||host.equals("b.2ch2.net")&&twoch.group(1).equals("zatsudan")))
                    return new Board("2ch2","https://"+host+"/"+twoch.group(1)+"/",host,twoch.group(1),twoch.group(2));
                throw new IllegalArgumentException();
            }
            if(FUTABA_HOST.matcher(host).matches()){
                Matcher m=FUTABA_PATH.matcher(path);
                if(!m.matches())throw new IllegalArgumentException();
                if(u.getRawQuery()!=null&&!u.getRawQuery().equals("mode=cat"))throw new IllegalArgumentException();
                return new Board("futaba","https://"+host+"/"+m.group(1)+"/",host,m.group(1),m.group(2));
            }
            if(host.equals("bakusai.com")&&u.getRawQuery()==null){
                if(path.equals("/yamibaito/"))return new Board("bakusai","https://bakusai.com/yamibaito/",host,"yamibaito/",null);
                Matcher m=BAKUSAI_PATH.matcher(path);
                if(!m.matches())throw new IllegalArgumentException();
                return new Board("bakusai","https://bakusai.com/thr_tl/"+m.group(1),host,m.group(1),m.group(2));
            }
        }catch(RuntimeException invalid){/* Reject arbitrary URLs and encoded traversal. */}
        throw new IOException("爆サイ・ふたば・あにまん・雑談たぬき・たぬき（2ch2）のURLを指定してください");
    }
    /** Resolve legacy proxy URLs and compatible-board URLs for external use. */
    static String publicFutabaUrl(String raw){
        try{
            URI uri=URI.create(raw);
            String host=uri.getHost(),path=uri.getRawPath();
            if(host==null||path==null||uri.getRawUserInfo()!=null||uri.getPort()!=-1
                    ||!("http".equalsIgnoreCase(uri.getScheme())||"https".equalsIgnoreCase(uri.getScheme())))return raw;
            if("die-or.work".equalsIgnoreCase(host)){
                Board source=address(raw);
                if(futabaTag(source).isEmpty())return raw;
                return source.thread==null?source.url:source.threadUrl(source.thread);
            }
            if(!host.matches("(?:img|may)\\.2chan\\.net")||uri.getRawQuery()!=null)return raw;
            Matcher thread=Pattern.compile("/test/read\\.cgi/b/([1-9][0-9]{0,11})(?:/[0-9ln-]*)?").matcher(path);
            if(thread.matches())return "https://"+host+"/b/res/"+SiteThreadIds.source(thread.group(1))+".htm";
        }catch(IOException|IllegalArgumentException invalid){/* Preserve other URLs. */}
        return raw;
    }
    static String futabaTag(Board board){
        return board.kind.equals("futaba")&&board.path.equals("b")?
                board.host.equals("img.2chan.net")?"(img)":board.host.equals("may.2chan.net")?"(may)":"":"";
    }
    static String futabaTitle(Board board,String text){
        String tag=futabaTag(board);
        return tag.isEmpty()||text.endsWith(tag)?text:text+" "+tag;
    }
    static String catalogueCookies(URI address,String cookies){
        String query=address.getRawQuery();
        String host=address.getHost();
        if((!"may.2chan.net".equals(host)&&!"img.2chan.net".equals(host))||!"/b/futaba.php".equals(address.getRawPath())
                ||!("mode=cat".equals(query)||"mode=cat&sort=3".equals(query)))return cookies;
        // Use the site's catalogue preference with the default grid and 100 title characters.
        StringBuilder header=new StringBuilder("cxyl=14x6x100x0x0");
        if(cookies!=null)for(String cookie:cookies.split(";")){
            String value=cookie.trim();
            int separator=value.indexOf('=');
            if(separator>0&&!"cxyl".equals(value.substring(0,separator).trim()))header.append("; ").append(value);
        }
        return header.toString();
    }
    static final class Topic {
        final String id,title;final int count;
        Topic(String id,String title,int count){this.id=id;this.title=title;this.count=count;}
    }
    static final class Entry {
        final String original,name,date,body;final List<String> media;
        Entry(String original,String name,String date,String body,List<String> media){this.original=original;this.name=name;this.date=date;this.body=body;this.media=Collections.unmodifiableList(new ArrayList<>(media));}
    }
    static final class ThreadPage {
        final String title;final List<Entry> entries;
        ThreadPage(String title,List<Entry> entries){this.title=title;this.entries=Collections.unmodifiableList(new ArrayList<>(entries));}
    }
    private static final Safelist SAFE=new Safelist().addTags("a","br","b","strong","i","em","s","del","blockquote","p","span")
            .addAttributes("a","href").addProtocols("a","href","http","https");
    static List<Topic> topics(Board board,String html)throws IOException{
        if(board.kind.equals(TanukiProtocol.KIND))return TanukiProtocol.topics(board,html);
        if(board.kind.equals("2ch2"))return twoch2Topics(html);
        if(board.kind.equals("animanch")){
            ArrayList<Topic> out=new ArrayList<>();
            for(AnimanchProtocol.Topic t:AnimanchProtocol.catalogue(html))out.add(new Topic(t.id,t.title,t.replies));return out;
        }
        return topics(board,Jsoup.parse(html,board.indexUrl()));
    }
    static List<Topic> topics(Board board,Document doc)throws IOException{
        LinkedHashMap<String,Topic> unique=new LinkedHashMap<>();
        if(board.kind.equals("futaba")){
            for(Element cell:doc.select("#cattable td")){
                Element link=cell.selectFirst("a[href]");if(link==null)continue;
                String id=threadIn(board,link.absUrl("href"));if(id==null)continue;
                Element count=null;for(Element candidate:cell.select("font"))if(RESPONSE_COUNT.matcher(candidate.text().trim()).matches()){count=candidate;break;}if(count==null)continue;
                String raw=count.text().trim();if(!RESPONSE_COUNT.matcher(raw).matches())continue;
                Element text=cell.selectFirst("small");String title=text==null?"No."+id:text.text().trim();
                if(title.isEmpty())title="No."+id;
                unique.putIfAbsent(id,new Topic(id,title,Integer.parseInt(raw)+1));
            }
        }else{
            for(Element link:doc.select("#threadListField a[href*=/thr_res/], .thr_list a[href*=/thr_res/], #thrListInner a[href*='/thr_res/']")){
                String id=threadIn(board,link.absUrl("href"));if(id==null||unique.containsKey(id))continue;
                Element heading=link.selectFirst(".imgbody .title, .ttTitle .title");
                boolean cards=heading!=null;
                String title=cards?(heading==null?"":heading.text()):link.hasAttr("title")?link.attr("title"):link.text();if(title.trim().isEmpty())continue;
                Element group=link.closest("li");if(group==null)group=link.closest("table");
                Element count=cards?link.selectFirst(".thrimg_comment_space + span, .thrlis_comment_space + span"):group==null?null:group.selectFirst(".comment_count_area > span:last-child");
                String raw=count==null?offerCount(link):count.text().trim();if(raw==null)continue;
                if(!FORMATTED_COUNT.matcher(raw).matches())continue;
                int replies=Integer.parseInt(raw.replace(",",""));if(replies>999999)continue;
                unique.put(id,new Topic(id,title.trim(),replies+1));
            }
        }
        if(unique.isEmpty()){
            Element offers=doc.selectFirst(".thr_list #thr_list3");
            if(offers!=null&&offers.select("a[href*=/thr_res/]").isEmpty()){
                if(!offers.select("a.yamibaito-link[href=/yamibaito/]").isEmpty())throw new IOException("元サイトの一覧は注意喚起ページへのリンクです。閲覧できる掲示板スレのリンクがありません");
                if(!offers.select("a[href^='https://recruit.bakusai.com/view/']").isEmpty())throw new IOException("元サイトの一覧は外部求人サイトの掲載情報です。閲覧できる掲示板スレのリンクがありません");
            }
            throw new IOException("対応するスレ一覧がありません（認証・一覧形式を確認してください）");
        }
        return new ArrayList<>(unique.values());
    }
    private static List<Topic> twoch2Topics(String subject)throws IOException{
        LinkedHashMap<String,Topic> unique=new LinkedHashMap<>();
        for(String line:subject.replace("\r","").split("\n")){
            if(line.isEmpty())continue;
            Matcher row=Pattern.compile("^([1-9][0-9]{0,11})\\.dat<>(.*)$").matcher(line);if(!row.matches())continue;
            String id=row.group(1),raw=row.group(2),title=raw;int count=1;
            Matcher suffix=Pattern.compile("^(.*) \\(([0-9]{1,6})\\)$").matcher(raw);
            if(suffix.matches()){title=suffix.group(1);count=Math.min(1000000,Integer.parseInt(suffix.group(2))+1);}
            title=Jsoup.parseBodyFragment(title).text().trim();if(title.isEmpty())continue;
            unique.putIfAbsent(id,new Topic(id,title,count));if(unique.size()>=1000)break;
        }
        if(unique.isEmpty())throw new IOException("2ch2のsubject.txt形式を確認できません");
        return new ArrayList<>(unique.values());
    }
    private static final Pattern OFFER_COUNT=Pattern.compile("^(?:(?:(?:[0-9]{4}/)?[0-9]{1,2}/[0-9]{1,2}\\s+[0-9]{1,2}:[0-9]{2}|[0-9]{1,4}(?:秒|分|時間|日)前|たった今)\\s*)?[（(]\\s*([0-9]{1,6}|[0-9]{1,3}(?:,[0-9]{3}){1,2})\\s*件\\s*[）)]$");
    static String webDestination(Board board,String html){
        return board.kind.equals("bakusai")?webDestination(board,Jsoup.parse(html,board.url)):null;
    }
    static String webDestination(Board board,Document doc){
        Element listing=doc.selectFirst(".thr_list #thr_list3");
        if(listing==null)return null;
        boolean warning=false;
        for(Element link:listing.select("a[href]")){
            String target=resolve(board.url,link.attr("href"));
            if(target!=null&&threadIn(board,target)!=null)return null;
            if("https://bakusai.com/yamibaito/".equals(target)&&link.hasClass("yamibaito-link"))warning=true;
        }
        return warning?"https://bakusai.com/yamibaito/":null;
    }
    /** Recruitment lists delimit each plain-text count with BR, rather than a table/LI row. */
    private static String offerCount(Element link){
        if(link.parent()==null||!link.parent().id().equals("thr_list3"))return null;
        StringBuilder tail=new StringBuilder();
        for(Node node=link.nextSibling();node!=null;node=node.nextSibling()){
            if(node instanceof Element){Element element=(Element)node;if(element.normalName().equals("br")||element.normalName().equals("a")||element.isBlock()||!element.select("a,br").isEmpty())break;tail.append(element.text());}
            else if(node instanceof TextNode)tail.append(((TextNode)node).getWholeText());
            if(tail.length()>160)return null;
        }
        Matcher match=OFFER_COUNT.matcher(tail.toString().replace('\u00a0',' ').trim());return match.matches()?match.group(1):null;
    }
    static ThreadPage thread(Board board,String id,String html)throws IOException{
        if(board.kind.equals("animanch")){
            AnimanchProtocol.Page page=AnimanchProtocol.thread(html,board.threadUrl(id));ArrayList<Entry> entries=new ArrayList<>();
            for(AnimanchProtocol.Reply r:page.replies)entries.add(new Entry(Integer.toString(r.number),r.name,r.date,r.html,r.images));
            return new ThreadPage(page.title,entries);
        }
        if(board.kind.equals("2ch2"))return twoch2Thread(id,html);
        Document doc=Jsoup.parse(html,board.threadUrl(id));doc.outputSettings().prettyPrint(false);
        return board.kind.equals("futaba")?futaba(board,id,doc):bakusai(board,id,doc);
    }
    private static ThreadPage twoch2Thread(String id,String dat)throws IOException{
        ArrayList<Entry> entries=new ArrayList<>();String title="";
        for(String line:dat.replace("\r","").split("\n")){
            if(line.isEmpty())continue;String[] fields=new String[5];int from=0;
            for(int n=0;n<4;n++){int end=line.indexOf("<>",from);if(end<0)throw new IOException("2ch2のDAT形式を確認できません");fields[n]=line.substring(from,end);from=end+2;}
            int end=line.indexOf("<>",from);fields[4]=end<0?line.substring(from):line.substring(from,end);
            if(entries.size()>=1000)throw new IOException("2ch2のDATが長すぎます");
            String name=Jsoup.parseBodyFragment(fields[0]).text(),date=Jsoup.parseBodyFragment(fields[2]).text();
            String body=Jsoup.clean(fields[3],"",SAFE,new Document.OutputSettings().prettyPrint(false));
            if(entries.isEmpty()){title=Jsoup.parseBodyFragment(fields[4]).text().trim();if(title.isEmpty())title="No."+id;}
            entries.add(new Entry(Integer.toString(entries.size()+1),name,date,body,Collections.emptyList()));
        }
        if(entries.isEmpty())throw new IOException("2ch2のスレ本文がありません");
        return new ThreadPage(title,entries);
    }
    private static ThreadPage bakusai(Board board,String id,Document doc)throws IOException{
        ThreadPage result=bakusaiSlice(board,id,doc);int expected=0;
        for(Entry row:result.entries)if(!row.original.equals(Integer.toString(expected++)))throw new IOException("爆サイのレスが未取得です");
        if(bakusaiCount(doc)+1!=result.entries.size())throw new IOException("爆サイのレスが未取得です");return result;
    }
    static int bakusaiCount(Document doc)throws IOException{
        Element count=doc.selectFirst(".res-count, #res0_whole .thrlis_comment_space + span");
        if(count!=null&&BAKUSAI_COUNT.matcher(count.text()).matches())return Integer.parseInt(count.text());
        // Mobile continuation/closed pages omit the OP counter, but retain the thread total.
        Matcher title=BAKUSAI_TITLE_COUNT.matcher(doc.title());
        if(title.find())return Integer.parseInt(title.group(1).replace(",",""));
        throw new IOException("爆サイのレス数を確認できません");
    }
    static boolean bakusaiEmptyMobile(String html){
        Document doc=Jsoup.parse(html);
        return doc.selectFirst("#res0_whole [itemprop=headline]")!=null&&doc.selectFirst("#res0_whole .thr_rotundate")!=null
                &&doc.selectFirst("#res0_body,#threadBody,#res_list > li.res_block[id]")==null
                &&doc.selectFirst("#res_list > li.No-write-message")!=null;
    }
    static ThreadPage bakusaiSlice(Board board,String id,Document doc)throws IOException{
        return bakusaiSlice(board,id,doc,true);
    }
    static ThreadPage bakusaiSlice(Board board,String id,Document doc,boolean requireOpening)throws IOException{
        Element title=doc.selectFirst("#title_thr"),start=doc.getElementById("threadBody");
        Element identity=doc.selectFirst(".thr_id");
        // Normal mobile boards place #threadBody inside #res0_body too.
        // Its presence must not select the desktop layout without #title_thr.
        boolean mobile=title==null;
        if(mobile){title=doc.selectFirst("#res0_whole [itemprop=headline]");start=doc.selectFirst("#res0_body .entry-content");if(start==null)start=doc.selectFirst("#res0_body #div_box");if(start==null)start=doc.getElementById("res0_body");identity=doc.selectFirst("#res0_whole .thr_rotundate");}
        // Continuation pages can keep #threadBody but fill it only with the
        // previous-thread navigation. It is not a changed opening article.
        boolean navigationOnly=false;
        if(start!=null&&start.selectFirst("#thr_pager")!=null){
            start=start.clone();start.select("#thr_pager").remove();
            navigationOnly=start.text().trim().isEmpty()&&start.selectFirst("img")==null;
        }
        if(title==null||requireOpening&&(start==null||navigationOnly)||identity==null||!identity.text().matches(".*\\b"+Pattern.quote(id)+"\\b.*"))throw new IOException("爆サイのスレ本文を取得できません");
        // Older mobile pages omit the opening article. The first page must still supply it.
        ArrayList<Entry> out=new ArrayList<>();if(start!=null&&!navigationOnly)out.add(entry(board,"0","スレ本文",text(doc,mobile?"#res0_whole .posts":".titleheader .posts"),start));
        Pattern responseId = mobile ? BAKUSAI_REPLY_MOBILE : BAKUSAI_REPLY_DESKTOP;
        for(Element row:doc.select("#res_list > .res_list_article[id], #res_list > li.res_block[id]")){
            Matcher m=responseId.matcher(row.id());if(!m.matches())continue;
            Element body=row.selectFirst(mobile?".res_body":".resbody");if(body==null)throw new IOException("レス本文が欠落しています");
            out.add(entry(board,m.group(1),text(row,mobile?".name_goodbad_box > .name":"dd.name"),text(row,"[itemprop=commentTime]"),body));
        }
        return new ThreadPage(title.text(),out);
    }
    private static ThreadPage futaba(Board board,String id,Document doc)throws IOException{
        Element root=doc.selectFirst(".thre[data-res="+id+"]");if(root==null)throw new IOException("ふたばのスレ本文がありません（過去ログ・認証を確認してください）");
        ArrayList<Entry> out=new ArrayList<>();Element main=root.clone();main.select("table").remove();
        out.add(futabaEntry(board,main));if(!out.get(0).original.equals(id))throw new IOException("別のスレ本文です");
        for(Element row:root.select("td.rtd"))out.add(futabaEntry(board,row));
        Set<String> seen=new HashSet<>();for(Entry e:out)if(!seen.add(e.original))throw new IOException("ふたばのレス番号が重複しています");
        Element sub=main.selectFirst(".csb");String title=sub==null?"":sub.text();
        if(title.isEmpty()||title.equals("無題")||title.equals("無念")){Element body=main.selectFirst("blockquote");title=body==null?"No."+id:body.text();}
        if(title.length()>120)title=title.substring(0,120);return new ThreadPage(title,out);
    }
    private static Entry futabaEntry(Board board,Element row)throws IOException{
        Element number=row.selectFirst(".cno"),body=row.selectFirst("blockquote");
        if(number==null||body==null)throw new IOException("ふたばのレス本文・番号が欠落しています");
        Matcher m=FUTABA_REPLY_NUMBER.matcher(number.text());if(!m.find())throw new IOException("レス番号が不正です");
        Entry text=entry(board,m.group(1),text(row,".cnm"),text(row,".cnw"),body);LinkedHashSet<String> images=new LinkedHashSet<>(text.media);
        for(Element a:row.select("a[href],img:not(a img)[src],img:not(a img)[data-src]")){
            String url=futabaMedia(board,a.tagName().equals("a")?a.attr("href"):a.hasAttr("data-src")?a.attr("data-src"):a.attr("src"));
            if(url!=null)images.add(url);
        }
        Matcher plain=FUTABA_PLAIN_URL.matcher(body.text());
        for(int n=0;n<16&&plain.find();n++){String url=futabaMedia(board,plain.group());if(url!=null)images.add(url);}
        return new Entry(text.original,text.name,text.date,text.body,new ArrayList<>(images));
    }
    private static String futabaMedia(Board board,String value){
        try{
            URI uri=URI.create(board.url).resolve(value);
            String path=uri.getRawPath(),host=uri.getHost();
            if(uri.getPort()!=-1||uri.getRawUserInfo()!=null||path==null||host==null)return null;
            if(host.equalsIgnoreCase("die-or.work")&&!futabaTag(board).isEmpty()){
                String prefix="/"+board.host.substring(0,3);
                if(!path.startsWith(prefix+"/"))return null;
                path=path.substring(prefix.length());host=board.host;
            }
            if(!host.equalsIgnoreCase(board.host)||!("http".equalsIgnoreCase(uri.getScheme())||"https".equalsIgnoreCase(uri.getScheme())))return null;
            Matcher media=FUTABA_MEDIA_PATH.matcher(path);
            if(!media.matches()||!board.path.equals(media.group(1)))return null;
            return "https://"+board.host+path;
        }catch(RuntimeException invalid){return null;}
    }
    static List<String> futabaPreviews(Board board,String html,List<String> sources){
        Map<String,String> previews=new HashMap<>();
        for(Element link:Jsoup.parse(html,board.url).select("a[href]")){
            String original=futabaMedia(board,link.attr("href"));
            Element image=link.selectFirst("img[src],img[data-src]");
            if(original==null||image==null)continue;
            String preview=futabaMedia(board,image.hasAttr("data-src")?image.attr("data-src"):image.attr("src"));
            if(preview!=null&&URI.create(preview).getPath().startsWith("/"+board.path+"/thumb/"))
                previews.putIfAbsent(original,preview);
        }
        List<String> result=new ArrayList<>();
        for(String source:sources)result.add(previews.getOrDefault(source,source));
        return result;
    }
    static Entry entry(Board board,String number,String name,String date,Element body){
        Element safe=body.clone();LinkedHashSet<String> media=new LinkedHashSet<>();
        for(Element image:safe.select("img")){
            String raw=image.hasAttr("data-original")?image.attr("data-original"):image.attr("src");String url=resolve(board.url,raw);
            if(media(board,url))media.add(url);
        }
        safe.select("script,style,iframe,form,input,button,img").remove();
        for(Element popup:safe.select("[data-tipso]"))popup.removeAttr("data-tipso");
        for(Element a:safe.select("a[href]")){String url=resolve(board.url,a.attr("href"));if(url==null)a.removeAttr("href");else a.attr("href",url);}
        if(TanukiProtocol.KIND.equals(board.kind)){
            Document compact=Document.createShell(board.url);
            compact.outputSettings().prettyPrint(false);
            compact.body().appendChild(safe);
        }
        return new Entry(number,name,date,Jsoup.clean(safe.html(),board.url,SAFE,new Document.OutputSettings().prettyPrint(false)),new ArrayList<>(media));
    }
    static String threadIn(Board board,String url){
        try{
            Board parsed=address(url);
            if(parsed.thread==null)return null;
            // Animanch thread URLs do not encode their category. Catalogue callers
            // already know the board; external navigation resolves it separately.
            if(board.kind.equals("animanch")&&parsed.kind.equals("animanch"))return parsed.thread;
            return sameBoard(board,parsed)?parsed.thread:null;
        }catch(IOException invalid){return null;}
    }
    static String bakusaiBoardIdentity(String url) {
        try {
            Board board = address(url);
            if ("bakusai".equals(board.kind) && board.thread == null)
                return bakusaiBoardPath(board);
        } catch (IOException ignored) { }
        return null;
    }
    private static String bakusaiBoardPath(Board board) {
        return board.path.substring(board.path.indexOf('/') + 1);
    }
    static boolean sameBoard(Board board,Board other){
        if(!board.kind.equals(other.kind))return false;
        if(board.url.equals(other.url))return true;
        // Bakusai regional paths can refer to the same ctgid/bid board.
        return board.kind.equals("bakusai") && bakusaiBoardPath(board).equals(bakusaiBoardPath(other));
    }
    static boolean matchesRegisteredBoard(Board registered,Board source,String animanchCategory){
        if(!registered.kind.equals(source.kind))return false;
        // Never map an unclassified thread to whichever Animanch board comes first.
        if(source.kind.equals("animanch")&&source.thread!=null)
            return animanchCategory!=null&&registered.path.equals(animanchCategory);
        return sameBoard(registered,source);
    }
    static String resolve(String base,String link){
        try{URI u=URI.create(base).resolve(link);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null&&u.getPort()==-1?u.toASCIIString():null;}catch(RuntimeException invalid){return null;}
    }
    private static boolean media(Board board,String url){
        try{URI u=URI.create(url);String host=u.getHost(),path=u.getPath();if(host==null||!"https".equals(u.getScheme())||u.getPort()!=-1)return false;
            return board.kind.equals("bakusai")?host.equals("img2.bakusai.com")&&!path.endsWith("dummyM.gif")
                    :host.equals(board.host)&&path.startsWith("/"+board.path+"/src/");
        }catch(RuntimeException invalid){return false;}
    }
    private static String text(Element parent,String selector){Element e=parent.selectFirst(selector);return e==null?"":e.text();}
    private SiteBoardProtocol(){}
}
