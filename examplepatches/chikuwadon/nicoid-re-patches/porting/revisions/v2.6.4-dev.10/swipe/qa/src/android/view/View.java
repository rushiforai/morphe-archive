package android.view;public class View{public float x,alpha=1;public String tag;public android.view.ViewGroup parent;
public android.view.animation.Animation getAnimation(){return null;}
public float getTranslationX(){return x;}public void setTranslationX(float n){x=n;}public float getAlpha(){return alpha;}public void setAlpha(float n){alpha=n;}
public android.view.View findViewWithTag(Object key){if(key.equals(tag))return this;if(this instanceof ViewGroup)for(View v:((ViewGroup)this).children){View r=v.findViewWithTag(key);if(r!=null)return r;}return null;}
public void getDrawingRect(android.graphics.Rect r){r.left=0;r.top=0;r.right=width;r.bottom=height;}
public android.content.res.Resources getResources(){return new android.content.res.Resources();}
public android.content.Context getContext(){return new android.content.Context();}public static final int VISIBLE=0;public int width=100,height=100,scroll,win,top;public boolean shown=true,attached=true,layout;
 public boolean isShown(){return shown;}public boolean isAttachedToWindow(){return attached;}public int getWidth(){return width;}public int getHeight(){return height;}public int getScrollY(){return scroll;}public int getTop(){return top;}public int getWindowVisibility(){return win;}public boolean isLayoutRequested(){return layout;}}
