// Finds how far each tile of a frame moved against the base frame, from a small image up to a large one.
// Motion is stored per tile as (x, y, error, unused).

/// Adds up the four colours of every 2x2 group of a packed 10-bit raw photo. Runs once per five bytes, two rows at a time.
kernel void sum_colours(global const uchar *raw, global short *sums, int raw_stride, int width) {
    int x = get_global_id(0), y = get_global_id(1);
    int2 total = 0;
    for (int row = 0; row < 2; row++) {
        global const uchar *bytes = raw + (2 * y + row) * raw_stride + x * 5;
        int low = bytes[4];
        total += (int2)(bytes[0] + bytes[1], bytes[2] + bytes[3]) * 4 + (int2)((low & 3) + (low >> 2 & 3), (low >> 4 & 3) + (low >> 6));
    }
    vstore2(convert_short2(total), x, sums + y * width);
}

/// Blurs lightly, subtracts black (summed over the four colours) and applies the gain.
kernel void grey(global const short *sums, global short *image, float black, float gain, int width, int height) {
    int x = get_global_id(0), y = get_global_id(1);
    int3 columns = (int3)(max(x - 1, 0), x, min(x + 1, width - 1));
    global const short *middle = sums + y * width, *top = sums + max(y - 1, 0) * width, *bottom = sums + min(y + 1, height - 1) * width;
    int3 lines = rhadd(hadd((int3)(top[columns.x], top[columns.y], top[columns.z]), (int3)(bottom[columns.x], bottom[columns.y], bottom[columns.z])), (int3)(middle[columns.x], middle[columns.y], middle[columns.z]));
    image[y * width + x] = convert_short_sat_rte((hadd(rhadd(lines.x, lines.z), lines.y) - black) * gain / 4);
}

/// Halves an image. `margin` columns and rows around the image are part of `image`, `new_margin` of them are added around the result.
kernel void shrink(global const short *image, global short *half_size, int width, int height, int margin, int new_margin) {
    int x = (int)get_global_id(0) - new_margin, y = (int)get_global_id(1) - new_margin, sum = 8, stride = width + 2 * margin;
    for (int row = -1; row <= 1; row++) {
        global const short *line = image + (clamp(2 * y + row, -margin, height - 1 + margin) + margin) * stride + margin;
        int3 columns = clamp(2 * x + (int3)(-1, 0, 1), -margin, width - 1 + margin);
        sum += (line[columns.x] + 2 * line[columns.y] + line[columns.z]) * (2 - abs(row));
    }
    half_size[(y + new_margin) * get_global_size(0) + x + new_margin] = sum >> 4;
}

/// Sum of absolute differences of two tiles that lie inside their images.
inline int difference(global const short *a, global const short *b, int width, int tile) {
    int sum = 0;
    for (int y = 0; y < tile; y++, a += width, b += width)
        for (int x = 0; x < tile; x += 8) {
            uint8 line = convert_uint8(abs_diff(vload8(0, a + x), vload8(0, b + x)));
            uint4 pairs = line.lo + line.hi;
            sum += pairs.x + pairs.y + pairs.z + pairs.w;
        }
    return sum;
}

/// Eight pixels of a line; outside the image the edge pixels repeat.
inline int8 line_at(global const short *image, int x, int y, int width, int height) {
    global const short *row = image + clamp(y, 0, height - 1) * width;
    if (x >= 0 && x + 8 <= width) return convert_int8(vload8(0, row + x));
    int8 columns = clamp(x + (int8)(0, 1, 2, 3, 4, 5, 6, 7), 0, width - 1);
    return (int8)(row[columns.s0], row[columns.s1], row[columns.s2], row[columns.s3], row[columns.s4], row[columns.s5], row[columns.s6], row[columns.s7]);
}

/// The same for a tile of `frame` that may reach over the edge.
inline int difference_over_edge(global const short *base, global const short *frame, int2 at, int width, int height, int tile) {
    int sum = 0;
    for (int y = 0; y < tile; y++)
        for (int x = 0; x < tile; x += 8) {
            uint8 line = abs(convert_int8(vload8(0, base + y * width + x)) - line_at(frame, at.x + x, at.y + y, width, height));
            uint4 pairs = line.lo + line.hi;
            sum += pairs.x + pairs.y + pairs.z + pairs.w;
        }
    return sum;
}

/// Starts a finer level: takes the best of the coarse tile's motion, its nearest neighbours' and an optional suggestion from outside.
/// `ratio` is the number of fine tiles per coarse tile, `scale` the size ratio of the two images.
kernel void pick_motion(global const short *base, global const short *frame, global const float4 *coarse, global const float4 *suggested, global float4 *motion, int2 coarse_tiles, int ratio, float scale, int has_suggestion, int width, int height, int tile) {
    int2 id = (int2)(get_global_id(0), get_global_id(1)), limit = (int2)(width, height) - tile - 1, start = min(id * tile, limit), own = id / ratio;
    int2 near = clamp(own + select((int2)(1), (int2)(-1), id % ratio < ratio / 2), (int2)(0), coarse_tiles - 1);
    own = min(own, coarse_tiles - 1);
    int index = id.y * get_global_size(0) + id.x;
    float2 options[4] = { coarse[own.y * coarse_tiles.x + own.x].xy * scale, coarse[own.y * coarse_tiles.x + near.x].xy * scale, coarse[near.y * coarse_tiles.x + own.x].xy * scale, has_suggestion ? suggested[index].xy : (float2)(0) };
    float2 best = 0;
    int least = INT_MAX;
    for (int i = 0; i < 3 + has_suggestion; i++) {
        int2 at = clamp(start + convert_int2_rte(options[i]), (int2)(0), limit);
        int error = difference(base + start.y * width + start.x, frame + at.y * width + at.x, width, tile);
        if (error < least) { least = error; best = options[i]; }
    }
    motion[index] = (float4)(best, (float)least / (tile * tile), 0);
}

/// Where between the pixels the lowest error lies, from a parabola through three neighbours.
inline float between_pixels(int before, int least, int after) {
    int bend = before + after - 2 * least;
    return bend > 0 ? (before - after) / (2.0f * bend) : 0.0f;
}

/// Tries every whole-pixel offset up to `radius` around the current motion. A work group handles one tile, each of its items one offset.
kernel void search(global const short *base, global const short *frame, global const float4 *start, global float4 *motion, int radius, int width, int height, int tile, local int *errors) {
    int2 id = (int2)(get_group_id(0), get_group_id(1)), candidate = (int2)(get_local_id(0), get_local_id(1)), at = id * tile;
    int index = id.y * get_num_groups(0) + id.x, side = 2 * radius + 1;
    int2 middle = convert_int2_rte(start[index].xy), to = at + middle - radius + candidate;
    global const short *tile_pixels = base + at.y * width + at.x;
    bool inside = to.x >= 0 && to.y >= 0 && to.x + tile <= width && to.y + tile <= height;
    errors[candidate.y * side + candidate.x] = inside ? difference(tile_pixels, frame + to.y * width + to.x, width, tile) : difference_over_edge(tile_pixels, frame, to, width, height, tile);
    barrier(CLK_LOCAL_MEM_FENCE);
    if (candidate.x != 0 || candidate.y != 0) return;
    int here = 0;
    for (int i = 1; i < side * side; i++) if (errors[i] < errors[here]) here = i;
    int2 best = (int2)(here % side, here / side);
    int least = errors[here];
    float2 offset = convert_float2(best + middle - radius);
    if (best.x > 0 && best.x < 2 * radius) offset.x += between_pixels(errors[here - 1], least, errors[here + 1]);
    if (best.y > 0 && best.y < 2 * radius) offset.y += between_pixels(errors[here - side], least, errors[here + side]);
    motion[index] = (float4)(offset, (float)least / (tile * tile), 0);
}

inline float total(int8 a, int8 b) { float8 v = convert_float8(a) * convert_float8(b); float4 pairs = v.lo + v.hi; return pairs.x + pairs.y + pairs.z + pairs.w; }

/// Sharpens the motion to fractions of a pixel with `rounds` of Lucas-Kanade, moving at most one pixel per round.
kernel void refine(global const short *base, global const short *frame, global const float4 *start, global float4 *motion, int rounds, int width, int height, int tile) {
    int2 id = (int2)(get_global_id(0), get_global_id(1)), at = id * tile;
    int index = id.y * get_global_size(0) + id.x;
    float2 offset = start[index].xy, base_slopes = 0;
    float area = tile * tile, xx = 0, xy = 0, yy = 0;
#define EACH_LINE for (int y = at.y; y < at.y + tile; y++) for (int x = at.x; x < at.x + tile; x += 8)
#define SLOPE_X (line_at(base, x + 1, y, width, height) - line_at(base, x - 1, y, width, height))
#define SLOPE_Y (line_at(base, x, y + 1, width, height) - line_at(base, x, y - 1, width, height))
    EACH_LINE {
        int8 pixels = line_at(base, x, y, width, height), slope_x = SLOPE_X, slope_y = SLOPE_Y;
        xx += total(slope_x, slope_x); xy += total(slope_x, slope_y); yy += total(slope_y, slope_y);
        base_slopes += (float2)(total(slope_x, pixels), total(slope_y, pixels));
    }
    xx /= 4 * area; xy /= 4 * area; yy /= 4 * area;
    float determinant = 1 + xx * yy - xy * xy;
    for (int round = 0; round < rounds; round++) {
        float2 whole = floor(offset), part = offset - whole, rest = 1 - part;
        int4 weights = min(convert_int4((float4)(rest.x * rest.y, part.x * rest.y, rest.x * part.y, part.x * part.y) * 32768), 32767);
        int2 by = convert_int2(whole);
        float2 frame_slopes = 0;
        EACH_LINE {
            int8 pixels = line_at(frame, x + by.x, y + by.y, width, height) * weights.x + line_at(frame, x + by.x + 1, y + by.y, width, height) * weights.y
                        + line_at(frame, x + by.x, y + by.y + 1, width, height) * weights.z + line_at(frame, x + by.x + 1, y + by.y + 1, width, height) * weights.w;
            pixels = (pixels + (1 << 14)) >> 15;
            frame_slopes += (float2)(total(SLOPE_X, pixels), total(SLOPE_Y, pixels));
        }
        float2 error = (base_slopes - frame_slopes) / (2 * area);
        offset += clamp((float2)(yy * error.x - xy * error.y, xx * error.y - xy * error.x) / determinant, -1.0f, 1.0f);
    }
    motion[index] = (float4)(offset, start[index].z, 0);
}
