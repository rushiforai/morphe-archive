package dev.vtsal.blinkitlit.extension;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.*;

/** Interpret only explicit, unambiguous values from a single order card.
 * Never infer an order ID from a product, cart, image or arbitrary number.
 * Dates are those displayed in native history, not verified settlement dates. */
public final class OrderCardPolicy {
    private static final Pattern DETAIL=Pattern.compile("/order_details/([0-9]{1,20})");
    private static final Pattern DELIVERED=Pattern.compile("(?i)^(?:order )?delivered(?: successfully| in [0-9]{1,4} (?:min|mins|minute|minutes|hr|hrs|hour|hours))?$");
    private static final Pattern EXCLUDED=Pattern.compile("(?i)^(?:order |payment )?(?:cancelled|canceled|rejected|refunded|failed|incomplete|returned)(?: successfully)?$");
    private static final Pattern DATED_STATUS=Pattern.compile("(?i)^(?:order )?(delivered|cancelled|canceled|refunded|returned) on (.+)$");
    private static final Pattern DATE_PREFIX=Pattern.compile("(?i)^(?:ordered on|placed on|order placed on|order date|date)\\s*:?\\s+(.+)$");
    private static final Pattern AMOUNT_PREFIX=Pattern.compile("(?i)^(?:order total|order amount|total amount|total paid|amount paid|total)\\s*:?\\s+(.+)$");
    private static final String MONTH="(?:Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:t(?:ember)?)?|Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)";
    private static final Pattern SHORT_DATE=Pattern.compile("(?i)^(?:[0-9]{1,2}(?:st|nd|rd|th)?[ ,/-]+"+MONTH+"|"+MONTH+"[ ,]+[0-9]{1,2})(?:[ ,]+(?:at )?[0-9]{1,2}:[0-9]{2}\\s*(?:am|pm)?)?$");
    private static final Pattern DURATION=Pattern.compile("(?i)^(?:order\\s+)?delivered(?:\\s+successfully)?(?:\\s+in\\s+(?:under\\s+|about\\s+|just\\s+)?[0-9]{1,4}\\s*(?:m|min|mins|minute|minutes|h|hr|hrs|hour|hours)(?:\\s+[0-9]{1,2}\\s*(?:m|min|mins|minute|minutes))?)?[.!]?$");
    private static final Pattern STATUS_DATE=Pattern.compile("(?i)^((?:order\\s+)?(?:delivered(?:\\s+successfully)?(?:\\s+in\\s+[0-9]{1,4}\\s*(?:m|min|mins|minute|minutes|hr|hrs|hour|hours))?|cancelled|canceled|refunded|returned))\\s*(?:,|[-–—]|on\\b|at\\b)\\s*(.+)$");
    private static final Set<String> WORDS=new HashSet<>(Arrays.asList("order","orders","ordered","placed","on","at","date","delivered","delivery","successfully","in","under","about","just","min","mins","minute","minutes","m","h","hr","hrs","hour","hours","am","pm","today","yesterday","cancelled","canceled","refunded","returned","rejected","failed","partially","pending","payment","total","amount","paid","rs","inr","for","items","item","and","ago","completed","received","your","was","is","has","been","not","out","of","expected","estimated","refund","initiated","requested","return"));
    private OrderCardPolicy(){}
    static String clean(String s){
        return s.replace('\u00a0',' ').replace('\u202f',' ').replaceAll("[\\u200b\\u200c\\u200d\\u200e\\u200f\\u2060\\ufeff]","")
            .replaceAll("\\*\\*([^*\\n]+)\\*\\*","$1").replaceAll("__([^_\\n]+)__","$1").trim();
    }
    // Fixed vocabulary only. Never emit unknown words or actual digits.
    public static String template(Object raw){
        if(!(raw instanceof String))return "absent";
        String s=(String)raw;if(s.length()>512)return "long text";
        Matcher m=Pattern.compile("(?iu)[\\p{L}]+|[0-9]+|[₹.,:;|•·/()\\-–—'’*~]|\\s+|.").matcher(s);
        StringBuilder b=new StringBuilder();int tokens=0;
        while(m.find()&&tokens++<40){
            String v=m.group(),word=v.toLowerCase(Locale.ROOT);
            if(v.matches("[0-9]+")){for(int i=0;i<Math.min(4,v.length());i++)b.append('#');}
            else if(v.matches("(?iu)[\\p{L}]+"))b.append(v.matches("(?i)"+MONTH)?"<month>":WORDS.contains(word)?word:"<word>");
            else if(v.matches("[₹.,:;|•·/()\\-–—'’*~]"))b.append(v);
            else if(v.trim().isEmpty())b.append(" ");
            else b.append("?");
        }
        return b.toString().trim();
    }
    private static LocalDate displayedDate(String raw){
        String s=clean(raw).replace('’','\'').replaceAll("(?i)(?<=\\d)(st|nd|rd|th)\\b","")
            .replaceAll("(?i)\\bSept\\b","Sep").replaceAll("\\s+"," ");
        LocalDate date=SpendingLedger.date(s);
        if(date!=null)return date;
        // No inferred year for month/day labels. Accept a native explicit
        // apostrophe-year or exact relative day only.
        s=s.replaceAll("(?i)("+MONTH+")[ ,]+\\x27([0-9]{2})(?=$|[ ,])","$1 20$2");
        date=SpendingLedger.date(s);
        if(date!=null)return date;
        if(s.matches("(?i)^(today|yesterday)(?:[ ,]+(?:at )?[0-9]{1,2}:[0-9]{2}\\s*(?:am|pm)?)?$"))
            return LocalDate.now(SpendingLedger.ZONE).minusDays(s.toLowerCase(Locale.ROOT).startsWith("yesterday")?1:0);
        return null;
    }
    private static MonthDay partialDate(String raw){
        String s=clean(raw).replaceAll("(?i)(?<=\\d)(st|nd|rd|th)\\b","")
            .replaceAll("(?i)\\bSept\\b","Sep").replaceAll("\\s+"," ");
        if(!SHORT_DATE.matcher(s).matches())return null;
        s=s.replaceFirst("(?i)[ ,]+(?:at )?[0-9]{1,2}:[0-9]{2}\\s*(?:am|pm)?$","")
            .replaceAll("[,/-]+"," ").replaceAll("\\s+"," ").trim();
        for(String pattern:new String[]{"d MMM","d MMMM","MMM d","MMMM d"}){
            try{return MonthDay.parse(s,new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern).toFormatter(Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT));}
            catch(java.time.DateTimeException ignored){}
        }
        return null;
    }
    public static String detailId(Object raw){
        if(!(raw instanceof String)||((String)raw).length()>4096)return null;
        try{
            URI u=new URI((String)raw);
            if(!"grofers".equals(u.getScheme())||!"widgetized".equals(u.getRawAuthority())||u.getUserInfo()!=null||u.getFragment()!=null)return null;
            Matcher m=DETAIL.matcher(u.getRawPath());
            return m.matches()?SpendingLedger.identity(m.group(1)):null;
        }catch(Exception e){return null;}
    }
    public static final class Evidence{
        private final Set<String> ids=new HashSet<>();
        private final Set<BigDecimal> amounts=new HashSet<>();
        private final Set<LocalDate> dates=new HashSet<>();
        private final Set<MonthDay> partialDates=new HashSet<>();
        private boolean delivered,excluded,ambiguous,missingYear;
        public void id(Object raw){String i=SpendingLedger.identity(raw);if(i!=null)ids.add(i);}
        public void action(Object raw){String i=detailId(raw);if(i!=null)ids.add(i);}
        public boolean hasId(){return !ids.isEmpty();}
        public void reject(){ambiguous=true;}
        public void text(Object raw){
            if(!(raw instanceof String)||((String)raw).length()>512)return;
            String s=clean((String)raw);
            for(String part:s.split("[\\n\\r•·|‧∙]"))single(part.trim());
        }
        public void explicitDate(Object raw){
            if(raw instanceof String){
                LocalDate d=displayedDate((String)raw);
                if(d!=null)dates.add(d);
                else recordPartial((String)raw);
            }
        }
        private boolean recordPartial(String raw){
            MonthDay md=partialDate(raw);if(md==null)return false;
            missingYear=true;partialDates.add(md);return true;
        }
        public void explicitStatus(Object raw){
            if(raw instanceof String){
                String s=clean((String)raw).replace('_',' ').replaceAll("\\s+"," ");
                if(DURATION.matcher(s).matches())delivered=true;
                else if(EXCLUDED.matcher(s).matches())excluded=true;
                else if(s.matches("(?i).*(?:refund|cancel|return|pending|failed|incomplete).*"))ambiguous=true;
            }
        }
        private void single(String s){
            if(s.isEmpty())return;
            s=s.replaceAll("\\s+"," ").trim();
            if(DURATION.matcher(s).matches()){delivered=true;return;}
            if(EXCLUDED.matcher(s).matches()){excluded=true;return;}
            if(s.matches("(?i)^(?:your )?order (?:was |has been )?delivered(?: successfully)?[.!]?$")){delivered=true;return;}
            if(s.matches("(?i)^(?:order )?(?:partially refunded|partially returned|partially cancelled|partially canceled|out for delivery|in progress|payment pending|refund pending|refund initiated|return requested)(?:[.!])?$")){ambiguous=true;return;}
            Matcher status=STATUS_DATE.matcher(s);
            if(status.matches()){
                String state=status.group(1),datePart=status.group(2);
                LocalDate d=displayedDate(datePart);
                if(d!=null||SHORT_DATE.matcher(datePart).matches()){
                    explicitStatus(state);
                    if(d!=null)dates.add(d);else recordPartial(datePart);
                    return;
                }
            }
            Matcher date=DATE_PREFIX.matcher(s);
            String datePart=date.matches()?date.group(1):s;
            LocalDate d=displayedDate(datePart);
            if(d!=null){dates.add(d);return;}
            if(recordPartial(datePart))return;
            Matcher amount=AMOUNT_PREFIX.matcher(s);
            BigDecimal v=SpendingLedger.amount(amount.matches()?amount.group(1):s);
            if(v!=null){amounts.add(v.stripTrailingZeros());return;}
            // Split only when an entire half is a recognized status or
            // currency amount. Do not extract money from arbitrary sentences.
            Matcher pair=Pattern.compile("^(.+)(?:\\s+[-–—]\\s+|,\\s+)(.+)$").matcher(s);
            if(pair.matches()){
                String first=pair.group(1),second=pair.group(2);
                if(DURATION.matcher(first).matches()||EXCLUDED.matcher(first).matches()||
                   SpendingLedger.amount(second)!=null||DURATION.matcher(second).matches()||EXCLUDED.matcher(second).matches()){
                    single(first);single(second);
                }
            }
        }
        public SpendingLedger.Row row(){
            if(ambiguous||ids.size()!=1||delivered&&excluded)return null;
            String id=ids.iterator().next();
            if(excluded)return SpendingLedger.parse(id,null,null,"Cancelled");
            if(!delivered||dates.size()>1||partialDates.size()>1||amounts.size()!=1)return null;
            String amount="INR "+amounts.iterator().next().toPlainString();
            if(dates.size()==1){
                LocalDate exact=dates.iterator().next();
                if(!partialDates.isEmpty()&&!partialDates.contains(MonthDay.from(exact)))return null;
                return SpendingLedger.parse(id,exact.toString(),amount,"Delivered");
            }
            return partialDates.size()==1?SpendingLedger.yearless(id,partialDates.iterator().next(),amount):null;
        }
        // Counts/booleans only; never return raw IDs, prices, dates or text.
        public String shape(){
            return "id="+size(ids.size())+" date="+size(dates.size())+" amount="+size(amounts.size())+
                " delivered="+delivered+" excluded="+excluded+" ambiguous="+ambiguous+" missingYear="+missingYear;
        }
        private static String size(int n){return n>1?"multiple":String.valueOf(n);}
    }
}
