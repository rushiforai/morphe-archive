package com.waze.gw;

/** Bounded luminance unsharp mask. One reusable buffer per image worker, no per-frame work. */
final class SatelliteDetail {
    final int[] pixels;
    private final int side;
    private final int[] samples;
    private final int[][] rows;

    SatelliteDetail(int side) {
        this.side=side;
        pixels=new int[side*side];
        samples=new int[side+4];
        rows=new int[5][side];
    }

    private static int luma(int c) {
        return (54*((c>>16)&255)+183*((c>>8)&255)+19*(c&255)+128)>>8;
    }

    // Separate horizontal and vertical 1:4:6:4:1 kernels. Extend edge pixels locally
    // so no detail is borrowed from an unrelated neighbour in the wrapping atlas.
    void sharpen() {
        int[] s=samples;
        for (int line=0;line<side+4;line++) {
            int src=Math.max(0,Math.min(side-1,line-2))*side;
            for (int x=0;x<side;x++) s[x+2]=luma(pixels[src+x]);
            s[0]=s[1]=s[2];
            s[side+2]=s[side+3]=s[side+1];
            int[] last=rows[line%5];
            for (int x=0;x<side;x++)
                last[x]=s[x]+4*(s[x+1]+s[x+3])+6*s[x+2]+s[x+4];
            if (line<4) continue;
            int[] a=rows[(line-4)%5], b=rows[(line-3)%5], c=rows[(line-2)%5], d=rows[(line-1)%5];
            int dst=(line-4)*side;
            for (int x=0;x<side;x++) {
                int color=pixels[dst+x];
                int mean=(a[x]+4*(b[x]+d[x])+6*c[x]+last[x]+128)>>8;
                int high=luma(color)-mean;
                int level=Math.abs(high);
                // Ignore JPEG noise, then taper at strong edges to limit halos.
                if (level<=2 || level>=60) continue;
                int gain=Math.min(16,Math.min(level-2,(60-level)/2));
                int r=(color>>16)&255, g=(color>>8)&255, blue=color&255;
                int delta=high>0 ? Math.min(gain,255-Math.max(r,Math.max(g,blue)))
                                 : -Math.min(gain,Math.min(r,Math.min(g,blue)));
                // Equal increments preserve channel differences and the original alpha.
                pixels[dst+x]=color+delta*0x010101;
            }
        }
    }
}
