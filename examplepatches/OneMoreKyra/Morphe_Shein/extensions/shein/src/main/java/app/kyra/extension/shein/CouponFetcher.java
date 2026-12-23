package app.kyra.extension.shein;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
// Pure Java (no Android/Xposed deps): usable from module app and from SHEIN process.
// Only public pages verified fetchable without login/captcha; blocked sources are skipped, never bypassed.
public final class CouponFetcher {
 public static final String[][] SOURCES={
  {"promocupon.com.mx","https://www.promocupon.com.mx/cupones-descuento/shein"},
  {"influencercode.net","https://influencercode.net/mx/shein"},
  {"dealreduc.fr","https://dealreduc.fr/mx/codigo-descuento-shein-mexico/"},
 };
 static final Set<String> STOP=new HashSet<>(Arrays.asList(
  "SHEIN","HTML","HTTP","HTTPS","MXN","USD","CUPON","CUPONES","CODIGO","DESCUENTO","MENOS",
  "NUEVO","NUEVOS","CLIENTE","CLIENTES","COMPRA","COMPRAS","ENVIO","GRATIS","OFERTA","OFERTAS",
  "2024","2025","2026","2027","2028","BBVA","PUMA","UTILIZADO","DISPONIBLE","VERIFICADO"));
 public static final class Result{
  public final LinkedHashMap<String,String> codes=new LinkedHashMap<>(); // code -> source
  public final List<String> status=new ArrayList<>(); // "source: ok N" / "source: HTTP 403"
 }
 public static Result fetchAll(){
  Result r=new Result();
  for(String[] s:SOURCES){
   try{
    String html=fetch(s[1]);
    List<String> found=extract(html);
    int added=0;
    for(String c:found)if(!r.codes.containsKey(c)){r.codes.put(c,s[0]);added++;}
    r.status.add(s[0]+": ok, "+found.size()+" códigos");
   }catch(Exception e){
    r.status.add(s[0]+": "+String.valueOf(e.getMessage()));
   }
  }
  return r;
 }
 static String fetch(String url)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
  c.setConnectTimeout(12000); c.setReadTimeout(20000);
  c.setInstanceFollowRedirects(true);
  c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36 MorpheShein/1.1");
  c.setRequestProperty("Accept","text/html,application/xhtml+xml");
  c.setRequestProperty("Accept-Language","es-MX,es;q=0.9");
  int code=c.getResponseCode();
  if(code!=200)throw new IOException("HTTP "+code+" (omitida)");
  try(InputStream in=c.getInputStream()){
   ByteArrayOutputStream out=new ByteArrayOutputStream();
   byte[] buf=new byte[16384]; int n,total=0;
   while((n=in.read(buf))>0){total+=n; if(total>1500000)break; out.write(buf,0,n);}
   return new String(out.toByteArray(),StandardCharsets.UTF_8);
  }finally{c.disconnect();}
 }
 public static List<String> extract(String html){
  if(html==null)return Collections.emptyList();
  String t=html.replaceAll("(?is)<script.*?</script>"," ")
               .replaceAll("(?is)<style.*?</style>"," ")
               .replaceAll("(?s)<[^>]+>"," ");
  t=t.replace("&nbsp;"," ").replace("&amp;","&").replace("&#39;","'").replace("&quot;","\"");
  LinkedHashSet<String> out=new LinkedHashSet<>();
  // 1) explicit context: código/cupón/code followed shortly by the code
  Matcher m=Pattern.compile("(?i)(?:c[oó]digo|cup[oó]n|coupon|code|promo)[^A-Za-z0-9]{0,30}([A-Z0-9]{4,12})\\b").matcher(t);
  while(m.find())add(out,m.group(1));
  // 2) tokens with letter+digit in windows mentioning descuento/cupón
  String low=t.toLowerCase(Locale.ROOT);
  Matcher tok=Pattern.compile("\\b[A-Z0-9]{4,12}\\b").matcher(t);
  while(tok.find()){
   String c=tok.group();
   if(!hasLetterDigit(c))continue;
   int a=Math.max(0,tok.start()-160),b=Math.min(t.length(),tok.end()+160);
   String win=low.substring(a,b);
   if(win.contains("cup")||win.contains("descuento")||win.contains("código")||win.contains("codigo")||win.contains("promo"))
    add(out,c);
  }
  return new ArrayList<>(out);
 }
 static boolean hasLetterDigit(String c){
  boolean l=false,d=false;
  for(char ch:c.toCharArray()){if(Character.isLetter(ch))l=true; if(Character.isDigit(ch))d=true;}
  return l&&d;
 }
 static void add(Set<String> out,String c){
  if(c==null)return; c=c.trim().toUpperCase(Locale.ROOT);
  if(c.length()<4||c.length()>12)return;
  if(STOP.contains(c))return;
  if(c.matches("20[0-9]{2}"))return;               // years/dates
  if(c.matches("[0-9]+"))return;                    // pure numbers
  if(!hasLetterDigit(c))return;                     // real codes carry letter+digit; pure words are junk
  if(c.matches(".*(.)\\1{4,}.*"))return;            // AAAAA-like junk
  out.add(c);
 }
 private CouponFetcher(){}
}
