package com.zerodev.neofilm.data.film.lut3d;

import java.util.HashMap;
import java.util.Map;

public class Lut3DManager {
    public static final Lut3DManager INSTANCE = new Lut3DManager();
    public final Map<String, CubeLutData> cubes = new HashMap<>();
    public void putPreparsedLutData(String name, CubeLutData data) { cubes.put(name, data); }
    public void evictByName(String name) { cubes.remove(name); }
}
