.class public final synthetic Lqzy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwef;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lcom/android/settingslib/widget/SliderPreference;


# direct methods
.method public synthetic constructor <init>(Lcom/android/settingslib/widget/SliderPreference;I)V
    .locals 0

    .line 1
    iput p2, p0, Lqzy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(F)Ljava/lang/String;
    .locals 3

    .line 1
    iget v0, p0, Lqzy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    const-string v2, ""

    .line 13
    .line 14
    if-eq v0, v1, :cond_0

    .line 15
    .line 16
    float-to-int p1, p1

    .line 17
    if-ltz p1, :cond_5

    .line 18
    .line 19
    iget-object p0, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 20
    .line 21
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/slider/EntryListSliderPreference;

    .line 22
    .line 23
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/slider/EntryListSliderPreference;->K:[Ljava/lang/CharSequence;

    .line 24
    .line 25
    array-length v0, p0

    .line 26
    if-ge p1, v0, :cond_5

    .line 27
    .line 28
    aget-object p0, p0, p1

    .line 29
    .line 30
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object p0, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 36
    .line 37
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;

    .line 38
    .line 39
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;->K:[Ljava/lang/CharSequence;

    .line 40
    .line 41
    if-eqz p0, :cond_5

    .line 42
    .line 43
    float-to-int p1, p1

    .line 44
    if-ltz p1, :cond_5

    .line 45
    .line 46
    array-length v0, p0

    .line 47
    if-ge p1, v0, :cond_5

    .line 48
    .line 49
    aget-object p0, p0, p1

    .line 50
    .line 51
    if-eqz p0, :cond_5

    .line 52
    .line 53
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    iget-object p0, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 59
    .line 60
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/InlineSliderPreference;

    .line 61
    .line 62
    iget v0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/InlineSliderPreference;->L:F

    .line 63
    .line 64
    mul-float/2addr p1, v0

    .line 65
    sget-object v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/InlineSliderPreference;->K:Ljava/text/DecimalFormat;

    .line 66
    .line 67
    float-to-double v1, p1

    .line 68
    invoke-virtual {v0, v1, v2}, Ljava/text/DecimalFormat;->format(D)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/InlineSliderPreference;->M:Ljava/lang/String;

    .line 73
    .line 74
    if-eqz p0, :cond_5

    .line 75
    .line 76
    const/16 p1, 0x20

    .line 77
    .line 78
    invoke-static {p0, p1, v2}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    goto :goto_0

    .line 83
    :cond_2
    float-to-int p1, p1

    .line 84
    if-ltz p1, :cond_3

    .line 85
    .line 86
    iget-object p0, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 87
    .line 88
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/EmojiScaleSliderPreference;

    .line 89
    .line 90
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/EmojiScaleSliderPreference;->K:Lwyx;

    .line 91
    .line 92
    invoke-virtual {p0}, Lwyx;->size()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-ge p1, v0, :cond_3

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    move-object v2, p0

    .line 103
    check-cast v2, Ljava/lang/String;

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_3
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    goto :goto_0

    .line 111
    :cond_4
    iget-object p0, p0, Lqzy;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 112
    .line 113
    float-to-int p1, p1

    .line 114
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;

    .line 115
    .line 116
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->at(I)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    :cond_5
    :goto_0
    return-object v2
.end method
