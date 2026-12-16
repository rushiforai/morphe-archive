package dev.vtsal.blinkitlit.extension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.*;
import java.util.*;

/** Pure aggregation of explicitly identified, dated, INR-denominated orders.
 * The server's displayed order amount is not a verified net payment or refund. */
public final class SpendingLedger {
    public static final ZoneId ZONE=ZoneId.of("Asia/Kolkata");
    private static final Locale EN=Locale.ENGLISH;
    private static final Locale IN=new Locale("en","IN");
    private final LinkedHashMap<String,Row> rows=new LinkedHashMap<>();
    public static final class Row {
        public final String id;public final LocalDate date;public final MonthDay monthDay;public final BigDecimal amount;
        private Row(String id,LocalDate date,BigDecimal amount){this(id,date,date==null?null:MonthDay.from(date),amount);}
        private Row(String id,LocalDate date,MonthDay day,BigDecimal amount){this.id=id;this.date=date;this.monthDay=day;this.amount=amount;}
        public String dateKey(){return date!=null?date.toString():monthDay!=null?monthDay.toString():"";}
    }
    public static final class Totals {
        public final BigDecimal amount;public final int count;
        Totals(BigDecimal amount,int count){this.amount=amount;this.count=count;}
        public String value(){return count==0?"—":money(amount);}
        public String average(){return count==0?"—":money(amount.divide(BigDecimal.valueOf(count),2,RoundingMode.HALF_UP));}
    }
    public static String money(BigDecimal n){
        java.text.NumberFormat fmt=java.text.NumberFormat.getNumberInstance(IN);
        fmt.setMaximumFractionDigits(2);fmt.setMinimumFractionDigits(0);
        return "₹"+fmt.format(n);
    }
    public static String identity(Object o){
        if(!(o instanceof String)&&!(o instanceof Integer)&&!(o instanceof Long))return null;
        String id=String.valueOf(o).trim();
        return id.matches("[A-Za-z0-9_-]{1,128}")&&!id.matches("0+|(?i)null")?id:null;
    }
    public static BigDecimal amount(Object raw){
        if(!(raw instanceof String))return null;
        String v=((String)raw).trim().replace('\u00a0',' ');
        // Reject unlabelled numbers (minor units unknown), discounts, ranges and totals with extra prose.
        if(!v.matches("(?i)(?:₹|INR|Rs\\.?)[ ]*(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{2})*,[0-9]{3}|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?"))return null;
        try{
            BigDecimal a=new BigDecimal(v.replaceFirst("(?i)^(?:₹|INR|Rs\\.?)[ ]*","").replace(",",""));
            return a.signum()>=0&&a.compareTo(new BigDecimal("10000000"))<=0?a:null;
        }catch(NumberFormatException e){return null;}
    }
    public static LocalDate date(Object raw){
        if(!(raw instanceof String))return null;
        String s=((String)raw).trim().replace('\u00a0',' ').replace('\u202f',' ').replaceAll("\\s+"," ");LocalDate d=null;
        try{d=Instant.parse(s).atZone(ZONE).toLocalDate();}catch(DateTimeException ignored){}
        if(d==null)try{d=OffsetDateTime.parse(s).atZoneSameInstant(ZONE).toLocalDate();}catch(DateTimeException ignored){}
        if(d==null)for(String pattern:new String[]{"uuuu-MM-dd","d MMM uuuu","d MMMM uuuu","d MMM, uuuu","d MMMM, uuuu","d MMM uuuu, h:mm a","d MMMM uuuu, h:mm a","d MMM, uuuu, h:mm a","d MMM uuuu 'at' h:mm a","d MMMM uuuu 'at' h:mm a","uuuu-MM-dd HH:mm:ss","d MMMM, uuuu, h:mm a","d MMM, uuuu 'at' h:mm a","d MMMM, uuuu 'at' h:mm a","MMM d, uuuu","MMMM d, uuuu","MMM d, uuuu, h:mm a","MMMM d, uuuu, h:mm a","d MMM uuuu h:mm a","d MMMM uuuu h:mm a","d MMM uuuu, HH:mm","d MMMM uuuu, HH:mm","d MMM uuuu HH:mm","d MMMM uuuu HH:mm","d MMM uuuu, h:mma","d MMMM uuuu, h:mma","d MMM uuuu h:mma","d MMMM uuuu h:mma","d MMM, uuuu h:mm a","d MMMM, uuuu h:mm a","d-MMM-uuuu","d-MMMM-uuuu","EEE, d MMM uuuu","EEE, d MMM uuuu, h:mm a","MMM d uuuu","MMMM d uuuu","MMM d uuuu h:mm a","MMMM d uuuu h:mm a"}){
            try{d=LocalDate.parse(s,new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern).toFormatter(EN).withResolverStyle(ResolverStyle.STRICT));break;}catch(DateTimeException ignored){}
        }
        return d!=null&&d.getYear()>=2013&&!d.isAfter(LocalDate.now(ZONE))?d:null;
    }
    public static Row parse(Object id,Object date,Object amount,Object status){
        String key=identity(id);if(key==null||!(status instanceof String))return null;
        String st=((String)status).trim().toLowerCase(Locale.ROOT);
        if(Arrays.asList("cancelled","canceled","rejected","refunded","payment incomplete","payment failed").contains(st))return new Row(key,null,null);
        if(!"delivered".equals(st)&&!"order delivered".equals(st))return null;
        LocalDate day=date(date);BigDecimal value=amount(amount);
        return day==null||value==null?null:new Row(key,day,value);
    }
    /** Accept a confirmed delivered order whose native card omits the year.
     * Never insert an invented full date into the persisted ledger. */
    public static Row yearless(Object id,MonthDay day,Object rawAmount){
        String key=identity(id);BigDecimal value=amount(rawAmount);
        return key==null||day==null||value==null?null:new Row(key,null,day,value);
    }
    public static Row fromCache(String id,String dateKey,String amount){
        if(dateKey.startsWith("--")){
            try{return yearless(id,MonthDay.parse(dateKey),amount);}catch(DateTimeException e){return null;}
        }
        return parse(id,dateKey,amount,"Delivered");
    }
    public static int missingYears(Collection<Row> records){
        int n=0;for(Row r:records)if(r.amount!=null&&r.date==null)n++;return n;
    }
    /** Infer omitted years using the native newest-first order sequence.
     * The first row is anchored to the scan day; subsequent rows cannot
     * be later than the preceding row. A month/day increase therefore
     * crosses a year boundary. Explicit dates are never changed.
     * Input order is preserved by page extraction, the LinkedHashMap
     * ledger, and cache serialization. Never persist inferred years.
     * Whole-year gaps and a history not sorted newest-first cannot
     * be certified without server-supplied years. If an explicit anchor
     * contradicts the sequence, leave missing years unresolved. */
    public static List<Row> estimateDates(Collection<Row> records,LocalDate asOf){
        List<Row> raw=new ArrayList<>(records),out=new ArrayList<>();
        if(missingYears(raw)==0)return raw;
        LocalDate cursor=asOf;
        for(Row r:raw){
            if(r.amount==null){out.add(r);continue;}
            if(r.date!=null){
                if(r.date.isAfter(cursor))return raw;
                cursor=r.date;out.add(r);continue;
            }
            if(r.monthDay==null)return raw;
            LocalDate chosen=null;
            for(int y=cursor.getYear();y>=2013;y--){
                if(!r.monthDay.isValidYear(y))continue;
                LocalDate candidate=r.monthDay.atYear(y);
                if(!candidate.isAfter(cursor)){chosen=candidate;break;}
            }
            if(chosen==null)return raw;
            out.add(new Row(r.id,chosen,r.amount));cursor=chosen;
        }
        return out;
    }
    /** Reuse only a recent, fully parsed tail with an unbroken overlap.
     * Changed status, missing head, reordered IDs or changed amounts require
     * normal pagination. Never persist a shortcut as a new full scan. */
    public List<Row> refreshedPrefix(List<Row> saved,int limit){
        if(saved.size()<4||rows.size()<3||rows.size()>limit)return null;
        List<Row> result=new ArrayList<>();
        int overlap=0;
        for(Row fresh:rows.values()){
            if(fresh.amount==null)return null;
            if(overlap>0||fresh.id.equals(saved.get(0).id)){
                if(overlap>=saved.size())return null;
                Row old=saved.get(overlap++);
                if(!fresh.id.equals(old.id)||!fresh.dateKey().equals(old.dateKey())||
                    fresh.amount.compareTo(old.amount)!=0)return null;
            }
            result.add(fresh);
        }
        if(overlap<3||overlap>=saved.size()||result.size()+saved.size()-overlap>limit)return null;
        for(int i=overlap;i<saved.size();i++){
            Row old=saved.get(i);
            if(rows.containsKey(old.id))return null;
            result.add(old);
        }
        return result;
    }
    public void clear(){rows.clear();}
    public void merge(Collection<Row> records){for(Row r:records){if(r!=null)rows.put(r.id,r);}}
    public List<Row> delivered(){
        List<Row> out=new ArrayList<>();for(Row r:rows.values())if(r.amount!=null)out.add(r);
        return out;
    }
    public static Totals totals(Collection<Row> rows,LocalDate from,LocalDate until){
        BigDecimal sum=BigDecimal.ZERO;int n=0;
        for(Row r:rows)if(r.amount!=null&&((from==null&&until==null)||(r.date!=null&&(from==null||!r.date.isBefore(from))&&(until==null||r.date.isBefore(until))))){sum=sum.add(r.amount);n++;}
        return new Totals(sum,n);
    }
}
