package e.e.a;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Local search over acquired comments; offsets are UTF-16 indices for Android spans. */
final class CommentSearch268 {
    interface TextOf<T> { String text(T row); }

    // Skip whole code points when looking for the next match, as in the original scan.
    private static int next(String text,String query,int start) {
        if(text!=null) {
            int last=text.length()-query.length();
            for(int i=start;i<=last;i+=Character.charCount(text.codePointAt(i))) {
                if(text.regionMatches(true,i,query,0,query.length()))return i;
            }
        }
        return -1;
    }
    /** Only bound rows need every highlight range. */
    static List<Integer> ranges(String text,String query) {
        if(query==null||query.isEmpty())return Collections.emptyList();
        int at=next(text,query,0);
        if(at<0)return Collections.emptyList();
        ArrayList<Integer> result=new ArrayList<>();
        while(at>=0){
            result.add(at);at+=query.length();result.add(at);
            at=next(text,query,at);
        }
        return result;
    }
    /** Independent mutable projection for the native adapter; source rows retain identity and order. */
    static <T> ArrayList<T> filter(List<T> source,String query,TextOf<T> textOf) {
        if(query==null||query.isEmpty())return new ArrayList<>(source);
        ArrayList<T> found=new ArrayList<>();
        for(T row:source)if(next(textOf.text(row),query,0)>=0)found.add(row);
        return found;
    }
}
