package app.morphe.extension.chmate;

import android.content.Context;
import java.lang.reflect.*;
import java.util.*;

/** Synthetic history rows only; verifies stale relative-time headings without touching user data. */
public final class HistoryHeadingTest {
    private static int checks;
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);checks++;}
    private static Object heading(ClassLoader loader,String type,String text)throws Exception{
        Constructor<?> ctor=Class.forName(type,true,loader).getDeclaredConstructor(String.class);
        ctor.setAccessible(true);return ctor.newInstance(text);
    }
    public static String run(Context context)throws Exception{
        checks=0;
        String version=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;
        boolean v191=version.contains("191"),v226=version.contains("226");
        ClassLoader loader=context.getClassLoader();
        String headingType=v191?"o.onAdDisplayed$write":v226?"o.Yy2$ComponentActivity":"o.getAvailabilityStatus$RemoteActionCompatParcelizer";
        String rowType=v191?"o.onAdDisplayed$setIcon":v226?"o.Yy2$open":"o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ";
        String boardType=v191?"jp.syoboi.a2chMate.client.BBSUrlInfo$BoardID":"jp.syoboi.a2chMate.client.BoardID";
        Object five=heading(loader,headingType,"5分前"),ten=heading(loader,headingType,"10分前"),custom=heading(loader,headingType,"自分のラベル");
        Class<?> boardClass=Class.forName(boardType,true,loader);
        Object board=HistoryTest.board(boardClass,"egg.5ch.io/android");
        Object thread=HistoryTest.row(Class.forName(rowType,true,loader),board,"synthetic row",System.currentTimeMillis());

        List<Object> interleaved=new ArrayList<>(Arrays.asList(five,custom,thread,ten,thread));
        HiddenDroppedThreads.removeEmptyTimeHeadings(interleaved);
        check(interleaved.equals(Arrays.asList(custom,thread,ten,thread)),"Does not count a thread under a custom label as belonging to the preceding time group");

        List<Object> empty=new ArrayList<>(Arrays.asList(five,custom,ten));
        HiddenDroppedThreads.removeEmptyTimeHeadings(empty);
        check(empty.equals(List.of(custom)),"Removes empty time labels despite an interleaved non-thread row");

        List<Object> customOnly=new ArrayList<>(Arrays.asList(five,custom,thread));
        HiddenDroppedThreads.removeEmptyTimeHeadings(customOnly);
        check(customOnly.equals(Arrays.asList(custom,thread)),"Keeps threads under a custom label and removes its empty preceding time label");

        List<Object> populated=new ArrayList<>(Arrays.asList(five,thread));
        HiddenDroppedThreads.removeEmptyTimeHeadings(populated);
        check(populated.equals(Arrays.asList(five,thread)),"Keeps the relative-time label when its thread row still exists");
        return "PASS "+version+" "+checks+" history heading checks";
    }
}
