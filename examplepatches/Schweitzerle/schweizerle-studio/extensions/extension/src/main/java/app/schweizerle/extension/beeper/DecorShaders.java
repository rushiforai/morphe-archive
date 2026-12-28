package app.schweizerle.extension.beeper;

/**
 * The decors of the inbox, each as one picture behind header and list. Nothing in here knows about
 * rows, so nothing can end or repeat at their edges. All sizes are in dp.
 */
final class DecorShaders {
    private DecorShaders() {
    }

    /**
     * uPlace: lower edge of the header, height the ground stands at, clock, day. uMode: strength in the
     * header and in the list. uTone and uEcho are the theme's accent and its counterpart.
     */
    private static final String FRAME = """
            uniform float2 uSize;
            uniform float4 uPlace;
            uniform float2 uMode;
            uniform float3 uTone;
            uniform float3 uEcho;
            uniform float3 uBase;
            float hash(float2 p) {
                float3 q = fract(p.xyx * .1031);
                q += dot(q, q.yzx + 33.33);
                return fract((q.x + q.y) * q.z);
            }
            float noise(float2 p) {
                float2 i = floor(p), f = fract(p);
                f = f * f * (3. - 2. * f);
                return mix(mix(hash(i), hash(i + float2(1., 0.)), f.x),
                        mix(hash(i + float2(0., 1.)), hash(i + float2(1., 1.)), f.x), f.y);
            }
            float fbm(float2 p) {
                return .54 * noise(p) + .28 * noise(p * 2.1 + 7.) + .18 * noise(p * 4.3 + 19.);
            }
            half4 ink(float3 rgb, float a) {
                a = clamp(a, 0., 1.);
                return half4(clamp(rgb, 0., 1.) * a, a);
            }
            half4 over(half4 below, half4 above) {
                return above + below * (1. - above.a);
            }
            float3 vivid(float3 c, float s) {
                float3 out3 = max(mix(float3(dot(c, float3(.3, .59, .11))), c, s), 0.);
                return out3 / max(max(out3.r, max(out3.g, out3.b)), .001);
            }
            // Header and list can wear different decors. One turns into the other without a line.
            half4 shown(half4 c, float2 p) {
                return c * mix(uMode.x, uMode.y, smoothstep(uPlace.x - 22., uPlace.x + 26., p.y));
            }
            // The words of the list stay calm without a visible column.
            float calm(float2 p) {
                return 1. - .34 * smoothstep(64., 150., p.x) * (1. - smoothstep(uSize.x - 110., uSize.x - 10., p.x))
                        * smoothstep(uPlace.x - 20., uPlace.x + 30., p.y);
            }
            """;

    /** Hills in the snow at the foot of the list. Three ridges stand behind each other in the mist. */
    static final String SNOW = FRAME + """
            float ridge(float x, float n) {
                return .66 * noise(float2(x * .0068 + n * 13.7, n)) + .28 * noise(float2(x * .016 + n * 7.1, n + 3.))
                        + .06 * noise(float2(x * .06 + n, n + 5.));
            }
            float crest(float x, float n) {
                return n < .5 ? 104. + 84. * ridge(x, 1.) : n < 1.5 ? 52. + 74. * ridge(x, 2.) : 2. + 62. * ridge(x, 3.);
            }
            // Firs in loose groups. They stand on the ridge and get lost in its snow.
            float firs(float x, float up, float n) {
                float cell = 15., found = 0.;
                for (int j = -1; j <= 1; j++) {
                    float id = floor(x / cell) + float(j);
                    float pick = hash(float2(id, n * 9. + 2.)), group = noise(float2(id * .21, n * 5.));
                    float size = (13. + 19. * pick) * (.7 + .3 * n) * step(.52, group + .22 * pick - .1);
                    float root = (id + .25 + .5 * hash(float2(id, n + 31.))) * cell;
                    float t = (up - crest(root, n) + 2.5) / max(size, .01);
                    if (size < 1. || t < 0. || t > 1.) continue;
                    float tier = fract(t * 4.2 + .1);
                    float wide = size * .25 * (1. - t) * (1.12 - .42 * tier);
                    found = max(found, smoothstep(.7, -.5, abs(x - root) - wide));
                }
                return found;
            }
            half4 main(float2 p) {
                float day = uPlace.w, up = uPlace.y - p.y;
                float3 cold = mix(float3(.34, .50, .86), float3(.50, .68, .94), day);
                half4 c = ink(cold, .30 * exp(-max(up - 90., 0.) / 130.));
                if (up > 260.) return shown(c, p);
                for (int i = 0; i < 3; i++) {
                    float n = float(i), top = crest(p.x, n), d = top - up;
                    if (i < 2) {
                        float3 wood = mix(mix(uBase, float3(.09, .15, .25), .84), float3(.46, .58, .72), day);
                        c = over(c, ink(mix(wood, cold, .30 - .16 * n), firs(p.x, up, n) * mix(.88, .70, day)));
                    }
                    float slope = (crest(p.x + 4., n) - crest(p.x - 4., n)) * .125;
                    float lit = clamp(.52 - 1.15 * slope, 0., 1.);
                    float3 shade = mix(mix(uBase, float3(.25, .35, .57), .46 + .16 * n), float3(.76, .85, .95) + .05 * n, day);
                    float3 light = mix(mix(uBase, float3(.70, .82, 1.), .50 + .10 * n), float3(1.), day);
                    float depth = exp(-max(d, 0.) / (26. + 10. * n));
                    float3 snow = mix(shade, light, lit * depth * .82);
                    snow += (noise(p * .9) - .5) * .022;
                    // Its foot dissolves in mist, so the next ridge does not cut it off.
                    snow = mix(snow, mix(mix(uBase, cold, .34), float3(.95, .97, 1.), day), .55 * smoothstep(18., 86., d));
                    float cover = smoothstep(-.8, .8, d);
                    c = over(c, ink(snow, cover * .97));
                    float spark = step(.9955, hash(floor(p * 1.5) + n)) * cover * depth;
                    c = over(c, ink(float3(1.), spark * .75));
                }
                return shown(c, p);
            }
            """;

    /** Charcoal at the foot of the list, still glowing in its cracks. Its warmth climbs up behind the chats. */
    static final String EMBER = FRAME + """
            // Lumps leaning on each other: the upper envelope of round shapes, no even line.
            float heap(float x, float n) {
                float cell = 27. - 5. * n, top = 20. - 18. * n + 46. * noise(float2(x * .014, n * 5. + 3.));
                for (int j = -2; j <= 2; j++) {
                    float id = floor(x / cell) + float(j);
                    float r = cell * (.55 + .55 * hash(float2(id, n + 2.)));
                    float at = (id + .5 + .7 * (hash(float2(id, n + 9.)) - .5)) * cell;
                    float base1 = (30. - 22. * n) + 52. * noise(float2(id * .37, n * 5. + 3.));
                    float away = (x - at) / r;
                    if (abs(away) < 1.) top = max(top, base1 + r * .62 * pow(1. - away * away, .62) + (hash(float2(id, n + 5.)) - .5) * .5 * (x - at));
                }
                return top;
            }
            half4 main(float2 p) {
                float day = uPlace.w, up = uPlace.y - p.y;
                float heat = smoothstep(.26, .74, noise(float2(p.x * .0085 + 3., 1.)));
                float3 deep = mix(float3(.78, .14, .04), float3(.95, .40, .16), day);
                float3 hot = mix(float3(1., .50, .13), float3(.99, .52, .12), day);
                float smoke = fbm(float2(p.x * .010 + .004 * up, up * .0065 + 4.));
                float rise = exp(-max(up - 20., 0.) / (80. + 130. * heat));
                half4 c = ink(mix(deep, hot, .30 * rise * heat), rise * (.24 + .28 * heat + .44 * smoke) * mix(.80, .44, day));
                // The last of it reaches the header.
                c = over(c, ink(deep, .09 * smoothstep(.36, .78, smoke) * (1. - rise)));
                if (up > 130.) return shown(c, p);
                for (int i = 0; i < 2; i++) {
                    float n = float(i), top = heap(p.x, n), d = top - up;
                    if (d < -14.) continue;
                    float slope = heap(p.x + 1.5, n) - heap(p.x - 1.5, n);
                    // Fire behind the heap shines around its outline.
                    c = over(c, ink(mix(deep, hot, heat), .34 * exp(-max(-d, 0.) / 4.) * step(d, 0.) * (.3 + .7 * heat)));
                    float3 coal = mix(mix(uBase, float3(.050, .038, .042), .80), float3(.90, .83, .80) + .04 * n, day);
                    float rough = fbm(p * float2(.16, .20) + n * 9.);
                    coal *= mix(.72 + .60 * rough, .90 + .16 * rough, day);
                    coal += mix(float3(.10, .095, .10), float3(.05), day) * clamp(.5 - .12 * slope, 0., 1.) * exp(-max(d, 0.) / 7.);
                    // Cracks are borders between two layers of noise. They only glow where it is still hot.
                    float vein = abs(noise(p * float2(.060, .075) + 1.6 * noise(p * .05 + n) + n * 17.) - .5);
                    float fine = abs(noise(p * .15 + 2.2 * noise(p * .08 + 5.) + n * 31.) - .5);
                    float live = clamp(heat * 1.15 * smoothstep(.34, .70, fbm(p * .024 + 11. + n)) + .10, 0., 1.) * smoothstep(0., 9., d);
                    live *= calm(p) * calm(p);
                    float glow = exp(-vein * 24.) * .55 + exp(-vein * 95.) + .45 * exp(-fine * 60.);
                    coal = mix(coal, mix(deep, hot, live), clamp(glow * live, 0., 1.) * .92);
                    coal = mix(coal, mix(hot, float3(1., .88, .58), .8 * (1. - day)), clamp(exp(-vein * 190.) * live * live, 0., 1.));
                    // Further down everything lies in the dark, or in white ash by day.
                    coal = mix(coal, mix(mix(uBase, float3(.05, .035, .04), .6), mix(uBase, float3(.97, .90, .86), .7), day), .62 * smoothstep(24., 120., d));
                    c = over(c, ink(coal, smoothstep(-.7, .7, d) * mix(.96, .90, day)));
                }
                return shown(c, p);
            }
            """;

    /** A meadow at night. It grows at the foot of the list, some blades stand in the light of a glow worm. */
    static final String MEADOW = FRAME + """
            half4 grass(half4 c, float2 p, float up, float cell, float tall, float n, float3 leaf, float3 lamp, float light, float soft) {
                for (int i = -2; i <= 2; i++) {
                    float id = floor(p.x / cell) + float(i);
                    float r = hash(float2(id, n)), s = hash(float2(id, n + 5.));
                    float wave = noise(float2(id * cell * .012, n * 3.));
                    float size = tall * (.34 + .80 * wave) * (.55 + .45 * r);
                    float t = clamp(up / size, 0., 1.);
                    float lean = (s - .5 + .5 * (wave - .5)) * 3.2 * cell;
                    float x = (id + .2 + .6 * s) * cell + lean * t * t;
                    float wide = (1.15 + .8 * r) * (1. - .92 * t);
                    float in1 = smoothstep(wide + soft, wide - soft, abs(p.x - x)) * step(up, size);
                    // Every fifth one carries seeds.
                    if (r > .8) in1 = max(in1, smoothstep(1.9 + soft, 1.9 - soft, length((p - float2(x, uPlace.y - size)) * float2(1., .42))));
                    float3 rgb = mix(leaf * (.62 + .55 * t), lamp, clamp(light * (.35 + .65 * t), 0., .85));
                    c = over(c, ink(rgb, in1));
                }
                return c;
            }
            float glow(float2 p, float x, float up, float wide) {
                return exp(-length(p - float2(uSize.x * x, uPlace.y - up)) / wide);
            }
            half4 main(float2 p) {
                float day = uPlace.w, up = uPlace.y - p.y;
                float3 lamp = mix(float3(.86, 1., .42), float3(.66, .74, .10), day);
                float near = glow(p, .17, 64., 15.) + .8 * glow(p, .63, 88., 13.) + .7 * glow(p, .90, 40., 14.);
                float far = glow(p, .17, 64., 62.) + .9 * glow(p, .63, 88., 70.) + .8 * glow(p, .90, 40., 58.);
                float3 dusk = mix(float3(.16, .40, .30), float3(.62, .82, .58), day);
                half4 c = ink(dusk, (.40 * exp(-max(up - 10., 0.) / 120.) + .05) * (.7 + .5 * fbm(p * .012)));
                c = over(c, ink(lamp, (.13 * far + .30 * near) * mix(1., .8, day)));
                if (up < 150.) {
                    float3 leaf = mix(mix(uBase, float3(.13, .33, .21), .74), float3(.44, .64, .40), day);
                    float3 mist = mix(mix(uBase, dusk, .55), float3(.80, .90, .78), day);
                    c = grass(c, p, up, 13., 132., 3., mist, lamp, .7 * near + .22 * far, 1.4);
                    c = grass(c, p + float2(4., 0.), up, 11., 96., 11., mix(leaf, mist, .42), lamp, .9 * near + .28 * far, .7);
                    c = grass(c, p + float2(9., 0.), up, 9., 62., 23., leaf, lamp, near + .22 * far, .4);
                    // Single blades get lost in the thick of the meadow.
                    float thick = smoothstep(34., -14., up + 14. * noise(float2(p.x * .05, 8.)));
                    c = over(c, ink(mix(mix(uBase, leaf, .55), float3(.70, .83, .66), day), thick * mix(.94, .97, day)));
                }
                float core = max(max(smoothstep(2.1, .8, length(p - float2(uSize.x * .17, uPlace.y - 64.))),
                        smoothstep(1.9, .7, length(p - float2(uSize.x * .63, uPlace.y - 88.)))),
                        smoothstep(1.7, .6, length(p - float2(uSize.x * .90, uPlace.y - 40.))));
                c = over(c, ink(mix(lamp, float3(1., 1., .86), .75 * (1. - day)), core));
                return shown(c, p);
            }
            """;

    /** Sunlight falls through the surface at the top and gets lost on its way down. */
    static final String REEF = FRAME + """
            // The swell bends light. Where it crowds, a wide patch of the surface ends up on a thin line,
            // so brightness is one over the area that is left. A few steps find the patch a point is lit by.
            float caustic(float2 p, float t) {
                float2 q = p;
                float3 bend = float3(0.);
                for (int pass = 0; pass < 3; pass++) {
                    float2 way = float2(0.);
                    bend = float3(0.);
                    float turn = .4, k = 1.;
                    for (int i = 0; i < 6; i++) {
                        float2 d = float2(cos(turn), sin(turn));
                        float at = dot(d, q) * k + t * (.8 + .23 * float(i)) + 1.7 * float(i);
                        way += d * cos(at) / k;
                        bend -= sin(at) * float3(d.x * d.x, d.y * d.y, d.x * d.y);
                        turn += 2.399;
                        k *= 1.17;
                    }
                    q = p - .36 * way;
                }
                float area = (1. + .36 * bend.x) * (1. + .36 * bend.y) - .1296 * bend.z * bend.z;
                return .15 / (abs(area) + .10);
            }
            half4 main(float2 p) {
                float day = uPlace.w, down = clamp(p.y / uSize.y, 0., 1.), t = uPlace.z;
                float3 sea = mix(float3(.26, .88, .90), float3(.0, .56, .68), day);
                sea = mix(sea, vivid(uTone, 1.2), .16);
                float2 q = float2(p.x * .052 - p.y * .010, p.y * .070);
                q += 1.7 * float2(noise(p * .013), noise(p * .013 + 40.));
                float light = caustic(q, t), soft = caustic(q * .47 + 9., t * .7);
                float patches = smoothstep(.24, .76, fbm(p * .0075 + 3.));
                float show = (1. - .86 * smoothstep(0., .90, down)) * (.22 + .78 * patches) * calm(p);
                half4 c = ink(mix(sea, mix(uBase, sea, .5), down), mix(mix(.24, .36, day), .10, down) + .10 * soft * show);
                c = over(c, ink(day > .5 ? float3(1.) : mix(sea, float3(.85, 1., .97), .62), light * show * mix(.66, 1.3, day)));
                float2 sun = p - float2(uSize.x * .78, -70.);
                float angle = atan(sun.x, sun.y);
                float shaft = pow(noise(float2(angle * 7. + 3., 1. + t * .2)), 2.) + .5 * pow(noise(float2(angle * 19., 5. + t * .3)), 3.);
                c = over(c, ink(mix(sea, float3(1.), .45), shaft * .40 * exp(-length(sun) / (uSize.y * .42)) * calm(p)));
                return shown(c, p);
            }
            """;

    /** The milky way crosses the whole screen, a ringed planet stands in the header. */
    static final String ASTRAL = FRAME + """
            half4 orb(float2 q, float r, float2 sun, float3 color, float day) {
                float2 f = q / r;
                float3 n = float3(f, sqrt(max(0., 1. - dot(f, f))));
                float lit = smoothstep(-.10, .42, dot(n, normalize(float3(sun, .18))));
                float relief = .62 + .62 * fbm(q * 4.2 / r + 3.);
                float3 rgb = color * (lit * relief) + color * mix(.085, .34, day) + float3(.03, .04, .08) * (1. - lit);
                return ink(rgb, smoothstep(r + .35, r - .35, length(q)));
            }
            float star(float2 p, float cell, float n) {
                float2 id = floor(p / cell), f = (fract(p / cell) - .5) * cell;
                float pick = hash(id + n);
                float2 at = (float2(hash(id + n + 4.), hash(id + n + 9.)) - .5) * cell * .7;
                float size = .30 + .80 * pow(hash(id + n + 2.), 5.);
                float2 q = f - at;
                float d = length(q);
                float ray = exp(-abs(q.x) * 5.) * exp(-abs(q.y) * .9) + exp(-abs(q.y) * 5.) * exp(-abs(q.x) * .9);
                return step(.56, pick) * (smoothstep(size + .35, size - .35, d) + .30 * exp(-d / (1.5 * size)) + .55 * ray * step(.86, size));
            }
            half4 main(float2 p) {
                float day = uPlace.w;
                float3 gold = mix(float3(1., .85, .58), float3(.58, .36, .10), day);
                float3 far = vivid(uEcho, 1.7);
                float2 s = p;
                float2 warp = float2(noise(s * .007 + 3.), noise(s * .007 + 19.)) - .5;
                float across = dot(p - uSize * .5, normalize(float2(uSize.y, -uSize.x * .9))) + 130. * warp.x;
                float band = exp(-pow(across / (uSize.x * .36), 2.));
                float cloud = fbm(s * .0085 + 1.1 * warp), dust = fbm(s * .017 + 1.6 * warp + 7.);
                // Dust only dims the light, so the clouds have no edges.
                float lane = 1. - .72 * band * smoothstep(.44, .74, dust);
                float3 mist = mix(far, vivid(uTone, 1.9), smoothstep(.30, .70, cloud));
                half4 c = ink(mist, (.05 + band * (.10 + .62 * cloud * cloud)) * lane * mix(.80, .30, day) * calm(p));
                c = over(c, ink(mix(gold, float3(1.), .4 * (1. - day)), band * band * lane * cloud * cloud * mix(.26, .12, day)));
                float field = star(p, 15., 0.) * (.45 + .55 * band) + star(p + 5., 31., 40.);
                c = over(c, ink(mix(gold, day > .5 ? gold : float3(1.), .45), field * calm(p) * mix(.95, .8, day)));
                float2 q = p - float2(uSize.x * .60, uPlace.x - 33.);
                float d = length(q);
                c = over(c, ink(gold, (.34 * exp(-max(d - 13., 0.) / 7.) + .13 * exp(-max(d - 13., 0.) / 60.)) * mix(1., .5, day)));
                float2 tilt = float2(q.x * .966 + q.y * .259, q.y * .966 - q.x * .259);
                float ring = abs(length(tilt / float2(46., 11.5)) - 1.) * 11.5;
                float side = .5 + .5 * tilt.x / 46.;
                if (tilt.y < 0.) c = over(c, ink(gold, smoothstep(.9, .15, ring) * .75 * side));
                c = over(c, orb(q, 13., float2(-.86, -.35), mix(float3(1., .94, .82), gold, day * .75), day));
                if (tilt.y >= 0.) c = over(c, ink(gold, smoothstep(.9, .15, ring) * .9 * side));
                return shown(c, p);
            }
            """;

    /** One single tube. It comes in below the header, takes the corner and runs down beside the pictures. */
    static final String NEON = FRAME + """
            half4 main(float2 p) {
                float day = uPlace.w, left = 9., turn = 34., top = uPlace.x - 4.;
                float2 q = p - float2(left + turn, top + turn);
                float d = q.x > 0. && q.y > 0. ? min(p.y - top, p.x - left)
                        : q.x > 0. ? abs(p.y - top) : q.y > 0. ? abs(p.x - left) : abs(length(q) - turn);
                float run = (uSize.x - max(p.x, left) + max(p.y - top, 0.)) / (uSize.x + uSize.y);
                float3 gas = mix(vivid(uTone, 2.1), vivid(uEcho, 2.1), smoothstep(.10, .80, run));
                float level = mix(1., .66, day);
                half4 c = ink(gas, (.46 * exp(-d / 2.8) + .22 * exp(-d / 13.) + .16 * exp(-d / 58.) + .05) * level);
                c = over(c, ink(gas, smoothstep(1.95, 1.25, d)));
                c = over(c, ink(mix(gas, float3(1.), .86 * (1. - day)), smoothstep(1.25, .2, d)));
                return shown(c, p);
            }
            """;

    private static final String RELIEF = """
            uniform shader uTile;
            float2 slope(float2 p) {
                return float2(uTile.eval(p + float2(.7, 0.)).r - uTile.eval(p - float2(.7, 0.)).r,
                        uTile.eval(p + float2(0., .7)).r - uTile.eval(p - float2(0., .7)).r);
            }
            """;

    /** One large sheet of handmade paper. Soft folds run across it. */
    static final String PAPER = FRAME + RELIEF + """
            float swell(float2 s) {
                float2 w = s + 60. * float2(noise(s * .007), noise(s * .007 + 9.));
                return fbm(float2(w.x * .0042 + w.y * .0022, w.y * .0105 - w.x * .0030));
            }
            half4 main(float2 p) {
                float day = uPlace.w;
                float2 s = p;
                float3 sheet = mix(mix(uBase, float3(.98, .90, .78), .115), float3(.995, .975, .935), day);
                sheet = mix(sheet, uTone, .05);
                float light = dot(slope(s), float2(-.62, -.78));
                float fold = (swell(s + float2(2., 5.)) - swell(s - float2(2., 5.))) * 5.;
                float cloud = fbm(s * .021) - .5;
                float3 rgb = sheet * (1. + light * mix(1.35, .52, day) + cloud * mix(.20, .05, day) - fold * mix(.42, .13, day));
                // A few long fibres in the colour of the theme.
                float thread = abs(noise(s * float2(.020, .034) + 5. * noise(s * .010)) - .5);
                float some = smoothstep(.56, .72, noise(s * .018 + 21.));
                rgb = mix(rgb, mix(sheet, uTone, .55), smoothstep(.0055, .0015, thread) * some * .55);
                return shown(ink(rgb, 1.), p);
            }
            """;

    /** Wool in the colours of the theme, felted into each other. The header is sewn on. */
    static final String FELT = FRAME + RELIEF + """
            half4 main(float2 p) {
                float day = uPlace.w;
                float seam = uPlace.x - 7. + 2.5 * sin(p.x * .021 + .6);
                float2 s = p + float2(0., p.y < seam ? 0. : 300.);
                float light = dot(slope(s), float2(-.6, -.8));
                float2 w = s + 46. * (float2(fbm(s * .010), fbm(s * .010 + 30.)) - .5) * 2.;
                float patches = smoothstep(.26, .74, noise(w * .0040 + 2.)), plain = smoothstep(.30, .76, fbm(w * .0048 + 40.));
                // Two dyes that lie close together. Far apart they would look like camouflage.
                float3 dye = vivid(mix(uTone, uEcho, .08 + .34 * patches), 1.05);
                float3 wool = mix(uBase, dye, mix(.31, .30, day) * (1. - .55 * plain));
                float fibre = uTile.eval(s * .55).r + .7 * uTile.eval(s.yx * .83 + 40.).r - .85;
                float3 rgb = wool * (1. + light * mix(.42, .20, day) + fibre * mix(.85, .34, day) + (fbm(s * .05) - .5) * mix(.26, .08, day));
                float d = p.y - seam;
                rgb *= 1. - mix(.42, .16, day) * exp(-max(d, 0.) / 5.) * step(0., d) - .16 * exp(-max(-d, 0.) / 2.) * step(d, 0.);
                float3 yarn = mix(mix(uTone, float3(1.), .55), vivid(uTone, 1.2) * .62, day);
                float id = floor(p.x / 8.4);
                float2 q = p - float2((id + .5) * 8.4, uPlace.x - 13. + 2.5 * sin((id + .5) * 8.4 * .021 + .6));
                q.y += .5 * (hash(float2(id, 3.)) - .5);
                q = float2(q.x + q.y * .16, q.y - q.x * .10);
                float along = clamp(q.x, -2.3, 2.3), away = length(q - float2(along, 0.));
                float under = length(q - float2(along, 0.) - float2(.5, 1.1));
                rgb *= 1. - .5 * smoothstep(1.8, .3, under);
                float twist = .5 + .5 * sin((q.x * 1.3 + q.y * 2.2) * 3.2);
                float round1 = sqrt(max(0., 1. - pow(away / 1.05, 2.))) * (.72 - .38 * q.y);
                rgb = mix(rgb, yarn * (.42 + .72 * round1) * (.86 + .2 * twist), smoothstep(1.15, .75, away));
                return shown(ink(rgb, 1.), p);
            }
            """;
}
