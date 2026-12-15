.class public final Lfqx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:J

.field static final c:Lj$/time/Duration;


# instance fields
.field private final A:Lrbe;

.field public final d:Landroid/content/Context;

.field public final e:Lqhw;

.field public final f:Lftr;

.field public g:Z

.field public final h:Ljava/util/Map;

.field public i:Lrbk;

.field public j:Lpvy;

.field public k:Lwyx;

.field public l:Lpho;

.field public m:Landroid/view/inputmethod/EditorInfo;

.field public n:Z

.field public o:Z

.field public p:Z

.field public q:Z

.field public r:Z

.field public s:Z

.field t:Lycd;

.field public final u:Ljava/util/Map;

.field public final v:Ljava/util/Set;

.field public w:Loki;

.field private final x:Lfqw;

.field private y:Z

.field private final z:Lipn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/AutoPasteSuggestionHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfqx;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    const-wide/16 v0, 0x3e8

    .line 12
    .line 13
    sput-wide v0, Lfqx;->b:J

    .line 14
    .line 15
    const-wide/16 v0, 0x2

    .line 16
    .line 17
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lfqx;->c:Lj$/time/Duration;

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 3

    .line 1
    new-instance v0, Lftr;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lftr;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Lfqv;

    .line 10
    .line 11
    invoke-direct {v1, p0}, Lfqv;-><init>(Lfqx;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lfqx;->z:Lipn;

    .line 15
    .line 16
    new-instance v1, Liyy;

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    invoke-direct {v1, p0, v2}, Liyy;-><init>(Lfqx;I)V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lfqx;->A:Lrbe;

    .line 23
    .line 24
    new-instance v1, Ljava/util/EnumMap;

    .line 25
    .line 26
    const-class v2, Lqgi;

    .line 27
    .line 28
    invoke-direct {v1, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lfqx;->h:Ljava/util/Map;

    .line 32
    .line 33
    new-instance v1, Ljava/util/HashMap;

    .line 34
    .line 35
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Lfqx;->u:Ljava/util/Map;

    .line 39
    .line 40
    new-instance v1, Ljava/util/HashSet;

    .line 41
    .line 42
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 43
    .line 44
    .line 45
    iput-object v1, p0, Lfqx;->v:Ljava/util/Set;

    .line 46
    .line 47
    iput-object p1, p0, Lfqx;->d:Landroid/content/Context;

    .line 48
    .line 49
    iput-object p2, p0, Lfqx;->e:Lqhw;

    .line 50
    .line 51
    iput-object v0, p0, Lfqx;->f:Lftr;

    .line 52
    .line 53
    new-instance p1, Lfqw;

    .line 54
    .line 55
    invoke-direct {p1, p0}, Lfqw;-><init>(Lfqx;)V

    .line 56
    .line 57
    .line 58
    iput-object p1, p0, Lfqx;->x:Lfqw;

    .line 59
    .line 60
    return-void
.end method

.method private static final A(Lwyx;)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lfqz;

    .line 9
    .line 10
    iget-object p0, p0, Lfqz;->e:Lj$/time/Instant;

    .line 11
    .line 12
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    sget-object v2, Lfqx;->c:Lj$/time/Duration;

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {p0, v1}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    :cond_0
    return v0
.end method

.method public static a(Lqgi;)Lrbh;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqgi;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x2

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lrbh;->a:Lrbh;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Lrbh;->b:Lrbh;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Lrbh;->c:Lrbh;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method public static n(Lfqz;)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lfqz;->i()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method static o(Ljava/lang/String;Lpfx;Lpfx;)Z
    .locals 4

    .line 1
    invoke-static {p0, p1}, Lfqx;->q(Ljava/lang/String;Lpfx;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 9
    .line 10
    invoke-static {v0}, Lpgc;->d(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_1

    .line 15
    .line 16
    invoke-virtual {p1}, Lpfx;->d()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-lez v2, :cond_1

    .line 21
    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    invoke-virtual {p2}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {p1}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    :cond_0
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-virtual {v2, p0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-nez v3, :cond_3

    .line 51
    .line 52
    invoke-virtual {p0, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-nez p0, :cond_3

    .line 57
    .line 58
    :cond_1
    if-eqz p2, :cond_2

    .line 59
    .line 60
    iget-object p0, p2, Lpfx;->b:Lpgc;

    .line 61
    .line 62
    invoke-static {p0}, Lpgc;->d(Lpgc;)Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-eqz p0, :cond_2

    .line 67
    .line 68
    invoke-static {v0}, Lpgc;->c(Lpgc;)Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-eqz p0, :cond_2

    .line 73
    .line 74
    invoke-virtual {p2}, Lpfx;->l()Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    if-nez p0, :cond_2

    .line 79
    .line 80
    invoke-virtual {p1}, Lpfx;->l()Z

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    if-eqz p0, :cond_2

    .line 85
    .line 86
    invoke-virtual {p2}, Lpfx;->d()I

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    invoke-virtual {p1}, Lpfx;->d()I

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    if-eq p0, p1, :cond_3

    .line 95
    .line 96
    :cond_2
    const/4 v1, 0x0

    .line 97
    :cond_3
    return v1
.end method

.method static p(Ljava/lang/String;Lpfx;Lpfx;)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Lpfx;->h()Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p0, v1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object p0, p1, Lpfx;->b:Lpgc;

    .line 22
    .line 23
    invoke-static {p0}, Lpgc;->d(Lpgc;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_2

    .line 28
    .line 29
    invoke-virtual {p1}, Lpfx;->d()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-ltz p0, :cond_2

    .line 34
    .line 35
    if-eqz p2, :cond_1

    .line 36
    .line 37
    invoke-virtual {p2}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-virtual {p1}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {p0, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-eqz p0, :cond_2

    .line 50
    .line 51
    invoke-virtual {p2}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eqz p0, :cond_2

    .line 64
    .line 65
    :cond_1
    move v0, v2

    .line 66
    :cond_2
    return v0
.end method

.method static q(Ljava/lang/String;Lpfx;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lpfx;->h()Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method private final t()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfqx;->u:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_1

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Landroid/view/View;

    .line 22
    .line 23
    const v3, 0x7f0b01b1

    .line 24
    .line 25
    .line 26
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Landroid/widget/ImageView;

    .line 31
    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    invoke-virtual {v2}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-static {v3}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v3, v2}, Lduw;->k(Landroid/view/View;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lfqx;->v:Ljava/util/Set;

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method private final u(JZ)V
    .locals 2

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    sget-object p3, Lqiu;->j:Lqiu;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object p3, Lqiu;->i:Lqiu;

    .line 7
    .line 8
    :goto_0
    iget-object p0, p0, Lfqx;->e:Lqhw;

    .line 9
    .line 10
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    sub-long/2addr v0, p1

    .line 19
    invoke-interface {p0, p3, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private final v(Lpvy;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lfqx;->i:Lrbk;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iput-object p1, p0, Lfqx;->j:Lpvy;

    .line 6
    .line 7
    iput-boolean p2, p0, Lfqx;->r:Z

    .line 8
    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    new-instance p2, Ljava/util/EnumMap;

    .line 12
    .line 13
    const-class v0, Lqgi;

    .line 14
    .line 15
    invoke-direct {p2, v0}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lfqx;->h:Ljava/util/Map;

    .line 19
    .line 20
    invoke-interface {p2, p0}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lqgi;->c:Lqgi;

    .line 24
    .line 25
    invoke-interface {p2, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    invoke-static {p2, p1}, Lrbg;->c(Ljava/util/Map;Lpvy;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object p2, p0, Lfqx;->h:Ljava/util/Map;

    .line 33
    .line 34
    invoke-static {p2, p1}, Lrbg;->c(Ljava/util/Map;Lpvy;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lfqx;->c()V

    .line 38
    .line 39
    .line 40
    sget-object p1, Lnqi;->b:Lnqi;

    .line 41
    .line 42
    new-instance p2, Lfll;

    .line 43
    .line 44
    const/16 v0, 0x11

    .line 45
    .line 46
    invoke-direct {p2, p0, v0}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    const-wide/16 v0, 0x1388

    .line 50
    .line 51
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 52
    .line 53
    invoke-interface {p1, p2, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iput-object p1, p0, Lfqx;->t:Lycd;

    .line 58
    .line 59
    :cond_1
    :goto_0
    return-void
.end method

.method private static w(Landroid/content/Context;J)V
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f14090d

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0, p1, p2}, Lcgm;->s(IJ)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method private final x()Z
    .locals 13

    .line 1
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_a

    .line 5
    .line 6
    invoke-static {v0}, Lfqx;->A(Lwyx;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v2, 0x0

    .line 11
    const/4 v3, 0x1

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lfqx;->e:Lqhw;

    .line 15
    .line 16
    sget-object v4, Lfty;->n:Lfty;

    .line 17
    .line 18
    const/16 v5, 0x9

    .line 19
    .line 20
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    new-array v3, v3, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v5, v3, v1

    .line 27
    .line 28
    invoke-interface {v0, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iput-object v2, p0, Lfqx;->k:Lwyx;

    .line 32
    .line 33
    iput-boolean v1, p0, Lfqx;->n:Z

    .line 34
    .line 35
    return v1

    .line 36
    :cond_0
    iget-object v0, p0, Lfqx;->l:Lpho;

    .line 37
    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    move-object v0, v2

    .line 46
    :goto_0
    iget-object v4, p0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 47
    .line 48
    iget-object v5, p0, Lfqx;->k:Lwyx;

    .line 49
    .line 50
    if-eqz v5, :cond_a

    .line 51
    .line 52
    if-eqz v0, :cond_a

    .line 53
    .line 54
    if-eqz v4, :cond_a

    .line 55
    .line 56
    const-string v6, "disableAutoPaste"

    .line 57
    .line 58
    invoke-static {v2, v6, v4}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-nez v6, :cond_a

    .line 63
    .line 64
    sget-object v6, Lrjb;->a:Lqpc;

    .line 65
    .line 66
    invoke-static {v6}, Lqpg;->f(Lqpc;)Z

    .line 67
    .line 68
    .line 69
    move-result v6

    .line 70
    if-eqz v6, :cond_a

    .line 71
    .line 72
    invoke-direct {p0}, Lfqx;->t()V

    .line 73
    .line 74
    .line 75
    sget-object v6, Lqgi;->a:Lqgi;

    .line 76
    .line 77
    invoke-virtual {p0, v0, v5, v4, v6}, Lfqx;->b(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lqgi;)Lrbk;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    if-eqz v7, :cond_a

    .line 82
    .line 83
    iput-object v7, p0, Lfqx;->i:Lrbk;

    .line 84
    .line 85
    iget-object v8, p0, Lfqx;->h:Ljava/util/Map;

    .line 86
    .line 87
    invoke-interface {v8, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    array-length v9, v7

    .line 95
    move v10, v1

    .line 96
    :goto_1
    if-ge v10, v9, :cond_4

    .line 97
    .line 98
    aget-object v11, v7, v10

    .line 99
    .line 100
    if-eq v11, v6, :cond_3

    .line 101
    .line 102
    sget-object v12, Lqgi;->b:Lqgi;

    .line 103
    .line 104
    if-eq v11, v12, :cond_3

    .line 105
    .line 106
    iget-boolean v12, p0, Lfqx;->s:Z

    .line 107
    .line 108
    if-eqz v12, :cond_2

    .line 109
    .line 110
    sget-object v12, Lqgi;->c:Lqgi;

    .line 111
    .line 112
    if-eq v11, v12, :cond_3

    .line 113
    .line 114
    :cond_2
    invoke-virtual {p0, v0, v5, v4, v11}, Lfqx;->b(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lqgi;)Lrbk;

    .line 115
    .line 116
    .line 117
    move-result-object v12

    .line 118
    if-eqz v12, :cond_3

    .line 119
    .line 120
    invoke-interface {v8, v11, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    :cond_3
    add-int/lit8 v10, v10, 0x1

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_4
    iput-boolean v1, p0, Lfqx;->p:Z

    .line 127
    .line 128
    invoke-virtual {v5, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lfqz;

    .line 133
    .line 134
    invoke-virtual {v0}, Lfqz;->i()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    if-nez v0, :cond_5

    .line 143
    .line 144
    iget-boolean v4, p0, Lfqx;->q:Z

    .line 145
    .line 146
    if-nez v4, :cond_5

    .line 147
    .line 148
    iput-object v2, p0, Lfqx;->j:Lpvy;

    .line 149
    .line 150
    iput-boolean v1, p0, Lfqx;->r:Z

    .line 151
    .line 152
    goto :goto_2

    .line 153
    :cond_5
    iput-boolean v1, p0, Lfqx;->q:Z

    .line 154
    .line 155
    sget-object v2, Lpvy;->c:Lpvy;

    .line 156
    .line 157
    invoke-direct {p0, v2, v1}, Lfqx;->v(Lpvy;Z)V

    .line 158
    .line 159
    .line 160
    if-nez v0, :cond_9

    .line 161
    .line 162
    :goto_2
    iget-object v0, p0, Lfqx;->x:Lfqw;

    .line 163
    .line 164
    iget-object p0, p0, Lfqx;->j:Lpvy;

    .line 165
    .line 166
    if-eqz p0, :cond_6

    .line 167
    .line 168
    move p0, v3

    .line 169
    goto :goto_3

    .line 170
    :cond_6
    move p0, v1

    .line 171
    :goto_3
    invoke-virtual {v5}, Lwyx;->size()I

    .line 172
    .line 173
    .line 174
    iput-object v5, v0, Lfqw;->a:Lwyx;

    .line 175
    .line 176
    iput-boolean p0, v0, Lfqw;->b:Z

    .line 177
    .line 178
    invoke-virtual {v5, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    check-cast p0, Lfqz;

    .line 183
    .line 184
    invoke-virtual {p0}, Lfqz;->i()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    iget-object v2, v0, Lfqw;->f:Lfqx;

    .line 189
    .line 190
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 191
    .line 192
    .line 193
    move-result-object v4

    .line 194
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 195
    .line 196
    .line 197
    move-result-wide v6

    .line 198
    iget-wide v8, v0, Lfqw;->e:J

    .line 199
    .line 200
    sub-long/2addr v6, v8

    .line 201
    sget-wide v8, Lfqx;->b:J

    .line 202
    .line 203
    cmp-long v4, v6, v8

    .line 204
    .line 205
    if-gez v4, :cond_7

    .line 206
    .line 207
    iget-object v4, v0, Lfqw;->c:Lpfx;

    .line 208
    .line 209
    if-eqz v4, :cond_7

    .line 210
    .line 211
    iget-object p0, v0, Lfqw;->d:Lpfx;

    .line 212
    .line 213
    invoke-virtual {v0, v4, p0}, Lfqw;->e(Lpfx;Lpfx;)V

    .line 214
    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_7
    iget-object v4, v0, Lfqw;->c:Lpfx;

    .line 218
    .line 219
    if-eqz v4, :cond_8

    .line 220
    .line 221
    invoke-static {p0, v4}, Lfqx;->q(Ljava/lang/String;Lpfx;)Z

    .line 222
    .line 223
    .line 224
    move-result p0

    .line 225
    if-nez p0, :cond_9

    .line 226
    .line 227
    :cond_8
    invoke-virtual {v5, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    check-cast p0, Lfqz;

    .line 232
    .line 233
    invoke-virtual {p0}, Lfqz;->i()Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    iget-object v1, v0, Lfqw;->c:Lpfx;

    .line 238
    .line 239
    iget-object v0, v0, Lfqw;->d:Lpfx;

    .line 240
    .line 241
    invoke-static {p0, v1, v0}, Lfqx;->p(Ljava/lang/String;Lpfx;Lpfx;)Z

    .line 242
    .line 243
    .line 244
    move-result p0

    .line 245
    invoke-virtual {v2, p0}, Lfqx;->i(Z)V

    .line 246
    .line 247
    .line 248
    :cond_9
    :goto_4
    move v1, v3

    .line 249
    :cond_a
    return v1
.end method

.method private static y(Lfqz;Z)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    sget-object p1, Lftu;->e:Lomh;

    .line 5
    .line 6
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lfqz;->d()I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-nez p0, :cond_0

    .line 23
    .line 24
    sget-boolean p0, Lrjb;->d:Z

    .line 25
    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    :cond_0
    return v0
.end method

.method private final z(Landroid/content/Context;Lfqz;ZIZLqgi;Z)Landroid/view/View;
    .locals 6

    .line 1
    invoke-virtual {p2}, Lfqz;->i()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-nez v1, :cond_7

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/16 v3, 0x1f4

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    if-le v1, v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :cond_0
    add-int/lit8 p4, p4, -0x1

    .line 26
    .line 27
    if-eqz p4, :cond_1

    .line 28
    .line 29
    const p4, 0x7f0e0066

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const p4, 0x7f0e0134

    .line 34
    .line 35
    .line 36
    :goto_0
    new-instance v1, Landroid/widget/FrameLayout;

    .line 37
    .line 38
    invoke-direct {v1, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {v3, p4, v1, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 46
    .line 47
    .line 48
    move-result-object p4

    .line 49
    if-eqz p5, :cond_2

    .line 50
    .line 51
    const p5, 0x7f0b0159

    .line 52
    .line 53
    .line 54
    invoke-virtual {p4, p5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object p5

    .line 58
    if-eqz p5, :cond_2

    .line 59
    .line 60
    const/16 v1, 0x8

    .line 61
    .line 62
    invoke-virtual {p5, v1}, Landroid/view/View;->setVisibility(I)V

    .line 63
    .line 64
    .line 65
    :cond_2
    const p5, 0x7f0b01b3

    .line 66
    .line 67
    .line 68
    invoke-virtual {p4, p5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 69
    .line 70
    .line 71
    move-result-object p5

    .line 72
    check-cast p5, Landroid/widget/TextView;

    .line 73
    .line 74
    const v1, 0x7f0b01b0

    .line 75
    .line 76
    .line 77
    invoke-virtual {p4, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    check-cast v1, Landroid/widget/ImageView;

    .line 82
    .line 83
    if-eqz p3, :cond_3

    .line 84
    .line 85
    invoke-static {v0}, Lftd;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p3

    .line 89
    invoke-virtual {p5, p3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    const p3, 0x7f140b25

    .line 93
    .line 94
    .line 95
    invoke-virtual {p1, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p3

    .line 99
    invoke-virtual {p5, p3}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {p5, v2}, Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 103
    .line 104
    .line 105
    if-eqz v1, :cond_6

    .line 106
    .line 107
    const p3, 0x7f080573

    .line 108
    .line 109
    .line 110
    invoke-virtual {p1, p3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-virtual {v1, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 115
    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_3
    const/16 p3, 0xa

    .line 119
    .line 120
    const/16 v2, 0x20

    .line 121
    .line 122
    invoke-virtual {v0, p3, v2}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p3

    .line 126
    invoke-virtual {p5, p3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 127
    .line 128
    .line 129
    if-eqz p7, :cond_4

    .line 130
    .line 131
    const/4 v0, 0x1

    .line 132
    new-array v0, v0, [Ljava/lang/Object;

    .line 133
    .line 134
    aput-object p3, v0, v4

    .line 135
    .line 136
    const p3, 0x7f140898

    .line 137
    .line 138
    .line 139
    invoke-virtual {p1, p3, v0}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object p3

    .line 143
    invoke-virtual {p5, p3}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 144
    .line 145
    .line 146
    :cond_4
    if-eqz v1, :cond_6

    .line 147
    .line 148
    if-eqz p7, :cond_5

    .line 149
    .line 150
    const p3, 0x7f080465

    .line 151
    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_5
    invoke-virtual {p2}, Lfqz;->a()I

    .line 155
    .line 156
    .line 157
    move-result p3

    .line 158
    :goto_1
    if-eqz p3, :cond_6

    .line 159
    .line 160
    invoke-virtual {p1, p3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    invoke-virtual {v1, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 165
    .line 166
    .line 167
    :cond_6
    :goto_2
    new-instance v0, Lnla;

    .line 168
    .line 169
    const/4 v5, 0x1

    .line 170
    move-object v1, p0

    .line 171
    move-object v2, p2

    .line 172
    move-object v3, p6

    .line 173
    move v4, p7

    .line 174
    invoke-direct/range {v0 .. v5}, Lnla;-><init>(Lfqx;Lfqz;Lqgi;ZI)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {p4, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 178
    .line 179
    .line 180
    move-object v2, p4

    .line 181
    :cond_7
    return-object v2
.end method


# virtual methods
.method final b(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lqgi;)Lrbk;
    .locals 28

    .line 1
    move-object/from16 v9, p1

    .line 2
    .line 3
    move-object/from16 v10, p2

    .line 4
    .line 5
    move-object/from16 v0, p3

    .line 6
    .line 7
    move-object/from16 v7, p4

    .line 8
    .line 9
    sget-object v1, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 10
    .line 11
    iget v1, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 12
    .line 13
    and-int/lit16 v2, v1, 0xff0

    .line 14
    .line 15
    invoke-static {v1}, Lodi;->B(I)Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    const/4 v11, 0x0

    .line 20
    if-eqz v3, :cond_0

    .line 21
    .line 22
    const/16 v3, 0x80

    .line 23
    .line 24
    if-eq v2, v3, :cond_1

    .line 25
    .line 26
    const/16 v3, 0xe0

    .line 27
    .line 28
    if-eq v2, v3, :cond_1

    .line 29
    .line 30
    :cond_0
    invoke-static {v1}, Lodi;->O(I)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_2

    .line 35
    .line 36
    :cond_1
    const/4 v13, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    move v13, v11

    .line 39
    :goto_0
    sget-object v1, Lqgi;->d:Lqgi;

    .line 40
    .line 41
    if-ne v7, v1, :cond_3

    .line 42
    .line 43
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 44
    .line 45
    const v2, 0x7f151172

    .line 46
    .line 47
    .line 48
    invoke-direct {v1, v9, v2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 49
    .line 50
    .line 51
    move-object v2, v1

    .line 52
    goto :goto_1

    .line 53
    :cond_3
    move-object v2, v9

    .line 54
    :goto_1
    if-eqz v13, :cond_4

    .line 55
    .line 56
    invoke-virtual {v10, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Lfqz;

    .line 61
    .line 62
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    goto :goto_2

    .line 67
    :cond_4
    move-object v1, v10

    .line 68
    :goto_2
    new-instance v14, Lwys;

    .line 69
    .line 70
    const/4 v15, 0x4

    .line 71
    invoke-direct {v14, v15}, Lwym;-><init>(I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v1, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    check-cast v3, Lfqz;

    .line 79
    .line 80
    invoke-virtual {v3}, Lfqz;->j()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    invoke-static {v3}, Lfqx;->n(Lfqz;)Z

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    const/16 v16, 0x2

    .line 89
    .line 90
    const/16 v17, 0x0

    .line 91
    .line 92
    if-eqz v5, :cond_11

    .line 93
    .line 94
    invoke-static {v0}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    if-eqz v4, :cond_5

    .line 99
    .line 100
    new-instance v4, Lfrn;

    .line 101
    .line 102
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 103
    .line 104
    .line 105
    goto/16 :goto_3

    .line 106
    .line 107
    :cond_5
    invoke-static {v0}, Lodi;->S(Landroid/view/inputmethod/EditorInfo;)Z

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    if-eqz v4, :cond_6

    .line 112
    .line 113
    new-instance v4, Lfro;

    .line 114
    .line 115
    const/4 v5, 0x3

    .line 116
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    new-instance v6, Lxev;

    .line 121
    .line 122
    invoke-direct {v6, v5}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    invoke-direct {v4, v6}, Lfro;-><init>(Lxaf;)V

    .line 126
    .line 127
    .line 128
    goto :goto_3

    .line 129
    :cond_6
    invoke-static {v0}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 130
    .line 131
    .line 132
    move-result v4

    .line 133
    if-eqz v4, :cond_7

    .line 134
    .line 135
    new-instance v4, Lfro;

    .line 136
    .line 137
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 138
    .line 139
    .line 140
    move-result-object v5

    .line 141
    new-instance v6, Lxev;

    .line 142
    .line 143
    invoke-direct {v6, v5}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    invoke-direct {v4, v6}, Lfro;-><init>(Lxaf;)V

    .line 147
    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_7
    invoke-static {v0}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    if-eqz v4, :cond_a

    .line 155
    .line 156
    invoke-static {v0}, Lodi;->c(Landroid/view/inputmethod/EditorInfo;)I

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    const/16 v5, 0x10

    .line 161
    .line 162
    const/4 v6, 0x6

    .line 163
    if-eq v4, v5, :cond_9

    .line 164
    .line 165
    const/16 v5, 0x20

    .line 166
    .line 167
    const/4 v8, 0x7

    .line 168
    if-eq v4, v5, :cond_8

    .line 169
    .line 170
    new-instance v4, Lfro;

    .line 171
    .line 172
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    invoke-static {v5, v6}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 181
    .line 182
    .line 183
    move-result-object v5

    .line 184
    invoke-direct {v4, v5}, Lfro;-><init>(Lxaf;)V

    .line 185
    .line 186
    .line 187
    goto :goto_3

    .line 188
    :cond_8
    new-instance v4, Lfro;

    .line 189
    .line 190
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    new-instance v6, Lxev;

    .line 195
    .line 196
    invoke-direct {v6, v5}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    invoke-direct {v4, v6}, Lfro;-><init>(Lxaf;)V

    .line 200
    .line 201
    .line 202
    goto :goto_3

    .line 203
    :cond_9
    new-instance v4, Lfro;

    .line 204
    .line 205
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 206
    .line 207
    .line 208
    move-result-object v5

    .line 209
    new-instance v6, Lxev;

    .line 210
    .line 211
    invoke-direct {v6, v5}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    invoke-direct {v4, v6}, Lfro;-><init>(Lxaf;)V

    .line 215
    .line 216
    .line 217
    goto :goto_3

    .line 218
    :cond_a
    new-instance v4, Lfrm;

    .line 219
    .line 220
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 221
    .line 222
    .line 223
    :goto_3
    invoke-interface {v4, v0, v1}, Lftf;->a(Landroid/view/inputmethod/EditorInfo;Ljava/util/List;)Ljava/util/List;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    move-object v1, v0

    .line 228
    check-cast v1, Lxed;

    .line 229
    .line 230
    iget v1, v1, Lxed;->d:I

    .line 231
    .line 232
    const/4 v4, 0x5

    .line 233
    invoke-static {v1, v4}, Ljava/lang/Math;->min(II)I

    .line 234
    .line 235
    .line 236
    move-result v1

    .line 237
    move v4, v11

    .line 238
    :goto_4
    if-ge v4, v1, :cond_10

    .line 239
    .line 240
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v5

    .line 244
    check-cast v5, Lfqz;

    .line 245
    .line 246
    if-nez v13, :cond_b

    .line 247
    .line 248
    invoke-virtual {v5}, Lfqz;->m()Z

    .line 249
    .line 250
    .line 251
    move-result v6

    .line 252
    if-nez v6, :cond_b

    .line 253
    .line 254
    move v6, v4

    .line 255
    move v4, v11

    .line 256
    goto :goto_5

    .line 257
    :cond_b
    move v6, v4

    .line 258
    const/4 v4, 0x1

    .line 259
    :goto_5
    sget-object v8, Lqgi;->c:Lqgi;

    .line 260
    .line 261
    if-ne v7, v8, :cond_d

    .line 262
    .line 263
    move/from16 v18, v6

    .line 264
    .line 265
    if-nez v6, :cond_c

    .line 266
    .line 267
    const/4 v6, 0x1

    .line 268
    goto :goto_6

    .line 269
    :cond_c
    move v6, v11

    .line 270
    :goto_6
    move-object/from16 v19, v3

    .line 271
    .line 272
    move-object v3, v5

    .line 273
    const/4 v5, 0x1

    .line 274
    move-object/from16 v20, v8

    .line 275
    .line 276
    const/4 v8, 0x0

    .line 277
    move-object/from16 v12, v19

    .line 278
    .line 279
    move-object/from16 v15, v20

    .line 280
    .line 281
    move/from16 v19, v18

    .line 282
    .line 283
    move/from16 v18, v1

    .line 284
    .line 285
    move-object/from16 v1, p0

    .line 286
    .line 287
    invoke-direct/range {v1 .. v8}, Lfqx;->z(Landroid/content/Context;Lfqz;ZIZLqgi;Z)Landroid/view/View;

    .line 288
    .line 289
    .line 290
    move-result-object v5

    .line 291
    move-object/from16 v7, p4

    .line 292
    .line 293
    goto :goto_7

    .line 294
    :cond_d
    move/from16 v18, v1

    .line 295
    .line 296
    move-object v12, v3

    .line 297
    move-object v3, v5

    .line 298
    move/from16 v19, v6

    .line 299
    .line 300
    move-object v15, v8

    .line 301
    const/4 v6, 0x0

    .line 302
    const/4 v8, 0x0

    .line 303
    const/4 v5, 0x2

    .line 304
    move-object/from16 v1, p0

    .line 305
    .line 306
    move-object/from16 v7, p4

    .line 307
    .line 308
    invoke-direct/range {v1 .. v8}, Lfqx;->z(Landroid/content/Context;Lfqz;ZIZLqgi;Z)Landroid/view/View;

    .line 309
    .line 310
    .line 311
    move-result-object v5

    .line 312
    :goto_7
    if-eqz v5, :cond_f

    .line 313
    .line 314
    invoke-virtual {v14, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    iget-object v6, v1, Lfqx;->u:Ljava/util/Map;

    .line 318
    .line 319
    invoke-interface {v6, v5, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    sget-object v5, Lftu;->f:Lomh;

    .line 323
    .line 324
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v5

    .line 328
    check-cast v5, Ljava/lang/Boolean;

    .line 329
    .line 330
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 331
    .line 332
    .line 333
    move-result v5

    .line 334
    if-eqz v5, :cond_f

    .line 335
    .line 336
    if-nez v4, :cond_f

    .line 337
    .line 338
    invoke-virtual {v3, v12}, Lfqz;->equals(Ljava/lang/Object;)Z

    .line 339
    .line 340
    .line 341
    move-result v4

    .line 342
    invoke-static {v3, v4}, Lfqx;->y(Lfqz;Z)Z

    .line 343
    .line 344
    .line 345
    move-result v4

    .line 346
    if-eqz v4, :cond_f

    .line 347
    .line 348
    if-ne v7, v15, :cond_e

    .line 349
    .line 350
    const/4 v5, 0x1

    .line 351
    goto :goto_8

    .line 352
    :cond_e
    move/from16 v5, v16

    .line 353
    .line 354
    :goto_8
    const/4 v6, 0x0

    .line 355
    const/4 v8, 0x1

    .line 356
    const/4 v4, 0x0

    .line 357
    invoke-direct/range {v1 .. v8}, Lfqx;->z(Landroid/content/Context;Lfqz;ZIZLqgi;Z)Landroid/view/View;

    .line 358
    .line 359
    .line 360
    move-result-object v4

    .line 361
    if-eqz v4, :cond_f

    .line 362
    .line 363
    invoke-virtual {v14, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 364
    .line 365
    .line 366
    iget-object v5, v1, Lfqx;->u:Ljava/util/Map;

    .line 367
    .line 368
    invoke-interface {v5, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    iget-object v3, v1, Lfqx;->v:Ljava/util/Set;

    .line 372
    .line 373
    invoke-interface {v3, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 374
    .line 375
    .line 376
    :cond_f
    add-int/lit8 v4, v19, 0x1

    .line 377
    .line 378
    move-object v3, v12

    .line 379
    move/from16 v1, v18

    .line 380
    .line 381
    goto/16 :goto_4

    .line 382
    .line 383
    :cond_10
    move-object/from16 v1, p0

    .line 384
    .line 385
    goto/16 :goto_d

    .line 386
    .line 387
    :cond_11
    move-object/from16 v1, p0

    .line 388
    .line 389
    move-object v12, v3

    .line 390
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 391
    .line 392
    .line 393
    move-result v3

    .line 394
    if-nez v3, :cond_18

    .line 395
    .line 396
    iget-object v3, v12, Lfqz;->g:Lfrb;

    .line 397
    .line 398
    iget-object v3, v3, Lfrb;->i:Ljava/lang/String;

    .line 399
    .line 400
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 401
    .line 402
    .line 403
    move-result v4

    .line 404
    if-eqz v4, :cond_12

    .line 405
    .line 406
    invoke-virtual {v12}, Lfqz;->j()Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v4

    .line 410
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 411
    .line 412
    .line 413
    move-result v4

    .line 414
    if-nez v4, :cond_12

    .line 415
    .line 416
    invoke-virtual {v12}, Lfqz;->j()Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v3

    .line 420
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 421
    .line 422
    .line 423
    move-result-object v3

    .line 424
    invoke-static {v3}, Lsld;->d(Landroid/net/Uri;)Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object v3

    .line 428
    :cond_12
    invoke-static {v0, v3}, Lodi;->r(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z

    .line 429
    .line 430
    .line 431
    move-result v0

    .line 432
    if-eqz v0, :cond_18

    .line 433
    .line 434
    sget-object v0, Lqgi;->c:Lqgi;

    .line 435
    .line 436
    if-ne v7, v0, :cond_13

    .line 437
    .line 438
    const/16 v16, 0x1

    .line 439
    .line 440
    :cond_13
    invoke-virtual {v12}, Lfqz;->j()Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 445
    .line 446
    .line 447
    move-result v3

    .line 448
    if-nez v3, :cond_14

    .line 449
    .line 450
    invoke-static {v2, v0}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 451
    .line 452
    .line 453
    move-result v3

    .line 454
    if-nez v3, :cond_15

    .line 455
    .line 456
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 457
    .line 458
    const/16 v5, 0x1d

    .line 459
    .line 460
    if-ne v4, v5, :cond_15

    .line 461
    .line 462
    :try_start_0
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 463
    .line 464
    .line 465
    move-result-object v4

    .line 466
    invoke-static {v2, v4}, Lvht;->a(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/InputStream;

    .line 467
    .line 468
    .line 469
    move-result-object v4

    .line 470
    if-eqz v4, :cond_15

    .line 471
    .line 472
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 473
    .line 474
    .line 475
    goto :goto_a

    .line 476
    :catch_0
    move-exception v0

    .line 477
    goto :goto_9

    .line 478
    :catch_1
    move-exception v0

    .line 479
    goto :goto_9

    .line 480
    :catch_2
    move-exception v0

    .line 481
    :goto_9
    move-object/from16 v27, v0

    .line 482
    .line 483
    sget-object v0, Lfqx;->a:Lxhg;

    .line 484
    .line 485
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 486
    .line 487
    .line 488
    move-result-object v21

    .line 489
    const/16 v25, 0x483

    .line 490
    .line 491
    const-string v26, "AutoPasteSuggestionHelper.java"

    .line 492
    .line 493
    const-string v22, "Error getting bitmap from uri"

    .line 494
    .line 495
    const-string v23, "com/google/android/apps/inputmethod/libs/clipboard/AutoPasteSuggestionHelper"

    .line 496
    .line 497
    const-string v24, "createImageItemChip"

    .line 498
    .line 499
    invoke-static/range {v21 .. v27}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 500
    .line 501
    .line 502
    :cond_14
    move-object/from16 v4, v17

    .line 503
    .line 504
    goto :goto_c

    .line 505
    :cond_15
    :goto_a
    add-int/lit8 v16, v16, -0x1

    .line 506
    .line 507
    if-eqz v16, :cond_16

    .line 508
    .line 509
    const v4, 0x7f0e0065

    .line 510
    .line 511
    .line 512
    goto :goto_b

    .line 513
    :cond_16
    const v4, 0x7f0e0133

    .line 514
    .line 515
    .line 516
    :goto_b
    new-instance v5, Landroid/widget/FrameLayout;

    .line 517
    .line 518
    invoke-direct {v5, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 519
    .line 520
    .line 521
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 522
    .line 523
    .line 524
    move-result-object v6

    .line 525
    invoke-virtual {v6, v4, v5, v11}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 526
    .line 527
    .line 528
    move-result-object v4

    .line 529
    const v5, 0x7f0b01b1

    .line 530
    .line 531
    .line 532
    invoke-virtual {v4, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 533
    .line 534
    .line 535
    move-result-object v5

    .line 536
    check-cast v5, Landroid/widget/ImageView;

    .line 537
    .line 538
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 539
    .line 540
    .line 541
    move-result-object v6

    .line 542
    invoke-virtual {v6, v0}, Lduw;->i(Ljava/lang/String;)Ldut;

    .line 543
    .line 544
    .line 545
    move-result-object v0

    .line 546
    invoke-virtual {v0, v5}, Ldut;->r(Landroid/widget/ImageView;)V

    .line 547
    .line 548
    .line 549
    if-nez v3, :cond_17

    .line 550
    .line 551
    const v0, 0x7f0b01b3

    .line 552
    .line 553
    .line 554
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    check-cast v0, Landroid/widget/TextView;

    .line 559
    .line 560
    const v3, 0x7f140195

    .line 561
    .line 562
    .line 563
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setText(I)V

    .line 564
    .line 565
    .line 566
    const v0, 0x7f140b0e

    .line 567
    .line 568
    .line 569
    invoke-virtual {v2, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    invoke-virtual {v5, v0}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 574
    .line 575
    .line 576
    :cond_17
    new-instance v0, Lfqt;

    .line 577
    .line 578
    invoke-direct {v0, v1, v12, v7, v11}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 579
    .line 580
    .line 581
    invoke-virtual {v4, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 582
    .line 583
    .line 584
    :goto_c
    if-eqz v4, :cond_18

    .line 585
    .line 586
    invoke-virtual {v14, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 587
    .line 588
    .line 589
    iget-object v0, v1, Lfqx;->u:Ljava/util/Map;

    .line 590
    .line 591
    invoke-interface {v0, v4, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 592
    .line 593
    .line 594
    :cond_18
    :goto_d
    invoke-virtual {v14}, Lwys;->g()Lwyx;

    .line 595
    .line 596
    .line 597
    move-result-object v4

    .line 598
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 599
    .line 600
    .line 601
    move-result v0

    .line 602
    if-eqz v0, :cond_19

    .line 603
    .line 604
    sget-object v0, Lfqx;->a:Lxhg;

    .line 605
    .line 606
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 607
    .line 608
    .line 609
    move-result-object v0

    .line 610
    check-cast v0, Lxhd;

    .line 611
    .line 612
    const/16 v1, 0x24a

    .line 613
    .line 614
    const-string v2, "AutoPasteSuggestionHelper.java"

    .line 615
    .line 616
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/AutoPasteSuggestionHelper"

    .line 617
    .line 618
    const-string v4, "createProactiveSuggestions"

    .line 619
    .line 620
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    check-cast v0, Lxhd;

    .line 625
    .line 626
    const-string v1, "Failed to create item chips."

    .line 627
    .line 628
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 629
    .line 630
    .line 631
    goto :goto_f

    .line 632
    :cond_19
    iget-boolean v0, v1, Lfqx;->n:Z

    .line 633
    .line 634
    if-nez v0, :cond_1a

    .line 635
    .line 636
    move-object v0, v4

    .line 637
    check-cast v0, Lxed;

    .line 638
    .line 639
    iget v0, v0, Lxed;->d:I

    .line 640
    .line 641
    :goto_e
    if-ge v11, v0, :cond_1a

    .line 642
    .line 643
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 644
    .line 645
    .line 646
    move-result-object v2

    .line 647
    check-cast v2, Landroid/view/View;

    .line 648
    .line 649
    const/4 v3, 0x4

    .line 650
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 651
    .line 652
    .line 653
    add-int/lit8 v11, v11, 0x1

    .line 654
    .line 655
    goto :goto_e

    .line 656
    :cond_1a
    invoke-virtual {v1, v4, v9, v7}, Lfqx;->m(Lwyx;Landroid/content/Context;Lqgi;)V

    .line 657
    .line 658
    .line 659
    sget-object v0, Lrbk;->a:Ljava/util/Set;

    .line 660
    .line 661
    new-instance v8, Lrbj;

    .line 662
    .line 663
    invoke-direct {v8}, Lrbj;-><init>()V

    .line 664
    .line 665
    .line 666
    sget-object v0, Lrbl;->c:Lrbl;

    .line 667
    .line 668
    invoke-virtual {v8, v0}, Lrbj;->b(Lrbl;)V

    .line 669
    .line 670
    .line 671
    const-string v0, "clipboard"

    .line 672
    .line 673
    invoke-virtual {v8, v0}, Lrbj;->d(Ljava/lang/String;)V

    .line 674
    .line 675
    .line 676
    invoke-virtual {v8}, Lrbj;->c()V

    .line 677
    .line 678
    .line 679
    invoke-virtual {v8, v4}, Lrbj;->e(Ljava/util/List;)V

    .line 680
    .line 681
    .line 682
    new-instance v0, Lfqs;

    .line 683
    .line 684
    const/4 v6, 0x1

    .line 685
    move-object v3, v7

    .line 686
    move-object v5, v9

    .line 687
    move-object v2, v10

    .line 688
    invoke-direct/range {v0 .. v6}, Lfqs;-><init>(Lfqx;Lwyx;Lqgi;Lwyx;Landroid/content/Context;I)V

    .line 689
    .line 690
    .line 691
    iput-object v0, v8, Lrbj;->b:Lacxh;

    .line 692
    .line 693
    new-instance v0, Lss;

    .line 694
    .line 695
    const/4 v5, 0x3

    .line 696
    move-object/from16 v1, p0

    .line 697
    .line 698
    move-object/from16 v2, p2

    .line 699
    .line 700
    move-object/from16 v3, p4

    .line 701
    .line 702
    invoke-direct/range {v0 .. v5}, Lss;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 703
    .line 704
    .line 705
    iput-object v0, v8, Lrbj;->d:Lacxh;

    .line 706
    .line 707
    new-instance v0, Lqm;

    .line 708
    .line 709
    const/16 v3, 0xa

    .line 710
    .line 711
    invoke-direct {v0, v1, v2, v3}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 712
    .line 713
    .line 714
    iput-object v0, v8, Lrbj;->f:Lacxh;

    .line 715
    .line 716
    new-instance v0, Lfqs;

    .line 717
    .line 718
    const/4 v6, 0x0

    .line 719
    move-object/from16 v5, p4

    .line 720
    .line 721
    move-object v3, v4

    .line 722
    move-object/from16 v4, p1

    .line 723
    .line 724
    invoke-direct/range {v0 .. v6}, Lfqs;-><init>(Lfqx;Lwyx;Lwyx;Landroid/content/Context;Lqgi;I)V

    .line 725
    .line 726
    .line 727
    iput-object v0, v8, Lrbj;->e:Lacxh;

    .line 728
    .line 729
    invoke-virtual {v8}, Lrbj;->a()Lrbk;

    .line 730
    .line 731
    .line 732
    move-result-object v17

    .line 733
    :goto_f
    return-object v17
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfqx;->t:Lycd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycd;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lfqx;->t:Lycd;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final d(I)V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lfqx;->g:Z

    .line 3
    .line 4
    iget-object v1, p0, Lfqx;->k:Lwyx;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lfqx;->e:Lqhw;

    .line 10
    .line 11
    sget-object v3, Lfty;->n:Lfty;

    .line 12
    .line 13
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    new-array v4, v0, [Ljava/lang/Object;

    .line 18
    .line 19
    aput-object p1, v4, v2

    .line 20
    .line 21
    invoke-interface {v1, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    const/4 p1, 0x0

    .line 25
    iput-object p1, p0, Lfqx;->k:Lwyx;

    .line 26
    .line 27
    iput-boolean v2, p0, Lfqx;->n:Z

    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lfqx;->e(Z)V

    .line 30
    .line 31
    .line 32
    iput-boolean v2, p0, Lfqx;->g:Z

    .line 33
    .line 34
    return-void
.end method

.method public final e(Z)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lfqx;->g:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lfqx;->q:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lfqx;->j:Lpvy;

    .line 9
    .line 10
    iput-boolean v0, p0, Lfqx;->r:Z

    .line 11
    .line 12
    iget-object v2, p0, Lfqx;->f:Lftr;

    .line 13
    .line 14
    invoke-virtual {v2}, Lftr;->a()V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Lfqx;->i:Lrbk;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget-object v2, v2, Lrbk;->d:Lrbl;

    .line 22
    .line 23
    invoke-static {v2, p1}, Lrbf;->c(Lrbl;Z)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p0, Lfqx;->h:Ljava/util/Map;

    .line 27
    .line 28
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Lfqx;->t()V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lfqx;->i:Lrbk;

    .line 35
    .line 36
    :cond_0
    iget-object p1, p0, Lfqx;->x:Lfqw;

    .line 37
    .line 38
    invoke-virtual {p1}, Lfqw;->c()V

    .line 39
    .line 40
    .line 41
    iput-boolean v0, p0, Lfqx;->p:Z

    .line 42
    .line 43
    iput-boolean v0, p0, Lfqx;->g:Z

    .line 44
    .line 45
    return-void
.end method

.method public final f(Landroid/view/View;Lfqz;Lrbh;)V
    .locals 7

    .line 1
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iget-object v4, p2, Lfqz;->e:Lj$/time/Instant;

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {p2}, Lfqz;->j()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-nez p1, :cond_2

    .line 19
    .line 20
    invoke-static {v1, v3}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    const/4 p2, 0x1

    .line 25
    if-nez p1, :cond_0

    .line 26
    .line 27
    const/16 p1, 0xb

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lfqx;->d(I)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lfqx;->e:Lqhw;

    .line 33
    .line 34
    sget-object v0, Lqiu;->l:Lqiu;

    .line 35
    .line 36
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 37
    .line 38
    .line 39
    move-result-wide v5

    .line 40
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-static {v1, v2}, Lfsr;->f(Landroid/content/Context;Landroid/net/Uri;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    if-eqz v2, :cond_1

    .line 49
    .line 50
    invoke-static {p1, v2, v0, v5, v6}, Lftd;->f(Lqhw;Ljava/lang/String;Lqiu;J)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {p0, p2}, Lfqx;->d(I)V

    .line 55
    .line 56
    .line 57
    :cond_1
    :goto_0
    new-instance v0, Lfqu;

    .line 58
    .line 59
    const/4 p1, 0x0

    .line 60
    invoke-direct {v0, p0, v1, p1}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    iget-object v2, p0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 64
    .line 65
    iget-object v5, p0, Lfqx;->e:Lqhw;

    .line 66
    .line 67
    invoke-static/range {v0 .. v5}, Lftd;->i(Ljava/util/function/Function;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lj$/time/Instant;Lqhw;)Z

    .line 68
    .line 69
    .line 70
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 71
    .line 72
    .line 73
    move-result-wide v2

    .line 74
    invoke-static {v1, v2, v3}, Lfqx;->w(Landroid/content/Context;J)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 78
    .line 79
    .line 80
    move-result-wide v0

    .line 81
    invoke-direct {p0, v0, v1, p1}, Lfqx;->u(JZ)V

    .line 82
    .line 83
    .line 84
    sget-object p0, Lfty;->x:Lfty;

    .line 85
    .line 86
    new-array p2, p2, [Ljava/lang/Object;

    .line 87
    .line 88
    aput-object p3, p2, p1

    .line 89
    .line 90
    invoke-interface {v5, p0, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    :cond_2
    return-void
.end method

.method public final g(Landroid/view/View;Lfqz;Lrbh;Z)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    invoke-virtual {v1}, Lfqz;->i()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v5

    .line 9
    invoke-static/range {p1 .. p1}, Lftd;->g(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Lfqx;->k:Lwyx;

    .line 13
    .line 14
    const/4 v8, 0x1

    .line 15
    const/4 v9, 0x0

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-nez v2, :cond_0

    .line 23
    .line 24
    iget-object v2, v0, Lfqx;->k:Lwyx;

    .line 25
    .line 26
    invoke-virtual {v2, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Lfqz;

    .line 31
    .line 32
    invoke-virtual {v2, v1}, Lfqz;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz v2, :cond_0

    .line 37
    .line 38
    move v2, v8

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    move v2, v9

    .line 41
    :goto_0
    invoke-virtual {v0, v9}, Lfqx;->d(I)V

    .line 42
    .line 43
    .line 44
    iget-object v7, v0, Lfqx;->e:Lqhw;

    .line 45
    .line 46
    sget-object v3, Lfty;->p:Lfty;

    .line 47
    .line 48
    invoke-virtual {v1}, Lfqz;->d()I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    new-array v6, v8, [Ljava/lang/Object;

    .line 57
    .line 58
    aput-object v4, v6, v9

    .line 59
    .line 60
    invoke-interface {v7, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iget-object v3, v0, Lfqx;->w:Loki;

    .line 64
    .line 65
    if-eqz v3, :cond_2

    .line 66
    .line 67
    new-instance v4, Lqey;

    .line 68
    .line 69
    new-instance v10, Lsea;

    .line 70
    .line 71
    sget-object v11, Lxwj;->g:Lxwj;

    .line 72
    .line 73
    const/16 v17, 0x0

    .line 74
    .line 75
    const/16 v18, 0xfe

    .line 76
    .line 77
    const/4 v12, 0x0

    .line 78
    const/4 v13, 0x0

    .line 79
    const/4 v14, 0x0

    .line 80
    const/4 v15, 0x0

    .line 81
    const/16 v16, 0x0

    .line 82
    .line 83
    invoke-direct/range {v10 .. v18}, Lsea;-><init>(Lxwj;Ljava/lang/Integer;ILojj;Ljava/lang/Integer;Lsed;Ljava/lang/Integer;I)V

    .line 84
    .line 85
    .line 86
    const v6, 0x7fffffff

    .line 87
    .line 88
    .line 89
    const/16 v11, -0x27d3

    .line 90
    .line 91
    invoke-direct {v4, v11, v12, v10, v6}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    invoke-static {v4}, Lojj;->d(Lqey;)Lojj;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-virtual {v3, v4}, Loki;->O(Lojj;)V

    .line 99
    .line 100
    .line 101
    if-nez p4, :cond_1

    .line 102
    .line 103
    invoke-static {v1, v2}, Lfqx;->y(Lfqz;Z)Z

    .line 104
    .line 105
    .line 106
    move-result v2

    .line 107
    if-eqz v2, :cond_1

    .line 108
    .line 109
    invoke-static {v3}, Lpjh;->H(Loki;)Lpfg;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    const v3, 0x1020022

    .line 114
    .line 115
    .line 116
    invoke-interface {v2, v3}, Lpfg;->x(I)V

    .line 117
    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_1
    invoke-virtual {v3}, Loki;->j()Landroid/content/Context;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    new-instance v4, Lfbg;

    .line 128
    .line 129
    const/16 v6, 0x13

    .line 130
    .line 131
    invoke-direct {v4, v3, v6}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    move-object v3, v4

    .line 135
    iget-object v4, v0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 136
    .line 137
    invoke-virtual {v1}, Lfqz;->h()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    invoke-static/range {v2 .. v7}, Lftd;->d(Landroid/content/Context;Ljava/util/function/Consumer;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Ljava/lang/String;Lqhw;)V

    .line 142
    .line 143
    .line 144
    :cond_2
    :goto_1
    iget-object v1, v1, Lfqz;->e:Lj$/time/Instant;

    .line 145
    .line 146
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 147
    .line 148
    .line 149
    move-result-wide v1

    .line 150
    invoke-virtual/range {p1 .. p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    invoke-static {v3, v1, v2}, Lfqx;->w(Landroid/content/Context;J)V

    .line 155
    .line 156
    .line 157
    invoke-direct {v0, v1, v2, v8}, Lfqx;->u(JZ)V

    .line 158
    .line 159
    .line 160
    sget-object v0, Lfty;->v:Lfty;

    .line 161
    .line 162
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    new-array v2, v8, [Ljava/lang/Object;

    .line 171
    .line 172
    aput-object v1, v2, v9

    .line 173
    .line 174
    invoke-interface {v7, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    sget-object v0, Lfty;->x:Lfty;

    .line 178
    .line 179
    new-array v1, v8, [Ljava/lang/Object;

    .line 180
    .line 181
    aput-object p3, v1, v9

    .line 182
    .line 183
    invoke-interface {v7, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lfqx;->q:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfqx;->i:Lrbk;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lfqx;->j:Lpvy;

    .line 10
    .line 11
    sget-object v1, Lpvy;->c:Lpvy;

    .line 12
    .line 13
    if-ne v0, v1, :cond_0

    .line 14
    .line 15
    sget-object v0, Lpvy;->b:Lpvy;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-direct {p0, v0, v1}, Lfqx;->v(Lpvy;Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method final i(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 2
    .line 3
    invoke-static {v0}, Lfqx;->A(Lwyx;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/16 p1, 0x9

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lfqx;->d(I)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Lfqx;->i:Lrbk;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    sget-object v0, Lpvy;->c:Lpvy;

    .line 20
    .line 21
    invoke-direct {p0, v0, p1}, Lfqx;->v(Lpvy;Z)V

    .line 22
    .line 23
    .line 24
    :cond_1
    :goto_0
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lfqx;->x()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-virtual {p0, v0}, Lfqx;->e(Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method final k()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfqx;->l:Lpho;

    .line 3
    .line 4
    iput-object v0, p0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iput-boolean v1, p0, Lfqx;->o:Z

    .line 8
    .line 9
    iget-object v2, p0, Lfqx;->k:Lwyx;

    .line 10
    .line 11
    invoke-static {v2}, Lfqx;->A(Lwyx;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    const/16 v1, 0x9

    .line 18
    .line 19
    invoke-virtual {p0, v1}, Lfqx;->d(I)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p0, v1}, Lfqx;->e(Z)V

    .line 24
    .line 25
    .line 26
    :goto_0
    iget-object v1, p0, Lfqx;->x:Lfqw;

    .line 27
    .line 28
    invoke-virtual {v1}, Lpgl;->j()V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lfqx;->A:Lrbe;

    .line 32
    .line 33
    const-class v2, Lrbf;

    .line 34
    .line 35
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v3, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 40
    .line 41
    .line 42
    iget-boolean v1, p0, Lfqx;->y:Z

    .line 43
    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    iget-object v1, p0, Lfqx;->z:Lipn;

    .line 47
    .line 48
    invoke-virtual {v1}, Lipn;->d()V

    .line 49
    .line 50
    .line 51
    :cond_1
    iput-object v0, p0, Lfqx;->w:Loki;

    .line 52
    .line 53
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v1, :cond_1

    .line 19
    .line 20
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lfqz;

    .line 25
    .line 26
    invoke-virtual {v3}, Lfqz;->j()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    const/16 p1, 0xa

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lfqx;->d(I)V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    goto :goto_0

    .line 45
    :cond_1
    :goto_1
    return-void
.end method

.method public final m(Lwyx;Landroid/content/Context;Lqgi;)V
    .locals 5

    .line 1
    sget-object v0, Lqgi;->c:Lqgi;

    .line 2
    .line 3
    if-eq p3, v0, :cond_7

    .line 4
    .line 5
    iget-object p0, p0, Lfqx;->w:Loki;

    .line 6
    .line 7
    if-eqz p0, :cond_7

    .line 8
    .line 9
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0, p3}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 v0, 0x0

    .line 18
    if-eqz p0, :cond_3

    .line 19
    .line 20
    const v1, 0x7f0b057c

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    if-eqz p0, :cond_3

    .line 28
    .line 29
    instance-of v1, p0, Landroid/view/ViewGroup;

    .line 30
    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    check-cast p0, Landroid/view/ViewGroup;

    .line 39
    .line 40
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-nez v1, :cond_1

    .line 45
    .line 46
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getWidth()I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    sget-object v2, Lqgi;->d:Lqgi;

    .line 56
    .line 57
    if-ne p3, v2, :cond_2

    .line 58
    .line 59
    if-eqz v1, :cond_2

    .line 60
    .line 61
    iget p0, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    check-cast v2, Landroid/view/ViewGroup;

    .line 69
    .line 70
    if-eqz v2, :cond_3

    .line 71
    .line 72
    if-eqz v1, :cond_3

    .line 73
    .line 74
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getWidth()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    iget v4, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 79
    .line 80
    invoke-static {v3, v4}, Ltrw;->c(II)I

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getHeight()I

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 89
    .line 90
    invoke-static {v2, v1}, Ltrw;->c(II)I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    invoke-virtual {p0, v3, v1}, Landroid/view/ViewGroup;->measure(II)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getMeasuredWidth()I

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    goto :goto_0

    .line 102
    :cond_3
    move p0, v0

    .line 103
    :goto_0
    if-eqz p0, :cond_6

    .line 104
    .line 105
    move-object p3, p1

    .line 106
    check-cast p3, Lxed;

    .line 107
    .line 108
    iget p3, p3, Lxed;->d:I

    .line 109
    .line 110
    const/4 v1, 0x1

    .line 111
    if-ne p3, v1, :cond_4

    .line 112
    .line 113
    const v1, 0x7f04005e

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_4
    const v1, 0x7f04005d

    .line 118
    .line 119
    .line 120
    :goto_1
    const v2, 0x3ea8f5c3    # 0.33f

    .line 121
    .line 122
    .line 123
    invoke-static {p2, v1, v2}, Lslw;->d(Landroid/content/Context;IF)F

    .line 124
    .line 125
    .line 126
    move-result p2

    .line 127
    int-to-float p0, p0

    .line 128
    mul-float/2addr p0, p2

    .line 129
    :goto_2
    if-ge v0, p3, :cond_7

    .line 130
    .line 131
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p2

    .line 135
    check-cast p2, Landroid/view/View;

    .line 136
    .line 137
    const v1, 0x7f0b01b3

    .line 138
    .line 139
    .line 140
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 141
    .line 142
    .line 143
    move-result-object p2

    .line 144
    check-cast p2, Landroid/widget/TextView;

    .line 145
    .line 146
    if-eqz p2, :cond_5

    .line 147
    .line 148
    float-to-int v1, p0

    .line 149
    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setMaxWidth(I)V

    .line 150
    .line 151
    .line 152
    :cond_5
    add-int/lit8 v0, v0, 0x1

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_6
    sget-object p0, Lfqx;->a:Lxhg;

    .line 156
    .line 157
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    const/16 p1, 0x4e4

    .line 164
    .line 165
    const-string p2, "AutoPasteSuggestionHelper.java"

    .line 166
    .line 167
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/AutoPasteSuggestionHelper"

    .line 168
    .line 169
    const-string v1, "setMaxWidthOfChipTextView"

    .line 170
    .line 171
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    check-cast p0, Lxhd;

    .line 176
    .line 177
    const-string p1, "Failed to get the width of the proactive suggestion view holder in %s."

    .line 178
    .line 179
    invoke-interface {p0, p1, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    :cond_7
    return-void
.end method

.method public final r(Lwyx;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    invoke-static {p1}, Lfqx;->A(Lwyx;)Z

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    const/4 v0, 0x0

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget-object p1, p0, Lfqx;->e:Lqhw;

    .line 18
    .line 19
    sget-object v2, Lfty;->n:Lfty;

    .line 20
    .line 21
    const/16 v3, 0x9

    .line 22
    .line 23
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    new-array v4, v1, [Ljava/lang/Object;

    .line 28
    .line 29
    aput-object v3, v4, v0

    .line 30
    .line 31
    invoke-interface {p1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    iput-object p1, p0, Lfqx;->k:Lwyx;

    .line 36
    .line 37
    iput-boolean v0, p0, Lfqx;->n:Z

    .line 38
    .line 39
    iget-object v2, p0, Lfqx;->x:Lfqw;

    .line 40
    .line 41
    invoke-virtual {v2}, Lfqw;->c()V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lfqx;->j:Lpvy;

    .line 45
    .line 46
    iput-boolean v0, p0, Lfqx;->r:Z

    .line 47
    .line 48
    iput-object p1, p0, Lfqx;->i:Lrbk;

    .line 49
    .line 50
    iget-object p1, p0, Lfqx;->h:Ljava/util/Map;

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 53
    .line 54
    .line 55
    invoke-direct {p0}, Lfqx;->t()V

    .line 56
    .line 57
    .line 58
    iput-boolean v0, p0, Lfqx;->q:Z

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    move v1, v0

    .line 62
    :cond_1
    :goto_0
    return v1
.end method

.method final s(Loki;Lpho;Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lfqx;->w:Loki;

    .line 2
    .line 3
    iput-object p2, p0, Lfqx;->l:Lpho;

    .line 4
    .line 5
    iput-object p3, p0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    iput-boolean p4, p0, Lfqx;->o:Z

    .line 8
    .line 9
    invoke-direct {p0}, Lfqx;->x()Z

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Lfqx;->x:Lfqw;

    .line 13
    .line 14
    sget-object p2, Lyav;->a:Lyav;

    .line 15
    .line 16
    invoke-virtual {p1, p2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iget-object p3, p0, Lfqx;->A:Lrbe;

    .line 24
    .line 25
    const-class p4, Lrbf;

    .line 26
    .line 27
    invoke-virtual {p1, p3, p4, p2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 28
    .line 29
    .line 30
    sget-object p1, Lrbg;->a:Lomh;

    .line 31
    .line 32
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-nez p1, :cond_0

    .line 43
    .line 44
    iget-object p1, p0, Lfqx;->z:Lipn;

    .line 45
    .line 46
    invoke-virtual {p1, p2}, Lipn;->c(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    const/4 p1, 0x1

    .line 50
    iput-boolean p1, p0, Lfqx;->y:Z

    .line 51
    .line 52
    :cond_0
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lfqx;->i:Lrbk;

    .line 8
    .line 9
    new-instance v1, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    const-string v2, "AutoPasteSuggestionHelper{ clipItems = "

    .line 12
    .line 13
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const-string v0, ", proactiveSuggestions "

    .line 20
    .line 21
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    if-nez p0, :cond_0

    .line 25
    .line 26
    const-string p0, "=="

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const-string p0, "!="

    .line 30
    .line 31
    :goto_0
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    const-string p0, " null}"

    .line 35
    .line 36
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method
