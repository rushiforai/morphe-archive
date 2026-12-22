package com.waze.gw;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public final class SatelliteSwitchesTest {
    static SharedPreferences prefs(Boolean legacy) {
        Map<String,Boolean> values=new HashMap<>();
        if (legacy!=null) values.put("satellite_enabled",legacy);
        return (SharedPreferences)Proxy.newProxyInstance(SatelliteSwitchesTest.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class,SharedPreferences.Editor.class},(self,method,args)->{
                    switch (method.getName()) {
                        case "getBoolean": return values.getOrDefault(args[0],(Boolean)args[1]);
                        case "contains": return values.containsKey(args[0]);
                        case "edit": return self;
                        case "putBoolean": values.put((String)args[0],(Boolean)args[1]); return self;
                        case "apply": return null;
                        default: throw new AssertionError(method);
                    }
                });
    }

    static void check(SharedPreferences p,boolean phone,boolean car) {
        if (SatelliteSwitches.enabled(p,false)!=phone || SatelliteSwitches.enabled(p,true)!=car)
            throw new AssertionError("Expected phone="+phone+", car="+car);
    }

    public static void main(String[] args) {
        for (Boolean legacy:new Boolean[]{null,false,true}) {
            for (boolean carFirst:new boolean[]{false,true}) {
                SharedPreferences p=prefs(legacy);
                boolean initial=Boolean.TRUE.equals(legacy);
                check(p,initial,initial);
                SatelliteSwitches.setEnabled(p,carFirst,!initial);
                check(p,carFirst?initial:!initial,carFirst?!initial:initial);
                SatelliteSwitches.setEnabled(p,!carFirst,!initial);
                check(p,!initial,!initial);
                SatelliteSwitches.setEnabled(p,carFirst,initial);
                check(p,carFirst?!initial:initial,carFirst?initial:!initial);
                SatelliteSwitches.disableBoth(p);
                check(p,false,false);
            }
        }
        System.out.println("Satellite switches OK: fresh, both legacy values, both toggle orders, key removal");
    }
}
