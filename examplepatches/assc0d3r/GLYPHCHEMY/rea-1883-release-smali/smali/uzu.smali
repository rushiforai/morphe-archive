.class public final Luzu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic f:I

.field private static g:Lwsj;


# instance fields
.field public final a:Lactd;

.field public final b:Landroid/content/Context;

.field public final c:Lactd;

.field public final d:Lactd;

.field public final e:Lucn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lpuu;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lpuu;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    sput-object v0, Luzu;->g:Lwsj;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Lactd;Landroid/content/Context;Lactd;Lactd;Lactd;Lucn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p6, p0, Luzu;->e:Lucn;

    .line 5
    .line 6
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    new-instance p6, Luzq;

    .line 10
    .line 11
    const/4 v0, 0x2

    .line 12
    invoke-direct {p6, p1, v0}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p6}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 16
    .line 17
    .line 18
    move-result-object p6

    .line 19
    new-instance v0, Luzr;

    .line 20
    .line 21
    invoke-direct {v0, p4, p6, p1}, Luzr;-><init>(Lactd;Lwsj;Lactd;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Luzu;->a:Lactd;

    .line 25
    .line 26
    iput-object p2, p0, Luzu;->b:Landroid/content/Context;

    .line 27
    .line 28
    iput-object p3, p0, Luzu;->c:Lactd;

    .line 29
    .line 30
    iput-object p5, p0, Luzu;->d:Lactd;

    .line 31
    .line 32
    return-void
.end method

.method public static a(Landroid/os/Debug$MemoryInfo;)I
    .locals 7

    .line 1
    sget-object v0, Luzu;->g:Lwsj;

    .line 2
    .line 3
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lwrk;

    .line 8
    .line 9
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/reflect/Method;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const/16 v1, 0xe

    .line 18
    .line 19
    :try_start_0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const/4 v2, 0x1

    .line 24
    new-array v2, v2, [Ljava/lang/Object;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    aput-object v1, v2, v3

    .line 28
    .line 29
    invoke-virtual {v0, p0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    goto :goto_1

    .line 40
    :catch_0
    move-exception v0

    .line 41
    goto :goto_0

    .line 42
    :catch_1
    move-exception v0

    .line 43
    :goto_0
    move-object p0, v0

    .line 44
    move-object v6, p0

    .line 45
    new-instance p0, Lpse;

    .line 46
    .line 47
    const/16 v0, 0x11

    .line 48
    .line 49
    invoke-direct {p0, v0}, Lpse;-><init>(I)V

    .line 50
    .line 51
    .line 52
    sput-object p0, Luzu;->g:Lwsj;

    .line 53
    .line 54
    sget-object p0, Lusp;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    const/16 v4, 0xbb

    .line 61
    .line 62
    const-string v5, "MemoryUsageCapture.java"

    .line 63
    .line 64
    const-string v1, "MemoryInfo.getOtherPss(which) invocation failure"

    .line 65
    .line 66
    const-string v2, "com/google/android/libraries/performance/primes/metrics/memory/MemoryUsageCapture"

    .line 67
    .line 68
    const-string v3, "getOtherGraphicsPss"

    .line 69
    .line 70
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    :cond_0
    const/4 p0, -0x1

    .line 74
    :goto_1
    return p0
.end method

.method public static synthetic b()Lwrk;
    .locals 7

    .line 1
    :try_start_0
    const-class v0, Landroid/os/Debug$MemoryInfo;

    .line 2
    .line 3
    const-string v1, "getOtherPss"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    new-array v2, v2, [Ljava/lang/Class;

    .line 7
    .line 8
    sget-object v3, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    aput-object v3, v2, v4

    .line 12
    .line 13
    invoke-virtual {v0, v1, v2}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 18
    .line 19
    .line 20
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    goto :goto_1

    .line 22
    :catch_0
    move-exception v0

    .line 23
    goto :goto_0

    .line 24
    :catch_1
    move-exception v0

    .line 25
    :goto_0
    move-object v6, v0

    .line 26
    sget-object v0, Lusp;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const-string v3, "<init>"

    .line 33
    .line 34
    const/16 v4, 0x90

    .line 35
    .line 36
    const-string v1, "MemoryInfo.getOtherPss(which) failure"

    .line 37
    .line 38
    const-string v2, "com/google/android/libraries/performance/primes/metrics/memory/MemoryUsageCapture"

    .line 39
    .line 40
    const-string v5, "MemoryUsageCapture.java"

    .line 41
    .line 42
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    :catch_2
    sget-object v0, Lwpr;->a:Lwpr;

    .line 46
    .line 47
    :goto_1
    return-object v0
.end method

.method public static c(Ljava/lang/String;)Ljava/lang/Integer;
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-static {p0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    return-object p0
.end method

.method public static d(Ljava/lang/String;)Ljava/lang/Long;
    .locals 4

    .line 1
    invoke-static {p0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 13
    .line 14
    .line 15
    move-result-wide v2

    .line 16
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 17
    .line 18
    .line 19
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    :catch_0
    :cond_0
    return-object v1
.end method

.method public static e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x0

    .line 6
    :try_start_0
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 v0, 0x0

    .line 18
    new-array v0, v0, [Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {p0, v0}, Lwcs;->ba(Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 28
    .line 29
    .line 30
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    :catch_0
    :cond_0
    return-object p1
.end method


# virtual methods
.method public final f(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
    .locals 6

    .line 1
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    :try_start_0
    new-instance v2, Ljava/io/File;

    .line 8
    .line 9
    const-string v3, "/proc/%s/%s"

    .line 10
    .line 11
    const/4 v4, 0x2

    .line 12
    new-array v4, v4, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v5, 0x0

    .line 15
    aput-object p1, v4, v5

    .line 16
    .line 17
    aput-object p2, v4, v0

    .line 18
    .line 19
    invoke-static {v3, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-direct {v2, p1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    new-instance v3, Lxnx;

    .line 31
    .line 32
    invoke-direct {v3, v2}, Lxnx;-><init>(Ljava/io/File;)V

    .line 33
    .line 34
    .line 35
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    if-eqz p1, :cond_0

    .line 39
    .line 40
    new-instance v2, Ljava/lang/String;

    .line 41
    .line 42
    invoke-virtual {v3}, Lxnp;->d()[B

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-direct {v2, v3, p1}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 47
    .line 48
    .line 49
    move-object v1, v2

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    throw v1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    :catch_0
    move-exception p1

    .line 53
    const-string v2, "readProcFileToString"

    .line 54
    .line 55
    const-string v3, "com/google/android/libraries/performance/primes/metrics/memory/MemoryUsageCapture"

    .line 56
    .line 57
    const-string v4, "MemoryUsageCapture.java"

    .line 58
    .line 59
    if-eqz p3, :cond_1

    .line 60
    .line 61
    :try_start_1
    instance-of p3, p1, Ljava/io/FileNotFoundException;

    .line 62
    .line 63
    if-nez p3, :cond_2

    .line 64
    .line 65
    sget-object p3, Lusp;->a:Lxhg;

    .line 66
    .line 67
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object p3

    .line 71
    check-cast p3, Lxhd;

    .line 72
    .line 73
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 74
    .line 75
    invoke-interface {p3, v0, v5}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p3

    .line 79
    check-cast p3, Lxhd;

    .line 80
    .line 81
    invoke-interface {p3, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    check-cast p1, Lxhd;

    .line 86
    .line 87
    const/16 p3, 0x15d

    .line 88
    .line 89
    invoke-interface {p1, v3, v2, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Lxhd;

    .line 94
    .line 95
    const-string p3, "Error reading dmabuf proc %s"

    .line 96
    .line 97
    new-instance v0, Luuk;

    .line 98
    .line 99
    invoke-direct {v0, p2}, Luuk;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p1, p3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_1
    sget-object p3, Lusp;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p3

    .line 112
    check-cast p3, Lxhd;

    .line 113
    .line 114
    invoke-interface {p3, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    check-cast p1, Lxhd;

    .line 119
    .line 120
    const/16 p3, 0x161

    .line 121
    .line 122
    invoke-interface {p1, v3, v2, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    check-cast p1, Lxhd;

    .line 127
    .line 128
    const-string p3, "Error reading proc %s"

    .line 129
    .line 130
    new-instance v0, Luuk;

    .line 131
    .line 132
    invoke-direct {v0, p2}, Luuk;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-interface {p1, p3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 136
    .line 137
    .line 138
    :cond_2
    :goto_0
    invoke-static {p0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 139
    .line 140
    .line 141
    return-object v1

    .line 142
    :catchall_0
    move-exception p1

    .line 143
    invoke-static {p0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 144
    .line 145
    .line 146
    throw p1
.end method
