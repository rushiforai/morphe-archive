package e.e.a;

import android.view.View;

/** Preserve the native click listener; scope result ownership to this actual dispatch. */
public final class MenuOrigin265 {
    private MenuOrigin265(){}
    public static void install(View view,View.OnClickListener original){
        if(original==null){view.setOnClickListener(null);return;}
        view.setOnClickListener(new View.OnClickListener(){
            @Override public void onClick(View source){
                int role=IconMotion265.boundRole(source);
                boolean resultRole=role==1||role==5||role==6||role==7||role==9||role==11;
                if(!resultRole){original.onClick(source);return;}
                try {
                    try {
                        MenuOutcome265.begin(source,role,null);
                        // A keyboard/accessibility action need not have emitted a pressed drawable state.
                        // An already active pointer pulse is not started a second time.
                        if(source.isEnabled()&&IconMotion265.motionFrame(source,role)>=1f)
                            IconMotion265.pulse(source,role,IconMotion265.PRESS);
                    }catch(RuntimeException ignored){}
                    original.onClick(source);
                } finally {
                    MenuOutcome265.end();
                }
            }
        });
    }
}
