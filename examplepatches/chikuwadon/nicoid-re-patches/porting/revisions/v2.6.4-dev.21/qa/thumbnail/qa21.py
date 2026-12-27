"""Exercise the real candidate helper via the existing reviewed dev.20 enjarify harness.
Usage: qa21.py path/to/candidate/helper.dex path/to/repo"""
import sys
from pathlib import Path
root=Path(__file__).resolve().parent
s=(Path(sys.argv[2])/'porting/revisions/v2.6.4-dev.20/qa/qa.py').read_text()
def sub(a,b):
 global s
 if s.count(a)!=1:raise ValueError('dev20 harness changed')
 s=s.replace(a,b)
sub('public void addOnAttachStateChangeListener', '''public java.lang.Runnable queued; public int posts,removes; public boolean allowedPost=true;
 public boolean postDelayed(java.lang.Runnable task,long delay){if(delay<1)throw new AssertionError();if(!allowedPost)return false;posts++;queued=task;return true;}
 public boolean removeCallbacks(java.lang.Runnable task){if(queued==task){queued=null;removes++;return true;}return false;}
 public void addOnAttachStateChangeListener''')
sub('public void setDuration(long d){duration=d;}','public void setDuration(long d){duration=d;} public long getDuration(){return duration;}')
exec(compile(s,'dev20-qa-with-queue-stub','exec'),{'__name__':'__main__','__file__':str(root/'qa21.py')})
