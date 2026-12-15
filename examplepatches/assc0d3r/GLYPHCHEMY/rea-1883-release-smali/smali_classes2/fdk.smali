.class public final Lfdk;
.super Lndy;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfdk;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 5
    .line 6
    const-string p1, "ImportVoiceCorrectionWords"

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
    .locals 5

    .line 1
    invoke-interface {p1}, Lndr;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lgx;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Lgx;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    const v2, 0x7f140c61

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, v2}, Lgx;->setHint(I)V

    .line 14
    .line 15
    .line 16
    const v2, 0x1020003

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1, v2}, Lgx;->setId(I)V

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    invoke-virtual {v1, v2}, Lgx;->setMinLines(I)V

    .line 24
    .line 25
    .line 26
    const v2, 0x800033

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, v2}, Lgx;->setGravity(I)V

    .line 30
    .line 31
    .line 32
    const v2, 0xa0001

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v2}, Lgx;->setInputType(I)V

    .line 36
    .line 37
    .line 38
    new-instance v2, Landroid/widget/FrameLayout;

    .line 39
    .line 40
    invoke-direct {v2, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 52
    .line 53
    const/high16 v3, 0x41c00000    # 24.0f

    .line 54
    .line 55
    mul-float/2addr v0, v3

    .line 56
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    div-int/lit8 v3, v0, 0x3

    .line 61
    .line 62
    const/4 v4, 0x0

    .line 63
    invoke-virtual {v2, v0, v3, v0, v4}, Landroid/widget/FrameLayout;->setPadding(IIII)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 67
    .line 68
    .line 69
    const v0, 0x7f140c60

    .line 70
    .line 71
    .line 72
    invoke-interface {p1, v0}, Lndr;->B(I)V

    .line 73
    .line 74
    .line 75
    const v3, 0x7f140c62

    .line 76
    .line 77
    .line 78
    invoke-interface {p1, v3}, Lndr;->v(I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {p1, v2}, Lndr;->E(Landroid/view/View;)V

    .line 82
    .line 83
    .line 84
    const v2, 0x7f1404eb

    .line 85
    .line 86
    .line 87
    sget-object v3, Lndr;->c:Landroid/content/DialogInterface$OnClickListener;

    .line 88
    .line 89
    invoke-interface {p1, v2, v3}, Lndr;->y(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 90
    .line 91
    .line 92
    new-instance v2, Lhwg;

    .line 93
    .line 94
    iget-object p0, p0, Lfdk;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 95
    .line 96
    const/4 v3, 0x1

    .line 97
    invoke-direct {v2, p0, v1, v3}, Lhwg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    invoke-interface {p1, v0, v2}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 101
    .line 102
    .line 103
    return-void
.end method
