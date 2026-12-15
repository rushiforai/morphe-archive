.class public final Loie;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lsnd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lsnd;

    .line 2
    .line 3
    invoke-direct {v0}, Lsnd;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loie;->a:Lsnd;

    .line 7
    .line 8
    return-void
.end method

.method public static a(Landroid/content/Context;FI)Loif;
    .locals 8

    .line 1
    sget-object v0, Loie;->a:Lsnd;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lsnd;->b(F)V

    .line 4
    .line 5
    .line 6
    iget-object v1, v0, Lsnd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v1, Landroid/util/SparseArray;

    .line 9
    .line 10
    invoke-virtual {v1, p2}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Loif;

    .line 15
    .line 16
    if-nez v2, :cond_2

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v2, "device_font_scale"

    .line 23
    .line 24
    const/high16 v3, 0x3f800000    # 1.0f

    .line 25
    .line 26
    invoke-static {p0, v2, v3}, Landroid/provider/Settings$System;->getFloat(Landroid/content/ContentResolver;Ljava/lang/String;F)F

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-static {p0, p1, p2}, Loie;->c(FFI)I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    invoke-static {p0, p1, p2}, Loie;->c(FFI)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    int-to-float v4, p2

    .line 39
    int-to-float v5, v3

    .line 40
    add-int/lit8 v3, v3, -0x1

    .line 41
    .line 42
    invoke-static {p0, p1}, Loie;->b(FF)I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    sub-int v6, p2, v6

    .line 47
    .line 48
    const/4 v7, 0x5

    .line 49
    invoke-static {v7, p2}, Ljava/lang/Math;->min(II)I

    .line 50
    .line 51
    .line 52
    move-result v7

    .line 53
    int-to-float v3, v3

    .line 54
    div-float v3, v4, v3

    .line 55
    .line 56
    if-lt v6, v7, :cond_1

    .line 57
    .line 58
    div-float/2addr v4, v5

    .line 59
    const/16 v5, 0x9

    .line 60
    .line 61
    invoke-static {v5, p2}, Ljava/lang/Math;->max(II)I

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    if-le v6, v5, :cond_0

    .line 66
    .line 67
    move v3, v4

    .line 68
    goto :goto_0

    .line 69
    :cond_0
    const/high16 v5, 0x42c80000    # 100.0f

    .line 70
    .line 71
    mul-float/2addr p0, v5

    .line 72
    mul-float/2addr v5, p1

    .line 73
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 74
    .line 75
    .line 76
    move-result p0

    .line 77
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    rem-int/lit8 p0, p0, 0x1e

    .line 82
    .line 83
    sub-int/2addr v5, p0

    .line 84
    rem-int/lit8 v5, v5, 0x1e

    .line 85
    .line 86
    int-to-float p0, v5

    .line 87
    sub-float/2addr v3, v4

    .line 88
    const/high16 v5, 0x41f00000    # 30.0f

    .line 89
    .line 90
    div-float/2addr p0, v5

    .line 91
    mul-float/2addr v3, p0

    .line 92
    add-float/2addr v3, v4

    .line 93
    :cond_1
    :goto_0
    new-instance p0, Loif;

    .line 94
    .line 95
    invoke-direct {p0, v2, v3}, Loif;-><init>(IF)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v0, p1}, Lsnd;->b(F)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v1, p2, p0}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    move-object v2, p0

    .line 105
    :cond_2
    return-object v2
.end method

.method private static b(FF)I
    .locals 1

    .line 1
    const/high16 v0, 0x42c80000    # 100.0f

    .line 2
    .line 3
    mul-float/2addr p1, v0

    .line 4
    mul-float/2addr p0, v0

    .line 5
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    rem-int/lit8 v0, p0, 0x1e

    .line 14
    .line 15
    sub-int/2addr p0, v0

    .line 16
    div-int/lit8 p0, p0, 0x1e

    .line 17
    .line 18
    sub-int/2addr p1, v0

    .line 19
    div-int/lit8 p1, p1, 0x1e

    .line 20
    .line 21
    sub-int/2addr p1, p0

    .line 22
    return p1
.end method

.method private static c(FFI)I
    .locals 1

    .line 1
    invoke-static {p0, p1}, Loie;->b(FF)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    sub-int p0, p2, p0

    .line 6
    .line 7
    const/4 p1, 0x5

    .line 8
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    const/16 v0, 0x9

    .line 13
    .line 14
    invoke-static {v0, p2}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    invoke-static {p0, p1, p2}, Lbou;->r(III)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    return p0
.end method
