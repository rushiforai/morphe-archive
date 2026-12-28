import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.BufferedInputStream;
import java.util.*;
import java.util.zip.ZipFile;

public final class VerifyMenuCalls {
    static final String FEED="Le/e/a/FollowFeed;->";
    static final String PLAY="Le/e/a/LocalPlaylists;->";
    static final String MENU="Le/e/a/MenuOptions119;->";
    static final String ACT="Landroid/app/Activity;";
    static final String CTX="Landroid/content/Context;";
    static final String M="Landroid/view/Menu;";
    static final String PRED=FEED+"searchPageD11("+ACT+")Z";
    static final String QUEUE=MENU+"playlistQueueD11("+ACT+M+")V";
    static final String TITLE=MENU+"queueTitleD11("+CTX+")Ljava/lang/String;";
    static final Set<String> owners=Set.of("Lcom/sauzask/nicoid/NicoidNicorepoActivity;","Le/e/a/FollowFeed;","Le/e/a/LocalPlaylists;","Le/e/a/MenuOptions119;","Le/e/a/QueueUi120;","Le/e/a/MenuOptions119$$ExternalSyntheticLambda19;");
    static void order(Map<String,List<String>> map,String caller,String... targets){
        var calls=map.get(caller);
        if(calls==null)throw new IllegalStateException("absent "+caller);
        int previous=-1;
        for(String target:targets){
            int at=calls.subList(previous+1,calls.size()).indexOf(target);
            if(at<0)throw new IllegalStateException(caller+" missing ordered "+target+" "+calls);
            previous+=at+1;
        }
    }
    public static void main(String[] args)throws Exception{
        var calls=new HashMap<String,List<String>>();
        try(var zip=new ZipFile(args[0])) {
            for(var e:Collections.list(zip.entries())) {
                if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
                try(var in=new BufferedInputStream(zip.getInputStream(e))) {
                    var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in);
                    for(var c:d.getClasses()){
                        if(!owners.contains(c.getType()))continue;
                        for(var m:c.getMethods()){
                            if(m.getImplementation()==null)continue;
                            var seq=new ArrayList<String>();
                            for(var i:m.getImplementation().getInstructions()){
                                if(i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference ref)seq.add(ref.toString());
                            }
                            if(calls.put(m.toString(),seq)!=null)throw new IllegalStateException("duplicate "+m);
                        }
                    }
                }
            }
        }
        order(calls,"Lcom/sauzask/nicoid/NicoidNicorepoActivity;->onCreateOptionsMenu("+M+")Z",PLAY+"menuOrFeed("+ACT+M+")Z",FEED+"appendSearch259("+ACT+M+")V");
        order(calls,PLAY+"menuOrFeed("+ACT+M+")Z",PLAY+"options("+ACT+M+")Z");
        order(calls,PLAY+"options("+ACT+M+")Z",QUEUE);
        order(calls,FEED+"appendSearch259("+ACT+M+")V",PRED,M+"->removeItem(I)V",M+"->findItem(I)Landroid/view/MenuItem;");
        order(calls,FEED+"openSearch259("+ACT+")Z",PRED);
        order(calls,PRED,"Le/e/a/TabRoutes228;->screen("+ACT+")Ljava/lang/String;");
        order(calls,QUEUE,M+"->removeItem(I)V",TITLE,M+"->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;","Le/e/a/MenuOptions119$$ExternalSyntheticLambda19;-><init>("+ACT+")V");
        order(calls,"Le/e/a/MenuOptions119$$ExternalSyntheticLambda19;->onMenuItemClick(Landroid/view/MenuItem;)Z",MENU+"lambda$3("+ACT+"Landroid/view/MenuItem;)Z");
        order(calls,MENU+"lambda$3("+ACT+"Landroid/view/MenuItem;)Z","Le/e/a/ManualQueue119;->show("+ACT+")V");
        order(calls,"Le/e/a/QueueUi120;->show("+ACT+")V",TITLE);
        System.out.println("PASS: applied NicoRepo activity routing, shared predicate and existing queue dialog listener verified");
    }
}
