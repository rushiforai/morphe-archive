.class public final Ljek;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljeo;


# static fields
.field public static final a:Lomh;

.field static final b:Lomh;

.field private static final g:Lxhg;


# instance fields
.field public final c:Lycf;

.field public final d:Ljen;

.field public final e:Ljeg;

.field public final f:Lrfj;

.field private final h:Landroid/content/Context;

.field private final i:Lqhw;

.field private final j:Ljava/util/function/Consumer;

.field private final k:Lnzs;

.field private final l:Lphe;

.field private final m:Lphm;

.field private final n:Lomj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "supported_languages_for_proactive_emoji_kitchen_blocklist"

    .line 2
    .line 3
    const-string v1, "-"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ljek;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "proactive_emoji_kitchen_blocklist_init_delay_ms"

    .line 12
    .line 13
    const-wide/16 v1, 0x1f4

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Ljek;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistModule"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Ljek;->g:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ljek;->a:Lomh;

    .line 5
    .line 6
    new-instance v1, Lrfj;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {v1, v0, v2}, Lrfj;-><init>(Lomh;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1}, Lrfh;->j()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Ljek;->f:Lrfj;

    .line 16
    .line 17
    iput-object p1, p0, Ljek;->h:Landroid/content/Context;

    .line 18
    .line 19
    iput-object p2, p0, Ljek;->i:Lqhw;

    .line 20
    .line 21
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    iget-object v5, p2, Lnqa;->c:Lycf;

    .line 26
    .line 27
    iput-object v5, p0, Ljek;->c:Lycf;

    .line 28
    .line 29
    new-instance v0, Ljeg;

    .line 30
    .line 31
    invoke-static {p1}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-static {p1}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    new-instance v4, Lfdt;

    .line 40
    .line 41
    const/16 p2, 0x10

    .line 42
    .line 43
    invoke-direct {v4, p2}, Lfdt;-><init>(I)V

    .line 44
    .line 45
    .line 46
    move-object v1, p1

    .line 47
    invoke-direct/range {v0 .. v5}, Ljeg;-><init>(Landroid/content/Context;Lqbo;Lnzo;Ljava/util/function/Function;Lyce;)V

    .line 48
    .line 49
    .line 50
    iput-object v0, p0, Ljek;->e:Ljeg;

    .line 51
    .line 52
    new-instance p1, Ljen;

    .line 53
    .line 54
    invoke-direct {p1, v1, v5}, Ljen;-><init>(Landroid/content/Context;Lycf;)V

    .line 55
    .line 56
    .line 57
    iput-object p1, p0, Ljek;->d:Ljen;

    .line 58
    .line 59
    new-instance p1, Lgbb;

    .line 60
    .line 61
    const/16 p2, 0xd

    .line 62
    .line 63
    invoke-direct {p1, p0, p2}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    iput-object p1, p0, Ljek;->j:Ljava/util/function/Consumer;

    .line 67
    .line 68
    new-instance p1, Ljej;

    .line 69
    .line 70
    const/4 p2, 0x0

    .line 71
    invoke-direct {p1, p0, p2}, Ljej;-><init>(Ljek;I)V

    .line 72
    .line 73
    .line 74
    iput-object p1, p0, Ljek;->k:Lnzs;

    .line 75
    .line 76
    new-instance p1, Ljeh;

    .line 77
    .line 78
    invoke-direct {p1, p0}, Ljeh;-><init>(Ljek;)V

    .line 79
    .line 80
    .line 81
    iput-object p1, p0, Ljek;->l:Lphe;

    .line 82
    .line 83
    new-instance p1, Ljei;

    .line 84
    .line 85
    invoke-direct {p1, p0, v1}, Ljei;-><init>(Ljek;Landroid/content/Context;)V

    .line 86
    .line 87
    .line 88
    iput-object p1, p0, Ljek;->m:Lphm;

    .line 89
    .line 90
    new-instance p1, Levm;

    .line 91
    .line 92
    const/16 p2, 0x8

    .line 93
    .line 94
    invoke-direct {p1, v1, p2}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    iput-object p1, p0, Ljek;->n:Lomj;

    .line 98
    .line 99
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lorm;
    .locals 6

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    move-object v2, p1

    .line 13
    check-cast v2, Ljava/util/Locale;

    .line 14
    .line 15
    new-instance v0, Lgit;

    .line 16
    .line 17
    iget-object v1, p0, Ljek;->d:Ljen;

    .line 18
    .line 19
    const/4 v5, 0x3

    .line 20
    move-object v3, p2

    .line 21
    move-object v4, p3

    .line 22
    invoke-direct/range {v0 .. v5}, Lgit;-><init>(Ljen;Ljava/util/Locale;Ljava/lang/String;Ljqu;I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, v1, Ljen;->i:Lycf;

    .line 26
    .line 27
    invoke-interface {p0, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final b(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lwrk;
    .locals 2

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v0, Ljqu;->d:Ljqu;

    .line 15
    .line 16
    invoke-static {p3, v0}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p3}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance p1, Lgfm;

    .line 31
    .line 32
    const/4 p3, 0x6

    .line 33
    invoke-direct {p1, p2, p3}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance p1, Lfdt;

    .line 41
    .line 42
    const/16 p2, 0x13

    .line 43
    .line 44
    invoke-direct {p1, p2}, Lfdt;-><init>(I)V

    .line 45
    .line 46
    .line 47
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lwyx;

    .line 58
    .line 59
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_0

    .line 64
    .line 65
    sget-object p0, Lwpr;->a:Lwpr;

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lwrk;
    .locals 2

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v0, Ljqu;->d:Ljqu;

    .line 15
    .line 16
    invoke-static {p3, v0}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p3}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance p1, Lgfm;

    .line 31
    .line 32
    const/4 p3, 0x7

    .line 33
    invoke-direct {p1, p2, p3}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance p1, Ljae;

    .line 41
    .line 42
    const/16 p2, 0xe

    .line 43
    .line 44
    invoke-direct {p1, p2}, Ljae;-><init>(I)V

    .line 45
    .line 46
    .line 47
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    sget-object p1, Lwwd;->b:Lj$/util/stream/Collector;

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxaf;

    .line 58
    .line 59
    invoke-virtual {p0}, Lxaf;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_0

    .line 64
    .line 65
    sget-object p0, Lwpr;->a:Lwpr;

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :goto_0
    return-object p0
.end method

.method public final d(Ljava/util/Locale;Ljava/lang/String;Ljqu;Ljqv;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v0, Ljqu;->d:Ljqu;

    .line 15
    .line 16
    invoke-static {p3, v0}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p3}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    move-object p1, p0

    .line 27
    check-cast p1, Lxed;

    .line 28
    .line 29
    iget p1, p1, Lxed;->d:I

    .line 30
    .line 31
    const/4 p3, 0x0

    .line 32
    :goto_0
    if-ge p3, p1, :cond_1

    .line 33
    .line 34
    invoke-interface {p0, p3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Ljem;

    .line 39
    .line 40
    iget-object v0, v0, Ljem;->f:Lwze;

    .line 41
    .line 42
    invoke-virtual {v0, p4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lwze;

    .line 47
    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    invoke-virtual {v0, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Ljava/lang/String;

    .line 55
    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    move-object p2, v0

    .line 59
    goto :goto_1

    .line 60
    :cond_0
    add-int/lit8 p3, p3, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    :goto_1
    return-object p2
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

.method public final e(Ljava/util/Locale;)V
    .locals 4

    .line 1
    iget-object v0, p0, Ljek;->h:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "pek_blocklist"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lnzo;->f(Ljava/lang/String;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lxed;->a:Lwyx;

    .line 14
    .line 15
    new-instance v2, Lfdt;

    .line 16
    .line 17
    const/16 v3, 0x10

    .line 18
    .line 19
    invoke-direct {v2, v3}, Lfdt;-><init>(I)V

    .line 20
    .line 21
    .line 22
    invoke-static {v2, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Ljava/util/Locale;

    .line 27
    .line 28
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 29
    .line 30
    invoke-virtual {p0, v0, v1, p1}, Ljen;->d(Ljava/util/List;Ljava/util/List;Ljava/util/Locale;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final g(Ljava/lang/String;)Z
    .locals 0

    .line 1
    sget-object p0, Lyzl;->a:Ljava/util/regex/Pattern;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    const-string p1, "pek_blocklist"

    .line 2
    .line 3
    const-string p2, "BlocklistModule.onCreate"

    .line 4
    .line 5
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :try_start_0
    iget-object p2, p0, Ljek;->h:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p2}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Ljek;->j:Ljava/util/function/Consumer;

    .line 15
    .line 16
    invoke-virtual {v0, p1, v1}, Lnzo;->d(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p2}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    iget-object v0, p0, Ljek;->k:Lnzs;

    .line 24
    .line 25
    invoke-virtual {p2, p1, v0}, Lnzo;->j(Ljava/lang/String;Lnzs;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, p0, Ljek;->l:Lphe;

    .line 29
    .line 30
    iget-object p2, p0, Ljek;->c:Lycf;

    .line 31
    .line 32
    invoke-virtual {p1, p2}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Ljek;->m:Lphm;

    .line 36
    .line 37
    invoke-virtual {p1, p2}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Ljek;->n:Lomj;

    .line 41
    .line 42
    const/4 p2, 0x2

    .line 43
    new-array p2, p2, [Lomh;

    .line 44
    .line 45
    sget-object v0, Ljeg;->b:Lomh;

    .line 46
    .line 47
    const/4 v1, 0x0

    .line 48
    aput-object v0, p2, v1

    .line 49
    .line 50
    sget-object v0, Ljeg;->c:Lomh;

    .line 51
    .line 52
    const/4 v1, 0x1

    .line 53
    aput-object v0, p2, v1

    .line 54
    .line 55
    sget-object v0, Lomk;->a:Lomh;

    .line 56
    .line 57
    sget-object v0, Lomq;->a:Lomq;

    .line 58
    .line 59
    invoke-virtual {v0, p1, p2}, Lomq;->o(Lomj;[Lomh;)V

    .line 60
    .line 61
    .line 62
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-class p2, Lphf;

    .line 67
    .line 68
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Lphf;

    .line 73
    .line 74
    if-eqz p1, :cond_0

    .line 75
    .line 76
    iget-object p1, p1, Lphf;->a:Lpho;

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    const/4 p1, 0x0

    .line 80
    :goto_0
    invoke-static {p1}, Lphf;->f(Lpho;)Ljava/util/Locale;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    if-eqz p1, :cond_1

    .line 85
    .line 86
    invoke-virtual {p0, p1}, Ljek;->e(Ljava/util/Locale;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 87
    .line 88
    .line 89
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :catchall_0
    move-exception p0

    .line 94
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 95
    .line 96
    .line 97
    throw p0
.end method

.method public final gc()V
    .locals 4

    .line 1
    const-string v0, "BlocklistModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Ljek;->l:Lphe;

    .line 7
    .line 8
    invoke-virtual {v0}, Lphe;->h()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljek;->m:Lphm;

    .line 12
    .line 13
    invoke-virtual {v0}, Lphm;->f()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Ljek;->n:Lomj;

    .line 17
    .line 18
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Ljek;->h:Landroid/content/Context;

    .line 22
    .line 23
    invoke-static {v0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const-string v2, "pek_blocklist"

    .line 28
    .line 29
    iget-object v3, p0, Ljek;->j:Ljava/util/function/Consumer;

    .line 30
    .line 31
    invoke-virtual {v1, v2, v3}, Lnzo;->e(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 32
    .line 33
    .line 34
    invoke-static {v0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iget-object v1, p0, Ljek;->k:Lnzs;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Lnzo;->l(Lnzs;)V

    .line 41
    .line 42
    .line 43
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljen;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    .line 48
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :catchall_0
    move-exception p0

    .line 53
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 54
    .line 55
    .line 56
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

.method public final h()Z
    .locals 8

    .line 1
    invoke-static {}, Lphf;->e()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "BlocklistModule.java"

    .line 6
    .line 7
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistModule"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Ljek;->g:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const-string v0, "isBlockListSkippedOrAvailableForCurrentLocale"

    .line 21
    .line 22
    const/16 v4, 0xda

    .line 23
    .line 24
    invoke-interface {p0, v2, v0, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v0, "The locale is null while checking blocklist is ready or not"

    .line 31
    .line 32
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    iget-object v4, p0, Ljek;->f:Lrfj;

    .line 37
    .line 38
    invoke-virtual {v4, v0}, Lrfj;->e(Ljava/util/Locale;)Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    const/4 v5, 0x3

    .line 43
    const/4 v6, 0x1

    .line 44
    if-nez v4, :cond_1

    .line 45
    .line 46
    sget-object v0, Ljek;->g:Lxhg;

    .line 47
    .line 48
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Lxhd;

    .line 53
    .line 54
    const-string v4, "getBlocklistStatus"

    .line 55
    .line 56
    const/16 v7, 0xcd

    .line 57
    .line 58
    invoke-interface {v0, v2, v4, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxhd;

    .line 63
    .line 64
    const-string v1, "Blocklist is not enabled"

    .line 65
    .line 66
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    move v0, v6

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    iget-object v1, p0, Ljek;->d:Ljen;

    .line 72
    .line 73
    new-instance v2, Lfdt;

    .line 74
    .line 75
    const/16 v4, 0x10

    .line 76
    .line 77
    invoke-direct {v2, v4}, Lfdt;-><init>(I)V

    .line 78
    .line 79
    .line 80
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Ljava/util/Locale;

    .line 85
    .line 86
    invoke-virtual {v1, v0}, Ljen;->e(Ljava/util/Locale;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eq v6, v0, :cond_2

    .line 91
    .line 92
    const/4 v0, 0x2

    .line 93
    goto :goto_0

    .line 94
    :cond_2
    move v0, v5

    .line 95
    :goto_0
    iget-object p0, p0, Ljek;->i:Lqhw;

    .line 96
    .line 97
    sget-object v1, Lgyq;->n:Lgyq;

    .line 98
    .line 99
    add-int/lit8 v2, v0, -0x1

    .line 100
    .line 101
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    new-array v4, v6, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object v2, v4, v3

    .line 108
    .line 109
    invoke-interface {p0, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    if-eq v0, v6, :cond_3

    .line 113
    .line 114
    if-ne v0, v5, :cond_4

    .line 115
    .line 116
    :cond_3
    move v3, v6

    .line 117
    :cond_4
    :goto_1
    return v3
.end method

.method public final j(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Z
    .locals 4

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v0, Lnsx;->b:Lwsg;

    .line 15
    .line 16
    invoke-virtual {v0, p2}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    invoke-static {p2}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    invoke-virtual {p2}, Lwyx;->size()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    const/4 v1, 0x2

    .line 29
    const/4 v2, 0x0

    .line 30
    if-eq v0, v1, :cond_0

    .line 31
    .line 32
    sget-object p0, Ljen;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const/16 p1, 0x193

    .line 41
    .line 42
    const-string p2, "BlocklistsDataWrapper.java"

    .line 43
    .line 44
    const-string p3, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistsDataWrapper"

    .line 45
    .line 46
    const-string v0, "isUnsafeEkCombination"

    .line 47
    .line 48
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const-string p1, "The emoji count in the ek combination is not correct"

    .line 55
    .line 56
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 61
    .line 62
    invoke-virtual {p2, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Ljava/lang/String;

    .line 67
    .line 68
    const/4 v1, 0x1

    .line 69
    invoke-virtual {p2, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    check-cast v3, Ljava/lang/String;

    .line 74
    .line 75
    invoke-static {v0, v3}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-virtual {p2, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Ljava/lang/String;

    .line 84
    .line 85
    invoke-virtual {p2, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    check-cast p2, Ljava/lang/String;

    .line 90
    .line 91
    invoke-static {v1, p2}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    invoke-static {v0, p2}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    sget-object v0, Ljqu;->d:Ljqu;

    .line 100
    .line 101
    invoke-static {p3, v0}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 102
    .line 103
    .line 104
    move-result-object p3

    .line 105
    invoke-virtual {p0, p1, p3}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    new-instance p1, Lglg;

    .line 114
    .line 115
    const/16 p3, 0x9

    .line 116
    .line 117
    invoke-direct {p1, p2, p3}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 121
    .line 122
    .line 123
    move-result v2

    .line 124
    :goto_0
    return v2
.end method

.method public final k(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Z
    .locals 5

    .line 1
    new-instance v0, Lfdt;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfdt;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v0, Ljqu;->d:Ljqu;

    .line 15
    .line 16
    invoke-static {p3, v0}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p3}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    move-object p1, p0

    .line 27
    check-cast p1, Lxed;

    .line 28
    .line 29
    iget p1, p1, Lxed;->d:I

    .line 30
    .line 31
    const/4 p3, 0x0

    .line 32
    move v0, p3

    .line 33
    :goto_0
    if-ge v0, p1, :cond_2

    .line 34
    .line 35
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Ljem;

    .line 40
    .line 41
    iget-object v1, v1, Ljem;->c:Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;

    .line 42
    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-nez v2, :cond_1

    .line 50
    .line 51
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->a:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 52
    .line 53
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {v3}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 58
    .line 59
    .line 60
    :try_start_0
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->b:Lnjw;

    .line 61
    .line 62
    invoke-virtual {v3}, Lnjw;->d()Z

    .line 63
    .line 64
    .line 65
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 66
    if-eqz v4, :cond_0

    .line 67
    .line 68
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_0
    :try_start_1
    invoke-virtual {v3}, Lnjw;->a()J

    .line 77
    .line 78
    .line 79
    move-result-wide v3

    .line 80
    invoke-static {v3, v4, p2}, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->nativeIsQueryBlocked(JLjava/lang/String;)Z

    .line 81
    .line 82
    .line 83
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 84
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 89
    .line 90
    .line 91
    if-eqz v1, :cond_1

    .line 92
    .line 93
    const/4 p3, 0x1

    .line 94
    goto :goto_2

    .line 95
    :catchall_0
    move-exception p0

    .line 96
    iget-object p1, v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->a:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 103
    .line 104
    .line 105
    throw p0

    .line 106
    :cond_1
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    :goto_2
    return p3
.end method

.method public final l()Z
    .locals 5

    .line 1
    invoke-static {}, Lphf;->e()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 9
    .line 10
    new-instance v2, Lfdt;

    .line 11
    .line 12
    const/16 v3, 0x10

    .line 13
    .line 14
    invoke-direct {v2, v3}, Lfdt;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/util/Locale;

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljen;->e(Ljava/util/Locale;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    iget-object p0, p0, Ljen;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-object p0, Ljek;->g:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const/16 v0, 0xfe

    .line 48
    .line 49
    const-string v2, "BlocklistModule.java"

    .line 50
    .line 51
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistModule"

    .line 52
    .line 53
    const-string v4, "isQueryRewriteReadyForCurrentLocale"

    .line 54
    .line 55
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    const-string v0, "The locale is null while checking blocklist is ready or not"

    .line 62
    .line 63
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :cond_1
    :goto_0
    return v1
.end method

.method public final m()Z
    .locals 5

    .line 1
    invoke-static {}, Lphf;->e()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Ljek;->d:Ljen;

    .line 9
    .line 10
    new-instance v2, Lfdt;

    .line 11
    .line 12
    const/16 v3, 0x10

    .line 13
    .line 14
    invoke-direct {v2, v3}, Lfdt;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/util/Locale;

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljen;->e(Ljava/util/Locale;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    iget-object p0, p0, Ljen;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-object p0, Ljek;->g:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const/16 v0, 0xf3

    .line 48
    .line 49
    const-string v2, "BlocklistModule.java"

    .line 50
    .line 51
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistModule"

    .line 52
    .line 53
    const-string v4, "isSafetyViolationCheckReadyForCurrentLocale"

    .line 54
    .line 55
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    const-string v0, "The locale is null while checking blocklist is ready or not"

    .line 62
    .line 63
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :cond_1
    :goto_0
    return v1
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
