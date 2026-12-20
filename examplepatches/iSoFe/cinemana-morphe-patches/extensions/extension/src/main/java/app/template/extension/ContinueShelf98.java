package app.template.extension;

/** Stable small-card layout and exact native quality choice, independent of Android. */
final class ContinueShelf98 {
    private ContinueShelf98(){}
    static boolean twoLines(int size,int width,float fontScale){
        return size<=90 || ContinueShelf97.widthDp(width,size)<170 || fontScale>1.18f;
    }
    static boolean exactQuality(String selectedResolution,String selectedName,String resolution,String name,String url){
        return !url.isEmpty()&&selectedResolution.equals(resolution)&&selectedName.equals(name);
    }
}
