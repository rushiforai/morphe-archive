package app.morphe.extension.chmate;

import java.util.*;
import java.util.regex.*;

/** Insert resolved album media at its source URL, preserving other native attachments. */
final class MediaAttachmentOrder {
    private static final Pattern YOUTUBE=Pattern.compile("(?:youtu\\.be/|youtube\\.com/(?:watch\\?[^\\s]*?v=|embed/)|(?:i\\.ytimg\\.com|img\\.youtube\\.com)/vi(?:_webp)?/)([A-Za-z0-9_-]{11})");
    static List<String> reorder(String body,Collection<String> urls,Map<String,Integer> resolved){
        if(body==null||urls.size()<2)return new ArrayList<>(urls);
        Map<String,Integer> positions=new HashMap<>(),videos=new HashMap<>();
        for(String source:PreviewUrls.extract(body,4096)){
            int at=sourcePosition(body,source);
            if(at<0)continue;
            positions.merge(ImgurDirectVideos.canonical(source),at,Math::min);
            String video=videoId(source);if(video!=null)videos.merge(video,at,Math::min);
        }
        ArrayList<String> result=new ArrayList<>(urls),ordered=new ArrayList<>();
        Map<String,Integer> order=new HashMap<>();
        for(String url:result){
            int position=Math.min(positions.getOrDefault(ImgurDirectVideos.canonical(url),Integer.MAX_VALUE),resolved.getOrDefault(url,Integer.MAX_VALUE));
            String video=videoId(url);if(video!=null)position=Math.min(position,videos.getOrDefault(video,Integer.MAX_VALUE));
            if(position!=Integer.MAX_VALUE){order.put(url,position);ordered.add(url);}
        }
        // Keep unknown native attachments in their existing slots and preserve
        // the order within one album or between a file and its poster.
        ordered.sort(Comparator.comparingInt(order::get));
        int next=0;
        for(int i=0;i<result.size();i++)if(order.containsKey(result.get(i)))result.set(i,ordered.get(next++));
        return result;
    }
    static int sourcePosition(String body,String url){
        if(body==null||url==null)return -1;
        int at=body.indexOf(url);
        if(at>=0)return at;
        int scheme=url.indexOf("://");
        if(scheme<0)return -1;
        String tail=url.substring(scheme+3);
        at=body.indexOf(tail);
        return at;
    }
    private static String videoId(String url){if(url==null)return null;Matcher m=YOUTUBE.matcher(url);return m.find()?m.group(1):null;}
    private MediaAttachmentOrder(){}
}
