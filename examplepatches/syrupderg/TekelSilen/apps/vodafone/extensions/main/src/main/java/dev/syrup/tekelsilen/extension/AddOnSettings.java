package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;

import app.reseam.runtime.Export;
import app.reseam.runtime.Reseam;
import app.reseam.runtime.ui.ListItem;
import app.reseam.runtime.ui.SwitchView;
import app.reseam.runtime.ui.Ui;

import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;

import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings;
import dev.syrup.tekelsilen.vodafone.settings.WidgetSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chooses the add-on packages that the widgets show. The settings list a toggle for each package among the
 * usages that the app loaded last. Only the packages that are turned off are stored, so new ones are shown.
 */
@SuppressWarnings("unused")
public final class AddOnSettings {
    /** The width of the icon of a setting and the space after it, so that the toggles line up with the titles. */
    private static final int INDENT_DP = 40;
    private static final int ROW_PADDING_DP = 8;

    private AddOnSettings() {
    }

    /** Whether the widgets show this add-on package. */
    static boolean isShown(DetailedPackageInfo info) {
        return WidgetSettings.widgetAddOns.getValue() && !hidden().contains(id(info));
    }

    /** The toggles, for the settings. */
    @Export
    public static View create(Context context) {
        Ui ui = Reseam.bundle(SettingsSection.BUNDLE).ui(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        for (List<DetailedPackageInfo> parts : packages(context).values()) list.addView(row(ui, parts));
        if (list.getChildCount() == 0) {
            list.addView(ui.text(VodafoneStrings.INSTANCE.getWidgetNoAddOns(), ui.getType().bodyMedium,
                    ui.getColors().onSurfaceVariant));
        }
        return list;
    }

    private static ListItem row(Ui ui, List<DetailedPackageInfo> parts) {
        DetailedPackageInfo first = parts.get(0);
        String id = id(first);
        SwitchView toggle = ui.switchView();
        toggle.setChecked(!hidden().contains(id));
        toggle.setOnCheckedChangeListener((view, checked) -> {
            setShown(id, checked);
            UsageWidget.refresh(ui.context.getApplicationContext());
        });
        String name = first.getDescription();
        ListItem row = ui.listItem(TextUtils.isEmpty(name) ? HomeUsage.label(first) : name)
                .supporting(contents(parts))
                .trailing(toggle)
                .onClick(view -> toggle.toggle());
        int padding = ui.px(ROW_PADDING_DP);
        row.setPaddingRelative(ui.px(INDENT_DP), padding, 0, padding);
        return row;
    }

    /** What a package holds, for example "50 MB · 5 DK · 2 SMS". */
    private static String contents(List<DetailedPackageInfo> parts) {
        List<String> amounts = new ArrayList<>();
        for (DetailedPackageInfo info : parts) {
            String total = info.isUnlimited() ? App.string("unlimited", "Unlimited") : UsedAmount.total(info);
            if (total != null) amounts.add(total);
        }
        return TextUtils.join(" · ", amounts);
    }

    /** The add-on packages by id. The app lists the internet, minutes and SMS of a package separately. */
    private static Map<String, List<DetailedPackageInfo>> packages(Context context) {
        Map<String, List<DetailedPackageInfo>> packages = new LinkedHashMap<>();
        for (DetailedPackageInfo info : UsageWidget.all(context)) {
            if (!UsageWidget.isTariff(info)) packages.computeIfAbsent(id(info), id -> new ArrayList<>()).add(info);
        }
        return packages;
    }

    /** What stays the same about an add-on package each time the app loads the usages. */
    static String id(DetailedPackageInfo info) {
        String id = info.getProductId();
        return TextUtils.isEmpty(id) ? String.valueOf(info.getDescription()) : id;
    }

    private static Set<String> hidden() {
        return new LinkedHashSet<>(Arrays.asList(WidgetSettings.widgetHiddenAddOns.getValue().split("\n")));
    }

    private static void setShown(String id, boolean shown) {
        Set<String> hidden = hidden();
        hidden.remove("");
        if (shown) hidden.remove(id);
        else hidden.add(id);
        WidgetSettings.widgetHiddenAddOns.setValue(TextUtils.join("\n", hidden));
    }
}
