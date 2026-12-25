package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;

/** Horizontal day-swipe helpers and scroll container for the agenda. */
final class M3eScheduleDaySwipe {
    private final M3eScheduleScreen self;

    M3eScheduleDaySwipe(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Agenda Horizontal Day-Swipe Helpers & Scroll Container
    // -------------------------------------------------------------------------

    private boolean isAgendaSwipeEnabled() {
        return TdtuM3eSession.isLoggedIn()
                && !self.gridFullscreen
                && self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA
                && (self.activeDialog == null || !self.activeDialog.isShowing())
                && !(self.section == M3eScheduleScreen.SECTION_TIMETABLE && self.bundle == null)
                && !(self.section == M3eScheduleScreen.SECTION_EXAMS && self.exams.isEmpty())
                && !(self.section == M3eScheduleScreen.SECTION_EXAMS && self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL);
    }

    private boolean canShiftAgenda(int direction) {
        if (direction == 0) {
            return false;
        }
        if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
            if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY) {
                return M3eScheduleScreen.resolveShiftedExamDay(
                        self.selectedExamDateIso, self.examMinWeekMondayIso, self.examMaxWeekMondayIso, direction) != null;
            }
            if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK) {
                if (self.examWeekMondayIso == null || self.examWeekMondayIso.isEmpty()) {
                    return false;
                }
                return direction > 0
                        ? (self.examMaxWeekMondayIso != null && !self.examMaxWeekMondayIso.isEmpty()
                            && self.examWeekMondayIso.compareTo(self.examMaxWeekMondayIso) < 0)
                        : (self.examMinWeekMondayIso != null && !self.examMinWeekMondayIso.isEmpty()
                            && self.examWeekMondayIso.compareTo(self.examMinWeekMondayIso) > 0);
            }
            return false;
        }
        if (!self.agendaAllWeek) {
            List<TdtuM3eModels.WeekData> weeks = self.bundle != null ? self.bundle.weeks : null;
            return M3eScheduleScreen.resolveShiftedTimetableDay(weeks, self.activeWeekIndex, self.selectedDateIso, direction).changed;
        }
        if (self.bundle == null || self.bundle.weeks.isEmpty() || self.activeWeekIndex < 0) {
            return true;
        }
        return direction > 0 ? self.activeWeekIndex < self.bundle.weeks.size() - 1 : self.activeWeekIndex > 0;
    }

    private boolean performAgendaSwipe(int direction) {
        if (direction == 0) {
            return false;
        }
        if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
            if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY) {
                String nextIso = M3eScheduleScreen.resolveShiftedExamDay(
                        self.selectedExamDateIso, self.examMinWeekMondayIso, self.examMaxWeekMondayIso, direction);
                if (nextIso == null) {
                    return false;
                }
                self.selectedExamDateIso = nextIso;
                self.pendingExamDateIso = null;
                String nextMon = M3eScheduleUi.mondayOfIso(nextIso);
                if (nextMon != null && !nextMon.isEmpty()) {
                    self.examWeekMondayIso = nextMon;
                }
                self.fsScrollY = 0;
                self.examGridAnimateEntrance = true;
                self.renderBody(direction > 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV);
                return true;
            }
            if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK) {
                String prevMon = self.examWeekMondayIso;
                self.examSection.shiftExamWeek(direction);
                return prevMon == null ? self.examWeekMondayIso != null : !prevMon.equals(self.examWeekMondayIso);
            }
            return false;
        }
        if (!self.agendaAllWeek) {
            List<TdtuM3eModels.WeekData> weeks = self.bundle != null ? self.bundle.weeks : null;
            M3eScheduleScreen.DayShiftResult res = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, self.activeWeekIndex, self.selectedDateIso, direction);
            if (!res.changed) {
                return false;
            }
            self.selectedDateIso = res.dateIso;
            self.activeWeekIndex = res.weekIndex;
            self.fsScrollY = 0;
            self.renderBody(direction > 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV);
            return true;
        }
        int prevWeek = self.activeWeekIndex;
        String prevDate = self.selectedDateIso;
        self.timetable.shiftWeek(direction);
        return self.activeWeekIndex != prevWeek
                || (prevDate == null ? self.selectedDateIso != null : !prevDate.equals(self.selectedDateIso));
    }

    final class AgendaSwipeScrollView extends ScrollView {
        private static final int INVALID_POINTER = -1;

        private final int touchSlop;
        private final float minFlingVel;
        private final float edgeSlopPx;
        private final int[] locBuf = new int[2];

        private int activePointerId = INVALID_POINTER;
        private float downX;
        private float downY;
        private float lastDragDx;
        private boolean canGoNext;
        private boolean canGoPrev;
        private boolean swipeArmed;
        private boolean dragging;
        private boolean verticalLocked;
        private VelocityTracker velocityTracker;

        AgendaSwipeScrollView(Context c) {
            super(c);
            ViewConfiguration vc = ViewConfiguration.get(c);
            this.touchSlop = vc.getScaledTouchSlop();
            this.minFlingVel = Math.max(vc.getScaledMinimumFlingVelocity(), M3eComponents.dpF(c, 320f));
            this.edgeSlopPx = M3eComponents.dpF(c, 24f);
        }

        void resetSwipeState() {
            recycleTracker();
            activePointerId = INVALID_POINTER;
            lastDragDx = 0f;
            canGoNext = false;
            canGoPrev = false;
            swipeArmed = false;
            dragging = false;
            verticalLocked = false;
        }

        private void recycleTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }

        private boolean shouldArmSwipe(MotionEvent ev) {
            if (!isAgendaSwipeEnabled()) {
                return false;
            }
            float x = ev.getX(0);
            int w = getWidth();
            if (w <= 0 || x < edgeSlopPx || x > w - edgeSlopPx) {
                return false;
            }
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            if (self.weekBodySlot == null) {
                return false;
            }
            self.weekBodySlot.getLocationOnScreen(locBuf);
            if (rawY < locBuf[1]) {
                return false;
            }
            return !hitsHorizontalScrollChild(this, rawX, rawY);
        }

        private boolean hitsHorizontalScrollChild(View v, float rawX, float rawY) {
            if (v == null || v.getVisibility() != View.VISIBLE) {
                return false;
            }
            if (v instanceof HorizontalScrollView) {
                v.getLocationOnScreen(locBuf);
                return rawX >= locBuf[0] && rawX <= locBuf[0] + v.getWidth()
                        && rawY >= locBuf[1] && rawY <= locBuf[1] + v.getHeight();
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                    if (hitsHorizontalScrollChild(vg.getChildAt(i), rawX, rawY)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void trackPointerDown(MotionEvent ev) {
            activePointerId = ev.getPointerId(0);
            downX = ev.getX(0);
            downY = ev.getY(0);
            dragging = false;
            verticalLocked = false;
            swipeArmed = shouldArmSwipe(ev);
            recycleTracker();
        }

        private boolean maybeStartDrag(float x, float y) {
            if (!swipeArmed || verticalLocked || dragging) {
                return false;
            }
            float dx = x - downX;
            float dy = y - downY;
            if (Math.abs(dy) > touchSlop && Math.abs(dy) >= Math.abs(dx)) {
                verticalLocked = true;
                return false;
            }
            if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.35f) {
                dragging = true;
                canGoNext = canShiftAgenda(1);
                canGoPrev = canShiftAgenda(-1);
                lastDragDx = 0f;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                velocityTracker = VelocityTracker.obtain();
                return true;
            }
            return false;
        }

        private void applyDragVisual(float dx) {
            lastDragDx = dx;
            if (self.weekBodySlot == null || !M3eMotion.areAnimationsEnabled()) {
                return;
            }
            self.weekBodySlot.animate().setListener(null).cancel();
            boolean canGo = dx < 0f ? canGoNext : canGoPrev;
            float visualDx = canGo
                    ? dx * 0.55f
                    : Math.signum(dx) * Math.min(M3eComponents.dpF(self.ctx, 28f), Math.abs(dx) * 0.18f);
            float alpha = canGo
                    ? 1f - Math.min(0.28f, Math.abs(dx) / Math.max(1f, getWidth() * 1.4f))
                    : 1f;
            self.weekBodySlot.setTranslationX(visualDx);
            self.weekBodySlot.setAlpha(alpha);
        }

        private void springBackBody(boolean animate) {
            final View slot = self.weekBodySlot;
            if (slot == null) {
                return;
            }
            slot.animate().setListener(null).cancel();
            if (!animate || !M3eMotion.areAnimationsEnabled()) {
                slot.setTranslationX(0f);
                slot.setAlpha(1f);
                return;
            }
            slot.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(240L)
                    .setInterpolator(M3eMotion.expressiveSpatial())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            slot.setTranslationX(0f);
                            slot.setAlpha(1f);
                            slot.animate().setListener(null);
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                trackPointerDown(ev);
                return super.onInterceptTouchEvent(ev);
            }
            if (action == MotionEvent.ACTION_MOVE && swipeArmed && !verticalLocked) {
                int idx = ev.findPointerIndex(activePointerId);
                if (idx >= 0 && maybeStartDrag(ev.getX(idx), ev.getY(idx))) {
                    velocityTracker.addMovement(ev);
                    applyDragVisual(ev.getX(idx) - downX);
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetSwipeState();
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN && !dragging) {
                trackPointerDown(ev);
                return super.onTouchEvent(ev);
            }
            if (action == MotionEvent.ACTION_POINTER_UP && dragging) {
                int pointerIndex = ev.getActionIndex();
                if (ev.getPointerId(pointerIndex) == activePointerId) {
                    int newIdx = pointerIndex == 0 ? 1 : 0;
                    if (newIdx < ev.getPointerCount()) {
                        activePointerId = ev.getPointerId(newIdx);
                        downX = ev.getX(newIdx) - lastDragDx;
                        downY = ev.getY(newIdx);
                    } else {
                        activePointerId = INVALID_POINTER;
                    }
                }
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                int idx = ev.findPointerIndex(activePointerId);
                if (idx >= 0) {
                    float x = ev.getX(idx);
                    float y = ev.getY(idx);
                    if (!dragging && maybeStartDrag(x, y)) {
                        MotionEvent cancel = MotionEvent.obtain(ev);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.onTouchEvent(cancel);
                        cancel.recycle();
                        velocityTracker.addMovement(ev);
                        applyDragVisual(x - downX);
                        return true;
                    }
                    if (dragging) {
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(ev);
                        }
                        applyDragVisual(x - downX);
                        return true;
                    }
                } else if (dragging) {
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP && dragging) {
                int idx = ev.findPointerIndex(activePointerId);
                float dx = idx >= 0 ? ev.getX(idx) - downX : 0f;
                float vx = 0f;
                if (velocityTracker != null) {
                    velocityTracker.addMovement(ev);
                    velocityTracker.computeCurrentVelocity(1000);
                    vx = velocityTracker.getXVelocity(activePointerId);
                }
                resetSwipeState();
                float commitDist = Math.min(
                        M3eComponents.dpF(self.ctx, 72f),
                        Math.max(M3eComponents.dpF(self.ctx, 48f), getWidth() * 0.20f));
                int dir = M3eScheduleScreen.resolveHorizontalSwipeDirection(dx, vx, commitDist, minFlingVel, touchSlop);
                if (dir != 0 && performAgendaSwipe(dir)) {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                } else {
                    springBackBody(true);
                }
                return true;
            } else if (action == MotionEvent.ACTION_CANCEL && dragging) {
                resetSwipeState();
                springBackBody(true);
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetSwipeState();
            }
            return super.onTouchEvent(ev);
        }

        @Override
        protected void onDetachedFromWindow() {
            resetSwipeState();
            springBackBody(false);
            super.onDetachedFromWindow();
        }
    }
}
