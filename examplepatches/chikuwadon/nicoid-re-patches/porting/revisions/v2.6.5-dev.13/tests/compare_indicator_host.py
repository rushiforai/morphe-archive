"""Comparative deterministic callbacks using the exact production baseline and candidate Java.
Not a hardware/FPS/timing benchmark. Pass --base --candidate and --cache."""
import sys,argparse,re
from pathlib import Path
import tempfile,subprocess
from test_indicator_host import S
FIXTURE='''import android.view.*;import android.widget.TextView;import android.os.*;import android.graphics.*;import android.graphics.drawable.Drawable;
public class CompareSpec {
    public static void main(String[] args) {
        View row=new View(),art=new View();TextView title=new TextView();row.attach();
        PlayingRows265.bind(row,art,title,"sm1");PlayingRows265.update("sm1",true);
        Drawable d=art.getOverlay().items.iterator().next();Canvas initial=new Canvas();d.draw(initial);
        art.viewport=false;art.getViewTreeObserver().scroll();int ticks=0,frames=0;
        for(int i=0;i<10000;i++){
            if(d.scheduled>=0){SystemClock.now=d.scheduled;d.scheduled=-1;((Runnable)d).run();ticks++;Canvas c=new Canvas();d.draw(c);frames+=c.rounds;}
        }
        art.viewport=true;art.getViewTreeObserver().scroll();Canvas revealed=new Canvas();d.draw(revealed);
        System.out.printf("initial=(%.0f,%.0f,%.0f,%.0f) offscreen callbacks=%d painted shapes=%d visible-again=%d%n",initial.left,initial.top,initial.right,initial.bottom,ticks,frames,revealed.rounds);
        if(args[0].equals("candidate")&&(ticks!=0||frames!=0||revealed.rounds!=4||initial.left!=4||initial.top!=4||initial.right!=23||initial.bottom!=23))throw new AssertionError("viewport/geometry");
    }
}'''
def main():
    ap=argparse.ArgumentParser()
    ap.add_argument('--base',type=Path,required=True)
    ap.add_argument('--candidate',type=Path,required=True)
    ap.add_argument('--cache',type=Path)
    args=ap.parse_args()
    for label,prod in [('baseline',args.base),('candidate',args.candidate)]:
        with tempfile.TemporaryDirectory() as td:
            t=Path(td);paths=[]
            for n,s in [*( (k,v) for k,v in S.items() if not k.endswith('/IndicatorSpec')),('e/e/a/CompareSpec',FIXTURE)]:
                f=t/(n+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';\n'+s);paths.append(str(f))
            cls=t/'cls';cls.mkdir();compiler=['java','-jar',str(args.cache.resolve()/'ecj.jar'),'-8','-nowarn'] if args.cache else ['javac','--release','8']
            subprocess.run([*compiler,'-proc:none','-encoding','UTF-8','-d',str(cls),str(prod.resolve()),*paths],check=True)
            print(label+': ',end='',flush=True);subprocess.run(['java','-cp',str(cls),'e.e.a.CompareSpec',label],check=True)
if __name__=='__main__':main()
