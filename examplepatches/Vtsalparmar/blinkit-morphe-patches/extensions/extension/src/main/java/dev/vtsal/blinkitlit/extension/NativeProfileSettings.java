package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/** Insert a fresh, local HeaderComponentData with native text styling, no copied actions or tracking. */
public final class NativeProfileSettings {
    private static final String ID = "community_local_settings_v8";
    private static final String LINK = "grofers://community-local-settings-v8";
    private static final String PROFILE = "com.blinkit.consumerapp.ui.screens.profile.views.";
    private static final String MODEL = "com.blinkit.commonwidgetized.compose.models.component.CwComposeComponentModel";
    private static final String RESPONSE = "com.blinkit.commonwidgetized.compose.models.response.";
    private static final String ELEMENT = "com.blinkit.commons.compose.data.elements.";
    private static final String ACTION = "com.blinkit.commons.core.actions.base.";
    private static final String DEEP = "com.blinkit.commons.ui.base.action.blinkitaction.models.BlinkitDeeplinkActionData";
    private static final String HEADER = "com.blinkit.quickdelivery.ui.components.header.HeaderComponentData";
    private static volatile android.app.Application application;
    static void install(android.app.Application app){application=app;}
    private NativeProfileSettings() {}
    private static Class<?> type(String n) throws ClassNotFoundException { return Class.forName(n); }
    private static Object field(Object o, String n) throws ReflectiveOperationException {
        Field f = o.getClass().getDeclaredField(n); f.setAccessible(true); return f.get(o);
    }
    private static String id(Object component) throws ReflectiveOperationException {
        Object i = field(component, "identity");
        return i == null ? "" : String.valueOf(field(i, "id"));
    }
    /** Native converter e.c(ImageData) recognizes resourceId as a Resource source.
     * Construct new local media without actions, tracking or remote URLs. */
    private static Object localMedia(boolean arrow){
        android.app.Application app=application;if(app==null)return null;
        try{
            int resource=ProfileEntryArtwork.resource(app,arrow);if(resource==0)return null;
            Class<?> image=type(ELEMENT+"ImageData"),media=type(ELEMENT+"MediaData");
            double size=arrow?16d:24d;
            Object data=image.getConstructor(String.class,Integer.class,Float.class,Double.class,Double.class,int.class)
                .newInstance(null,resource,1f,size,size,0);
            return media.getConstructor(String.class,type(ELEMENT+"IconData"),image,type(ELEMENT+"LottieData"),type(ELEMENT+"VideoData"))
                .newInstance("image",null,data,null,null);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    public static void insert(List list) {
        if (!(list instanceof java.util.ArrayList) || list.isEmpty()) return;
        try {
            Object template = null; int index = 0;
            for (int i = 0; i < list.size(); i++) {
                Object c = list.get(i);
                if (c == null || !MODEL.equals(c.getClass().getName())) continue;
                String id = id(c);
                if (ID.equals(id)) return;
                if ("profile_header".equals(id)) index = i + 1;
                Object d = field(c, "data");
                if (d == null || !HEADER.equals(d.getClass().getName()) || "profile_header".equals(id)) continue;
                if (field(d, "title") != null && (template == null || "app_update".equals(id))) template = c;
            }
            if (template == null) return;
            Class<?> text = type(ELEMENT+"TextData"), icon = type(ELEMENT+"IconData"), media = type(ELEMENT+"MediaData"), tag = type(ELEMENT+"TagData");
            Object title = field(field(template,"data"),"title");
            // The three strings are text, color and typography. Build fresh text: no inherited click/tracking data.
            Object localText = text.getConstructor(String.class,String.class,String.class,int.class)
                .newInstance("Patches Settings",(String)field(title,"color"),(String)field(title,"typography"),0);
            Object header = type(HEADER).getConstructor(text,text,text,text,text,icon,media,icon,media,tag)
                .newInstance(localText,null,null,null,null,null,localMedia(false),null,localMedia(true),null);
            Class<?> deep = type(DEEP);
            Object link = deep.getConstructor(String.class,int.class).newInstance(LINK,0);
            Class<?> action = type(ACTION+"ActionData"), event = type(ACTION+"CwComposeEvents"), interaction = type(ACTION+"CwComposeInteractions");
            Object localAction = action.getConstructor(String.class,Object.class,String.class,type(ACTION+"ActionData$TriggerConfig"))
                .newInstance("blinkit_deeplink",link,ID,null);
            Object click = event.getConstructor(List.class,String.class).newInstance(Collections.singletonList(localAction),null);
            Object interactions = interaction.getConstructor(event,event).newInstance(click,null);
            Class<?> ident = type(RESPONSE+"CwComposeIdentity");
            Object identity = ident.getConstructor(String.class,String.class).newInstance(ID,ID);
            Object row = type(MODEL).getConstructor(ident,String.class,type("com.blinkit.commonwidgetized.compose.models.component.UniversalComposeData"),
                String.class,java.util.Map.class,interaction,type(RESPONSE+"CwComponentLayoutConfig"),type(RESPONSE+"CwStickyComponents"),
                type("com.blinkit.analytics.consumer.models.common.TrackingData"))
                .newInstance(identity,field(template,"type"),header,null,null,interactions,field(template,"layoutConfig"),null,null);
            list.add(Math.min(index,list.size()),row);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Missing or incompatible template: leave original list exactly as it was.
        }
    }
    public static boolean handle(Context c,Object action) {
        if (action == null || !DEEP.equals(action.getClass().getName())) return false;
        try {
            if (!LINK.equals(action.getClass().getMethod("e").invoke(action))) return false;
        } catch (ReflectiveOperationException | RuntimeException ignored) { return false; }
        Context current = c;
        for(int i=0;i<8 && current!=null;i++) {
            if(current instanceof Activity) {
                Activity a=(Activity)current;
                String n=a.getClass().getName();
                if(!a.isFinishing() && (n.equals(PROFILE+"ProfileActivity") || n.equals(PROFILE+"ProfileCwActivity"))) {
                    try { CommunityTransitions.openSettings(a); } catch(RuntimeException ignored) {}
                }
                break;
            }
            if(!(current instanceof ContextWrapper)) break;
            Context next=((ContextWrapper)current).getBaseContext();
            if(next==current) break; current=next;
        }
        return true;
    }
}
