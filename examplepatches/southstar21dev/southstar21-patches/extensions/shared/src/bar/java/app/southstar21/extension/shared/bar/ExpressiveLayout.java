package app.southstar21.extension.shared.bar;

/**
 * Where everything in a Material 3 Expressive bar is, for one frame: worked out from how far along
 * the tabs the selection is, how folded the bar is and what's pressed. Plain numbers in px, in the
 * coordinates of {@code center}, with the tabs from left to right.
 */
final class ExpressiveLayout {
    /** The bars, as {@link BarStyle#expressive} holds them: not Expressive, or one of the five. */
    static final int NONE = 0, TOOLBAR = 1, GROUP = 2, NAMED = 3, DOCKED = 4, GLOW = 5;

    /** The toolbar's shape, in a slot of 64dp. */
    static final float SHAPE_DP = 54;
    static final float SLOT_DP = 64, TOOLBAR_END_DP = 12;
    static final float TILE_DP = 58, OPEN_TILE_DP = 104, FOLDED_TILE_DP = 84, TILE_GAP_DP = 4, TILE_PRESS_DP = 16;
    static final float NAMED_PAD_DP = 8, NAMED_TAB_DP = 50, NAMED_TAB_MIN_DP = 40, NAMED_OPEN_DP = 67;
    /** The icon's center from the open tab's start, and how far past that center its name starts. */
    static final float NAMED_ICON_DP = 29.5f, NAMED_TEXT_DP = 20.5f;

    /** The glow bar: its slots and ends, the shape it folds or splits to, and its round buttons. */
    static final float GLOW_SLOT_DP = 62, GLOW_END_DP = 10, GLOW_SHAPE_DP = 100, BUTTON_DP = 48, BUTTON_GAP_DP = 7;

    int kind, count;
    float density;
    /** How far apart the tabs are, 1 as designed (set before {@link #set}). */
    float spread = 1f;
    /** How wide it may be while folded, in px, or 0 for its own size (set before {@link #set}). */
    float foldedMost;
    /** The bar's own ends. */
    float left, right;
    /** Per tab: its slot or tile, its icon's center, how much of it shows and how selected it is. */
    float[] tabLeft = new float[0], tabRight = new float[0], icon = new float[0], alpha = new float[0],
            on = new float[0];
    /** As {@link #on}, but past 0 and 1 while its spring is: how far the tab has opened. */
    private float[] open = new float[0];
    /** The toolbar's shape: its center, and which tabs it is between. */
    float mark, position;
    float fold, press;
    /** The glow bar: how far it is split into round buttons (set before {@link #set}), and its pill. */
    float split, bodyLeft, bodyRight;

    static int heightDp(int kind) {
        return kind == GROUP ? 60 : 64;
    }

    /** The space between the bar's ends and its first and last tabs. */
    static float tabInsetDp(int kind) {
        return kind == TOOLBAR ? TOOLBAR_END_DP : kind == DOCKED ? 6 : 0;
    }

    /** The widest name a named bar of {@code count} tabs has room for. */
    static float nameRoom(int count, float available, float density) {
        return Math.max(0f, available - density * (2 * NAMED_PAD_DP + NAMED_OPEN_DP
                + (count - 1) * NAMED_TAB_MIN_DP));
    }

    /** A closed tab's width in a named bar whose longest name is {@code name} wide. */
    static float namedTab(int count, float available, float name, float spread, float density) {
        float wanted = Math.max(NAMED_TAB_MIN_DP, NAMED_TAB_DP * spread) * density;
        if (count <= 1) return wanted;
        float room = (available - density * (2 * NAMED_PAD_DP + NAMED_OPEN_DP) - name) / (count - 1);
        return Math.max(NAMED_TAB_MIN_DP * density, Math.min(wanted, room));
    }

    /**
     * How wide the bar is at rest, which the tabs themselves are spread over. The named bar
     * changes with its open tab's name: this is its widest.
     */
    static float restWidth(int kind, int count, float available, float longestName, float spread, float density) {
        int others = Math.max(0, count - 1);
        switch (kind) {
            case TOOLBAR:
                return Math.min(available, (SLOT_DP * spread * count + 2 * TOOLBAR_END_DP) * density);
            case GROUP:
                return Math.min(available, ((OPEN_TILE_DP + TILE_DP * others) * spread + TILE_GAP_DP * others) * density);
            case NAMED:
                return Math.min(available, (2 * NAMED_PAD_DP + NAMED_OPEN_DP) * density + longestName
                        + others * namedTab(count, available, longestName, spread, density));
            case GLOW:
                return Math.min(available, (GLOW_SLOT_DP * spread * count + 2 * GLOW_END_DP) * density);
            default:
                return available;
        }
    }

    /**
     * @param position    the selection: 0 on the first tab from the left, 1 on the second, and
     *                    anywhere between
     * @param opened      how far each tab has opened, by its own spring, or null to go by {@code position}:
     *                    only the toolbar has one shape that travels past the tabs on its way
     * @param selected    how much of a selection there is: 0 with no tab selected
     * @param fold        1 while scrolled down: only the selected tab is left
     * @param press       1 while the tab {@code pressed} (or -1) is held
     * @param names       the width of each tab's name, for the named bar
     * @param longestName the longest of all the tabs' names
     * @param rtl         names go to the left of their icons
     */
    void set(int kind, int count, float position, float[] opened, float selected, float fold, float press, int pressed,
             float center, float available, float[] names, float longestName, boolean rtl, float density) {
        this.kind = kind;
        this.count = count;
        this.density = density;
        this.fold = fold;
        this.press = press;
        if (on.length < count) {
            tabLeft = new float[count];
            tabRight = new float[count];
            icon = new float[count];
            alpha = new float[count];
            on = new float[count];
            open = new float[count];
        }
        // A spring past the last tab still has that tab selected.
        float at = Math.max(0f, Math.min(count - 1, position));
        this.position = position;
        for (int i = 0; i < count; i++) {
            open[i] = (opened != null ? opened[i] : Math.max(0f, 1f - Math.abs(at - i))) * selected;
            on[i] = Math.max(0f, Math.min(1f, open[i]));
            // The rest are gone halfway through, before the bar closes over them.
            alpha[i] = lerp(1f, on[i], Math.min(1f, fold * 2f));
        }
        switch (kind) {
            case TOOLBAR:
                toolbar(center, available);
                break;
            case GROUP:
                group(center, available, pressed);
                break;
            case NAMED:
                named(center, available, names, longestName, rtl);
                break;
            case GLOW:
                glow(center, available);
                break;
            default:
                docked(center, available);
        }
    }

    /** {@code dp} px wide, or as wide as the folded bar may be. */
    private float folded(float dp) {
        return foldedMost > 0f ? Math.min(dp * density, foldedMost) : dp * density;
    }

    private void toolbar(float center, float available) {
        float ends = 2 * TOOLBAR_END_DP * density;
        float slot = Math.min(SLOT_DP * spread * density, (available - ends) / count);
        float width = lerp(slot * count + ends, folded(SLOT_DP), fold);
        left = center - width / 2f;
        right = center + width / 2f;
        float open = slot * (1f - fold);
        for (int i = 0; i < count; i++) {
            icon[i] = center + (i - (count - 1) / 2f) * open;
            tabLeft[i] = icon[i] - slot / 2f;
            tabRight[i] = icon[i] + slot / 2f;
        }
        mark = center + (position - (count - 1) / 2f) * open;
    }

    private void group(float center, float available, int pressed) {
        float wanted = ((OPEN_TILE_DP + TILE_DP * (count - 1)) * spread + TILE_GAP_DP * (count - 1)) * density;
        float unit = density * Math.min(1f, available / wanted);
        float gap = TILE_GAP_DP * unit * (1f - fold);
        boolean squeeze = pressed >= 0 && pressed < count && count > 1;
        int neighbours = squeeze ? (pressed > 0 ? 1 : 0) + (pressed < count - 1 ? 1 : 0) : 0;
        float total = gap * (count - 1);
        for (int i = 0; i < count; i++) {
            float w = lerp(TILE_DP, OPEN_TILE_DP, open[i]) * spread;
            // A held tile pushes into the ones beside it; the bar stays as wide as it was.
            if (squeeze && i == pressed) w += TILE_PRESS_DP * press;
            else if (squeeze && Math.abs(i - pressed) == 1) w -= TILE_PRESS_DP * press / neighbours;
            w = lerp(w * unit, folded(FOLDED_TILE_DP * unit / density) * on[i], fold);
            tabRight[i] = w;
            total += w;
        }
        float x = left = center - total / 2f;
        for (int i = 0; i < count; i++) {
            tabLeft[i] = x;
            tabRight[i] += x;
            icon[i] = (tabLeft[i] + tabRight[i]) / 2f;
            x = tabRight[i] + gap;
        }
        right = center + total / 2f;
    }

    private void named(float center, float available, float[] names, float longestName, boolean rtl) {
        float closed = namedTab(count, available, longestName, spread, density);
        float total = 2 * NAMED_PAD_DP * density;
        for (int i = 0; i < count; i++) {
            float opened = names[i] + NAMED_OPEN_DP * density;
            // No room for a name while folded: down to its icon.
            if (foldedMost > 0f) opened = lerp(opened, Math.min(opened, foldedMost - 2 * NAMED_PAD_DP * density), fold);
            float w = lerp(closed * (1f - fold), opened, open[i]);
            tabRight[i] = w;
            total += w;
        }
        left = center - total / 2f;
        right = center + total / 2f;
        float x = left + NAMED_PAD_DP * density;
        for (int i = 0; i < count; i++) {
            float w = tabRight[i];
            tabLeft[i] = x;
            x += w;
            tabRight[i] = x;
            float in = lerp(w / 2f, NAMED_ICON_DP * density, foldedMost > 0f ? on[i] * (1f - fold) : on[i]);
            icon[i] = rtl ? tabRight[i] - in : tabLeft[i] + in;
        }
    }

    private void glow(float center, float available) {
        float ends = 2 * GLOW_END_DP * density;
        float slot = Math.min(GLOW_SLOT_DP * spread * density, (available - ends) / count);
        float whole = slot * count + ends;
        // Split: the open tab on the wide shape, the others on round buttons beside it.
        float row = (GLOW_SHAPE_DP + (BUTTON_DP + BUTTON_GAP_DP) * (count - 1)) * density;
        float unit = density * Math.min(1f, available / Math.max(1f, row));
        float gap = BUTTON_GAP_DP * unit, total = gap * (count - 1);
        for (int i = 0; i < count; i++) {
            tabRight[i] = lerp(BUTTON_DP, GLOW_SHAPE_DP, open[i]) * unit;
            total += tabRight[i];
        }
        float x = center - total / 2f, at = 0f, sum = 0f;
        for (int i = 0; i < count; i++) {
            float w = tabRight[i], apart = x + w / 2f, together = center + (i - (count - 1) / 2f) * slot;
            x += w + gap;
            icon[i] = lerp(lerp(together, apart, split), center, fold);
            float half = lerp(slot, w, split) / 2f;
            tabLeft[i] = icon[i] - half;
            tabRight[i] = icon[i] + half;
            at += icon[i] * on[i];
            sum += on[i];
        }
        float shape = GLOW_SHAPE_DP * density;
        float middle = sum > 0.01f ? at / sum : center;
        float wide = lerp(whole, shape, Math.min(1f, split));
        float mid = lerp(center, middle, Math.min(1f, split));
        shape = folded(GLOW_SHAPE_DP);
        wide = lerp(wide, shape, fold);
        mid = lerp(mid, center, fold);
        bodyLeft = mid - wide / 2f;
        bodyRight = mid + wide / 2f;
        // What can be touched: the round buttons too.
        float reach = lerp(Math.max(whole, lerp(whole, total, split)), shape, fold) / 2f;
        left = center - reach;
        right = center + reach;
    }

    /** As {@link #on}, but past 0 and 1 while its spring is. */
    float opened(int i) {
        return open[i];
    }

    /** How big tab {@code i}'s round button is, 0 to 1 and a little past: those at the ends come first. */
    float button(int i) {
        float middle = (bodyLeft + bodyRight) / 2f, most = 1f;
        for (int k = 0; k < count; k++) most = Math.max(most, Math.abs(icon[k] - middle));
        float wait = 0.4f * (1f - Math.abs(icon[i] - middle) / most);
        float t = Math.max(0f, Math.min(1f, (split - wait) / (1f - wait))) - 1f;
        return 1f + 2.4f * t * t * t + 1.4f * t * t;
    }

    private void docked(float center, float available) {
        left = center - available / 2f;
        right = center + available / 2f;
        float ends = tabInsetDp(DOCKED) * density;
        float slot = (available - 2 * ends) / count;
        for (int i = 0; i < count; i++) {
            tabLeft[i] = left + ends + slot * i;
            tabRight[i] = tabLeft[i] + slot;
            icon[i] = tabLeft[i] + slot / 2f;
            alpha[i] = 1f;
        }
    }

    /** The tab at {@code x}: the one it's in, or else the nearest that shows. -1 with no tabs. */
    int tabAt(float x) {
        int best = -1;
        float nearest = Float.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            if (alpha[i] < 0.5f) continue;
            float away = Math.max(0f, Math.max(tabLeft[i] - x, x - tabRight[i]));
            if (away < nearest) {
                nearest = away;
                best = i;
            }
        }
        return best;
    }

    static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
