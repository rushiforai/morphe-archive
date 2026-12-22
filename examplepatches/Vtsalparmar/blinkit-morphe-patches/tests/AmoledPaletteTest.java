package dev.vtsal.blinkit.extension;

public final class AmoledPaletteTest {
    static void equal(int wanted,int got){if(wanted!=got)throw new AssertionError(Integer.toHexString(wanted)+" != "+Integer.toHexString(got));}
    public static void main(String[] args){
        equal(0xffffffff,AmoledPalette.navBase(0xff202128,false,true));
        equal(0xff080808,AmoledPalette.navBase(0xffffffff,true,true));
        equal(0xff202128,AmoledPalette.navBase(0xff080808,true,false));
        equal(0xfffbfcfd,AmoledPalette.navBase(0xfffbfcfd,false,false));
        equal(0xff008855,AmoledPalette.navBase(0xff008855,false,true));
        equal(0x1a000000,AmoledPalette.navSelection(0x1affffff,false));
        equal(0x1affffff,AmoledPalette.navSelection(0x1a000000,true));
        equal(0,AmoledPalette.navSelection(0,true));
        int stock=0xff17171c, root=0x7f040191;
        equal(stock,AmoledPalette.nativeColor(root,stock,false,true));
        equal(stock,AmoledPalette.nativeColor(root,stock,true,false));
        for(int attr=0x7f040191;attr<=0x7f040195;attr++)equal(AmoledPalette.BLACK,AmoledPalette.nativeColor(attr,stock,true,true));
        equal(AmoledPalette.SURFACE,AmoledPalette.nativeColor(0x7f040401,0xff202027,true,true));
        equal(AmoledPalette.ELEVATED,AmoledPalette.nativeColor(0x7f040404,0xff2f2f37,true,true));
        equal(AmoledPalette.HIGH,AmoledPalette.nativeColor(0x7f04040b,0xff41414a,true,true));
        for(int other:new int[]{0x7f040190,0x7f0403fe,0x7f0403f0,0x7f040405,0x7f040407,0x7f040406,0x7f0403f5,0})
            equal(stock,AmoledPalette.nativeColor(other,stock,true,true));
        for(int other:new int[]{0xff327d14,0xfff8cb46,0xffffffff,0x8017171c,0xff0a3a15,0,0xff000000})
            equal(other,AmoledPalette.nativeColor(root,other,true,true));
        for(String alias:new String[]{"color.background.primary","cbckprm","cbckqtr","cbckscn","cbcktrt","cbckqnr"})
            equal(AmoledPalette.BLACK,AmoledPalette.composeColor(alias,true,true,false));
        equal(AmoledPalette.SURFACE,AmoledPalette.composeColor("csrfprm",true,true,false));
        equal(AmoledPalette.ELEVATED,AmoledPalette.composeColor("color.surface.secondary",true,true,false));
        equal(AmoledPalette.HIGH,AmoledPalette.composeColor("csrftrt",true,true,false));
        equal(0,AmoledPalette.composeColor("cbckprm",true,true,true));
        equal(0,AmoledPalette.composeColor("cbckprm",true,false,false));
        equal(0,AmoledPalette.composeColor("cbckprm",false,true,false));
        for(String path:new String[]{null,"#17171c","color.background.dark","color.surface.brand","color.surface.inverse","color.text.primary","color.surface.accent.green"})
            equal(0,AmoledPalette.composeColor(path,true,true,false));
        if(AmoledPalette.packed(0xff101010)!=0xff10101000000000L)throw new AssertionError("Compose sRGB packing");
        int[] gold={0xff604900,0xff403010,0xff202027};
        int[] home=AmoledPalette.headerStops(gold,true);
        equal(0xff161616,home[0]); equal(0xff0b0b0b,home[1]); equal(0xff000000,home[2]);
        equal(0xff604900,gold[0]); equal(0xff202027,gold[2]);
        int[] teal={0xff05494b,0xff143036,0xff17171c};
        int[] page=AmoledPalette.headerStops(teal,false);
        equal(teal[0],page[0]);equal(teal[1],page[1]);equal(0xff000000,page[2]);
        equal(0xff604900,AmoledPalette.headerStops(gold,false)[0]);
        int[] accent={0xff445500,0xff33aabb};
        if(AmoledPalette.headerStops(accent,true)!=accent)throw new AssertionError("accent endpoint changed");
        int[] transparent={0xff004455,0x0017171c};
        if(AmoledPalette.headerStops(transparent,false)!=transparent)throw new AssertionError("transparent endpoint changed");
        int[] stockHistory={0xff17171c,0xff202027,0xff1f1f26,0xff2f2f37,0xff303038,0xff41414a};
        int[] historyTargets={AmoledPalette.BLACK,AmoledPalette.SURFACE,AmoledPalette.SURFACE,AmoledPalette.ELEVATED,AmoledPalette.ELEVATED,AmoledPalette.HIGH};
        for(int i=0;i<stockHistory.length;i++){
            equal(historyTargets[i],AmoledPalette.historySurface(stockHistory[i],true,true));
            equal(stockHistory[i],AmoledPalette.historySurface(stockHistory[i],false,true));
            equal(stockHistory[i],AmoledPalette.historySurface(stockHistory[i],true,false));
            equal(historyTargets[i],AmoledPalette.historySurface(historyTargets[i],true,true));
        }
        for(int untouched:new int[]{0xff327d14,0xfff8cb46,0xff005b60,0xffe6fff0,0xffffffff,0x80202027,0xff292929,0xff000000})
            equal(untouched,AmoledPalette.historySurface(untouched,true,true));
        equal(AmoledPalette.BLACK,AmoledPalette.addressSurface(0xff202027,true,true,true));
        equal(AmoledPalette.SURFACE,AmoledPalette.addressSurface(0xff202027,true,true,false));
        equal(0xff202027,AmoledPalette.addressSurface(0xff202027,true,false,true));
        equal(0xff202027,AmoledPalette.addressSurface(0xff202027,false,true,true));
        equal(0xff327d14,AmoledPalette.addressSurface(0xff327d14,true,true,true));
        equal(0x8017171c,AmoledPalette.addressSurface(0x8017171c,true,true,true));
        equal(0xff000000,AmoledPalette.addressSurface(0xff000000,true,true,true));
        System.out.println("AMOLED semantic roles, default-off, light mode, opacity, accent and packing policies passed");
    }
}
