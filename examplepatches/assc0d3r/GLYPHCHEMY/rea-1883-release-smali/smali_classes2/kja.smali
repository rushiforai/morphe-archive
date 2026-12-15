.class public final Lkja;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lxhg;

.field static final b:Lomh;

.field public static final c:Laawg;

.field public static final d:Laawg;


# instance fields
.field public final e:Lqia;

.field public final f:Lscy;

.field public g:J

.field public h:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/ramblerprocessor/RamblerTrainingCacheMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkja;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "training_cache_rambler_max_audio_bytes"

    .line 10
    .line 11
    const-wide/32 v1, 0x100000

    .line 12
    .line 13
    .line 14
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lkja;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "OggS"

    .line 21
    .line 22
    invoke-static {v0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lkja;->c:Laawg;

    .line 27
    .line 28
    const-string v0, "OpusHead"

    .line 29
    .line 30
    invoke-static {v0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lkja;->d:Laawg;

    .line 35
    .line 36
    return-void
.end method

.method public constructor <init>(Lscy;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Lkja;->g:J

    .line 7
    .line 8
    new-instance v0, Lkjb;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lkjb;-><init>(Lkja;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lkja;->e:Lqia;

    .line 14
    .line 15
    iput-object p1, p0, Lkja;->f:Lscy;

    .line 16
    .line 17
    return-void
.end method

.method public static c(Laawg;II)J
    .locals 4

    .line 1
    add-int/lit8 p2, p2, -0x1

    .line 2
    .line 3
    const-wide/16 v0, 0x0

    .line 4
    .line 5
    :goto_0
    if-ltz p2, :cond_0

    .line 6
    .line 7
    const/16 v2, 0x8

    .line 8
    .line 9
    shl-long/2addr v0, v2

    .line 10
    add-int v2, p1, p2

    .line 11
    .line 12
    invoke-virtual {p0, v2}, Laawg;->a(I)B

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    and-int/lit16 v2, v2, 0xff

    .line 17
    .line 18
    int-to-long v2, v2

    .line 19
    or-long/2addr v0, v2

    .line 20
    add-int/lit8 p2, p2, -0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-wide v0
.end method

.method public static d(Laawg;ILaawg;)Z
    .locals 4

    .line 1
    invoke-virtual {p2}, Laawg;->c()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/2addr v0, p1

    .line 6
    invoke-virtual {p0}, Laawg;->c()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    if-gt v0, v1, :cond_1

    .line 12
    .line 13
    move v0, v2

    .line 14
    :goto_0
    invoke-virtual {p2}, Laawg;->c()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-ge v0, v1, :cond_0

    .line 19
    .line 20
    add-int v1, p1, v0

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Laawg;->a(I)B

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-virtual {p2, v0}, Laawg;->a(I)B

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-ne v1, v3, :cond_1

    .line 31
    .line 32
    add-int/lit8 v0, v0, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 v2, 0x1

    .line 36
    :cond_1
    return v2
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkja;->e:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lkjb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
