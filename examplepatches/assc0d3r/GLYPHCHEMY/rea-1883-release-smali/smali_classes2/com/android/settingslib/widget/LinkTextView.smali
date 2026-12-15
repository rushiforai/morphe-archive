.class public Lcom/android/settingslib/widget/LinkTextView;
.super Landroid/widget/TextView;
.source "PG"


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, v0}, Lcom/android/settingslib/widget/LinkTextView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 0

    .line 6
    invoke-direct {p0, p1, p2}, Landroid/widget/TextView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method


# virtual methods
.method public final a()Landroid/text/style/ClickableSpan;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/android/settingslib/widget/LinkTextView;->hasOnClickListeners()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/android/settingslib/widget/LinkTextView;->getMovementMethod()Landroid/text/method/MovementMethod;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    instance-of v0, v0, Ldsl;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/android/settingslib/widget/LinkTextView;->getText()Ljava/lang/CharSequence;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    instance-of v0, p0, Landroid/text/Spanned;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    check-cast p0, Landroid/text/Spanned;

    .line 24
    .line 25
    invoke-interface {p0}, Landroid/text/Spanned;->length()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const-class v1, Landroid/text/style/ClickableSpan;

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    invoke-interface {p0, v2, v0, v1}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, [Landroid/text/style/ClickableSpan;

    .line 37
    .line 38
    array-length v1, v0

    .line 39
    const/4 v3, 0x1

    .line 40
    if-ne v1, v3, :cond_0

    .line 41
    .line 42
    aget-object v1, v0, v2

    .line 43
    .line 44
    invoke-interface {p0, v1}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-nez v1, :cond_0

    .line 49
    .line 50
    aget-object v1, v0, v2

    .line 51
    .line 52
    invoke-interface {p0, v1}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    invoke-interface {p0}, Landroid/text/Spanned;->length()I

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-ne v1, p0, :cond_0

    .line 61
    .line 62
    aget-object p0, v0, v2

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    const/4 p0, 0x0

    .line 66
    :goto_0
    return-object p0
.end method

.method public final performClick()Z
    .locals 5

    .line 1
    invoke-super {p0}, Landroid/widget/TextView;->performClick()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_2

    .line 7
    .line 8
    invoke-virtual {p0}, Lcom/android/settingslib/widget/LinkTextView;->a()Landroid/text/style/ClickableSpan;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/android/settingslib/widget/LinkTextView;->getText()Ljava/lang/CharSequence;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-static {v3}, Landroid/text/Selection;->getSelectionStart(Ljava/lang/CharSequence;)I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    invoke-static {v3}, Landroid/text/Selection;->getSelectionEnd(Ljava/lang/CharSequence;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-eq v4, v3, :cond_1

    .line 28
    .line 29
    :cond_0
    move v1, v2

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    invoke-virtual {v0, p0}, Landroid/text/style/ClickableSpan;->onClick(Landroid/view/View;)V

    .line 32
    .line 33
    .line 34
    :cond_2
    :goto_0
    return v1
.end method

.method public final setText(Ljava/lang/CharSequence;Landroid/widget/TextView$BufferType;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;Landroid/widget/TextView$BufferType;)V

    .line 2
    .line 3
    .line 4
    instance-of p2, p1, Landroid/text/Spanned;

    .line 5
    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    move-object p2, p1

    .line 9
    check-cast p2, Landroid/text/Spanned;

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const-class v0, Landroid/text/style/ClickableSpan;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-interface {p2, v1, p1, v0}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, [Landroid/text/style/ClickableSpan;

    .line 23
    .line 24
    array-length p1, p1

    .line 25
    if-lez p1, :cond_0

    .line 26
    .line 27
    sget-object p1, Ldsl;->a:Landroid/text/method/MovementMethod;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lcom/android/settingslib/widget/LinkTextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method
