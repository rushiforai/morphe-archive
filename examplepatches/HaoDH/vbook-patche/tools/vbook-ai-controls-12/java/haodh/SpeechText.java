package haodh;
import java.text.Normalizer;
import java.util.Locale;
/** TTS-only title composition; never rewrites chapter storage or reading layout. */
public final class SpeechText {
 private static String key(String text){return Normalizer.normalize(text,Normalizer.Form.NFC).replace('\u00a0',' ').trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 public static String join(String title,String separator,String body){
  String expected=key(title);
  if(expected.isEmpty())return title+separator+body;
  int start=0;boolean matched=false;
  while(start<body.length()){
   int end=body.indexOf('\n',start);if(end<0)end=body.length();
   String line=key(body.substring(start,end));
   if(!line.isEmpty()&&!line.equals(expected))break;
   if(line.equals(expected))matched=true;
   start=end<body.length()?end+1:end;
  }
  // Only exact complete leading title lines qualify; matching prose is retained.
  if(!matched)return title+separator+body;
  return title+(start<body.length()?separator+body.substring(start):"");
 }
}
