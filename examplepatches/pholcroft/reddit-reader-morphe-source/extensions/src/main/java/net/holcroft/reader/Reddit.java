package net.holcroft.reader;

import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import static net.holcroft.reader.Reader.*;

/** Mapping for Reddit 2026.40.0 (2640091). See RifViewsPatch for hook signatures. */
@SuppressWarnings("unchecked")
final class Reddit {
    private static final String UI = "com.reddit.feeds.ui.";
    private static final String EVENTS = UI + "events.";
    private static final String IMPL = "com.reddit.feeds.impl.ui.events.";

    static Row post(Object section, Object context) throws Exception {
        Object classic = null, bar = null, classicSection = null;
        StringBuilder structure = new StringBuilder();
        if (section.getClass().getName().equals("q0j")) {
            if (flag(section,"e") || flag(section,"g")) return null;
            for (Object part : (Iterable<?>)field(section,"b")) {
                if (part == null) continue;
                String type = part.getClass().getName();
                structure.append(type).append(' ');
                switch (type) {
                    case "rs8": classicSection = part; classic = field(part,"b"); break;
                    case "m0j": case "l0j": bar = field(part,"a"); break;
                }
            }
        } else {
            Object data = field(section,"a");
            if (flag(data,"g") || flag(data,"y")) return null;
            classic = field(data,"o");
            classicSection = field(section,"g");
            bar = field(data,"p");
        }
        if (bar == null || classic == null || classicSection == null) {
            report("Unsupported sections " + structure);
            return null;
        }
        Row row = new Row();
        row.id = str(bar,"e");
        row.score = flag(bar,"l") ? "•" : str(bar,"K");
        row.vote = str(bar,"k");
        row.count = str(bar,"L");
        if (flag(classic,"G") || flag(classic,"z")) return null;
        row.title = str(classic,flag(classic,"x") ? "w" : "p");
        row.community = str(classic,"k");
        row.time = str(classic,"l");
        row.domain = str(classic,"n");
        row.read = flag(classic,"q");
        Object thumbnail = field(classic,"r");
        if (thumbnail != null) {
            Object source = field(thumbnail,"i");
            if (flag(source,"c")) return null; // Reddit handles obfuscated media.
            row.thumbnail = str(source,"a");
        }
        if (row.title.isEmpty() || row.id.isEmpty()) return null;
        String id = row.id, unique = str(bar,"f");
        Object identifier = field(bar,"h"), direction = field(bar,"k"), position = field(bar,"B");
        Function1<Object,Object> send = (Function1<Object,Object>)field(context,"a");
        row.open = () -> send.invoke(event(IMPL+"OnClickOpenComments",id,unique,false,identifier,null,position));
        // Reddit's title action opens the discussion at the post. The count
        // still uses the dedicated jump-to-comments event above.
        row.openPost = () -> send.invoke(event(EVENTS+"OnClickLink",id,unique,false,identifier,false,
                constant("com.reddit.ads.analytics.ClickLocation","TITLE"),null,null,0x340));
        // Same closure as ClassicPostSection.c. Its invoke distinguishes image,
        // video and external links and obtains the app's own transition state.
        if (thumbnail != null && flag(classicSection,"d")) {
            Function1<Boolean,Object> media = (Function1<Boolean,Object>)Class.forName("nl0")
                    .getConstructor(Object.class,Object.class,boolean.class,int.class)
                    .newInstance(classicSection,context,thumbnail.getClass().getName().equals("r140"),3);
            boolean video = thumbnail.getClass().getName().equals("t140");
            row.media = () -> media.invoke(video);
        } else row.thumbnail = "";
        row.share = () -> send.invoke(event(IMPL+"OnClickShare",id,unique,false,null,
                constant(IMPL+"ShareClickOrigin","ACTION_BAR"),0));
        row.overflow = () -> send.invoke(event(EVENTS+"OnOverflowMenuOpened",id,unique,false,
                constant(UI+"OverflowMenuType","POST_DEFAULT"),constant(UI+"OverflowMenuTrigger","MENU_ICON"),identifier));
        if (!flag(bar,"H")) {
            row.up = vote(send,id,identifier,unique,direction,"Up");
            row.down = vote(send,id,identifier,unique,direction,"Down");
        }
        if (row.community.startsWith("r/")) {
            row.communityClick = () -> send.invoke(event(EVENTS+"OnClickSubreddit",id,unique,false,row.community));
        }
        return row;
    }

    private static Row.Action vote(Function1<Object,Object> send, String id, Object identifier,
                                   String unique, Object current, String button) {
        return () -> send.invoke(event(EVENTS+"OnVoteClicked",id,identifier,unique,false,
                constant("com.reddit.ui.compose.ds.VoteButtonDirection",button),current));
    }

    static Row header(Object state) throws Exception {
        Object metadata = field(state,"a"), title = field(state,"c"), actions = field(state,"g");
        if (metadata == null || title == null || flag(metadata,"f") || flag(state,"t")
                || flag(state,"u") || flag(state,"v")) return null;
        Row r = new Row();
        r.header = true;
        r.id = str(metadata,"m");
        r.title = str(title,"a");
        r.time = str(metadata,"c");
        r.author = str(field(metadata,"a"),"b");
        r.community = str(field(metadata,"b"),"b");
        Object vote = field(actions,"b");
        r.vote = str(vote,"a");
        r.canVote = flag(vote,"i");
        r.score = flag(vote,"d") ? "•" : str(vote,"b");
        r.count = str(field(actions,"a"),"a");
        return r.title.isEmpty() ? null : r;
    }

    static void threadActions(Row row, Object element) throws Exception {
        if (!row.canVote) return;
        Object model = field(element,"a");
        Object holder = field(model,"L0");
        Object context = Class.forName("x9g0").getMethod("getValue").invoke(holder);
        Function1<Object,Object> send = (Function1<Object,Object>)field(context,"a");
        String type = "com.reddit.postdetail.refactor.events.VotePostEvent";
        String direction = "com.reddit.domain.model.vote.VoteDirection";
        row.up = () -> send.invoke(event(type,constant(direction,"UP")));
        row.down = () -> send.invoke(event(type,constant(direction,"DOWN")));
    }

    static Row comment(Object state, Object sink) throws Exception {
        Object header = field(state,"j"), body = field(state,"i"), footer = field(state,"k");
        if (header == null || flag(state,"g") || flag(header,"n") || flag(header,"p") || flag(header,"q"))
            return null;
        Row row = new Row();
        row.comment = true;
        row.id = str(state,"b");
        row.depth = (int)field(state,"a");
        row.collapsed = flag(state,"c");
        row.author = str(header,"c");
        row.role = str(header,"i");
        row.time = str(header,"b");
        row.edited = flag(header,"m");
        row.body = str(body,"a");
        // Leave interactive/rich content, hidden spoilers and safety treatments intact.
        if (!row.collapsed && (row.body.isEmpty() || row.body.contains(">!") || row.body.contains("http")
                || row.body.contains("**") || row.body.contains("~~") || row.body.contains("`")
                || row.body.contains("![") || row.body.contains("](") || row.body.contains("i.redd.it")
                || row.body.contains("r/") || row.body.contains("u/"))) return null;
        row.vote = str(state,"f");
        String id = row.id;
        Method dispatch = Class.forName("cfa").getMethod("onEvent", Class.forName("jq9"));
        dispatch.setAccessible(true);
        row.open = () -> dispatch.invoke(sink,event("voz",id));
        row.overflow = () -> dispatch.invoke(sink,event("xpz",id));
        if (footer != null) {
            if (!flag(footer,"g")) row.score = str(footer,"a");
            if (flag(footer,"d")) row.reply = () -> dispatch.invoke(sink,event("woz",id));
            if (flag(footer,"e")) {
                String type = "com.reddit.domain.model.vote.VoteDirection";
                row.up = () -> dispatch.invoke(sink,event("lrz",constant(type,"UP"),id));
                row.down = () -> dispatch.invoke(sink,event("lrz",constant(type,"DOWN"),id));
            }
        }
        return row;
    }
}
