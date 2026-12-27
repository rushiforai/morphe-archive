"""Dev14 reuses the 7,360 case dev9/dev11 pull fixture and projects the real common glyph.
Stub declarations beyond the original fixture are framework ABI only, not the renderer."""
from pathlib import Path
import subprocess,sys,tempfile
base=Path(sys.argv[4]);asset,enc,ecj=sys.argv[1:4]
driver=(base/'run.py').read_text();cases=(base/'Cases.java').read_text()
driver=driver.replace('void setStyle(Style x){}','Style mode;public void setStyle(Style x){mode=x;}')
driver=driver.replace('public float corner,','public boolean filled; public float corner,')
driver=driver.replace('corner=e;','filled=p.mode==Paint.Style.FILL;corner=e;')
cases=cases.replace('c.dots==1','c.dots==0&&c.filled').replace('d.dots==1','d.dots==0&&d.filled&&d.corner>=3.9f&&d.corner<=13.61f').replace('c.lines==3','c.lines==3&&!c.filled')
driver=driver.replace("'e/e/a/ListSignal264'}","'e/e/a/ListSignal264','e/e/a/LoadingMotion314'}")
driver=driver.replace("public class View {public static final","public class View {public interface OnAttachStateChangeListener {} public static final")
# Actual class loaded to execute glyph; stubs require interfaces matching its binary super-contract.
i=driver.index('def read():')
driver=driver[:i]+"""stubs.update({
'android/graphics/drawable/Animatable':'public interface Animatable{void start();void stop();boolean isRunning();}',
'android/view/ViewTreeObserver':'public class ViewTreeObserver{public interface OnGlobalLayoutListener{void onGlobalLayout();}}',
'android/text/Editable':'public interface Editable extends CharSequence{}',
'android/text/TextWatcher':'public interface TextWatcher{void beforeTextChanged(CharSequence s,int a,int b,int c);void onTextChanged(CharSequence s,int a,int b,int c);void afterTextChanged(Editable e);}',
'android/widget/ProgressBar':'public class ProgressBar extends android.view.View{}',
'android/widget/Button':'public class Button extends TextView{}',
'android/app/Activity':'public class Activity extends android.content.Context{}',
'android/content/res/Resources':'public class Resources{}',
'android/content/res/ColorStateList':'public class ColorStateList{}',
'android/graphics/PixelFormat':'public class PixelFormat{}',
'android/os/SystemClock':'public class SystemClock{}',
})
"""+driver[i:]
with tempfile.TemporaryDirectory() as td:
 p=Path(td);(p/'run.py').write_text(driver);(p/'Cases.java').write_text(cases)
 subprocess.run([sys.executable,'-B',str(p/'run.py'),asset,enc,ecj],check=True)
