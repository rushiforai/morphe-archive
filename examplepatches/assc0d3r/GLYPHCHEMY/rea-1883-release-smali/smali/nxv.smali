.class public final Lnxv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field private final b:Landroid/util/LruCache;

.field private c:Lskw;

.field private d:Landroid/content/Context;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/LruCache;

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lnxv;->b:Landroid/util/LruCache;

    .line 12
    .line 13
    iput-object p1, p0, Lnxv;->a:Landroid/content/Context;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(Lrrd;Lnxx;Lskw;ZZ)Landroid/content/Context;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnxv;->d:Landroid/content/Context;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lnxv;->c:Lskw;

    .line 7
    .line 8
    invoke-virtual {p3, v0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object p1, p0, Lnxv;->d:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    monitor-exit p0

    .line 17
    return-object p1

    .line 18
    :cond_0
    :try_start_1
    iget-object v0, p0, Lnxv;->b:Landroid/util/LruCache;

    .line 19
    .line 20
    invoke-virtual {v0, p3}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Landroid/content/Context;

    .line 25
    .line 26
    if-nez v1, :cond_2

    .line 27
    .line 28
    iget-object v1, p0, Lnxv;->a:Landroid/content/Context;

    .line 29
    .line 30
    new-instance v2, Lnxu;

    .line 31
    .line 32
    if-eqz p4, :cond_1

    .line 33
    .line 34
    sget-object p4, Lslj;->a:Ljava/util/Map;

    .line 35
    .line 36
    invoke-virtual {p3}, Lskw;->t()Ljava/util/Locale;

    .line 37
    .line 38
    .line 39
    move-result-object p4

    .line 40
    invoke-virtual {p3}, Lskw;->a()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    invoke-static {v1, p4, v3}, Lslj;->f(Landroid/content/Context;Ljava/util/Locale;I)Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object p4

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    invoke-virtual {p3}, Lskw;->G()Z

    .line 50
    .line 51
    .line 52
    move-result p4

    .line 53
    invoke-static {v1, p4}, Lslj;->d(Landroid/content/Context;Z)Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object p4

    .line 57
    :goto_0
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-direct {v2, p4, v1, p1, p2}, Lnxu;-><init>(Landroid/content/Context;Ljava/lang/String;Lrrd;Lnxx;)V

    .line 62
    .line 63
    .line 64
    sget-object p1, Lnxw;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Lxhd;

    .line 71
    .line 72
    const-string p2, "com/google/android/libraries/inputmethod/context/KeyboardContextProvider$KeyboardContextCache"

    .line 73
    .line 74
    const-string p4, "createKeyboardContext"

    .line 75
    .line 76
    const-string v1, "KeyboardContextProvider.java"

    .line 77
    .line 78
    const/16 v3, 0x122

    .line 79
    .line 80
    invoke-interface {p1, p2, p4, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    check-cast p1, Lxhd;

    .line 85
    .line 86
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    invoke-virtual {p2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 91
    .line 92
    .line 93
    move-result-object p2

    .line 94
    const-string p4, "createKeyboardContext(): %s, %s, %s"

    .line 95
    .line 96
    invoke-interface {p1, p4, p3, v2, p2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    sget-object p1, Lnxw;->b:Locc;

    .line 100
    .line 101
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    invoke-virtual {p2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 106
    .line 107
    .line 108
    move-result-object p2

    .line 109
    const/4 p4, 0x1

    .line 110
    new-array p4, p4, [Ljava/lang/Object;

    .line 111
    .line 112
    const/4 v1, 0x0

    .line 113
    aput-object p2, p4, v1

    .line 114
    .line 115
    const-string p2, "createKeyboardContext(): %s, %s, %s"

    .line 116
    .line 117
    invoke-virtual {p1, p2, p3, v2, p4}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    move-object p1, v2

    .line 121
    goto :goto_1

    .line 122
    :cond_2
    move-object p1, v1

    .line 123
    :goto_1
    if-nez p5, :cond_3

    .line 124
    .line 125
    invoke-virtual {v0, p3, p1}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 126
    .line 127
    .line 128
    monitor-exit p0

    .line 129
    goto :goto_2

    .line 130
    :cond_3
    :try_start_2
    invoke-virtual {v0, p3}, Landroid/util/LruCache;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    iget-object p2, p0, Lnxv;->c:Lskw;

    .line 134
    .line 135
    if-eqz p2, :cond_4

    .line 136
    .line 137
    iget-object p4, p0, Lnxv;->d:Landroid/content/Context;

    .line 138
    .line 139
    if-eqz p4, :cond_4

    .line 140
    .line 141
    invoke-virtual {v0, p2, p4}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    :cond_4
    iput-object p3, p0, Lnxv;->c:Lskw;

    .line 145
    .line 146
    iput-object p1, p0, Lnxv;->d:Landroid/content/Context;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 147
    .line 148
    monitor-exit p0

    .line 149
    :goto_2
    return-object p1

    .line 150
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 151
    throw p1

    .line 152
    :catchall_0
    move-exception p1

    .line 153
    goto :goto_3
.end method

.method final declared-synchronized b()Ljava/util/Map;
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnxv;->b:Landroid/util/LruCache;

    .line 3
    .line 4
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/util/LruCache;->snapshot()Ljava/util/Map;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-direct {v1, v0}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lnxv;->c:Lskw;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Lnxv;->d:Landroid/content/Context;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-interface {v1, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    .line 24
    :cond_0
    monitor-exit p0

    .line 25
    return-object v1

    .line 26
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    throw v0

    .line 28
    :catchall_0
    move-exception v0

    .line 29
    goto :goto_0
.end method
