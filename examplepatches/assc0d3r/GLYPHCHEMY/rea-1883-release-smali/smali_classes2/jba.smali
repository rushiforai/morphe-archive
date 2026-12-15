.class public final Ljba;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnvy;


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;


# instance fields
.field public final g:Lgtt;

.field public final h:Lizp;

.field public final i:Ljava/util/concurrent/Executor;

.field public final j:Lizz;

.field public final k:Lnwl;

.field public final l:Lnvj;

.field public final m:Lhac;

.field public final n:Landroid/content/Context;

.field public final o:Ljava/util/concurrent/ScheduledExecutorService;

.field public final p:Lqhw;

.field public q:Lnvt;

.field public final r:Ldis;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "contextual_emoji_kitchen_result_ordering_strategy"

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ljba;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "max_num_contextual_emoji_kitchen_results"

    .line 12
    .line 13
    const-wide/16 v1, 0x8

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Ljba;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "max_num_curated_emoji_kitchen_results"

    .line 22
    .line 23
    const-wide/16 v1, 0xc

    .line 24
    .line 25
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Ljba;->c:Lomh;

    .line 30
    .line 31
    const-string v0, "enable_emoji_kitchen_for_zero_state_emojis"

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Ljba;->d:Lomh;

    .line 39
    .line 40
    const-string v0, "emoji_kitchen_for_zero_state_emojis_timeout"

    .line 41
    .line 42
    const-wide/16 v1, 0x3e8

    .line 43
    .line 44
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sput-object v0, Ljba;->e:Lomh;

    .line 49
    .line 50
    const-string v0, "randomize_order_of_curated_emoji_kitchen_results"

    .line 51
    .line 52
    const/4 v1, 0x1

    .line 53
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Ljba;->f:Lomh;

    .line 58
    .line 59
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgtt;Lizp;Ldis;Ljava/util/concurrent/Executor;Lqhw;Lnwl;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/4 v1, 0x6

    .line 9
    invoke-virtual {v0, v1}, Lnqa;->b(I)Lycf;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Ljba;->o:Ljava/util/concurrent/ScheduledExecutorService;

    .line 14
    .line 15
    iput-object p1, p0, Ljba;->n:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p2, p0, Ljba;->g:Lgtt;

    .line 18
    .line 19
    iput-object p5, p0, Ljba;->i:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    iput-object p3, p0, Ljba;->h:Lizp;

    .line 22
    .line 23
    iput-object p4, p0, Ljba;->r:Ldis;

    .line 24
    .line 25
    new-instance p2, Lizz;

    .line 26
    .line 27
    invoke-direct {p2, p1, p6, p3}, Lizz;-><init>(Landroid/content/Context;Lqhw;Lizp;)V

    .line 28
    .line 29
    .line 30
    iput-object p2, p0, Ljba;->j:Lizz;

    .line 31
    .line 32
    iput-object p6, p0, Ljba;->p:Lqhw;

    .line 33
    .line 34
    new-instance v0, Lnvj;

    .line 35
    .line 36
    iget v2, p7, Lnwl;->f:I

    .line 37
    .line 38
    iget-boolean v3, p7, Lnwl;->c:Z

    .line 39
    .line 40
    iget-object v5, p7, Lnwl;->i:Lnoi;

    .line 41
    .line 42
    sget-object v6, Lnqi;->b:Lnqi;

    .line 43
    .line 44
    const/4 v4, 0x0

    .line 45
    move-object v1, p3

    .line 46
    invoke-direct/range {v0 .. v6}, Lnvj;-><init>(Lntb;IZZLnoi;Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Ljba;->l:Lnvj;

    .line 50
    .line 51
    invoke-static {p1}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    iput-object p1, p0, Ljba;->m:Lhac;

    .line 56
    .line 57
    iput-object p7, p0, Ljba;->k:Lnwl;

    .line 58
    .line 59
    return-void
.end method
