package dev.vtsal.blinkitlit.extension;

/** Background roles only. Never remap arbitrary colors or accent/text/foreground roles. */
final class AmoledPalette {
    static final int BLACK=0xff000000, SURFACE=0xff101010, ELEVATED=0xff181818, HIGH=0xff202020;
    private AmoledPalette(){}
    static int navBase(int stock,boolean dark,boolean amoled){
        if((stock>>>24)!=255)return stock;
        int r=stock>>16&255,g=stock>>8&255,b=stock&255;
        int lo=Math.min(r,Math.min(g,b)),hi=Math.max(r,Math.max(g,b));
        if(hi-lo>18||hi>90&&lo<210)return stock;
        if(!dark)return hi<=90?0xffffffff:stock;
        if(amoled)return 0xff080808;
        return lo>=210||stock==0xff080808?0xff202128:stock;
    }
    static int navSelection(int color,boolean dark){
        int alpha=color>>>24;
        if(alpha==0||alpha>64)return color;
        int rgb=color&0xffffff;
        if(rgb!=0&&rgb!=0xffffff)return color;
        return (alpha<<24)|(dark?0xffffff:0);
    }
    static int role(int attr){
        switch(attr){
            case 0x7f040191: case 0x7f040192: case 0x7f040193: case 0x7f040194: case 0x7f040195: return BLACK;
            case 0x7f040401: case 0x7f040402: case 0x7f0403fc: return SURFACE;
            case 0x7f040404: case 0x7f0403f7: return ELEVATED;
            case 0x7f04040b: return HIGH;
            default:return 0; // Unrecognized (not a color to override).
        }
    }
    static int token(String path){
        if(path==null)return 0;
        switch(path){
            case "color.background.primary": case "cbckprm":
            case "color.background.secondary": case "cbckscn":
            case "color.background.tertiary": case "cbcktrt":
            case "color.background.quaternary": case "cbckqtr":
            case "color.background.quinary": case "cbckqnr":return BLACK;
            case "color.surface.primary": case "csrfprm":
            case "color.surface.quaternary": case "csrfqtr":
            case "color.surface.inset": case "csrfins":return SURFACE;
            case "color.surface.secondary": case "csrfscn":return ELEVATED;
            case "color.surface.tertiary": case "csrftrt":return HIGH;
            default:return 0;
        }
    }
    static boolean neutral(int color){
        if((color>>>24)!=255 || color==BLACK)return false;
        int r=(color>>>16)&255,g=(color>>>8)&255,b=color&255;
        int max=Math.max(r,Math.max(g,b)), min=Math.min(r,Math.min(g,b));
        return max<=85 && max-min<=12;
    }
    static int nativeColor(int attr,int stock,boolean enabled,boolean dark){
        int target=role(attr);
        return enabled&&dark&&target!=0&&neutral(stock)?target:stock;
    }
    static int composeColor(String path,boolean enabled,boolean dark,boolean hasOpacity){
        return enabled&&dark&&!hasOpacity?token(path):0;
    }
    /** Only a header's verified vertical background gradient is passed here. */
    static int[] headerStops(int[] original,boolean home){
        if(original==null||original.length<2)return original;
        int end=original[original.length-1];
        if(end!=BLACK&&!neutral(end))return original;
        boolean gold=false, safe=true;
        for(int color:original){
            int r=(color>>>16)&255,g=(color>>>8)&255,b=color&255;
            boolean darkGold=(color>>>24)==255&&r>=40&&r<=160&&g>=25&&g<=r&&r-g<=55&&g-b>=18;
            gold|=darkGold;
            safe&=darkGold||neutral(color)||color==BLACK;
        }
        int[] result=original.clone();
        if(home&&gold&&safe){
            for(int i=0;i<result.length;i++){
                int level=22*(result.length-1-i)/(result.length-1);
                result[i]=0xff000000|(level<<16)|(level<<8)|level;
            }
        } else result[result.length-1]=BLACK;
        return result;
    }

    // Only exact stock dark surface colors observed in native history; no hue/alpha heuristic.
    static int historySurface(int stock,boolean enabled,boolean dark){
        if(!enabled||!dark)return stock;
        switch(stock){
            case 0xff17171c:return BLACK;
            case 0xff202027:case 0xff1f1f26:return SURFACE;
            case 0xff2f2f37:case 0xff303038:return ELEVATED;
            case 0xff41414a:return HIGH;
            default:return stock;
        }
    }
    // The exact corner_round_bg view uses the background.quaternary theme role.
    static int addressSurface(int stock,boolean enabled,boolean dark,boolean canvas){
        if(!enabled||!dark)return stock;
        if(canvas&&neutral(stock))return BLACK;
        return historySurface(stock,true,true);
    }
    static int feedSurface(int stock){
        int r=(stock>>>16)&255,g=(stock>>>8)&255,b=stock&255;
        if((stock>>>24)==255&&r>=34&&r<=42&&g>=45&&g<=53&&b>=58&&b<=68&&g-r>=7&&b-g>=9)return BLACK;
        return historySurface(stock,true,true);
    }
    static long packed(int argb){return ((long)argb & 0xffffffffL)<<32;}
}
