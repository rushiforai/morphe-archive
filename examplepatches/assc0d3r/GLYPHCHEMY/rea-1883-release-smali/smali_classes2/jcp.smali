.class public final Ljcp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;

.field public static final i:Lkvl;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lacwc;

.field public final d:Lactd;

.field public final e:Lguw;

.field public final f:Lqhw;

.field public final g:Ladci;

.field public final h:Ladjb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljcp;->i:Lkvl;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/search/customsticker/data/repository/MythweaverClientDataSource"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ljcp;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;Lactd;Lguw;Lqhw;)V
    .locals 6

    .line 1
    const-string v0, "backgroundContext"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "mythweaverClientProvider"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Ljcp;->b:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Ljcp;->c:Lacwc;

    .line 17
    .line 18
    iput-object p3, p0, Ljcp;->d:Lactd;

    .line 19
    .line 20
    iput-object p4, p0, Ljcp;->e:Lguw;

    .line 21
    .line 22
    iput-object p5, p0, Ljcp;->f:Lqhw;

    .line 23
    .line 24
    new-instance p1, Ladfb;

    .line 25
    .line 26
    const/4 p3, 0x0

    .line 27
    invoke-direct {p1, p3}, Laddu;-><init>(Ladds;)V

    .line 28
    .line 29
    .line 30
    invoke-interface {p2, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p0, Ljcp;->g:Ladci;

    .line 39
    .line 40
    new-instance p1, Ljcn;

    .line 41
    .line 42
    invoke-direct {p1, p0, p3}, Ljcn;-><init>(Ljcp;Lacvx;)V

    .line 43
    .line 44
    .line 45
    new-instance p2, Ladgz;

    .line 46
    .line 47
    invoke-direct {p2, p1}, Ladgz;-><init>(Lacxw;)V

    .line 48
    .line 49
    .line 50
    new-instance v4, Ladja;

    .line 51
    .line 52
    const-wide/16 p3, 0x1388

    .line 53
    .line 54
    const-wide/16 v1, 0x0

    .line 55
    .line 56
    invoke-direct {v4, p3, p4, v1, v2}, Ladja;-><init>(JJ)V

    .line 57
    .line 58
    .line 59
    sget-object v5, Ljcg;->a:Ljcg;

    .line 60
    .line 61
    invoke-static {p2}, Lacyo;->aE(Ladhd;)Ladiv;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-static {v5}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    iget-object v1, p1, Ladiv;->c:Lacwc;

    .line 70
    .line 71
    iget-object v2, p1, Ladiv;->a:Ladhd;

    .line 72
    .line 73
    invoke-static/range {v0 .. v5}, Lacyo;->aD(Ladci;Lacwc;Ladhd;Ladil;Ladix;Ljava/lang/Object;)Ladds;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    new-instance p2, Ladin;

    .line 78
    .line 79
    invoke-direct {p2, v3, p1}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 80
    .line 81
    .line 82
    iput-object p2, p0, Ljcp;->h:Ladjb;

    .line 83
    .line 84
    return-void
.end method


# virtual methods
.method public final a(Lkxb;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    instance-of v0, p2, Ljcm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ljcm;

    .line 7
    .line 8
    iget v1, v0, Ljcm;->c:I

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
    iput v1, v0, Ljcm;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ljcm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ljcm;-><init>(Ljcp;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ljcm;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ljcm;->c:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    iget-object p1, v0, Ljcm;->d:Lkxb;

    .line 38
    .line 39
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    .line 42
    goto :goto_1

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
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :try_start_1
    iget-object p2, p1, Lkxb;->g:Ladbd;

    .line 55
    .line 56
    iput v3, p2, Ladbd;->b:I

    .line 57
    .line 58
    new-instance v7, Ladby;

    .line 59
    .line 60
    invoke-direct {v7}, Ladby;-><init>()V

    .line 61
    .line 62
    .line 63
    iget-object p2, p1, Lkxb;->c:Ladci;

    .line 64
    .line 65
    iget-object v2, p1, Lkxb;->k:Lwin;

    .line 66
    .line 67
    new-instance v5, Lqk;

    .line 68
    .line 69
    const/16 v9, 0xf

    .line 70
    .line 71
    const/4 v10, 0x0

    .line 72
    const/4 v8, 0x0

    .line 73
    move-object v6, p1

    .line 74
    invoke-direct/range {v5 .. v10}, Lqk;-><init>(Lkxb;Ladby;Lacvx;I[B)V

    .line 75
    .line 76
    .line 77
    invoke-static {p2, v2, v5}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 78
    .line 79
    .line 80
    iput-object v6, v0, Ljcm;->d:Lkxb;

    .line 81
    .line 82
    iput v4, v0, Ljcm;->c:I

    .line 83
    .line 84
    invoke-virtual {v7, v0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    if-eq p2, v1, :cond_4

    .line 89
    .line 90
    move-object p1, v6

    .line 91
    :goto_1
    check-cast p2, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result p2

    .line 97
    if-eqz p2, :cond_3

    .line 98
    .line 99
    new-instance v1, Ljci;

    .line 100
    .line 101
    invoke-direct {v1, p1}, Ljci;-><init>(Lkxb;)V

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_3
    iget-object p1, p0, Ljcp;->f:Lqhw;

    .line 106
    .line 107
    sget-object p2, Lgyq;->e:Lgyq;

    .line 108
    .line 109
    new-instance v0, Ljava/lang/Integer;

    .line 110
    .line 111
    const/4 v1, 0x2

    .line 112
    invoke-direct {v0, v1}, Ljava/lang/Integer;-><init>(I)V

    .line 113
    .line 114
    .line 115
    new-array v1, v4, [Ljava/lang/Object;

    .line 116
    .line 117
    aput-object v0, v1, v3

    .line 118
    .line 119
    invoke-interface {p1, p2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    new-instance v1, Ljch;

    .line 123
    .line 124
    const/4 p1, 0x0

    .line 125
    invoke-direct {v1, p1}, Ljch;-><init>(Ljava/lang/Exception;)V
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :catch_0
    move-exception v0

    .line 130
    move-object p1, v0

    .line 131
    sget-object p2, Ljcp;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object p2

    .line 137
    check-cast p2, Lxhd;

    .line 138
    .line 139
    invoke-interface {p2, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    const/16 v0, 0x74

    .line 144
    .line 145
    const-string v1, "MythweaverClientDataSource.kt"

    .line 146
    .line 147
    const-string v2, "com/google/android/apps/inputmethod/libs/search/customsticker/data/repository/MythweaverClientDataSource"

    .line 148
    .line 149
    const-string v5, "initConnection"

    .line 150
    .line 151
    invoke-interface {p2, v2, v5, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    check-cast p2, Lxhd;

    .line 156
    .line 157
    const-string v0, "init connection failed"

    .line 158
    .line 159
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    iget-object p0, p0, Ljcp;->f:Lqhw;

    .line 163
    .line 164
    sget-object p2, Lgyq;->e:Lgyq;

    .line 165
    .line 166
    new-instance v0, Ljava/lang/Integer;

    .line 167
    .line 168
    const/4 v1, 0x3

    .line 169
    invoke-direct {v0, v1}, Ljava/lang/Integer;-><init>(I)V

    .line 170
    .line 171
    .line 172
    new-array v1, v4, [Ljava/lang/Object;

    .line 173
    .line 174
    aput-object v0, v1, v3

    .line 175
    .line 176
    invoke-interface {p0, p2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    new-instance v1, Ljch;

    .line 180
    .line 181
    invoke-direct {v1, p1}, Ljch;-><init>(Ljava/lang/Exception;)V

    .line 182
    .line 183
    .line 184
    :cond_4
    :goto_2
    return-object v1

    .line 185
    :catch_1
    move-exception v0

    .line 186
    move-object p0, v0

    .line 187
    throw p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljcp;->g:Ladci;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
