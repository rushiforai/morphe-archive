package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.text.Normalizer;

/** Device inspector hosted inside the signed-in Tuya Smart app. */
public final class DeviceInfoActivity extends Activity {
    private static final int SAVE_JSON = 8001;
    private JSONObject snapshot;
    private JSONArray devices;
    private LinearLayout list;
    private TextView status;
    private EditText search;
    private View pageRoot;
    private boolean keyboardVisible;
    private ViewTreeObserver.OnGlobalLayoutListener legacyKeyboardListener;
    private View clearSearch;
    private TextView emptyView;
    private String lastSearch = "";
    private boolean appDark;
    private JSONObject themeColors;
    private JSONObject exportPayload;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final List<RoomSection> sections = new ArrayList<>();
    private final Map<String, Boolean> openDetails = new LinkedHashMap<>();
    private final Map<String, List<DeviceRow>> rowCopies = new LinkedHashMap<>();
    private final Runnable filter = this::applyFilter;
    private int generation;

    private static final class RoomSection {
        String homeId, roomId, title;
        final List<JSONObject> members = new ArrayList<>();
        final List<DeviceRow> roots = new ArrayList<>();
        TextView heading;
    }

    private static final class DeviceRow {
        JSONObject item;
        String foldedName;
        View view;
        BranchLine line;
        LinearLayout detailsPanel;
        TextView preview;
        LinearLayout childrenView;
        TextView toggle;
        final List<DeviceRow> children = new ArrayList<>();
        final List<DeviceRow> foreign = new ArrayList<>();
        int totalChildren;
        boolean expanded;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        appDark = readAppDark();
        themeColors = loadThemeColors();
        LinearLayout page = new LinearLayout(this);
        pageRoot = page;
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(background());
        page.setFitsSystemWindows(true);
        page.addView(toolbar());
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(8), dp(16), dp(16));
        page.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView refresh = label(tr("Refresh", "Làm mới"), 13, true);
        refresh.setGravity(Gravity.CENTER);
        refresh.setPadding(dp(16), dp(5), dp(16), dp(5));
        GradientDrawable refreshShape = new GradientDrawable();
        refreshShape.setColor(cardColor());
        refreshShape.setCornerRadius(dp(22));
        refreshShape.setStroke(dp(1), dividerColor());
        refresh.setBackground(refreshShape);
        refresh.setOnClickListener(v -> refresh());
        statusRow.addView(refresh, new LinearLayout.LayoutParams(-2, dp(34)));
        status = label(tr("Loading devices…", "Đang tải thiết bị…"), 13, false);
        status.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        status.setPadding(dp(8), dp(8), dp(4), dp(8));
        statusRow.addView(status, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.bottomMargin = dp(14);
        body.addView(statusRow, statusParams);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout searchBox = new FrameLayout(this);
        search = new EditText(this);
        search.setSingleLine(true);
        search.setCursorVisible(false);
        search.setImeOptions(EditorInfo.IME_ACTION_DONE);
        search.setOnFocusChangeListener((view, focused) -> search.setCursorVisible(focused));
        search.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            dismissSearchKeyboard();
            return true;
        });
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        search.setTextColor(foreground());
        search.setHintTextColor(dark() ? 0xffa0a0a0 : 0xff777777);
        search.setHint(tr("Search devices by name", "Tìm thiết bị theo tên"));
        search.setPadding(dp(44), 0, dp(12), 0);
        search.setBackgroundColor(Color.TRANSPARENT);
        GradientDrawable searchShape = new GradientDrawable();
        searchShape.setColor(cardColor());
        searchShape.setCornerRadius(dp(14));
        searchShape.setStroke(dp(1), dividerColor());
        searchBox.setBackground(searchShape);
        searchBox.addView(search, new FrameLayout.LayoutParams(-1, -1));
        ImageView magnifier = new ImageView(this);
        magnifier.setImageResource(android.R.drawable.ic_menu_search);
        magnifier.setImageTintList(ColorStateList.valueOf(secondary()));
        FrameLayout.LayoutParams glassParams = new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.START | Gravity.CENTER_VERTICAL);
        glassParams.leftMargin = dp(15);
        searchBox.addView(magnifier, glassParams);
        ImageView clear = new ImageView(this);
        int clearIcon = id("icon_clear", "drawable");
        clear.setImageResource(clearIcon == 0 ? android.R.drawable.ic_menu_close_clear_cancel : clearIcon);
        clear.setImageTintList(ColorStateList.valueOf(foreground()));
        clear.setPadding(dp(7), dp(7), dp(7), dp(7));
        GradientDrawable clearShape = new GradientDrawable();
        clearShape.setColor(dark() ? 0xff555555 : 0xffdedede);
        clearShape.setShape(GradientDrawable.OVAL);
        clear.setBackground(clearShape);
        FrameLayout clearArea = new FrameLayout(this);
        clearArea.setContentDescription(tr("Clear search", "Xóa nội dung tìm kiếm"));
        clearArea.setOnClickListener(v -> search.setText(""));
        clearSearch = clearArea;
        clearArea.addView(clear, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearSearch.setEnabled(s.length() != 0);
                clearSearch.setAlpha(s.length() == 0 ? 0.45f : 1f);
                ui.removeCallbacks(filter);
                ui.postDelayed(filter, 120);
            }
            @Override public void afterTextChanged(Editable e) { }
        });
        clearSearch.setEnabled(false);
        clearSearch.setAlpha(0.45f);
        searchRow.addView(searchBox, new LinearLayout.LayoutParams(0, dp(48), 1));
        searchRow.addView(clearArea, new LinearLayout.LayoutParams(dp(44), dp(48)));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, -2);
        searchParams.bottomMargin = dp(8);
        body.addView(searchRow, searchParams);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        body.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        page.setFocusableInTouchMode(true);
        setContentView(page);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        observeKeyboard(page);
        getWindow().setStatusBarColor(background());
        getWindow().setNavigationBarColor(background());
        int flags = dark() ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        getWindow().getDecorView().setSystemUiVisibility(flags);
        page.requestFocus();
        refresh();
    }

    private void observeKeyboard(View page) {
        if (Build.VERSION.SDK_INT >= 30) {
            page.setOnApplyWindowInsetsListener((view, insets) -> {
                boolean visible = insets.isVisible(WindowInsets.Type.ime());
                if (keyboardVisible && !visible) clearSearchFocus();
                keyboardVisible = visible;
                return view.onApplyWindowInsets(insets);
            });
            page.requestApplyInsets();
        } else {
            legacyKeyboardListener = () -> {
                Rect visibleFrame = new Rect();
                page.getWindowVisibleDisplayFrame(visibleFrame);
                boolean visible = page.getRootView().getHeight() - visibleFrame.bottom > dp(150);
                if (keyboardVisible && !visible) clearSearchFocus();
                keyboardVisible = visible;
            };
            page.getViewTreeObserver().addOnGlobalLayoutListener(legacyKeyboardListener);
        }
    }

    private void clearSearchFocus() {
        if (search == null || !search.hasFocus()) return;
        search.clearFocus();
        search.setCursorVisible(false);
        if (pageRoot != null) pageRoot.requestFocus();
    }

    private void dismissSearchKeyboard() {
        if (search == null) return;
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(search.getWindowToken(), 0);
        keyboardVisible = false;
        clearSearchFocus();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && search != null && search.hasFocus()) {
            int[] position = new int[2];
            search.getLocationOnScreen(position);
            if (event.getRawX() < position[0] || event.getRawX() >= position[0] + search.getWidth()
                || event.getRawY() < position[1] || event.getRawY() >= position[1] + search.getHeight())
                dismissSearchKeyboard();
        }
        return super.dispatchTouchEvent(event);
    }

    @Override protected void onResume() {
        super.onResume();
        if (appDark != readAppDark())
            recreate();
    }

    private View toolbar() {
        int layout = id("uispecs_toolbar_top_view", "layout");
        if (layout == 0) {
            TextView fallback = label(tr("‹     Device Inspector", "‹     Thông tin thiết bị"), 21, true);
            fallback.setPadding(dp(16), dp(14), dp(16), dp(14));
            fallback.setOnClickListener(v -> finish());
            return withMenu(fallback);
        }
        View bar = getLayoutInflater().inflate(layout, null, false);
        TextView title = bar.findViewById(id("toolbar_title", "id"));
        if (title == null) title = bar.findViewById(id("toolbar_left_title", "id"));
        if (title != null) { title.setText(tr("Device Inspector", "Thông tin thiết bị")); title.setTextColor(foreground()); title.setVisibility(View.VISIBLE); }
        View back = bar.findViewById(id("iv_menu_left_1", "id"));
        if (back != null) {
            back.setVisibility(View.VISIBLE);
            back.setOnClickListener(v -> finish());
            if (back instanceof ImageView && title != null)
                ((ImageView) back).setImageTintList(ColorStateList.valueOf(title.getCurrentTextColor()));
        }
        bar.setBackgroundColor(background());
        return withMenu(bar);
    }

    private View withMenu(View bar) {
        FrameLayout wrapper = new FrameLayout(this);
        wrapper.setMinimumHeight(dp(52));
        wrapper.addView(bar, new FrameLayout.LayoutParams(-1, -2));
        TextView more = label("⋮", 27, false);
        more.setGravity(Gravity.CENTER);
        more.setPadding(0, 0, 0, 0);
        more.setContentDescription(tr("Device Inspector options", "Tùy chọn thông tin thiết bị"));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(48), dp(48),
            Gravity.END | Gravity.CENTER_VERTICAL);
        params.rightMargin = dp(8);
        wrapper.addView(more, params);
        more.setOnClickListener(v -> showActions(more));
        return wrapper;
    }

    private void showActions(View anchor) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(6), dp(6), dp(6), dp(6));
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(surfaceColor());
        panel.setCornerRadius(dp(18));
        panel.setStroke(dp(1), dividerColor());
        content.setBackground(panel);
        int width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(280));
        PopupWindow popup = new PopupWindow(content, width, -2, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));
        content.addView(actionRow(tr("Copy all details", "Sao chép tất cả thông tin"),
            id("abc_ic_menu_copy_mtrl_am_alpha", "drawable"), () -> {
            if (snapshot != null) copy(snapshot.toString());
            else Toast.makeText(this, tr("No data", "Chưa có dữ liệu"), Toast.LENGTH_SHORT).show();
        }, popup));
        View divider = new View(this);
        divider.setBackgroundColor(dividerColor());
        LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, dp(1));
        line.leftMargin = line.rightMargin = dp(12);
        content.addView(divider, line);
        content.addView(actionRow(tr("Export details", "Xuất thông tin"), android.R.drawable.ic_menu_save,
            this::chooseExport, popup));
        popup.showAsDropDown(anchor, 0, -dp(4), Gravity.END);
    }

    private View actionRow(String title, int icon, Runnable action, PopupWindow popup) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(12), 0);
        ImageView picture = new ImageView(this);
        picture.setImageResource(icon == 0 ? android.R.drawable.ic_menu_edit : icon);
        picture.setImageTintList(ColorStateList.valueOf(secondary()));
        row.addView(picture, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView text = label(title, 14, false);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
        nameParams.leftMargin = dp(12);
        row.addView(text, nameParams);
        row.setOnClickListener(v -> { popup.dismiss(); action.run(); });
        row.setContentDescription(title);
        row.setMinimumHeight(dp(52));
        return row;
    }

    private void refresh() {
        int request = ++generation;
        ui.removeCallbacks(filter);
        snapshot = null;
        devices = null;
        sections.clear();
        emptyView = null;
        list.removeAllViews();
        status.setText(tr("Loading devices…", "Đang tải thiết bị…"));
        new DeviceRepository(this, (result, error) -> {
            if (isFinishing() || isDestroyed() || request != generation) return;
            if (error != null) { status.setText(error); return; }
            snapshot = result;
            devices = result.optJSONArray("devices");
            int count = devices == null ? 0 : devices.length();
            JSONArray homes = result.optJSONArray("homes");
            int rooms = 0;
            if (homes != null) for (int i = 0; i < homes.length(); i++) {
                JSONObject home = homes.optJSONObject(i);
                JSONArray inHome = home == null ? null : home.optJSONArray("rooms");
                if (inHome != null) rooms += inHome.length();
            }
            status.setText(count + tr(" devices · ", " thiết bị · ") + rooms + tr(" rooms · ", " phòng · ") +
                (homes == null ? 0 : homes.length()) + tr(" homes", " nhà")
                + (result.has("warning") ? "\n" + result.optString("warning") : ""));
            buildList();
        }).load();
    }

    @Override protected void onDestroy() {
        generation++;
        ui.removeCallbacks(filter);
        if (legacyKeyboardListener != null && pageRoot != null) {
            ViewTreeObserver observer = pageRoot.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(legacyKeyboardListener);
        }
        super.onDestroy();
    }

    private static String normalized(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replace('đ', 'd');
    }

    private static String parentId(JSONObject item) {
        String id = item.optString("parentDevId", "");
        if (id.isEmpty() || "null".equals(id)) {
            id = item.optString("gatewayId", "");
        }
        return "null".equals(id) ? "" : id;
    }

    private void buildList() {
        sections.clear();
        rowCopies.clear();
        foreignRoom.clear();
        lastSearch = "";
        list.removeAllViews();
        Map<String, RoomSection> groups = new LinkedHashMap<>();
        Map<String, JSONObject> all = new LinkedHashMap<>();
        JSONArray homes = snapshot.optJSONArray("homes");
        if (homes != null) for (int i = 0; i < homes.length(); i++) {
            JSONObject home = homes.optJSONObject(i);
            if (home == null) continue;
            String homeId = home.optString("id");
            JSONArray rooms = home.optJSONArray("rooms");
            if (rooms == null) continue;
            for (int j = 0; j < rooms.length(); j++) {
                JSONObject room = rooms.optJSONObject(j);
                if (room != null) section(groups, homeId, room.optString("id"),
                    home.optString("name") + " · " + room.optString("name"));
            }
        }
        if (devices != null) for (int i = 0; i < devices.length(); i++) {
            JSONObject item = devices.optJSONObject(i);
            if (item == null) continue;
            all.put(item.optString("devId"), item);
            JSONArray memberships = item.optJSONArray("homes");
            if (memberships == null || memberships.length() == 0) {
                section(groups, "", "", tr("Unassigned", "Chưa phân phòng")).members.add(item);
                continue;
            }
            for (int j = 0; j < memberships.length(); j++) {
                JSONObject membership = memberships.optJSONObject(j);
                if (membership == null) continue;
                String roomId = membership.optString("roomId", "");
                if ("null".equals(roomId)) roomId = "";
                String title = membership.optString("name", tr("Home", "Nhà")) + " · " +
                    (roomId.isEmpty() ? tr("Unassigned", "Chưa phân phòng") : membership.optString("roomName", tr("Room", "Phòng")));
                section(groups, membership.optString("id"), roomId, title).members.add(item);
            }
        }
        Map<String, List<JSONObject>> connected = new LinkedHashMap<>();
        for (JSONObject item : all.values()) {
            String parent = parentId(item);
            if (!parent.isEmpty() && !parent.equals(item.optString("devId")) && all.containsKey(parent))
                connected.computeIfAbsent(parent, ignored -> new ArrayList<>()).add(item);
        }
        for (RoomSection group : groups.values()) {
            if (group.members.isEmpty()) continue;
            sections.add(group);
            group.heading = label(group.title, 16, true);
            group.heading.setPadding(dp(4), dp(20), dp(4), dp(4));
            list.addView(group.heading);
            Map<String, DeviceRow> rows = new LinkedHashMap<>();
            for (JSONObject item : group.members) {
                DeviceRow row = new DeviceRow();
                row.item = item;
                row.foldedName = normalized(item.optString("name", ""));
                rows.put(item.optString("devId"), row);
            }
            for (DeviceRow row : rows.values()) {
                String id = row.item.optString("devId");
                DeviceRow parent = rows.get(parentId(row.item));
                if (parent != null && parent != row && !id.equals(parentId(parent.item))
                    && !rows.containsKey(parentId(parent.item)))
                    parent.children.add(row);
                else group.roots.add(row);
            }
            for (DeviceRow root : group.roots) {
                String id = root.item.optString("devId");
                List<JSONObject> allConnected = connected.get(id);
                root.totalChildren = allConnected == null ? 0 : allConnected.size();
                if (allConnected != null) for (JSONObject item : allConnected) {
                    if (rows.containsKey(item.optString("devId"))) continue;
                    String room = roomNameInHome(item, group.homeId);
                    if (room == null) continue;
                    DeviceRow foreign = new DeviceRow();
                    foreign.item = item;
                    foreign.foldedName = normalized(item.optString("name", ""));
                    foreignRoom.put(foreign, room);
                    root.foreign.add(foreign);
                }
                String parent = parentId(root.item);
                JSONObject outside = all.get(parent);
                root.view = display(root, outside == null ? null : outside.optString("name", ""), false, null);
                list.addView(root.view);
                if (!root.children.isEmpty() || !root.foreign.isEmpty()) {
                    root.childrenView = new LinearLayout(this);
                    root.childrenView.setOrientation(LinearLayout.VERTICAL);
                    root.childrenView.setVisibility(View.GONE);
                    list.addView(root.childrenView);
                    root.toggle = label("", 13, true);
                    root.toggle.setPadding(0, dp(10), 0, dp(3));
                    root.toggle.setOnClickListener(v -> {
                        root.expanded = !root.expanded;
                        applyFilter();
                    });
                    ((LinearLayout) root.view).addView(root.toggle, 3);
                    for (DeviceRow child : root.children) {
                        child.view = branch(display(child, null, true, null), child);
                        root.childrenView.addView(child.view);
                    }
                    for (DeviceRow foreign : root.foreign) {
                        foreign.view = branch(display(foreign, null, true, foreignRoom.get(foreign)), foreign);
                        root.childrenView.addView(foreign.view);
                    }
                }
            }
        }
        applyFilter();
    }

    private final Map<DeviceRow, String> foreignRoom = new LinkedHashMap<>();

    private String roomNameInHome(JSONObject item, String homeId) {
        JSONArray memberships = item.optJSONArray("homes");
        if (memberships == null) return null;
        for (int i = 0; i < memberships.length(); i++) {
            JSONObject membership = memberships.optJSONObject(i);
            if (membership != null && homeId.equals(membership.optString("id")))
                return membership.optString("roomName", tr("Unassigned", "Chưa phân phòng"));
        }
        return null;
    }

    private RoomSection section(Map<String, RoomSection> groups, String homeId, String roomId, String title) {
        String key = homeId + ":" + roomId;
        RoomSection section = groups.get(key);
        if (section == null) {
            section = new RoomSection();
            section.homeId = homeId;
            section.roomId = roomId;
            section.title = title;
            groups.put(key, section);
        }
        return section;
    }

    private void applyFilter() {
        if (search == null || list == null) return;
        String term = normalized(search.getText().toString().trim());
        boolean newQuery = !term.equals(lastSearch);
        int shown = 0;
        for (RoomSection section : sections) {
            int inRoom = 0;
            for (DeviceRow root : section.roots) {
                boolean rootMatch = term.isEmpty() || root.foldedName.contains(term);
                List<DeviceRow> visible = new ArrayList<>();
                for (DeviceRow child : root.children) {
                    boolean match = rootMatch || child.foldedName.contains(term);
                    child.view.setVisibility(match ? View.VISIBLE : View.GONE);
                    if (match) visible.add(child);
                }
                int localCount = visible.size();
                for (DeviceRow foreign : root.foreign) {
                    boolean match = !term.isEmpty() && rootMatch;
                    foreign.view.setVisibility(match ? View.VISIBLE : View.GONE);
                    if (match) visible.add(foreign);
                }
                for (DeviceRow child : visible) child.line.setTerminal(false);
                if (!visible.isEmpty()) visible.get(visible.size() - 1).line.setTerminal(true);
                boolean show = rootMatch || localCount > 0;
                root.view.setVisibility(show ? View.VISIBLE : View.GONE);
                if (root.childrenView != null) {
                    if (newQuery && !term.isEmpty() && !rootMatch && localCount > 0)
                        root.expanded = true;
                    root.childrenView.setVisibility(show && root.expanded && !visible.isEmpty()
                        ? View.VISIBLE : View.GONE);
                    root.toggle.setVisibility(show && (term.isEmpty()
                        ? !root.children.isEmpty() : !visible.isEmpty()) ? View.VISIBLE : View.GONE);
                    String toggleLabel = root.expanded ? tr("⌄  Hide ", "⌄  Ẩn ") : tr("›  Show ", "›  Xem ");
                    if (root.children.isEmpty() && !term.isEmpty() && rootMatch)
                        toggleLabel += root.foreign.size() + tr(" devices in other rooms", " thiết bị ở phòng khác");
                    else {
                        toggleLabel += root.children.size() + tr(" connected devices in this room", " thiết bị được kết nối cùng phòng");
                        if (!term.isEmpty() && !root.foreign.isEmpty() && rootMatch)
                            toggleLabel += " · " + root.foreign.size() + tr(" in other rooms", " ở phòng khác");
                    }
                    if (!toggleLabel.contentEquals(root.toggle.getText())) root.toggle.setText(toggleLabel);
                }
                if (show) inRoom++;
            }
            section.heading.setVisibility(inRoom == 0 ? View.GONE : View.VISIBLE);
            shown += inRoom;
        }
        lastSearch = term;
        if (shown == 0) {
            if (emptyView == null) {
                emptyView = label("", 14, false);
                emptyView.setGravity(Gravity.CENTER);
                emptyView.setPadding(dp(12), dp(36), dp(12), dp(12));
                list.addView(emptyView);
            }
            emptyView.setText(term.isEmpty() ? tr("No devices yet.", "Chưa có thiết bị.") : tr("No matching devices.", "Không tìm thấy thiết bị phù hợp."));
            emptyView.setVisibility(View.VISIBLE);
        } else if (emptyView != null) {
            emptyView.setVisibility(View.GONE);
        }
    }

    private final class BranchLine extends View {
        private boolean terminal;
        private final View card;
        private final TextView preview;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BranchLine(View card, TextView preview) {
            super(DeviceInfoActivity.this);
            this.card = card;
            this.preview = preview;
            paint.setColor(dividerColor());
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.5f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }
        void setTerminal(boolean value) {
            if (terminal != value) { terminal = value; invalidate(); }
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float x = dp(11), r = dp(10);
            float y = card.getTop() + (preview.getBottom() + card.getPaddingBottom()) / 2f;
            y = Math.min(getHeight() - dp(8), Math.max(r, y));
            if (!terminal) canvas.drawLine(x, 0, x, getHeight(), paint);
            Path turn = new Path();
            turn.moveTo(x, terminal ? 0 : y - r);
            if (terminal) turn.lineTo(x, y - r);
            turn.quadTo(x, y, x + r, y);
            turn.lineTo(getWidth() - dp(2), y);
            canvas.drawPath(turn, paint);
        }
    }

    private View branch(View card, DeviceRow rowData) {
        LinearLayout row = new LinearLayout(this);
        rowData.line = new BranchLine(card, rowData.preview);
        row.addView(rowData.line, new LinearLayout.LayoutParams(dp(28), -1));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(0, -2, 1);
        cardParams.topMargin = dp(12);
        cardParams.bottomMargin = dp(2);
        row.addView(card, cardParams);
        return row;
    }

    private View display(DeviceRow row, String otherHub, boolean nested, String roomName) {
        JSONObject item = row.item;
        boolean child = !parentId(item).isEmpty();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        String relation = child ? tr("Connected devices", "Thiết bị được kết nối") +
            (roomName == null ? (otherHub == null ? "" : " · " + otherHub)
                : " · " + (roomName.toLowerCase(Locale.ROOT).startsWith(tr("room ", "phòng "))
                    || tr("Unassigned", "Chưa phân phòng").equals(roomName) ? roomName : tr("room ", "phòng ") + roomName))
            : row.totalChildren > 0
                ? "Hub · " + row.totalChildren + tr(" connected devices", " thiết bị được kết nối") : tr("Device", "Thiết bị");
        TextView kind = label(relation, 11, true);
        kind.setTextColor(secondary());
        card.addView(kind);
        TextView name = label(item.optString("name", tr("Device", "Thiết bị")), 18, true);
        card.addView(name);
        row.preview = label(tr("Tap for details", "Chạm để xem chi tiết"), 12, false);
        row.preview.setTextColor(secondary());
        card.addView(row.preview);
        row.detailsPanel = new LinearLayout(this);
        row.detailsPanel.setOrientation(LinearLayout.VERTICAL);
        row.detailsPanel.setVisibility(View.GONE);
        card.addView(row.detailsPanel);
        String deviceId = item.optString("devId");
        rowCopies.computeIfAbsent(deviceId, ignored -> new ArrayList<>()).add(row);
        View.OnClickListener onCard = v -> {
            boolean open = !Boolean.TRUE.equals(openDetails.get(deviceId));
            openDetails.put(deviceId, open);
            for (DeviceRow copy : rowCopies.get(deviceId)) showDetails(copy, open);
        };
        card.setOnClickListener(onCard);
        row.preview.setOnClickListener(onCard);
        if (Boolean.TRUE.equals(openDetails.get(deviceId))) showDetails(row, true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        if (!nested) params.topMargin = dp(12);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardColor());
        shape.setCornerRadius(dp(16));
        card.setBackground(shape);
        card.setLayoutParams(params);
        return card;
    }

    private void showDetails(DeviceRow row, boolean open) {
        if (open && row.detailsPanel.getChildCount() == 0)
            populateDetails(row.item, row.detailsPanel);
        row.detailsPanel.setVisibility(open ? View.VISIBLE : View.GONE);
        row.preview.setText(open ? tr("Tap to collapse", "Chạm để thu gọn") : tr("Tap for details", "Chạm để xem chi tiết"));
    }

    private void populateDetails(JSONObject item, LinearLayout detailsPanel) {
        TextView infoHeader = label(tr("CONNECTION DETAILS", "THÔNG TIN KẾT NỐI"), 12, true);
        infoHeader.setPadding(0, dp(14), 0, dp(5));
        detailsPanel.addView(infoHeader);
        String[] keys = {"devId", "parentDevId", "nodeId", "ip", "gatewayId",
            "meshId", "protocolVersion", "productId", "category"};
        for (String key : keys) {
            Object value = item.opt(key);
            if (value != null && value != JSONObject.NULL) {
                String display = String.valueOf(value);
                if (display.isEmpty()) display = "—";
                TextView field = label(key + "  ·  " + display, 13, false);
                field.setTextIsSelectable(true);
                detailsPanel.addView(field);
            }
        }
        JSONObject dps = item.optJSONObject("dps");
        JSONObject schema = item.optJSONObject("schemaMap");
        if (dps != null && dps.length() > 0) {
            TextView header = label(tr("FUNCTIONS AND STATUS", "CHỨC NĂNG VÀ TRẠNG THÁI"), 12, true);
            header.setPadding(0, dp(16), 0, dp(6));
            detailsPanel.addView(header);
            Iterator<String> ids = dps.keys();
            while (ids.hasNext()) {
                String dp = ids.next();
                JSONObject definition = schema == null ? null : schema.optJSONObject(dp);
                String code = definition == null ? "DP " + dp : definition.optString("code", "DP " + dp);
                String mode = definition == null ? "" : definition.optString("mode");
                Object current = dps.opt(dp);
                TextView field = label(dp + " · " + code + ("ro".equals(mode) ? tr("  (read only)", "  (chỉ đọc)") : "")
                    + "\n" + (current == null || current == JSONObject.NULL ? "—" : current.toString()), 14, false);
                field.setTextIsSelectable(true);
                field.setPadding(dp(0), dp(7), dp(0), dp(7));
                detailsPanel.addView(field);
            }
        }
        LinearLayout actions = new LinearLayout(this);
        Button copy = button(tr("Copy", "Sao chép"));
        copy.setOnClickListener(v -> copy(item.toString()));
        actions.addView(copy);
        Button raw = button(tr("Full details", "Dữ liệu đầy đủ"));
        actions.addView(raw);
        detailsPanel.addView(actions);
        TextView details = label("", 12, false);
        details.setTypeface(Typeface.MONOSPACE);
        details.setTextIsSelectable(true);
        details.setVisibility(View.GONE);
        detailsPanel.addView(details);
        raw.setOnClickListener(v -> {
            if (details.getVisibility() == View.GONE && details.length() == 0)
                details.setText(item.toString());
            details.setVisibility(details.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
            raw.setText(details.getVisibility() == View.GONE ? tr("Full details", "Dữ liệu đầy đủ") : tr("Collapse", "Thu gọn"));
        });
    }

    private void copy(String data) {
        ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(
            ClipData.newPlainText("Tuya Patch devices", data));
        Toast.makeText(this, tr("Copied", "Đã sao chép"), Toast.LENGTH_SHORT).show();
    }

    private void chooseExport() {
        if (snapshot == null || devices == null || devices.length() == 0) {
            Toast.makeText(this, tr("No devices to export", "Chưa có thiết bị để xuất"), Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[devices.length()];
        boolean[] selected = new boolean[devices.length()];
        for (int i = 0; i < devices.length(); i++) {
            JSONObject device = devices.optJSONObject(i);
            if (device == null) { names[i] = tr("Device", "Thiết bị"); continue; }
            JSONArray memberships = device.optJSONArray("homes");
            JSONObject first = memberships == null ? null : memberships.optJSONObject(0);
            String room = first == null ? "" : first.optString("roomName", "");
            names[i] = device.optString("name", tr("Device", "Thiết bị")) +
                (room.isEmpty() ? "" : " · " + room);
        }
        JSONArray sourceDevices = devices;
        JSONObject sourceSnapshot = snapshot;
        Dialog dialog = new Dialog(this, dark()
            ? android.R.style.Theme_Material_NoActionBar
            : android.R.style.Theme_Material_Light_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(18), dp(18), dp(16));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surfaceColor());
        shape.setCornerRadius(dp(20));
        panel.setBackground(shape);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label(tr("Select devices", "Chọn thiết bị"), 20, true);
        heading.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView selectAll = label(tr("Select all", "Chọn tất cả"), 13, true);
        selectAll.setTextColor(accentColor());
        selectAll.setPadding(dp(10), dp(8), dp(2), dp(8));
        heading.addView(selectAll);
        panel.addView(heading);
        TextView hint = label(tr("Choose devices to include in the export", "Chọn thiết bị cần có trong tệp xuất"), 13, false);
        hint.setTextColor(secondary());
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.bottomMargin = dp(8);
        panel.addView(hint, hintParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout choices = new LinearLayout(this);
        choices.setOrientation(LinearLayout.VERTICAL);
        CheckBox[] boxes = new CheckBox[names.length];
        ColorStateList checkColors = new ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{accentColor(), secondary()});
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            CheckBox box = new CheckBox(this);
            box.setText(names[i]);
            box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            box.setTextColor(foreground());
            box.setButtonTintList(checkColors);
            box.setSingleLine(true);
            box.setPadding(dp(6), 0, dp(6), 0);
            box.setOnCheckedChangeListener((button, checked) -> {
                selected[index] = checked;
                boolean all = true;
                for (boolean value : selected) if (!value) { all = false; break; }
                selectAll.setText(all ? tr("Deselect all", "Bỏ chọn tất cả") : tr("Select all", "Chọn tất cả"));
            });
            choices.addView(box, new LinearLayout.LayoutParams(-1, dp(52)));
            boxes[i] = box;
        }
        scroll.addView(choices);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        selectAll.setOnClickListener(v -> {
            boolean all = true;
            for (boolean value : selected) if (!value) { all = false; break; }
            for (CheckBox box : boxes) box.setChecked(!all);
        });

        LinearLayout footer = new LinearLayout(this);
        footer.setPadding(0, dp(12), 0, 0);
        TextView cancel = dialogAction(tr("Cancel", "Hủy"), false);
        cancel.setOnClickListener(v -> dialog.dismiss());
        footer.addView(cancel, new LinearLayout.LayoutParams(0, dp(42), 1));
        View gap = new View(this);
        footer.addView(gap, new LinearLayout.LayoutParams(dp(10), dp(1)));
        TextView export = dialogAction(tr("Export", "Xuất"), true);
        export.setOnClickListener(v -> {
            JSONArray picked = new JSONArray();
            for (int i = 0; i < selected.length; i++)
                if (selected[i]) picked.put(sourceDevices.optJSONObject(i));
            if (picked.length() == 0) {
                Toast.makeText(this, tr("Select at least one device", "Hãy chọn ít nhất một thiết bị"), Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                JSONObject out = new JSONObject();
                out.put("format", sourceSnapshot.opt("format"));
                out.put("version", sourceSnapshot.opt("version"));
                out.put("homes", sourceSnapshot.optJSONArray("homes"));
                out.put("devices", picked);
                if (sourceSnapshot.has("warning")) out.put("warning", sourceSnapshot.opt("warning"));
                dialog.dismiss();
                exportPayload = out;
                saveExport();
            } catch (Exception e) {
                Toast.makeText(this, tr("Could not prepare export", "Không chuẩn bị được dữ liệu xuất"), Toast.LENGTH_SHORT).show();
            }
        });
        footer.addView(export, new LinearLayout.LayoutParams(0, dp(42), 1));
        panel.addView(footer);
        dialog.setContentView(panel);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.dimAmount = 0.45f;
            window.setAttributes(attributes);
            int width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(440));
            int height = Math.min(getResources().getDisplayMetrics().heightPixels - dp(80),
                Math.max(dp(245), dp(145) + names.length * dp(52)));
            window.setLayout(width, height);
        }
    }

    private TextView dialogAction(String title, boolean primary) {
        TextView action = label(title, 14, true);
        action.setGravity(Gravity.CENTER);
        action.setTextColor(primary ? Color.WHITE : foreground());
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(primary ? accentColor() : cardColor());
        shape.setCornerRadius(dp(14));
        action.setBackground(shape);
        return action;
    }

    private void saveExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "tuya-devices.json");
        startActivityForResult(intent, SAVE_JSON);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SAVE_JSON) return;
        JSONObject selection = exportPayload;
        exportPayload = null;
        if (result != RESULT_OK || data == null || selection == null) return;
        try (OutputStream stream = getContentResolver().openOutputStream(data.getData())) {
            if (stream == null) throw new IllegalStateException(tr("Could not open file", "Không mở được tệp"));
            stream.write(selection.toString(2).getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, tr("Data exported", "Đã xuất dữ liệu"), Toast.LENGTH_SHORT).show();
        } catch (Exception e) { status.setText(tr("Export failed: ", "Xuất thất bại: ") + e); }
    }

    private TextView label(String text, int size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(foreground());
        view.setPadding(0, dp(4), 0, dp(4));
        if (bold) view.setTypeface(null, Typeface.BOLD);
        return view;
    }

    private Button button(String text) {
        Button view = new Button(this);
        view.setText(text);
        view.setAllCaps(false);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        view.setMinimumWidth(0);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private int id(String name, String type) { return getResources().getIdentifier(name, type, getPackageName()); }
    private boolean readAppDark() {
        try {
            Object value = Class.forName("com.thingclips.smart.home.theme.api.ThemeUtilKt")
                .getMethod("isDarkMode").invoke(null);
            if (value instanceof Boolean) return (Boolean) value;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }
    private boolean dark() { return appDark; }
    private JSONObject loadThemeColors() {
        try (InputStream input = getAssets().open("thingTheme/ui_theme_config.json");
             ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[2048];
            int read;
            while ((read = input.read(chunk)) != -1) bytes.write(chunk, 0, read);
            JSONObject config = new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            JSONObject mode = dark() ? config.optJSONObject("black_theme") : config;
            return mode == null ? null : mode.optJSONObject("colors");
        } catch (Exception ignored) {
            return null;
        }
    }
    private int themeColor(String key, int fallback) {
        if (themeColors != null) {
            String value = themeColors.optString(key, "");
            if (!value.isEmpty()) {
                try { return Color.parseColor(value); } catch (IllegalArgumentException ignored) { }
            }
        }
        return fallback;
    }
    private int foreground() { return dark() ? 0xfff2f2f2 : 0xff202124; }
    private int secondary() { return dark() ? 0xffb4b4b4 : 0xff61666c; }
    private int background() { return themeColor("B1", dark() ? Color.BLACK : 0xfff6f7fb); }
    private int cardColor() { return themeColor("B2", dark() ? 0xff1a1a1a : Color.WHITE); }
    private int surfaceColor() { return themeColor("B2", dark() ? 0xff1a1a1a : Color.WHITE); }
    private int accentColor() { return themeColor("M1", 0xffff5a28); }
    private int dividerColor() { return dark() ? 0xff555555 : 0xffdbdfe2; }
    private String tr(String en, String vi) {
        return OptionsActivity.vietnamese(this) ? vi : en;
    }
}
