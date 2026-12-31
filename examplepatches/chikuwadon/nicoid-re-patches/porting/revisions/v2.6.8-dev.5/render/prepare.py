"""Prepare an isolated Robolectric fixture without modifying production files."""
from pathlib import Path
import shutil
import sys
here=Path(__file__).resolve().parent
production=here.parent/'java/e/e/a'
folder=Path(sys.argv[1])/'e/e/a'
folder.mkdir(parents=True,exist_ok=False)
source=(production/'WatchStatsUi268.java').read_text()
# Remove the Activity, native route, preference navigation and date picker entry points.
source=source[:source.index('    static void show')]+source[source.index('    static final class Page'):]
source=source[:source.index('    private static void pick')]+source[source.index('    private static String duration'):]
(folder/'WatchStatsUi268.java').write_text(source.replace('private static void render','static void render'))
shutil.copyfile(production/'NgWidgets269.java',folder/'NgWidgets269.java')
shutil.copyfile(here/'RenderTest.java.in',folder/'RenderTest.java')
