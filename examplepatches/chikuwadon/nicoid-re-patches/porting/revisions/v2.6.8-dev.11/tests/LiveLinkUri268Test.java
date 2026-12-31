package e.e.a;
public final class LiveLinkUri268Test {
    static int checks;
    static void expect(String actual,String expected) {
        checks++; if (expected==null?actual!=null:!expected.equals(actual)) throw new AssertionError("expected="+expected+" actual="+actual);
    }
    public static void main(String[] args) {
        String id="lv352059828", u="https://live.nicovideo.jp/watch/"+id;
        for (String s:new String[]{u,u+"?ref=watch",u+"#123",u+"?t=1#top",u+"/",u.replace(".jp/",".jp:443/"),u.replace("live.nicovideo","LIVE.NICOVIDEO")}) expect(LiveLinkUri268.uri(s),id);
        for(String s:new String[]{u.replace("https:","http:"),u.replace("/watch/","/gate/"),u.replace("/live.","/live2."),u.replace("/live.","/sp.live."),"nicoid-re://live/"+id,"https://nico.ms/"+id})expect(LiveLinkUri268.uri(s),id);
        for(String s:new String[]{"",null,"lv123","https://example.com/watch/lv123",u.replace("/live.","/live.nicovideo.jp.evil."),u.replace("/live.","/attacker@live."),u.replace(".jp/",".jp:1234/"),u.replace(".jp/",".jp:/"),u.replace("https:","file:"),u+"/bad",u+"//",u+"x",u.replace("watch/","watch%2F"),u.replace("lv3","%6cv3"),u.replace(id,"lv１２３"),u.replace(id,"lv١٢٣"),u.replace(id,"lv"),u.replace(id,"lv1234567890123456"),u.replace("/watch/","/a/../watch/"),u.replace("/watch/","/"),"https://www.nicovideo.jp/watch/sm9", "https://example.com/?link="+u})expect(LiveLinkUri268.uri(s),null);
        expect(LiveLinkUri268.uri("https://live.nicovideo.jp/watch/lv123456789012345"),"lv123456789012345");
        expect(LiveLinkUri268.text(id,true),id);expect(LiveLinkUri268.text(id,false),null);
        expect(LiveLinkUri268.text("配信中\n"+u+" です",false),id);
        expect(LiveLinkUri268.text("https://evil.example/path/"+u,false),null);
        expect(LiveLinkUri268.text(u+" https://www.nicovideo.jp/watch/sm9",false),null);
        expect(LiveLinkUri268.text("https://www.nicovideo.jp/watch/sm9 "+u,false),null);
        expect(LiveLinkUri268.text(u+" https://live.nicovideo.jp/watch/lv9",false),null);
        expect(LiveLinkUri268.text(u+" "+u,false),id);
        expect(LiveLinkUri268.text(u.replace("/watch/","/"),true),id);
        expect(LiveLinkUri268.text("https://nico.ms/watch/"+id,true),id);
        for(String h:new String[]{"live.nicovideo.jp","live2.nicovideo.jp","sp.live.nicovideo.jp"})
            for(String s:new String[]{"https","http"}) for(String path:new String[]{"watch","gate"})
                for(int n=1;n<=15;n++){
                    String x="lv"+("123456789012345").substring(0,n);
                    expect(LiveLinkUri268.uri(s+"://"+h+"/"+path+"/"+x+"?q=a%2Fb#t"),x);
                }
        System.out.println("LiveLinkUri268: "+checks+" parse/share/legacy cases OK");
    }
}
