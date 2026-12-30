package app.morphe.extension.chmate;
import java.util.*;
public final class MediaAttachmentOrderTest {
 public static void main(String[] args){
  String album="https://imgur.com/a/EPEfjNv",yt="https://youtu.be/XqZsoesa55w",thumb="https://i.ytimg.com/vi/XqZsoesa55w/hqdefault.jpg",a="https://i.imgur.com/A.png",b="https://i.imgur.com/B.png";int checks=0;
  for(String video:Arrays.asList(yt,thumb)){
   String body=album+"\n"+yt;Map<String,Integer> map=new LinkedHashMap<>();map.put(a,0);map.put(b,0);
   if(!MediaAttachmentOrder.reorder(body,Arrays.asList(video,a,b),map).equals(Arrays.asList(a,b,video)))throw new AssertionError("album first");checks++;
   body=yt+"\n"+album;map.replaceAll((k,v)->yt.length()+1);
   if(!MediaAttachmentOrder.reorder(body,Arrays.asList(video,a,b),map).equals(Arrays.asList(video,a,b)))throw new AssertionError("album last");checks++;
  }
  String body=album+"\n"+yt;Map<String,Integer> map=new LinkedHashMap<>();map.put(a,0);map.put(b,0);
  if(!MediaAttachmentOrder.reorder(body,Arrays.asList(a,b,yt),map).equals(Arrays.asList(a,b,yt)))throw new AssertionError("repeat stable");checks++;
  if(!MediaAttachmentOrder.reorder(body,Arrays.asList(yt,a),Collections.emptyMap()).equals(Arrays.asList(yt,a)))throw new AssertionError("unresolved unchanged");checks++;
  if(!MediaAttachmentOrder.reorder(a+"\n"+body,Arrays.asList(a,yt),Collections.singletonMap(a,a.length()+1)).equals(Arrays.asList(a,yt)))throw new AssertionError("earlier direct image preserved");checks++;
  String gif="https://i.imgur.com/LIGRC6S.gif",mp4="https://files.catbox.moe/9xr8sp.mp4",poster="https://poster.example/video.jpg";
  body=gif+"\n"+mp4;
  if(!MediaAttachmentOrder.reorder(body,Arrays.asList(mp4,gif),Collections.emptyMap()).equals(Arrays.asList(gif,mp4)))throw new AssertionError("mixed GIF/video order");checks++;
  if(!MediaAttachmentOrder.reorder(body,Arrays.asList(poster,gif),Collections.singletonMap(poster,MediaAttachmentOrder.sourcePosition(body,mp4))).equals(Arrays.asList(gif,poster)))throw new AssertionError("generated video poster order");checks++;
  if(!"https://i.imgur.com/1lAUY8Y.mp4".equals(ImgurDirectVideos.canonical("http://i.imgur.com/1lAUY8Y.mp4")))throw new AssertionError("scheme canonicalization");checks++;
  if(MediaAttachmentOrder.sourcePosition("i.imgur.com/1lAUY8Y.mp4", "https://i.imgur.com/1lAUY8Y.mp4")!=0)throw new AssertionError("bare URL source");checks++;
  System.out.println("Attachment order: "+checks+" checks passed");
 }
}
