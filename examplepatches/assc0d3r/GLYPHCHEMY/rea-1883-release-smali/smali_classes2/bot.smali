.class public Lbot;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static a(Landroid/view/View;)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static b(Landroid/view/View;I)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static c(Landroid/view/View;Z)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Z)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static d(Landroid/view/View;Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static e(Landroid/view/View;Z)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/View;Z)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static f(Landroid/view/View;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method static g(Landroid/view/View;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public static k(Ljava/nio/ByteBuffer;)J
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    int-to-long v0, p0

    .line 6
    const-wide v2, 0xffffffffL

    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    and-long/2addr v0, v2

    .line 12
    return-wide v0
.end method

.method public static l(ILjava/nio/ByteBuffer;)V
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->position()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/2addr v0, p0

    .line 8
    invoke-virtual {p1, v0}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    new-instance p1, Ljava/io/IOException;

    .line 13
    .line 14
    const-string v0, "Cannot skip negative amount: "

    .line 15
    .line 16
    invoke-static {p0, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p1
.end method

.method public static m([ILabqk;[Lbxw;Labqk;Labqk;II)V
    .locals 8

    .line 1
    if-ge p5, p6, :cond_5

    .line 2
    .line 3
    add-int v0, p5, p6

    .line 4
    .line 5
    ushr-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    aget v1, p0, v0

    .line 8
    .line 9
    aget v2, p0, p5

    .line 10
    .line 11
    move-object v3, p1

    .line 12
    move-object v4, p2

    .line 13
    move-object v5, p3

    .line 14
    move-object v6, p4

    .line 15
    invoke-static/range {v1 .. v6}, Lbot;->q(IILabqk;[Lbxw;Labqk;Labqk;)I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-gez p1, :cond_0

    .line 20
    .line 21
    invoke-static {p0, p5, v0}, Lbot;->p([III)V

    .line 22
    .line 23
    .line 24
    :cond_0
    aget v1, p0, p6

    .line 25
    .line 26
    aget v2, p0, p5

    .line 27
    .line 28
    invoke-static/range {v1 .. v6}, Lbot;->q(IILabqk;[Lbxw;Labqk;Labqk;)I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-gez p1, :cond_1

    .line 33
    .line 34
    invoke-static {p0, p5, p6}, Lbot;->p([III)V

    .line 35
    .line 36
    .line 37
    :cond_1
    aget v1, p0, p6

    .line 38
    .line 39
    aget v2, p0, v0

    .line 40
    .line 41
    invoke-static/range {v1 .. v6}, Lbot;->q(IILabqk;[Lbxw;Labqk;Labqk;)I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    if-gez p1, :cond_2

    .line 46
    .line 47
    invoke-static {p0, v0, p6}, Lbot;->p([III)V

    .line 48
    .line 49
    .line 50
    :cond_2
    invoke-static {p0, v0, p6}, Lbot;->p([III)V

    .line 51
    .line 52
    .line 53
    aget v2, p0, p6

    .line 54
    .line 55
    add-int/lit8 p1, p5, -0x1

    .line 56
    .line 57
    move v7, p1

    .line 58
    move p1, p5

    .line 59
    :goto_0
    if-ge p1, p6, :cond_4

    .line 60
    .line 61
    aget v1, p0, p1

    .line 62
    .line 63
    invoke-static/range {v1 .. v6}, Lbot;->q(IILabqk;[Lbxw;Labqk;Labqk;)I

    .line 64
    .line 65
    .line 66
    move-result p2

    .line 67
    if-gez p2, :cond_3

    .line 68
    .line 69
    add-int/lit8 v7, v7, 0x1

    .line 70
    .line 71
    invoke-static {p0, v7, p1}, Lbot;->p([III)V

    .line 72
    .line 73
    .line 74
    :cond_3
    add-int/lit8 p1, p1, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_4
    add-int/lit8 p1, v7, 0x1

    .line 78
    .line 79
    invoke-static {p0, p1, p6}, Lbot;->p([III)V

    .line 80
    .line 81
    .line 82
    move-object v1, p0

    .line 83
    move-object v2, v3

    .line 84
    move-object v3, v4

    .line 85
    move-object v4, v5

    .line 86
    move-object v5, v6

    .line 87
    move v6, p5

    .line 88
    invoke-static/range {v1 .. v7}, Lbot;->m([ILabqk;[Lbxw;Labqk;Labqk;II)V

    .line 89
    .line 90
    .line 91
    move-object v6, v5

    .line 92
    move-object v5, v4

    .line 93
    move-object v4, v3

    .line 94
    add-int/lit8 v7, v7, 0x2

    .line 95
    .line 96
    move-object v3, v4

    .line 97
    move-object v4, v5

    .line 98
    move-object v5, v6

    .line 99
    move v6, v7

    .line 100
    move v7, p6

    .line 101
    invoke-static/range {v1 .. v7}, Lbot;->m([ILabqk;[Lbxw;Labqk;Labqk;II)V

    .line 102
    .line 103
    .line 104
    :cond_5
    return-void
.end method

.method public static n(Landroid/window/BackEvent;)Lcfk;
    .locals 7

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/window/BackEvent;)F

    .line 7
    .line 8
    .line 9
    move-result v3

    .line 10
    invoke-static {p0}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/window/BackEvent;)F

    .line 11
    .line 12
    .line 13
    move-result v4

    .line 14
    invoke-static {p0}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/window/BackEvent;)F

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    invoke-static {p0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/window/BackEvent;)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    const/16 v5, 0x24

    .line 25
    .line 26
    if-lt v0, v5, :cond_0

    .line 27
    .line 28
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/window/BackEvent;)J

    .line 29
    .line 30
    .line 31
    move-result-wide v5

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const-wide/16 v5, 0x0

    .line 34
    .line 35
    :goto_0
    new-instance v0, Lcfk;

    .line 36
    .line 37
    invoke-direct/range {v0 .. v6}, Lcfk;-><init>(IFFFJ)V

    .line 38
    .line 39
    .line 40
    return-object v0
.end method

.method public static o(Lcej;Laczr;Lcet;)Lceh;
    .locals 1

    .line 1
    const-string v0, "factory"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-interface {p0, p1, p2}, Lcej;->d(Laczr;Lcet;)Lceh;

    .line 7
    .line 8
    .line 9
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    goto :goto_0

    .line 11
    :catch_0
    :try_start_1
    invoke-static {p1}, Lzws;->t(Laczr;)Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {p0, v0, p2}, Lcej;->b(Ljava/lang/Class;Lcet;)Lceh;

    .line 16
    .line 17
    .line 18
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/AbstractMethodError; {:try_start_1 .. :try_end_1} :catch_1

    .line 19
    goto :goto_0

    .line 20
    :catch_1
    invoke-static {p1}, Lzws;->t(Laczr;)Ljava/lang/Class;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-interface {p0, p1}, Lcej;->a(Ljava/lang/Class;)Lceh;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method private static p([III)V
    .locals 2

    .line 1
    aget v0, p0, p1

    .line 2
    .line 3
    aget v1, p0, p2

    .line 4
    .line 5
    aput v1, p0, p1

    .line 6
    .line 7
    aput v0, p0, p2

    .line 8
    .line 9
    return-void
.end method

.method private static q(IILabqk;[Lbxw;Labqk;Labqk;)I
    .locals 8

    .line 1
    array-length v0, p3

    .line 2
    const/4 v1, 0x1

    .line 3
    const/4 v2, 0x0

    .line 4
    if-ge p0, v0, :cond_0

    .line 5
    .line 6
    aget-object v3, p3, p0

    .line 7
    .line 8
    if-eqz v3, :cond_0

    .line 9
    .line 10
    move v3, v1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v3, v2

    .line 13
    :goto_0
    if-ge p1, v0, :cond_1

    .line 14
    .line 15
    aget-object v0, p3, p1

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    move v0, v1

    .line 20
    goto :goto_1

    .line 21
    :cond_1
    move v0, v2

    .line 22
    :goto_1
    if-eqz v3, :cond_2

    .line 23
    .line 24
    aget-object v4, p3, p0

    .line 25
    .line 26
    invoke-virtual {v4}, Lbxw;->b()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    goto :goto_2

    .line 31
    :cond_2
    invoke-virtual {p2, p4, p0}, Labqk;->n(Labqk;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p4}, Labqk;->i()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    :goto_2
    if-eqz v0, :cond_3

    .line 39
    .line 40
    aget-object p2, p3, p1

    .line 41
    .line 42
    invoke-virtual {p2}, Lbxw;->b()I

    .line 43
    .line 44
    .line 45
    move-result p2

    .line 46
    goto :goto_3

    .line 47
    :cond_3
    invoke-virtual {p2, p5, p1}, Labqk;->n(Labqk;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p5}, Labqk;->i()I

    .line 51
    .line 52
    .line 53
    move-result p2

    .line 54
    :goto_3
    invoke-static {v4, p2}, Ljava/lang/Math;->min(II)I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    :goto_4
    if-ge v2, v5, :cond_7

    .line 59
    .line 60
    if-eqz v3, :cond_4

    .line 61
    .line 62
    aget-object v6, p3, p0

    .line 63
    .line 64
    invoke-virtual {v6, v2}, Lbxw;->a(I)I

    .line 65
    .line 66
    .line 67
    move-result v6

    .line 68
    goto :goto_5

    .line 69
    :cond_4
    invoke-virtual {p4, v2}, Labqk;->h(I)I

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    :goto_5
    if-eqz v0, :cond_5

    .line 74
    .line 75
    aget-object v7, p3, p1

    .line 76
    .line 77
    invoke-virtual {v7, v2}, Lbxw;->a(I)I

    .line 78
    .line 79
    .line 80
    move-result v7

    .line 81
    goto :goto_6

    .line 82
    :cond_5
    invoke-virtual {p5, v2}, Labqk;->h(I)I

    .line 83
    .line 84
    .line 85
    move-result v7

    .line 86
    :goto_6
    if-eq v6, v7, :cond_6

    .line 87
    .line 88
    if-ge v6, v7, :cond_8

    .line 89
    .line 90
    const/4 v1, -0x1

    .line 91
    goto :goto_7

    .line 92
    :cond_6
    add-int/lit8 v2, v2, 0x1

    .line 93
    .line 94
    goto :goto_4

    .line 95
    :cond_7
    invoke-static {v4, p2}, Ljava/lang/Integer;->compare(II)I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    :cond_8
    :goto_7
    return v1
.end method


# virtual methods
.method public h(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public i(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public j()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
