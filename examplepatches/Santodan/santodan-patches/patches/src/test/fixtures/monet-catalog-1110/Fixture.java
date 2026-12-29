import a.*;
import java.util.*;
import android.content.Context;
import android.os.Handler;
import software.santodan.extension.monetchannels.*;

public class Fixture {
    static final String OWNER="com.nuvio.santodan";
    static final Context context=new Context();
    static void check(boolean ok,String message) { if(!ok)throw new AssertionError(message); }
    static String[] channel(long id,String key,String title) { return new String[]{Long.toString(id),OWNER,"santodan-launcher/"+key,title,"TYPE_PREVIEW"}; }
    static List<r31> items(String selected) { return (List<r31>)(Iterable<?>)MonetCatalogChannels.rowItems1110(Collections.emptyList(),selected); }
    static String label(Object choice) { return (String)eu4.label.f(choice,new r92(),0); }
    static c34 picker(b61 row,Object selected,boolean nativeEmpty) {
        List<Object> options=new ArrayList<>();
        if(!nativeEmpty) {
            for(a61 mode:a61.values())if(mode.ordinal()<4)options.add(new xr5(mode));
            for(String[] entry:context.resolver.rows)options.add(new wr5(new go5(entry[2],entry[3],Long.parseLong(entry[0]))));
        }
        t82 names=(value,composer,flags)->{
            if(!(value instanceof yr5))throw new AssertionError("Native primary received synthetic ID");
            return value instanceof xr5?((xr5)value).a.name():((wr5)value).a.b;
        };
        t82 secondary=(value,composer,flags)->{check(value instanceof yr5,"Native secondary received synthetic ID");return "native details";};
        e82 action=value->{check(value instanceof yr5,"Native auxiliary callback received synthetic ID");return Boolean.TRUE;};
        e82 key=value->{check(value instanceof yr5,"Native key extractor received synthetic ID");return ((yr5)value).a();};
        c34 callback=new c34();
        int queries=context.resolver.queries;
        MonetCatalogChannels.preparePicker(row);
        MonetCatalogChannels.contentPicker1110("Content",options,selected,names,true,secondary,key,
            Set.of(),Set.of(),action,callback,(c82)()->null,new r92(),11,22,7968);
        check(context.resolver.queries==queries,"Composition queried TvProvider");
        check(eu4.defaults==7968,"Native default mask changed");
        return callback;
    }
    static String catalog(String name) {
        for(Object choice:eu4.choices)if(choice instanceof String&&label(choice).equals(name))return (String)choice;
        throw new AssertionError("Missing catalog "+name);
    }
    public static void run() {
        NativeLayout.modern=true;NativeLayout.v1110=true;
        context.resolver.rows.add(channel(1,"action","Action"));context.resolver.rows.add(channel(2,"drama","Drama"));
        fi7.channels.put(1L,List.of(new zh7(OWNER,1,"shared"),new zh7(OWNER,1,"exclusive")));
        fi7.channels.put(2L,List.of(new zh7(OWNER,2,"shared")));
        zz4 model=new zz4();k39 combined=(k39)MonetCatalogChannels.wrap(model.A);
        CatalogRefresh.resume(context);Handler.drain();
        check(context.resolver.observers.size()==2,"Missing foreground subscription");
        check(fi7.lastLimit==101,"Native channel-read bound changed");
        check(((List)model.A.value).isEmpty()&&model.A.writes==0&&combined.writes>0,"Independent revision wrote Recommendations or did not refresh");
        b61 normal=new b61(OWNER);c34 callback=picker(normal,new xr5(a61.RECOMMENDATIONS),false);
        String action=catalog("Action"),drama=catalog("Drama");
        check(eu4.choices.size()==6,"Native channel choices duplicated instead of replaced");
        check(eu4.choices.stream().filter(v->v instanceof String).count()==2,"Wrong catalog choices");
        Set<Object> keys=new HashSet<>();for(Object choice:eu4.choices)check(keys.add(eu4.first.a(choice)),"Duplicate native/catalog picker key");
        check(MonetCatalogChannels.owner(action).equals(OWNER)&&MonetCatalogChannels.owner(OWNER).equals(OWNER),"Real app icon owner");
        check(eu4.secondary.f(action,null,0).equals(""),"Catalog section label must be non-null and empty");
        // Native B1 compares adjacent section labels and dereferences a changed label.
        String previousSection=null;
        for(Object choice:eu4.choices) {
            String section=(String)eu4.secondary.f(choice,new r92(),0);
            if(!Objects.equals(section,previousSection))check(section.length()>=0,"Section renderer failed");
            previousSection=section;
        }
        check(eu4.first.a(action).equals(action)&&eu4.first.a(drama).equals(drama)&&!eu4.first.a(action).equals(eu4.first.a(drama)),"Catalog picker keys collide");
        check(eu4.second.a(action).equals(Boolean.TRUE),"Auxiliary callback not mapped");
        check(eu4.callback.a(action)==callback,"Native callback result lost");
        check(((xr5)callback.selected).a==a61.RECOMMENDATIONS,"Native mode changed");
        check(callback.l.lastPackages.equals(List.of(action))&&callback.l.lastChannel==null,"Stable selection/channel-clear persistence");
        b61 selected=new b61(action);selected.E=List.of("own-hidden");
        callback=picker(selected,new xr5(a61.RECOMMENDATIONS),false);
        check(eu4.selected.equals(action)&&label(eu4.selected).equals("Action"),"Saved catalog not selected");
        check(MonetCatalogChannels.contentLabel("Recommendations",selected).equals("Action"),"Catalog label missing");
        List<r31> actionItems=items(action),dramaItems=items(drama);
        check(actionItems.size()==2&&dramaItems.size()==1,"Catalogs depend on empty Recommendations");
        check(actionItems.get(0).y.equals("shared")&&actionItems.get(0).l.equals("Action"),"Native key/channel-name conversion");
        check(MonetCatalogChannels.matches(actionItems.get(0),action)&&MonetCatalogChannels.matches(actionItems.get(0),drama),"Shared title membership");
        check(!MonetCatalogChannels.matches(actionItems.get(1),drama),"Catalog isolation");
        check(!MonetCatalogChannels.matches(new r31("other","shared",1,"Action"),action),"Foreign app membership");
        check(MonetCatalogChannels.hidden1110(Set.of("global-hidden"),selected.E,selected).equals(new LinkedHashSet<>(List.of("own-hidden"))),"Catalog hidden-title isolation");
        check(MonetCatalogChannels.hidden1110(Set.of("global-hidden"),normal.E,normal).contains("global-hidden"),"Native hidden-title semantics changed");
        // Native 1.1.10 may pass Kotlin's shared empty list; ordinary rows must get that same object back.
        Iterable<?> shared=Collections.emptyList();
        check(MonetCatalogChannels.rowItems1110(shared,OWNER)==shared&&MonetCatalogChannels.rowItems1110(shared,null)==shared,"Native list replaced for ordinary row");
        // 1.1.10 Seerr media rows have no native selected app; even a stale catalog package must stay unselected.
        b61 seerr=new b61(action);seerr.v=a61.SEERR;seerr.E=List.of("seerr-hidden");
        check(MonetCatalogChannels.selection(seerr)==null,"Seerr row gained a selection");
        check(MonetCatalogChannels.contentLabel("Requests",seerr).equals("Requests"),"Seerr label replaced");
        check(MonetCatalogChannels.hidden1110(Set.of("global-hidden"),seerr.E,seerr).equals(new LinkedHashSet<>(List.of("global-hidden","seerr-hidden"))),"Seerr hidden semantics changed");
        for(a61 mode:new a61[]{a61.TRAKT,a61.ADDON}) {seerr.v=mode;check(MonetCatalogChannels.selection(seerr)==null,"Feed row gained a selection");}
        b61 none=new b61(OWNER);none.g=List.of();check(MonetCatalogChannels.selection(none)==null,"Row without an app gained a selection");
        Map<String,Object> apps=Map.of(OWNER,1);
        check(MonetCatalogChannels.allowed(apps,action)&&MonetCatalogChannels.allowed(apps,OWNER)&&!MonetCatalogChannels.allowed(Map.of(),action)&&!MonetCatalogChannels.allowed(apps,"other.app"),"Restricted profile app check");
        go5 filter=new go5("channel","Action",1);
        check(MonetCatalogChannels.matches110(actionItems.get(0),action,filter)&&cw8.owner.equals(OWNER)&&cw8.filter==filter,"Native channel filter lost");
        check(!MonetCatalogChannels.matches110(actionItems.get(0),action,new go5("other","Other",2)),"Native filter bypassed");
        check(MonetCatalogChannels.matches110(actionItems.get(0),OWNER,filter),"Normal native filter changed");
        List<g06> sources=(List<g06>)MonetCatalogChannels.sources(List.of(),new LinkedHashMap<>(),Set.of(OWNER),Locale.ENGLISH);
        check(sources.size()==1&&sources.get(0).a.equals(OWNER)&&!sources.get(0).d,"Real app source lost with Recommendations disabled");
        check(items(action).size()==2,"Disabled aggregate emptied independent catalog");
        check(!MonetCatalogChannels.disabled(Set.of(action),actionItems.get(0))&&MonetCatalogChannels.disabled(Set.of(action,drama),actionItems.get(0)),"Shared-source disabled semantics");
        check(MonetCatalogChannels.disabled(Set.of(OWNER),actionItems.get(0)),"Disabled real owner ignored");
        // Ordinary choices, including native channel filters, preserve their native objects/actions.
        wr5 ordinary=new wr5(new go5("native-other","Other",99));
        check(eu4.callback.a(ordinary)==callback&&callback.selected==ordinary&&callback.l.lastChannel==ordinary.a&&callback.l.lastPackages.equals(List.of(OWNER)),"Leaving a catalog broke native channel selection");
        callback=picker(selected,new xr5(a61.RECOMMENDATIONS),true);
        check(eu4.choices.size()==5&&eu4.selected.equals(action),"Native channel-query failure hides base modes/catalogs");
        picker(new b61("other.app"),new xr5(a61.RECOMMENDATIONS),true);
        check(eu4.choices.isEmpty(),"Ordinary app loading/empty picker changed");
        int reads=fi7.reads,revision=combined.writes;
        context.resolver.change();context.resolver.change();Handler.drain();
        check(fi7.reads==reads+2&&combined.writes==revision,"Provider notifications not coalesced or equal snapshots churn");
        context.resolver.fail=true;int queries=context.resolver.queries;context.resolver.change();Handler.drain();
        check(items(action).size()==2&&context.resolver.queries-queries==4,"Failed reads not retained/bounded");context.resolver.fail=false;
        fi7.fail=true;context.resolver.change();Handler.drain();check(items(action).size()==2,"Null program result erased snapshot");fi7.fail=false;
        context.resolver.nullRead=true;context.resolver.change();Handler.drain();check(items(action).size()==2,"Null channel result erased snapshot");context.resolver.nullRead=false;
        // Recreated numeric channel ID, same stable owner/provider selection, new native metadata.
        context.resolver.rows.set(0,channel(11,"action","Renamed"));
        fi7.channels.put(11L,List.of(new zh7(OWNER,11,"new")));context.resolver.change();Handler.drain();
        picker(selected,new xr5(a61.RECOMMENDATIONS),false);
        check(catalog("Renamed").equals(action)&&eu4.selected.equals(action),"Numeric recreation changed saved catalog identity");
        check(items(action).size()==1&&items(action).get(0).y.equals("new")&&items(action).get(0).k==11&&items(action).get(0).l.equals("Renamed"),"New channel contents/name not refreshed");
        check(combined.writes>revision&&model.A.writes==0,"Catalog-only revision not independent");
        fi7.channels.put(11L,List.of());context.resolver.change();Handler.drain();picker(selected,new xr5(a61.RECOMMENDATIONS),false);
        check(catalog("Renamed").equals(action)&&items(action).isEmpty(),"Empty catalog no longer selectable");
        context.resolver.rows.set(0,channel(22,"action","Renamed"));fi7.channels.put(22L,List.of());
        context.resolver.change();Handler.drain();picker(selected,new xr5(a61.RECOMMENDATIONS),false);
        check(eu4.choices.size()==6&&catalog("Renamed").equals(action),"Empty-channel recreation retained stale native ID or duplicated a native choice");
        context.resolver.rows.remove(0);context.resolver.change();Handler.drain();picker(selected,new xr5(a61.RECOMMENDATIONS),false);
        check(eu4.selected.equals(action)&&label(action).equals("Unavailable catalog")&&items(action).isEmpty(),"Unavailable selection discarded");
        context.resolver.change();CatalogRefresh.pause(context);Handler.drain();
        check(context.resolver.observers.isEmpty(),"Pause leaked observers");
        int late=context.resolver.queries;MonetCatalogChannels.reader(context,null,512,null);MonetCatalogChannels.programs(List.of());
        check(context.resolver.queries==late,"Late native scan replaced foreground snapshot");
        context.resolver.rows.add(channel(12,"action","Restored"));fi7.channels.put(12L,List.of(new zh7(OWNER,12,"restored")));
        CatalogRefresh.resume(context);Handler.drain();check(items(action).get(0).y.equals("restored"),"Resume did not recover");
        CatalogRefresh.pause(context);check(context.resolver.observers.isEmpty()&&Handler.pending.isEmpty(),"Observer/worker leak");
    }
}
