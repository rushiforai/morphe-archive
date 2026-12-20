package app.template.extension;

/** Visual accumulation only: the native player executes and bounds every seek. */
final class SeekBurst92 {
    int direction,total;
    long last;
    boolean repeated;
    void tap(int dir,int seconds,long now){
        repeated=direction==dir&&now-last<1000;
        if(!repeated)total=0;
        direction=dir;last=now;
        total+=dir*seconds;
    }
    void reset(){direction=0;total=0;last=0;repeated=false;}
}
