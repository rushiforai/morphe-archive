package e.e.a;
public final class SettingsMotion242Test {
    public static void main(String[] args) {
        float[] inputs={0f,-1f,Float.NaN,Float.POSITIVE_INFINITY,.5f,1f,2f,100f,.0001f};
        int[] expected={0,0,0,0,80,160,320,1600,1};
        for(int i=0;i<inputs.length;i++)
            if(TabMotion241.settingsDuration242(inputs[i])!=expected[i])throw new AssertionError("scale "+inputs[i]);
        System.out.println("PASS 9 settings entry motion scale checks");
    }
}
