"""Prepare focused series tests from production inputs; host fixtures replace external UI/network/player services only."""
from pathlib import Path
import sys,shutil
here=Path(__file__).resolve().parent;rev=Path(sys.argv[1]).resolve();out=Path(sys.argv[2]).resolve()/'e/e/a';out.mkdir(parents=True,exist_ok=True)
for name in ('SeriesProgressUi268','SeriesLibraryUi268','SeriesProgress268','Bookmarks268','NgWidgets269'):
    shutil.copy(rev/'java/e/e/a'/(name+'.java'),out)
shutil.copy(rev.parent/'v2.0.2-dev.4/java/e/e/a/AppBarLayoutMath202.java',out)
fixture=(rev/'render-ng/NgHost.java.in').read_text().splitlines()
needed='PanelUi ThemeChoice DialogColors UiDialogs ExpressiveMotion264 UiTheme191 ExpressiveControl264 PressFeedback PlaybackSession MultiTabs227 ListDividers191 UiStrings'.split()
lines=[l for l in fixture if l.startswith('package ') or l.startswith('import ')]
text='\n'.join(fixture)
for n in needed:
    start=text.index('class '+n+'{');brace=text.index('{',start);depth=1;end=brace+1
    while depth:
        depth += (text[end]=='{')-(text[end]=='}');end+=1
    lines.append(text[start:end])
t='\n'.join(lines).replace('return 0xffedeff1;','return ThemeChoice.dark?0xffedeff1:0xff202124;').replace('return 0xff191b1e;','return ThemeChoice.dark?0xff191b1e:0xfff4f5f6;').replace('return j;}','return SeriesFixture.language==2?z:SeriesFixture.language==1?e:j;}')
(out/'NgHost.java').write_text(t)
for f in ['SeriesHost','SeriesInteractionTest']:shutil.copy(here/(f+'.java.in'),out/(f+'.java'))
