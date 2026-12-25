package e.e.a;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.Map;
import java.util.function.Consumer;
import org.json.*;
class UiDialogs {
 static native boolean glassMaySample24(Context c);static native boolean glassPref27(Context c,String s);
 static native boolean glassStatic24(View v,int depth,int[] budget);static native View glassVisibleList25(View v,int depth,int[] budget,android.graphics.Rect clip);
 static native void glassBlend23(int[] a,int[] b,int strength);static native int surface(Context c);static native int glassStrength22(Context c);
}
class PlaylistGlassD4 {static native boolean under(View v,View ancestor);}
class HistoryRules {static native String id(String s);}
class PageGlass257 {
 static native boolean allowed(View v);static native void drawSource(View v,android.graphics.Canvas c);
 static native void blur(int[] a,int[] b,int w,int h,int r);static native boolean playback(Context c);
 static native void band(View v,android.graphics.Canvas c,android.graphics.RectF r,float f,int i);}
abstract class SelectionFooter288 extends LinearLayout {SelectionFooter288(Context c){super(c);}}
class LocalPlaylistData {JSONArray videos; LocalPlaylistData(String s)throws JSONException{} }
class LocalPlaylists {
 interface Edit {void apply(LocalPlaylistData d)throws Exception;}
 static Map PAGES;
 static class Page {Activity a; String folder; ListView videoList; LinearLayout root; boolean selecting,reordering,reorderSaving; PopupWindow createPopup; CatalogReorder98 catalog98; native void render();}
 static native void change(Context c,Edit e,Consumer<Boolean> done);
}
class CatalogReorder98 {boolean selecting; ScrollView scroll;}
class CachedPlayback {static native Bundle metadata(Context c,String id)throws Exception;}
class PlaylistSummary262 {static native long seconds(String s); static native String time(long t);}
