.class public final Lrlv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lskr;

.field public final c:Lrlr;

.field public final d:Ljava/util/function/Supplier;

.field public e:Z

.field public final f:Ljava/util/ArrayDeque;

.field private g:Lphm;

.field private h:Lriv;

.field private i:Lphe;

.field private j:Lphg;

.field private final k:Lyce;

.field private l:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrlv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    new-instance v0, Lskr;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lskr;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {v1}, Lnqa;->c()Lycf;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    new-instance v2, Lnsf;

    .line 15
    .line 16
    const/4 v3, 0x6

    .line 17
    invoke-direct {v2, p1, v3}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    new-instance v3, Ljava/util/ArrayDeque;

    .line 24
    .line 25
    invoke-direct {v3}, Ljava/util/ArrayDeque;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object v3, p0, Lrlv;->f:Ljava/util/ArrayDeque;

    .line 29
    .line 30
    iput-object v0, p0, Lrlv;->b:Lskr;

    .line 31
    .line 32
    new-instance v3, Lrlr;

    .line 33
    .line 34
    invoke-direct {v3, p1, v0}, Lrlr;-><init>(Landroid/content/Context;Lskr;)V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Lrlv;->c:Lrlr;

    .line 38
    .line 39
    iput-object v1, p0, Lrlv;->k:Lyce;

    .line 40
    .line 41
    iput-object v2, p0, Lrlv;->d:Ljava/util/function/Supplier;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Ljava/util/List;)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lovl;

    .line 6
    .line 7
    const/16 v1, 0x11

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lovl;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 17
    .line 18
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lwyx;

    .line 23
    .line 24
    return-object p0
.end method

.method public static bridge synthetic g(Lrlv;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lrlv;->e:Z

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final b(Lwyx;)V
    .locals 3

    .line 1
    new-instance v0, Lkfv;

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lrlv;->k:Lyce;

    .line 10
    .line 11
    invoke-interface {p1, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lrlv;->l:Lycb;

    .line 16
    .line 17
    new-instance v0, Lfli;

    .line 18
    .line 19
    const/16 v1, 0x12

    .line 20
    .line 21
    invoke-direct {v0, p0, v1}, Lfli;-><init>(Lrlv;I)V

    .line 22
    .line 23
    .line 24
    sget-object p0, Lnqi;->a:Lnqi;

    .line 25
    .line 26
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final c(Lpho;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lrlv;->b:Lskr;

    .line 2
    .line 3
    invoke-virtual {v0}, Lskr;->f()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p1}, Lpho;->f()Landroid/view/inputmethod/InputMethodSubtype;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iget-object v1, p0, Lrlv;->c:Lrlr;

    .line 14
    .line 15
    new-instance v2, Lqqo;

    .line 16
    .line 17
    const/16 v3, 0x10

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    invoke-direct {v2, p0, p1, v3, v4}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, v0, p1, v2}, Lrlr;->c(Ljava/lang/String;Landroid/view/inputmethod/InputMethodSubtype;Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final d(Lpho;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lrlv;->l:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lrlv;->c(Lpho;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v1, 0x1

    .line 16
    iput-boolean v1, p0, Lrlv;->e:Z

    .line 17
    .line 18
    new-instance v1, Liwe;

    .line 19
    .line 20
    const/16 v2, 0x10

    .line 21
    .line 22
    invoke-direct {v1, p0, p1, v2}, Liwe;-><init>(Lrlv;Lpho;I)V

    .line 23
    .line 24
    .line 25
    sget-object p0, Lnqi;->a:Lnqi;

    .line 26
    .line 27
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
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

.method public final e(Landroid/view/inputmethod/InputMethodSubtype;)V
    .locals 5

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Lpho;->f()Landroid/view/inputmethod/InputMethodSubtype;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eq v1, p1, :cond_0

    .line 20
    .line 21
    sget-object p1, Lrlv;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lxhd;

    .line 28
    .line 29
    const/16 v1, 0x13d

    .line 30
    .line 31
    const-string v2, "SystemSubtypesReportModule.java"

    .line 32
    .line 33
    const-string v3, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule"

    .line 34
    .line 35
    const-string v4, "syncSubtypeWithCurrentEntry"

    .line 36
    .line 37
    invoke-interface {p1, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    const-string v2, "switchSubtype(%s) to sync with current entry"

    .line 48
    .line 49
    invoke-interface {p1, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, v0}, Lrlv;->d(Lpho;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 6

    .line 1
    const-string p1, "SystemSubtypesReportModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "SystemSubtypesReportModule.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Lrlv;->a:Lxhg;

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
    const-string v0, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0x51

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
    invoke-interface {p1}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const-class p2, Lphh;

    .line 36
    .line 37
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lphh;

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    iget-object p1, p1, Lphh;->a:Landroid/view/inputmethod/InputMethodSubtype;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    move-object p1, v0

    .line 50
    :goto_0
    if-nez p1, :cond_1

    .line 51
    .line 52
    iget-object p1, p0, Lrlv;->b:Lskr;

    .line 53
    .line 54
    invoke-virtual {p1}, Lskr;->e()Landroid/view/inputmethod/InputMethodSubtype;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    move-object p1, v0

    .line 60
    :goto_1
    iget-object v1, p0, Lrlv;->c:Lrlr;

    .line 61
    .line 62
    iget-object v2, v1, Lrlr;->b:Lskr;

    .line 63
    .line 64
    invoke-virtual {v2}, Lskr;->q()Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    if-nez v2, :cond_2

    .line 69
    .line 70
    invoke-virtual {v1}, Lrlr;->a()V

    .line 71
    .line 72
    .line 73
    :cond_2
    new-instance v2, Lrlq;

    .line 74
    .line 75
    invoke-direct {v2, v1}, Lrlq;-><init>(Lrlr;)V

    .line 76
    .line 77
    .line 78
    iput-object v2, v1, Lrlr;->d:Lpju;

    .line 79
    .line 80
    iget-object v1, v1, Lrlr;->d:Lpju;

    .line 81
    .line 82
    sget-object v2, Lnqi;->a:Lnqi;

    .line 83
    .line 84
    invoke-virtual {v1, v2}, Lpju;->g(Ljava/util/concurrent/Executor;)V

    .line 85
    .line 86
    .line 87
    new-instance v1, Lphl;

    .line 88
    .line 89
    new-instance v3, Lovl;

    .line 90
    .line 91
    const/16 v4, 0x10

    .line 92
    .line 93
    invoke-direct {v3, v4}, Lovl;-><init>(I)V

    .line 94
    .line 95
    .line 96
    new-instance v4, Louh;

    .line 97
    .line 98
    const/16 v5, 0x14

    .line 99
    .line 100
    invoke-direct {v4, p0, v5}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 101
    .line 102
    .line 103
    invoke-direct {v1, v3, v4}, Lphl;-><init>(Ljava/util/function/Function;Ljava/util/function/Consumer;)V

    .line 104
    .line 105
    .line 106
    iput-object v1, p0, Lrlv;->g:Lphm;

    .line 107
    .line 108
    invoke-virtual {v1, v2}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 109
    .line 110
    .line 111
    new-instance v1, Lrls;

    .line 112
    .line 113
    invoke-direct {v1, p0}, Lrls;-><init>(Lrlv;)V

    .line 114
    .line 115
    .line 116
    iput-object v1, p0, Lrlv;->h:Lriv;

    .line 117
    .line 118
    invoke-virtual {v1, v2}, Lriv;->e(Ljava/util/concurrent/Executor;)V

    .line 119
    .line 120
    .line 121
    if-eqz p1, :cond_3

    .line 122
    .line 123
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->overridesImplicitlyEnabledSubtype()Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    if-eqz v1, :cond_3

    .line 128
    .line 129
    new-instance v1, Lqqo;

    .line 130
    .line 131
    const/16 v3, 0xf

    .line 132
    .line 133
    invoke-direct {v1, p0, p1, v3, v0}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 134
    .line 135
    .line 136
    invoke-interface {v2, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 137
    .line 138
    .line 139
    :cond_3
    new-instance p1, Lphg;

    .line 140
    .line 141
    invoke-direct {p1, p0}, Lphg;-><init>(Lrlv;)V

    .line 142
    .line 143
    .line 144
    iput-object p1, p0, Lrlv;->j:Lphg;

    .line 145
    .line 146
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    invoke-virtual {v0, p1, p2, v2}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 151
    .line 152
    .line 153
    new-instance p1, Lrlt;

    .line 154
    .line 155
    invoke-direct {p1, p0}, Lrlt;-><init>(Lrlv;)V

    .line 156
    .line 157
    .line 158
    iput-object p1, p0, Lrlv;->i:Lphe;

    .line 159
    .line 160
    invoke-virtual {p1, v2}, Lphe;->f(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 161
    .line 162
    .line 163
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 164
    .line 165
    .line 166
    return-void

    .line 167
    :catchall_0
    move-exception p0

    .line 168
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 169
    .line 170
    .line 171
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "SystemSubtypesReportModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "SystemSubtypesReportModule.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v1, Lrlv;->a:Lxhg;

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
    const-string v2, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule"

    .line 17
    .line 18
    const-string v3, "onDestroy"

    .line 19
    .line 20
    const/16 v4, 0x90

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
    invoke-interface {v0}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lrlv;->h:Lriv;

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0}, Lriv;->f()V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Lrlv;->h:Lriv;

    .line 40
    .line 41
    :cond_0
    iget-object v0, p0, Lrlv;->i:Lphe;

    .line 42
    .line 43
    if-eqz v0, :cond_1

    .line 44
    .line 45
    invoke-virtual {v0}, Lphe;->h()V

    .line 46
    .line 47
    .line 48
    iput-object v1, p0, Lrlv;->i:Lphe;

    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Lrlv;->g:Lphm;

    .line 51
    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    invoke-virtual {v0}, Lphm;->f()V

    .line 55
    .line 56
    .line 57
    iput-object v1, p0, Lrlv;->g:Lphm;

    .line 58
    .line 59
    :cond_2
    iget-object v0, p0, Lrlv;->j:Lphg;

    .line 60
    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    const-class v3, Lphh;

    .line 68
    .line 69
    invoke-virtual {v2, v0, v3}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 70
    .line 71
    .line 72
    iput-object v1, p0, Lrlv;->j:Lphg;

    .line 73
    .line 74
    :cond_3
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 75
    .line 76
    const/16 v2, 0x22

    .line 77
    .line 78
    if-lt v0, v2, :cond_4

    .line 79
    .line 80
    iget-object v0, p0, Lrlv;->k:Lyce;

    .line 81
    .line 82
    new-instance v2, Lqsb;

    .line 83
    .line 84
    const/16 v3, 0x10

    .line 85
    .line 86
    invoke-direct {v2, p0, v3}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    invoke-interface {v0, v2}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 90
    .line 91
    .line 92
    :cond_4
    const/4 v0, 0x0

    .line 93
    iput-boolean v0, p0, Lrlv;->e:Z

    .line 94
    .line 95
    iget-object p0, p0, Lrlv;->c:Lrlr;

    .line 96
    .line 97
    iput-object v1, p0, Lrlr;->f:Ljava/lang/Runnable;

    .line 98
    .line 99
    iget-object v0, p0, Lrlr;->d:Lpju;

    .line 100
    .line 101
    if-eqz v0, :cond_5

    .line 102
    .line 103
    invoke-virtual {v0}, Lpju;->h()V

    .line 104
    .line 105
    .line 106
    iput-object v1, p0, Lrlr;->d:Lpju;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 107
    .line 108
    :cond_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :catchall_0
    move-exception p0

    .line 113
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 114
    .line 115
    .line 116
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

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
