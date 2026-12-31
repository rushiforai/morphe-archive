package e.e.a;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Search acquired text without mutating the source list or the playback filter. */
final class CommentSearch268 {
    interface TextOf<T> { String text(T row); }
    static final class Match<T> {
        final T row;
        final List<Integer> ranges;
        Match(T row,List<Integer> ranges) { this.row=row;this.ranges=Collections.unmodifiableList(ranges); }
    }
    /** Non-overlapping UTF-16 ranges suitable for Android text spans. */
    static List<Integer> ranges(String text,String query) {
        if(text==null||query==null||query.isEmpty()||query.length()>text.length())return Collections.emptyList();
        ArrayList<Integer> result=new ArrayList<>();
        for(int i=0;i<=text.length()-query.length();) {
            if(text.regionMatches(true,i,query,0,query.length())) {
                result.add(i);i+=query.length();result.add(i);
            } else {i+=Character.charCount(text.codePointAt(i));}
        }
        return result;
    }
    static <T> List<Match<T>> filter(List<T> source,String query,TextOf<T> textOf) {
        List<Match<T>> found=new ArrayList<>();
        boolean all=query==null||query.isEmpty();
        for(T row:source){
            if(all){found.add(new Match<>(row,Collections.emptyList()));continue;}
            List<Integer> matches=ranges(textOf.text(row),query);
            if(!matches.isEmpty())found.add(new Match<>(row,matches));
        }
        return found;
    }
}
