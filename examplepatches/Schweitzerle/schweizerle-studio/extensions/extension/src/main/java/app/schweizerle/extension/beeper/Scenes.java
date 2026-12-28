package app.schweizerle.extension.beeper;

/**
 * Sources of the living scenes. Every clock runs from 0 to 2 pi and only ever turns by whole
 * multiples of it, so a scene has no visible seam where its loop starts again.
 */
final class Scenes {
    /** By night a scene adds light to the base. By day the same light is pigment on paper. */
    static final String LIBRARY = """
            uniform float2 iResolution, uWindow;
            uniform float iTime, uPhase, uLight, uDay;
            uniform float3 uBase, uWarm, uCool;
            float rnd(float n) { n = fract(n * .1031); n *= n + 33.33; return fract(n * (n + n)); }
            float2 rnd2(float2 p) {
                float3 q = fract(float3(p.xyx) * float3(.1031, .1030, .0973));
                q += dot(q, q.yzx + 33.33);
                return fract((q.xx + q.yz) * q.zy);
            }
            float ripple(float x) {
                float i = floor(x), f = fract(x);
                return mix(rnd(i), rnd(i + 1.), f * f * (3. - 2. * f));
            }
            float2 place(float2 p) {
                return (p + float2(0., uWindow.y - iResolution.y + 0. * iTime)) / max(uWindow, float2(1.));
            }
            half4 show(float3 light, float2 p) {
                float3 dust = fract(p.xyx * .1031);
                dust += dot(dust, dust.yzx + 33.33);
                float grain = fract((dust.x + dust.y) * dust.z) - .5;
                float high = max(light.r, max(light.g, light.b));
                float3 paper = uBase - 1.08 * (high - light) - .06 * light;
                float3 col = mix(uBase + light, paper, uDay) + .012 * grain;
                return half4(mix(uBase, clamp(col, 0., 1.), uLight), 1.);
            }
            """;

    /** Three curtains, each a bright hem with rays that fade upwards, over a hint of stars. */
    static final String NORD = LIBRARY + """
            half4 main(float2 p) {
                float2 uv = place(p);
                float aspect = uWindow.x / max(uWindow.y, 1.);
                float3 col = float3(0.);
                for (int i = 0; i < 3; i++) {
                    float f = float(i);
                    float x = uv.x * (1.25 + .35 * f) * (.6 + .9 * aspect) + 1.9 * f;
                    float sway = .085 * sin(2.4 * x + uPhase + 2.1 * f) + .034 * sin(6.3 * x - 2. * uPhase + f);
                    float hem = .30 + .19 * f + sway + .10 * (uv.x - .5) * (f - 1.);
                    float up = hem - uv.y;
                    float tall = .15 + .17 * ripple(2.6 * x + 7. * f + .35 * sin(uPhase));
                    float rays = .42 + .58 * ripple(19. * x + 1.7 * sin(uPhase + f));
                    rays *= .62 + .38 * ripple(64. * x - 2.6 * sin(2. * uPhase + f));
                    float veil = smoothstep(-.004, .02, up) * exp(-2.1 * max(up, 0.) / tall);
                    float edge = exp(-90. * abs(up - .006)) * (.4 + .6 * rays);
                    float glow = exp(-11. * abs(up)) * .13;
                    float strength = 1. - .24 * f;
                    float3 tone = mix(uWarm, uCool, smoothstep(.05, .85, up / (tall * 1.6)));
                    col += strength * (tone * (.62 * veil * rays + glow) + mix(uWarm, float3(1.), .45) * .22 * edge);
                }
                float2 cell = floor(uv * float2(26., 26. / max(aspect, .1)));
                float2 seat = rnd2(cell);
                float2 off = fract(uv * float2(26., 26. / max(aspect, .1))) - .2 - .6 * seat;
                float star = step(.86, seat.x) * (1. - smoothstep(.02, .075, length(off)));
                col += float3(.8, .9, 1.) * star * (.25 + .2 * sin(uPhase * 3. + 40. * seat.y)) * (1. - uDay) * (1. - uv.y);
                col += .055 * uCool * (1. - uv.y) + .035 * uWarm * uv.y;
                return show(col, p);
            }
            """;

    /** Two inks sinking through water. Each fold leaves a thread of pigment and a soft cloud behind. */
    static final String INK = LIBRARY + """
            half4 main(float2 p) {
                float2 uv = place(p);
                float2 o = (uv - float2(.5, .42)) * float2(1.7, 1.7 * uWindow.y / max(uWindow.x, 1.));
                float2 q = o;
                float3 col = float3(0.);
                for (int i = 1; i < 6; i++) {
                    float f = float(i);
                    float turn = mod(f, 2.) * 2. - 1.;
                    q += .78 / f * sin(f * float2(1.05, .88) * q.yx + float2(1.3, 3.9) * f + turn * uPhase);
                    float sheet = sin(.9 * q.x + 1.1 * q.y + .8 * f);
                    float near = abs(sheet);
                    float3 tone = mix(uWarm, uCool, .5 + .5 * sin(1.9 * f + .9 * q.x));
                    // One side of a fold is sharp, the other sinks away.
                    float side = sheet > 0. ? exp(-1.7 * near) : exp(-12. * near);
                    col += tone * (.33 * side + .26 * exp(-46. * near)) * (1.1 - .15 * f);
                }
                float depth = smoothstep(-1.2, 1.2, (q.x - o.x) + .5 * (q.y - o.y));
                col *= .26 + .98 * mix(depth, 1., .25);
                col = col / (1. + .42 * col);
                col *= .55 + .55 * smoothstep(1.35, .05, length((uv - float2(.64, .34)) * float2(1., 1.35)));
                return show(col, p);
            }
            """;

    /**
     * Rain on a window. Behind the glass is the blurred profile picture; every drop is a small lens
     * that shows all of it, upside down. A few drops run and leave a trail of beads.
     */
    static final String RAIN = LIBRARY + """
            uniform shader uAvatar;
            uniform float2 uAvatarSize;
            uniform float uSaturation, uBrightness;
            float3 behind(float2 at) {
                float3 c = uAvatar.eval(clamp(at, 0.02, .98) * uAvatarSize).rgb;
                c = clamp(mix(float3(dot(c, float3(.299, .587, .114))), c, uSaturation), 0., 1.);
                return mix(c * uBrightness, 1. - (1. - c) * uBrightness * .74, uDay);
            }
            float3 bead(float2 at, float2 centre, float r) {
                float2 d = (at - centre) / r;
                float reach = dot(d, d);
                return reach >= 1. ? float3(0.) : float3(d, smoothstep(1., .55, reach));
            }
            half4 main(float2 p) {
                float2 uv = place(p);
                float aspect = uWindow.y / max(uWindow.x, 1.);
                float turn = uPhase / 6.2831853;
                float3 drop = float3(0.);
                for (int i = 0; i < 3; i++) {
                    float f = float(i);
                    float2 grid = uv * float2(1., aspect) * (5.5 + 5. * f) + 3.7 * f;
                    float2 cell = floor(grid);
                    float2 seat = rnd2(cell + 17. * f);
                    float life = fract(seat.x * 7. + turn * (1. + floor(2.9 * seat.y)));
                    float r = (.10 + .20 * seat.y * seat.y) * smoothstep(0., .12, life) * smoothstep(1., .8, life);
                    float3 one = bead(fract(grid), .5 + .36 * (seat - .5), r + .001) * step(.30 + .16 * f, seat.x);
                    drop = one.z > drop.z ? one : drop;
                }
                float lane = uv.x * 7.;
                float id = floor(lane);
                float start = rnd(id + 3.);
                float run = fract(start + turn * (2. + floor(3. * rnd(id + 9.))));
                float glide = run + .035 * sin(run * 37. + id);
                float track = .5 + .23 * sin(uv.y * 13. + id * 4.) * .5 + .12 * (start - .5);
                float2 head = float2((track + id) / 7., glide * 1.3 - .15);
                float2 even = float2(1., aspect);
                float3 runner = bead(uv * even * float2(1., .72), head * even * float2(1., .72), .021);
                float above = head.y - uv.y;
                float wet = smoothstep(.10, .03, abs(fract(lane) - track)) * step(0., above) * smoothstep(.42, 0., above);
                float2 small = float2((fract(lane) - track) / 7., (fract(uv.y * 46.) - .5) / 46. * aspect);
                float3 trail = bead(small, float2(0.), .0068 * (.4 + .6 * rnd(floor(uv.y * 46.) + id)) + .0001);
                trail.z *= wet;
                drop = trail.z > drop.z ? trail : drop;
                drop = runner.z > drop.z ? runner : drop;
                float fog = 1. - .55 * wet;
                float3 col = behind(.5 + (uv - .5) * .74);
                float3 pane = mix(col, mix(float3(dot(col, float3(.333))), col, .8) * 1.06 + .035 * (1. - 2. * uDay), fog);
                float3 lens = behind(float2(.5) - drop.xy * float2(.52, .46) + (uv - .5) * .25);
                float rim = dot(drop.xy, drop.xy);
                // By night a drop glows from within, by day its edge is darker than the pane.
                lens = mix(lens * (1.32 - .75 * rim * rim) + .05, lens * (1.02 - .42 * rim * rim), uDay);
                lens += .55 * smoothstep(.30, .05, length(drop.xy - float2(-.34, -.42)));
                lens += .16 * smoothstep(.55, .95, rim) * smoothstep(.1, .8, drop.y);
                col = mix(pane, lens, drop.z);
                return half4(mix(uBase, clamp(col, 0., 1.), uLight), 1.);
            }
            """;

    private Scenes() {
    }
}
