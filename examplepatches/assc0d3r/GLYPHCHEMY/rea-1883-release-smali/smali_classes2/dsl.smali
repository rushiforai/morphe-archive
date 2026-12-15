.class public final Ldsl;
.super Landroid/text/method/LinkMovementMethod;
.source "PG"


# static fields
.field public static final a:Landroid/text/method/MovementMethod;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ldsl;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/text/method/LinkMovementMethod;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldsl;->a:Landroid/text/method/MovementMethod;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/text/method/LinkMovementMethod;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final handleMovementKey(Landroid/widget/TextView;Landroid/text/Spannable;IILandroid/view/KeyEvent;)Z
    .locals 2

    .line 1
    const/16 v0, 0x3e

    .line 2
    .line 3
    const/16 v1, 0x42

    .line 4
    .line 5
    if-eq p3, v0, :cond_0

    .line 6
    .line 7
    const/16 v0, 0xa0

    .line 8
    .line 9
    if-ne p3, v0, :cond_1

    .line 10
    .line 11
    :cond_0
    move p3, v1

    .line 12
    :cond_1
    invoke-super/range {p0 .. p5}, Landroid/text/method/LinkMovementMethod;->handleMovementKey(Landroid/widget/TextView;Landroid/text/Spannable;IILandroid/view/KeyEvent;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final onTouchEvent(Landroid/widget/TextView;Landroid/text/Spannable;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Landroid/text/method/LinkMovementMethod;->onTouchEvent(Landroid/widget/TextView;Landroid/text/Spannable;Landroid/view/MotionEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p3}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    const/4 p3, 0x1

    .line 12
    if-ne p2, p3, :cond_0

    .line 13
    .line 14
    instance-of p2, p1, Lcom/android/settingslib/widget/LinkTextView;

    .line 15
    .line 16
    if-eqz p2, :cond_0

    .line 17
    .line 18
    move-object p2, p1

    .line 19
    check-cast p2, Lcom/android/settingslib/widget/LinkTextView;

    .line 20
    .line 21
    invoke-virtual {p2}, Lcom/android/settingslib/widget/LinkTextView;->a()Landroid/text/style/ClickableSpan;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    if-eqz p2, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/widget/TextView;->cancelPendingInputEvents()V

    .line 28
    .line 29
    .line 30
    move p0, p3

    .line 31
    :cond_0
    return p0
.end method
