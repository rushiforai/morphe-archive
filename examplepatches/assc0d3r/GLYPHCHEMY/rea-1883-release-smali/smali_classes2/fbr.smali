.class final Lfbr;
.super Lndy;
.source "PG"


# instance fields
.field final synthetic a:Lfbs;


# direct methods
.method public constructor <init>(Lfbs;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfbr;->a:Lfbs;

    .line 5
    .line 6
    const-string p1, "VoiceCorrectionPhraseExample"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 6

    .line 1
    invoke-interface {p1}, Lndr;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lfbr;->a:Lfbs;

    .line 6
    .line 7
    iget v1, p0, Lfbs;->aj:I

    .line 8
    .line 9
    iget-object v2, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-ge v1, v3, :cond_0

    .line 16
    .line 17
    iget v1, p0, Lfbs;->aj:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v1, -0x1

    .line 21
    :goto_0
    new-instance v3, Lgx;

    .line 22
    .line 23
    invoke-direct {v3, v0}, Lgx;-><init>(Landroid/content/Context;)V

    .line 24
    .line 25
    .line 26
    const v4, 0x1020003

    .line 27
    .line 28
    .line 29
    invoke-virtual {v3, v4}, Lgx;->setId(I)V

    .line 30
    .line 31
    .line 32
    const v4, 0x7f140c51

    .line 33
    .line 34
    .line 35
    invoke-virtual {v3, v4}, Lgx;->setHint(I)V

    .line 36
    .line 37
    .line 38
    const/16 v4, 0x4001

    .line 39
    .line 40
    invoke-virtual {v3, v4}, Lgx;->setInputType(I)V

    .line 41
    .line 42
    .line 43
    const/4 v4, 0x0

    .line 44
    if-ltz v1, :cond_1

    .line 45
    .line 46
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    check-cast v2, Ljava/lang/CharSequence;

    .line 51
    .line 52
    invoke-virtual {v3, v2}, Lgx;->setText(Ljava/lang/CharSequence;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v3}, Lgx;->length()I

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    invoke-virtual {v3, v2}, Lgx;->setSelection(I)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    invoke-virtual {p0}, Lfbs;->ay()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    if-eqz v2, :cond_2

    .line 68
    .line 69
    invoke-virtual {p0}, Lfbs;->ay()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-virtual {v3, v2}, Lgx;->setText(Ljava/lang/CharSequence;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v3, v4}, Lgx;->setSelection(I)V

    .line 77
    .line 78
    .line 79
    :cond_2
    :goto_1
    new-instance v2, Landroid/widget/FrameLayout;

    .line 80
    .line 81
    invoke-direct {v2, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 93
    .line 94
    const/high16 v5, 0x41c00000    # 24.0f

    .line 95
    .line 96
    mul-float/2addr v0, v5

    .line 97
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    div-int/lit8 v5, v0, 0x3

    .line 102
    .line 103
    invoke-virtual {v2, v0, v5, v0, v4}, Landroid/widget/FrameLayout;->setPadding(IIII)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v2, v3}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 107
    .line 108
    .line 109
    const v0, 0x7f140c65

    .line 110
    .line 111
    .line 112
    invoke-interface {p1, v0}, Lndr;->B(I)V

    .line 113
    .line 114
    .line 115
    invoke-interface {p1, v2}, Lndr;->E(Landroid/view/View;)V

    .line 116
    .line 117
    .line 118
    const v0, 0x7f1404eb

    .line 119
    .line 120
    .line 121
    sget-object v2, Lndr;->c:Landroid/content/DialogInterface$OnClickListener;

    .line 122
    .line 123
    invoke-interface {p1, v0, v2}, Lndr;->y(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 124
    .line 125
    .line 126
    new-instance v0, Lfbm;

    .line 127
    .line 128
    invoke-direct {v0, p0, v3, v1}, Lfbm;-><init>(Lfbs;Lgx;I)V

    .line 129
    .line 130
    .line 131
    const p0, 0x104000a

    .line 132
    .line 133
    .line 134
    invoke-interface {p1, p0, v0}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 135
    .line 136
    .line 137
    return-void
.end method
