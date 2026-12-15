.class public final Lfxq;
.super Lfxw;
.source "PG"


# static fields
.field public static volatile a:Lfxq;


# instance fields
.field private final b:Ljava/util/Locale;


# direct methods
.method public constructor <init>(Lfza;Lyce;)V
    .locals 1

    .line 1
    const-string v0, "ExpressiveConceptModelManager"

    .line 2
    .line 3
    invoke-direct {p0, v0, p1, p2}, Lfxw;-><init>(Ljava/lang/String;Lfza;Lyce;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-class p2, Lphf;

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lphf;

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    iget-object p1, p1, Lphf;->a:Lpho;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p1, 0x0

    .line 24
    :goto_0
    invoke-static {p1}, Lphf;->f(Lpho;)Ljava/util/Locale;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    :cond_1
    iput-object p1, p0, Lfxq;->b:Ljava/util/Locale;

    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Locale;)Lfxp;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Lfxw;->j(Ljava/util/Locale;Ljava/lang/String;)Lfyw;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    sget-object p0, Lfxp;->a:Lfxp;

    .line 9
    .line 10
    goto :goto_2

    .line 11
    :cond_0
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    sget-object p0, Lfxp;->a:Lfxp;

    .line 18
    .line 19
    goto :goto_2

    .line 20
    :cond_1
    invoke-virtual {p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    sget-object p0, Lfxp;->a:Lfxp;

    .line 27
    .line 28
    goto :goto_2

    .line 29
    :cond_2
    invoke-static {}, Lfxp;->a()Lfxo;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const/4 v1, 0x0

    .line 34
    move v2, v1

    .line 35
    :goto_0
    array-length v3, p1

    .line 36
    if-ge v2, v3, :cond_6

    .line 37
    .line 38
    aget-object v3, p1, v2

    .line 39
    .line 40
    invoke-virtual {v3}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    const-string v4, ".tflite"

    .line 45
    .line 46
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-eqz v4, :cond_3

    .line 51
    .line 52
    invoke-virtual {v0, v3}, Lfxo;->d(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_3
    const-string v4, "emoji_mapping.pb"

    .line 57
    .line 58
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-eqz v4, :cond_4

    .line 63
    .line 64
    invoke-virtual {v0, v3}, Lfxo;->c(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_4
    const-string v4, ".blacklist"

    .line 69
    .line 70
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-eqz v4, :cond_5

    .line 75
    .line 76
    invoke-virtual {v0, v3}, Lfxo;->b(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :cond_5
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_6
    invoke-virtual {p0}, Lfyw;->a()Lulo;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    invoke-virtual {p0}, Lulo;->e()Luld;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    if-eqz p0, :cond_7

    .line 91
    .line 92
    invoke-virtual {p0}, Luld;->a()I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    :cond_7
    invoke-virtual {v0, v1}, Lfxo;->e(I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Lfxo;->a()Lfxp;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_2
    return-object p0
.end method

.method protected final b()Lfzt;
    .locals 1

    .line 1
    new-instance p0, Lfzs;

    .line 2
    .line 3
    const-string v0, "expressive_concepts"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/16 v0, 0x12c

    .line 9
    .line 10
    iput v0, p0, Lfzs;->e:I

    .line 11
    .line 12
    iput v0, p0, Lfzs;->f:I

    .line 13
    .line 14
    new-instance v0, Lfzt;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lfzt;-><init>(Lfzs;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final c()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->k:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->Z:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final e()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->X:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final f()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->Y:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g()Luhx;
    .locals 1

    .line 1
    new-instance v0, Lfys;

    .line 2
    .line 3
    iget-object p0, p0, Lfxq;->b:Ljava/util/Locale;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lfys;-><init>(Ljava/util/Locale;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method protected final h()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "expressive_concepts"

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "expressive_concepts"

    .line 2
    .line 3
    return-object p0
.end method
