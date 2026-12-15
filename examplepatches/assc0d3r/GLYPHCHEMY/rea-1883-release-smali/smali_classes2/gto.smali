.class public final Lgto;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field static final b:Lomh;

.field public static final c:Lomh;


# instance fields
.field public final d:Lgtd;

.field public final e:Lgtw;

.field private final f:Lyce;

.field private final g:Ljava/util/concurrent/Executor;

.field private final h:Lqhw;

.field private final i:Lmmr;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/ImageShareWorker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgto;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_image_share_debug_toast"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lgto;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "disabled_image_content_types_to_shares"

    .line 19
    .line 20
    const-string v1, "CREATIVE_EMOJI_KITCHEN_STICKER,CREATIVE_STICKER,CREATIVE_EMOJI_STICKER,SMARTBOX_STICKER,WORD_ART_STICKER,EMOJI_MIX_STICKER,EMOGEN_STICKER"

    .line 21
    .line 22
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lgto;->c:Lomh;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 10

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lnqa;->d:Lycf;

    .line 6
    .line 7
    sget-object v2, Lnqi;->b:Lnqi;

    .line 8
    .line 9
    new-instance v3, Lgtd;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {v3, v0}, Lgtd;-><init>(Landroid/content/Context;)V

    .line 16
    .line 17
    .line 18
    new-instance v4, Lgtw;

    .line 19
    .line 20
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-direct {v4, v0}, Lgtw;-><init>(Landroid/content/Context;)V

    .line 25
    .line 26
    .line 27
    new-instance v5, Lmmr;

    .line 28
    .line 29
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object v0, v0, Lnqa;->d:Lycf;

    .line 34
    .line 35
    new-instance v6, Lgub;

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    new-instance v8, Lgty;

    .line 42
    .line 43
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v9

    .line 47
    invoke-direct {v8, v9, p2}, Lgty;-><init>(Landroid/content/Context;Lqhw;)V

    .line 48
    .line 49
    .line 50
    invoke-direct {v6, v7, v8}, Lgub;-><init>(Landroid/content/Context;Lgty;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {v5, p1, v0, p2, v6}, Lmmr;-><init>(Landroid/content/Context;Lycf;Lqhw;Lgub;)V

    .line 54
    .line 55
    .line 56
    move-object v0, p0

    .line 57
    move-object v6, p2

    .line 58
    invoke-direct/range {v0 .. v6}, Lgto;-><init>(Lyce;Ljava/util/concurrent/Executor;Lgtd;Lgtw;Lmmr;Lqhw;)V

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Lyce;Ljava/util/concurrent/Executor;Lgtd;Lgtw;Lmmr;Lqhw;)V
    .locals 0

    .line 62
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgto;->f:Lyce;

    iput-object p2, p0, Lgto;->g:Ljava/util/concurrent/Executor;

    iput-object p3, p0, Lgto;->d:Lgtd;

    iput-object p4, p0, Lgto;->e:Lgtw;

    iput-object p5, p0, Lgto;->i:Lmmr;

    iput-object p6, p0, Lgto;->h:Lqhw;

    return-void
.end method


# virtual methods
.method public final a(Lgtk;)Lorm;
    .locals 7

    .line 1
    iget-object v0, p0, Lgto;->h:Lqhw;

    .line 2
    .line 3
    sget-object v1, Lgtq;->a:Lgtq;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p1, Lgtk;->a:Lozf;

    .line 10
    .line 11
    invoke-virtual {v1}, Lozf;->r()Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    new-instance v3, Ldef;

    .line 16
    .line 17
    const/16 v4, 0xc

    .line 18
    .line 19
    invoke-direct {v3, v2, v4}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iget-object v2, p0, Lgto;->i:Lmmr;

    .line 23
    .line 24
    iget-object v4, v2, Lmmr;->d:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-static {v3, v4}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    new-instance v5, Lepo;

    .line 31
    .line 32
    const/16 v6, 0xe

    .line 33
    .line 34
    invoke-direct {v5, v2, v1, v6}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v3, v5, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    new-instance v3, Lepo;

    .line 42
    .line 43
    const/16 v4, 0xd

    .line 44
    .line 45
    invoke-direct {v3, v2, p1, v4}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    sget-object v2, Lyav;->a:Lyav;

    .line 49
    .line 50
    invoke-virtual {v1, v3, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    new-instance v3, Lgsh;

    .line 55
    .line 56
    const/16 v4, 0x8

    .line 57
    .line 58
    invoke-direct {v3, v4}, Lgsh;-><init>(I)V

    .line 59
    .line 60
    .line 61
    iget-object v4, p0, Lgto;->f:Lyce;

    .line 62
    .line 63
    invoke-virtual {v1, v3, v4}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    new-instance v3, Lgtm;

    .line 68
    .line 69
    invoke-direct {v3, p0}, Lgtm;-><init>(Lgto;)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Lgto;->g:Ljava/util/concurrent/Executor;

    .line 73
    .line 74
    invoke-virtual {v1, v3, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    new-instance v1, Lgtn;

    .line 79
    .line 80
    const/4 v3, 0x0

    .line 81
    invoke-direct {v1, p1, v3}, Lgtn;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    const-class p1, Ljava/lang/Throwable;

    .line 85
    .line 86
    invoke-virtual {p0, p1, v1, v2}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    new-instance p1, Lghc;

    .line 94
    .line 95
    invoke-direct {p1, v0, v6}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0, p1, v2}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 99
    .line 100
    .line 101
    return-object p0
.end method
