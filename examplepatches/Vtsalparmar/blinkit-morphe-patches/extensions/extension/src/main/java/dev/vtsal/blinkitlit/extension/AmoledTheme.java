package dev.vtsal.blinkitlit.extension;

import android.app.Application;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/** Process-scoped opt-in with the app's own native and Compose appearance gates. */
public final class AmoledTheme {
    private static volatile boolean active;
    private static boolean initialized;
    private AmoledTheme(){}
    public static synchronized void install(Application app){
        if(initialized)return;
        RuntimePreferences.install(app);
        active=RuntimePreferences.amoledEnabled();
        initialized=true;
    }
    static boolean active(){return active;}
    private static boolean isDark(Object mode){return mode instanceof Enum && "DARK".equals(((Enum<?>)mode).name());}
    private static final class Native {
        static final Field mode=field("com.zomato.ui.atomiclib.utils.g","a");
    }
    private static Field field(String type,String name){
        try{return Class.forName(type).getField(name);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
    static Boolean currentNight(){
        try{
            Object mode=Native.mode==null?null:Native.mode.get(null);
            if(mode instanceof Enum){
                String name=((Enum<?>)mode).name();
                if("LIGHT".equals(name))return Boolean.FALSE;
                if("DARK".equals(name))return Boolean.TRUE;
            }
        }catch(IllegalAccessException|RuntimeException|LinkageError ignored){}
        return null;
    }
    static boolean darkActive(){
        if(!active)return false;
        try{return Native.mode!=null&&isDark(Native.mode.get(null));}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return false;}
    }
    public static void attachAddressPicker(Object fragment,android.view.View root){
        if(!active||root==null||fragment==null||
            !"com.blinkit.consumerapp.ui.screens.address.searchAddress.view.SearchAddressBottomSheet".equals(fragment.getClass().getName()))return;
        OrderHistoryAppearance.attachAddress(root);
    }
    private static int feed(int color){
        if(!active)return color;
        int result=AmoledPalette.feedSurface(color);
        return result!=color&&darkActive()?result:color;
    }
    public static void panel(android.view.View view,int color){
        view.setBackgroundColor(view instanceof android.widget.ImageView||view instanceof android.widget.Button?color:feed(color));
    }
    public static void panelShape(android.graphics.drawable.GradientDrawable shape,int color){shape.setColor(feed(color));}
    public static void sectionPaint(android.graphics.Paint paint,int color){paint.setColor(feed(color));}
    public static void syncNav(android.view.View bar,android.graphics.Paint base,android.graphics.Paint selected){
        if(base==null||selected==null)return;
        Boolean mode=currentNight();
        boolean night=mode!=null?mode:(bar.getResources().getConfiguration().uiMode&0x30)==0x20;
        int background=AmoledPalette.navBase(base.getColor(),night,active);
        int highlight=AmoledPalette.navSelection(selected.getColor(),night);
        if(base.getColor()!=background)base.setColor(background);
        if(selected.getColor()!=highlight)selected.setColor(highlight);
    }
    public static int navBackground(int stock){
        return darkActive()&&(AmoledPalette.neutral(stock)||stock==AmoledPalette.BLACK) ? 0xff080808 : stock;
    }
    // A weak, identity-based association with only the verified page header drawables.
    private static final java.util.Map<Object,Boolean> headers=
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<Object,Boolean>());
    private static final ThreadLocal<Boolean> headerScope=new ThreadLocal<>();
    public static void markHomeHeader(Object drawable){if(darkActive()&&drawable!=null)headers.put(drawable,Boolean.TRUE);}
    public static void markPageHeader(Object drawable){if(darkActive()&&drawable!=null)headers.put(drawable,Boolean.FALSE);}
    public static void enterGradient(Object drawable){
        headerScope.remove();
        if(darkActive()){Boolean home=headers.get(drawable);if(home!=null)headerScope.set(home);}
    }
    public static void leaveGradient(){headerScope.remove();}
    public static void headerGradient(int[] colors){
        Boolean home=headerScope.get();
        if(home==null||colors==null)return;
        int[] adjusted=AmoledPalette.headerStops(colors,home);
        if(adjusted!=colors)System.arraycopy(adjusted,0,colors,0,colors.length);
    }
    public static void fixHomeHeaderView(android.view.View view){
        if(!darkActive()||view==null)return;
        android.graphics.drawable.Drawable background=view.getBackground();
        if(!(background instanceof android.graphics.drawable.GradientDrawable))return;
        android.graphics.drawable.GradientDrawable gradient=(android.graphics.drawable.GradientDrawable)background;
        if(gradient.getOrientation()!=android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM)return;
        int[] colors=gradient.getColors();
        int[] adjusted=AmoledPalette.headerStops(colors,true);
        if(adjusted!=colors&&!java.util.Arrays.equals(colors,adjusted)){
            ((android.graphics.drawable.GradientDrawable)gradient.mutate()).setColors(adjusted);
        }
    }
    public static int nativeColor(int attr,int stock){
        if(!active || AmoledPalette.role(attr)==0 || !AmoledPalette.neutral(stock))return stock;
        try{
            return AmoledPalette.nativeColor(attr,stock,true,Native.mode!=null&&isDark(Native.mode.get(null)));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return stock;}
    }
    private static final class Compose {
        static final Field resolver=field("com.blinkit.blink.config.compose.theme.context.a","b");
        static final Field mode=field("com.blinkit.blink.config.compose.color.resolver.a","b");
        static final Field path=field("com.blinkit.blink.config.core.color.spec.b","a");
        static final Field lightOpacity=field("com.blinkit.blink.config.core.color.spec.b","b");
        static final Field darkOpacity=field("com.blinkit.blink.config.core.color.spec.b","c");
        static final Object black=box(AmoledPalette.BLACK),surface=box(AmoledPalette.SURFACE),
            elevated=box(AmoledPalette.ELEVATED),high=box(AmoledPalette.HIGH);
        private static Object box(int argb){
            try{
                Constructor<?> ctor=Class.forName("androidx.compose.ui.graphics.u").getConstructor(long.class);
                return ctor.newInstance(AmoledPalette.packed(argb));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
        }
        static Object color(int argb){
            switch(argb){
                case AmoledPalette.BLACK:return black;
                case AmoledPalette.SURFACE:return surface;
                case AmoledPalette.ELEVATED:return elevated;
                case AmoledPalette.HIGH:return high;
                default:return null;
            }
        }
    }
    // Null is the explicit fail-open signal: the original resolver then runs unchanged.
    public static Object composeColor(Object context,Object spec){
        if(!active||context==null||spec==null||
            !spec.getClass().getName().equals("com.blinkit.blink.config.core.color.spec.b"))return null;
        try{
            if(Compose.path==null||Compose.resolver==null||Compose.mode==null||
                Compose.lightOpacity==null||Compose.darkOpacity==null)return null;
            int role=AmoledPalette.token((String)Compose.path.get(spec));
            if(role==0)return null;
            if(Compose.lightOpacity.get(spec)!=null||Compose.darkOpacity.get(spec)!=null)return null;
            Object resolver=Compose.resolver.get(context);
            if(resolver==null||!isDark(Compose.mode.get(resolver)))return null;
            return Compose.color(role);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
}
