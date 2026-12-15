.class public final Ladl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laiq;


# static fields
.field public static final a:J


# instance fields
.field public final b:Lactd;

.field public final c:Lactd;

.field public final d:Ladci;

.field public final e:Ljava/lang/Object;

.field public f:Ljava/util/List;

.field public final g:Ladhd;

.field public final h:Lacth;

.field public final i:Lzpm;

.field public final j:Laxn;

.field private final k:Ljava/util/Map;

.field private final l:Ljava/util/Map;

.field private final m:I

.field private final n:Lzpm;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    const/16 v0, 0x12c

    .line 4
    .line 5
    sget-object v1, Ladbc;->c:Ladbc;

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    sput-wide v0, Ladl;->a:J

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lactd;Lzpm;Lzpm;Landroid/content/pm/PackageManager;Laxn;Lactd;Laik;Ladds;)V
    .locals 1

    .line 1
    const-string v0, "metadataProvider"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "threads"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "packageManager"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "cameraErrorListener"

    .line 17
    .line 18
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "cameraPipeLifetime"

    .line 22
    .line 23
    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string v0, "cameraPipeJob"

    .line 27
    .line 28
    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Ladl;->b:Lactd;

    .line 35
    .line 36
    iput-object p2, p0, Ladl;->n:Lzpm;

    .line 37
    .line 38
    iput-object p3, p0, Ladl;->i:Lzpm;

    .line 39
    .line 40
    iput-object p5, p0, Ladl;->j:Laxn;

    .line 41
    .line 42
    iput-object p6, p0, Ladl;->c:Lactd;

    .line 43
    .line 44
    new-instance p1, Ladfb;

    .line 45
    .line 46
    invoke-direct {p1, p8}, Laddu;-><init>(Ladds;)V

    .line 47
    .line 48
    .line 49
    iget-object p2, p3, Lzpm;->f:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-static {p1, p2}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    new-instance p2, Ladch;

    .line 56
    .line 57
    const-string p3, "Camera2DeviceCache"

    .line 58
    .line 59
    invoke-direct {p2, p3}, Ladch;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-interface {p1, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    iput-object p1, p0, Ladl;->d:Ladci;

    .line 71
    .line 72
    new-instance p2, Ljava/lang/Object;

    .line 73
    .line 74
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 75
    .line 76
    .line 77
    iput-object p2, p0, Ladl;->e:Ljava/lang/Object;

    .line 78
    .line 79
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 80
    .line 81
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 82
    .line 83
    .line 84
    iput-object p2, p0, Ladl;->k:Ljava/util/Map;

    .line 85
    .line 86
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 87
    .line 88
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 89
    .line 90
    .line 91
    iput-object p2, p0, Ladl;->l:Ljava/util/Map;

    .line 92
    .line 93
    const-string p2, "android.hardware.camera"

    .line 94
    .line 95
    invoke-virtual {p4, p2}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 96
    .line 97
    .line 98
    move-result p2

    .line 99
    const-string p3, "android.hardware.camera.front"

    .line 100
    .line 101
    invoke-virtual {p4, p3}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 102
    .line 103
    .line 104
    move-result p3

    .line 105
    if-eqz p3, :cond_0

    .line 106
    .line 107
    add-int/lit8 p2, p2, 0x1

    .line 108
    .line 109
    :cond_0
    iput p2, p0, Ladl;->m:I

    .line 110
    .line 111
    new-instance p2, Lms;

    .line 112
    .line 113
    const/16 p3, 0x8

    .line 114
    .line 115
    invoke-direct {p2, p0, p3}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    const/4 p3, 0x2

    .line 119
    invoke-virtual {p7, p3, p2}, Laik;->a(ILjava/lang/Runnable;)V

    .line 120
    .line 121
    .line 122
    new-instance p2, Laco;

    .line 123
    .line 124
    const/4 p3, 0x0

    .line 125
    const/4 p4, 0x3

    .line 126
    invoke-direct {p2, p0, p3, p4}, Laco;-><init>(Ladl;Lacvx;I)V

    .line 127
    .line 128
    .line 129
    new-instance p3, Ladgx;

    .line 130
    .line 131
    invoke-direct {p3, p2}, Ladgx;-><init>(Lacxw;)V

    .line 132
    .line 133
    .line 134
    invoke-static {p3}, Ladhi;->a(Ladhd;)Ladhd;

    .line 135
    .line 136
    .line 137
    move-result-object p2

    .line 138
    new-instance p5, Ladja;

    .line 139
    .line 140
    const-wide/16 p3, 0x0

    .line 141
    .line 142
    const-wide p6, 0x7fffffffffffffffL

    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    invoke-direct {p5, p3, p4, p6, p7}, Ladja;-><init>(JJ)V

    .line 148
    .line 149
    .line 150
    invoke-static {p2}, Lacyo;->aE(Ladhd;)Ladiv;

    .line 151
    .line 152
    .line 153
    move-result-object p2

    .line 154
    iget p3, p2, Ladiv;->b:I

    .line 155
    .line 156
    iget p4, p2, Ladiv;->d:I

    .line 157
    .line 158
    const/4 p6, 0x1

    .line 159
    invoke-static {p6, p3, p4}, Ladis;->d(III)Ladil;

    .line 160
    .line 161
    .line 162
    move-result-object p4

    .line 163
    move-object p3, p2

    .line 164
    iget-object p2, p3, Ladiv;->c:Lacwc;

    .line 165
    .line 166
    iget-object p3, p3, Ladiv;->a:Ladhd;

    .line 167
    .line 168
    sget-object p6, Ladis;->a:Ladme;

    .line 169
    .line 170
    invoke-static/range {p1 .. p6}, Lacyo;->aD(Ladci;Lacwc;Ladhd;Ladil;Ladix;Ljava/lang/Object;)Ladds;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    new-instance p2, Ladim;

    .line 175
    .line 176
    invoke-direct {p2, p4, p1}, Ladim;-><init>(Ladio;Ladds;)V

    .line 177
    .line 178
    .line 179
    iput-object p2, p0, Ladl;->g:Ladhd;

    .line 180
    .line 181
    new-instance p1, Lacy;

    .line 182
    .line 183
    const/4 p2, 0x5

    .line 184
    invoke-direct {p1, p0, p2}, Lacy;-><init>(Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    new-instance p2, Lacto;

    .line 188
    .line 189
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 190
    .line 191
    .line 192
    iput-object p2, p0, Ladl;->h:Lacth;

    .line 193
    .line 194
    return-void
.end method

.method public static final h(Ladgp;Ljava/util/List;)V
    .locals 1

    .line 1
    invoke-static {p0, p1}, Lzyx;->d(Ladgs;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of v0, p0, Ladgi;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-static {p0}, Ladgj;->b(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 10
    .line 11
    .line 12
    const/16 p0, 0x21

    .line 13
    .line 14
    const-string v0, "Failed to send camera ID list: "

    .line 15
    .line 16
    invoke-static {p0, p1, v0}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const-string p1, "CXCP"

    .line 21
    .line 22
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method private final i(Ljava/util/List;)Z
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget p0, p0, Ladl;->m:I

    .line 6
    .line 7
    if-lt p1, p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Ljava/lang/String;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Ladh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladh;

    .line 7
    .line 8
    iget v1, v0, Ladh;->d:I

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
    iput v1, v0, Ladh;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladh;-><init>(Ladl;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladh;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladh;->d:I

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
    iget-object p1, v0, Ladh;->a:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v0, v0, Ladh;->e:Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    move-object v2, p1

    .line 44
    move-object p1, v0

    .line 45
    goto :goto_1

    .line 46
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 58
    .line 59
    const/16 v2, 0x23

    .line 60
    .line 61
    const/4 v4, 0x0

    .line 62
    if-ge p2, v2, :cond_3

    .line 63
    .line 64
    move-object v1, v4

    .line 65
    goto :goto_2

    .line 66
    :cond_3
    iget-object p2, p0, Ladl;->e:Ljava/lang/Object;

    .line 67
    .line 68
    monitor-enter p2

    .line 69
    :try_start_0
    iget-object v2, p0, Ladl;->k:Ljava/util/Map;

    .line 70
    .line 71
    new-instance v5, Laju;

    .line 72
    .line 73
    invoke-direct {v5, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    invoke-interface {v2, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    if-nez v6, :cond_4

    .line 81
    .line 82
    iget-object v6, p0, Ladl;->d:Ladci;

    .line 83
    .line 84
    iget-object v7, p0, Ladl;->i:Lzpm;

    .line 85
    .line 86
    iget-object v7, v7, Lzpm;->b:Ljava/lang/Object;

    .line 87
    .line 88
    new-instance v8, Lqk;

    .line 89
    .line 90
    const/4 v9, 0x7

    .line 91
    invoke-direct {v8, p1, p0, v4, v9}, Lqk;-><init>(Ljava/lang/String;Ladl;Lacvx;I)V

    .line 92
    .line 93
    .line 94
    const/4 v4, 0x0

    .line 95
    const/4 v9, 0x2

    .line 96
    invoke-static {v6, v7, v4, v8, v9}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    invoke-interface {v2, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    :cond_4
    move-object v2, v6

    .line 104
    check-cast v2, Ladco;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 105
    .line 106
    monitor-exit p2

    .line 107
    iput-object p1, v0, Ladh;->e:Ljava/lang/String;

    .line 108
    .line 109
    iput-object v2, v0, Ladh;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iput v3, v0, Ladh;->d:I

    .line 112
    .line 113
    invoke-interface {v2, v0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p2

    .line 117
    if-eq p2, v1, :cond_5

    .line 118
    .line 119
    :goto_1
    move-object v1, p2

    .line 120
    check-cast v1, Laye;

    .line 121
    .line 122
    if-nez v1, :cond_5

    .line 123
    .line 124
    iget-object p2, p0, Ladl;->e:Ljava/lang/Object;

    .line 125
    .line 126
    monitor-enter p2

    .line 127
    :try_start_1
    iget-object p0, p0, Ladl;->k:Ljava/util/Map;

    .line 128
    .line 129
    new-instance v0, Laju;

    .line 130
    .line 131
    invoke-direct {v0, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-static {p0, v0, v2}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 135
    .line 136
    .line 137
    monitor-exit p2

    .line 138
    goto :goto_2

    .line 139
    :catchall_0
    move-exception p0

    .line 140
    monitor-exit p2

    .line 141
    throw p0

    .line 142
    :cond_5
    :goto_2
    return-object v1

    .line 143
    :catchall_1
    move-exception p0

    .line 144
    monitor-exit p2

    .line 145
    throw p0
.end method

.method public final b(Ljava/lang/String;Lacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    instance-of v0, p2, Ladi;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladi;

    .line 7
    .line 8
    iget v1, v0, Ladi;->d:I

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
    iput v1, v0, Ladi;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladi;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladi;-><init>(Ladl;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladi;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladi;->d:I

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
    iget-object p1, v0, Ladi;->a:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v0, v0, Ladi;->e:Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    move-object v9, p0

    .line 44
    move-object p0, p1

    .line 45
    move-object p1, v0

    .line 46
    goto :goto_2

    .line 47
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 50
    .line 51
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iget-object p2, p0, Ladl;->e:Ljava/lang/Object;

    .line 59
    .line 60
    monitor-enter p2

    .line 61
    :try_start_0
    iget-object v2, p0, Ladl;->l:Ljava/util/Map;

    .line 62
    .line 63
    new-instance v4, Laju;

    .line 64
    .line 65
    invoke-direct {v4, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    if-nez v5, :cond_3

    .line 73
    .line 74
    iget-object v5, p0, Ladl;->d:Ladci;

    .line 75
    .line 76
    iget-object v6, p0, Ladl;->i:Lzpm;

    .line 77
    .line 78
    iget-object v6, v6, Lzpm;->b:Ljava/lang/Object;

    .line 79
    .line 80
    new-instance v7, Lqk;

    .line 81
    .line 82
    const/16 v11, 0x8

    .line 83
    .line 84
    const/4 v12, 0x0

    .line 85
    const/4 v10, 0x0

    .line 86
    move-object v9, p0

    .line 87
    move-object v8, p1

    .line 88
    invoke-direct/range {v7 .. v12}, Lqk;-><init>(Ljava/lang/String;Ladl;Lacvx;I[B)V

    .line 89
    .line 90
    .line 91
    const/4 p0, 0x0

    .line 92
    const/4 p1, 0x2

    .line 93
    invoke-static {v5, v6, p0, v7, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    invoke-interface {v2, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    move-object v9, p0

    .line 102
    move-object v8, p1

    .line 103
    :goto_1
    move-object p1, v5

    .line 104
    check-cast p1, Ladco;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 105
    .line 106
    monitor-exit p2

    .line 107
    iput-object v8, v0, Ladi;->e:Ljava/lang/String;

    .line 108
    .line 109
    iput-object p1, v0, Ladi;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iput v3, v0, Ladi;->d:I

    .line 112
    .line 113
    invoke-interface {p1, v0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p2

    .line 117
    if-eq p2, v1, :cond_4

    .line 118
    .line 119
    move-object p0, p1

    .line 120
    move-object p1, v8

    .line 121
    :goto_2
    move-object v1, p2

    .line 122
    check-cast v1, Laxn;

    .line 123
    .line 124
    if-nez v1, :cond_4

    .line 125
    .line 126
    iget-object p2, v9, Ladl;->e:Ljava/lang/Object;

    .line 127
    .line 128
    monitor-enter p2

    .line 129
    :try_start_1
    iget-object v0, v9, Ladl;->l:Ljava/util/Map;

    .line 130
    .line 131
    new-instance v2, Laju;

    .line 132
    .line 133
    invoke-direct {v2, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    invoke-static {v0, v2, p0}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 137
    .line 138
    .line 139
    monitor-exit p2

    .line 140
    goto :goto_3

    .line 141
    :catchall_0
    move-exception v0

    .line 142
    move-object p0, v0

    .line 143
    monitor-exit p2

    .line 144
    throw p0

    .line 145
    :cond_4
    :goto_3
    return-object v1

    .line 146
    :catchall_1
    move-exception v0

    .line 147
    move-object p0, v0

    .line 148
    monitor-exit p2

    .line 149
    throw p0
.end method

.method public final c(Ljava/lang/String;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p2, Ladj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ladj;

    .line 7
    .line 8
    iget v1, v0, Ladj;->c:I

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
    iput v1, v0, Ladj;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ladj;-><init>(Ladl;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ladj;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladj;->c:I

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
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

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
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Ladl;->n:Lzpm;

    .line 52
    .line 53
    iput v3, v0, Ladj;->c:I

    .line 54
    .line 55
    invoke-virtual {p0, p1, v0}, Lzpm;->h(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    if-eq p2, v1, :cond_5

    .line 60
    .line 61
    :goto_1
    check-cast p2, Lzk;

    .line 62
    .line 63
    sget-object p0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 64
    .line 65
    const-string p1, "LENS_FACING"

    .line 66
    .line 67
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-interface {p2, p0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Ljava/lang/Integer;

    .line 75
    .line 76
    const/4 p1, 0x0

    .line 77
    if-eqz p0, :cond_3

    .line 78
    .line 79
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    const/4 p2, 0x2

    .line 84
    if-eq p0, p2, :cond_4

    .line 85
    .line 86
    :cond_3
    move v3, p1

    .line 87
    :cond_4
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    :cond_5
    return-object v1
.end method

.method public final d()Ljava/util/List;
    .locals 7

    .line 1
    iget-object v0, p0, Ladl;->b:Lactd;

    .line 2
    .line 3
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/hardware/camera2/CameraManager;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    :try_start_0
    invoke-virtual {v0}, Landroid/hardware/camera2/CameraManager;->getCameraIdList()[Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v2, "getCameraIdList(...)"

    .line 15
    .line 16
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_0
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/ArrayIndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    new-instance v2, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    array-length v3, v0

    .line 25
    const/4 v4, 0x0

    .line 26
    :goto_0
    if-ge v4, v3, :cond_2

    .line 27
    .line 28
    aget-object v5, v0, v4

    .line 29
    .line 30
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-static {v5}, Laju;->b(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    if-eqz v5, :cond_0

    .line 37
    .line 38
    new-instance v6, Laju;

    .line 39
    .line 40
    invoke-direct {v6, v5}, Laju;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    move-object v6, v1

    .line 45
    :goto_1
    if-eqz v6, :cond_1

    .line 46
    .line 47
    invoke-interface {v2, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    invoke-direct {p0, v2}, Ladl;->i(Ljava/util/List;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_3

    .line 58
    .line 59
    iget-object v0, p0, Ladl;->e:Ljava/lang/Object;

    .line 60
    .line 61
    monitor-enter v0

    .line 62
    :try_start_1
    iput-object v2, p0, Ladl;->f:Ljava/util/List;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    .line 64
    monitor-exit v0

    .line 65
    const-string p0, "Loaded CameraIdList "

    .line 66
    .line 67
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    const-string v0, "CXCP"

    .line 79
    .line 80
    invoke-static {v0, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :catchall_0
    move-exception p0

    .line 85
    monitor-exit v0

    .line 86
    throw p0

    .line 87
    :cond_3
    const/16 p0, 0x2e

    .line 88
    .line 89
    const-string v0, "Failed to query camera ID list: Invalid list returned: "

    .line 90
    .line 91
    invoke-static {p0, v2, v0}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    const-string v0, "CXCP"

    .line 96
    .line 97
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 98
    .line 99
    .line 100
    :goto_2
    move-object v1, v2

    .line 101
    goto :goto_3

    .line 102
    :catch_0
    move-exception p0

    .line 103
    const-string v0, "CXCP"

    .line 104
    .line 105
    const-string v2, "Failed to query CameraManager#getCameraIdList!Null was returned by framework."

    .line 106
    .line 107
    invoke-static {v0, v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 108
    .line 109
    .line 110
    goto :goto_3

    .line 111
    :catch_1
    move-exception p0

    .line 112
    const-string v0, "CXCP"

    .line 113
    .line 114
    const-string v2, "Failed to query CameraManager#getCameraIdList!Unexpected ArrayIndexOutOfBoundsException thrown by framework."

    .line 115
    .line 116
    invoke-static {v0, v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 117
    .line 118
    .line 119
    goto :goto_3

    .line 120
    :catch_2
    move-exception p0

    .line 121
    const-string v0, "CXCP"

    .line 122
    .line 123
    const-string v2, "Failed to query CameraManager#getCameraIdList!"

    .line 124
    .line 125
    invoke-static {v0, v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 126
    .line 127
    .line 128
    :goto_3
    return-object v1
.end method

.method public final e()Ljava/util/Set;
    .locals 6

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-ge v0, v1, :cond_0

    .line 6
    .line 7
    sget-object p0, Lacuq;->a:Lacuq;

    .line 8
    .line 9
    goto :goto_2

    .line 10
    :cond_0
    iget-object v0, p0, Ladl;->e:Ljava/lang/Object;

    .line 11
    .line 12
    monitor-enter v0

    .line 13
    monitor-exit v0

    .line 14
    iget-object p0, p0, Ladl;->b:Lactd;

    .line 15
    .line 16
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Landroid/hardware/camera2/CameraManager;

    .line 21
    .line 22
    :try_start_0
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    const-string v0, "cameraManager"

    .line 26
    .line 27
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraManager;)Ljava/util/Set;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const-string v0, "getConcurrentCameraIds(...)"

    .line 35
    .line 36
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;
    :try_end_0
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    .line 42
    new-instance v0, Ljava/util/ArrayList;

    .line 43
    .line 44
    const/16 v1, 0xa

    .line 45
    .line 46
    invoke-static {p0, v1}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 51
    .line 52
    .line 53
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_2

    .line 62
    .line 63
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Ljava/util/Set;

    .line 68
    .line 69
    new-instance v3, Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-static {v2, v1}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 76
    .line 77
    .line 78
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    if-eqz v4, :cond_1

    .line 87
    .line 88
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    check-cast v4, Ljava/lang/String;

    .line 93
    .line 94
    invoke-static {v4}, Laju;->b(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    new-instance v5, Laju;

    .line 98
    .line 99
    invoke-direct {v5, v4}, Laju;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v3, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_1
    invoke-static {v3}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    invoke-interface {v0, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_2
    invoke-static {v0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    goto :goto_2

    .line 119
    :catch_0
    move-exception p0

    .line 120
    const-string v0, "CXCP"

    .line 121
    .line 122
    const-string v1, "Failed to query CameraManager#getConcurrentStreamingCameraIds"

    .line 123
    .line 124
    invoke-static {v0, v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 125
    .line 126
    .line 127
    const/4 p0, 0x0

    .line 128
    :goto_2
    return-object p0
.end method

.method public final f(Ljava/lang/String;)V
    .locals 3

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 7
    .line 8
    const/16 v1, 0x24

    .line 9
    .line 10
    if-gt v0, v1, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Ladl;->d:Ladci;

    .line 13
    .line 14
    new-instance v1, Ladk;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v1, p0, p1, v2}, Ladk;-><init>(Ladl;Ljava/lang/String;Lacvx;)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x3

    .line 21
    const/4 p1, 0x0

    .line 22
    invoke-static {v0, v2, p1, v1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final g(Ladgp;Ljava/lang/String;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Ladl;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Ladl;->f:Ljava/util/List;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    const/4 v0, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-ne p3, v0, :cond_2

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result p3

    .line 17
    if-nez p3, :cond_1

    .line 18
    .line 19
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object p3

    .line 23
    :goto_0
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Laju;

    .line 34
    .line 35
    iget-object v0, v0, Laju;->a:Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {v0, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-nez v0, :cond_5

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move-object v1, v2

    .line 45
    :cond_1
    const-string p3, "New camera "

    .line 46
    .line 47
    const-string v0, " detected"

    .line 48
    .line 49
    invoke-static {p2, p3, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const-string p3, "CXCP"

    .line 54
    .line 55
    invoke-static {p3, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0}, Ladl;->d()Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    goto :goto_2

    .line 63
    :cond_2
    if-eqz v1, :cond_3

    .line 64
    .line 65
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result p3

    .line 69
    if-nez p3, :cond_5

    .line 70
    .line 71
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 72
    .line 73
    .line 74
    move-result-object p3

    .line 75
    :goto_1
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_5

    .line 80
    .line 81
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Laju;

    .line 86
    .line 87
    iget-object v0, v0, Laju;->a:Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {v0, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    if-nez v0, :cond_4

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    move-object v1, v2

    .line 97
    :cond_4
    const-string p3, "Unavailable camera "

    .line 98
    .line 99
    const-string v0, " detected"

    .line 100
    .line 101
    invoke-static {p2, p3, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    const-string p3, "CXCP"

    .line 106
    .line 107
    invoke-static {p3, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 108
    .line 109
    .line 110
    invoke-virtual {p0}, Ladl;->d()Ljava/util/List;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    :cond_5
    :goto_2
    if-eqz v2, :cond_7

    .line 115
    .line 116
    invoke-direct {p0, v2}, Ladl;->i(Ljava/util/List;)Z

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    if-nez p0, :cond_6

    .line 121
    .line 122
    if-nez v1, :cond_7

    .line 123
    .line 124
    :cond_6
    move-object v1, v2

    .line 125
    :cond_7
    if-eqz v1, :cond_8

    .line 126
    .line 127
    invoke-static {p1, v1}, Ladl;->h(Ladgp;Ljava/util/List;)V

    .line 128
    .line 129
    .line 130
    :cond_8
    return-void

    .line 131
    :catchall_0
    move-exception p0

    .line 132
    monitor-exit v0

    .line 133
    throw p0
.end method
