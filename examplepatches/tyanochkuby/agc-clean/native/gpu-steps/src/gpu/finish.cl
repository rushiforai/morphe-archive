// Full-resolution finishing steps of a photo: raw to YUV, brightness noise removal, guided upsample with sharpening.
// Working images carry HALO repeated columns on both sides, so only rows need clamping when neighbours are read.
#define HALO 8
#define ROW(y) (clamp(y, 0, height - 1) * (width + 2 * HALO) + HALO)

inline void store_with_halo(global short *image, int x, int y, int width, short8 pixels) {
    global short *row = image + y * (width + 2 * HALO) + HALO;
    vstore8(pixels, 0, row + x);
    if (x == 0) vstore8((short8)pixels.s0, 0, row - HALO);
    if (x == width - 8) vstore8((short8)pixels.s7, 0, row + width);
}

// ---- raw to YUV ----

inline float lens_gain(global const float *mesh, int channel, float x, float y) {
    int column = min((int)x, 31), row = min((int)y, 23);
    float right = x - column, below = y - row;
    global const float *top = mesh + (row * 33 + column) * 3 + channel, *bottom = top + 99;
    return mix(mix(top[0], top[3], right), mix(bottom[0], bottom[3], right), below);
}

inline float soft_clip(float value) {
    return min(value > 29490.3f ? 29490.3f + (value - 29490.3f) / 8 : value, 32767.0f);
}

kernel void raw_to_yuv(global const ushort *raw, global const float *mesh, global short *yuv, float4 black, float4 white_balance, int raw_width, int width, int height) {
    int column = get_global_id(0), y = get_global_id(1), x = min(column, raw_width - 1);
    float mesh_x = x * 32.0f / (raw_width - 1), mesh_y = y * 24.0f / (height - 1);
    int plane = raw_width * height, at = y * raw_width + x;
    float r = soft_clip((raw[at] - black.x) * white_balance.x * lens_gain(mesh, 0, mesh_x, mesh_y));
    float g = soft_clip((raw[at + plane] - black.y) * white_balance.y * lens_gain(mesh, 1, mesh_x, mesh_y));
    float b = soft_clip((raw[at + 2 * plane] - black.z) * white_balance.z * lens_gain(mesh, 2, mesh_x, mesh_y));
    float luma = .2126f * r + .7152f * g + .0722f * b;
    int to = y * width + column;
    yuv[to] = convert_short_sat_rte(luma);
    yuv[to + width * height] = convert_short_sat_rte((b - luma) / 1.3092f);
    yuv[to + 2 * width * height] = convert_short_sat_rte((r - luma) / .7874f);
}

// ---- noise removal, one pyramid level ----

/// Levels count down by one per halving. The full-size level judges brightness from the photo, smaller ones from the layer being filtered.
#define FULL_SIZE 2

/// From the coarser level: x = correction to add before filtering, y = soft layer that is set aside while filtering.
/// Only the full-size level sets a soft layer aside.
kernel void split_coarse(global const short *noisy, global const short *clean, global short2 *split, int level, int width, int height) {
    int x = get_global_id(0), y = get_global_id(1), left = max(x - 1, 0), right = min(x + 1, width - 1);
    short rows[3];
    for (int i = 0; i < 3; i++) {
        global const short *row = clean + clamp(y + i - 1, 0, height - 1) * width;
        rows[i] = rhadd(hadd(row[left], row[right]), row[x]);
    }
    short soft = level == FULL_SIZE ? hadd(rhadd(rows[0], rows[2]), rows[1]) : (short)0;
    int at = y * width + x;
    split[at] = (short2)(sub_sat(sub_sat(clean[at], noisy[at]), soft), soft);
}

/// Doubles the size of a coarse layer, for eight pixels starting at even `x`.
inline short16 doubled(global const short2 *coarse, int x, int y, int width, int height) {
    int half_width = width / 2, half_height = height / 2, cx = x / 2, cy = y / 2;
    global const short2 *near_row = coarse + cy * half_width, *far_row = coarse + clamp(cy + (y & 1 ? 1 : -1), 0, half_height - 1) * half_width;
    short2 n[6], f[6];
    for (int i = 0; i < 6; i++) {
        int column = clamp(cx + i - 1, 0, half_width - 1);
        n[i] = near_row[column];
        f[i] = far_row[column];
    }
    short2 out[8];
    for (int i = 0; i < 8; i++) {
        int c = i / 2 + 1, side = i & 1 ? c + 1 : c - 1;
        out[i] = hadd(n[c], rhadd(rhadd(n[side], f[c]), rhadd(hadd(n[side], f[c]), rhadd(n[c], f[side]))));
    }
    return (short16)(out[0], out[1], out[2], out[3], out[4], out[5], out[6], out[7]);
}

/// The detail layer that gets filtered.
kernel void detail_layer(global const short *image, global const short2 *split, global short *detail, int width, int height) {
    int x = get_global_id(0) * 8, y = get_global_id(1);
    store_with_halo(detail, x, y, width, add_sat(vload8(0, image + y * width + x), doubled(split, x, y, width, height).even));
}

/// The original's integer square root of the expected noise variance.
inline ushort8 noise_threshold(short8 brightness, int8 slope_strength, int8 floor_strength, int2 noise) {
    int8 variance = max(((floor_strength * noise.y) >> 8) + ((((convert_int8(max(brightness, (short8)0)) * noise.x) >> 8) * slope_strength) >> 8), 1);
    int8 exponent = 31 - convert_int8(clz(variance));
    int8 mantissa = ((variance << (31 - exponent)) >> 21) & 1023;
    int8 code = exponent * 1024 + mantissa, half_exponent = code >> 11;
    return convert_ushort8_sat(((int8)1 << half_exponent) + (((code & 2047) << half_exponent) >> 11));
}

constant int SHARE[13] = {8192, 6554, 5461, 4681, 4096, 3641, 3277, 2979, 2731, 2521, 2341, 2185, 2048};

/// Adds up the neighbours whose surroundings look alike.
typedef struct { int8 strict, loose; short8 strict_weight, loose_weight; } Alike;

inline void add_neighbour(Alike *sum, short8 neighbour, ushort8 difference, ushort8 threshold, int shift) {
    short8 alike = difference <= threshold, nearly = (difference >> (ushort8)1) <= threshold;
    sum->strict += convert_int8(neighbour & alike) << shift;
    sum->loose += convert_int8(neighbour & nearly) << shift;
    sum->strict_weight -= alike << (short8)shift;
    sum->loose_weight -= nearly << (short8)shift;
}

inline short8 average(const Alike *found, int enough) {
    short8 use_strict = found->strict_weight > (short8)enough;
    int8 sum = select(found->loose, found->strict, convert_int8(use_strict));
    short8 weight = select(found->loose_weight, found->strict_weight, use_strict) - (short8)4;
    int8 share = (int8)(SHARE[weight.s0], SHARE[weight.s1], SHARE[weight.s2], SHARE[weight.s3], SHARE[weight.s4], SHARE[weight.s5], SHARE[weight.s6], SHARE[weight.s7]);
    return convert_short8((sum * share + 16384) >> 15);
}

inline Alike only_itself(short8 pixels) {
    Alike sum = {convert_int8(pixels) * 4, convert_int8(pixels) * 4, 4, 4};
    return sum;
}

/// Comparing a pixel with a neighbour equals comparing that neighbour with the pixel, so four directions cover all eight neighbours.
/// With SHARING 1 every work group keeps them in a small tile, with 0 nothing is shared.
constant int DX[4] = {1, 0, 1, -1}, DY[4] = {0, 1, 1, 1};

#if SHARING == 0
#define ROWS_ARGUMENT
#define ROWS_VALUE
#define PREPARE_ROWS(image, step)

inline ushort8 row_difference(short8 p[5][5], int r, int c, int dx, int dy) {
    ushort8 left = abs_diff(p[r][c - 1], p[r + dy][c - 1 + dx]), middle = abs_diff(p[r][c], p[r + dy][c + dx]), right = abs_diff(p[r][c + 1], p[r + dy][c + 1 + dx]);
    return rhadd(hadd(left, right), middle);
}

/// Averages each pixel with those of its 8 neighbours at distance `step` whose surroundings look alike.
inline short8 average_alike(global const short *image, int x, int y, int step, ushort8 threshold, int enough, int width, int height) {
    short8 p[5][5];
    for (int r = 0; r < 5; r++) {
        global const short *row = image + ROW(y + (r - 2) * step) + x;
        for (int c = 0; c < 5; c++) p[r][c] = vload8(0, row + (c - 2) * step);
    }
    Alike sum = only_itself(p[2][2]);
    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
        if (dx == 0 && dy == 0) continue;
        ushort8 rows[3];
        for (int r = 0; r < 3; r++) rows[r] = row_difference(p, r + 1, 2, dx, dy);
        add_neighbour(&sum, p[2 + dy][2 + dx], hadd(rhadd(rows[0], rows[2]), rows[1]), threshold, dx == 0 || dy == 0);
    }
    return average(&sum, enough);
}
#else
#define MARGIN 4
#define ROWS_ARGUMENT , local ushort *rows
#define ROWS_VALUE , rows
#define ROW_STRIDE (TILE_ITEMS * 8 + 2 * MARGIN)
#define PREPARE_ROWS(image, step) prepare_rows(image, rows, step, width, height)

/// For eight pixels: their differences to the neighbour in each of the four directions, averaged over three columns.
inline void compare_rows(global const short *image, local ushort *to, int x, int y, int step, int stride, int width, int height) {
    global const short *here = image + ROW(y) + x, *below = image + ROW(y + step) + x;
    short8 p[4], q[5];
    for (int c = 0; c < 4; c++) p[c] = vload8(0, here + (c - 1) * step);
    for (int c = 0; c < 5; c++) q[c] = vload8(0, below + (c - 2) * step);
    vstore8(rhadd(hadd(abs_diff(p[0], p[1]), abs_diff(p[2], p[3])), abs_diff(p[1], p[2])), 0, to);
    for (int dx = 0; dx < 3; dx++) {
        int direction = dx == 0 ? 3 : dx;
        vstore8(rhadd(hadd(abs_diff(p[0], q[dx]), abs_diff(p[2], q[dx + 2])), abs_diff(p[1], q[dx + 1])), 0, to + direction * stride);
    }
}

/// Every work item of the group fills its part of the tile, which reaches MARGIN columns and up to 2 * step rows beyond the group's pixels.
inline void prepare_rows(global const short *image, local ushort *rows, int step, int width, int height) {
    int left = get_group_id(0) * TILE_ITEMS * 8 - MARGIN, top = get_group_id(1) * TILE_ROWS - 2 * step, count = (TILE_ITEMS + 1) * (TILE_ROWS + 3 * step);
    for (int i = get_local_id(1) * TILE_ITEMS + get_local_id(0); i < count; i += TILE_ITEMS * TILE_ROWS) {
        int column = i % (TILE_ITEMS + 1) * 8, line = i / (TILE_ITEMS + 1);
        compare_rows(image, rows + line * 4 * ROW_STRIDE + column, left + column, top + line, step, ROW_STRIDE, width, height);
    }
    barrier(CLK_LOCAL_MEM_FENCE);
}

inline ushort8 difference_at(local const ushort *middle, int line) {
    return hadd(rhadd(vload8(0, middle - line), vload8(0, middle + line)), vload8(0, middle));
}

/// Averages each pixel with those of its 8 neighbours at distance `step` whose surroundings look alike.
inline short8 average_alike(global const short *image, int x, int y, int step, ushort8 threshold, int enough, int width, int height, local const ushort *rows) {
    int stride = ROW_STRIDE, line = 4 * stride * step;
    Alike sum = only_itself(vload8(0, image + ROW(y) + x));
    for (int i = 0; i < 4; i++) {
        local const ushort *middle = rows + ((int)get_local_id(1) + 2 * step) * 4 * stride + i * stride + (int)get_local_id(0) * 8 + MARGIN;
        int dx = DX[i] * step, dy = DY[i] * step, shift = i < 2;
        add_neighbour(&sum, vload8(0, image + ROW(y + dy) + x + dx), difference_at(middle, line), threshold, shift);
        add_neighbour(&sum, vload8(0, image + ROW(y - dy) + x - dx), difference_at(middle - DY[i] * line - dx, line), threshold, shift);
    }
    return average(&sum, enough);
}
#endif

/// Strength map values under eight pixels.
inline int8 strength(global const ushort *map, int x, int y, int level) {
    global const ushort *row = map + min((y << 2 >> level) >> 2, 767) * 1020;
    int v[8];
    for (int i = 0; i < 8; i++) v[i] = row[min(((x + i) << 2 >> level) >> 2, 1019)];
    return (int8)(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7]);
}

#define MAP_PLANE (1020 * 768)
/// Up to this strength the filter has no effect.
#define UNFILTERED 512

/// Marks the tiles where filtering changes the photo. Elsewhere the strength map keeps all of the original detail.
/// Tiles are marked from two pixels beyond their edges, because the second filter pass reads that far.
kernel void mark_busy(global const ushort *map, global uchar *busy, int level, int width, int height) {
    int2 id = (int2)(get_global_id(0), get_global_id(1)), size = (int2)(TILE_ITEMS * 8, TILE_ROWS), limit = (int2)(width, height) - 1;
    int2 first = clamp(id * size - 2, 0, limit) >> level, last = min(clamp(id * size + size + 1, 0, limit) >> level, (int2)(1019, 767));
    ushort strongest = 0;
    for (int y = first.y; y <= last.y; y++) for (int x = first.x; x <= last.x; x++) strongest = max(strongest, map[MAP_PLANE + y * 1020 + x]);
    busy[id.y * get_global_size(0) + id.x] = strongest > UNFILTERED;
}

#define IS_BUSY busy[y / TILE_ROWS * ((width / 8 + TILE_ITEMS - 1) / TILE_ITEMS) + x / (TILE_ITEMS * 8)]

kernel void filter_wide(global const short *image, global const ushort *map, global const short *detail, global short *filtered, int2 noise, int enough, int level, int width, int height, global const uchar *busy ROWS_ARGUMENT) {
    int x = get_global_id(0) * 8, y = get_global_id(1);
    if (!IS_BUSY) return;
    PREPARE_ROWS(detail, 2);
    short8 brightness = level == FULL_SIZE ? vload8(0, image + y * width + x) : vload8(0, detail + ROW(y) + x);
    ushort8 threshold = noise_threshold(brightness, strength(map + MAP_PLANE, x, y, level), strength(map + 2 * MAP_PLANE, x, y, level), noise);
    store_with_halo(filtered, x, y, width, average_alike(detail, x, y, 2, threshold, enough, width, height ROWS_VALUE));
}

/// Second filter pass, then puts back some of the original detail and the soft layer.
kernel void filter_narrow(global const short *image, global const ushort *map, global const short *detail, global const short *filtered, global const short2 *split, global short *result, int2 noise, int enough, int level, int width, int height, global const uchar *busy ROWS_ARGUMENT) {
    int x = get_global_id(0) * 8, y = get_global_id(1), at = y * width + x;
    short8 original = vload8(0, image + at), soft = doubled(split, x, y, width, height).odd;
    if (!IS_BUSY) {
        vstore8(select(add_sat(vload8(0, detail + ROW(y) + x), soft), original, original > (short8)28670), 0, result + at);
        return;
    }
    PREPARE_ROWS(filtered, 1);
    short8 brightness = level == FULL_SIZE ? original : vload8(0, filtered + ROW(y) + x);
    int8 slope_strength = strength(map + MAP_PLANE, x, y, level);
    ushort8 threshold = noise_threshold(brightness, slope_strength, strength(map + 2 * MAP_PLANE, x, y, level), noise);
    uint8 clean = convert_uint8(convert_int8(average_alike(filtered, x, y, 1, threshold, enough, width, height ROWS_VALUE)) + 32768);
    uint8 noisy = convert_uint8(convert_int8(vload8(0, detail + ROW(y) + x)) + 32768);
    int8 kept = select(select(select((int8)255, (int8)180, slope_strength > UNFILTERED), (int8)127, slope_strength > 1024), (int8)90, slope_strength > 2048);
    uint8 keep = convert_uint8(kept * 257);
    uint8 blend = noisy * keep + clean * (65535 - keep);
    blend = (blend + ((blend + 32768) >> 16) + 32768) >> 16;
    short8 out = add_sat(convert_short8(convert_int8(blend) - 32768), soft);
    vstore8(select(out, original, original > (short8)28670), 0, result + at);
}

// ---- guided upsample ----

inline float brightness_root(short value) {
    float root = sqrt((float)max(value, (short)0));
    return trunc(min((root < 1 ? rint(root) : root) * 128, 32767.0f));
}

/// Fits, around every second low-resolution pixel, how the look maps brightness: one line for darker and one for brighter pixels.
kernel void fit_look(global const short *guide, global const short *look, global float8 *lines, int width, int height) {
    const float ridge = 1e-4f, weights[4] = {.625f, .875f, .875f, .625f};
    int nx = get_global_id(0), ny = get_global_id(1);
    float s[16], y[16], w[16], low = 1e9f, high = -1e9f;
    for (int i = 0; i < 16; i++) {
        int at = clamp(ny * 2 - 1 + i / 4, 0, height - 1) * width + clamp(nx * 2 - 1 + i % 4, 0, width - 1);
        s[i] = brightness_root(guide[at]);
        y[i] = look[at];
        w[i] = weights[i / 4] * weights[i % 4];
        low = min(low, s[i]);
        high = max(high, s[i]);
    }
    low -= 1;
    high += 1;
    float2 line[2];
    for (int bright = 0; bright < 2; bright++) {
        float n = ridge, su = -ridge * low, suu = ridge * (1 + low * low), sy = 0, suy = 0;
        for (int i = 0; i < 16; i++) {
            float u = s[i] - low, t = u / (high - low), k = w[i] * (bright ? t : 1 - t);
            n += k; su += k * u; suu += k * u * u; sy += k * y[i]; suy += k * u * y[i];
        }
        float slope = (n * suy - su * sy) / (n * suu - su * su);
        line[bright] = (float2)(slope, (sy - slope * su) / n - slope * low);
    }
    lines[ny * get_global_size(0) + nx] = (float8)(low, high, line[0], line[1], 0, 0);
}

/// Applies the look's brightness to the full-size image.
kernel void apply_look(global const short *guide, global const float8 *lines, global short *luma, int guide_width, int width, int height, int nodes_x, int nodes_y) {
    int x = get_global_id(0) * 8, y = get_global_id(1);
    float fy = (y - 3.5f) / 8, wy = fy - floor(fy);
    int row = (int)floor(fy);
    global const float8 *top = lines + clamp(row, 0, nodes_y - 1) * nodes_x, *bottom = lines + clamp(row + 1, 0, nodes_y - 1) * nodes_x;
    int column = x / 8 - 1;
    float8 near[3];
    for (int i = 0; i < 3; i++) { int c = clamp(column + i, 0, nodes_x - 1); near[i] = mix(top[c], bottom[c], wy); }
    short out[8];
    for (int i = 0; i < 8; i++) {
        float fx = (i + 4.5f) / 8;
        float8 line = fx < 1 ? mix(near[0], near[1], fx) : mix(near[1], near[2], fx - 1);
        float g = brightness_root(guide[y * guide_width + x + i]), u = clamp((g - line.s0) / (line.s1 - line.s0), 0.0f, 1.0f);
        out[i] = convert_short_sat_rte(mix(line.s2 * g + line.s3, line.s4 * g + line.s5, u));
    }
    store_with_halo(luma, x, y, width, vload8(0, out));
}

inline short8 blurred(global const short *image, int x, int y, int step, int width, int height) {
    global const short *above = image + ROW(y - step) + x, *here = image + ROW(y) + x, *below = image + ROW(y + step) + x;
    short8 columns[3];
    for (int i = 0; i < 3; i++) { int dx = (i - 1) * step; columns[i] = rhadd(hadd(vload8(0, above + dx), vload8(0, below + dx)), vload8(0, here + dx)); }
    return hadd(rhadd(columns[0], columns[2]), columns[1]);
}

kernel void blur(global const short *image, global short *out, int step, int width, int height) {
    int x = get_global_id(0) * 8, y = get_global_id(1);
    store_with_halo(out, x, y, width, blurred(image, x, y, step, width, height));
}

/// Boosts one detail layer. `curve`: slope (8 bit fraction) and offset below the knee, knee, offset above it.
inline int8 boosted(short8 detail, int4 curve) {
    int8 d = convert_int8(detail), size = convert_int8(abs(detail));
    int8 out = select(size + curve.w, ((size * curve.x) >> 8) + curve.y, size < curve.z);
    return select(out, -out, d < 0);
}

/// Keeps sharpening from going more than `slack` beyond the darkest and brightest pixel of the 5x5 surroundings.
inline int8 limited(int8 sharp, global const short *luma, int x, int y, float slack, int width, int height) {
#if SHARING == 0
    short8 darkest = SHRT_MAX, brightest = SHRT_MIN;
    for (int r = -2; r <= 2; r++) {
        global const short *row = luma + ROW(y + r) + x;
        for (int c = -2; c <= 2; c++) {
            short8 pixels = vload8(0, row + c);
            darkest = min(darkest, pixels);
            brightest = max(brightest, pixels);
        }
    }
#else
    // Columns first, for all pixels within reach, then rows.
    short16 low = SHRT_MAX, high = SHRT_MIN;
    for (int r = -2; r <= 2; r++) {
        short16 pixels = vload16(0, luma + ROW(y + r) + x - 4);
        low = min(low, pixels);
        high = max(high, pixels);
    }
    short8 darkest = min(min(min(low.s23456789, low.s3456789a), min(low.s456789ab, low.s56789abc)), low.s6789abcd);
    short8 brightest = max(max(max(high.s23456789, high.s3456789a), max(high.s456789ab, high.s56789abc)), high.s6789abcd);
#endif
    int8 floor_level = convert_int8(convert_float8(darkest) * (1 - slack)), ceiling = convert_int8(convert_float8(brightest) * (1 + slack));
    return clamp(max(floor_level, min(ceiling, sharp)), 0, 4095);
}

/// Sharpens, adds colour and writes dithered 8-bit RGB.
kernel void sharpen_to_rgb(global const short *luma, global const short *blur1, global const short *blur2, global const short *look, constant uchar *dither, global uchar *rgb, int4 fine, int4 medium, int4 coarse, float slack, int width, int height) {
    int x = get_global_id(0) * 8, y = get_global_id(1);
    short8 a = vload8(0, luma + ROW(y) + x), b = vload8(0, blur1 + ROW(y) + x), c = vload8(0, blur2 + ROW(y) + x), d = blurred(blur2, x, y, 4, width, height);
    int8 sharp = limited(convert_int8(d) + boosted(a - b, fine) + boosted(b - c, medium) + boosted(c - d, coarse), luma, x, y, slack, width, height);
    int look_width = width / 4, look_height = height / 4, plane = look_width * look_height;
    float fy = (y - 1.5f) / 4, wy = fy - floor(fy);
    int row = (int)floor(fy);
    global const short *top = look + clamp(row, 0, look_height - 1) * look_width, *bottom = look + clamp(row + 1, 0, look_height - 1) * look_width;
    float2 chroma[4];
    for (int i = 0; i < 4; i++) {
        int at = clamp(x / 4 - 1 + i, 0, look_width - 1);
        chroma[i] = mix((float2)(top[at + plane], top[at + 2 * plane]), (float2)(bottom[at + plane], bottom[at + 2 * plane]), wy);
    }
    int light[8];
    vstore8(sharp, 0, light);
    global uchar *out = rgb + (y * width + x) * 3;
    for (int i = 0; i < 8; i++) {
        float fx = (i + 2.5f) / 4;
        int left = (int)fx;
        float2 uv = mix(chroma[left], chroma[left + 1], fx - left);
        float3 color = light[i] + (float3)(.7874f * uv.y, -.1321576f * uv.x - .2340621f * uv.y, 1.3092f * uv.x);
        vstore3(convert_uchar3_sat_rtn(color / 16 + (dither[(y & 15) * 16 + ((x + i) & 15)] + .5f) / 256), i, out);
    }
}
