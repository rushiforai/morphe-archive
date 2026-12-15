.class final Lmmx;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lzus;

.field final synthetic c:Lmmz;

.field final synthetic d:Ljava/util/Map;

.field private synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lzus;Lmmz;Ljava/util/Map;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmmx;->b:Lzus;

    .line 2
    .line 3
    iput-object p2, p0, Lmmx;->c:Lmmz;

    .line 4
    .line 5
    iput-object p3, p0, Lmmx;->d:Ljava/util/Map;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lzvb;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lmmx;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lmmx;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lmmx;->a:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Lacdj; {:try_start_0 .. :try_end_0} :catch_1
    .catch Lacdh; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lmmx;->e:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p1, Lzvb;

    .line 17
    .line 18
    sget-object v1, Lmmz;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    const/16 v2, 0x65

    .line 25
    .line 26
    const-string v3, "PersephoneGrpcManifestConfigFetcher.kt"

    .line 27
    .line 28
    const-string v4, "com/google/android/libraries/abuse/hades/download/fetcher/PersephoneGrpcManifestConfigFetcher"

    .line 29
    .line 30
    const-string v5, "fetch$<anonymous>"

    .line 31
    .line 32
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Lxhd;

    .line 37
    .line 38
    iget-object v2, p0, Lmmx;->b:Lzus;

    .line 39
    .line 40
    const-string v3, "PersephoneGrpcManifestConfigFetcher starts downloading: %s"

    .line 41
    .line 42
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    const/4 v1, 0x1

    .line 46
    :try_start_1
    iput v1, p0, Lmmx;->a:I

    .line 47
    .line 48
    new-instance v1, Lacca;

    .line 49
    .line 50
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v2, v1, p0}, Lzvb;->b(Lzus;Lacca;Lacvx;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    if-eq p1, v0, :cond_1

    .line 58
    .line 59
    :goto_0
    move-object v0, p1

    .line 60
    check-cast v0, Lzut;
    :try_end_1
    .catch Lacdj; {:try_start_1 .. :try_end_1} :catch_1
    .catch Lacdh; {:try_start_1 .. :try_end_1} :catch_0

    .line 61
    .line 62
    :cond_1
    return-object v0

    .line 63
    :catch_0
    move-exception p1

    .line 64
    iget-object p0, p0, Lmmx;->d:Ljava/util/Map;

    .line 65
    .line 66
    invoke-static {p1, p0}, Lmmz;->c(Ljava/lang/Exception;Ljava/util/Map;)V

    .line 67
    .line 68
    .line 69
    new-instance p0, Lactg;

    .line 70
    .line 71
    invoke-direct {p0}, Lactg;-><init>()V

    .line 72
    .line 73
    .line 74
    throw p0

    .line 75
    :catch_1
    move-exception p1

    .line 76
    iget-object p0, p0, Lmmx;->d:Ljava/util/Map;

    .line 77
    .line 78
    invoke-static {p1, p0}, Lmmz;->c(Ljava/lang/Exception;Ljava/util/Map;)V

    .line 79
    .line 80
    .line 81
    new-instance p0, Lactg;

    .line 82
    .line 83
    invoke-direct {p0}, Lactg;-><init>()V

    .line 84
    .line 85
    .line 86
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lmmx;

    .line 2
    .line 3
    iget-object v1, p0, Lmmx;->b:Lzus;

    .line 4
    .line 5
    iget-object v2, p0, Lmmx;->c:Lmmz;

    .line 6
    .line 7
    iget-object p0, p0, Lmmx;->d:Ljava/util/Map;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Lmmx;-><init>(Lzus;Lmmz;Ljava/util/Map;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lmmx;->e:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
