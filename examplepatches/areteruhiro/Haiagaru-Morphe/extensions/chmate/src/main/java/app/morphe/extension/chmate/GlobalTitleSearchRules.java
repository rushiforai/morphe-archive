package app.morphe.extension.chmate;

import java.net.URI;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Thread-title matching and standard subject formats; no network or Android state. */
final class GlobalTitleSearchRules {
    private static final Pattern LINE=Pattern.compile("^(\\d{9,12})\\.(?:dat<>|cgi,)(.*)\\s+\\((\\d{1,7})\\)\\s*$");
    private static final Pattern TERMS=Pattern.compile("\"([^\"]+)\"|(\\S+)");
    private static final Pattern NEWLINE = Pattern.compile("\\r?\\n");
    private static final Pattern LEGACY_HOST = Pattern.compile("\\.(?:5ch\\.net|2ch\\.net)$");
    private static final Pattern TRAILING_SLASHES = Pattern.compile("/+$");
    private static final Pattern REPLY_SUFFIX = Pattern.compile(
            "^((?:/test/read\\.cgi/[^/]+|/bbs/read\\.cgi/[^/]+/[0-9]+)/[0-9]+)/(?:l[0-9]+|[0-9]+(?:-[0-9]*)?n?)$");
    static String normalize(String text){return Normalizer.normalize(text,Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);}
    static boolean matches(String title,String query){
        return new Query(query).matches(title);
    }
    static final class Query {
        final List<String> positive=new ArrayList<>(),negative=new ArrayList<>();
        Query(String raw){Matcher terms=TERMS.matcher(normalize(raw));while(terms.find()){
            String term=terms.group(1)!=null?terms.group(1):terms.group(2);
            if(term.startsWith("-")&&term.length()>1)negative.add(term.substring(1));else positive.add(term);
        }}
        boolean matches(String title){String text=normalize(title);if(positive.isEmpty())return false;
            for(String term:positive)if(!text.contains(term))return false;
            for(String term:negative)if(text.contains(term))return false;
            return true;
        }
    }
    static String threadUrl(String board,String id){
        return threadPrefix(board) + id + "/";
    }
    private static String threadPrefix(String board) {
        BoardAddress b=BoardAddress.parse(board);URI u=URI.create(b.url);
        String base=u.getScheme()+"://"+u.getRawAuthority();
        String route=b.engine().equals("shitaraba")||u.getHost().equals("machi.to")||u.getHost().endsWith(".machi.to")?"/bbs/read.cgi/":"/test/read.cgi/";
        return base + route + b.path + "/";
    }
    static String key(String url){try{
        URI u=URI.create(url);String host=u.getHost();if(host==null)return url;
        host=LEGACY_HOST.matcher(host.toLowerCase(Locale.ROOT)).replaceFirst(".5ch.io");
        String path=TRAILING_SLASHES.matcher(u.getPath()).replaceAll("");
        // A link to a reply or range still identifies the same thread.
        path=REPLY_SUFFIX.matcher(path).replaceFirst("$1");
        return host+(u.getPort()<0?"":":"+u.getPort())+path+"/";
    }catch(IllegalArgumentException e){return url;}}
    static void existing(String tsv,Set<String> urls){
        for(String line:NEWLINE.split(tsv)){String[] fields=line.split("\\t",-1);if(fields.length>=3)urls.add(key(fields[2]));}
    }
    interface PlainText {String decode(String title);}
    static void append(StringBuilder output,String subject,String board,String query,Set<String> urls,PlainText decoder){
        append(output,subject,board,new Query(query),urls,decoder);
    }
    static void append(StringBuilder output,String subject,String board,Query query,Set<String> urls,PlainText decoder){
        String prefix = null;
        Matcher match = LINE.matcher("");
        for(String line:NEWLINE.split(subject)){
            if(!match.reset(line).matches())continue;
            String title=match.group(2).trim();if(!query.matches(decoder.decode(title)))continue;
            if (prefix == null) prefix = threadPrefix(board);
            String url=prefix + match.group(1) + "/";if(!urls.add(key(url)))continue;
            output.append(title.replace('\t',' ').replace('\r',' ')).append('\t').append(match.group(3)).append('\t').append(url).append('\n');
            if(urls.size()>=5000)break;
        }
    }
    static boolean pink(String url){try{String host=URI.create(url).getHost();return host!=null&&(host.equals("bbspink.com")||host.endsWith(".bbspink.com"));}catch(IllegalArgumentException e){return false;}}
    private GlobalTitleSearchRules(){}
}
