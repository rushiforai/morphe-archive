.class public abstract Lpwz;
.super Lpwu;
.source "PG"


# static fields
.field public static final a:Ljava/util/function/Predicate;

.field public static final b:Ljava/util/function/Predicate;

.field public static final c:Ljava/util/function/Predicate;

.field public static final d:Ljava/util/function/Predicate;

.field public static final e:Ljava/util/function/Predicate;

.field public static final f:Ljava/util/function/Predicate;

.field public static final g:Ljava/util/function/Predicate;


# instance fields
.field private final h:Lpwr;

.field private final i:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lnuz;

    .line 2
    .line 3
    const/16 v1, 0x12

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lpwz;->a:Ljava/util/function/Predicate;

    .line 9
    .line 10
    new-instance v0, Lnuz;

    .line 11
    .line 12
    const/16 v1, 0x13

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lpwz;->b:Ljava/util/function/Predicate;

    .line 18
    .line 19
    new-instance v0, Lnuz;

    .line 20
    .line 21
    const/16 v1, 0x14

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lpwz;->c:Ljava/util/function/Predicate;

    .line 27
    .line 28
    new-instance v0, Lpwx;

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    invoke-direct {v0, v1}, Lpwx;-><init>(I)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lpwz;->d:Ljava/util/function/Predicate;

    .line 35
    .line 36
    new-instance v0, Lpwx;

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-direct {v0, v1}, Lpwx;-><init>(I)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lpwz;->e:Ljava/util/function/Predicate;

    .line 43
    .line 44
    new-instance v0, Lpwx;

    .line 45
    .line 46
    const/4 v1, 0x2

    .line 47
    invoke-direct {v0, v1}, Lpwx;-><init>(I)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lpwz;->f:Ljava/util/function/Predicate;

    .line 51
    .line 52
    new-instance v0, Lpwx;

    .line 53
    .line 54
    const/4 v1, 0x3

    .line 55
    invoke-direct {v0, v1}, Lpwx;-><init>(I)V

    .line 56
    .line 57
    .line 58
    sput-object v0, Lpwz;->g:Ljava/util/function/Predicate;

    .line 59
    .line 60
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lpwu;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpwz;->c()Lpwr;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lpwz;->h:Lpwr;

    .line 9
    .line 10
    invoke-virtual {p0}, Lpwz;->d()Lwze;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lpwz;->i:Lwze;

    .line 15
    .line 16
    return-void
.end method

.method public static g(III)Z
    .locals 1

    .line 1
    const v0, 0x1770f3

    .line 2
    .line 3
    .line 4
    and-int/2addr p0, v0

    .line 5
    and-int v0, p0, p1

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    or-int/2addr p1, p2

    .line 10
    not-int p1, p1

    .line 11
    and-int/2addr p0, p1

    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public static h(IIII)Z
    .locals 1

    .line 1
    const v0, 0x1770f3

    .line 2
    .line 3
    .line 4
    and-int/2addr p0, v0

    .line 5
    and-int v0, p0, p1

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    and-int v0, p0, p2

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    or-int/2addr p1, p2

    .line 14
    or-int/2addr p1, p3

    .line 15
    not-int p1, p1

    .line 16
    and-int/2addr p0, p1

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Landroid/view/KeyEvent;)Lojj;
    .locals 10

    .line 1
    invoke-super {p0, p1}, Lpwu;->a(Landroid/view/KeyEvent;)Lojj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getDeviceId()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {v1}, Landroid/view/InputDevice;->getDevice(I)Landroid/view/InputDevice;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v1}, Lnrp;->E(Landroid/view/InputDevice;)Lpwr;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iget-object v2, p0, Lpwz;->h:Lpwr;

    .line 18
    .line 19
    if-ne v1, v2, :cond_1

    .line 20
    .line 21
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget v1, v1, Lqey;->c:I

    .line 32
    .line 33
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getMetaState()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    iget-object v3, p0, Lpwz;->i:Lwze;

    .line 38
    .line 39
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {v3, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Lwyx;

    .line 48
    .line 49
    if-eqz v3, :cond_1

    .line 50
    .line 51
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    const/4 v5, 0x0

    .line 56
    move v6, v5

    .line 57
    :goto_0
    if-ge v6, v4, :cond_1

    .line 58
    .line 59
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    check-cast v7, Lpwy;

    .line 64
    .line 65
    iget-object v8, v7, Lpwy;->a:Ljava/util/function/Predicate;

    .line 66
    .line 67
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object v9

    .line 71
    invoke-static {v8, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    add-int/lit8 v6, v6, 0x1

    .line 76
    .line 77
    if-eqz v8, :cond_0

    .line 78
    .line 79
    iget-object v0, v7, Lpwy;->b:Ljava/lang/String;

    .line 80
    .line 81
    new-instance v2, Lqey;

    .line 82
    .line 83
    sget-object v3, Lqex;->b:Lqex;

    .line 84
    .line 85
    const v4, 0x7fffffff

    .line 86
    .line 87
    .line 88
    invoke-direct {v2, v1, v3, v0, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0, v2, p1}, Lpwu;->e(Lqey;Landroid/view/KeyEvent;)Lojj;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    iput v5, v0, Lojj;->h:I

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_0
    goto :goto_0

    .line 99
    :cond_1
    :goto_1
    return-object v0
.end method

.method public abstract c()Lpwr;
.end method

.method public abstract d()Lwze;
.end method
