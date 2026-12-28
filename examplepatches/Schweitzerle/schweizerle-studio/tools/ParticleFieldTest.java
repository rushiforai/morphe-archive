package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.ParticleField.Air.STAR;

/** Independent of Android's clock, touch dispatcher and render thread. */
public final class ParticleFieldTest {
    public static void main(String[] args) throws java.io.IOException {
        ParticleField field=new ParticleField();
        field.advance(0,390,800,.6f,STAR);
        int n=field.count;
        assert n>60 && n<field.points.length;
        ParticleField.Speck s=field.points[0];
        float x=s.x,y=s.y;
        field.push(x-9,y,0,20,0);
        assert s.vx==0 && s.vy==0;
        field.push(x-9,y+90,0,180,1);
        assert s.vx>0 : "A flick should push to the right of a vertical path";
        for (int i=0;i<100;i++) field.push(x-9,y+90,0,180,1);
        assert Math.hypot(s.vx,s.vy)<521;
        field.advance(.016f,390,800,.6f,STAR);
        assert s.dx>1;
        for (int i=0;i<240;i++) field.advance(.016f,390,800,.6f,STAR);
        assert Math.hypot(s.dx,s.dy)<.1 : "Impulse did not settle";
        assert s.x!=x || s.y!=y;
        field.advance(1,2700,2700,1,ParticleField.Air.BUBBLE);
        assert field.count==field.points.length;
        for (ParticleField.Air air:ParticleField.Air.values()) {
            field.advance(.04f,390,800,.1f,air);
            assert field.count<n;
            for (ParticleField.Speck point:field.points)
                assert Float.isFinite(point.x) && Float.isFinite(point.y);
        }
        parallax();
        fireflies();
        sprites(args);
        System.out.println("Particles: swept flick, zero force, velocity cap, decay, density, parallax, lure, sprites OK");
    }

    /** What is near follows the finger further than what is far, and glides on after it lets go. */
    private static void parallax() {
        ParticleField field=new ParticleField();
        field.advance(0,4000,4000,.02f,STAR);
        float[] before=new float[field.count];
        for (int i=0;i<field.count;i++) before[i]=field.points[i].y;
        field.drag(-900,-900,0,60,.016f,0);
        field.advance(0,4000,4000,.02f,STAR);
        ParticleField.Speck far=field.points[0], near=field.points[7];
        assert near.depth>far.depth;
        float farther=near.y-before[7], less=far.y-before[0];
        assert less>0 && farther>less : less+" "+farther;
        field.release();
        assert field.isStirred();
        for (int i=0;i<400;i++) field.advance(.016f,4000,4000,.02f,STAR);
        assert !field.isStirred();
    }

    private static void fireflies() {
        ParticleField field=new ParticleField();
        ParticleField.Air air=ParticleField.Air.FIREFLY;
        field.advance(0,390,800,.6f,air);
        double before=around(field);
        field.touch(195,400,1);
        for (int i=0;i<150;i++) field.advance(.016f,390,800,.6f,air);
        assert around(field)<before*.8 : "Fireflies should gather: "+before+" "+around(field);
    }

    private static double around(ParticleField field) {
        double sum=0;
        int n=0;
        for (int i=0;i<field.count;i++) {
            double d=Math.hypot(field.points[i].x-195,field.points[i].y-400);
            if (d<220) { sum+=d; n++; }
        }
        return sum/n;
    }

    /** Every picture shows something and none is cut off by its cell. With a folder the sheets are saved. */
    private static void sprites(String[] args) throws java.io.IOException {
        int cell=Sprites.CELL, width=cell*Sprites.VARIANTS;
        for (String kind:new String[]{InboxFinish.SAKURA,InboxFinish.REEF,InboxFinish.ASTRAL,InboxFinish.FIREFLY,InboxFinish.EMBER,InboxFinish.SNOW}) {
            for (int day=0;day<2;day++) {
                int[] pixels=Sprites.pixels(kind,day==1);
                for (int at=0;at<8;at++) {
                    int left=at%4*cell, top=at/4*cell, shown=0;
                    for (int i=0;i<cell*cell;i++) {
                        int alpha=pixels[(top+i/cell)*width+left+i%cell]>>>24;
                        if (alpha>40) shown++;
                        boolean border=i<cell || i>=cell*(cell-1) || i%cell==0 || i%cell==cell-1;
                        assert !border || alpha<(at<4 ? 2 : 14) : kind+" "+at+" touches its border: "+alpha;
                    }
                    assert shown>20 : kind+" "+at+" is empty";
                }
                if (args.length==0) continue;
                java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(width,cell*2,java.awt.image.BufferedImage.TYPE_INT_ARGB);
                image.setRGB(0,0,width,cell*2,pixels,0,width);
                javax.imageio.ImageIO.write(image,"png",new java.io.File(args[0],kind+(day==1 ? "-day" : "-night")+".png"));
            }
        }
    }
}
