// `first` is the pixel of the merged photo where the result starts, so that the pattern begins with red for every sensor.
// Turns the merged burst into a full-colour raw photo ("resolve"): where few frames contributed, colours are
// interpolated from a Bayer pattern instead of taken from the merge. The pattern has red at even and blue at odd positions.
// Working images carry a BORDER on every side: there the merged photo's edge pixels repeat while the pattern goes on.
#define BORDER 4
#define IS_GREEN(x, y) (((x) ^ (y)) & 1)
#define AT(x, y) (((y) + BORDER) * (width + 2 * BORDER) + (x) + BORDER)

/// Position of the highest set bit, -1 for zero.
inline int log2_floor(int value) { return 31 - (int)clz(value); }

inline int shift(int value, int by) { return by < 0 ? value >> min(-by, 31) : value << by; }

/// Twice the base-2 logarithm, rounded down to half steps.
inline int log2_halves(int value) { int top = log2_floor(value); return value > 0 ? 2 * top + (top > 0 ? (value >> (top - 1)) & 1 : 0) : -2; }

/// Mixes two values, leaning to the first by how much smaller its cost is.
inline int lean(int near, int far, int cost_near, int cost_far) {
    return near + shift(far - near, clamp(log2_floor(cost_near) - log2_floor(max(cost_near + cost_far, 1)), -15, 15));
}

/// Interpolates between neighbours `a` and `b`, given as (guide, value), and adds the detail the guide shows at the centre.
inline int between(int centre, int2 a, int2 b) {
    int cost_a = abs(centre - a.x) >> 1, cost_b = abs(centre - b.x) >> 1;
    bool swap = cost_a > cost_b;
    int2 near = swap ? b : a, far = swap ? a : b;
    int guide = lean(near.x, far.x, min(cost_a, cost_b), max(cost_a, cost_b));
    int value = lean(near.y, far.y, min(cost_a, cost_b), max(cost_a, cost_b));
    int positive = max(value, 0), ratio = log2_halves(positive) - log2_halves(max(positive, max(guide, centre)));
    int detail = shift(centre - guide, max(ratio >> 1, -15));
    return value + detail + (ratio & 1 ? detail >> 1 : 0);
}

/// Mixes two interpolation directions by their squared costs.
inline int choose(int a, int b, int cost_a, int cost_b) {
    int square_a = cost_a * cost_a >> 1, square_b = cost_b * cost_b >> 1;
    return square_a > square_b ? lean(b, a, square_b, square_a) : lean(a, b, square_a, square_b);
}

inline int merged_at(int x, int y, int2 first, int width, int height) { return clamp(y + first.y, 0, height - 1) * width + clamp(x + first.x, 0, width - 1); }

inline int bayer(global const half *merged, int2 first, int x, int y, int width, int height, float white) {
    int channel = IS_GREEN(x, y) ? 1 : (x & 1) * 2;
    return convert_int_rte(clamp(vload_half(merged_at(x, y, first, width, height) * 4 + channel, merged) * white, 0.0f, white));
}

/// Picks the Bayer pattern from the merged colours and softens green by its diagonal neighbours. `sharpness` 65536 keeps it as it is.
kernel void pick_bayer(global const half *merged, global short *pattern, float white, int sharpness, int2 first, int width, int height) {
    int x = get_global_id(0) - BORDER, y = get_global_id(1) - BORDER, centre = bayer(merged, first, x, y, width, height, white);
    if (IS_GREEN(x, y)) {
        int sum = 4 * centre + 4;
        for (int i = 0; i < 4; i++) sum += bayer(merged, first, x + (i & 1) * 2 - 1, y + (i & 2) - 1, width, height, white);
        sum >>= 3;
        centre = sum + ((centre - sum) * sharpness + 32768 >> 16);
    }
    pattern[AT(x, y)] = centre;
}

/// Averages three pixels in a line, the middle one twice.
inline int soft(int a, int middle, int b) { return rhadd(hadd(a, b), middle); }

/// How much a line across the pixel changes along `p`, the averages of five parallel lines.
inline int change(int far_a, int a, int centre, int b, int far_b) {
    return ((abs(centre - rhadd(far_a, far_b)) >> 2) * 9 >> 3) + (abs(centre - rhadd(a, b)) >> 3) + (abs(a - b) >> 1);
}

#define PIXEL(dx, dy) pattern[AT(x + (dx), y + (dy))]
#define ACROSS(dy) hadd(rhadd((int)PIXEL(-1, dy), (int)PIXEL(1, dy)), (int)PIXEL(0, dy))
#define DOWN(dx) hadd(rhadd((int)PIXEL(dx, -1), (int)PIXEL(dx, 1)), (int)PIXEL(dx, 0))

/// Green for every pixel, following edges.
kernel void fill_green(global const short *pattern, global short *green, int width, int height) {
    int x = get_global_id(0) - 1, y = get_global_id(1) - 1, centre = PIXEL(0, 0), result = centre;
    if (!IS_GREEN(x, y)) {
        int left = PIXEL(-1, 0), right = PIXEL(1, 0), up = PIXEL(0, -1), down = PIXEL(0, 1);
        int across = between(soft(left, centre, right), (int2)(rhadd(hadd((int)PIXEL(-2, 0), centre), left), left), (int2)(rhadd(hadd(centre, (int)PIXEL(2, 0)), right), right));
        int upright = between(soft(up, centre, down), (int2)(rhadd(hadd((int)PIXEL(0, -2), centre), up), up), (int2)(rhadd(hadd(centre, (int)PIXEL(0, 2)), down), down));
        result = choose(across, upright, change(DOWN(-2), DOWN(-1), DOWN(0), DOWN(1), DOWN(2)), change(ACROSS(-2), ACROSS(-1), ACROSS(0), ACROSS(1), ACROSS(2)));
    }
    green[AT(x, y)] = result;
}

#define PAIR(dx, dy) (int2)(green[AT(x + (dx), y + (dy))], PIXEL(dx, dy))

/// Fills in red and blue, blends with the merged colours and applies gains and black level.
kernel void finish_colour(global const half *merged, global const short *pattern, global const short *green, global ushort *raw, float white, float share_scale, float share_bias, float4 gains, float4 black, float final_white, int2 first, int width, int height) {
    int x = get_global_id(0), y = get_global_id(1), at = y * width + x;
    float4 pixel = vload_half4(merged_at(x, y, first, width, height), merged);
    float3 colour = pixel.xyz;
    float share = clamp(pixel.w * share_scale + share_bias, 0.0f, 1.0f);
    if (share > 0) {
        int own = PIXEL(0, 0), centre = green[AT(x, y)], red, blue;
        if (IS_GREEN(x, y)) {
            int across = between(centre, PAIR(-1, 0), PAIR(1, 0)), down = between(centre, PAIR(0, -1), PAIR(0, 1));
            red = y & 1 ? down : across;
            blue = y & 1 ? across : down;
        } else {
            int2 a = PAIR(-1, -1), b = PAIR(1, 1), c = PAIR(1, -1), d = PAIR(-1, 1);
            int other = choose(between(centre, a, b), between(centre, c, d), rhadd(abs(own - a.y), abs(own - b.y)), rhadd(abs(own - c.y), abs(own - d.y)));
            red = y & 1 ? other : own;
            blue = y & 1 ? own : other;
        }
        colour = mix(colour, (float3)(red, centre, blue) / white, share);
    }
    ushort3 result = convert_ushort3_sat_rte(colour * gains.xyz * (final_white - black.xyz) + black.xyz);
    raw[at] = result.x;
    raw[at + width * height] = result.y;
    raw[at + 2 * width * height] = result.z;
}
