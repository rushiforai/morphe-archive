package com.zerodev.neofilm.data.film.lut3d;

import java.nio.ByteBuffer;

public class CubeLutData {
    public CubeLutData(int dimension, float[] min, float[] max, float[] rgba, ByteBuffer half) {
        assert rgba.length == dimension * dimension * dimension * 4;
        assert half.remaining() == rgba.length * 2;
    }
}
