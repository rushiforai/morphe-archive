.class public final Levi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lokk;


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Lqzm;

.field public final b:Ljava/lang/String;

.field private final d:Landroid/content/Context;

.field private final e:Ljava/lang/String;

.field private f:J

.field private g:Landroid/view/inputmethod/EditorInfo;

.field private final h:Loao;

.field private final i:Lphm;

.field private final j:Lqzl;

.field private k:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Levi;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Levi;->f:J

    .line 7
    .line 8
    new-instance v0, Levg;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Levg;-><init>(Levi;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Levi;->h:Loao;

    .line 14
    .line 15
    new-instance v0, Levh;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Levh;-><init>(Levi;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Levi;->i:Lphm;

    .line 21
    .line 22
    new-instance v0, Lfhm;

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    invoke-direct {v0, p0, v1}, Lfhm;-><init>(Levi;I)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Levi;->j:Lqzl;

    .line 29
    .line 30
    iput-object p1, p0, Levi;->d:Landroid/content/Context;

    .line 31
    .line 32
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    iput-object v0, p0, Levi;->a:Lqzm;

    .line 37
    .line 38
    const v0, 0x7f140a7f

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iput-object v0, p0, Levi;->e:Ljava/lang/String;

    .line 46
    .line 47
    const v0, 0x7f140a82

    .line 48
    .line 49
    .line 50
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Levi;->b:Ljava/lang/String;

    .line 55
    .line 56
    return-void
.end method

.method public static c(Lqzm;Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-static {}, Loaq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    const v0, 0x7f140a82

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, p1, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const v2, 0x7f140a7f

    .line 15
    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0, p1, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    if-eqz p1, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0, v2, v3}, Lcgm;->x(IZ)Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-eqz p1, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, v2, v3}, Lcgm;->q(IZ)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {p0, p1, v2}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-eqz v1, :cond_1

    .line 53
    .line 54
    invoke-virtual {p0, p1, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_1

    .line 59
    .line 60
    invoke-virtual {p0, v0, v3}, Lcgm;->x(IZ)Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_1

    .line 65
    .line 66
    invoke-virtual {p0, v0, v3}, Lcgm;->q(IZ)V

    .line 67
    .line 68
    .line 69
    :cond_1
    :goto_0
    return-void
.end method

.method private final t()Loki;
    .locals 1

    .line 1
    iget-object p0, p0, Levi;->k:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Delegate is null"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method


# virtual methods
.method public final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Levi;->a:Lqzm;

    .line 2
    .line 3
    iget-object v1, p0, Levi;->b:Ljava/lang/String;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {v0, v1, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 7
    .line 8
    .line 9
    move-result v3

    .line 10
    if-eqz v3, :cond_0

    .line 11
    .line 12
    invoke-static {v0, v1}, Levi;->c(Lqzm;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Levi;->e:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v0, p0, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    invoke-static {v0, p0}, Levi;->c(Lqzm;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    :goto_0
    return-void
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

.method public final e()V
    .locals 10

    .line 1
    iget-object v0, p0, Levi;->g:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-wide v1, p0, Levi;->f:J

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-virtual {p0, v3, v0}, Levi;->gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J

    .line 9
    .line 10
    .line 11
    move-result-wide v3

    .line 12
    cmp-long v0, v1, v3

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    sget-object v0, Levi;->c:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const/16 v5, 0xdb

    .line 25
    .line 26
    const-string v6, "EmojiAndGlobeKeyExtension.java"

    .line 27
    .line 28
    const-string v7, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 29
    .line 30
    const-string v8, "maybeUpdateKeyboardState"

    .line 31
    .line 32
    invoke-interface {v0, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lxhd;

    .line 37
    .line 38
    sget-object v5, Lqgd;->a:Lxhg;

    .line 39
    .line 40
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    const/4 v6, 0x5

    .line 45
    new-array v7, v6, [Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v8, 0x0

    .line 48
    aput-object v5, v7, v8

    .line 49
    .line 50
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    const/4 v8, 0x1

    .line 55
    aput-object v5, v7, v8

    .line 56
    .line 57
    not-long v8, v1

    .line 58
    and-long/2addr v8, v3

    .line 59
    const-string v5, ","

    .line 60
    .line 61
    invoke-static {v8, v9, v5}, Lqev;->D(JLjava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    const/4 v9, 0x2

    .line 66
    aput-object v8, v7, v9

    .line 67
    .line 68
    not-long v8, v3

    .line 69
    and-long/2addr v8, v1

    .line 70
    invoke-static {v8, v9, v5}, Lqev;->D(JLjava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v8

    .line 74
    const/4 v9, 0x3

    .line 75
    aput-object v8, v7, v9

    .line 76
    .line 77
    invoke-static {v3, v4, v5}, Lqev;->D(JLjava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    const/4 v8, 0x4

    .line 82
    aput-object v5, v7, v8

    .line 83
    .line 84
    invoke-static {v7, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    const-string v6, "0x%08x->0x%08x (enabled:%s, disabled:%s, now:%s)"

    .line 89
    .line 90
    invoke-static {v6, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    const-string v6, "format(...)"

    .line 95
    .line 96
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    const-string v6, "Changing states %s"

    .line 100
    .line 101
    invoke-interface {v0, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    :cond_0
    xor-long v5, v1, v3

    .line 105
    .line 106
    and-long/2addr v3, v5

    .line 107
    const-wide/16 v7, 0x0

    .line 108
    .line 109
    cmp-long v0, v3, v7

    .line 110
    .line 111
    if-eqz v0, :cond_1

    .line 112
    .line 113
    invoke-direct {p0}, Levi;->t()Loki;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    const/16 v9, -0x2729

    .line 118
    .line 119
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    invoke-static {v9, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    invoke-virtual {v0, v3}, Loki;->O(Lojj;)V

    .line 128
    .line 129
    .line 130
    :cond_1
    and-long/2addr v1, v5

    .line 131
    cmp-long v0, v1, v7

    .line 132
    .line 133
    if-eqz v0, :cond_2

    .line 134
    .line 135
    invoke-direct {p0}, Levi;->t()Loki;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    const/16 v0, -0x272a

    .line 140
    .line 141
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 150
    .line 151
    .line 152
    :cond_2
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    sget-object p1, Levi;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 p3, 0x93

    .line 10
    .line 11
    const-string p4, "EmojiAndGlobeKeyExtension.java"

    .line 12
    .line 13
    const-string p5, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 14
    .line 15
    const-string v0, "onActivate"

    .line 16
    .line 17
    invoke-interface {p1, p5, v0, p3, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    invoke-interface {p1}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iput-object p2, p0, Levi;->g:Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    const/4 p0, 0x1

    .line 29
    return p0
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "EmojiAndGlobeKeyExtension.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "EmojiAndGlobeKeyExtension.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Levi;->c:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Lxhd;

    .line 15
    .line 16
    const-string v0, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0x64

    .line 21
    .line 22
    invoke-interface {p2, v0, v1, v2, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string p2, "%s"

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-interface {p1, p2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    sget-object p1, Lnqi;->a:Lnqi;

    .line 38
    .line 39
    iget-object p2, p0, Levi;->h:Loao;

    .line 40
    .line 41
    invoke-virtual {p2, p1}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    iget-object p2, p0, Levi;->i:Lphm;

    .line 45
    .line 46
    invoke-virtual {p2, p1}, Lphm;->d(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iget-object p2, p0, Levi;->a:Lqzm;

    .line 50
    .line 51
    iget-object v0, p0, Levi;->j:Lqzl;

    .line 52
    .line 53
    iget-object v1, p0, Levi;->b:Ljava/lang/String;

    .line 54
    .line 55
    iget-object v2, p0, Levi;->e:Ljava/lang/String;

    .line 56
    .line 57
    filled-new-array {v1, v2}, [Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-virtual {p2, v0, v1}, Lqzm;->ac(Lqzl;[Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 65
    .line 66
    .line 67
    move-result-object p2

    .line 68
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 69
    .line 70
    new-instance v0, Lbwq;

    .line 71
    .line 72
    const/4 v1, 0x5

    .line 73
    invoke-direct {v0, p0, p1, v1}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p2, v0}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 77
    .line 78
    .line 79
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :catchall_0
    move-exception p0

    .line 84
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "EmojiAndGlobeKeyExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "EmojiAndGlobeKeyExtension.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v1, Levi;->c:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lxhd;

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 17
    .line 18
    const-string v3, "onDestroy"

    .line 19
    .line 20
    const/16 v4, 0x74

    .line 21
    .line 22
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "%s"

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Levi;->h:Loao;

    .line 38
    .line 39
    invoke-virtual {v0}, Loao;->f()V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Levi;->i:Lphm;

    .line 43
    .line 44
    invoke-virtual {v0}, Lphm;->f()V

    .line 45
    .line 46
    .line 47
    iget-object v0, p0, Levi;->a:Lqzm;

    .line 48
    .line 49
    iget-object v1, p0, Levi;->j:Lqzl;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Lqzm;->ag(Lqzl;)V

    .line 52
    .line 53
    .line 54
    const/4 v0, 0x0

    .line 55
    iput-object v0, p0, Levi;->k:Loki;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    .line 57
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :catchall_0
    move-exception p0

    .line 62
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 63
    .line 64
    .line 65
    throw p0
.end method

.method public final synthetic gd(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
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

.method public final gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 5

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    iput-wide v0, p0, Levi;->f:J

    .line 4
    .line 5
    iget-object p1, p0, Levi;->d:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {v0, v1}, Lpiq;->p(Z)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/4 v2, 0x0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Levi;->a:Lqzm;

    .line 20
    .line 21
    iget-object v3, p0, Levi;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {v0, v3, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    move v0, v1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v0, v2

    .line 32
    :goto_0
    iget-object v3, p0, Levi;->a:Lqzm;

    .line 33
    .line 34
    iget-object v4, p0, Levi;->e:Ljava/lang/String;

    .line 35
    .line 36
    invoke-virtual {v3, v4, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-eqz v3, :cond_1

    .line 41
    .line 42
    if-eqz v0, :cond_2

    .line 43
    .line 44
    invoke-static {}, Loaq;->e()Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-nez v3, :cond_2

    .line 49
    .line 50
    :cond_1
    move v1, v2

    .line 51
    :cond_2
    invoke-static {p1, p2}, Lojo;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-eqz v2, :cond_3

    .line 56
    .line 57
    sget-object v2, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 58
    .line 59
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    const-string v2, "disallowEmojiSwitchKey"

    .line 64
    .line 65
    invoke-static {p1, v2, p2}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-nez p1, :cond_3

    .line 70
    .line 71
    iget-wide p1, p0, Levi;->f:J

    .line 72
    .line 73
    const-wide v2, 0x4200000000L

    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    or-long/2addr v2, p1

    .line 79
    iput-wide v2, p0, Levi;->f:J

    .line 80
    .line 81
    if-eqz v1, :cond_3

    .line 82
    .line 83
    const-wide v1, 0x5200000000L

    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    or-long/2addr p1, v1

    .line 89
    iput-wide p1, p0, Levi;->f:J

    .line 90
    .line 91
    :cond_3
    if-eqz v0, :cond_4

    .line 92
    .line 93
    iget-wide p1, p0, Levi;->f:J

    .line 94
    .line 95
    const-wide/16 v0, 0x400

    .line 96
    .line 97
    or-long/2addr p1, v0

    .line 98
    iput-wide p1, p0, Levi;->f:J

    .line 99
    .line 100
    :cond_4
    iget-wide p0, p0, Levi;->f:J

    .line 101
    .line 102
    return-wide p0
.end method

.method public final synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hG(Loki;)V
    .locals 5

    .line 1
    sget-object v0, Levi;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x7e

    .line 10
    .line 11
    const-string v2, "EmojiAndGlobeKeyExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 14
    .line 15
    const-string v4, "setBasicExtensionDelegate"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "%s"

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Levi;->k:Loki;

    .line 33
    .line 34
    return-void
.end method

.method public final synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public final hp()V
    .locals 5

    .line 1
    sget-object v0, Levi;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x9a

    .line 10
    .line 11
    const-string v2, "EmojiAndGlobeKeyExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 14
    .line 15
    const-string v4, "onDeactivate"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Levi;->g:Landroid/view/inputmethod/EditorInfo;

    .line 28
    .line 29
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 4

    .line 1
    sget-object p2, Levi;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p2, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0xa0

    .line 10
    .line 11
    const-string v1, "EmojiAndGlobeKeyExtension.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/latin/emojiandglobekey/EmojiAndGlobeKeyExtension"

    .line 14
    .line 15
    const-string v3, "onUpdateEditorInfo"

    .line 16
    .line 17
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    check-cast p2, Lxhd;

    .line 22
    .line 23
    invoke-interface {p2}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iget-object p2, p0, Levi;->g:Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    if-eqz p2, :cond_0

    .line 29
    .line 30
    iput-object p1, p0, Levi;->g:Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    invoke-virtual {p0}, Levi;->e()V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final n()Z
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
