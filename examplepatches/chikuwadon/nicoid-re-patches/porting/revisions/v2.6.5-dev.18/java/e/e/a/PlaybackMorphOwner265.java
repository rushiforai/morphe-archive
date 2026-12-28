package e.e.a;

import android.animation.TimeInterpolator;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Resolve native playback glyph ownership across real ripple/ambient/fullscreen wrappers. */
final class PlaybackMorphOwner265 {
    private static final int MAX_DEPTH=8,MAX_LAYERS=4;
    private static final WeakHashMap<View,WeakReference<PlayerIcons.Icon>> leaves=new WeakHashMap<>();
    private static final TimeInterpolator MORPH=new TimeInterpolator(){
        @Override public float getInterpolation(float t){
            t=Math.max(0f,Math.min(1f,t));
            return t*t*(3f-2f*t);
        }
    };
    private PlaybackMorphOwner265(){}
    static TimeInterpolator curve(){return MORPH;}

    private static boolean belongs(View view,PlayerIcons.Icon icon){
        return view!=null&&icon!=null&&icon.owner!=null&&icon.owner.get()==view;
    }
    private static Drawable display(View view){
        return view instanceof ImageView?((ImageView)view).getDrawable():view.getBackground();
    }
    // Follow the real Drawable.Callback chain to the exact root, not merely the
    // first parent or an arbitrary View. This works even for private fullscreen
    // wrappers and for the before-replacement root after its View callback detaches.
    static boolean chain(Drawable leaf,Drawable root){
        if(root==null||leaf==null)return false;
        Drawable at=leaf;
        for(int i=0;i<=MAX_DEPTH;i++){
            if(at==root)return true;
            Drawable.Callback cb=at.getCallback();
            if(!(cb instanceof Drawable)||cb==at)return false;
            if(cb instanceof LayerDrawable&&!directChild((LayerDrawable)cb,at))return false;
            at=(Drawable)cb;
        }
        return false;
    }
    private static boolean directChild(LayerDrawable layer,Drawable child){
        int n=layer.getNumberOfLayers();if(n>MAX_LAYERS)return false;
        for(int j=0;j<n;j++)if(layer.getId(j)!=android.R.id.mask&&layer.getDrawable(j)==child)return true;
        return false;
    }
    // Native Glass Card and ControlRipple are actual LayerDrawables. Inspect
    // bounded layer contents, excluding android's ripple mask. No reflection,
    // no view traversal, no animation-triggering background replacement here.
    private static PlayerIcons.Icon search(Drawable root,View view,int depth){
        if(root==null||depth>MAX_DEPTH)return null;
        if(root instanceof PlayerIcons.Icon){
            PlayerIcons.Icon i=(PlayerIcons.Icon)root;
            return belongs(view,i)?i:null;
        }
        if(!(root instanceof LayerDrawable))return null;
        LayerDrawable l=(LayerDrawable)root;
        int n=l.getNumberOfLayers();if(n>MAX_LAYERS)return null;
        PlayerIcons.Icon candidate=null;
        for(int j=0;j<n;j++){
            if(l.getId(j)==android.R.id.mask)continue;
            Drawable child=l.getDrawable(j);
            if(child==root)continue;
            PlayerIcons.Icon x=search(child,view,depth+1);
            if(x!=null){
                if(candidate!=null&&candidate!=x)return null;
                candidate=x;
            }
        }
        return candidate;
    }
    private static PlayerIcons.Icon remembered(View owner,Drawable root){
        WeakReference<PlayerIcons.Icon> ref=leaves.get(owner);
        PlayerIcons.Icon leaf=ref==null?null:ref.get();
        return belongs(owner,leaf)&&chain(leaf,root)?leaf:search(root,owner,0);
    }
    private static boolean foreignRoot(View owner,Drawable root){
        return root!=null&&root.getCallback() instanceof View&&root.getCallback()!=owner;
    }
    private static boolean installed(View owner,PlayerIcons.Icon leaf){
        if(!belongs(owner,leaf))return false;
        Drawable root=display(owner);
        return !foreignRoot(owner,root)&&(chain(leaf,root)||search(root,owner,0)==leaf);
    }
    private static boolean playback(PlayerIcons.Icon icon){
        return icon!=null&&("play".equals(icon.name)||"pause".equals(icon.name));
    }
    static boolean owned(View owner){
        if(owner==null)return false;
        Drawable root=display(owner);return !foreignRoot(owner,root)&&playback(remembered(owner,root));
    }
    static boolean samePlayback(View owner,String name){
        if(owner==null||!("play".equals(name)||"pause".equals(name)))return false;
        Drawable root=display(owner);if(foreignRoot(owner,root))return false;
        PlayerIcons.Icon leaf=remembered(owner,root);
        return leaf!=null&&name.equals(leaf.name);
    }
    // Called by existing bind after the same View has received the new drawable.
    // oldRoot is the real original background/image saved by PlayerIcons.apply.
    // Both map keys and map values are weak: no windows, surfaces or stale
    // owners are retained. The old animator is transferred by PlayerMotion308.
    static PlayerIcons.Icon previous(View owner,Drawable oldRoot,PlayerIcons.Icon next){
        if(!playback(next)||!installed(owner,next))return null;
        PlayerIcons.Icon prior=foreignRoot(owner,oldRoot)?null:remembered(owner,oldRoot);
        leaves.put(owner,new WeakReference<>(next));
        return prior==next?null:prior;
    }
    static View activeOwner(Drawable target){
        if(!(target instanceof PlayerIcons.Icon))return null;
        PlayerIcons.Icon leaf=(PlayerIcons.Icon)target;
        Object raw=leaf.owner==null?null:leaf.owner.get();
        View owner=raw instanceof View?(View)raw:null;
        if(!belongs(owner,leaf)||!leaf.isVisible()||!owner.isEnabled()
                ||!ExpressiveMotion264.enabled(owner)||!installed(owner,leaf))return null;
        return owner;
    }
    static void redraw(View owner,Drawable leaf){
        // Preserve actual Drawable invalidation (nested display-list/cache path).
        // Only fall back to the dedicated View if restored callback links are
        // absent/incorrect. No duplicate redraw of normal connected chains.
        leaf.invalidateSelf();
        Drawable root=display(owner);
        if(root!=null&&(!chain(leaf,root)||root.getCallback()!=owner)
                &&leaf instanceof PlayerIcons.Icon&&installed(owner,(PlayerIcons.Icon)leaf))
            owner.invalidateDrawable(root);
    }
}
