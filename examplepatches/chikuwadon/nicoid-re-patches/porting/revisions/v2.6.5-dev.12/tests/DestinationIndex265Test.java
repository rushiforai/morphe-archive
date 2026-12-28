package e.e.a;
import java.util.*;
/** No Android APIs or authenticated traffic: synthetic hierarchy, input, sorting & high cardinality. */
public class DestinationIndex265Test {
    static int n;
    static void yes(boolean b){n++;if(!b)throw new AssertionError(n);}
    public static void main(String[] args){
        DestinationIndex265 ix=new DestinationIndex265(false);
        ix.group("","未分類");ix.group("a","音楽");ix.group("b","別フォルダ");ix.group("x","空");
        ix.list("","","未分類の動画",0);ix.list("p1","a","ﾃｽﾄ",0);ix.list("p2","a","てすと",2);ix.list("p3","b","テスト",10);ix.list("p4","b","鏡",10);
        yes(ix.visible(null,"",null).size()==4);yes(ix.visible("","",null).size()==1);
        yes(ix.visible("a","",null).size()==2);yes(ix.visible("a","","p1").size()==1);yes(ix.visible("x","",null).isEmpty());
        yes(ix.visible("x","てすと",null).size()==3);yes(ix.visible(null,"ﾃｽﾄ",null).size()==3);
        yes(ix.visible(null,"音楽",null).size()==2);yes(ix.visible(null,"p3",null).get(0).parent.equals("b"));
        yes(ix.visible(null,"not in snapshot",null).isEmpty());yes(ix.lists.get("p1").ambiguous&&ix.lists.get("p2").ambiguous&&!ix.lists.get("p3").ambiguous);
        yes(ix.groups.get("a").count==2);yes(ix.visible("","","").isEmpty());
        DestinationIndex265 remote=new DestinationIndex265(true);remote.list("4",null,"Alpha",-1);remote.list("2",null,"Beta",2);
        yes(remote.visible(null,"",null).get(0).id.equals("4"));yes(remote.visible(null,"ＡＬＰＨＡ",null).get(0).count==-1);
        for(int i=0;i<10000;i++)ix.list("large-"+i,"b","x-"+i,-1);
        for(int i=0;i<10000;i+=37){String id="large-"+i;yes(ix.visible("a",id,null).stream().anyMatch(x->id.equals(x.id)&&x.parent.equals("b")));}
        System.out.println("DestinationIndex265: "+n+" checks passed (host JVM; 10,000 destinations)");
    }
}
