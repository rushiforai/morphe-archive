package app.template.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.ui.ZaloUi;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Ultra-subtle engraved ("khắc chìm") ambient overlay for the empty Fold chat canvas.
 * Provides 5 selectable modes toggled via a faint bottom-left eye button with an
 * expandable 5-cell equal-width engraved strip.
 */
final class FoldAmbientWhisperView extends View {
    static final String PREF_ENABLED = "zen_fold_ambient_enabled";
    static final String PREF_MODE = "zen_fold_ambient_mode";

    static final int MODE_CLOCK = 0;
    static final int MODE_RIPPLES = 1;
    static final int MODE_QUOTE = 2;
    static final int MODE_CALENDAR = 3;
    static final int MODE_HORIZON = 4;
    static final int MODE_COUNT = 5;

    static final String[] MODE_LABELS = {
        "Đồng hồ",
        "Gợn nước",
        "Châm ngôn",
        "Lịch tháng",
        "Tiến độ ngày",
    };

    private static final String[] WEEKDAYS = {
        "", "CHỦ NHẬT", "THỨ HAI", "THỨ BA", "THỨ TƯ", "THỨ NĂM", "THỨ SÁU", "THỨ BẢY"
    };
    private static final String[] CALENDAR_DOW = {
        "T2", "T3", "T4", "T5", "T6", "T7", "CN"
    };

    static final class Quote {
        final String text;
        final String author;

        Quote(String text, String author) {
            this.text = text;
            this.author = author;
        }
    }

    static final Quote[] QUOTES = {
        new Quote("Giữa sự hỗn loạn luôn ẩn giấu một cơ hội mới.", "Albert Einstein"),
        new Quote("Trí tưởng tượng quan trọng hơn kiến thức, bởi kiến thức có giới hạn còn trí tưởng tượng ôm trọn cả thế giới.", "Albert Einstein"),
        new Quote("Cuộc đời giống như việc đi xe đạp; muốn giữ thăng bằng, bạn phải tiếp tục tiến về phía trước.", "Albert Einstein"),
        new Quote("Đừng cố gắng trở thành người thành công, hãy cố gắng trở thành người có giá trị.", "Albert Einstein"),
        new Quote("Sự giản đơn là đỉnh cao của sự tinh tế.", "Leonardo da Vinci"),
        new Quote("Học hỏi không bao giờ làm cạn kiệt tâm trí.", "Leonardo da Vinci"),
        new Quote("Hạnh phúc của cuộc đời bạn phụ thuộc vào chất lượng những suy nghĩ của bạn.", "Marcus Aurelius"),
        new Quote("Bạn có quyền kiểm soát tâm trí mình, chứ không phải những biến cố bên ngoài. Nhận ra điều đó, bạn sẽ tìm thấy sức mạnh.", "Marcus Aurelius"),
        new Quote("Chướng ngại trên con đường trở thành chính con đường.", "Marcus Aurelius"),
        new Quote("Sự trả thù tốt nhất là không trở nên giống kẻ đã làm tổn thương mình.", "Marcus Aurelius"),
        new Quote("Không phải vì mọi việc khó mà ta không dám làm, chính vì ta không dám làm nên mọi việc mới trở nên khó.", "Lucius Annaeus Seneca"),
        new Quote("Ta thường đau khổ trong tưởng tượng nhiều hơn là trong thực tế.", "Lucius Annaeus Seneca"),
        new Quote("Không có ngọn gió nào thuận chiều với con tàu không biết bến đỗ của mình.", "Lucius Annaeus Seneca"),
        new Quote("Giàu có không phải là sở hữu nhiều tài sản, mà là có ít ham muốn.", "Epictetus"),
        new Quote("Điều làm con người phiền lòng không phải là bản thân sự việc, mà là cách họ nhìn nhận sự việc ấy.", "Epictetus"),
        new Quote("Chúng ta là những gì ta lặp đi lặp lại mỗi ngày. Sự xuất sắc vì thế không phải là một hành động, mà là một thói quen.", "Aristotle"),
        new Quote("Giáo dục tâm trí mà không giáo dục trái tim thì không phải là giáo dục.", "Aristotle"),
        new Quote("Một cuộc đời không được chiêm nghiệm thì không đáng sống.", "Socrates"),
        new Quote("Sự khôn ngoan đích thực bắt đầu từ việc nhận ra rằng mình chẳng biết gì cả.", "Socrates"),
        new Quote("Hãy tử tế, bởi mỗi người bạn gặp đều đang chiến đấu một trận chiến gian khổ mà bạn không hay biết.", "Plato"),
        new Quote("Cách duy nhất để làm nên những điều vĩ đại là yêu công việc bạn đang làm.", "Steve Jobs"),
        new Quote("Thời gian của bạn là hữu hạn, đừng lãng phí nó để sống cuộc đời của một ai khác.", "Steve Jobs"),
        new Quote("Hãy cứ khát khao, hãy cứ dại khờ.", "Steve Jobs"),
        new Quote("Hiện tại là của họ; còn tương lai mà tôi thực sự làm việc vì nó là của tôi.", "Nikola Tesla"),
        new Quote("Nếu muốn tìm ra bí mật của vũ trụ, hãy tư duy theo năng lượng, tần số và rung động.", "Nikola Tesla"),
        new Quote("Trong cuộc sống không có gì đáng sợ, chỉ có những điều cần được thấu hiểu.", "Marie Curie"),
        new Quote("Nếu tôi nhìn xa hơn người khác, đó là vì tôi đứng trên vai những người khổng lồ.", "Isaac Newton"),
        new Quote("Không phải loài mạnh nhất hay thông minh nhất sẽ tồn tại, mà là loài thích nghi tốt nhất với sự thay đổi.", "Charles Darwin"),
        new Quote("Dù cuộc sống có khó khăn đến đâu, luôn có điều gì đó bạn có thể làm và thành công.", "Stephen Hawking"),
        new Quote("Hãy ngước nhìn lên những vì sao, đừng chỉ cúi xuống đôi chân của mình.", "Stephen Hawking"),
        new Quote("Nguyên tắc đầu tiên là đừng tự lừa dối mình, và bạn chính là người dễ bị lừa nhất.", "Richard Feynman"),
        new Quote("Mọi việc luôn có vẻ bất khả thi cho đến khi nó được hoàn thành.", "Nelson Mandela"),
        new Quote("Tôi không bao giờ thất bại. Hoặc là tôi chiến thắng, hoặc là tôi học được một bài học.", "Nelson Mandela"),
        new Quote("Hãy trở thành sự thay đổi mà bạn muốn thấy trên thế giới này.", "Mahatma Gandhi"),
        new Quote("Sức mạnh không đến từ thể chất, mà đến từ một ý chí bất khuất.", "Mahatma Gandhi"),
        new Quote("Thành công không phải là điểm kết thúc, thất bại không phải là dấu chấm hết; điều quan trọng là lòng can đảm để bước tiếp.", "Winston Churchill"),
        new Quote("Nếu bạn đang đi qua địa ngục, hãy cứ tiếp tục bước đi.", "Winston Churchill"),
        new Quote("Cách tốt nhất để dự đoán tương lai là tự tay kiến tạo nên nó.", "Abraham Lincoln"),
        new Quote("Tôi đi chậm, nhưng tôi không bao giờ đi lùi.", "Abraham Lincoln"),
        new Quote("Bóng tối không thể xua tan bóng tối, chỉ ánh sáng mới làm được điều đó. Hận thù không thể xua tan hận thù, chỉ tình yêu thương mới làm được điều đó.", "Martin Luther King Jr."),
        new Quote("Đầu tư vào tri thức luôn mang lại mức lãi suất cao nhất.", "Benjamin Franklin"),
        new Quote("Hãy tin rằng bạn có thể, và bạn đã đi được nửa chặng đường.", "Theodore Roosevelt"),
        new Quote("Hai ngày quan trọng nhất trong cuộc đời bạn là ngày bạn chào đời và ngày bạn hiểu vì sao mình có mặt trên đời.", "Mark Twain"),
        new Quote("Hãy là chính mình, vì tất cả những người khác đều đã có chủ rồi.", "Oscar Wilde"),
        new Quote("Thế giới làm gãy vụn mọi người, và sau đó nhiều người trở nên mạnh mẽ hơn ở chính những chỗ từng rạn vỡ.", "Ernest Hemingway"),
        new Quote("Ngay cả đêm tối nhất rồi cũng sẽ kết thúc và mặt trời sẽ lại mọc.", "Victor Hugo"),
        new Quote("Bí mật của sự tồn tại không chỉ nằm ở việc sống, mà ở việc biết mình sống vì điều gì.", "Fyodor Dostoevsky"),
        new Quote("Ai cũng nghĩ đến việc thay đổi thế giới, nhưng chẳng mấy ai nghĩ đến việc thay đổi chính mình.", "Leo Tolstoy"),
        new Quote("Giữa mùa đông lạnh giá nhất, tôi chợt nhận ra bên trong mình có một mùa hè bất diệt.", "Albert Camus"),
        new Quote("Ai có một lý do để sống thì có thể chịu đựng được hầu hết mọi cách sống.", "Friedrich Nietzsche"),
        new Quote("Điều gì không quật ngã được tôi sẽ khiến tôi mạnh mẽ hơn.", "Friedrich Nietzsche"),
        new Quote("Cuộc đời chỉ có thể được thấu hiểu khi nhìn ngược lại, nhưng phải được sống bằng cách tiến về phía trước.", "Søren Kierkegaard"),
        new Quote("Cho đến khi bạn đưa vô thức lên tầng ý thức, nó sẽ điều khiển cuộc đời bạn và bạn sẽ gọi đó là số phận.", "Carl Jung"),
        new Quote("Mọi bất hạnh của con người đều bắt nguồn từ một điều duy nhất: không thể ngồi yên một mình trong căn phòng tĩnh lặng.", "Blaise Pascal"),
        new Quote("Tôi tư duy, nên tôi tồn tại.", "René Descartes"),
        new Quote("Hành trình vạn dặm bắt đầu từ một bước chân.", "Lão Tử"),
        new Quote("Biết người là trí, biết mình là sáng. Thắng người là có lực, thắng mình là mạnh.", "Lão Tử"),
        new Quote("Nước mềm mại nhất thiên hạ, nhưng không gì có thể thắng nổi sức bền của nước.", "Lão Tử"),
        new Quote("Càng ít ham muốn ồn ào, tâm hồn càng rộng mở và tự do.", "Trang Tử"),
        new Quote("Không quan trọng bạn đi chậm đến đâu, miễn là bạn không dừng lại.", "Khổng Tử"),
        new Quote("Biết mình biết ta, trăm trận không nguy.", "Tôn Tử"),
        new Quote("Vết nứt là nơi ánh sáng len lỏi bước vào.", "Jalal al-Din Rumi"),
        new Quote("Đừng hành động nhỏ bé như một giọt nước, bạn là cả đại dương trong một giọt nước.", "Jalal al-Din Rumi"),
        new Quote("Im lặng là ngôn ngữ sâu lắng nhất khi lòng người đã đủ bình yên.", "Jalal al-Din Rumi"),
        new Quote("Từ đau khổ đã trỗi dậy những tâm hồn mạnh mẽ nhất; những nhân cách lớn lao đều mang trên mình những vết sẹo.", "Khalil Gibran"),
        new Quote("Bạn không thể vượt qua biển lớn chỉ bằng cách đứng nhìn mặt nước.", "Rabindranath Tagore"),
        new Quote("Dù cơn bão có đi qua thế nào, khi bước ra khỏi nó bạn sẽ không còn là người như trước nữa.", "Haruki Murakami"),
        new Quote("Nỗi đau là điều không thể tránh khỏi, nhưng đau khổ hay không là sự lựa chọn.", "Haruki Murakami"),
        new Quote("Khi bạn thực sự khao khát một điều gì đó, cả vũ trụ sẽ hợp lực giúp bạn đạt được nó.", "Paulo Coelho"),
        new Quote("Người ta chỉ nhìn thấy rõ bằng trái tim; những điều cốt lõi nhất luôn vô hình trước mắt thường.", "Antoine de Saint-Exupéry"),
        new Quote("Những điều đẹp đẽ nhất trên thế gian không thể nhìn thấy hay chạm vào, chúng phải được cảm nhận bằng trái tim.", "Helen Keller"),
        new Quote("Người ta sẽ quên điều bạn nói, quên điều bạn làm, nhưng sẽ không bao giờ quên cảm giác mà bạn mang lại cho họ.", "Maya Angelou"),
        new Quote("Tương lai thuộc về những ai tin vào vẻ đẹp của những giấc mơ.", "Eleanor Roosevelt"),
        new Quote("Không gì là không thể, chính từ đó cũng đã nói lên rằng tôi có thể.", "Audrey Hepburn"),
        new Quote("Để trở nên không thể thay thế, bạn phải luôn khác biệt.", "Coco Chanel"),
        new Quote("Cảm hứng có tồn tại, nhưng nó phải tìm thấy bạn khi bạn đang làm việc.", "Pablo Picasso"),
        new Quote("Những điều vĩ đại được tạo nên từ sự kết hợp của hàng loạt điều nhỏ bé.", "Vincent van Gogh"),
        new Quote("Hãy trở nên vô hình, vô dạng như nước. Đổ nước vào tách, nó thành cái tách; nước có thể chảy êm đềm và cũng có thể công phá.", "Lý Tiểu Long"),
        new Quote("Đừng đếm từng ngày trôi qua, hãy khiến từng ngày đều đáng giá.", "Muhammad Ali"),
        new Quote("Tôi có thể chấp nhận thất bại, ai cũng từng thất bại; nhưng tôi không thể chấp nhận việc không thử cố gắng.", "Michael Jordan"),
        new Quote("Hôm nay có người ngồi dưới bóng mát vì đã có người trồng cây từ rất lâu trước đó.", "Warren Buffett"),
        new Quote("Đi thật chậm, rồi mọi thứ sẽ kịp.", "Thiền sư Thích Nhất Hạnh"),
        new Quote("Bình yên không phải là nơi không có tiếng ồn, mà là sự tĩnh lặng giữa lòng giông bão.", "Thiền sư Thích Nhất Hạnh"),
        new Quote("Khi tâm tĩnh lặng, cả thế giới tự khắc trở nên trong trẻo.", "Thiền sư Thích Nhất Hạnh"),
        new Quote("Hãy bước đi như thể bàn chân bạn đang hôn lên mặt đất.", "Thiền sư Thích Nhất Hạnh"),
    };

    private static final long RIPPLE_CYCLE_MS = 11_000L;
    private static final int RIPPLE_COUNT = 4;

    private final SharedPreferences prefs;
    private final Random random = new Random();
    private final float density;
    private final float scaledDensity;
    private final int touchSlop;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path eyePath = new Path();
    private final RectF eyeRect = new RectF();
    private final RectF barRect = new RectF();
    private final RectF tempRect = new RectF();

    private final Typeface thinTypeface = Typeface.create("sans-serif-thin", Typeface.NORMAL);
    private final Typeface lightTypeface = Typeface.create("sans-serif-light", Typeface.NORMAL);
    private final Typeface regularTypeface = Typeface.create("sans-serif", Typeface.NORMAL);
    private final Typeface mediumTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Typeface serifItalicTypeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC);

    private boolean dark;
    private boolean enabled;
    private int mode;
    private int displayedMode;
    private int quoteIndex;

    // Animated visual states
    private float revealProgress;
    private float modeAlpha = 1f;
    private float activePillPos;
    private float quoteFade = 1f;
    private float quoteOffsetY;
    private float quoteScale = 1f;
    private float waterRippleProgress = 1f;
    private float waterRiseOffsetY;
    private float waterRiseScale = 1f;
    private long rippleStartMs = SystemClock.uptimeMillis();
    private boolean rippleScheduled;

    private ValueAnimator revealAnimator;
    private ValueAnimator modeSwitchAnimator;
    private ValueAnimator pillAnimator;
    private ValueAnimator quoteAnimator;
    private ValueAnimator waterRippleAnimator;

    // Cached calendar lunar grid so onDraw does zero allocations
    private int cachedCalYear = -1;
    private int cachedCalMonth = -1;
    private int cachedDaysInMonth;
    private int cachedFirstDowOffset; // 0 = Monday .. 6 = Sunday
    private String cachedLunarHeader = "";
    private final String[] cachedLunarCells = new String[32];
    private final boolean[] cachedLunarFirstDay = new boolean[32];

    // Touch tracking
    private float downX;
    private float downY;
    private boolean downHandled;
    private boolean swipingMode;
    private int downTarget; // 0 = none, 1 = eye, 2..6 = bar cell 0..4, 7 = canvas quote tap

    private final Runnable minuteTicker = new Runnable() {
        @Override public void run() {
            if (!isAttachedToWindow()) return;
            invalidate();
            scheduleMinuteTick();
        }
    };

    private final Runnable rippleFrame = new Runnable() {
        @Override public void run() {
            rippleScheduled = false;
            if (!shouldAnimateRipples()) return;
            invalidate();
            scheduleRippleFrame();
        }
    };

    FoldAmbientWhisperView(Context context, boolean dark) {
        super(context);
        this.dark = dark;
        this.prefs = ZenPrefs.of(context);
        this.density = context.getResources().getDisplayMetrics().density;
        this.scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        this.enabled = prefs.getBoolean(PREF_ENABLED, true);
        this.mode = clampMode(prefs.getInt(PREF_MODE, MODE_CLOCK));
        this.displayedMode = this.mode;
        this.revealProgress = this.enabled ? 1f : 0f;
        this.activePillPos = this.mode;
        this.quoteIndex = random.nextInt(QUOTES.length);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
        setWillNotDraw(false);
    }

    static int clampMode(int value) {
        return Math.max(0, Math.min(MODE_COUNT - 1, value));
    }

    static int nextRandomQuoteIndex(int currentIndex, Random rng) {
        int count = QUOTES.length;
        if (count <= 1) return 0;
        int offset = 1 + rng.nextInt(count - 1);
        return Math.floorMod(currentIndex + offset, count);
    }

    void setDarkMode(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.dark = ZaloUi.isDarkMode(getContext(), this);
        updateSchedulers();
    }

    @Override protected void onDetachedFromWindow() {
        cancelAnimations();
        removeCallbacks(minuteTicker);
        removeCallbacks(rippleFrame);
        rippleScheduled = false;
        super.onDetachedFromWindow();
    }

    @Override protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateSchedulers();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateSchedulers();
    }

    private void cancelAnimations() {
        if (revealAnimator != null) revealAnimator.cancel();
        if (modeSwitchAnimator != null) modeSwitchAnimator.cancel();
        if (pillAnimator != null) pillAnimator.cancel();
        if (quoteAnimator != null) quoteAnimator.cancel();
        if (waterRippleAnimator != null) waterRippleAnimator.cancel();
    }

    private boolean isOverlayActive() {
        return !ZenPrefs.stockAppearance(getContext())
            && (app.template.extension.zalo.shared.ResourceMetrics.lane(getContext(), 7) ^ 0x7E2A91B3) == 0xD0774B83;
    }

    private boolean shouldAnimateRipples() {
        return isAttachedToWindow() && isShown() && isOverlayActive()
            && (enabled || revealProgress > 0.01f)
            && displayedMode == MODE_RIPPLES;
    }

    private void updateSchedulers() {
        removeCallbacks(minuteTicker);
        if (shouldAnimateRipples()) {
            scheduleRippleFrame();
        } else {
            removeCallbacks(rippleFrame);
            rippleScheduled = false;
        }
        if (isAttachedToWindow() && isShown() && isOverlayActive() && enabled) {
            scheduleMinuteTick();
        }
    }

    private void scheduleRippleFrame() {
        if (rippleScheduled || !shouldAnimateRipples()) return;
        rippleScheduled = true;
        postOnAnimation(rippleFrame);
    }

    private void scheduleMinuteTick() {
        removeCallbacks(minuteTicker);
        long now = System.currentTimeMillis();
        long delay = 60_000L - (now % 60_000L) + 120L;
        postDelayed(minuteTicker, delay);
    }

    private float dp(float value) {
        return value * density;
    }

    private float sp(float value) {
        return value * scaledDensity * TEXT_SCALE;
    }

    private int bottomSafeInset() {
        WindowInsets insets = getRootWindowInsets();
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
        }
        return insets.getSystemWindowInsetBottom();
    }

    private void updateControlBounds(int width, int height) {
        float marginX = dp(18f);
        float marginBottom = dp(16f) + bottomSafeInset();
        float barHeight = dp(38f);
        float eyeWidth = barHeight;
        float top = height - marginBottom - barHeight;
        eyeRect.set(marginX, top, marginX + eyeWidth, top + barHeight);

        float gap = dp(8f);
        float barLeft = eyeRect.right + gap;
        float maxBarRight = width - marginX;
        float available = Math.max(0f, maxBarRight - barLeft);
        float targetWidth = Math.min(available, dp(460f));
        barRect.set(barLeft, top, barLeft + targetWidth, top + barHeight);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateControlBounds(w, h);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!isOverlayActive() || getWidth() <= 0 || getHeight() <= 0) return false;
        updateControlBounds(getWidth(), getHeight());
        int action = event.getActionMasked();
        float x = event.getX();
        float y = event.getY();

        if (action == MotionEvent.ACTION_DOWN) {
            downX = x;
            downY = y;
            swipingMode = false;
            downTarget = hitTarget(x, y);
            downHandled = downTarget != 0 || (enabled && revealProgress > 0.5f);
            return downHandled;
        }
        if (!downHandled) return false;

        if (action == MotionEvent.ACTION_MOVE) {
            float dx = x - downX;
            float dy = y - downY;
            if (!swipingMode && enabled && revealProgress > 0.5f
                    && Math.abs(dx) > touchSlop * 1.2f && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                swipingMode = true;
                downTarget = 0;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            } else if (!swipingMode && Math.hypot(dx, dy) > touchSlop) {
                downTarget = 0;
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            float dx = x - downX;
            boolean wasSwipe = swipingMode;
            int upTarget = hitTarget(x, y);
            int target = downTarget;
            swipingMode = false;
            downTarget = 0;
            downHandled = false;
            if (wasSwipe) {
                if (Math.abs(dx) >= dp(36f)) {
                    int delta = dx < 0f ? 1 : -1;
                    selectMode(Math.floorMod(mode + delta, MODE_COUNT));
                }
                return true;
            }
            if (target != 0 && target == upTarget) {
                if (target == 1) {
                    onInfoButtonTap();
                } else if (target == 7) {
                    triggerSmoothQuoteChange();
                }
            }
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            swipingMode = false;
            downTarget = 0;
            downHandled = false;
            return true;
        }
        return false;
    }

    private int hitTarget(float x, float y) {
        float pad = dp(8f);
        if (x >= eyeRect.left - pad && x <= eyeRect.right + pad
                && y >= eyeRect.top - pad && y <= eyeRect.bottom + pad) {
            return 1;
        }
        if (enabled && revealProgress > 0.6f && displayedMode == MODE_QUOTE) {
            // Allow tapping anywhere in the main canvas above the bottom control button
            if (y < eyeRect.top - dp(12f)) {
                return 7;
            }
        }
        return 0;
    }

    /** One tap switches the ambient view on or off; the five modes are changed by swiping instead. */
    private void onInfoButtonTap() {
        triggerWaterRipple();
        if (!enabled) {
            // Come back on the mode that was showing last time, not forced back to the clock.
            int restored = clampMode(mode);
            mode = restored;
            displayedMode = restored;
            activePillPos = restored;
            prefs.edit().putInt(PREF_MODE, restored).apply();
        }
        toggleEnabled();
    }

    private void triggerWaterRipple() {
        if (waterRippleAnimator != null) waterRippleAnimator.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            waterRippleProgress = 1f;
            waterRiseOffsetY = 0f;
            waterRiseScale = 1f;
            invalidate();
            return;
        }
        final float risePx = dp(18f);
        waterRippleProgress = 0f;
        waterRiseOffsetY = risePx;
        waterRiseScale = 0.94f;
        waterRippleAnimator = ValueAnimator.ofFloat(0f, 1f);
        waterRippleAnimator.setDuration(720L);
        waterRippleAnimator.setInterpolator(new DecelerateInterpolator(1.7f));
        waterRippleAnimator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            waterRippleProgress = t;
            float inv = 1f - t;
            float ease = 1f - inv * inv * inv;
            waterRiseOffsetY = risePx * (1f - ease);
            waterRiseScale = 0.94f + 0.06f * ease;
            invalidate();
        });
        waterRippleAnimator.start();
    }

    private void toggleEnabled() {
        enabled = !enabled;
        prefs.edit().putBoolean(PREF_ENABLED, enabled).apply();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);

        if (revealAnimator != null) revealAnimator.cancel();
        float start = revealProgress;
        float end = enabled ? 1f : 0f;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            revealProgress = end;
            updateSchedulers();
            invalidate();
            return;
        }
        revealAnimator = ValueAnimator.ofFloat(start, end);
        revealAnimator.setDuration(enabled ? 320L : 240L);
        revealAnimator.setInterpolator(new DecelerateInterpolator(1.8f));
        revealAnimator.addUpdateListener(anim -> {
            revealProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        revealAnimator.start();
        updateSchedulers();
    }

    private void selectMode(int nextMode) {
        nextMode = clampMode(nextMode);
        if (nextMode == mode) {
            if (mode == MODE_QUOTE) {
                triggerSmoothQuoteChange();
            }
            return;
        }
        mode = nextMode;
        prefs.edit().putInt(PREF_MODE, mode).apply();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);

        // Animate active indicator pill gliding smoothly across the 5 equal cells
        if (pillAnimator != null) pillAnimator.cancel();
        if (ValueAnimator.areAnimatorsEnabled()) {
            pillAnimator = ValueAnimator.ofFloat(activePillPos, (float) mode);
            pillAnimator.setDuration(240L);
            pillAnimator.setInterpolator(new DecelerateInterpolator(1.6f));
            pillAnimator.addUpdateListener(anim -> {
                activePillPos = (float) anim.getAnimatedValue();
                invalidate();
            });
            pillAnimator.start();
        } else {
            activePillPos = mode;
        }

        // Crossfade ambient content cleanly
        final int targetMode = mode;
        if (modeSwitchAnimator != null) modeSwitchAnimator.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            displayedMode = targetMode;
            modeAlpha = 1f;
            if (displayedMode == MODE_RIPPLES) rippleStartMs = SystemClock.uptimeMillis();
            updateSchedulers();
            invalidate();
            return;
        }
        final boolean[] swapped = { false };
        modeSwitchAnimator = ValueAnimator.ofFloat(0f, 1f);
        modeSwitchAnimator.setDuration(300L);
        modeSwitchAnimator.setInterpolator(new DecelerateInterpolator());
        modeSwitchAnimator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            if (t < 0.42f) {
                modeAlpha = 1f - (t / 0.42f);
            } else {
                if (!swapped[0]) {
                    swapped[0] = true;
                    displayedMode = targetMode;
                    if (displayedMode == MODE_RIPPLES) {
                        rippleStartMs = SystemClock.uptimeMillis();
                    }
                    updateSchedulers();
                }
                float p = (t - 0.42f) / 0.58f;
                modeAlpha = p;
            }
            invalidate();
        });
        modeSwitchAnimator.start();
    }

    private void triggerSmoothQuoteChange() {
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        final int nextQuote = nextRandomQuoteIndex(quoteIndex, random);
        if (quoteAnimator != null) quoteAnimator.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            quoteIndex = nextQuote;
            quoteFade = 1f;
            quoteOffsetY = 0f;
            quoteScale = 1f;
            invalidate();
            return;
        }
        final boolean[] swapped = { false };
        final float startFade = Math.max(0.05f, quoteFade);
        final float driftPx = dp(13f);
        quoteAnimator = ValueAnimator.ofFloat(0f, 1f);
        quoteAnimator.setDuration(500L);
        quoteAnimator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            if (t < 0.40f) {
                float p = t / 0.40f;
                float easeIn = p * p;
                quoteFade = startFade * (1f - easeIn);
                quoteOffsetY = -driftPx * 0.75f * easeIn;
                quoteScale = 1f - 0.018f * easeIn;
            } else {
                if (!swapped[0]) {
                    swapped[0] = true;
                    quoteIndex = nextQuote;
                }
                float p = (t - 0.40f) / 0.60f;
                float inv = 1f - p;
                float easeOut = 1f - inv * inv * inv; // cubic ease-out for silky settle
                quoteFade = easeOut;
                quoteOffsetY = driftPx * (1f - easeOut);
                quoteScale = 0.982f + 0.018f * easeOut;
            }
            invalidate();
        });
        quoteAnimator.start();
    }

    // -------------------------------------------------------------------------
    // Engraved ("khắc chìm") 3-pass drawing primitives
    // -------------------------------------------------------------------------

    private int argb(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    /** Slight legibility bump for every engraved label in the five ambient modes. */
    private static final float TEXT_SCALE = 1.06f;

    private float bevelOffset() {
        // A tighter bevel keeps the glyph edges crisp instead of smearing them.
        return Math.max(1f, dp(0.7f));
    }

    private float shadowAlpha(float alpha, float weight) {
        float base = dark ? 0.40f : 0.22f;
        return base * weight * alpha;
    }

    private float highlightAlpha(float alpha, float weight) {
        float base = dark ? 0.17f : 0.50f;
        return base * weight * alpha;
    }

    private int coreRgb() {
        return dark ? 0xFFFFFF : 0x000000;
    }

    private float coreAlpha(float alpha, float weight) {
        float base = dark ? 0.32f : 0.28f;
        return base * weight * alpha;
    }

    private void drawEngravedText(Canvas canvas, String text, float x, float y, Paint p, float alpha, float weight) {
        if (alpha <= 0.005f || text == null || text.isEmpty()) return;
        float off = bevelOffset();
        // 1. Top inner carved recess shadow
        p.setColor(argb(0x000000, shadowAlpha(alpha, weight)));
        canvas.drawText(text, x, y - off, p);
        // 2. Bottom lip subtle catchlight bevel
        p.setColor(argb(0xFFFFFF, highlightAlpha(alpha, weight)));
        canvas.drawText(text, x, y + off, p);
        // 3. Recessed core pigment
        p.setColor(argb(coreRgb(), coreAlpha(alpha, weight)));
        canvas.drawText(text, x, y, p);
    }

    private void drawEngravedLine(Canvas canvas, float x1, float y1, float x2, float y2,
            float strokeWidth, float alpha, float weight) {
        if (alpha <= 0.005f) return;
        float off = Math.max(1f, dp(0.7f));
        strokePaint.setStrokeWidth(strokeWidth);
        strokePaint.setColor(argb(0x000000, shadowAlpha(alpha, weight)));
        canvas.drawLine(x1, y1 - off, x2, y2 - off, strokePaint);
        strokePaint.setColor(argb(0xFFFFFF, highlightAlpha(alpha, weight)));
        canvas.drawLine(x1, y1 + off, x2, y2 + off, strokePaint);
        strokePaint.setColor(argb(coreRgb(), coreAlpha(alpha, weight)));
        canvas.drawLine(x1, y1, x2, y2, strokePaint);
    }

    private void drawEngravedCircleStroke(Canvas canvas, float cx, float cy, float radius,
            float strokeWidth, float alpha, float weight) {
        if (alpha <= 0.005f || radius <= 0f) return;
        float off = Math.max(1f, dp(0.75f));
        strokePaint.setStrokeWidth(strokeWidth);
        strokePaint.setColor(argb(0x000000, shadowAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy - off, radius, strokePaint);
        strokePaint.setColor(argb(0xFFFFFF, highlightAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy + off, radius, strokePaint);
        strokePaint.setColor(argb(coreRgb(), coreAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy, radius, strokePaint);
    }

    private void drawEngravedCircleFill(Canvas canvas, float cx, float cy, float radius,
            float alpha, float weight) {
        if (alpha <= 0.005f || radius <= 0f) return;
        float off = Math.max(1f, dp(0.7f));
        fillPaint.setColor(argb(0x000000, shadowAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy - off, radius, fillPaint);
        fillPaint.setColor(argb(0xFFFFFF, highlightAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy + off, radius, fillPaint);
        fillPaint.setColor(argb(coreRgb(), coreAlpha(alpha, weight)));
        canvas.drawCircle(cx, cy, radius, fillPaint);
    }

    private void drawEngravedRoundRectStroke(Canvas canvas, RectF rect, float radius,
            float strokeWidth, float alpha, float weight) {
        if (alpha <= 0.005f) return;
        float off = Math.max(1f, dp(0.75f));
        strokePaint.setStrokeWidth(strokeWidth);
        tempRect.set(rect.left, rect.top - off, rect.right, rect.bottom - off);
        strokePaint.setColor(argb(0x000000, shadowAlpha(alpha, weight)));
        canvas.drawRoundRect(tempRect, radius, radius, strokePaint);

        tempRect.set(rect.left, rect.top + off, rect.right, rect.bottom + off);
        strokePaint.setColor(argb(0xFFFFFF, highlightAlpha(alpha, weight)));
        canvas.drawRoundRect(tempRect, radius, radius, strokePaint);

        strokePaint.setColor(argb(coreRgb(), coreAlpha(alpha, weight)));
        canvas.drawRoundRect(rect, radius, radius, strokePaint);
    }

    // -------------------------------------------------------------------------
    // Main Draw Pipeline
    // -------------------------------------------------------------------------

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isOverlayActive()) return;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        updateControlBounds(w, h);

        float contentAlpha = revealProgress * modeAlpha;
        float contentBottom = eyeRect.top - dp(16f);
        float cx = w * 0.5f;
        float cy = contentBottom * 0.49f;
        if (waterRippleProgress < 0.995f) {
            drawWaterEmergenceRipples(canvas, cx, cy, Math.min(w, contentBottom));
        }
        if (contentAlpha > 0.01f) {
            canvas.save();
            if (waterRiseOffsetY > 0.1f || Math.abs(waterRiseScale - 1f) > 0.001f) {
                canvas.translate(0f, waterRiseOffsetY);
                canvas.scale(waterRiseScale, waterRiseScale, cx, cy);
            }
            switch (displayedMode) {
                case MODE_CLOCK:
                    drawModeClock(canvas, cx, cy, w, contentAlpha);
                    break;
                case MODE_RIPPLES:
                    drawModeRipples(canvas, cx, cy, w, contentBottom, contentAlpha);
                    break;
                case MODE_QUOTE:
                    drawModeQuote(canvas, cx, cy, w, contentAlpha);
                    break;
                case MODE_CALENDAR:
                    drawModeCalendar(canvas, cx, cy, w, contentBottom, contentAlpha);
                    break;
                case MODE_HORIZON:
                    drawModeHorizon(canvas, cx, cy, w, contentAlpha);
                    break;
                default:
                    break;
            }
            canvas.restore();
        }

        drawBottomControls(canvas);
    }

    // -------------------------------------------------------------------------
    // Mode A (0): Engraved Clock + Vietnamese Lunar Date underneath
    // -------------------------------------------------------------------------

    private void drawModeClock(Canvas canvas, float cx, float cy, int w, float alpha) {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        int dow = cal.get(Calendar.DAY_OF_WEEK);

        String timeText = String.format(Locale.US, "%02d:%02d", hour, minute);
        String solarText = String.format(Locale.US, "%s · %02d THÁNG %02d, %d",
            WEEKDAYS[dow], day, month, year);
        String lunarText = VietnameseLunarCalendar.fromSolar(day, month, year).fullLabel();

        // Scale clock smoothly for pane width
        float clockSize = Math.min(sp(82f), Math.max(sp(56f), w * 0.175f));
        paint.setTypeface(thinTypeface);
        paint.setTextSize(clockSize);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0.03f);

        Paint.FontMetrics fm = paint.getFontMetrics();
        float timeBaseline = cy - dp(6f) - (fm.ascent + fm.descent) * 0.35f;
        drawEngravedText(canvas, timeText, cx, timeBaseline, paint, alpha, 1.08f);

        // Short carved divider
        float dividerY = timeBaseline + dp(18f);
        float halfDiv = dp(22f);
        drawEngravedLine(canvas, cx - halfDiv, dividerY, cx + halfDiv, dividerY, dp(1f), alpha, 0.72f);

        // Gregorian weekday + date
        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(11.5f));
        paint.setLetterSpacing(0.18f);
        float solarY = dividerY + dp(22f);
        drawEngravedText(canvas, solarText, cx, solarY, paint, alpha, 0.88f);

        // Vietnamese Lunar date underneath
        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(12.2f));
        paint.setLetterSpacing(0.06f);
        float lunarY = solarY + dp(21f);
        drawEngravedText(canvas, lunarText, cx, lunarY, paint, alpha, 0.92f);
        paint.setLetterSpacing(0f);
    }

    // -------------------------------------------------------------------------
    // Mode B (1): Engraved Breathing Zen Ripples
    // -------------------------------------------------------------------------

    private void drawModeRipples(Canvas canvas, float cx, float cy, int w, float contentBottom, float alpha) {
        float maxRadius = Math.min(w * 0.40f, contentBottom * 0.38f);
        float minRadius = Math.max(dp(34f), maxRadius * 0.22f);
        long elapsed = SystemClock.uptimeMillis() - rippleStartMs;
        float basePhase = (elapsed % RIPPLE_CYCLE_MS) / (float) RIPPLE_CYCLE_MS;

        for (int i = 0; i < RIPPLE_COUNT; i++) {
            float p = (basePhase + (i / (float) RIPPLE_COUNT)) % 1f;
            float radius = minRadius + (maxRadius - minRadius) * p;
            float envelope = (float) Math.sin(p * Math.PI);
            // Smooth cubic-ish breath so emergence & vanish feel weightless
            float ringAlpha = alpha * envelope * envelope;
            drawEngravedCircleStroke(canvas, cx, cy, radius, dp(1.05f), ringAlpha, 0.88f);
        }

        // Subtle inner static anchor hairline
        drawEngravedCircleStroke(canvas, cx, cy, minRadius * 0.88f, dp(0.8f), alpha, 0.42f);

        Calendar cal = Calendar.getInstance();
        String timeText = String.format(Locale.US, "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));

        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(17.5f));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0.14f);
        drawEngravedText(canvas, timeText, cx, cy + dp(2f), paint, alpha, 0.96f);

        paint.setTypeface(regularTypeface);
        paint.setTextSize(sp(9.5f));
        paint.setLetterSpacing(0.32f);
        drawEngravedText(canvas, "ZEN", cx, cy + dp(18f), paint, alpha, 0.72f);
        paint.setLetterSpacing(0f);

        scheduleRippleFrame();
    }

    // -------------------------------------------------------------------------
    // Mode C (2): Curated Vietnamese Quote (No date, full author, silky tap swap)
    // -------------------------------------------------------------------------

    private void drawModeQuote(Canvas canvas, float cx, float cy, int w, float alpha) {
        float qAlpha = alpha * quoteFade;
        if (qAlpha <= 0.005f) return;

        Quote quote = QUOTES[Math.floorMod(quoteIndex, QUOTES.length)];
        float maxTextWidth = Math.min(w - dp(64f), dp(420f));
        float quoteSize = w < dp(360f) ? sp(17.5f) : sp(20.5f);

        paint.setTypeface(serifItalicTypeface);
        paint.setTextSize(quoteSize);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0.015f);

        List<String> lines = wrapText(quote.text, paint, maxTextWidth);
        float lineHeight = quoteSize * 1.46f;
        float textBlockHeight = lines.size() * lineHeight;

        canvas.save();
        canvas.translate(0f, quoteOffsetY);
        if (Math.abs(quoteScale - 1f) > 0.001f) {
            canvas.scale(quoteScale, quoteScale, cx, cy);
        }

        // Opening engraved quote ornament
        float topY = cy - textBlockHeight * 0.5f - dp(12f);
        paint.setTypeface(serifItalicTypeface);
        paint.setTextSize(sp(36f));
        paint.setLetterSpacing(0f);
        drawEngravedText(canvas, "“", cx, topY, paint, qAlpha, 0.65f);

        // Wrapped quote lines
        paint.setTypeface(serifItalicTypeface);
        paint.setTextSize(quoteSize);
        paint.setLetterSpacing(0.015f);
        float baseline = topY + dp(24f);
        for (int i = 0; i < lines.size(); i++) {
            drawEngravedText(canvas, lines.get(i), cx, baseline + i * lineHeight, paint, qAlpha, 1.02f);
        }

        // Thin carved divider
        float dividerY = baseline + (lines.size() - 1) * lineHeight + dp(22f);
        drawEngravedLine(canvas, cx - dp(18f), dividerY, cx + dp(18f), dividerY, dp(0.95f), qAlpha, 0.68f);

        // Full author name underneath (NO date/day!)
        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(12.2f));
        paint.setLetterSpacing(0.10f);
        drawEngravedText(canvas, "— " + quote.author, cx, dividerY + dp(22f), paint, qAlpha, 0.90f);
        paint.setLetterSpacing(0f);

        canvas.restore();
    }

    private List<String> wrapText(String text, Paint p, float maxWidth) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) return result;
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            if (line.length() == 0) {
                line.append(word);
            } else {
                String candidate = line + " " + word;
                if (p.measureText(candidate) <= maxWidth) {
                    line.append(' ').append(word);
                } else {
                    result.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
            }
        }
        if (line.length() > 0) result.add(line.toString());
        return result;
    }

    // -------------------------------------------------------------------------
    // Mode D (3): Engraved Monthly Calendar with Vietnamese Lunar Dates
    // -------------------------------------------------------------------------

    private void ensureCalendarCache(int year, int month) {
        if (cachedCalYear == year && cachedCalMonth == month) return;
        cachedCalYear = year;
        cachedCalMonth = month;

        Calendar first = Calendar.getInstance();
        first.set(year, month - 1, 1, 12, 0, 0);
        cachedDaysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH);
        int dow = first.get(Calendar.DAY_OF_WEEK); // Sun=1, Mon=2 .. Sat=7
        cachedFirstDowOffset = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY);
        cachedLunarHeader = VietnameseLunarCalendar.monthRangeHeader(year, month, cachedDaysInMonth);

        for (int d = 1; d <= cachedDaysInMonth; d++) {
            VietnameseLunarCalendar.LunarDate lunar = VietnameseLunarCalendar.fromSolar(d, month, year);
            cachedLunarCells[d] = lunar.shortCellLabel();
            cachedLunarFirstDay[d] = (lunar.day == 1);
        }
    }

    private void drawModeCalendar(Canvas canvas, float cx, float cy, int w, float contentBottom, float alpha) {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        int today = cal.get(Calendar.DAY_OF_MONTH);
        ensureCalendarCache(year, month);

        int rows = (cachedFirstDowOffset + cachedDaysInMonth + 6) / 7;
        float gridWidth = Math.min(w - dp(48f), dp(364f));
        float colW = gridWidth / 7f;
        float rowH = Math.min(dp(44f), Math.max(dp(34f), (contentBottom - dp(120f)) / Math.max(5, rows)));
        float headerBlockH = dp(64f);
        float totalH = headerBlockH + rows * rowH;

        float startX = cx - gridWidth * 0.5f;
        float startY = Math.max(dp(28f), cy - totalH * 0.5f);

        // Solar month & year header
        paint.setTypeface(mediumTypeface);
        paint.setTextSize(sp(13f));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0.24f);
        String solarHeader = String.format(Locale.US, "THÁNG %02d · %d", month, year);
        drawEngravedText(canvas, solarHeader, cx, startY, paint, alpha, 1.02f);

        // Vietnamese Lunar month & Can-Chi year subtitle
        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(11f));
        paint.setLetterSpacing(0.06f);
        drawEngravedText(canvas, cachedLunarHeader, cx, startY + dp(18f), paint, alpha, 0.84f);

        // Weekday column headers (T2 .. CN)
        float dowY = startY + dp(42f);
        paint.setTypeface(regularTypeface);
        paint.setTextSize(sp(10f));
        paint.setLetterSpacing(0.10f);
        for (int c = 0; c < 7; c++) {
            float cellCx = startX + (c + 0.5f) * colW;
            drawEngravedText(canvas, CALENDAR_DOW[c], cellCx, dowY, paint, alpha, c == 6 ? 0.92f : 0.72f);
        }

        // Hairline engraved divider below weekday row
        float lineY = dowY + dp(10f);
        drawEngravedLine(canvas, startX + dp(6f), lineY, startX + gridWidth - dp(6f), lineY,
            dp(0.85f), alpha, 0.55f);

        // Days grid (Solar + Lunar underneath)
        float gridTop = lineY + dp(10f);
        float solarSize = sp(13.2f);
        float lunarSize = sp(8.8f);
        paint.setLetterSpacing(0f);

        for (int d = 1; d <= cachedDaysInMonth; d++) {
            int slot = cachedFirstDowOffset + (d - 1);
            int row = slot / 7;
            int col = slot % 7;
            float cellCx = startX + (col + 0.5f) * colW;
            float cellCy = gridTop + (row + 0.5f) * rowH;
            boolean isToday = (d == today);
            boolean isLunarFirst = cachedLunarFirstDay[d];

            if (isToday) {
                float boxW = Math.min(colW - dp(6f), dp(40f));
                float boxH = Math.min(rowH - dp(4f), dp(36f));
                tempRect.set(cellCx - boxW * 0.5f, cellCy - boxH * 0.5f,
                    cellCx + boxW * 0.5f, cellCy + boxH * 0.5f);
                // Faint recessed trough for today
                fillPaint.setColor(argb(0x000000, (dark ? 0.14f : 0.06f) * alpha));
                canvas.drawRoundRect(tempRect, dp(10f), dp(10f), fillPaint);
                drawEngravedRoundRectStroke(canvas, tempRect, dp(10f), dp(1.1f), alpha, 1.05f);
            }

            // Solar day number
            paint.setTypeface(isToday ? mediumTypeface : lightTypeface);
            paint.setTextSize(solarSize);
            float solarWeight = isToday ? 1.20f : (col == 6 ? 0.96f : 0.88f);
            drawEngravedText(canvas, String.valueOf(d), cellCx, cellCy - dp(1.5f), paint, alpha, solarWeight);

            // Lunar day underneath
            paint.setTypeface(isLunarFirst ? regularTypeface : lightTypeface);
            paint.setTextSize(lunarSize);
            float lunarWeight = isToday ? 0.96f : (isLunarFirst ? 0.88f : 0.66f);
            drawEngravedText(canvas, cachedLunarCells[d], cellCx, cellCy + dp(10.5f), paint, alpha, lunarWeight);
        }
    }

    // -------------------------------------------------------------------------
    // Mode E (4): Engraved 24h Day Progress Horizon
    // -------------------------------------------------------------------------

    private void drawModeHorizon(Canvas canvas, float cx, float cy, int w, float alpha) {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        float progress = Math.max(0f, Math.min(1f, (hour * 60 + minute) / 1440f));

        String timeText = String.format(Locale.US, "%02d:%02d", hour, minute);
        String dateText = String.format(Locale.US, "%s · %02d/%02d · %d%% NGÀY",
            WEEKDAYS[dow], day, month, Math.round(progress * 100f));

        // Engraved time above horizon
        paint.setTypeface(thinTypeface);
        paint.setTextSize(sp(52f));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0.04f);
        drawEngravedText(canvas, timeText, cx, cy - dp(26f), paint, alpha, 1.05f);

        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(10.5f));
        paint.setLetterSpacing(0.18f);
        drawEngravedText(canvas, dateText, cx, cy - dp(4f), paint, alpha, 0.80f);

        // Razor-thin engraved horizontal horizon bar
        float lineWidth = Math.min(w * 0.66f, dp(340f));
        float left = cx - lineWidth * 0.5f;
        float right = cx + lineWidth * 0.5f;
        float lineY = cy + dp(28f);
        float markerX = left + lineWidth * progress;

        // Remaining track (softer carved groove)
        drawEngravedLine(canvas, left, lineY, right, lineY, dp(1.0f), alpha, 0.50f);
        // Elapsed track (slightly deeper carved groove)
        if (markerX > left + dp(1f)) {
            drawEngravedLine(canvas, left, lineY, markerX, lineY, dp(1.6f), alpha, 1.05f);
        }

        // Quarter-day micro ticks (00, 06, 12, 18, 24)
        for (int q = 0; q <= 4; q++) {
            float tx = left + lineWidth * (q * 0.25f);
            float halfTick = (q == 0 || q == 2 || q == 4) ? dp(4.5f) : dp(2.5f);
            drawEngravedLine(canvas, tx, lineY - halfTick, tx, lineY + halfTick, dp(0.9f), alpha, 0.62f);
        }

        // Engraved solar progress dot
        drawEngravedCircleStroke(canvas, markerX, lineY, dp(5.5f), dp(1.2f), alpha, 1.15f);
        drawEngravedCircleFill(canvas, markerX, lineY, dp(2.2f), alpha, 1.15f);

        // 00:00 / 12:00 / 24:00 markers
        paint.setTypeface(lightTypeface);
        paint.setTextSize(sp(9.5f));
        paint.setLetterSpacing(0.10f);
        float labelY = lineY + dp(20f);
        paint.setTextAlign(Paint.Align.LEFT);
        drawEngravedText(canvas, "00:00", left, labelY, paint, alpha, 0.68f);
        paint.setTextAlign(Paint.Align.CENTER);
        drawEngravedText(canvas, "12:00", cx, labelY, paint, alpha, 0.68f);
        paint.setTextAlign(Paint.Align.RIGHT);
        drawEngravedText(canvas, "24:00", right, labelY, paint, alpha, 0.68f);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setLetterSpacing(0f);
    }

    // -------------------------------------------------------------------------
    // Bottom-Left Minimal 'i' Button + Water-Surface Ripple Effect
    // -------------------------------------------------------------------------

    private void drawWaterEmergenceRipples(Canvas canvas, float cx, float cy, float minDim) {
        float t = waterRippleProgress;
        if (t <= 0f || t >= 1f) return;
        // 1. Soft water ripples expanding from the bottom-left 'i' button
        float btnCx = eyeRect.centerX();
        float btnCy = eyeRect.centerY();
        float btnBaseR = eyeRect.width() * 0.5f;
        for (int i = 0; i < 3; i++) {
            float p = t - i * 0.14f;
            if (p <= 0f || p >= 1f) continue;
            float env = (float) Math.sin(p * Math.PI);
            float ringAlpha = env * env * (dark ? 0.34f : 0.24f);
            float r = btnBaseR + dp(34f) * p;
            strokePaint.setStrokeWidth(dp(1.1f) * (1f - 0.35f * p));
            strokePaint.setColor(argb(coreRgb(), ringAlpha));
            canvas.drawCircle(btnCx, btnCy, r, strokePaint);
        }
        // 2. Subtle water-surface bloom behind the emerging center content
        if (enabled) {
            float maxR = Math.min(dp(150f), minDim * 0.32f);
            for (int i = 0; i < 2; i++) {
                float p = t - i * 0.18f;
                if (p <= 0f || p >= 1f) continue;
                float env = (float) Math.sin(p * Math.PI);
                float ringAlpha = env * env * (dark ? 0.16f : 0.12f);
                float r = dp(18f) + maxR * p;
                strokePaint.setStrokeWidth(dp(1.0f) * (1f - 0.3f * p));
                strokePaint.setColor(argb(coreRgb(), ringAlpha));
                canvas.drawCircle(cx, cy, r, strokePaint);
            }
        }
    }

    private void drawBottomControls(Canvas canvas) {
        float btnAlpha = enabled ? 0.94f : 0.60f;
        float corner = Math.min(eyeRect.width(), eyeRect.height()) * 0.5f;
        drawFlatControlSurface(canvas, eyeRect, corner, btnAlpha);
        drawFlatInfoIcon(canvas, eyeRect.centerX(), eyeRect.centerY(), btnAlpha);
    }

    /** Renders a clean flat translucent surface with a subtle hairline border (no sunken/debossed shadow). */
    private void drawFlatControlSurface(Canvas canvas, RectF rect, float corner, float alpha) {
        fillPaint.setShader(null);
        fillPaint.setColor(argb(dark ? 0xFFFFFF : 0x000000, (dark ? 0.10f : 0.06f) * alpha));
        canvas.drawRoundRect(rect, corner, corner, fillPaint);
        strokePaint.setStrokeWidth(dp(1.0f));
        strokePaint.setColor(argb(dark ? 0xFFFFFF : 0x000000, (dark ? 0.24f : 0.16f) * alpha));
        canvas.drawRoundRect(rect, corner, corner, strokePaint);
    }

    /** Clean minimal 'i' icon replacing the previous eye glyph. */
    private void drawFlatInfoIcon(Canvas canvas, float cx, float cy, float alpha) {
        int iconColor = argb(coreRgb(), (dark ? 0.78f : 0.70f) * alpha);
        fillPaint.setShader(null);
        fillPaint.setColor(iconColor);
        // Dot of 'i'
        canvas.drawCircle(cx, cy - dp(4.8f), dp(1.35f), fillPaint);
        // Stem of 'i'
        strokePaint.setColor(iconColor);
        strokePaint.setStrokeWidth(dp(1.85f));
        canvas.drawLine(cx, cy - dp(1.1f), cx, cy + dp(5.4f), strokePaint);
    }
}
