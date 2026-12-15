.class public final Lkxb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Ladci;

.field public d:Lkwx;

.field public final e:Ladbf;

.field public final f:Ladbd;

.field public final g:Ladbd;

.field public final h:Ladjd;

.field public final i:Lenj;

.field public final j:Lkpp;

.field public final k:Lwin;

.field private final l:Lacwc;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/pixel/merlin/tiktok/mythweaver/client/impl/MythweaverClientImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkxb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;Lkpp;)V
    .locals 2

    .line 1
    const-string v0, "blockingContext"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lkxb;->b:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lkxb;->l:Lacwc;

    .line 12
    .line 13
    iput-object p3, p0, Lkxb;->j:Lkpp;

    .line 14
    .line 15
    new-instance p1, Ladfb;

    .line 16
    .line 17
    const/4 p3, 0x0

    .line 18
    invoke-direct {p1, p3}, Laddu;-><init>(Ladds;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p2, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iput-object p1, p0, Lkxb;->c:Ladci;

    .line 30
    .line 31
    sget-object p1, Lkwu;->b:Lkwu;

    .line 32
    .line 33
    invoke-static {p1}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lkxb;->h:Ladjd;

    .line 38
    .line 39
    new-instance p1, Lwin;

    .line 40
    .line 41
    invoke-direct {p1, p3}, Lwin;-><init>([B)V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lkxb;->k:Lwin;

    .line 45
    .line 46
    sget-object p1, Ladbh;->a:Ladbh;

    .line 47
    .line 48
    new-instance p2, Ladbf;

    .line 49
    .line 50
    const-wide/16 v0, 0x0

    .line 51
    .line 52
    invoke-direct {p2, v0, v1, p1}, Ladbf;-><init>(JLacyz;)V

    .line 53
    .line 54
    .line 55
    iput-object p2, p0, Lkxb;->e:Ladbf;

    .line 56
    .line 57
    new-instance p2, Ladbd;

    .line 58
    .line 59
    const/4 p3, 0x0

    .line 60
    invoke-direct {p2, p3, p1}, Ladbd;-><init>(ZLacyz;)V

    .line 61
    .line 62
    .line 63
    iput-object p2, p0, Lkxb;->f:Ladbd;

    .line 64
    .line 65
    new-instance p2, Ladbd;

    .line 66
    .line 67
    invoke-direct {p2, p3, p1}, Ladbd;-><init>(ZLacyz;)V

    .line 68
    .line 69
    .line 70
    iput-object p2, p0, Lkxb;->g:Ladbd;

    .line 71
    .line 72
    new-instance p1, Lenj;

    .line 73
    .line 74
    const/4 p2, 0x6

    .line 75
    invoke-direct {p1, p0, p2}, Lenj;-><init>(Lkxb;I)V

    .line 76
    .line 77
    .line 78
    iput-object p1, p0, Lkxb;->i:Lenj;

    .line 79
    .line 80
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lkwy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lkwy;

    .line 7
    .line 8
    iget v1, v0, Lkwy;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lkwy;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lkwy;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lkwy;-><init>(Lkxb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lkwy;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lkwy;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance p1, Ljcr;

    .line 52
    .line 53
    const/4 v2, 0x0

    .line 54
    const/16 v4, 0xa

    .line 55
    .line 56
    invoke-direct {p1, p0, v2, v4}, Ljcr;-><init>(Lkxb;Lacvx;I)V

    .line 57
    .line 58
    .line 59
    iput v3, v0, Lkwy;->c:I

    .line 60
    .line 61
    const-wide/16 v2, 0x7d0

    .line 62
    .line 63
    invoke-static {v2, v3, p1, v0}, Lzyx;->e(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    if-eq p1, v1, :cond_3

    .line 68
    .line 69
    :goto_1
    move-object v1, p1

    .line 70
    check-cast v1, Lkwm;

    .line 71
    .line 72
    :cond_3
    return-object v1
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lkwz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lkwz;

    .line 7
    .line 8
    iget v1, v0, Lkwz;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lkwz;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lkwz;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lkwz;-><init>(Lkxb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lkwz;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lkwz;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance p1, Ljcr;

    .line 52
    .line 53
    const/16 v2, 0xb

    .line 54
    .line 55
    const/4 v4, 0x0

    .line 56
    invoke-direct {p1, p0, v4, v2, v4}, Ljcr;-><init>(Lkxb;Lacvx;I[B)V

    .line 57
    .line 58
    .line 59
    iput v3, v0, Lkwz;->c:I

    .line 60
    .line 61
    const-wide/16 v2, 0x7d0

    .line 62
    .line 63
    invoke-static {v2, v3, p1, v0}, Lzyx;->e(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    if-eq p1, v1, :cond_3

    .line 68
    .line 69
    :goto_1
    move-object v1, p1

    .line 70
    check-cast v1, Lkwn;

    .line 71
    .line 72
    :cond_3
    return-object v1
.end method

.method public final c(Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p1, Lkxa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lkxa;

    .line 7
    .line 8
    iget v1, v0, Lkxa;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lkxa;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lkxa;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lkxa;-><init>(Lkxb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lkxa;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lkxa;->c:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iput v4, v0, Lkxa;->c:I

    .line 59
    .line 60
    invoke-virtual {p0, v0}, Lkxb;->a(Lacvx;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    if-eq p1, v1, :cond_4

    .line 65
    .line 66
    :goto_1
    check-cast p1, Lkwm;

    .line 67
    .line 68
    sget-object v2, Lkxb;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    const/16 v5, 0x116

    .line 75
    .line 76
    const-string v6, "MythweaverClientImpl.kt"

    .line 77
    .line 78
    const-string v7, "com/google/android/apps/pixel/merlin/tiktok/mythweaver/client/impl/MythweaverClientImpl"

    .line 79
    .line 80
    const-string v8, "loadModel"

    .line 81
    .line 82
    invoke-interface {v2, v7, v8, v5, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    check-cast v2, Lxhd;

    .line 87
    .line 88
    const-string v5, "Invoking loadModel on Service object %s"

    .line 89
    .line 90
    invoke-interface {v2, v5, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    iput v3, v0, Lkxa;->c:I

    .line 94
    .line 95
    new-instance v2, Ladbs;

    .line 96
    .line 97
    invoke-static {v0}, Lzws;->D(Lacvx;)Lacvx;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    invoke-direct {v2, v0, v4}, Ladbs;-><init>(Lacvx;I)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v2}, Ladbs;->A()V

    .line 105
    .line 106
    .line 107
    new-instance v0, Lkwl;

    .line 108
    .line 109
    invoke-direct {v0, p0, v2}, Lkwl;-><init>(Lkxb;Ladbr;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-static {p0, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 117
    .line 118
    .line 119
    const/4 v0, 0x5

    .line 120
    invoke-virtual {p1, v0, p0}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v2}, Ladbs;->n()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    if-eq p0, v1, :cond_4

    .line 128
    .line 129
    :goto_2
    sget-object v1, Lactx;->a:Lactx;

    .line 130
    .line 131
    :cond_4
    return-object v1
.end method

.method public final close()V
    .locals 5

    .line 1
    sget-object v0, Lkxb;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x24f

    .line 8
    .line 9
    const-string v2, "MythweaverClientImpl.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/pixel/merlin/tiktok/mythweaver/client/impl/MythweaverClientImpl"

    .line 12
    .line 13
    const-string v4, "close"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const-string v1, "Closing %s"

    .line 22
    .line 23
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lkxb;->d()Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-instance v1, Lhqt;

    .line 31
    .line 32
    const/16 v2, 0xc

    .line 33
    .line 34
    invoke-direct {v1, p0, v2}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v0, v1}, Ladco;->z(Lacxs;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final d()Ladco;
    .locals 3

    .line 1
    new-instance v0, Lvj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x9

    .line 5
    .line 6
    invoke-direct {v0, p0, v1, v2, v1}, Lvj;-><init>(Lkxb;Lacvx;I[S)V

    .line 7
    .line 8
    .line 9
    iget-object v1, p0, Lkxb;->c:Ladci;

    .line 10
    .line 11
    iget-object p0, p0, Lkxb;->k:Lwin;

    .line 12
    .line 13
    invoke-static {v1, p0, v0}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    new-instance v0, Ljcr;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xc

    .line 5
    .line 6
    invoke-direct {v0, p0, v1, v2, v1}, Ljcr;-><init>(Lkxb;Lacvx;I[C)V

    .line 7
    .line 8
    .line 9
    iget-object v1, p0, Lkxb;->c:Ladci;

    .line 10
    .line 11
    iget-object p0, p0, Lkxb;->k:Lwin;

    .line 12
    .line 13
    invoke-static {v1, p0, v0}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final f(Ladby;)V
    .locals 3

    .line 1
    new-instance v0, Lqk;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xd

    .line 5
    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lqk;-><init>(Lkxb;Ladby;Lacvx;I)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lkxb;->c:Ladci;

    .line 10
    .line 11
    iget-object p0, p0, Lkxb;->k:Lwin;

    .line 12
    .line 13
    invoke-static {p1, p0, v0}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 14
    .line 15
    .line 16
    return-void
.end method
