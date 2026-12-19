package android.graphics; public class Rect{int l,t,r,b;public Rect(int l,int t,int r,int b){this.l=l;this.t=t;this.r=r;this.b=b;}public int width(){return r-l;}public int height(){return b-t;}}
