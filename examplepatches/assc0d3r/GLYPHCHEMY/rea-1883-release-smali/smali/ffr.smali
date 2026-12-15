.class public final Lffr;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;
.implements Lnzf;


# static fields
.field private static final Q:Lomh;

.field public static final a:Lxhg;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:J


# instance fields
.field A:I

.field B:I

.field public C:Z

.field public volatile D:Z

.field public volatile E:Z

.field public F:Lycb;

.field public G:Lycb;

.field public final H:Lffh;

.field I:Landroid/view/View;

.field J:Lqgi;

.field public final K:Lfeo;

.field public final L:Lfgt;

.field public final M:Lsgf;

.field public N:Lnrb;

.field private final R:Lqhw;

.field private final S:Lqhs;

.field private T:Lffy;

.field private U:Lycb;

.field private V:Z

.field private final W:Lpmi;

.field private final X:Lmtp;

.field private final Y:Lriv;

.field private final Z:Lpvx;

.field public e:Lfem;

.field public f:Lfgp;

.field public final g:Landroid/content/Context;

.field public final h:Ljava/lang/String;

.field public i:Z

.field public j:Landroid/content/ServiceConnection;

.field public k:J

.field public l:Lycb;

.field public m:Z

.field public n:I

.field public o:Z

.field public p:Lfgu;

.field public q:Landroid/view/inputmethod/CursorAnchorInfo;

.field public r:Lj$/time/Instant;

.field public s:Z

.field public t:Z

.field u:Z

.field public v:Lj$/time/Instant;

.field public w:Z

.field public x:Z

.field y:I

.field z:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lffr;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_signboard"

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
    sput-object v0, Lffr;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "signboard_prompt_manual_trigger"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Lffr;->c:Lomh;

    .line 25
    .line 26
    const-string v0, "signboard_unload_after_deactivate_delay_second"

    .line 27
    .line 28
    const-wide/16 v1, 0x5

    .line 29
    .line 30
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lffr;->Q:Lomh;

    .line 35
    .line 36
    sget-object v0, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 37
    .line 38
    const-wide/32 v0, 0x36ee80

    .line 39
    .line 40
    .line 41
    sput-wide v0, Lffr;->d:J

    .line 42
    .line 43
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lqhs;Lsgf;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lybx;->a:Lycb;

    .line 5
    .line 6
    iput-object v0, p0, Lffr;->l:Lycb;

    .line 7
    .line 8
    sget-object v0, Lj$/time/Instant;->MIN:Lj$/time/Instant;

    .line 9
    .line 10
    iput-object v0, p0, Lffr;->r:Lj$/time/Instant;

    .line 11
    .line 12
    const/4 v0, -0x1

    .line 13
    iput v0, p0, Lffr;->y:I

    .line 14
    .line 15
    iput v0, p0, Lffr;->z:I

    .line 16
    .line 17
    iput v0, p0, Lffr;->A:I

    .line 18
    .line 19
    iput v0, p0, Lffr;->B:I

    .line 20
    .line 21
    new-instance v0, Lffm;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Lffm;-><init>(Lffr;)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lffr;->W:Lpmi;

    .line 27
    .line 28
    new-instance v0, Lfeo;

    .line 29
    .line 30
    new-instance v1, Lfcw;

    .line 31
    .line 32
    const/16 v2, 0x11

    .line 33
    .line 34
    invoke-direct {v1, p0, v2}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-direct {v0, v1}, Lfeo;-><init>(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    iput-object v0, p0, Lffr;->K:Lfeo;

    .line 41
    .line 42
    new-instance v0, Lffn;

    .line 43
    .line 44
    invoke-direct {v0, p0}, Lffn;-><init>(Lffr;)V

    .line 45
    .line 46
    .line 47
    iput-object v0, p0, Lffr;->X:Lmtp;

    .line 48
    .line 49
    new-instance v0, Lffo;

    .line 50
    .line 51
    invoke-direct {v0, p0}, Lffo;-><init>(Lffr;)V

    .line 52
    .line 53
    .line 54
    iput-object v0, p0, Lffr;->Y:Lriv;

    .line 55
    .line 56
    new-instance v0, Lffp;

    .line 57
    .line 58
    invoke-direct {v0, p0}, Lffp;-><init>(Lffr;)V

    .line 59
    .line 60
    .line 61
    iput-object v0, p0, Lffr;->Z:Lpvx;

    .line 62
    .line 63
    new-instance v0, Lfgt;

    .line 64
    .line 65
    invoke-direct {v0, p0}, Lfgt;-><init>(Lffr;)V

    .line 66
    .line 67
    .line 68
    iput-object v0, p0, Lffr;->L:Lfgt;

    .line 69
    .line 70
    iput-object p1, p0, Lffr;->g:Landroid/content/Context;

    .line 71
    .line 72
    iput-object p2, p0, Lffr;->R:Lqhw;

    .line 73
    .line 74
    iput-object p3, p0, Lffr;->S:Lqhs;

    .line 75
    .line 76
    const p2, 0x7f1404b3

    .line 77
    .line 78
    .line 79
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p2

    .line 83
    iput-object p2, p0, Lffr;->h:Ljava/lang/String;

    .line 84
    .line 85
    iput-object p4, p0, Lffr;->M:Lsgf;

    .line 86
    .line 87
    new-instance p2, Lffh;

    .line 88
    .line 89
    invoke-direct {p2, p4}, Lffh;-><init>(Lsgf;)V

    .line 90
    .line 91
    .line 92
    iput-object p2, p0, Lffr;->H:Lffh;

    .line 93
    .line 94
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    iget-object p2, p2, Lnqa;->b:Lycf;

    .line 99
    .line 100
    new-instance p3, Lffi;

    .line 101
    .line 102
    const/4 p4, 0x0

    .line 103
    invoke-direct {p3, p0, p1, p4}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-interface {p2, p3}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    iput-object p1, p0, Lffr;->F:Lycb;

    .line 111
    .line 112
    return-void
.end method

.method private final G()Landroid/content/Context;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {p0}, Loki;->j()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    :cond_1
    :goto_0
    return-object v0
.end method

.method private final H()Z
    .locals 3

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-wide/16 v1, 0x7d0

    .line 6
    .line 7
    invoke-virtual {v0, v1, v2}, Lj$/time/Instant;->minusMillis(J)Lj$/time/Instant;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-boolean v1, p0, Lffr;->w:Z

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lffr;->v:Lj$/time/Instant;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x0

    .line 28
    :goto_0
    return p0
.end method

.method public static e(Landroid/content/Context;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-static {p0}, Lffr;->t(Landroid/content/Context;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_0
    const-string v0, "p26"

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    sget-object p0, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDP26MODULENAME:Ljava/lang/String;

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :pswitch_1
    const-string v0, "p25"

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    sget-object p0, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDP25MODULENAME:Ljava/lang/String;

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_0
    :goto_0
    const/4 p0, 0x0

    .line 36
    :goto_1
    return-object p0

    .line 37
    :pswitch_data_0
    .packed-switch 0x1aab3
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method static t(Landroid/content/Context;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    const-string v0, "com.google.android.feature.PIXEL_2027_EXPERIENCE"

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    const-string v0, "com.google.android.feature.PIXEL_2026_EXPERIENCE"

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    const-string p0, "p26"

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const-string v0, "com.google.android.feature.PIXEL_2025_EXPERIENCE"

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    const-string p0, "p25"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    const-string p0, ""

    .line 38
    .line 39
    :goto_0
    return-object p0
.end method


# virtual methods
.method final A(Lpvy;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lffr;->p:Lfgu;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lfgu;->e:Lpvy;

    .line 12
    .line 13
    if-eq v1, p1, :cond_0

    .line 14
    .line 15
    iput-object p1, v0, Lfgu;->e:Lpvy;

    .line 16
    .line 17
    iget-object v1, v0, Lfgu;->c:Lkab;

    .line 18
    .line 19
    iget-object v2, v0, Lfgu;->e:Lpvy;

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Lkab;->f(Lpvy;)V

    .line 22
    .line 23
    .line 24
    iget-object v1, v0, Lfgu;->d:Lkab;

    .line 25
    .line 26
    iget-object v0, v0, Lfgu;->e:Lpvy;

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Lkab;->f(Lpvy;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    sget-object v0, Lpvy;->a:Lpvy;

    .line 36
    .line 37
    if-ne p1, v0, :cond_1

    .line 38
    .line 39
    const/4 p1, 0x1

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    const/4 p1, 0x0

    .line 42
    :goto_0
    const/16 v0, -0x2800

    .line 43
    .line 44
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-static {v0, p1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    return-void
.end method

.method public final B()V
    .locals 6

    .line 1
    invoke-direct {p0}, Lffr;->G()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lffr;->g:Landroid/content/Context;

    .line 8
    .line 9
    :cond_0
    iget-object v1, p0, Lffr;->K:Lfeo;

    .line 10
    .line 11
    iget p0, p0, Lffr;->n:I

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    iput-boolean v2, v1, Lfeo;->d:Z

    .line 15
    .line 16
    iget v3, v1, Lfeo;->e:I

    .line 17
    .line 18
    add-int/2addr v3, v2

    .line 19
    iput v3, v1, Lfeo;->e:I

    .line 20
    .line 21
    iput p0, v1, Lfeo;->c:I

    .line 22
    .line 23
    invoke-virtual {v1}, Lfeo;->c()V

    .line 24
    .line 25
    .line 26
    invoke-static {}, Lfeo;->d()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    const/4 v3, 0x0

    .line 31
    const-string v4, "signboard_download"

    .line 32
    .line 33
    if-eqz p0, :cond_1

    .line 34
    .line 35
    const-string p0, "signboard_download_toast"

    .line 36
    .line 37
    invoke-static {p0, v3, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 38
    .line 39
    .line 40
    iget p0, v1, Lfeo;->e:I

    .line 41
    .line 42
    invoke-static {}, Lnrp;->I()Loyq;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-virtual {v3, v4}, Loyq;->s(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    new-instance v4, Lffj;

    .line 50
    .line 51
    invoke-direct {v4, v1, v2}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    iput-object v4, v3, Loyq;->b:Loyy;

    .line 55
    .line 56
    const-wide/16 v4, 0xa

    .line 57
    .line 58
    invoke-static {v4, v5}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    invoke-virtual {v3, v4}, Loyq;->u(Lj$/time/Duration;)V

    .line 63
    .line 64
    .line 65
    new-instance v4, Lfcw;

    .line 66
    .line 67
    const/16 v5, 0xb

    .line 68
    .line 69
    invoke-direct {v4, v1, v5}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    iput-object v4, v3, Loyq;->k:Ljava/lang/Runnable;

    .line 73
    .line 74
    new-instance v4, Lfbg;

    .line 75
    .line 76
    const/4 v5, 0x4

    .line 77
    invoke-direct {v4, v1, v5}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    iput-object v4, v3, Loyq;->j:Ljava/util/function/Consumer;

    .line 81
    .line 82
    new-instance v4, Lfen;

    .line 83
    .line 84
    invoke-direct {v4, v1, p0, v0}, Lfen;-><init>(Lfeo;ILandroid/content/Context;)V

    .line 85
    .line 86
    .line 87
    iput-object v4, v3, Loyq;->m:Loyt;

    .line 88
    .line 89
    invoke-virtual {v3, v2}, Loyq;->y(Z)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v3}, Loyq;->a()Loyz;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_1
    invoke-static {v4, v3, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v1, v0}, Lfeo;->b(Landroid/content/Context;)V

    .line 104
    .line 105
    .line 106
    :goto_0
    return-void
.end method

.method public final C()V
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Lffr;->G()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    if-eqz v1, :cond_5

    .line 8
    .line 9
    iget-object v3, v0, Lffr;->H:Lffh;

    .line 10
    .line 11
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v2}, Loki;->E()Lqxf;

    .line 16
    .line 17
    .line 18
    move-result-object v11

    .line 19
    new-instance v12, Leqe;

    .line 20
    .line 21
    const/16 v2, 0x8

    .line 22
    .line 23
    const/4 v13, 0x0

    .line 24
    invoke-direct {v12, v0, v1, v2, v13}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 28
    .line 29
    .line 30
    move-result-object v9

    .line 31
    invoke-virtual {v3}, Lffh;->c()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    invoke-interface {v12}, Ljava/lang/Runnable;->run()V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    invoke-virtual {v3, v11}, Lffh;->b(Lqxf;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Lfey;

    .line 45
    .line 46
    invoke-direct {v0, v3, v1}, Lfey;-><init>(Lffh;Landroid/content/Context;)V

    .line 47
    .line 48
    .line 49
    move-object v14, v12

    .line 50
    invoke-static {}, Lfeo;->d()Z

    .line 51
    .line 52
    .line 53
    move-result v12

    .line 54
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    if-eqz v12, :cond_1

    .line 59
    .line 60
    const v2, 0x7f0e06d6

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const v2, 0x7f0e06d7

    .line 65
    .line 66
    .line 67
    :goto_0
    new-instance v4, Landroid/widget/FrameLayout;

    .line 68
    .line 69
    invoke-direct {v4, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 70
    .line 71
    .line 72
    const/4 v15, 0x0

    .line 73
    invoke-virtual {v0, v2, v4, v15}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    iput-object v8, v3, Lffh;->b:Landroid/view/View;

    .line 78
    .line 79
    iput-object v13, v3, Lffh;->c:Landroid/view/View;

    .line 80
    .line 81
    const/4 v10, 0x1

    .line 82
    invoke-virtual {v8, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v8, v10}, Landroid/view/View;->setFocusable(Z)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v8, v10}, Landroid/view/View;->setClickable(Z)V

    .line 89
    .line 90
    .line 91
    new-instance v0, Lfep;

    .line 92
    .line 93
    invoke-direct {v0, v15}, Lfep;-><init>(I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v8, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 97
    .line 98
    .line 99
    const v0, 0x7f0b07f0

    .line 100
    .line 101
    .line 102
    invoke-virtual {v8, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    if-eqz v0, :cond_2

    .line 107
    .line 108
    new-instance v2, Lfez;

    .line 109
    .line 110
    invoke-direct {v2, v3}, Lfez;-><init>(Lffh;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v0, v2}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0, v10}, Landroid/view/View;->setClipToOutline(Z)V

    .line 117
    .line 118
    .line 119
    :cond_2
    const v0, 0x7f0b07e0

    .line 120
    .line 121
    .line 122
    invoke-virtual {v8, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    move-object v2, v0

    .line 127
    check-cast v2, Lcom/airbnb/lottie/LottieAnimationView;

    .line 128
    .line 129
    const v0, 0x7f0b07f3

    .line 130
    .line 131
    .line 132
    invoke-virtual {v8, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    move-object v4, v0

    .line 137
    check-cast v4, Landroid/view/TextureView;

    .line 138
    .line 139
    const v0, -0xece7e6

    .line 140
    .line 141
    .line 142
    invoke-virtual {v2, v0}, Lcom/airbnb/lottie/LottieAnimationView;->setBackgroundColor(I)V

    .line 143
    .line 144
    .line 145
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 150
    .line 151
    new-instance v5, Lfcw;

    .line 152
    .line 153
    const/16 v6, 0xc

    .line 154
    .line 155
    invoke-direct {v5, v2, v6}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 156
    .line 157
    .line 158
    invoke-interface {v0, v5}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 159
    .line 160
    .line 161
    new-instance v7, Landroid/media/MediaPlayer;

    .line 162
    .line 163
    invoke-direct {v7}, Landroid/media/MediaPlayer;-><init>()V

    .line 164
    .line 165
    .line 166
    new-array v5, v10, [Z

    .line 167
    .line 168
    aput-boolean v15, v5, v15

    .line 169
    .line 170
    new-array v6, v10, [Z

    .line 171
    .line 172
    aput-boolean v15, v6, v15

    .line 173
    .line 174
    new-array v13, v10, [Z

    .line 175
    .line 176
    aput-boolean v15, v13, v15

    .line 177
    .line 178
    move/from16 p0, v15

    .line 179
    .line 180
    new-array v15, v10, [Z

    .line 181
    .line 182
    aput-boolean p0, v15, p0

    .line 183
    .line 184
    move-object/from16 v22, v9

    .line 185
    .line 186
    new-instance v9, Lfeu;

    .line 187
    .line 188
    move/from16 v10, p0

    .line 189
    .line 190
    invoke-direct {v9, v6, v13, v7, v10}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    new-instance v0, Lffa;

    .line 194
    .line 195
    invoke-direct {v0, v3, v6, v7, v4}, Lffa;-><init>(Lffh;[ZLandroid/media/MediaPlayer;Landroid/view/TextureView;)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v4, v0}, Landroid/view/TextureView;->setSurfaceTextureListener(Landroid/view/TextureView$SurfaceTextureListener;)V

    .line 199
    .line 200
    .line 201
    const v0, 0x7f0b07f2

    .line 202
    .line 203
    .line 204
    invoke-virtual {v8, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Landroid/widget/ImageView;

    .line 209
    .line 210
    if-eqz v0, :cond_3

    .line 211
    .line 212
    invoke-virtual {v0, v10}, Landroid/widget/ImageView;->setClickable(Z)V

    .line 213
    .line 214
    .line 215
    :cond_3
    new-instance v10, Ljava/lang/ref/WeakReference;

    .line 216
    .line 217
    invoke-direct {v10, v0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 218
    .line 219
    .line 220
    new-instance v0, Lfff;

    .line 221
    .line 222
    invoke-direct {v0}, Lfff;-><init>()V

    .line 223
    .line 224
    .line 225
    move-object/from16 v24, v3

    .line 226
    .line 227
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 228
    .line 229
    .line 230
    move-result-object v3

    .line 231
    iget-object v3, v3, Lnqa;->c:Lycf;

    .line 232
    .line 233
    move-object/from16 v25, v5

    .line 234
    .line 235
    new-instance v5, Leqe;

    .line 236
    .line 237
    move-object/from16 v26, v14

    .line 238
    .line 239
    const/4 v14, 0x7

    .line 240
    invoke-direct {v5, v0, v14}, Leqe;-><init>(Lfff;I)V

    .line 241
    .line 242
    .line 243
    invoke-interface {v3, v5}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 244
    .line 245
    .line 246
    new-instance v3, Lfev;

    .line 247
    .line 248
    invoke-direct {v3, v9}, Lfev;-><init>(Ljava/lang/Runnable;)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v7, v3}, Landroid/media/MediaPlayer;->setOnErrorListener(Landroid/media/MediaPlayer$OnErrorListener;)V

    .line 252
    .line 253
    .line 254
    new-instance v3, Lfew;

    .line 255
    .line 256
    invoke-direct {v3, v6, v13, v4, v15}, Lfew;-><init>([Z[ZLandroid/view/TextureView;[Z)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v7, v3}, Landroid/media/MediaPlayer;->setOnPreparedListener(Landroid/media/MediaPlayer$OnPreparedListener;)V

    .line 260
    .line 261
    .line 262
    new-instance v3, Lfeq;

    .line 263
    .line 264
    invoke-direct {v3, v6, v4}, Lfeq;-><init>([ZLandroid/view/TextureView;)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v7, v3}, Landroid/media/MediaPlayer;->setOnVideoSizeChangedListener(Landroid/media/MediaPlayer$OnVideoSizeChangedListener;)V

    .line 268
    .line 269
    .line 270
    new-instance v3, Lfer;

    .line 271
    .line 272
    invoke-direct {v3, v10}, Lfer;-><init>(Ljava/lang/ref/WeakReference;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v7, v3}, Landroid/media/MediaPlayer;->setOnInfoListener(Landroid/media/MediaPlayer$OnInfoListener;)V

    .line 276
    .line 277
    .line 278
    :try_start_0
    new-instance v3, Lffg;

    .line 279
    .line 280
    invoke-direct {v3, v0}, Lffg;-><init>(Lfff;)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v7, v3}, Landroid/media/MediaPlayer;->setDataSource(Landroid/media/MediaDataSource;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v7}, Landroid/media/MediaPlayer;->prepareAsync()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 287
    .line 288
    .line 289
    goto :goto_1

    .line 290
    :catch_0
    move-exception v0

    .line 291
    move-object/from16 v33, v0

    .line 292
    .line 293
    sget-object v0, Lffh;->a:Lxhg;

    .line 294
    .line 295
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object v27

    .line 299
    const/16 v31, 0x116

    .line 300
    .line 301
    const-string v32, "SignboardDownloadDialog.java"

    .line 302
    .line 303
    const-string v28, "Failed to initialize MediaPlayer"

    .line 304
    .line 305
    const-string v29, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog"

    .line 306
    .line 307
    const-string v30, "maybeShow"

    .line 308
    .line 309
    invoke-static/range {v27 .. v33}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 310
    .line 311
    .line 312
    :goto_1
    new-instance v16, Lfdn;

    .line 313
    .line 314
    const/16 v21, 0x3

    .line 315
    .line 316
    move-object/from16 v17, v6

    .line 317
    .line 318
    move-object/from16 v20, v7

    .line 319
    .line 320
    move-object/from16 v18, v13

    .line 321
    .line 322
    move-object/from16 v19, v15

    .line 323
    .line 324
    invoke-direct/range {v16 .. v21}, Lfdn;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 325
    .line 326
    .line 327
    move-object/from16 v0, v16

    .line 328
    .line 329
    move-object/from16 v3, v19

    .line 330
    .line 331
    invoke-virtual {v4, v0}, Landroid/view/TextureView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 332
    .line 333
    .line 334
    new-instance v0, Lfbp;

    .line 335
    .line 336
    const/4 v13, 0x2

    .line 337
    invoke-direct {v0, v3, v2, v13}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v2, v0}, Lcom/airbnb/lottie/LottieAnimationView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 341
    .line 342
    .line 343
    move-object v4, v2

    .line 344
    new-instance v2, Lffb;

    .line 345
    .line 346
    move-object v10, v4

    .line 347
    move-object/from16 v5, v17

    .line 348
    .line 349
    move-object/from16 v6, v18

    .line 350
    .line 351
    move-object/from16 v14, v25

    .line 352
    .line 353
    move-object v4, v3

    .line 354
    move-object/from16 v3, v24

    .line 355
    .line 356
    invoke-direct/range {v2 .. v7}, Lffb;-><init>(Lffh;[Z[Z[ZLandroid/media/MediaPlayer;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v10, v2}, Lcom/airbnb/lottie/LottieAnimationView;->a(Landroid/animation/Animator$AnimatorListener;)V

    .line 360
    .line 361
    .line 362
    new-instance v0, Lffc;

    .line 363
    .line 364
    invoke-direct {v0, v3, v14, v12, v9}, Lffc;-><init>(Lffh;[ZZLjava/lang/Runnable;)V

    .line 365
    .line 366
    .line 367
    invoke-virtual {v8, v0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 368
    .line 369
    .line 370
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    const/4 v10, 0x1

    .line 375
    new-array v4, v10, [Z

    .line 376
    .line 377
    const/4 v15, 0x0

    .line 378
    aput-boolean v10, v4, v15

    .line 379
    .line 380
    new-array v2, v10, [Ljava/lang/Runnable;

    .line 381
    .line 382
    new-instance v5, Lffd;

    .line 383
    .line 384
    invoke-direct {v5, v3, v2, v11, v8}, Lffd;-><init>(Lffh;[Ljava/lang/Runnable;Lqxf;Landroid/view/View;)V

    .line 385
    .line 386
    .line 387
    move-object v6, v2

    .line 388
    new-instance v2, Lfeu;

    .line 389
    .line 390
    move-object v7, v6

    .line 391
    const/4 v6, 0x1

    .line 392
    move-object/from16 v16, v7

    .line 393
    .line 394
    const/4 v7, 0x0

    .line 395
    invoke-direct/range {v2 .. v7}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 396
    .line 397
    .line 398
    move-object/from16 v17, v4

    .line 399
    .line 400
    move-object/from16 v18, v11

    .line 401
    .line 402
    move-object v11, v5

    .line 403
    new-instance v7, Lfet;

    .line 404
    .line 405
    move/from16 v23, v10

    .line 406
    .line 407
    const/4 v10, 0x0

    .line 408
    move-object v6, v8

    .line 409
    move-object v4, v14

    .line 410
    move-object/from16 v5, v16

    .line 411
    .line 412
    move/from16 v14, v23

    .line 413
    .line 414
    move-object v8, v2

    .line 415
    move-object v2, v7

    .line 416
    move-object/from16 v7, v22

    .line 417
    .line 418
    invoke-direct/range {v2 .. v10}, Lfet;-><init>(Lffh;[Z[Ljava/lang/Runnable;Landroid/view/View;Loki;Ljava/lang/Runnable;Ljava/lang/Runnable;I)V

    .line 419
    .line 420
    .line 421
    move-object v10, v6

    .line 422
    move-object v6, v5

    .line 423
    move-object v5, v10

    .line 424
    move-object/from16 v25, v4

    .line 425
    .line 426
    move-object v10, v7

    .line 427
    move-object/from16 v19, v8

    .line 428
    .line 429
    move-object/from16 v16, v9

    .line 430
    .line 431
    move-object v7, v2

    .line 432
    aput-object v7, v6, v15

    .line 433
    .line 434
    iput-object v7, v3, Lffh;->d:Ljava/lang/Runnable;

    .line 435
    .line 436
    const v2, 0x7f0b0153

    .line 437
    .line 438
    .line 439
    invoke-virtual {v5, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 440
    .line 441
    .line 442
    move-result-object v2

    .line 443
    new-instance v4, Lfqt;

    .line 444
    .line 445
    const/4 v8, 0x1

    .line 446
    const/4 v9, 0x0

    .line 447
    move-object v6, v7

    .line 448
    move-object v7, v5

    .line 449
    move-object v5, v6

    .line 450
    move-object/from16 v6, v18

    .line 451
    .line 452
    invoke-direct/range {v4 .. v9}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 453
    .line 454
    .line 455
    move-object v8, v7

    .line 456
    move-object v7, v5

    .line 457
    move-object v5, v8

    .line 458
    move-object v8, v6

    .line 459
    invoke-virtual {v2, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 460
    .line 461
    .line 462
    const v2, 0x7f0b068e

    .line 463
    .line 464
    .line 465
    invoke-virtual {v5, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 466
    .line 467
    .line 468
    move-result-object v15

    .line 469
    new-instance v2, Lfsz;

    .line 470
    .line 471
    const/4 v9, 0x1

    .line 472
    move-object/from16 v6, v25

    .line 473
    .line 474
    move-object/from16 v4, v26

    .line 475
    .line 476
    invoke-direct/range {v2 .. v9}, Lfsz;-><init>(Lffh;Ljava/lang/Runnable;Landroid/view/View;[ZLjava/lang/Runnable;Lqxf;I)V

    .line 477
    .line 478
    .line 479
    move-object v4, v6

    .line 480
    invoke-virtual {v15, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 481
    .line 482
    .line 483
    const v2, 0x7f0b07df

    .line 484
    .line 485
    .line 486
    invoke-virtual {v5, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 487
    .line 488
    .line 489
    move-result-object v2

    .line 490
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;

    .line 491
    .line 492
    invoke-virtual {v2, v14}, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;->setEnabled(Z)V

    .line 493
    .line 494
    .line 495
    invoke-virtual {v2, v14}, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;->setClickable(Z)V

    .line 496
    .line 497
    .line 498
    new-instance v6, Lfcr;

    .line 499
    .line 500
    invoke-direct {v6, v1, v13}, Lfcr;-><init>(Ljava/lang/Object;I)V

    .line 501
    .line 502
    .line 503
    iput-object v6, v2, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;->a:Ltrk;

    .line 504
    .line 505
    invoke-static {}, Ltsh;->a()I

    .line 506
    .line 507
    .line 508
    move-result v1

    .line 509
    const/4 v15, 0x0

    .line 510
    invoke-virtual {v5, v15, v15, v15, v1}, Landroid/view/View;->setPadding(IIII)V

    .line 511
    .line 512
    .line 513
    invoke-static {v10, v15}, Lffh;->d(Loki;Z)V

    .line 514
    .line 515
    .line 516
    sget-object v1, Lnqi;->a:Lnqi;

    .line 517
    .line 518
    invoke-virtual {v11, v1}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 519
    .line 520
    .line 521
    iget-object v2, v3, Lffh;->e:Ltsg;

    .line 522
    .line 523
    invoke-virtual {v2, v1}, Ltsg;->d(Ljava/util/concurrent/Executor;)V

    .line 524
    .line 525
    .line 526
    const v1, 0x7f0b01bb

    .line 527
    .line 528
    .line 529
    invoke-virtual {v5, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 530
    .line 531
    .line 532
    move-result-object v1

    .line 533
    if-eqz v1, :cond_4

    .line 534
    .line 535
    new-instance v2, Lfbp;

    .line 536
    .line 537
    const/4 v6, 0x3

    .line 538
    const/4 v9, 0x0

    .line 539
    invoke-direct {v2, v3, v8, v6, v9}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 540
    .line 541
    .line 542
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 543
    .line 544
    .line 545
    :cond_4
    invoke-static {}, Lqyi;->v()Lqye;

    .line 546
    .line 547
    .line 548
    move-result-object v1

    .line 549
    invoke-virtual {v1, v5}, Lqye;->F(Landroid/view/View;)V

    .line 550
    .line 551
    .line 552
    invoke-interface {v8}, Lqxf;->a()Landroid/view/View;

    .line 553
    .line 554
    .line 555
    move-result-object v2

    .line 556
    invoke-virtual {v1, v2}, Lqye;->e(Landroid/view/View;)V

    .line 557
    .line 558
    .line 559
    invoke-virtual {v1}, Lqye;->b()Lqye;

    .line 560
    .line 561
    .line 562
    move-result-object v1

    .line 563
    invoke-virtual {v1}, Lqye;->a()Lqye;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    invoke-virtual {v1, v14}, Lqye;->B(Z)V

    .line 568
    .line 569
    .line 570
    sget-object v2, Lqyd;->d:Lqyd;

    .line 571
    .line 572
    iput-object v2, v1, Lqye;->k:Lqyd;

    .line 573
    .line 574
    invoke-virtual {v1, v14}, Lqye;->g(Z)V

    .line 575
    .line 576
    .line 577
    xor-int/lit8 v2, v12, 0x1

    .line 578
    .line 579
    invoke-virtual {v1, v2}, Lqye;->t(Z)V

    .line 580
    .line 581
    .line 582
    new-instance v2, Lffe;

    .line 583
    .line 584
    move-object v6, v0

    .line 585
    move-object v9, v10

    .line 586
    move-object/from16 v13, v16

    .line 587
    .line 588
    move-object/from16 v10, v17

    .line 589
    .line 590
    move-object/from16 v14, v19

    .line 591
    .line 592
    invoke-direct/range {v2 .. v14}, Lffe;-><init>(Lffh;[ZLandroid/view/View;Lmsa;Ljava/lang/Runnable;Lqxf;Loki;[ZLmtp;ZLjava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 593
    .line 594
    .line 595
    iput-object v2, v1, Lqye;->d:Lqxc;

    .line 596
    .line 597
    invoke-virtual {v1}, Lqye;->c()Lqyi;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    invoke-interface {v8, v0}, Lqxf;->v(Lqyi;)V

    .line 602
    .line 603
    .line 604
    :cond_5
    return-void
.end method

.method public final D()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object v1, p0, Lffr;->j:Landroid/content/ServiceConnection;

    .line 3
    .line 4
    if-eqz v1, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lffr;->g:Landroid/content/Context;

    .line 7
    .line 8
    invoke-virtual {v2, v1}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    :cond_0
    iput-object v0, p0, Lffr;->j:Landroid/content/ServiceConnection;

    .line 12
    .line 13
    return-void

    .line 14
    :catchall_0
    move-exception v1

    .line 15
    iput-object v0, p0, Lffr;->j:Landroid/content/ServiceConnection;

    .line 16
    .line 17
    throw v1
.end method

.method public final E()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lffr;->D:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lffr;->H()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public final F()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, v0, Lfgp;->U:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lfgp;->c:Lomh;

    .line 10
    .line 11
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-boolean v0, p0, Lffr;->E:Z

    .line 24
    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    iget-object p0, p0, Lffr;->f:Lfgp;

    .line 28
    .line 29
    invoke-virtual {p0}, Lfgp;->y()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    const/4 p0, 0x1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 p0, 0x0

    .line 38
    :goto_0
    return p0
.end method

.method protected final c()V
    .locals 7

    .line 1
    iget-object v0, p0, Lffr;->F:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v2, p0, Lffr;->F:Lycb;

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lffr;->G:Lycb;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 17
    .line 18
    .line 19
    iput-object v2, p0, Lffr;->G:Lycb;

    .line 20
    .line 21
    :cond_1
    iput-boolean v1, p0, Lffr;->m:Z

    .line 22
    .line 23
    iget-object v0, p0, Lffr;->K:Lfeo;

    .line 24
    .line 25
    invoke-virtual {v0}, Lfeo;->a()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    invoke-virtual {p0}, Lojv;->hp()V

    .line 35
    .line 36
    .line 37
    :cond_2
    iget-object v0, p0, Lffr;->T:Lffy;

    .line 38
    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    iget-object v3, p0, Lffr;->R:Lqhw;

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-interface {v3, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 52
    .line 53
    .line 54
    iput-object v2, p0, Lffr;->T:Lffy;

    .line 55
    .line 56
    :cond_3
    iget-object v0, p0, Lffr;->X:Lmtp;

    .line 57
    .line 58
    invoke-virtual {v0}, Lmtp;->g()V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lffr;->W:Lpmi;

    .line 62
    .line 63
    invoke-virtual {v0}, Lpmi;->g()V

    .line 64
    .line 65
    .line 66
    iget-object v0, p0, Lffr;->Y:Lriv;

    .line 67
    .line 68
    invoke-virtual {v0}, Lriv;->f()V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lffr;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Lxhd;

    .line 78
    .line 79
    const/16 v3, 0x169

    .line 80
    .line 81
    const-string v4, "SignboardExtension.java"

    .line 82
    .line 83
    const-string v5, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 84
    .line 85
    const-string v6, "onDestroyExtension"

    .line 86
    .line 87
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Lxhd;

    .line 92
    .line 93
    const-string v3, "destroying signboard extension"

    .line 94
    .line 95
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    iget-object v0, p0, Lffr;->e:Lfem;

    .line 99
    .line 100
    if-eqz v0, :cond_4

    .line 101
    .line 102
    iput-boolean v1, v0, Lfem;->l:Z

    .line 103
    .line 104
    iget-object v1, v0, Lfem;->i:Ljava/lang/Runnable;

    .line 105
    .line 106
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 107
    .line 108
    .line 109
    iget-object v1, v0, Lfem;->a:Lmvx;

    .line 110
    .line 111
    invoke-virtual {v1}, Lmvx;->a()V

    .line 112
    .line 113
    .line 114
    iget-object v1, v0, Lfem;->b:Lmvx;

    .line 115
    .line 116
    invoke-virtual {v1}, Lmvx;->a()V

    .line 117
    .line 118
    .line 119
    iget-object v1, v0, Lfem;->c:Lmvx;

    .line 120
    .line 121
    invoke-virtual {v1}, Lmvx;->a()V

    .line 122
    .line 123
    .line 124
    iget-object v1, v0, Lfem;->d:Lmvx;

    .line 125
    .line 126
    invoke-virtual {v1}, Lmvx;->a()V

    .line 127
    .line 128
    .line 129
    iget-object v1, v0, Lfem;->m:Lmtp;

    .line 130
    .line 131
    invoke-virtual {v1}, Lmtp;->g()V

    .line 132
    .line 133
    .line 134
    iget-object v1, v0, Lfem;->e:Lmvx;

    .line 135
    .line 136
    invoke-virtual {v1}, Lmvx;->a()V

    .line 137
    .line 138
    .line 139
    iget-object v1, v0, Lfem;->f:Lmvx;

    .line 140
    .line 141
    invoke-virtual {v1}, Lmvx;->a()V

    .line 142
    .line 143
    .line 144
    iget-object v0, v0, Lfem;->g:Lmvx;

    .line 145
    .line 146
    invoke-virtual {v0}, Lmvx;->a()V

    .line 147
    .line 148
    .line 149
    iput-object v2, p0, Lffr;->e:Lfem;

    .line 150
    .line 151
    :cond_4
    iput-object v2, p0, Lffr;->f:Lfgp;

    .line 152
    .line 153
    iget-object v0, p0, Lffr;->p:Lfgu;

    .line 154
    .line 155
    if-eqz v0, :cond_5

    .line 156
    .line 157
    iput-object v2, v0, Lfgu;->g:Landroid/view/View;

    .line 158
    .line 159
    iget-object v1, v0, Lfgu;->c:Lkab;

    .line 160
    .line 161
    const/4 v3, 0x1

    .line 162
    invoke-virtual {v1, v3}, Lkab;->b(Z)V

    .line 163
    .line 164
    .line 165
    iget-object v0, v0, Lfgu;->d:Lkab;

    .line 166
    .line 167
    invoke-virtual {v0, v3}, Lkab;->b(Z)V

    .line 168
    .line 169
    .line 170
    iput-object v2, p0, Lffr;->p:Lfgu;

    .line 171
    .line 172
    :cond_5
    invoke-static {}, Lmtq;->h()V

    .line 173
    .line 174
    .line 175
    invoke-virtual {p0}, Lffr;->D()V

    .line 176
    .line 177
    .line 178
    iget-object p0, p0, Lffr;->L:Lfgt;

    .line 179
    .line 180
    iget-object v0, p0, Lfgt;->g:Lpmi;

    .line 181
    .line 182
    invoke-virtual {v0}, Lpmi;->g()V

    .line 183
    .line 184
    .line 185
    iget-object p0, p0, Lfgt;->e:Lplm;

    .line 186
    .line 187
    invoke-virtual {p0}, Lplm;->d()V

    .line 188
    .line 189
    .line 190
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lpmj;->h()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    iput-boolean p1, p0, Lffr;->V:Z

    .line 9
    .line 10
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p1}, Loki;->A()Lpvz;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iget-object p4, p0, Lffr;->Z:Lpvx;

    .line 19
    .line 20
    invoke-interface {p1, p4}, Lpvz;->l(Lpvx;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {p1}, Loki;->dB()Lmrd;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-interface {p1}, Lmrd;->v()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    const/4 p4, 0x1

    .line 36
    xor-int/2addr p1, p4

    .line 37
    iput-boolean p1, p0, Lffr;->u:Z

    .line 38
    .line 39
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-virtual {p1}, Loki;->E()Lqxf;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    iget-object p5, p0, Lffr;->H:Lffh;

    .line 48
    .line 49
    invoke-virtual {p5, p1}, Lffh;->b(Lqxf;)V

    .line 50
    .line 51
    .line 52
    iget-object p1, p0, Lffr;->F:Lycb;

    .line 53
    .line 54
    if-eqz p1, :cond_0

    .line 55
    .line 56
    invoke-interface {p1}, Lycb;->isDone()Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-nez p1, :cond_0

    .line 61
    .line 62
    iget-object p1, p0, Lffr;->F:Lycb;

    .line 63
    .line 64
    new-instance p5, Lpil;

    .line 65
    .line 66
    invoke-direct {p5, p0, p2, p3, p4}, Lpil;-><init>(Lffr;Landroid/view/inputmethod/EditorInfo;ZI)V

    .line 67
    .line 68
    .line 69
    sget-object p0, Lnqi;->a:Lnqi;

    .line 70
    .line 71
    invoke-static {p1, p5, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    const/4 p1, 0x0

    .line 76
    iput-object p1, p0, Lffr;->F:Lycb;

    .line 77
    .line 78
    invoke-virtual {p0, p2, p3}, Lffr;->y(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 79
    .line 80
    .line 81
    :goto_0
    return p4
.end method

.method public final ga()V
    .locals 1

    .line 1
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lfgp;->z()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lffr;->f:Lfgp;

    .line 12
    .line 13
    invoke-virtual {p0}, Lfgp;->o()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final hF()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lffr;->V:Z

    .line 2
    .line 3
    return p0
.end method

.method public final hp()V
    .locals 8

    .line 1
    iget-object v0, p0, Lffr;->G:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v2, p0, Lffr;->G:Lycb;

    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object v3, p0, Lffr;->Z:Lpvx;

    .line 21
    .line 22
    invoke-interface {v0, v3}, Lpvz;->q(Lpvx;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0, p0}, Loki;->d(Lnzf;)V

    .line 30
    .line 31
    .line 32
    iput-object v2, p0, Lffr;->q:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 33
    .line 34
    iget-object v0, p0, Lffr;->H:Lffh;

    .line 35
    .line 36
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual {v3}, Loki;->E()Lqxf;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    invoke-virtual {v0, v3}, Lffh;->b(Lqxf;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/4 v3, 0x1

    .line 52
    invoke-static {v0, v3}, Lffh;->d(Loki;Z)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 56
    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    iput-object v2, v0, Lfgp;->i:Landroid/view/inputmethod/EditorInfo;

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Lfgp;->j(Z)V

    .line 62
    .line 63
    .line 64
    iput-object v2, v0, Lfgp;->S:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 65
    .line 66
    iget-object v0, p0, Lffr;->l:Lycb;

    .line 67
    .line 68
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 69
    .line 70
    .line 71
    sget-object v0, Lffr;->Q:Lomh;

    .line 72
    .line 73
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    check-cast v4, Ljava/lang/Long;

    .line 78
    .line 79
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 80
    .line 81
    .line 82
    move-result-wide v4

    .line 83
    const-wide/16 v6, 0x0

    .line 84
    .line 85
    cmp-long v4, v4, v6

    .line 86
    .line 87
    if-lez v4, :cond_1

    .line 88
    .line 89
    sget-object v4, Lnqi;->b:Lnqi;

    .line 90
    .line 91
    new-instance v5, Ldef;

    .line 92
    .line 93
    const/4 v6, 0x4

    .line 94
    invoke-direct {v5, p0, v6}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Ljava/lang/Long;

    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 104
    .line 105
    .line 106
    move-result-wide v6

    .line 107
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 108
    .line 109
    invoke-interface {v4, v5, v6, v7, v0}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    iput-object v0, p0, Lffr;->l:Lycb;

    .line 114
    .line 115
    :cond_1
    iget-boolean v0, p0, Lffr;->m:Z

    .line 116
    .line 117
    if-eqz v0, :cond_2

    .line 118
    .line 119
    iput-boolean v3, p0, Lffr;->o:Z

    .line 120
    .line 121
    :cond_2
    iget-object v0, p0, Lffr;->L:Lfgt;

    .line 122
    .line 123
    iget-boolean v3, v0, Lfgt;->h:Z

    .line 124
    .line 125
    if-eqz v3, :cond_3

    .line 126
    .line 127
    iput-boolean v1, v0, Lfgt;->h:Z

    .line 128
    .line 129
    invoke-static {}, Lmtq;->h()V

    .line 130
    .line 131
    .line 132
    iget-object v0, v0, Lfgt;->f:Lmtp;

    .line 133
    .line 134
    invoke-virtual {v0}, Lmtp;->g()V

    .line 135
    .line 136
    .line 137
    :cond_3
    const/4 v0, -0x1

    .line 138
    iput v0, p0, Lffr;->y:I

    .line 139
    .line 140
    iput v0, p0, Lffr;->z:I

    .line 141
    .line 142
    iput v0, p0, Lffr;->A:I

    .line 143
    .line 144
    iput v0, p0, Lffr;->B:I

    .line 145
    .line 146
    invoke-super {p0}, Lojv;->hp()V

    .line 147
    .line 148
    .line 149
    iput-boolean v1, p0, Lffr;->s:Z

    .line 150
    .line 151
    iput-boolean v1, p0, Lffr;->C:Z

    .line 152
    .line 153
    iput-object v2, p0, Lffr;->J:Lqgi;

    .line 154
    .line 155
    iput-object v2, p0, Lffr;->I:Landroid/view/View;

    .line 156
    .line 157
    iget-object v0, p0, Lffr;->N:Lnrb;

    .line 158
    .line 159
    if-eqz v0, :cond_4

    .line 160
    .line 161
    invoke-virtual {v0}, Lnrb;->c()V

    .line 162
    .line 163
    .line 164
    iput-object v2, p0, Lffr;->N:Lnrb;

    .line 165
    .line 166
    :cond_4
    return-void
.end method

.method protected final if()V
    .locals 7

    .line 1
    sget-object v0, Lffr;->a:Lxhg;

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
    const/16 v1, 0x138

    .line 10
    .line 11
    const-string v2, "SignboardExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 14
    .line 15
    const-string v4, "onCreateExtension"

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
    const-string v1, "creating signboard extension"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lffy;

    .line 29
    .line 30
    iget-object v1, p0, Lffr;->g:Landroid/content/Context;

    .line 31
    .line 32
    iget-object v2, p0, Lffr;->S:Lqhs;

    .line 33
    .line 34
    invoke-direct {v0, v1, v2}, Lffy;-><init>(Landroid/content/Context;Lqhs;)V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lffr;->T:Lffy;

    .line 38
    .line 39
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iget-object v2, p0, Lffr;->R:Lqhw;

    .line 44
    .line 45
    invoke-interface {v2, v0}, Lqhw;->b(Ljava/util/Collection;)Lqhw;

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Lffr;->Y:Lriv;

    .line 49
    .line 50
    sget-object v2, Lnqi;->a:Lnqi;

    .line 51
    .line 52
    invoke-virtual {v0, v2}, Lriv;->e(Ljava/util/concurrent/Executor;)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Lffr;->W:Lpmi;

    .line 56
    .line 57
    invoke-virtual {v0, v2}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 58
    .line 59
    .line 60
    iget-object v0, p0, Lffr;->X:Lmtp;

    .line 61
    .line 62
    invoke-virtual {v0, v2}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 63
    .line 64
    .line 65
    new-instance v0, Lfem;

    .line 66
    .line 67
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    new-instance v4, Lfcw;

    .line 72
    .line 73
    const/16 v5, 0x12

    .line 74
    .line 75
    invoke-direct {v4, p0, v5}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    new-instance v5, Lgnz;

    .line 79
    .line 80
    const/4 v6, 0x1

    .line 81
    invoke-direct {v5, p0, v6}, Lgnz;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-direct {v0, v1, v3, v4, v5}, Lfem;-><init>(Landroid/content/Context;Loki;Ljava/lang/Runnable;Lmux;)V

    .line 85
    .line 86
    .line 87
    iput-object v0, p0, Lffr;->e:Lfem;

    .line 88
    .line 89
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    new-instance v1, Lfgu;

    .line 98
    .line 99
    new-instance v3, Lfgf;

    .line 100
    .line 101
    invoke-direct {v3, p0, v6}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    invoke-direct {v1, v0, v3}, Lfgu;-><init>(Lpvz;Ljava/util/function/Supplier;)V

    .line 105
    .line 106
    .line 107
    iput-object v1, p0, Lffr;->p:Lfgu;

    .line 108
    .line 109
    iget-object p0, p0, Lffr;->L:Lfgt;

    .line 110
    .line 111
    iget-object v0, p0, Lfgt;->e:Lplm;

    .line 112
    .line 113
    invoke-virtual {v0, v2}, Lplm;->c(Ljava/util/concurrent/Executor;)V

    .line 114
    .line 115
    .line 116
    iget-object p0, p0, Lfgt;->g:Lpmi;

    .line 117
    .line 118
    invoke-virtual {p0, v2}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 119
    .line 120
    .line 121
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 13

    .line 1
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    invoke-virtual {v0}, Lfgp;->z()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_7

    .line 11
    .line 12
    invoke-virtual {p1}, Lojj;->a()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/16 v2, 0x43

    .line 17
    .line 18
    if-ne v0, v2, :cond_1

    .line 19
    .line 20
    iget-boolean v0, p0, Lffr;->t:Z

    .line 21
    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    move v0, v2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p1}, Lojj;->c(Lojj;)Lojj;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-instance v0, Lqey;

    .line 35
    .line 36
    const/16 v1, -0x2796

    .line 37
    .line 38
    const v2, 0x7fffffff

    .line 39
    .line 40
    .line 41
    const/4 v3, 0x0

    .line 42
    invoke-direct {v0, v1, v3, v3, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p1, v0}, Lojj;->o(Lqey;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 49
    .line 50
    .line 51
    const/4 v1, 0x1

    .line 52
    goto :goto_2

    .line 53
    :cond_1
    :goto_0
    iget-wide v2, p1, Lojj;->j:J

    .line 54
    .line 55
    const-wide/16 v4, 0x0

    .line 56
    .line 57
    cmp-long p1, v2, v4

    .line 58
    .line 59
    if-lez p1, :cond_5

    .line 60
    .line 61
    iget-object p1, p0, Lffr;->f:Lfgp;

    .line 62
    .line 63
    iget-object v2, p1, Lfgp;->R:Lfhb;

    .line 64
    .line 65
    invoke-virtual {v2}, Lfhb;->c()V

    .line 66
    .line 67
    .line 68
    iget-object v2, p1, Lfgp;->m:Lffr;

    .line 69
    .line 70
    iget-boolean v2, v2, Lffr;->u:Z

    .line 71
    .line 72
    if-eqz v2, :cond_2

    .line 73
    .line 74
    invoke-virtual {p1}, Lfgp;->h()V

    .line 75
    .line 76
    .line 77
    :cond_2
    iget-object p1, p1, Lfgp;->K:Lfhg;

    .line 78
    .line 79
    invoke-virtual {p1}, Lfhg;->c()V

    .line 80
    .line 81
    .line 82
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    iput-object p1, p0, Lffr;->r:Lj$/time/Instant;

    .line 87
    .line 88
    const/16 p1, 0x1d

    .line 89
    .line 90
    if-lt v0, p1, :cond_3

    .line 91
    .line 92
    const/16 p1, 0x36

    .line 93
    .line 94
    if-le v0, p1, :cond_4

    .line 95
    .line 96
    :cond_3
    sget-object p1, Lqfa;->a:Lqez;

    .line 97
    .line 98
    invoke-static {v0}, Lqez;->e(I)Z

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    if-eqz p1, :cond_5

    .line 103
    .line 104
    :cond_4
    iput-boolean v1, p0, Lffr;->t:Z

    .line 105
    .line 106
    :cond_5
    const/16 p1, -0x2722

    .line 107
    .line 108
    if-ne v0, p1, :cond_7

    .line 109
    .line 110
    iget-object p0, p0, Lffr;->f:Lfgp;

    .line 111
    .line 112
    invoke-static {}, Ltsh;->w()I

    .line 113
    .line 114
    .line 115
    move-result p1

    .line 116
    invoke-static {}, Ltsh;->u()I

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    invoke-virtual {p0}, Lfgp;->b()I

    .line 121
    .line 122
    .line 123
    move-result v2

    .line 124
    invoke-virtual {p0}, Lfgp;->a()I

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    iget v5, p0, Lfgp;->r:I

    .line 129
    .line 130
    div-int/lit8 v4, v2, 0x2

    .line 131
    .line 132
    add-int/2addr v4, v5

    .line 133
    if-ltz v4, :cond_7

    .line 134
    .line 135
    if-gt v4, p1, :cond_7

    .line 136
    .line 137
    shr-int/lit8 v6, p1, 0x1

    .line 138
    .line 139
    if-ge v4, v6, :cond_6

    .line 140
    .line 141
    iget p1, p0, Lfgp;->L:I

    .line 142
    .line 143
    goto :goto_1

    .line 144
    :cond_6
    iget v2, p0, Lfgp;->L:I

    .line 145
    .line 146
    :goto_1
    sub-int/2addr p1, v2

    .line 147
    move v9, p1

    .line 148
    iput v5, p0, Lfgp;->W:I

    .line 149
    .line 150
    iget v11, p0, Lfgp;->y:I

    .line 151
    .line 152
    sub-int/2addr v0, v3

    .line 153
    sub-int v12, v0, v11

    .line 154
    .line 155
    iget-object v4, p0, Lfgp;->D:Lfeg;

    .line 156
    .line 157
    iget v6, p0, Lfgp;->s:I

    .line 158
    .line 159
    const/4 v7, 0x0

    .line 160
    const/4 v8, 0x0

    .line 161
    move v10, v9

    .line 162
    invoke-virtual/range {v4 .. v12}, Lfeg;->b(IIFFIIII)V

    .line 163
    .line 164
    .line 165
    :cond_7
    :goto_2
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final u(Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lffr;->F()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfgp;->z()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 16
    .line 17
    invoke-virtual {v0}, Lfgp;->g()V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lffr;->f:Lfgp;

    .line 22
    .line 23
    :cond_0
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    iget-object v0, p0, Lffr;->R:Lqhw;

    .line 28
    .line 29
    new-instance v1, Lfgp;

    .line 30
    .line 31
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-direct {v1, p1, v0, v2, p0}, Lfgp;-><init>(Landroid/content/Context;Lqhw;Loki;Lffr;)V

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Lffr;->f:Lfgp;

    .line 39
    .line 40
    iget-object p0, p0, Lffr;->q:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 41
    .line 42
    if-eqz p0, :cond_1

    .line 43
    .line 44
    invoke-virtual {v1, p0}, Lfgp;->l(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method public final v()V
    .locals 5

    .line 1
    sget-object v0, Lfgp;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object v0, p0, Lffr;->g:Landroid/content/Context;

    .line 18
    .line 19
    invoke-static {v0}, Lffr;->e(Landroid/content/Context;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    :goto_0
    if-eqz v0, :cond_1

    .line 24
    .line 25
    iget-boolean v1, p0, Lffr;->E:Z

    .line 26
    .line 27
    if-nez v1, :cond_1

    .line 28
    .line 29
    iget-object v1, p0, Lffr;->g:Landroid/content/Context;

    .line 30
    .line 31
    invoke-static {v1}, Lolo;->a(Landroid/content/Context;)Lolq;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    new-instance v2, Lffk;

    .line 36
    .line 37
    const/4 v3, 0x1

    .line 38
    invoke-direct {v2, v3}, Lffk;-><init>(I)V

    .line 39
    .line 40
    .line 41
    new-instance v3, Lfcw;

    .line 42
    .line 43
    const/16 v4, 0xe

    .line 44
    .line 45
    invoke-direct {v3, p0, v4}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    new-instance p0, Lfcw;

    .line 49
    .line 50
    const/16 v4, 0xf

    .line 51
    .line 52
    invoke-direct {p0, v0, v4}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-interface {v1, v0, v2, v3, p0}, Lolq;->b(Ljava/lang/String;Ljava/util/function/Consumer;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    return-void
.end method

.method public final w()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lffr;->s:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lfgp;->A()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-boolean v0, p0, Lffr;->x:Z

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v1, "auto_show_signboard"

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-virtual {v0, v1, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    iget-object v0, p0, Lffr;->M:Lsgf;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    new-instance v1, Lfdy;

    .line 47
    .line 48
    const/4 v2, 0x2

    .line 49
    invoke-direct {v1, p0, v2}, Lfdy;-><init>(Lffr;I)V

    .line 50
    .line 51
    .line 52
    sget-object p0, Lnqi;->a:Lnqi;

    .line 53
    .line 54
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    return-void
.end method

.method public final x()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lffr;->C:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lffr;->i:Z

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lffr;->U:Lycb;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 24
    .line 25
    iget-object v1, p0, Lffr;->g:Landroid/content/Context;

    .line 26
    .line 27
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const-class v2, Lmuq;

    .line 32
    .line 33
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lmuq;

    .line 38
    .line 39
    if-eqz v1, :cond_1

    .line 40
    .line 41
    new-instance v2, Lffi;

    .line 42
    .line 43
    const/4 v3, 0x2

    .line 44
    const/4 v4, 0x0

    .line 45
    invoke-direct {v2, p0, v1, v3, v4}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 46
    .line 47
    .line 48
    invoke-interface {v0, v2}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    new-instance v5, Lepo;

    .line 57
    .line 58
    invoke-direct {v5, p0, v0, v3}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2, v5, v0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    new-instance v3, Lfnv;

    .line 66
    .line 67
    const/4 v5, 0x1

    .line 68
    invoke-direct {v3, p0, v1, v5, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v3, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    iput-object v0, p0, Lffr;->U:Lycb;

    .line 76
    .line 77
    :cond_1
    return-void
.end method

.method public final y(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_c

    .line 6
    .line 7
    iget-object v0, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_c

    .line 14
    .line 15
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v1, p0, Lffr;->e:Lfem;

    .line 20
    .line 21
    const/4 v2, 0x1

    .line 22
    const/4 v3, 0x0

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    invoke-virtual {v1}, Lfem;->gj()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    invoke-static {p1}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    move v1, v2

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move v1, v3

    .line 40
    :goto_0
    iput-boolean v1, p0, Lffr;->C:Z

    .line 41
    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    invoke-virtual {p0}, Lffr;->E()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-eqz v1, :cond_1

    .line 49
    .line 50
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {v1, p0}, Loki;->b(Lnzf;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    invoke-direct {p0}, Lffr;->H()Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    if-eqz v1, :cond_2

    .line 62
    .line 63
    iget-boolean v1, p0, Lffr;->C:Z

    .line 64
    .line 65
    if-eqz v1, :cond_2

    .line 66
    .line 67
    move v1, v2

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    move v1, v3

    .line 70
    :goto_1
    if-eqz p2, :cond_4

    .line 71
    .line 72
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    const-string v4, "signLanguage"

    .line 77
    .line 78
    invoke-static {p2, v4, p1}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    iput-boolean p2, p0, Lffr;->x:Z

    .line 83
    .line 84
    if-eqz p2, :cond_4

    .line 85
    .line 86
    if-nez v1, :cond_3

    .line 87
    .line 88
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 93
    .line 94
    .line 95
    move-result-object p2

    .line 96
    const-string v1, "auto_show_signboard"

    .line 97
    .line 98
    invoke-virtual {p2, v1, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    if-nez p2, :cond_3

    .line 103
    .line 104
    move v1, v3

    .line 105
    goto :goto_2

    .line 106
    :cond_3
    move v1, v2

    .line 107
    :cond_4
    :goto_2
    if-eqz v1, :cond_5

    .line 108
    .line 109
    if-eqz v0, :cond_8

    .line 110
    .line 111
    invoke-virtual {p0}, Lffr;->v()V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p0, v0}, Lffr;->u(Landroid/content/Context;)V

    .line 115
    .line 116
    .line 117
    goto :goto_4

    .line 118
    :cond_5
    if-eqz v0, :cond_8

    .line 119
    .line 120
    invoke-virtual {p0}, Lffr;->E()Z

    .line 121
    .line 122
    .line 123
    move-result p2

    .line 124
    if-eqz p2, :cond_8

    .line 125
    .line 126
    iget-object p2, p0, Lffr;->G:Lycb;

    .line 127
    .line 128
    if-eqz p2, :cond_6

    .line 129
    .line 130
    invoke-interface {p2, v3}, Lycb;->cancel(Z)Z

    .line 131
    .line 132
    .line 133
    :cond_6
    iget-object p2, p0, Lffr;->M:Lsgf;

    .line 134
    .line 135
    sget-object v4, Lfgp;->a:Lxhg;

    .line 136
    .line 137
    const-string v4, "signboard"

    .line 138
    .line 139
    invoke-virtual {p2, v4}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    if-nez p2, :cond_7

    .line 144
    .line 145
    sget-object p2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 146
    .line 147
    invoke-static {p2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object p2

    .line 151
    goto :goto_3

    .line 152
    :cond_7
    invoke-static {p2}, Lybv;->v(Lycb;)Lybv;

    .line 153
    .line 154
    .line 155
    move-result-object p2

    .line 156
    new-instance v4, Lfdi;

    .line 157
    .line 158
    const/4 v5, 0x2

    .line 159
    invoke-direct {v4, v0, v5}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 167
    .line 168
    invoke-virtual {p2, v4, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 169
    .line 170
    .line 171
    move-result-object p2

    .line 172
    :goto_3
    iput-object p2, p0, Lffr;->G:Lycb;

    .line 173
    .line 174
    new-instance v0, Lfir;

    .line 175
    .line 176
    invoke-direct {v0, p0, p2, p1, v2}, Lfir;-><init>(Lffr;Lycb;Landroid/view/inputmethod/EditorInfo;I)V

    .line 177
    .line 178
    .line 179
    sget-object v2, Lnqi;->a:Lnqi;

    .line 180
    .line 181
    invoke-static {p2, v0, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 182
    .line 183
    .line 184
    :cond_8
    :goto_4
    iget-object p2, p0, Lffr;->e:Lfem;

    .line 185
    .line 186
    if-eqz p2, :cond_9

    .line 187
    .line 188
    iget-object v0, p2, Lfem;->a:Lmvx;

    .line 189
    .line 190
    invoke-virtual {v0}, Lmvx;->d()V

    .line 191
    .line 192
    .line 193
    iget-object p2, p2, Lfem;->b:Lmvx;

    .line 194
    .line 195
    invoke-virtual {p2}, Lmvx;->d()V

    .line 196
    .line 197
    .line 198
    :cond_9
    iget-object p2, p0, Lffr;->f:Lfgp;

    .line 199
    .line 200
    if-eqz p2, :cond_a

    .line 201
    .line 202
    iget-boolean v0, p0, Lffr;->C:Z

    .line 203
    .line 204
    invoke-virtual {p2, p1, v0}, Lfgp;->k(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 205
    .line 206
    .line 207
    if-eqz v1, :cond_a

    .line 208
    .line 209
    iget-object p1, p0, Lffr;->f:Lfgp;

    .line 210
    .line 211
    invoke-virtual {p1, v3}, Lfgp;->q(Z)V

    .line 212
    .line 213
    .line 214
    :cond_a
    invoke-virtual {p0}, Lffr;->x()V

    .line 215
    .line 216
    .line 217
    iget-boolean p1, p0, Lffr;->m:Z

    .line 218
    .line 219
    if-eqz p1, :cond_b

    .line 220
    .line 221
    invoke-virtual {p0}, Lffr;->B()V

    .line 222
    .line 223
    .line 224
    :cond_b
    invoke-static {}, Lmtq;->v()Z

    .line 225
    .line 226
    .line 227
    move-result p1

    .line 228
    if-eqz p1, :cond_c

    .line 229
    .line 230
    iget-boolean p0, p0, Lffr;->C:Z

    .line 231
    .line 232
    if-nez p0, :cond_c

    .line 233
    .line 234
    invoke-static {}, Lmtq;->h()V

    .line 235
    .line 236
    .line 237
    :cond_c
    return-void
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lffr;->q:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 2
    .line 3
    iget-object p0, p0, Lffr;->f:Lfgp;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lfgp;->l(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
