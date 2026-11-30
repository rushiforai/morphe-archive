package app.eviepatches.extension;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EvieSettings {
    static final String THEME = "load_patches_theme_row";
    static final String PERMISSIONS = "load_patches_permissions_row";
    private static final String VALUE = "load_patches_settings_value";

    private EvieSettings() {}

    static Field field(Object object, String name) throws ReflectiveOperationException {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static List<?> items(Object section) throws ReflectiveOperationException {
        return (List<?>) field(section, "mItems").get(section);
    }

    public static void minimal(Object fragment, View root) {
        removeItem(fragment, root, "BADGES");
    }

    public static void offline(Object fragment, View root) {
        removeItem(fragment, root, "FEEDBACK");
    }

    private static void removeItem(Object fragment, View root, String name) {
        root.post(() -> {
            try {
                Object adapter = field(fragment, "mAdapter").get(fragment);
                Map<?, ?> sections = (Map<?, ?>) field(adapter, "sections").get(adapter);
                for (Object section : sections.values()) {
                    ArrayList<Object> updated = new ArrayList<>(items(section));
                    updated.removeIf(item -> item instanceof Enum<?> && ((Enum<?>) item).name().equals(name));
                    field(section, "mItems").set(section, updated);
                }
                adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not remove optional settings.", error);
            }
        });
    }

    public static void appearance(Object fragment, View root) {
        root.post(() -> {
            try {
                Object adapter = field(fragment, "mAdapter").get(fragment);
                Map<?, ?> sections = (Map<?, ?>) field(adapter, "sections").get(adapter);
                if (sections.containsKey(THEME)) return;
                Context context = root.getContext();
                int title = context.getResources().getIdentifier("load_appearance_title", "string", context.getPackageName());
                if (title == 0) throw new IllegalStateException("Missing Appearance section title.");
                Class<?> sectionType = Class.forName(fragment.getClass().getName() + "$SettingsSection");
                java.lang.reflect.Constructor<?> constructor = sectionType.getDeclaredConstructor(
                        fragment.getClass(), int.class, List.class);
                constructor.setAccessible(true);
                Object section = constructor.newInstance(fragment, title, Collections.singletonList(THEME));
                sectionType.getMethod("setHasHeader", boolean.class).invoke(section, true);
                adapter.getClass().getMethod("addSection", String.class,
                        Class.forName("io.github.luizgrp.sectionedrecyclerviewadapter.Section")).invoke(adapter, THEME, section);
                LinkedHashMap<Object, Object> ordered = new LinkedHashMap<>();
                ordered.put(THEME, section);
                for (Map.Entry<?, ?> entry : sections.entrySet()) {
                    if (!entry.getKey().equals(THEME)) ordered.put(entry.getKey(), entry.getValue());
                }
                field(adapter, "sections").set(adapter, ordered);
                adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not add Appearance settings.", error);
            }
        });
    }

    public static void permissions(Object fragment, View root) {
        root.post(() -> {
            try {
                Object adapter = field(fragment, "mAdapter").get(fragment);
                Map<?, ?> sections = (Map<?, ?>) field(adapter, "sections").get(adapter);
                for (Object section : sections.values()) {
                    List<?> items = items(section);
                    if (items.contains(PERMISSIONS)) return;
                    if (items.stream().anyMatch(item -> item instanceof Enum<?>
                            && ((Enum<?>) item).name().equals("BACKUP_AND_RESTORE"))) {
                        ArrayList<Object> updated = new ArrayList<>(items);
                        updated.add(0, PERMISSIONS);
                        field(section, "mItems").set(section, updated);
                        adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
                        return;
                    }
                }
                throw new IllegalStateException("Missing Evie General settings section.");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not add permission settings.", error);
            }
        });
    }

    public static boolean bind(Object section, Object holder, int position) {
        try {
            Object item = items(section).get(position);
            View row = (View) holder.getClass().getField("itemView").get(holder);
            TextView label = row.findViewById(EvieAppearance.id(row.getContext(), "list_item_label"));
            RelativeLayout parent = (RelativeLayout) label.getParent();
            View previous = parent.findViewWithTag(VALUE);
            if (previous != null) {
                parent.removeView(previous);
                ((RelativeLayout.LayoutParams) label.getLayoutParams()).removeRule(RelativeLayout.START_OF);
                ((RelativeLayout.LayoutParams) label.getLayoutParams()).setMarginEnd(0);
            }
            if (THEME.equals(item)) {
                EvieAppearance.theme(row);
                return true;
            }
            if (PERMISSIONS.equals(item)) {
                label.setText(MinimalLauncher.enabled() ? "Privacy" : "Permissions");
                ((ImageView) row.findViewById(EvieAppearance.id(row.getContext(), "list_item_icon")))
                        .setImageResource(android.R.drawable.ic_lock_lock);
                row.findViewById(EvieAppearance.id(row.getContext(), "list_divider")).setVisibility(View.VISIBLE);
                row.setOnClickListener(view -> EviePermissions.show(row.getContext()));
                return true;
            }
            if (item instanceof Enum<?> && ((Enum<?>) item).name().equals("PRIVACY_POLICY")
                    && EvieAppearance.available(row.getContext())) {
                EvieAppearance.aboutItem(row);
                return true;
            }
            return false;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not bind Evie settings.", error);
        }
    }

    static void value(View row, String text) {
        Context context = row.getContext();
        TextView label = row.findViewById(EvieAppearance.id(context, "list_item_label"));
        RelativeLayout parent = (RelativeLayout) label.getParent();
        TextView value = new TextView(context);
        value.setId(View.generateViewId());
        value.setTag(VALUE);
        value.setText(text);
        value.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        EvieAppearance.text(value, 14, true);
        RelativeLayout.LayoutParams layout = new RelativeLayout.LayoutParams(-2, -1);
        layout.addRule(RelativeLayout.ALIGN_PARENT_END);
        layout.setMarginEnd(SizeEditor.dp(context, 24));
        parent.addView(value, layout);
        RelativeLayout.LayoutParams labelLayout = (RelativeLayout.LayoutParams) label.getLayoutParams();
        labelLayout.addRule(RelativeLayout.START_OF, value.getId());
        labelLayout.setMarginEnd(SizeEditor.dp(context, 16));
        label.setLayoutParams(labelLayout);
    }
}
