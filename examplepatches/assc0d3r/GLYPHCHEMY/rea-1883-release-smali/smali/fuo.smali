.class public final Lfuo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbl;
.implements Lqkk;
.implements Lfte;
.implements Lftg;


# instance fields
.field public final a:Landroid/content/Context;

.field public b:Lkbf;

.field private final c:Lmph;

.field private d:Lfqz;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    sget-object v0, Lnhz;->a:Lmph;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfuo;->a:Landroid/content/Context;

    .line 7
    .line 8
    iput-object v0, p0, Lfuo;->c:Lmph;

    .line 9
    .line 10
    return-void
.end method

.method public static e(Lfqz;Lkbf;Landroid/view/ViewGroup;Ljava/lang/String;)Lkbi;
    .locals 8

    .line 1
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v3

    .line 5
    invoke-virtual {p0}, Lfqz;->j()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-nez p2, :cond_0

    .line 14
    .line 15
    new-instance p2, Lkbi;

    .line 16
    .line 17
    new-instance p3, Lfgf;

    .line 18
    .line 19
    const/4 v0, 0x5

    .line 20
    invoke-direct {p3, v1, v0}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p1}, Lkbf;->E()Lpnq;

    .line 24
    .line 25
    .line 26
    invoke-interface {p1}, Lkbf;->E()Lpnq;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-interface {v0}, Lpnq;->dB()Lmrd;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iget-object v2, p0, Lfqz;->e:Lj$/time/Instant;

    .line 35
    .line 36
    const v4, 0x7f1404e7

    .line 37
    .line 38
    .line 39
    invoke-static {v3, v0, v2, v4}, Lftd;->b(Landroid/content/Context;Lmrd;Lj$/time/Instant;I)Ljava/lang/CharSequence;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    new-instance v0, Lfdn;

    .line 44
    .line 45
    const/16 v5, 0x8

    .line 46
    .line 47
    move-object v4, p0

    .line 48
    move-object v2, p1

    .line 49
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Ljava/lang/String;Lkbf;Landroid/content/Context;Lfqz;I)V

    .line 50
    .line 51
    .line 52
    new-instance p0, Lkdg;

    .line 53
    .line 54
    invoke-direct {p0, p3, v6, v0}, Lkdg;-><init>(Ljava/util/function/Supplier;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;)V

    .line 55
    .line 56
    .line 57
    const-string p1, "clipboard_image_item"

    .line 58
    .line 59
    invoke-direct {p2, p0, p1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    move-object v4, p0

    .line 64
    move-object v2, p1

    .line 65
    invoke-virtual {v4}, Lfqz;->m()Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-eqz p0, :cond_1

    .line 70
    .line 71
    invoke-virtual {v4}, Lfqz;->i()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-static {p0}, Lftd;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-interface {v2}, Lkbf;->E()Lpnq;

    .line 80
    .line 81
    .line 82
    invoke-interface {v2}, Lkbf;->E()Lpnq;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-interface {p1}, Lpnq;->dB()Lmrd;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    iget-object p2, v4, Lfqz;->e:Lj$/time/Instant;

    .line 91
    .line 92
    const v0, 0x7f141166

    .line 93
    .line 94
    .line 95
    invoke-static {v3, p1, p2, v0}, Lftd;->b(Landroid/content/Context;Lmrd;Lj$/time/Instant;I)Ljava/lang/CharSequence;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    goto :goto_0

    .line 100
    :cond_1
    invoke-virtual {v4}, Lfqz;->i()Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    :goto_0
    move-object v1, p0

    .line 109
    move-object v5, p1

    .line 110
    new-instance p2, Lkbi;

    .line 111
    .line 112
    move-object p0, v4

    .line 113
    invoke-virtual {p0}, Lfqz;->a()I

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    new-instance v6, Lfbp;

    .line 118
    .line 119
    const/16 p1, 0xa

    .line 120
    .line 121
    invoke-direct {v6, v2, p0, p1}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    new-instance v0, Lkde;

    .line 125
    .line 126
    const/4 v3, 0x0

    .line 127
    const/4 v7, 0x0

    .line 128
    move-object v2, p3

    .line 129
    invoke-direct/range {v0 .. v7}, Lkde;-><init>(Ljava/lang/CharSequence;Ljava/lang/String;Landroid/net/Uri;ILjava/lang/CharSequence;Landroid/view/View$OnClickListener;Ljava/util/function/Function;)V

    .line 130
    .line 131
    .line 132
    const-string p0, "clipboard_text_item"

    .line 133
    .line 134
    invoke-direct {p2, v0, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    :goto_1
    return-object p2
.end method

.method public static o(Landroid/content/Context;Ljava/util/List;Lkbf;)Lkbi;
    .locals 7

    .line 1
    new-instance v0, Lkbi;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    new-instance v2, Lfoh;

    .line 8
    .line 9
    const/4 v3, 0x6

    .line 10
    invoke-direct {v2, v3}, Lfoh;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 18
    .line 19
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Ljava/util/List;

    .line 24
    .line 25
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    new-instance v5, Lfqu;

    .line 30
    .line 31
    const/4 v6, 0x0

    .line 32
    invoke-direct {v5, p0, p2, v3, v6}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-interface {v3, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    check-cast v3, Ljava/util/List;

    .line 44
    .line 45
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    new-instance v4, Lfqu;

    .line 50
    .line 51
    const/4 v5, 0x3

    .line 52
    invoke-direct {v4, p2, p0, v5}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p1, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Ljava/util/List;

    .line 64
    .line 65
    new-instance p1, Lkdh;

    .line 66
    .line 67
    const p2, 0x7f080573

    .line 68
    .line 69
    .line 70
    invoke-direct {p1, p2, v1, v3, p0}, Lkdh;-><init>(ILjava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 71
    .line 72
    .line 73
    const-string p0, "clipboard_image_bundle"

    .line 74
    .line 75
    invoke-direct {v0, p1, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    return-object v0
.end method

.method static p(Landroid/content/Context;)Lycb;
    .locals 3

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 6
    .line 7
    new-instance v1, Ldef;

    .line 8
    .line 9
    const/16 v2, 0x8

    .line 10
    .line 11
    invoke-direct {v1, p0, v2}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method


# virtual methods
.method public final synthetic I()V
    .locals 0

    .line 1
    return-void
.end method

.method public final J(Lfqz;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lfsr;->m(Landroid/content/Context;Lfqz;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lfuo;->b:Lkbf;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0}, Lkbf;->h()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final a(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lfuo;->d:Lfqz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lfqz;->j()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lfuo;->b()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfuo;->d:Lfqz;

    .line 3
    .line 4
    iget-object v0, p0, Lfuo;->b:Lkbf;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const v1, 0x7f14090f

    .line 15
    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Lfuo;->b:Lkbf;

    .line 25
    .line 26
    invoke-interface {p0}, Lkbf;->h()V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final c(Lfqz;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lfsr;->m(Landroid/content/Context;Lfqz;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lfuo;->d:Lfqz;

    .line 10
    .line 11
    iget-object p1, p0, Lfuo;->b:Lkbf;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const v0, 0x7f14090f

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-virtual {p1, v0, v1}, Lcgm;->x(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-nez p1, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lfuo;->b:Lkbf;

    .line 30
    .line 31
    invoke-interface {p0}, Lkbf;->h()V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method public final d(Landroid/content/Context;)Lkbh;
    .locals 2

    .line 1
    new-instance p0, Lkbh;

    .line 2
    .line 3
    const v0, 0x7f140642

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const v0, 0x7f080573

    .line 11
    .line 12
    .line 13
    const-string v1, "clipboard"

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
    .locals 8

    .line 1
    iput-object p2, p0, Lfuo;->b:Lkbf;

    .line 2
    .line 3
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const v2, 0x7f14090f

    .line 10
    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-virtual {v1, v2, v3}, Lcgm;->x(IZ)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_1

    .line 18
    .line 19
    if-eqz p4, :cond_0

    .line 20
    .line 21
    new-instance p1, Lkbi;

    .line 22
    .line 23
    const p2, 0x7f1401a0

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    const p2, 0x7f14019f

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    const p2, 0x7f14019e

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    new-instance v7, Lfbp;

    .line 45
    .line 46
    const/16 p2, 0x9

    .line 47
    .line 48
    const/4 p3, 0x0

    .line 49
    invoke-direct {v7, p0, v1, p2, p3}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    new-instance v2, Lkdc;

    .line 53
    .line 54
    const v3, 0x7f080573

    .line 55
    .line 56
    .line 57
    invoke-direct/range {v2 .. v7}, Lkdc;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/view/View$OnClickListener;)V

    .line 58
    .line 59
    .line 60
    const-string p0, "clipboard_opt_in_state"

    .line 61
    .line 62
    invoke-direct {p1, v2, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    goto :goto_0

    .line 74
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 75
    .line 76
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    invoke-static {v0}, Lfuo;->p(Landroid/content/Context;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    new-instance v1, Lful;

    .line 86
    .line 87
    move-object v2, p0

    .line 88
    move-object v3, p1

    .line 89
    move-object v5, p2

    .line 90
    move-object v6, p3

    .line 91
    move v4, p4

    .line 92
    invoke-direct/range {v1 .. v6}, Lful;-><init>(Lfuo;Lkbj;ZLkbf;Landroid/view/ViewGroup;)V

    .line 93
    .line 94
    .line 95
    sget-object p0, Lnqi;->a:Lnqi;

    .line 96
    .line 97
    invoke-static {v0, v1, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    :goto_0
    return-object p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "ClipboardQueryResultsSuperInsertItemProvider.onCreate"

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
    .locals 0

    .line 1
    const-string p0, "ClipboardQueryResultsSuperInsertItemProvider.onDestroy"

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
    .locals 12

    .line 1
    iput-object p2, p0, Lfuo;->b:Lkbf;

    .line 2
    .line 3
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const v2, 0x7f14090f

    .line 10
    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-virtual {v1, v2, v3}, Lcgm;->x(IZ)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    if-nez v1, :cond_2

    .line 19
    .line 20
    iget-object p0, p0, Lfuo;->d:Lfqz;

    .line 21
    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    invoke-static {v0, p0}, Lfsr;->m(Landroid/content/Context;Lfqz;)Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    invoke-virtual {p0}, Lfqz;->j()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_0

    .line 39
    .line 40
    check-cast p3, Landroid/view/ViewGroup;

    .line 41
    .line 42
    invoke-virtual {p3}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-static {p1, p0, p2}, Lfuo;->o(Landroid/content/Context;Ljava/util/List;Lkbf;)Lkbi;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0

    .line 63
    :cond_0
    check-cast p3, Landroid/view/ViewGroup;

    .line 64
    .line 65
    invoke-static {p0, p2, p3, v2}, Lfuo;->e(Lfqz;Lkbf;Landroid/view/ViewGroup;Ljava/lang/String;)Lkbi;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    return-object p0

    .line 78
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 79
    .line 80
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0

    .line 85
    :cond_2
    iget-object p1, p1, Lkbj;->b:Lpfx;

    .line 86
    .line 87
    if-eqz p1, :cond_8

    .line 88
    .line 89
    invoke-virtual {p1}, Lpfx;->h()Ljava/lang/CharSequence;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    if-nez v4, :cond_3

    .line 98
    .line 99
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    goto :goto_2

    .line 104
    :cond_3
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    const-string v4, ""

    .line 117
    .line 118
    if-nez v1, :cond_7

    .line 119
    .line 120
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    invoke-static {v1, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;)I

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 132
    .line 133
    .line 134
    move-result v6

    .line 135
    move v11, v6

    .line 136
    move v6, v5

    .line 137
    move v5, v11

    .line 138
    :goto_0
    const/4 v7, -0x1

    .line 139
    if-eq v5, v7, :cond_7

    .line 140
    .line 141
    invoke-virtual {p1, v5, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v7

    .line 145
    move v8, v3

    .line 146
    :goto_1
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    if-ge v8, v9, :cond_6

    .line 151
    .line 152
    invoke-virtual {v7, v8}, Ljava/lang/String;->codePointAt(I)I

    .line 153
    .line 154
    .line 155
    move-result v9

    .line 156
    invoke-static {v9}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 157
    .line 158
    .line 159
    move-result v10

    .line 160
    if-eqz v10, :cond_5

    .line 161
    .line 162
    invoke-virtual {p1, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-nez v1, :cond_4

    .line 171
    .line 172
    const-string v1, " "

    .line 173
    .line 174
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result p1

    .line 178
    if-eqz p1, :cond_7

    .line 179
    .line 180
    :cond_4
    move-object p1, v7

    .line 181
    goto :goto_2

    .line 182
    :cond_5
    invoke-static {v9}, Ljava/lang/Character;->charCount(I)I

    .line 183
    .line 184
    .line 185
    move-result v9

    .line 186
    add-int/2addr v8, v9

    .line 187
    goto :goto_1

    .line 188
    :cond_6
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 189
    .line 190
    .line 191
    move-result v6

    .line 192
    move v11, v6

    .line 193
    move v6, v5

    .line 194
    move v5, v11

    .line 195
    goto :goto_0

    .line 196
    :cond_7
    move-object p1, v4

    .line 197
    :goto_2
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 198
    .line 199
    .line 200
    move-result v1

    .line 201
    if-nez v1, :cond_8

    .line 202
    .line 203
    invoke-static {p1}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    check-cast p3, Landroid/view/ViewGroup;

    .line 208
    .line 209
    invoke-interface {p0, p1, p2, p3, v3}, Lkbl;->g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    goto :goto_3

    .line 214
    :cond_8
    invoke-static {v0}, Lfuo;->p(Landroid/content/Context;)Lycb;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    new-instance p1, Lfnv;

    .line 219
    .line 220
    const/4 v0, 0x2

    .line 221
    invoke-direct {p1, p3, p2, v0, v2}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 222
    .line 223
    .line 224
    sget-object p2, Lnqi;->a:Lnqi;

    .line 225
    .line 226
    invoke-static {p0, p1, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    :goto_3
    return-object p0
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
    const p0, 0x7f1410ba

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

.method public final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-class v1, Lfth;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    instance-of v1, v0, Lfsp;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    check-cast v0, Lfsp;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lfsp;->w(Lftg;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfuo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-class v1, Lfth;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    instance-of v1, v0, Lfsp;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    check-cast v0, Lfsp;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lfsp;->B(Lftg;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    iput-object v0, p0, Lfuo;->b:Lkbf;

    .line 24
    .line 25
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
