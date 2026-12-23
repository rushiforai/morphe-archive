package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import java.util.List;

/**
 * Drawer -> Social & Safety -> Privacy & Safety. Distinct page node from the
 * Settings Accessibility page; sharing only the implementation keeps the
 * navigation tree free of shared tabbed/mode-switched subtrees.
 */
final class PrivacyCenterPage implements HarpyPage {

    private final PrivacyAccessibilityPage inner;

    PrivacyCenterPage(Activity activity, PrivacyAccessibilityPage.Host host,
                      HarpyTheme theme, int topInsetPx) {
        this.inner = new PrivacyAccessibilityPage(activity, host, theme, topInsetPx,
                PrivacyAccessibilityPage.MODE_PRIVACY);
    }

    @Override
    public View onCreateView() {
        return inner.onCreateView();
    }

    @Override
    public List<PageAction> pageActions() {
        return inner.pageActions();
    }

    @Override
    public String pageActionsOwnerTag() {
        return inner.pageActionsOwnerTag();
    }

    @Override
    public boolean pageActionsBadgeVisible() {
        return inner.pageActionsBadgeVisible();
    }

    @Override
    public void onTopActionsModeChanged(boolean floating) {
        inner.onTopActionsModeChanged(floating);
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        inner.onWindowSizeChanged(layout);
    }

    @Override
    public void onShow() {
        inner.onShow();
    }

    @Override
    public void onHide() {
        inner.onHide();
    }

    @Override
    public boolean onBackPressed() {
        return inner.onBackPressed();
    }

    @Override
    public void onThemeChanged(HarpyTheme theme) {
        inner.onThemeChanged(theme);
    }

    @Override
    public void onFilterStateChanged() {
        inner.onFilterStateChanged();
    }

    @Override
    public void onDestroy() {
        inner.onDestroy();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        inner.onActivityResult(requestCode, resultCode, data);
    }
}
