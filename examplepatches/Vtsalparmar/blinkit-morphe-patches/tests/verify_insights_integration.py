from pathlib import Path
import re

base = Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension")
sources = {p.name: p.read_text() for p in base.glob("*.java")}
controller = sources["SpendingDashboardActivity.java"]
nav = sources["InsightsNavigation.java"]
settings = sources["PatchSettingsActivity.java"]
sync = sources["NativeHistorySync.java"]
patch = Path("patches/src/main/kotlin/dev/vtsal/blinkit/patches/SpendingDashboardPatch.kt").read_text()
# Regression guards for the Activity-to-controller migration. Actual
# compilation and physical device navigation are separate checks.
assert "extends Activity" not in controller
assert "instanceof SpendingDashboardActivity" not in "".join(sources.values())
assert "SpendingDashboardActivity.class" not in "".join(sources.values())
assert "InsightsNavigation.open(this)" not in settings
assert "onInsightsOpened()" in controller and "static void onInsightsOpened()" in sync
assert "startActivity(" not in nav
assert "new SpendingDashboardActivity(activity,mount" in nav
assert "InsightsNavigation.tab(" not in controller
assert "beforeNativeTab" in patch and "consumeBack" in patch
assert "dispatchLocal" in patch and 'name = "dispatchTouchEvent"' in patch
assert "bind(Landroid/view/ViewGroup;Landroid/app/Activity;)V" in patch
assert "original[i].setSelected(" not in nav
assert 'field(binding,"b")' in nav and 'field(binding,"d")' in nav
assert 'createElement("activity")' not in patch
print("Insights Activity migration and native navigation source guards passed")

assert 'getMethod("y2").invoke(model)' in nav
assert 'indicators/BottomNavBarIndicator;' in patch
assert 'definingClass = INSIGHTS_INDICATOR, name = "onDraw"' in patch
assert 'ref.name == "drawPath"' in patch
assert "beforeDraw" not in patch and "afterDraw" not in patch
assert 'draw.addInstructions(paintOwnerIndex, "move-object v9, p0")' in patch
assert "drawImpl.replaceInstruction(indicatorIndex, BuilderInstruction35c(" in patch
assert "listOf(12, 0, 11)" in patch
assert "Opcode.INVOKE_STATIC, 4, 9, call.registerC, call.registerD, call.registerE, 0" in patch
assert 'indicator != session.indicatorView' in nav and 'pathField' not in nav
assert "canvas.translate(offset, 0f)" in nav and "canvas.restoreToCount(save)" in nav
assert 'getIdentifier("bottom_nav_bar_indicator", "id"' in nav
assert "invalidateIndicator()" in nav
assert 'definingClass = INSIGHTS_BAR, name = "onDraw"' in patch
assert 'paint.name == "y"' in patch and 'bounds.name == "U0"' in patch
assert 'listOf(12, 5, 0, 2, 11)' in patch
assert 'floating.addInstructions(paintIndex' in patch
assert 'invoke-static {p0, v5}, $INSIGHTS_EXT->floatingIndicatorBounds' in patch
assert 'session.bar != bar' in nav and 'shifted.set(bounds)' in nav and 'bounds.offset(' not in nav
assert "animateClose" in nav and "ValueAnimator.areAnimatorsEnabled()" in nav
assert "InsightsHeader" in nav and "Color.TRANSPARENT" in controller

assert "View nativeTitle=(View)title" in nav and 'get(nativeTitle,"getTextSize")' in nav
assert "activeVisual" in nav and "InsightsTabGlyph" in nav
assert "calendarModel.cellLabel(day)" in controller and "₹0 = no orders" not in controller

assert "reveal(hero,0)" in controller and "updateFilters(firstReveal)" in controller
assert "barHeight*progress" in controller and "growth.cancel()" in controller
assert "calendarBody.animate().alpha(1f)" in controller
assert "active&&i==1" in sources["InsightsTabGlyph.java"]

# Account invalidation must notify before any delayed resync. No dashboard
# shortcut is allowed to retain the previous account's views or dialogs.
change=sync.split("private static void accountChanged(){")[1].split("static long accountEpoch")[0]
assert change.index("invalidate(true)") < change.index("notifyUI()") < change.index("postDelayed")
invalidate=sync.split("private static void invalidate(boolean erase){")[1].split("private static void cancelCurrent")[0]
for item in ("snapshot=null","visibleAccount=null","accountEpoch++","SpendingHistoryCapture.reset()","HistoryCache.clear(app)"):
    assert item in invalidate
refresh=controller.split("private void syncChanged(){")[1].split("}else if")[0]
for item in ("displayedEpoch!=NativeHistorySync.accountEpoch()", "auxDialog.dismiss()", "periodDialog.dismiss()", "mount.removeAllViews()","selectedDay=null"):
    assert item in refresh
assert 'Alpha 37' not in sync
worker=sync.split('run.task=IO.submit(()->{')[1].split('MAIN.post(')[0]
assert "SpendingHistoryCapture.parsePage(result)" in worker
print("Sign-out, account switching, dashboard cleanup and worker parsing guards passed")
