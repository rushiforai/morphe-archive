.class public final Lixf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbl;
.implements Lqkk;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/function/Function;


# instance fields
.field private final c:Lixg;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/personalcontext/NestaSuperInsertItemProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lixf;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Liqs;

    .line 10
    .line 11
    const/16 v1, 0x10

    .line 12
    .line 13
    invoke-direct {v0, v1}, Liqs;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lixf;->b:Ljava/util/function/Function;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    new-instance v0, Liwt;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Liwt;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lixf;->c:Lixg;

    .line 10
    .line 11
    return-void
.end method

.method public static a(Landroid/content/Context;Z)I
    .locals 1

    .line 1
    const v0, 0x1010590

    .line 2
    .line 3
    .line 4
    invoke-static {p0, v0}, Lslw;->z(Landroid/content/Context;I)Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const p0, 0x7f1507a9

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const p0, 0x7f1507a7

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    if-eqz p0, :cond_2

    .line 21
    .line 22
    const p0, 0x7f1507a8

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_2
    const p0, 0x7f1507a6

    .line 27
    .line 28
    .line 29
    :goto_0
    return p0
.end method

.method private final b(Lkbj;Lkbf;Z)Lycb;
    .locals 9

    .line 1
    iget-object v0, p1, Lkbj;->b:Lpfx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-string v0, ""

    .line 21
    .line 22
    :goto_0
    move-object v1, v0

    .line 23
    iget-object v2, p1, Lkbj;->a:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {v1}, Lixf;->c(Ljava/lang/String;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    invoke-static {v2}, Lixf;->c(Ljava/lang/String;)Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_1

    .line 36
    .line 37
    sget-object p0, Lixf;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const/16 p1, 0xae

    .line 46
    .line 47
    const-string p2, "NestaSuperInsertItemProvider.java"

    .line 48
    .line 49
    const-string p3, "com/google/android/apps/inputmethod/libs/personalcontext/NestaSuperInsertItemProvider"

    .line 50
    .line 51
    const-string v0, "provideItemsAsync"

    .line 52
    .line 53
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const-string p1, "Skipping Nesta GboardHint: no text before cursor and no search query."

    .line 60
    .line 61
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    sget-object p0, Lxed;->a:Lwyx;

    .line 65
    .line 66
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_4

    .line 71
    :cond_1
    const-string p1, "NestaSuperInsertItemProvider.provideItemsAsync"

    .line 72
    .line 73
    invoke-static {p1}, Lrxk;->a(Ljava/lang/String;)I

    .line 74
    .line 75
    .line 76
    move-result v6

    .line 77
    :try_start_0
    sget-object v0, Lkbm;->k:Lomh;

    .line 78
    .line 79
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Ljava/lang/Boolean;

    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    const/4 v3, 0x1

    .line 90
    if-eqz v0, :cond_3

    .line 91
    .line 92
    if-eqz p3, :cond_2

    .line 93
    .line 94
    sget-object p3, Lkbm;->n:Lomh;

    .line 95
    .line 96
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p3

    .line 100
    check-cast p3, Ljava/lang/Long;

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_2
    sget-object p3, Lkbm;->o:Lomh;

    .line 104
    .line 105
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object p3

    .line 109
    check-cast p3, Ljava/lang/Long;

    .line 110
    .line 111
    :goto_1
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 112
    .line 113
    .line 114
    move-result-wide v4

    .line 115
    const-wide/16 v7, 0x1

    .line 116
    .line 117
    cmp-long p3, v4, v7

    .line 118
    .line 119
    if-lez p3, :cond_3

    .line 120
    .line 121
    long-to-int p3, v4

    .line 122
    goto :goto_2

    .line 123
    :cond_3
    move p3, v3

    .line 124
    :goto_2
    if-le p3, v3, :cond_4

    .line 125
    .line 126
    new-instance v0, Landroid/os/Bundle;

    .line 127
    .line 128
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 129
    .line 130
    .line 131
    const-string v3, "max_count"

    .line 132
    .line 133
    invoke-virtual {v0, v3, p3}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 134
    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_4
    const/4 v0, 0x0

    .line 138
    :goto_3
    move-object v5, v0

    .line 139
    new-instance v0, Ldqu;

    .line 140
    .line 141
    sget-object v3, Ldqt;->c:Ldqt;

    .line 142
    .line 143
    const/4 v4, 0x0

    .line 144
    invoke-direct/range {v0 .. v5}, Ldqu;-><init>(Ljava/lang/String;Ljava/lang/String;Ldqt;Landroid/os/Bundle;Landroid/os/Bundle;)V

    .line 145
    .line 146
    .line 147
    invoke-static {v0}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    iget-object p0, p0, Lixf;->c:Lixg;

    .line 152
    .line 153
    invoke-interface {p2}, Lkbf;->a()Landroid/content/Context;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    new-instance v4, Lxev;

    .line 158
    .line 159
    invoke-direct {v4, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    invoke-interface {p0, v3, v4}, Lixg;->a(Landroid/content/Context;Ljava/util/Set;)Lycb;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    new-instance v0, Lixb;

    .line 167
    .line 168
    const/4 v5, 0x0

    .line 169
    move-object v4, v1

    .line 170
    move-object v3, v2

    .line 171
    move-object v2, p2

    .line 172
    move v1, p3

    .line 173
    invoke-direct/range {v0 .. v5}, Lixb;-><init>(ILkbf;Ljava/lang/String;Ljava/lang/String;I)V

    .line 174
    .line 175
    .line 176
    sget-object p2, Lyav;->a:Lyav;

    .line 177
    .line 178
    invoke-static {p0, v0, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    new-instance p3, Liwu;

    .line 183
    .line 184
    const/4 v0, 0x2

    .line 185
    invoke-direct {p3, v6, v0}, Liwu;-><init>(II)V

    .line 186
    .line 187
    .line 188
    invoke-interface {p0, p3, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 189
    .line 190
    .line 191
    :goto_4
    return-object p0

    .line 192
    :catchall_0
    move-exception v0

    .line 193
    move-object p0, v0

    .line 194
    invoke-static {p1, v6}, Lrxk;->c(Ljava/lang/String;I)V

    .line 195
    .line 196
    .line 197
    throw p0
.end method

.method private static c(Ljava/lang/String;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {p0}, La;->Z(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method public final d(Landroid/content/Context;)Lkbh;
    .locals 2

    .line 1
    new-instance p0, Lkbh;

    .line 2
    .line 3
    const v0, 0x7f1410c1

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const v0, 0x7f080490

    .line 11
    .line 12
    .line 13
    const-string v1, "nesta"

    .line 14
    .line 15
    invoke-direct {p0, v0, v1, p1}, Lkbh;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;
    .locals 0

    .line 1
    new-instance p3, Lrxm;

    .line 2
    .line 3
    const-string p4, "NestaSuperInsertItemProvider.provideItemForQuery"

    .line 4
    .line 5
    invoke-direct {p3, p4}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 p4, 0x0

    .line 9
    :try_start_0
    invoke-direct {p0, p1, p2, p4}, Lixf;->b(Lkbj;Lkbf;Z)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    invoke-virtual {p3}, Lrxm;->close()V

    .line 14
    .line 15
    .line 16
    return-object p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    :try_start_1
    invoke-virtual {p3}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catchall_1
    move-exception p1

    .line 23
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    throw p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "NestaSuperInsertItemProvider.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "NestaSuperInsertItemProvider.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lixf;->c:Lixg;

    .line 7
    .line 8
    invoke-interface {p0}, Lixg;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Lkbj;Lkbf;Landroid/view/ViewParent;)Lycb;
    .locals 1

    .line 1
    new-instance p3, Lrxm;

    .line 2
    .line 3
    const-string v0, "NestaSuperInsertItemProvider.provideZeroStateSuggestion"

    .line 4
    .line 5
    invoke-direct {p3, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    :try_start_0
    invoke-direct {p0, p1, p2, v0}, Lixf;->b(Lkbj;Lkbf;Z)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    invoke-virtual {p3}, Lrxm;->close()V

    .line 14
    .line 15
    .line 16
    return-object p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    :try_start_1
    invoke-virtual {p3}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catchall_1
    move-exception p1

    .line 23
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    throw p0
.end method

.method public final synthetic j()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final k(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    const p0, 0x7f1410c2

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final synthetic l()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic m()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
