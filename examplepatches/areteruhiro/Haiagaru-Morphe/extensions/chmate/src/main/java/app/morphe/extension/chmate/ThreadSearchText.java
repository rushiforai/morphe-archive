package app.morphe.extension.chmate;

import java.util.regex.*;
/** Search-only projection and match highlighting; native response fields remain untouched. */
public final class ThreadSearchText {
    private static final Pattern ALWAYS=Pattern.compile(""),NEVER=Pattern.compile("(?!)");
    private static final Pattern PLAIN_TERMS=Pattern.compile("[\\p{L}\\p{N}_:./+ -]+");
    private static final java.util.Map<Object,Projection> PROJECTIONS=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Pattern,String[]> WORDS=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final String[] F191={"c","n","q"}, F226={"d","m","t"}, F242={"h","n","p"};
    private static final class Projection {
        final String body,name,header,id,text;final int mask;
        volatile String lower;
        Projection(String body,String name,String header,String id,int mask,String text){this.body=body;this.name=name;this.header=header;this.id=id;this.mask=mask;this.text=text;}
        boolean matches(String b,String n,String h,String i,int m){return mask==m&&body.equals(b)&&name.equals(n)&&header.equals(h)&&id.equals(i);}
        String lower(){String value=lower;if(value==null)lower=value=text.toLowerCase(java.util.Locale.ROOT);return value;}
    }
    private static final java.util.Map<Matcher,Pattern> SOURCES=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Matcher,CharSequence> HIGHLIGHTS=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Pattern,java.util.List<Pattern>> SLIP_TERMS=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final Pattern HEADER_DATE=Pattern.compile("(?<![0-9/])(?:20[0-9]{2}/)?[0-9]{1,2}/[0-9]{1,2}(?:[（(][日月火水木金土][）)])?(?:[ \\t]+[0-9]{1,2}:[0-9]{2}(?::[0-9]{2}(?:\\.[0-9]+)?)?)?");
    public static Matcher resetHighlight(Matcher matcher, CharSequence text) {
        HIGHLIGHTS.put(matcher,text);
        return matcher.reset(text);
    }
    public static boolean findHighlight(Matcher matcher) {
        CharSequence text=HIGHLIGHTS.get(matcher);
        while(matcher.find()) {
            if(text==null)return true;
            int end=0;while(end<text.length()&&text.charAt(end)!='\n')end++;
            if(matcher.start()>=end)return true;
            Matcher date=HEADER_DATE.matcher(text.subSequence(0,end));
            boolean timestamp=false;
            while(date.find())if(matcher.start()<date.end()&&matcher.end()>date.start()) { timestamp=true;break; }
            if(!timestamp)return true;
        }
        return false;
    }
    private static final Pattern WACCHOI=Pattern.compile("(?<![A-Za-z0-9+/])[A-Za-z0-9+/]{4}-[A-Za-z0-9+/]{4}(?![A-Za-z0-9+/])");
    private static final Pattern ID=Pattern.compile("(?:^|\\s)ID:([A-Za-z0-9+/!_.-]{1,100})");
    public static String text(Object response){
        String[] fields;
        switch(response.getClass().getName()){
            case "o.processAdDisplayErrorPostbackForUserError":fields=F191;break;
            case "o.BouncyCastleSocketAdapterCompanion":fields=F226;break;
            case "o.KeJ11":fields=F242;break;
            default:return "";
        }
        String body=read(response,fields[0]),name=read(response,fields[1]),header=read(response,fields[2]);
        String idValue=read(response,fields[0].equals("c")?"h":fields[0].equals("d")?"j":"g");
        int mask=ThreadSearchOptions.mask();
        Projection cached=PROJECTIONS.get(response);
        if(cached!=null&&cached.matches(body,name,header,idValue,mask))return cached.text;
        StringBuilder result=new StringBuilder(body).append('\n');
        if((mask&1)!=0)result.append(WACCHOI.matcher(name).replaceAll("")).append('\n');
        if((mask&2)!=0){
            String source=name+"\n"+header;
            Matcher matcher=WACCHOI.matcher(source);while(matcher.find()){
                result.append(matcher.group()).append('\n');
                int end=matcher.end();
                boolean closing=end<source.length()&&(source.charAt(end)==')'||source.charAt(end)=='）');
                int begin=Math.max(source.lastIndexOf('(',matcher.start()),source.lastIndexOf('（',matcher.start()));
                String prefix=begin<0?"":source.substring(begin,matcher.start());
                if(begin<0||prefix.length()>80||prefix.indexOf('\n')>=0||prefix.indexOf(')')>=0||prefix.indexOf('）')>=0||prefix.indexOf('[')>=0)begin=matcher.start();
                if(begin<matcher.start()||closing)result.append(source,begin,closing?end+1:end).append('\n');
            }
        }
        if((mask&4)!=0){
            Matcher matcher=ID.matcher(header);boolean found=false;
            while(matcher.find()){result.append("ID:").append(matcher.group(1)).append('\n');found=true;}
            if(!found&&!idValue.isEmpty())result.append(idValue.startsWith("ID:")?idValue:"ID:"+idValue).append('\n');
        }
        String projection=result.toString();
        if(PROJECTIONS.size()>=4096)PROJECTIONS.clear();
        PROJECTIONS.put(response,new Projection(body,name,header,idValue,mask,projection));
        return projection;
    }
    private static String read(Object response,String field){try{Object value=ResponseArchiveEntry.field(response,field);return value==null?"":value.toString();}catch(ReflectiveOperationException ignored){return "";}}
    public static Matcher reset(Matcher original,Object response){
        Pattern source=SOURCES.get(original);if(source==null)source=original.pattern();
        String query=source.pattern();String body=text(response);
        java.util.List<Pattern> slipTerms = nativeSlipTerms(source);
        if (slipTerms != null) {
            boolean match = true;
            for (Pattern term : slipTerms) if (!term.matcher(body).find()) { match = false; break; }
            Matcher result=(match?ALWAYS:NEVER).matcher(body);SOURCES.put(result,source);return result;
        }
        // Native regex remains the fallback. Plain multiword searches use AND across fields.
        if(query.indexOf(' ')>=0&&PLAIN_TERMS.matcher(query).matches()){
            String[] terms=WORDS.get(source);
            if(terms==null){terms=query.trim().toLowerCase(java.util.Locale.ROOT).split("(?i)\\s+(?:AND\\s+)?");WORDS.put(source,terms);}
            boolean match=true;
            Projection projection=PROJECTIONS.get(response);
            String value=projection!=null&&projection.text==body?projection.lower():body.toLowerCase(java.util.Locale.ROOT);
            for(String term:terms)if(!value.contains(term)){match=false;break;}
            Matcher result=(match?ALWAYS:NEVER).matcher(body);SOURCES.put(result,source);return result;
        }
        Matcher result=source.matcher(body);return result;
    }
    /** Native literal search expands each character and joins space-separated words with OR.
     * A Wacchoi header label alone must never make every other Wacchoi pass the filter. */
    private static java.util.List<Pattern> nativeSlipTerms(Pattern source) {
        java.util.List<Pattern> cached = SLIP_TERMS.get(source);
        if (cached == null) {
            cached = parseNativeSlipTerms(source);
            if (cached == null) cached = java.util.Collections.emptyList();
            SLIP_TERMS.put(source, cached);
        }
        return cached.isEmpty() ? null : cached;
    }
    private static java.util.List<Pattern> parseNativeSlipTerms(Pattern source) {
        String regex = source.pattern();
        java.util.List<Pattern> terms = new java.util.ArrayList<>();
        int start = 0;
        for (int i = 0; i < regex.length();) {
            if (regex.startsWith("\\Q", i)) {
                int end = regex.indexOf("\\E", i + 2);
                if (end < 0) return null;
                i = end + 2;
            } else if (regex.charAt(i) == '[') {
                int end = regex.indexOf(']', i + 1);
                if (end < 0 || regex.substring(i + 1, end).indexOf('[') >= 0) return null;
                i = end + 1;
            } else if (regex.charAt(i) == '|') {
                if (i == start) return null;
                terms.add(Pattern.compile(regex.substring(start, i), source.flags()));
                start = ++i;
            } else return null; // Do not reinterpret user regular expressions.
        }
        if (terms.isEmpty() || start == regex.length()) return null;
        terms.add(Pattern.compile(regex.substring(start), source.flags()));
        boolean slipLabel=false;
        for (Pattern term : terms) for (String label : new String[]{"(ﾜｯﾁｮｲ", "（ﾜｯﾁｮｲ", "ﾜｯﾁｮｲ"})
            if (term.matcher(label).matches()) slipLabel=true;
        if(!slipLabel)return null;
        terms.removeIf(value -> value.matcher("AND").matches());
        return terms;
    }
    private ThreadSearchText(){}
}
