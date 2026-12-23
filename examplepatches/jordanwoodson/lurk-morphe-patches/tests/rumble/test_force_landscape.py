#!/usr/bin/env python3
"""Run Rumble's production Force landscape (RumbleOrientation) on the JVM against a small model of the video page.

The model does what the view model does around the patch's hooks: a tapped video opens the page before the page has
the video, the page says once more that it is open when it has settled, and each of those moves gives the orientation
back to the phone. The player's full screen button then has to be the last to ask, once per opened video. A page that
stays open, a vertical video, a phone that is held sideways, a tablet and the switch off are left alone.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, ROOT, STUBS, run  # noqa: E402

SOURCE = (ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'rumble/RumbleOrientation.java').read_text()
BRIDGES = {
    'place': 'return ((bridge.Page) page).place;',
    'expanded': 'return String.valueOf(place).startsWith("Expended");',
    'expandedAtOnce': 'return "Expended(animated=false)";',
    'video': 'return ((bridge.Page) page).video;',
    'id': 'return ((bridge.Video) video).id;',
    'vertical': 'return ((bridge.Video) video).vertical;',
    'enterFullScreen': '((bridge.Page) page).fullScreen();',
}


def bridged():
    """RumbleOrientation with each empty bridge stub's body replaced, as the patch replaces them."""
    source = SOURCE
    for name, body in BRIDGES.items():
        pattern = re.compile(r'(private static \w+ ' + name + r'\([^)]+\) \{|private static Object ' + name + r'\(\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in RumbleOrientation'
    return source


DOUBLES = {
    'bridge/Video.java': '''package bridge; public class Video {public final String id; public final boolean vertical;
        public Video(String i,boolean v){id=i;vertical=v;} public Video copy(){return new Video(new String(id),vertical);} }''',
    'bridge/Page.java': '''package bridge; import io.github.jordanwoodson.extension.shared.rumble.RumbleOrientation; public class Page {
        public Object place="None"; public Video video; public String asked=""; public int turns;
        /** The view model's place setter, with the patch's hook at its start. */
        public void move(Object to){to=RumbleOrientation.onPlace(this,to);place=to;asked=to.toString().startsWith("Expended")?"phone":"portrait";}
        public void fullScreen(){if(video==null)throw new AssertionError("full screen without a video");turns++;asked="landscape";} }''',
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_PORTRAIT=1,ORIENTATION_LANDSCAPE=2; public int orientation=1,smallestScreenWidthDp=443; }''',
    'android/content/res/Resources.java': STUBS['android/content/res/Resources.java'].replace(
        'public Configuration getConfiguration(){return new Configuration();}',
        'public static final Configuration CURRENT=new Configuration(); public Configuration getConfiguration(){return CURRENT;}'),
    PACKAGE + 'settings/Settings.java': STUBS[PACKAGE + 'settings/Settings.java'].replace(
        'public static android.content.Context appContext(){return null;}',
        'public static android.content.Context appContext(){return new android.content.Context();}'),
    PACKAGE + 'rumble/RumbleOrientation.java': bridged(),
}

PROBE = r'''
import android.content.res.*;
import android.os.Handler;
import bridge.*;
import io.github.jordanwoodson.extension.shared.rumble.RumbleOrientation;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumbleOrientationProbe {
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static final String OPEN="Expended(animated=true)";
  /** A tap on a video: the page opens, settles, and has the video a moment later. */
  static void tap(Page page,Video video,boolean settles){
    RumbleOrientation.onOpen(video); page.move(OPEN); if(settles){Handler.advance(20);page.move(OPEN);}
    Handler.advance(300); page.video=video.copy(); Handler.advance(2000);
  }
  static Page tapped(boolean vertical){Page page=new Page(); tap(page,new Video("v1",vertical),true); return page;}

  public static void main(String[] a){
    Page page=tapped(false); check(page.turns==0&&page.place.equals(OPEN)&&page.asked.equals("phone"),"unregistered");
    Settings.values.put("force_landscape","false"); page=tapped(false); check(page.turns==0&&page.place.equals(OPEN),"off");
    page.move("Collapsed"); page.move(OPEN); Handler.advance(2000); check(page.turns==0&&page.place.equals(OPEN),"off, from the mini player");

    Settings.values.put("force_landscape","true"); page=tapped(false);
    check(page.turns==1&&page.asked.equals("landscape"),"a tapped video: "+page.turns+" "+page.asked);
    // Back to the upright page, which settles again; the next video by autoplay; the page moves no more than that.
    page.asked="portrait"; page.move(OPEN); Handler.advance(2000); page.video=new Video("v2",false); page.move(OPEN); Handler.advance(2000);
    check(page.turns==1,"an open page must stay as it is: "+page.turns);
    // A related video, tapped on the upright page, which still has the old one.
    tap(page,new Video("v3",false),true); check(page.turns==2&&page.asked.equals("landscape"),"a related video: "+page.turns);
    page.asked="portrait"; tap(page,page.video,false); check(page.turns==3&&page.asked.equals("landscape"),"the same video again, without a move");

    // The mini player opens: at once, not growing, and the turn comes after the page settled.
    page.move("Collapsed"); check(page.asked.equals("portrait"),"the mini player"); page.move(OPEN); check(page.place.equals("Expended(animated=false)"),"it must open at once: "+page.place);
    Handler.advance(30); check(page.turns==3,"too early"); page.move(OPEN); Handler.advance(0); check(page.turns==4&&page.asked.equals("landscape"),"settled: "+page.turns+" "+page.asked);
    page.move("Collapsed"); page.move(OPEN); Handler.advance(500); check(page.turns==5&&page.asked.equals("landscape"),"never says it settled");
    // Closed again before the turn.
    page.move("Collapsed"); page.move(OPEN); page.move("Collapsed"); Handler.advance(2000); check(page.turns==5&&page.asked.equals("portrait"),"closed before the turn");

    page=tapped(true); check(page.turns==0&&page.place.equals(OPEN)&&page.asked.equals("phone"),"a vertical video");
    page=new Page(); RumbleOrientation.onOpen(new Video("v9",false)); page.move(OPEN); Handler.advance(60000);
    page.video=new Video("v9",false); Handler.advance(60000); check(page.turns==0,"a video that never loaded turned the page a minute later");
    Resources.CURRENT.orientation=Configuration.ORIENTATION_LANDSCAPE; page=tapped(false); check(page.turns==0&&page.place.equals(OPEN),"already sideways");
    Resources.CURRENT.orientation=Configuration.ORIENTATION_PORTRAIT; Resources.CURRENT.smallestScreenWidthDp=600; page=tapped(false);
    check(page.turns==0&&page.place.equals(OPEN),"a tablet");
    System.out.println("PASS: Rumble force landscape "+checks+" checks");
  }
}
'''

if __name__ == '__main__':
    run('RumbleOrientationProbe', [], PROBE, extra=DOUBLES)
