.class public final Ljzh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final g:Lxhg;


# instance fields
.field public final a:Lpac;

.field public b:Ljava/lang/Runnable;

.field public c:Z

.field public d:Z

.field public e:I

.field public final f:Lrrg;

.field private final h:Landroid/content/Context;

.field private final i:Landroid/os/Handler;

.field private j:Z

.field private k:J

.field private l:Ljava/lang/String;

.field private m:[Ljava/lang/String;

.field private n:Ljyo;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/suggestion/SpellCheckerSuggestionHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljzh;->g:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpac;)V
    .locals 3

    .line 1
    new-instance v0, Landroid/os/Handler;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const-wide/16 v1, -0x1

    .line 10
    .line 11
    iput-wide v1, p0, Ljzh;->k:J

    .line 12
    .line 13
    iput-object p1, p0, Ljzh;->h:Landroid/content/Context;

    .line 14
    .line 15
    iput-object p2, p0, Ljzh;->a:Lpac;

    .line 16
    .line 17
    new-instance p1, Lrrg;

    .line 18
    .line 19
    invoke-direct {p1, p2}, Lrrg;-><init>(Lpac;)V

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Ljzh;->f:Lrrg;

    .line 23
    .line 24
    iput-object v0, p0, Ljzh;->i:Landroid/os/Handler;

    .line 25
    .line 26
    invoke-direct {p0}, Ljzh;->j()V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public static final h(I)Z
    .locals 1

    .line 1
    const v0, -0x61a81

    .line 2
    .line 3
    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const v0, -0x61a82

    .line 7
    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    const v0, -0x61a83

    .line 12
    .line 13
    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const v0, -0x61a84

    .line 17
    .line 18
    .line 19
    if-eq p0, v0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method private final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljzh;->b:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Ljzh;->i:Landroid/os/Handler;

    .line 6
    .line 7
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Ljzh;->b:Ljava/lang/Runnable;

    .line 12
    .line 13
    return-void
.end method

.method private final j()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljzh;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Ljzh;->h:Landroid/content/Context;

    .line 8
    .line 9
    sget-object v1, Lnxq;->a:Lnxr;

    .line 10
    .line 11
    invoke-interface {v1, v0}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const v1, 0x7f0404dc

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    invoke-static {v0, v1, v2}, Lrrl;->b(Landroid/content/res/Resources$Theme;II)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    sget v1, Lbky;->a:I

    .line 28
    .line 29
    const v1, 0xffffff

    .line 30
    .line 31
    .line 32
    and-int/2addr v0, v1

    .line 33
    const/high16 v1, -0x67000000

    .line 34
    .line 35
    or-int/2addr v0, v1

    .line 36
    iput v0, p0, Ljzh;->e:I

    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method private final k()V
    .locals 3

    .line 1
    iget-object v0, p0, Ljzh;->f:Lrrg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrrg;->n()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iput-boolean v0, p0, Ljzh;->c:Z

    .line 8
    .line 9
    invoke-direct {p0}, Ljzh;->i()V

    .line 10
    .line 11
    .line 12
    new-instance v0, Lgjt;

    .line 13
    .line 14
    const/16 v1, 0xa

    .line 15
    .line 16
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ljzh;->b:Ljava/lang/Runnable;

    .line 20
    .line 21
    iget-object p0, p0, Ljzh;->i:Landroid/os/Handler;

    .line 22
    .line 23
    const-wide/16 v1, 0xc8

    .line 24
    .line 25
    invoke-virtual {p0, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method private final l(IIII)Z
    .locals 0

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    if-ltz p4, :cond_0

    .line 4
    .line 5
    if-gt p1, p4, :cond_0

    .line 6
    .line 7
    if-ge p2, p3, :cond_1

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Ljzh;->a:Lpac;

    .line 10
    .line 11
    invoke-interface {p0}, Lpac;->J()V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljzh;->a:Lpac;

    .line 2
    .line 3
    invoke-interface {p0}, Lpac;->j()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(ZZ)V
    .locals 3

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Ljzh;->i()V

    .line 4
    .line 5
    .line 6
    :cond_0
    iget-object p0, p0, Ljzh;->a:Lpac;

    .line 7
    .line 8
    new-instance p1, Lqey;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    if-eqz p2, :cond_1

    .line 12
    .line 13
    move-object p2, v0

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    sget-object p2, Lria;->a:Ljava/lang/Object;

    .line 16
    .line 17
    :goto_0
    const v1, -0x61a80

    .line 18
    .line 19
    .line 20
    const v2, 0x7fffffff

    .line 21
    .line 22
    .line 23
    invoke-direct {p1, v1, v0, p2, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    new-instance p2, Lojj;

    .line 27
    .line 28
    invoke-direct {p2}, Lojj;-><init>()V

    .line 29
    .line 30
    .line 31
    sget-object v0, Lqdz;->a:Lqdz;

    .line 32
    .line 33
    iput-object v0, p2, Lojj;->a:Lqdz;

    .line 34
    .line 35
    invoke-virtual {p2}, Lojj;->r()V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p2, p1}, Lojj;->o(Lqey;)V

    .line 39
    .line 40
    .line 41
    invoke-interface {p0, p2}, Lpac;->h(Lojj;)V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final c(Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lodi;->ad(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iput-boolean p1, p0, Ljzh;->j:Z

    .line 6
    .line 7
    invoke-direct {p0}, Ljzh;->j()V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Ljzh;->k()V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Ljzh;->a:Lpac;

    .line 14
    .line 15
    invoke-interface {p1}, Lpac;->dB()Lmrd;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p1}, Lmrd;->t()Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    xor-int/lit8 p1, p1, 0x1

    .line 24
    .line 25
    iput-boolean p1, p0, Ljzh;->d:Z

    .line 26
    .line 27
    return-void
.end method

.method public final d(Lpgc;)V
    .locals 9

    .line 1
    iget-object v0, p1, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    sget-object v1, Lpgb;->b:Lpgb;

    .line 4
    .line 5
    if-eq v0, v1, :cond_9

    .line 6
    .line 7
    sget-object v1, Lpgb;->f:Lpgb;

    .line 8
    .line 9
    if-eq v0, v1, :cond_9

    .line 10
    .line 11
    sget-object v1, Lpgb;->h:Lpgb;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    const/4 v3, 0x1

    .line 15
    if-ne v0, v1, :cond_0

    .line 16
    .line 17
    const-string v4, "user_history_update_instruction"

    .line 18
    .line 19
    const-class v5, Lqhg;

    .line 20
    .line 21
    invoke-virtual {p1, v4, v5}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    iput-boolean v2, p0, Ljzh;->c:Z

    .line 28
    .line 29
    iget-object p1, p0, Ljzh;->f:Lrrg;

    .line 30
    .line 31
    invoke-virtual {p1}, Lrrg;->l()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v3, v3}, Ljzh;->b(ZZ)V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :cond_0
    iget-object p1, p0, Ljzh;->f:Lrrg;

    .line 39
    .line 40
    invoke-virtual {p1}, Lrrg;->m()Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_1

    .line 45
    .line 46
    invoke-virtual {p1}, Lrrg;->n()Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-eqz v4, :cond_1

    .line 51
    .line 52
    move v4, v3

    .line 53
    goto :goto_0

    .line 54
    :cond_1
    move v4, v2

    .line 55
    :goto_0
    iget-boolean v5, p0, Ljzh;->c:Z

    .line 56
    .line 57
    const/4 v6, -0x1

    .line 58
    if-eqz v5, :cond_2

    .line 59
    .line 60
    invoke-virtual {p1}, Lrrg;->h()I

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    invoke-virtual {p1}, Lrrg;->g()I

    .line 65
    .line 66
    .line 67
    move-result v7

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    move v5, v6

    .line 70
    move v7, v5

    .line 71
    :goto_1
    sget-object v8, Lpgb;->d:Lpgb;

    .line 72
    .line 73
    if-eq v0, v8, :cond_3

    .line 74
    .line 75
    if-eq v0, v1, :cond_3

    .line 76
    .line 77
    invoke-virtual {p0, v3}, Ljzh;->e(Z)V

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_3
    invoke-virtual {p1}, Lrrg;->l()V

    .line 82
    .line 83
    .line 84
    invoke-direct {p0}, Ljzh;->k()V

    .line 85
    .line 86
    .line 87
    :goto_2
    invoke-virtual {p1}, Lrrg;->m()Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eqz v0, :cond_4

    .line 92
    .line 93
    invoke-virtual {p1}, Lrrg;->n()Z

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    if-eqz v0, :cond_4

    .line 98
    .line 99
    move v0, v3

    .line 100
    goto :goto_3

    .line 101
    :cond_4
    move v0, v2

    .line 102
    :goto_3
    invoke-virtual {p0}, Ljzh;->g()Z

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    if-eqz v1, :cond_6

    .line 107
    .line 108
    if-eqz v4, :cond_9

    .line 109
    .line 110
    if-nez v0, :cond_5

    .line 111
    .line 112
    invoke-virtual {p0}, Ljzh;->a()V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, v3, v3}, Ljzh;->b(ZZ)V

    .line 116
    .line 117
    .line 118
    invoke-direct {p0, v5, v7, v6, v6}, Ljzh;->l(IIII)Z

    .line 119
    .line 120
    .line 121
    goto :goto_4

    .line 122
    :cond_5
    invoke-virtual {p1}, Lrrg;->h()I

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    invoke-virtual {p1}, Lrrg;->g()I

    .line 127
    .line 128
    .line 129
    move-result p1

    .line 130
    invoke-direct {p0, v5, v7, v0, p1}, Ljzh;->l(IIII)Z

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    if-eqz p1, :cond_9

    .line 135
    .line 136
    invoke-virtual {p0}, Ljzh;->a()V

    .line 137
    .line 138
    .line 139
    invoke-virtual {p0, v2, v3}, Ljzh;->b(ZZ)V

    .line 140
    .line 141
    .line 142
    goto :goto_4

    .line 143
    :cond_6
    if-eqz v4, :cond_9

    .line 144
    .line 145
    if-nez v0, :cond_7

    .line 146
    .line 147
    invoke-virtual {p0, v3, v3}, Ljzh;->b(ZZ)V

    .line 148
    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_7
    invoke-virtual {p1}, Lrrg;->g()I

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    if-gt v5, v0, :cond_8

    .line 156
    .line 157
    invoke-virtual {p1}, Lrrg;->h()I

    .line 158
    .line 159
    .line 160
    move-result p1

    .line 161
    if-ge v7, p1, :cond_9

    .line 162
    .line 163
    :cond_8
    invoke-virtual {p0, v2, v3}, Ljzh;->b(ZZ)V

    .line 164
    .line 165
    .line 166
    :cond_9
    :goto_4
    return-void
.end method

.method public final e(Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljzh;->i()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Ljzh;->c:Z

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0, p1}, Ljzh;->b(ZZ)V

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Ljzh;->f:Lrrg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lrrg;->l()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Ljzh;->g()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Ljzh;->a()V

    .line 24
    .line 25
    .line 26
    :cond_0
    iput-boolean v0, p0, Ljzh;->c:Z

    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public final f(Lojj;)Z
    .locals 14

    .line 1
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget v0, v0, Lqey;->c:I

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    const-wide/16 v3, -0x1

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    return v1

    .line 16
    :pswitch_0
    iget-object v0, p0, Ljzh;->f:Lrrg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lrrg;->k()Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v8

    .line 28
    invoke-virtual {v0}, Lrrg;->o()[Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v9

    .line 32
    sget-object v0, Lrie;->a:Ljava/lang/Boolean;

    .line 33
    .line 34
    const-string v10, "zz"

    .line 35
    .line 36
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v6, Lrie;

    .line 41
    .line 42
    sget-object v7, Lrid;->d:Lrid;

    .line 43
    .line 44
    const/4 v11, 0x1

    .line 45
    const/4 v12, 0x0

    .line 46
    invoke-direct/range {v6 .. v12}, Lrie;-><init>(Lrid;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;ZI)V

    .line 47
    .line 48
    .line 49
    const-string v1, "SpellCheckerSuggestionNotification.notifyAddToDict->NotificationCenter.notify"

    .line 50
    .line 51
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    :try_start_0
    invoke-virtual {v0, v6}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    .line 56
    .line 57
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :catchall_0
    move-exception v0

    .line 62
    move-object p0, v0

    .line 63
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_0
    :goto_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    if-eqz p1, :cond_4

    .line 72
    .line 73
    iget p1, p1, Lqey;->c:I

    .line 74
    .line 75
    const v0, -0x61a82

    .line 76
    .line 77
    .line 78
    if-ne p1, v0, :cond_4

    .line 79
    .line 80
    iget-object p1, p0, Ljzh;->f:Lrrg;

    .line 81
    .line 82
    const-string v0, "SpellCheckerSuggestionHandler.java"

    .line 83
    .line 84
    invoke-virtual {p1}, Lrrg;->k()Ljava/lang/CharSequence;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    if-nez v1, :cond_1

    .line 89
    .line 90
    sget-object p1, Ljzh;->g:Lxhg;

    .line 91
    .line 92
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Lxhd;

    .line 97
    .line 98
    const-string v1, "com/google/android/apps/inputmethod/libs/spellchecker/suggestion/SpellCheckerSuggestionHandler"

    .line 99
    .line 100
    const-string v2, "addToDictionary"

    .line 101
    .line 102
    const/16 v6, 0x106

    .line 103
    .line 104
    invoke-interface {p1, v1, v2, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    check-cast p1, Lxhd;

    .line 109
    .line 110
    const-string v0, "Current typo sequence is null."

    .line 111
    .line 112
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    goto/16 :goto_3

    .line 116
    .line 117
    :cond_1
    invoke-static {}, Ljym;->a()Ljyl;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    iput-object v4, p0, Ljzh;->l:Ljava/lang/String;

    .line 126
    .line 127
    invoke-virtual {p1}, Lrrg;->o()[Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    iput-object p1, p0, Ljzh;->m:[Ljava/lang/String;

    .line 132
    .line 133
    if-eqz v3, :cond_2

    .line 134
    .line 135
    iget-object p1, p0, Ljzh;->l:Ljava/lang/String;

    .line 136
    .line 137
    if-eqz p1, :cond_2

    .line 138
    .line 139
    invoke-virtual {v3, p1}, Ljyl;->b(Ljava/lang/String;)Ljyo;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    iput-object p1, p0, Ljzh;->n:Ljyo;

    .line 144
    .line 145
    iget-object p1, p0, Ljzh;->l:Ljava/lang/String;

    .line 146
    .line 147
    invoke-virtual {v3, p1}, Ljyl;->d(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    goto :goto_1

    .line 151
    :cond_2
    iput-object v2, p0, Ljzh;->n:Ljyo;

    .line 152
    .line 153
    sget-object p1, Ljzh;->g:Lxhg;

    .line 154
    .line 155
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    check-cast p1, Lxhd;

    .line 160
    .line 161
    const-string v2, "com/google/android/apps/inputmethod/libs/spellchecker/suggestion/SpellCheckerSuggestionHandler"

    .line 162
    .line 163
    const-string v3, "addToDictionary"

    .line 164
    .line 165
    const/16 v4, 0x112

    .line 166
    .line 167
    invoke-interface {p1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    check-cast p1, Lxhd;

    .line 172
    .line 173
    const-string v0, "No active spell checker cache."

    .line 174
    .line 175
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    :goto_1
    invoke-virtual {p0}, Ljzh;->g()Z

    .line 179
    .line 180
    .line 181
    move-result p1

    .line 182
    if-eqz p1, :cond_3

    .line 183
    .line 184
    invoke-virtual {p0}, Ljzh;->a()V

    .line 185
    .line 186
    .line 187
    :cond_3
    iget-object p1, p0, Ljzh;->h:Landroid/content/Context;

    .line 188
    .line 189
    sget v0, Lqtt;->c:I

    .line 190
    .line 191
    new-instance v2, Lqtw;

    .line 192
    .line 193
    invoke-direct {v2, p1}, Lqtw;-><init>(Landroid/content/Context;)V

    .line 194
    .line 195
    .line 196
    :try_start_1
    new-instance v6, Lqtn;

    .line 197
    .line 198
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v9

    .line 202
    const-string v10, ""

    .line 203
    .line 204
    sget-object v11, Lskw;->d:Lskw;

    .line 205
    .line 206
    const-string v12, ""

    .line 207
    .line 208
    const-wide/16 v7, -0x1

    .line 209
    .line 210
    invoke-direct/range {v6 .. v12}, Lqtn;-><init>(JLjava/lang/String;Ljava/lang/String;Lskw;Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v2, v6}, Lqtt;->b(Lqtn;)J

    .line 214
    .line 215
    .line 216
    move-result-wide v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 217
    invoke-virtual {v2}, Lqtt;->close()V

    .line 218
    .line 219
    .line 220
    goto :goto_3

    .line 221
    :catchall_1
    move-exception v0

    .line 222
    move-object p0, v0

    .line 223
    :try_start_2
    invoke-virtual {v2}, Lqtt;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 224
    .line 225
    .line 226
    goto :goto_2

    .line 227
    :catchall_2
    move-exception v0

    .line 228
    move-object p1, v0

    .line 229
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 230
    .line 231
    .line 232
    :goto_2
    throw p0

    .line 233
    :cond_4
    :goto_3
    iput-wide v3, p0, Ljzh;->k:J

    .line 234
    .line 235
    goto/16 :goto_b

    .line 236
    .line 237
    :pswitch_1
    iget-object v8, p0, Ljzh;->l:Ljava/lang/String;

    .line 238
    .line 239
    if-eqz v8, :cond_5

    .line 240
    .line 241
    iget-object v9, p0, Ljzh;->m:[Ljava/lang/String;

    .line 242
    .line 243
    sget-object p1, Lrie;->a:Ljava/lang/Boolean;

    .line 244
    .line 245
    const-string v10, "zz"

    .line 246
    .line 247
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    new-instance v6, Lrie;

    .line 252
    .line 253
    sget-object v7, Lrid;->e:Lrid;

    .line 254
    .line 255
    const/4 v11, 0x1

    .line 256
    const/4 v12, 0x0

    .line 257
    invoke-direct/range {v6 .. v12}, Lrie;-><init>(Lrid;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;ZI)V

    .line 258
    .line 259
    .line 260
    const-string v0, "SpellCheckerSuggestionNotification.notifyUndoAddToDict->NotificationCenter.notify"

    .line 261
    .line 262
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    :try_start_3
    invoke-virtual {p1, v6}, Lqpm;->k(Lqph;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 266
    .line 267
    .line 268
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 269
    .line 270
    .line 271
    goto :goto_4

    .line 272
    :catchall_3
    move-exception v0

    .line 273
    move-object p0, v0

    .line 274
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 275
    .line 276
    .line 277
    throw p0

    .line 278
    :cond_5
    :goto_4
    iget-wide v0, p0, Ljzh;->k:J

    .line 279
    .line 280
    cmp-long p1, v0, v3

    .line 281
    .line 282
    if-eqz p1, :cond_12

    .line 283
    .line 284
    iget-object p1, p0, Ljzh;->h:Landroid/content/Context;

    .line 285
    .line 286
    sget v0, Lqtt;->c:I

    .line 287
    .line 288
    new-instance v1, Lqtw;

    .line 289
    .line 290
    invoke-direct {v1, p1}, Lqtw;-><init>(Landroid/content/Context;)V

    .line 291
    .line 292
    .line 293
    :try_start_4
    iget-wide v6, p0, Ljzh;->k:J

    .line 294
    .line 295
    invoke-virtual {v1, v6, v7}, Lqtt;->e(J)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 296
    .line 297
    .line 298
    invoke-virtual {v1}, Lqtt;->close()V

    .line 299
    .line 300
    .line 301
    iput-wide v3, p0, Ljzh;->k:J

    .line 302
    .line 303
    invoke-static {}, Ljym;->a()Ljyl;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    if-nez p1, :cond_6

    .line 308
    .line 309
    sget-object p0, Ljzh;->g:Lxhg;

    .line 310
    .line 311
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    check-cast p0, Lxhd;

    .line 316
    .line 317
    const-string p1, "com/google/android/apps/inputmethod/libs/spellchecker/suggestion/SpellCheckerSuggestionHandler"

    .line 318
    .line 319
    const-string v0, "undoAddToDictionary"

    .line 320
    .line 321
    const/16 v1, 0x12c

    .line 322
    .line 323
    const-string v2, "SpellCheckerSuggestionHandler.java"

    .line 324
    .line 325
    invoke-interface {p0, p1, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    check-cast p0, Lxhd;

    .line 330
    .line 331
    const-string p1, "No active spell checker cache."

    .line 332
    .line 333
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    goto/16 :goto_b

    .line 337
    .line 338
    :cond_6
    iget-object v0, p0, Ljzh;->l:Ljava/lang/String;

    .line 339
    .line 340
    monitor-enter p1

    .line 341
    :try_start_5
    iput-boolean v5, p1, Ljyl;->c:Z

    .line 342
    .line 343
    iget-object v1, p1, Ljyl;->b:Landroid/util/LruCache;

    .line 344
    .line 345
    invoke-virtual {v1, v0}, Landroid/util/LruCache;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    monitor-exit p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 349
    :try_start_6
    iget-object v1, p1, Ljyl;->g:Ljava/util/concurrent/BlockingQueue;

    .line 350
    .line 351
    invoke-interface {v1, v0}, Ljava/util/concurrent/BlockingQueue;->put(Ljava/lang/Object;)V

    .line 352
    .line 353
    .line 354
    iput-object v0, p1, Ljyl;->h:Ljava/lang/String;
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_0

    .line 355
    .line 356
    :catch_0
    iget-object v0, p0, Ljzh;->n:Ljyo;

    .line 357
    .line 358
    iget-object p0, p0, Ljzh;->l:Ljava/lang/String;

    .line 359
    .line 360
    if-eqz v0, :cond_7

    .line 361
    .line 362
    invoke-virtual {p1, p0, v0}, Ljyl;->e(Ljava/lang/String;Ljyo;)V

    .line 363
    .line 364
    .line 365
    goto/16 :goto_b

    .line 366
    .line 367
    :cond_7
    sget-object v0, Ljyo;->b:Ljyo;

    .line 368
    .line 369
    invoke-virtual {p1, p0, v0}, Ljyl;->e(Ljava/lang/String;Ljyo;)V

    .line 370
    .line 371
    .line 372
    goto/16 :goto_b

    .line 373
    .line 374
    :goto_5
    :try_start_7
    monitor-exit p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 375
    throw p0

    .line 376
    :catchall_4
    move-exception v0

    .line 377
    move-object p0, v0

    .line 378
    goto :goto_5

    .line 379
    :catchall_5
    move-exception v0

    .line 380
    move-object p0, v0

    .line 381
    :try_start_8
    invoke-virtual {v1}, Lqtt;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_6

    .line 382
    .line 383
    .line 384
    goto :goto_6

    .line 385
    :catchall_6
    move-exception v0

    .line 386
    move-object p1, v0

    .line 387
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 388
    .line 389
    .line 390
    :goto_6
    throw p0

    .line 391
    :pswitch_2
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 392
    .line 393
    .line 394
    move-result-object p1

    .line 395
    if-eqz p1, :cond_12

    .line 396
    .line 397
    iget v3, p1, Lqey;->c:I

    .line 398
    .line 399
    const v4, -0x61a81

    .line 400
    .line 401
    .line 402
    if-eq v3, v4, :cond_8

    .line 403
    .line 404
    const v6, -0x61a84

    .line 405
    .line 406
    .line 407
    if-ne v3, v6, :cond_12

    .line 408
    .line 409
    move v3, v6

    .line 410
    :cond_8
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 411
    .line 412
    instance-of v6, p1, Ljava/lang/String;

    .line 413
    .line 414
    if-nez v6, :cond_9

    .line 415
    .line 416
    sget-object p0, Ljzh;->g:Lxhg;

    .line 417
    .line 418
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    check-cast p0, Lxhd;

    .line 423
    .line 424
    const-string p1, "com/google/android/apps/inputmethod/libs/spellchecker/suggestion/SpellCheckerSuggestionHandler"

    .line 425
    .line 426
    const-string v0, "selectSuggestion"

    .line 427
    .line 428
    const/16 v1, 0xcd

    .line 429
    .line 430
    const-string v2, "SpellCheckerSuggestionHandler.java"

    .line 431
    .line 432
    invoke-interface {p0, p1, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    check-cast p0, Lxhd;

    .line 437
    .line 438
    const-string p1, "SPELL/GRAMMAR_CHECK_SELECT_SUGGESTION received with bad key data."

    .line 439
    .line 440
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    goto/16 :goto_b

    .line 444
    .line 445
    :cond_9
    check-cast p1, Ljava/lang/String;

    .line 446
    .line 447
    iget-object v6, p0, Ljzh;->f:Lrrg;

    .line 448
    .line 449
    invoke-virtual {v6}, Lrrg;->k()Ljava/lang/CharSequence;

    .line 450
    .line 451
    .line 452
    move-result-object v7

    .line 453
    if-eqz v7, :cond_e

    .line 454
    .line 455
    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 456
    .line 457
    .line 458
    move-result-object v9

    .line 459
    invoke-virtual {v6}, Lrrg;->o()[Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v10

    .line 463
    if-ne v3, v4, :cond_a

    .line 464
    .line 465
    move v12, v5

    .line 466
    goto :goto_7

    .line 467
    :cond_a
    move v12, v1

    .line 468
    :goto_7
    invoke-virtual {v6}, Lrrg;->o()[Ljava/lang/String;

    .line 469
    .line 470
    .line 471
    move-result-object v3

    .line 472
    move v6, v1

    .line 473
    :goto_8
    array-length v7, v3

    .line 474
    if-ge v6, v7, :cond_b

    .line 475
    .line 476
    aget-object v7, v3, v6

    .line 477
    .line 478
    invoke-virtual {p1, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 479
    .line 480
    .line 481
    move-result v7

    .line 482
    if-nez v7, :cond_c

    .line 483
    .line 484
    add-int/lit8 v6, v6, 0x1

    .line 485
    .line 486
    goto :goto_8

    .line 487
    :cond_b
    const/4 v6, -0x1

    .line 488
    :cond_c
    move v13, v6

    .line 489
    array-length v3, v10

    .line 490
    sget-object v6, Lrie;->a:Ljava/lang/Boolean;

    .line 491
    .line 492
    if-lez v3, :cond_d

    .line 493
    .line 494
    sget-object v3, Lrie;->b:Landroid/util/LruCache;

    .line 495
    .line 496
    invoke-virtual {v3}, Landroid/util/LruCache;->size()I

    .line 497
    .line 498
    .line 499
    move-result v6

    .line 500
    if-lez v6, :cond_d

    .line 501
    .line 502
    new-instance v6, Lrib;

    .line 503
    .line 504
    aget-object v7, v10, v1

    .line 505
    .line 506
    invoke-direct {v6, v9, v7}, Lrib;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    invoke-virtual {v3, v6}, Landroid/util/LruCache;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    :cond_d
    const-string v11, "zz"

    .line 513
    .line 514
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 515
    .line 516
    .line 517
    move-result-object v3

    .line 518
    new-instance v7, Lrie;

    .line 519
    .line 520
    sget-object v8, Lrid;->c:Lrid;

    .line 521
    .line 522
    invoke-direct/range {v7 .. v13}, Lrie;-><init>(Lrid;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;ZI)V

    .line 523
    .line 524
    .line 525
    const-string v6, "SpellCheckerSuggestionNotification.notifySelectSuggestion->NotificationCenter.notify"

    .line 526
    .line 527
    invoke-static {v6}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    :try_start_9
    invoke-virtual {v3, v7}, Lqpm;->k(Lqph;)Z
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_7

    .line 531
    .line 532
    .line 533
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 534
    .line 535
    .line 536
    goto :goto_9

    .line 537
    :catchall_7
    move-exception v0

    .line 538
    move-object p0, v0

    .line 539
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 540
    .line 541
    .line 542
    throw p0

    .line 543
    :cond_e
    :goto_9
    iget-boolean v3, p0, Ljzh;->d:Z

    .line 544
    .line 545
    if-eqz v3, :cond_11

    .line 546
    .line 547
    sget-object v3, Lrhy;->e:Lomh;

    .line 548
    .line 549
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v3

    .line 553
    check-cast v3, Ljava/lang/Boolean;

    .line 554
    .line 555
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 556
    .line 557
    .line 558
    move-result v3

    .line 559
    if-eqz v3, :cond_10

    .line 560
    .line 561
    new-instance v1, Lqey;

    .line 562
    .line 563
    new-instance v3, Lqgp;

    .line 564
    .line 565
    invoke-direct {v3}, Lqgp;-><init>()V

    .line 566
    .line 567
    .line 568
    iget-object v6, p0, Ljzh;->f:Lrrg;

    .line 569
    .line 570
    invoke-virtual {v6}, Lrrg;->j()I

    .line 571
    .line 572
    .line 573
    move-result v7

    .line 574
    invoke-virtual {v3, v7}, Lqgp;->c(I)V

    .line 575
    .line 576
    .line 577
    invoke-virtual {v6}, Lrrg;->i()I

    .line 578
    .line 579
    .line 580
    move-result v6

    .line 581
    invoke-virtual {v3, v6}, Lqgp;->b(I)V

    .line 582
    .line 583
    .line 584
    invoke-virtual {v3, p1}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 585
    .line 586
    .line 587
    iput-boolean v5, v3, Lqgp;->a:Z

    .line 588
    .line 589
    if-ne v0, v4, :cond_f

    .line 590
    .line 591
    sget-object p1, Lzgi;->b:Lzgi;

    .line 592
    .line 593
    goto :goto_a

    .line 594
    :cond_f
    sget-object p1, Lzgi;->c:Lzgi;

    .line 595
    .line 596
    :goto_a
    iput-object p1, v3, Lqgp;->b:Lzgi;

    .line 597
    .line 598
    invoke-virtual {v3}, Lqgp;->a()Lqgq;

    .line 599
    .line 600
    .line 601
    move-result-object p1

    .line 602
    const v0, 0x7fffffff

    .line 603
    .line 604
    .line 605
    const/16 v3, -0x279d

    .line 606
    .line 607
    invoke-direct {v1, v3, v2, p1, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 608
    .line 609
    .line 610
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 611
    .line 612
    .line 613
    move-result-object p1

    .line 614
    iput-object p0, p1, Lojj;->l:Ljava/lang/Object;

    .line 615
    .line 616
    iget-object p0, p0, Ljzh;->a:Lpac;

    .line 617
    .line 618
    invoke-interface {p0, p1}, Lpac;->h(Lojj;)V

    .line 619
    .line 620
    .line 621
    goto :goto_b

    .line 622
    :cond_10
    iget-object v0, p0, Ljzh;->a:Lpac;

    .line 623
    .line 624
    iget-object p0, p0, Ljzh;->f:Lrrg;

    .line 625
    .line 626
    invoke-virtual {p0}, Lrrg;->j()I

    .line 627
    .line 628
    .line 629
    move-result v2

    .line 630
    invoke-virtual {p0}, Lrrg;->i()I

    .line 631
    .line 632
    .line 633
    move-result p0

    .line 634
    invoke-interface {v0, v2, p0, p1, v1}, Lpac;->K(IILjava/lang/CharSequence;Z)V

    .line 635
    .line 636
    .line 637
    goto :goto_b

    .line 638
    :cond_11
    iget-object p0, p0, Ljzh;->a:Lpac;

    .line 639
    .line 640
    invoke-interface {p0, p1}, Lpac;->H(Ljava/lang/CharSequence;)V

    .line 641
    .line 642
    .line 643
    :cond_12
    :goto_b
    move v1, v5

    .line 644
    return v1

    .line 645
    :pswitch_data_0
    .packed-switch -0x61a84
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_2
    .end packed-switch
.end method

.method public final g()Z
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-le v0, v1, :cond_1

    .line 7
    .line 8
    iget-boolean p0, p0, Ljzh;->j:Z

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lrhy;->h:Lomh;

    .line 14
    .line 15
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Ljava/lang/Boolean;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_1

    .line 26
    .line 27
    :cond_0
    move v2, v0

    .line 28
    :cond_1
    return v2
.end method
