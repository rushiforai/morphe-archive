.class public final Lgku;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgks;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgku;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgku;->b:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method private final c()Lglf;
    .locals 1

    .line 1
    iget-object p0, p0, Lgku;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-class v0, Lglf;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lglf;

    .line 14
    .line 15
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lwyx;
    .locals 7

    .line 1
    invoke-direct {p0}, Lgku;->c()Lglf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lgku;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p1, 0x24

    .line 16
    .line 17
    const-string v0, "ContentCacheImpl.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheImpl"

    .line 20
    .line 21
    const-string v2, "getAvailableContentForKeyword"

    .line 22
    .line 23
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Content cache module is unavailable"

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Lxed;->a:Lwyx;

    .line 35
    .line 36
    return-object p0

    .line 37
    :cond_0
    iget-object v0, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lgld;

    .line 44
    .line 45
    iget-object v1, v0, Lgld;->a:Lgle;

    .line 46
    .line 47
    invoke-virtual {v1}, Lgle;->ordinal()I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    const/4 v2, 0x0

    .line 52
    if-eqz v1, :cond_5

    .line 53
    .line 54
    const/4 v3, 0x1

    .line 55
    if-eq v1, v3, :cond_4

    .line 56
    .line 57
    const/4 v3, 0x2

    .line 58
    if-ne v1, v3, :cond_3

    .line 59
    .line 60
    iget-object v0, v0, Lgld;->b:Lgma;

    .line 61
    .line 62
    iget-object v1, v0, Lgma;->c:Lwyz;

    .line 63
    .line 64
    invoke-virtual {v1, p1}, Lwyz;->c(Ljava/lang/Object;)Lwyx;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iget-object v3, v0, Lgma;->d:Ljava/lang/String;

    .line 69
    .line 70
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-eqz v4, :cond_1

    .line 75
    .line 76
    sget-object v1, Lxed;->a:Lwyx;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    invoke-virtual {v1}, Lwyx;->size()I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    invoke-static {v4}, Lwyx;->f(I)Lwys;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    move v5, v2

    .line 88
    :goto_0
    invoke-virtual {v1}, Lwyx;->size()I

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    if-ge v5, v6, :cond_2

    .line 93
    .line 94
    invoke-virtual {v1, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    check-cast v6, Lgli;

    .line 99
    .line 100
    invoke-static {v6, v3}, Lccz;->R(Lgli;Ljava/lang/String;)Lozf;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    add-int/lit8 v5, v5, 0x1

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_2
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    :goto_1
    move-object v3, v1

    .line 115
    check-cast v3, Lxed;

    .line 116
    .line 117
    iget v3, v3, Lxed;->d:I

    .line 118
    .line 119
    iget-object v0, v0, Lgma;->b:Lwze;

    .line 120
    .line 121
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Ljava/lang/Long;

    .line 126
    .line 127
    iget-object v3, p0, Lglf;->f:Lyce;

    .line 128
    .line 129
    new-instance v4, Lgkx;

    .line 130
    .line 131
    invoke-direct {v4, p0, p1, v1, v0}, Lgkx;-><init>(Lglf;Ljava/lang/String;Lwyx;Ljava/lang/Long;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v3, v4}, Lyce;->hV(Ljava/lang/Runnable;)Lycb;

    .line 135
    .line 136
    .line 137
    move-object p1, v1

    .line 138
    goto :goto_2

    .line 139
    :cond_3
    new-instance p0, Ljava/lang/RuntimeException;

    .line 140
    .line 141
    const/4 p1, 0x0

    .line 142
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 143
    .line 144
    .line 145
    throw p0

    .line 146
    :cond_4
    sget-object p1, Lxed;->a:Lwyx;

    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_5
    invoke-virtual {p0, v0}, Lglf;->c(Lgld;)V

    .line 150
    .line 151
    .line 152
    sget-object p1, Lxed;->a:Lwyx;

    .line 153
    .line 154
    :goto_2
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 155
    .line 156
    .line 157
    move-result v0

    .line 158
    if-eqz v0, :cond_6

    .line 159
    .line 160
    iget-object v0, p0, Lglf;->j:Ljava/util/concurrent/atomic/AtomicLong;

    .line 161
    .line 162
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 163
    .line 164
    .line 165
    iget-object p0, p0, Lglf;->d:Lqhw;

    .line 166
    .line 167
    sget-object v0, Lgya;->n:Lgya;

    .line 168
    .line 169
    new-array v1, v2, [Ljava/lang/Object;

    .line 170
    .line 171
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_6
    iget-object v0, p0, Lglf;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 176
    .line 177
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 178
    .line 179
    .line 180
    iget-object p0, p0, Lglf;->d:Lqhw;

    .line 181
    .line 182
    sget-object v0, Lgya;->m:Lgya;

    .line 183
    .line 184
    new-array v1, v2, [Ljava/lang/Object;

    .line 185
    .line 186
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    :goto_3
    move-object p0, p1

    .line 190
    return-object p0
.end method

.method public final b()Z
    .locals 5

    .line 1
    invoke-direct {p0}, Lgku;->c()Lglf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    sget-object p0, Lgku;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lxhd;

    .line 15
    .line 16
    const/16 v1, 0x1a

    .line 17
    .line 18
    const-string v2, "ContentCacheImpl.java"

    .line 19
    .line 20
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheImpl"

    .line 21
    .line 22
    const-string v4, "isEmpty"

    .line 23
    .line 24
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v1, "Content cache module is unavailable"

    .line 31
    .line 32
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v1, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 37
    .line 38
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lgld;

    .line 43
    .line 44
    iget-object v2, v1, Lgld;->a:Lgle;

    .line 45
    .line 46
    invoke-virtual {v2}, Lgle;->ordinal()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_2

    .line 51
    .line 52
    if-eq v2, v0, :cond_3

    .line 53
    .line 54
    const/4 p0, 0x2

    .line 55
    if-ne v2, p0, :cond_1

    .line 56
    .line 57
    iget-object p0, v1, Lgld;->b:Lgma;

    .line 58
    .line 59
    iget-object p0, p0, Lgma;->c:Lwyz;

    .line 60
    .line 61
    invoke-virtual {p0}, Lwvs;->o()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    goto :goto_0

    .line 66
    :cond_1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 67
    .line 68
    const/4 v0, 0x0

    .line 69
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 70
    .line 71
    .line 72
    throw p0

    .line 73
    :cond_2
    invoke-virtual {p0, v1}, Lglf;->c(Lgld;)V

    .line 74
    .line 75
    .line 76
    :cond_3
    :goto_0
    return v0
.end method
