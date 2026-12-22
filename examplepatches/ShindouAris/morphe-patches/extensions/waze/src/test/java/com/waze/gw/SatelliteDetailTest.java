package com.waze.gw;

import java.util.Arrays;
import java.util.Random;

public final class SatelliteDetailTest {
    private static int gray(int v) { return 0xff000000+v*0x010101; }
    private static void unchanged(SatelliteDetail filter) {
        int[] before=filter.pixels.clone();
        filter.sharpen();
        if (!Arrays.equals(before,filter.pixels)) throw new AssertionError("Flat colour or noise changed");
    }

    private static void check(int size) {
        SatelliteDetail f=new SatelliteDetail(size);
        Arrays.fill(f.pixels,0xff38512d);
        unchanged(f);
        for(int i=0;i<f.pixels.length;i++) f.pixels[i]=gray(93+i%3);
        unchanged(f);

        // A soft transition should steepen without halos wider than the filter.
        int mid=size/2;
        for(int y=0;y<size;y++) for(int x=0;x<size;x++)
            f.pixels[y*size+x]=gray(x<mid-1?60:x==mid-1?88:x==mid?152:180);
        f.sharpen();
        int contrast=(f.pixels[mid]&255)-(f.pixels[mid-1]&255);
        if (contrast<=64 || contrast>96) throw new AssertionError("Unexpected edge contrast");
        for(int y=0;y<size;y++) for(int x=0;x<size;x++){
            int p=f.pixels[y*size+x];
            if (p!=f.pixels[x] || (x<mid-3 && p!=gray(60)) || (x>mid+2 && p!=gray(180)))
                throw new AssertionError("Inconsistent edge or scanline");
        }

        Random rng=new Random(size);
        for (int i=0;i<f.pixels.length;i++) f.pixels[i]=rng.nextInt();
        int[] old=f.pixels.clone();
        f.sharpen();
        for (int i=0;i<old.length;i++) {
            int v=f.pixels[i], u=old[i], delta=(v&255)-(u&255);
            if (Math.abs(delta)>16 || (v>>>24)!=(u>>>24) ||
                    ((v>>8)&255)-((u>>8)&255)!=delta || ((v>>16)&255)-((u>>16)&255)!=delta)
                throw new AssertionError("Colour shift, channel overflow or excessive boost");
        }
        // Rotation symmetry checks top/bottom replication and in-place row reuse.
        SatelliteDetail rotated=new SatelliteDetail(size);
        for(int i=0;i<old.length;i++) rotated.pixels[(i%size)*size+size-1-i/size]=old[i];
        rotated.sharpen();
        for(int i=0;i<old.length;i++)
            if (rotated.pixels[(i%size)*size+size-1-i/size]!=f.pixels[i]) throw new AssertionError("Asymmetry");
        System.out.println(size+"px: edge contrast 64 -> "+contrast+", colour and rotation checks OK");
    }

    public static void main(String[] args) { check(256); check(512); }
}
