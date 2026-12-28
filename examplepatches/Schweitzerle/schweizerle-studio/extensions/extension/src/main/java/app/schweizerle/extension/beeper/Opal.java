package app.schweizerle.extension.beeper;

/** Ribbons of light with the thin layers of mother-of-pearl. */
final class Opal {
    static final String SCENE = "opal";
    static final String LIGHT = """
            uniform float uPhase, uLight;
            float3 film(float at) { return .5 + .5 * cos(6.2831853 * (at + float3(0., .33, .62))); }
            float3 opal(float2 uv, float t) {
                float2 p = uv - .5;
                float x = p.x + .21 * sin(t) - .52 * p.y;
                float y = p.y + .08 * cos(t);
                float a = y + .24 * sin(3.35 * x + .45 * sin(t)) + .09 * x;
                float b = y - .42 + .6 * x * x + .13 * cos(3. * x + t);
                float k = .5 + .5 * sin(4. * x + .55 * cos(t));
                float3 pearl = mix(float3(.29, .82, .83), float3(.86, .59, .9), k);
                float3 dusk = mix(float3(.035, .07, .155), float3(.16, .095, .24), k);
                float3 col = dusk + float3(.13, .49, .79) * .42 * (1. - smoothstep(0., .48, abs(a + .08)));
                // Nacre: thin layers follow the fold and change their colour with its angle.
                float layer = a * 5.2 + .55 * x + .12 * sin(9. * x + t);
                float3 nacre = mix(pearl, film(layer), .52);
                float w = .032 + .16 * k;
                float fold = smoothstep(-.003, .003, a) * (1. - smoothstep(0., w, a));
                col += nacre * (.42 * fold + .105 * (1. - smoothstep(0., .055, abs(a))));
                col += nacre * .05 * pow(.5 + .5 * sin(layer * 21.), 6.) * smoothstep(-.30, -.02, a) * (1. - smoothstep(-.02, .01, a));
                float fillet = a - .005 - .025 * k;
                col += pearl * .36 * (1. - smoothstep(0., .002, abs(fillet))) * k;
                float f = b - .15 * a;
                float3 copper = mix(float3(.94, .51, .39), film(1.6 * f + .8 * x + .1), .38);
                float curve = (1. - smoothstep(0., .23, abs(f))) * smoothstep(-.007, .014, f);
                col = mix(col, dusk, .68 * smoothstep(-.02, .04, f));
                col += copper * (.34 * curve + .18 * (1. - smoothstep(0., .008, abs(f))));
                float far = a + .48 - .24 * x;
                col += mix(pearl, film(2.4 * far + x), .4) * .24 * smoothstep(-.005, 0., far) * (1. - smoothstep(0., .24, far));
                float veil = b + .30 - .32 * x + .05 * sin(5. * x - t);
                col += nacre * .13 * smoothstep(-.002, .004, veil) * (1. - smoothstep(0., .11, veil));
                return col;
            }
            """;
    static final String SOURCE = LIGHT + """
            uniform float2 iResolution, uWindow;
            uniform float iTime, uDay;
            uniform float3 uBase;
            half4 main(float2 p) {
                p.y += uWindow.y - iResolution.y;
                float2 uv = p / max(uWindow, float2(1));
                float3 col = opal(uv, uPhase + 0. * iTime);
                // By day the ribbons are pigment on paper: each takes its complement away from the base.
                float3 glow = max(col - float3(.075, .082, .17), float3(0));
                float3 pastel = uBase - 1.25 * (max(glow.r, max(glow.g, glow.b)) - glow) - .05 * glow;
                col = mix(col, clamp(pastel, 0., 1.), uDay);
                float3 dust = fract(p.xyx * .1031);
                dust += dot(dust, dust.yzx + 33.33);
                float grain = fract((dust.x + dust.y) * dust.z) - .5;
                return half4(mix(uBase, col + .014 * grain, uLight), 1);
            }
            """;

    private Opal() {
    }
}
