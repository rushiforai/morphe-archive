package e.e.a;import android.app.Activity;import android.view.View;import android.widget.FrameLayout;
class MultiTabs227{static class Host{String currentId;void selectFromSwipe(String id){log("select:"+id);}static void log(String s){DecisionProbe.log+=s+" ";}}}
class SavedTabs227{static class Tab{String id;int page;}}
class TabPager233{static boolean bound=true;static class Drag{MultiTabs227.Host host;SavedTabs227.Tab origin;FrameLayout stage;View body;boolean released;}static boolean binding(Drag d,SavedTabs227.Tab t){return bound;}static void release(Activity a,Drag d){d.released=true;}}
class TabSwipe310{static void beforeSelect(TabPager233.Drag d){MultiTabs227.Host.log("reset");}static boolean info(SavedTabs227.Tab t){return t!=null&&t.page==1;}}
class VideoTabInlineController248{static void rememberInfo310(MultiTabs227.Host h){MultiTabs227.Host.log("remember");}}
