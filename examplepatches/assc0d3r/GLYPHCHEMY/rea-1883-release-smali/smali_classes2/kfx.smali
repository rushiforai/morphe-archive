.class public final Lkfx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lrrp;

.field final synthetic b:F

.field public final synthetic c:Lkfy;


# direct methods
.method public constructor <init>(Lkfy;Lrrp;F)V
    .locals 0

    .line 1
    iput-object p2, p0, Lkfx;->a:Lrrp;

    .line 2
    .line 3
    iput p3, p0, Lkfx;->b:F

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lkfx;->c:Lkfy;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lkfy;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x95

    .line 8
    .line 9
    const-string v5, "ThemeBuilderBrightnessPage.java"

    .line 10
    .line 11
    const-string v1, "get current input method entry failed."

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderBrightnessPage$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 9

    .line 1
    check-cast p1, Lpho;

    .line 2
    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lkfx;->c:Lkfy;

    .line 6
    .line 7
    iget-object v1, v0, Lkfy;->b:Landroid/content/Context;

    .line 8
    .line 9
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-static {v1, v2}, Lfhf;->bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    iget-object v4, p0, Lkfx;->a:Lrrp;

    .line 18
    .line 19
    iget v5, p0, Lkfx;->b:F

    .line 20
    .line 21
    iget-object v6, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 22
    .line 23
    iget v6, v6, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 24
    .line 25
    invoke-static {v1, v4, v3, v5, v6}, Lfhf;->bp(Landroid/content/Context;Lrrp;IFI)Lieb;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    sget-object v5, Lqge;->b:Lqge;

    .line 30
    .line 31
    invoke-virtual {v4, v2, p1, v5, v3}, Lieb;->b(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpho;Lqge;I)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    new-instance v3, Ljap;

    .line 36
    .line 37
    const/4 v4, 0x5

    .line 38
    invoke-direct {v3, p0, v4}, Ljap;-><init>(Lkfx;I)V

    .line 39
    .line 40
    .line 41
    sget-object p0, Lnqi;->a:Lnqi;

    .line 42
    .line 43
    invoke-static {p1, v3, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    invoke-static {v1, v2}, Lpod;->d(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    iget-object p1, v0, Lkfy;->c:Landroid/content/Context;

    .line 51
    .line 52
    iget-object v1, v0, Lkfy;->g:Landroid/widget/ImageView;

    .line 53
    .line 54
    if-eqz v1, :cond_0

    .line 55
    .line 56
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    goto :goto_0

    .line 61
    :cond_0
    move-object v2, p1

    .line 62
    :goto_0
    invoke-static {}, Ltsh;->w()I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-nez v3, :cond_1

    .line 67
    .line 68
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    iget v3, v2, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 77
    .line 78
    :cond_1
    iget v2, v0, Lkfy;->h:I

    .line 79
    .line 80
    iget-object v4, v0, Lkfy;->f:Landroid/view/View;

    .line 81
    .line 82
    iget-object v5, v0, Lkfy;->e:Landroid/view/View;

    .line 83
    .line 84
    iget-object v0, v0, Lkfy;->d:Landroid/widget/ImageView;

    .line 85
    .line 86
    const/4 v6, 0x1

    .line 87
    invoke-static {v6, v3}, Ljava/lang/Math;->max(II)I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    sget-object v7, Lpod;->a:Lwyx;

    .line 92
    .line 93
    invoke-static {p1, p0, v7, v6}, Lpod;->b(Landroid/content/Context;ZLjava/util/List;I)I

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    sget-object v8, Lpod;->b:Lwyx;

    .line 98
    .line 99
    invoke-static {p1, p0, v8, v6}, Lpod;->b(Landroid/content/Context;ZLjava/util/List;I)I

    .line 100
    .line 101
    .line 102
    move-result p0

    .line 103
    int-to-float p1, v3

    .line 104
    int-to-float v3, v7

    .line 105
    int-to-float p0, p0

    .line 106
    int-to-float v6, v2

    .line 107
    div-float/2addr v6, p1

    .line 108
    mul-float/2addr v3, v6

    .line 109
    float-to-int p1, v3

    .line 110
    invoke-static {v1, v2, p1}, Lfhf;->br(Landroid/view/View;II)V

    .line 111
    .line 112
    .line 113
    invoke-static {v0, v2, p1}, Lfhf;->br(Landroid/view/View;II)V

    .line 114
    .line 115
    .line 116
    mul-float/2addr p0, v6

    .line 117
    float-to-int p0, p0

    .line 118
    invoke-static {v5, v2, p0}, Lfhf;->br(Landroid/view/View;II)V

    .line 119
    .line 120
    .line 121
    sub-int/2addr p1, p0

    .line 122
    invoke-static {v4, v2, p1}, Lfhf;->br(Landroid/view/View;II)V

    .line 123
    .line 124
    .line 125
    :cond_2
    return-void
.end method
