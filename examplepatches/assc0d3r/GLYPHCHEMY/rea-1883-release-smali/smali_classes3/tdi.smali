.class public final Ltdi;
.super Lrjg;
.source "PG"


# instance fields
.field final synthetic a:Ltdk;


# direct methods
.method public constructor <init>(Ltdk;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltdi;->a:Ltdk;

    .line 2
    .line 3
    invoke-direct {p0}, Lrjg;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c(Lrjh;)V
    .locals 6

    .line 1
    const-string v0, "networkState"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lrjh;->d:Lrjh;

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    sget-object p1, Lsnk;->e:Lomh;

    .line 11
    .line 12
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Ljava/lang/Boolean;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_2

    .line 23
    .line 24
    :cond_0
    iget-object p1, p0, Ltdi;->a:Ltdk;

    .line 25
    .line 26
    iget-object v0, p1, Ltdk;->c:Ljava/lang/Object;

    .line 27
    .line 28
    monitor-enter v0

    .line 29
    :try_start_0
    iget-object v1, p1, Ltdk;->e:Lrjg;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    if-eq v1, p0, :cond_1

    .line 32
    .line 33
    monitor-exit v0

    .line 34
    goto :goto_1

    .line 35
    :cond_1
    const/4 v1, 0x0

    .line 36
    :try_start_1
    iput-object v1, p1, Ltdk;->e:Lrjg;

    .line 37
    .line 38
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 39
    .line 40
    iget-object v3, p1, Ltdk;->d:Ljava/util/LinkedHashMap;

    .line 41
    .line 42
    invoke-direct {v2, v3}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3}, Ljava/util/LinkedHashMap;->clear()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    .line 47
    .line 48
    monitor-exit v0

    .line 49
    invoke-virtual {p0}, Lrjg;->h()V

    .line 50
    .line 51
    .line 52
    sget-object p0, Ltdk;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadQueue"

    .line 59
    .line 60
    const-string v3, "onSuitableNetworkAvailable"

    .line 61
    .line 62
    const/16 v4, 0xd7

    .line 63
    .line 64
    const-string v5, "LanguageDownloadQueue.kt"

    .line 65
    .line 66
    invoke-interface {p0, v0, v3, v4, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    check-cast p0, Lxhd;

    .line 71
    .line 72
    invoke-interface {v2}, Ljava/util/Map;->size()I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    const-string v3, "Network is available; enqueuing %d deferred downloads [SD]"

    .line 77
    .line 78
    invoke-interface {p0, v3, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    if-eqz v0, :cond_2

    .line 94
    .line 95
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    check-cast v0, Ljava/util/Map$Entry;

    .line 100
    .line 101
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    check-cast v2, Ljava/lang/String;

    .line 106
    .line 107
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    check-cast v0, Ltee;

    .line 112
    .line 113
    invoke-virtual {p1, v2, v0, v1}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_2
    :goto_1
    return-void

    .line 118
    :catchall_0
    move-exception p0

    .line 119
    monitor-exit v0

    .line 120
    throw p0
.end method
