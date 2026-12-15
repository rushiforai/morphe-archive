.class public final Lkdl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/function/Function;

.field public static final b:Ljava/util/function/Function;

.field public static final c:Ljava/util/function/Function;

.field public static final d:Ljava/util/function/Function;

.field public static final e:Ljava/util/function/Function;

.field public static final f:Ljava/util/function/Function;

.field public static final g:Ljava/util/function/Function;

.field public static final h:Ljava/util/function/Function;

.field public static final i:Ljava/util/function/Function;

.field public static final j:Ljava/util/function/Function;

.field public static final k:Ljava/util/function/Function;

.field public static final l:Ljava/util/function/Function;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lkdb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lkdl;->a:Ljava/util/function/Function;

    .line 8
    .line 9
    new-instance v0, Lkdb;

    .line 10
    .line 11
    const/16 v1, 0x9

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lkdl;->b:Ljava/util/function/Function;

    .line 17
    .line 18
    new-instance v0, Lkdb;

    .line 19
    .line 20
    const/16 v1, 0xa

    .line 21
    .line 22
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lkdl;->c:Ljava/util/function/Function;

    .line 26
    .line 27
    new-instance v0, Lkdb;

    .line 28
    .line 29
    const/16 v1, 0xb

    .line 30
    .line 31
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lkdl;->d:Ljava/util/function/Function;

    .line 35
    .line 36
    new-instance v0, Lkdb;

    .line 37
    .line 38
    const/16 v1, 0xc

    .line 39
    .line 40
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lkdl;->e:Ljava/util/function/Function;

    .line 44
    .line 45
    new-instance v0, Lkdb;

    .line 46
    .line 47
    const/4 v1, 0x2

    .line 48
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lkdl;->f:Ljava/util/function/Function;

    .line 52
    .line 53
    new-instance v0, Lkdb;

    .line 54
    .line 55
    const/4 v1, 0x3

    .line 56
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 57
    .line 58
    .line 59
    sput-object v0, Lkdl;->g:Ljava/util/function/Function;

    .line 60
    .line 61
    new-instance v0, Lkdb;

    .line 62
    .line 63
    const/4 v1, 0x4

    .line 64
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 65
    .line 66
    .line 67
    sput-object v0, Lkdl;->h:Ljava/util/function/Function;

    .line 68
    .line 69
    new-instance v0, Lkdb;

    .line 70
    .line 71
    const/4 v1, 0x5

    .line 72
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Lkdl;->i:Ljava/util/function/Function;

    .line 76
    .line 77
    new-instance v0, Lkdb;

    .line 78
    .line 79
    const/4 v1, 0x6

    .line 80
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 81
    .line 82
    .line 83
    sput-object v0, Lkdl;->j:Ljava/util/function/Function;

    .line 84
    .line 85
    new-instance v0, Lkdb;

    .line 86
    .line 87
    const/4 v1, 0x7

    .line 88
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 89
    .line 90
    .line 91
    sput-object v0, Lkdl;->k:Ljava/util/function/Function;

    .line 92
    .line 93
    new-instance v0, Lkdb;

    .line 94
    .line 95
    const/16 v1, 0x8

    .line 96
    .line 97
    invoke-direct {v0, v1}, Lkdb;-><init>(I)V

    .line 98
    .line 99
    .line 100
    sput-object v0, Lkdl;->l:Ljava/util/function/Function;

    .line 101
    .line 102
    return-void
.end method

.method public static a(ILandroid/view/ViewGroup;)Landroid/view/View;
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "layout_inflater"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/view/LayoutInflater;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, p0, p1, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static b(Landroid/widget/ImageView;Landroid/net/Uri;I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    const/4 p2, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {v0, p2}, Lslw;->k(Landroid/content/Context;I)I

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    invoke-virtual {v0, p2}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-virtual {p2}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    const v1, 0x7f0404b9

    .line 22
    .line 23
    .line 24
    invoke-static {v0, v1}, Lrrl;->c(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {p2, v1}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v0, p1}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-virtual {p1}, Lefu;->w()Lefu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Ldut;

    .line 44
    .line 45
    invoke-virtual {p1, p2}, Lefu;->L(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Ldut;

    .line 50
    .line 51
    invoke-virtual {p1, p2}, Lefu;->C(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    check-cast p1, Ldut;

    .line 56
    .line 57
    invoke-virtual {p1, p2}, Lefu;->B(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Ldut;

    .line 62
    .line 63
    invoke-virtual {p1, p0}, Ldut;->r(Landroid/widget/ImageView;)V

    .line 64
    .line 65
    .line 66
    const/4 p1, 0x0

    .line 67
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 68
    .line 69
    .line 70
    return-void
.end method
