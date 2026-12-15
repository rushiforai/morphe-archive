.class public final Lhxe;
.super Lqhk;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field private static final i:Lxhg;


# instance fields
.field public a:Lqia;

.field public b:Lrco;

.field public c:Lovr;

.field public final d:Z

.field public final e:Z

.field public f:Laawz;

.field public g:Laawz;

.field private final j:Landroid/content/Context;

.field private final k:Lqzm;

.field private l:Lqhy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/metrics/JarvisMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhxe;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p2}, Lqhk;-><init>(Lqhs;)V

    .line 6
    .line 7
    .line 8
    const/4 p2, 0x0

    .line 9
    iput-object p2, p0, Lhxe;->f:Laawz;

    .line 10
    .line 11
    iput-object p2, p0, Lhxe;->g:Laawz;

    .line 12
    .line 13
    iput-object p2, p0, Lhxe;->b:Lrco;

    .line 14
    .line 15
    sget-object p2, Lovr;->a:Lovr;

    .line 16
    .line 17
    iput-object p2, p0, Lhxe;->c:Lovr;

    .line 18
    .line 19
    iput-object p1, p0, Lhxe;->j:Landroid/content/Context;

    .line 20
    .line 21
    iput-object v0, p0, Lhxe;->k:Lqzm;

    .line 22
    .line 23
    sget-object p1, Lhwk;->t:Lomh;

    .line 24
    .line 25
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Ljava/lang/Boolean;

    .line 30
    .line 31
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    iput-boolean p1, p0, Lhxe;->d:Z

    .line 36
    .line 37
    sget-object p1, Lhwk;->v:Lomh;

    .line 38
    .line 39
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Ljava/lang/Boolean;

    .line 44
    .line 45
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    iput-boolean p1, p0, Lhxe;->e:Z

    .line 50
    .line 51
    return-void
.end method

.method public static j(Lyxf;)Lxrq;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_3

    .line 3
    .line 4
    sget-object v1, Lovu;->a:Lovu;

    .line 5
    .line 6
    invoke-virtual {p0}, Lyxf;->ordinal()I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    const/4 v1, 0x1

    .line 11
    if-eqz p0, :cond_2

    .line 12
    .line 13
    if-eq p0, v1, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    if-ne p0, v2, :cond_0

    .line 17
    .line 18
    sget-object p0, Lxrq;->a:Lxrq;

    .line 19
    .line 20
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sget-object v0, Lxrp;->d:Lxrp;

    .line 25
    .line 26
    invoke-virtual {p0}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v2, Lxrq;

    .line 32
    .line 33
    iget v0, v0, Lxrp;->f:I

    .line 34
    .line 35
    iput v0, v2, Lxrq;->c:I

    .line 36
    .line 37
    iget v0, v2, Lxrq;->b:I

    .line 38
    .line 39
    or-int/2addr v0, v1

    .line 40
    iput v0, v2, Lxrq;->b:I

    .line 41
    .line 42
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    move-object v0, p0

    .line 47
    check-cast v0, Lxrq;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 51
    .line 52
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_1
    sget-object p0, Lxrq;->a:Lxrq;

    .line 57
    .line 58
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    sget-object v0, Lxrp;->b:Lxrp;

    .line 63
    .line 64
    invoke-virtual {p0}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v2, Lxrq;

    .line 70
    .line 71
    iget v0, v0, Lxrp;->f:I

    .line 72
    .line 73
    iput v0, v2, Lxrq;->c:I

    .line 74
    .line 75
    iget v0, v2, Lxrq;->b:I

    .line 76
    .line 77
    or-int/2addr v0, v1

    .line 78
    iput v0, v2, Lxrq;->b:I

    .line 79
    .line 80
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    move-object v0, p0

    .line 85
    check-cast v0, Lxrq;

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    sget-object p0, Lxrq;->a:Lxrq;

    .line 89
    .line 90
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    sget-object v0, Lxrp;->a:Lxrp;

    .line 95
    .line 96
    invoke-virtual {p0}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast v2, Lxrq;

    .line 102
    .line 103
    iget v0, v0, Lxrp;->f:I

    .line 104
    .line 105
    iput v0, v2, Lxrq;->c:I

    .line 106
    .line 107
    iget v0, v2, Lxrq;->b:I

    .line 108
    .line 109
    or-int/2addr v0, v1

    .line 110
    iput v0, v2, Lxrq;->b:I

    .line 111
    .line 112
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    move-object v0, p0

    .line 117
    check-cast v0, Lxrq;

    .line 118
    .line 119
    :cond_3
    :goto_0
    return-object v0
.end method

.method public static k(Lxtw;)Lxtw;
    .locals 4

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lhxe;->i:Lxhg;

    .line 4
    .line 5
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lxhd;

    .line 10
    .line 11
    const/16 v0, 0x1fb

    .line 12
    .line 13
    const-string v1, "JarvisMetricsProcessor.java"

    .line 14
    .line 15
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/metrics/JarvisMetricsProcessor"

    .line 16
    .line 17
    const-string v3, "getNonNullTriggerSource"

    .line 18
    .line 19
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string v0, "Null trigger source"

    .line 26
    .line 27
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sget-object p0, Lxtw;->a:Lxtw;

    .line 31
    .line 32
    :cond_0
    return-object p0
.end method

.method public static r(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x1f

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x20

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public static t(Lovr;)I
    .locals 2

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lovr;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v0, 0x1

    .line 8
    if-lez p0, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x4

    .line 11
    if-gt p0, v1, :cond_0

    .line 12
    .line 13
    add-int/2addr v0, p0

    .line 14
    :cond_0
    return v0
.end method

.method public static u(Lovu;)I
    .locals 3

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lovu;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v0, 0x4

    .line 8
    const/16 v1, 0xa

    .line 9
    .line 10
    if-lt p0, v0, :cond_0

    .line 11
    .line 12
    if-gt p0, v1, :cond_0

    .line 13
    .line 14
    add-int/lit8 v1, p0, -0x2

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x1

    .line 18
    if-eq p0, v0, :cond_2

    .line 19
    .line 20
    const/4 v2, 0x2

    .line 21
    if-eq p0, v2, :cond_3

    .line 22
    .line 23
    const/4 v1, 0x3

    .line 24
    if-eq p0, v1, :cond_1

    .line 25
    .line 26
    move v1, v0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/16 v1, 0xb

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    const/16 v1, 0x9

    .line 32
    .line 33
    :cond_3
    :goto_0
    return v1
.end method

.method public static x(Laawz;Lrco;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_2

    .line 2
    .line 3
    iget-object v0, p1, Lrco;->g:Lj$/util/Optional;

    .line 4
    .line 5
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lrmc;

    .line 16
    .line 17
    iget-object v1, v0, Lrmc;->b:Ljava/lang/String;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-static {v1}, Lrme;->a(Ljava/lang/String;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    :cond_0
    invoke-static {v0, v2}, Lfhf;->bx(Lrmc;Z)Lxuo;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {p0}, Laawz;->O()V

    .line 34
    .line 35
    .line 36
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 37
    .line 38
    check-cast v1, Lxtz;

    .line 39
    .line 40
    sget-object v2, Lxtz;->a:Lxtz;

    .line 41
    .line 42
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iput-object v0, v1, Lxtz;->L:Lxuo;

    .line 46
    .line 47
    iget v0, v1, Lxtz;->c:I

    .line 48
    .line 49
    or-int/lit8 v0, v0, 0x20

    .line 50
    .line 51
    iput v0, v1, Lxtz;->c:I

    .line 52
    .line 53
    :cond_1
    iget-object p1, p1, Lrco;->i:Lj$/util/Optional;

    .line 54
    .line 55
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_2

    .line 60
    .line 61
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Ljava/lang/String;

    .line 66
    .line 67
    invoke-static {p1}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-virtual {p0}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast p0, Lxtz;

    .line 77
    .line 78
    sget-object v0, Lxtz;->a:Lxtz;

    .line 79
    .line 80
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    iput-object p1, p0, Lxtz;->N:Lxpt;

    .line 84
    .line 85
    iget p1, p0, Lxtz;->c:I

    .line 86
    .line 87
    or-int/lit16 p1, p1, 0x80

    .line 88
    .line 89
    iput p1, p0, Lxtz;->c:I

    .line 90
    .line 91
    :cond_2
    return-void
.end method

.method private final z(Laawz;ILxty;)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p3, :cond_3

    .line 3
    .line 4
    sget-object v1, Lovu;->a:Lovu;

    .line 5
    .line 6
    add-int/lit8 p2, p2, -0x1

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    if-eq p2, v1, :cond_1

    .line 10
    .line 11
    const/4 v2, 0x4

    .line 12
    if-eq p2, v2, :cond_0

    .line 13
    .line 14
    const/16 v2, 0x8

    .line 15
    .line 16
    if-ne p2, v2, :cond_3

    .line 17
    .line 18
    const-string p2, "pref_proofread_click_"

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const-string p2, "pref_proofread_accept_"

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const-string p2, "pref_proofread_trigger_"

    .line 25
    .line 26
    :goto_0
    invoke-virtual {p3}, Lxty;->ordinal()I

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    if-eq p3, v1, :cond_2

    .line 31
    .line 32
    const/4 v1, 0x7

    .line 33
    if-ne p3, v1, :cond_3

    .line 34
    .line 35
    const-string p3, "kb_"

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_2
    const-string p3, "chip_fix_"

    .line 39
    .line 40
    :goto_1
    invoke-virtual {p2, p3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    const-string p3, "time"

    .line 45
    .line 46
    invoke-virtual {p2, p3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    :cond_3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 51
    .line 52
    .line 53
    move-result p2

    .line 54
    const-wide/16 v1, -0x1

    .line 55
    .line 56
    if-nez p2, :cond_4

    .line 57
    .line 58
    iget-object p2, p0, Lhxe;->k:Lqzm;

    .line 59
    .line 60
    invoke-virtual {p2, v0, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 61
    .line 62
    .line 63
    move-result-wide v1

    .line 64
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lqhj;

    .line 69
    .line 70
    iget-wide v3, p0, Lqhj;->c:J

    .line 71
    .line 72
    invoke-virtual {p2, v0, v3, v4}, Lcgm;->h(Ljava/lang/String;J)V

    .line 73
    .line 74
    .line 75
    :cond_4
    const-wide/16 p2, 0x0

    .line 76
    .line 77
    cmp-long p0, v1, p2

    .line 78
    .line 79
    if-ltz p0, :cond_5

    .line 80
    .line 81
    invoke-virtual {p1}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast p0, Lxtz;

    .line 87
    .line 88
    sget-object p1, Lxtz;->a:Lxtz;

    .line 89
    .line 90
    iget p1, p0, Lxtz;->b:I

    .line 91
    .line 92
    const/high16 p2, 0x200000

    .line 93
    .line 94
    or-int/2addr p1, p2

    .line 95
    iput p1, p0, Lxtz;->b:I

    .line 96
    .line 97
    iput-wide v1, p0, Lxtz;->x:J

    .line 98
    .line 99
    :cond_5
    return-void
.end method


# virtual methods
.method public final c()Lxaf;
    .locals 1

    .line 1
    new-instance p0, Lxad;

    .line 2
    .line 3
    invoke-direct {p0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    const-class v0, Lhxi;

    .line 7
    .line 8
    invoke-static {v0}, Ljava/util/EnumSet;->allOf(Ljava/lang/Class;)Ljava/util/EnumSet;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p0, v0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 13
    .line 14
    .line 15
    const-class v0, Lhxk;

    .line 16
    .line 17
    invoke-static {v0}, Ljava/util/EnumSet;->allOf(Ljava/lang/Class;)Ljava/util/EnumSet;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p0, v0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lxad;->g()Lxaf;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method public final e()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Lhxe;->a:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lhxf;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lhxf;-><init>(Lhxe;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lhxe;->a:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lhxe;->a:Lqia;

    .line 13
    .line 14
    return-object p0
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhxe;->l:Lqhy;

    .line 2
    .line 3
    return-void
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    sget-object p0, Lhxf;->a:[Lqic;

    .line 5
    .line 6
    return-object p0
.end method

.method public final l(II)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhxe;->g:Laawz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v3, Lxtz;

    .line 13
    .line 14
    sget-object v4, Lxtz;->a:Lxtz;

    .line 15
    .line 16
    const/4 v4, 0x7

    .line 17
    iput v4, v3, Lxtz;->d:I

    .line 18
    .line 19
    iget v4, v3, Lxtz;->b:I

    .line 20
    .line 21
    or-int/2addr v4, v2

    .line 22
    iput v4, v3, Lxtz;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v3, Lxtz;

    .line 30
    .line 31
    iput v2, v3, Lxtz;->F:I

    .line 32
    .line 33
    iget v4, v3, Lxtz;->b:I

    .line 34
    .line 35
    const/high16 v5, -0x80000000

    .line 36
    .line 37
    or-int/2addr v4, v5

    .line 38
    iput v4, v3, Lxtz;->b:I

    .line 39
    .line 40
    const/16 v3, 0x1f

    .line 41
    .line 42
    if-eq p1, v3, :cond_1

    .line 43
    .line 44
    const/16 v3, 0x20

    .line 45
    .line 46
    if-eq p1, v3, :cond_0

    .line 47
    .line 48
    move p1, v2

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 p1, 0x3

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    const/4 p1, 0x2

    .line 53
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v3, Lxtz;

    .line 59
    .line 60
    add-int/lit8 p1, p1, -0x1

    .line 61
    .line 62
    iput p1, v3, Lxtz;->y:I

    .line 63
    .line 64
    iget p1, v3, Lxtz;->b:I

    .line 65
    .line 66
    const/high16 v4, 0x400000

    .line 67
    .line 68
    or-int/2addr p1, v4

    .line 69
    iput p1, v3, Lxtz;->b:I

    .line 70
    .line 71
    invoke-virtual {v0}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast p1, Lxtz;

    .line 77
    .line 78
    iget v3, p1, Lxtz;->b:I

    .line 79
    .line 80
    const/high16 v4, 0x800000

    .line 81
    .line 82
    or-int/2addr v3, v4

    .line 83
    iput v3, p1, Lxtz;->b:I

    .line 84
    .line 85
    iput p2, p1, Lxtz;->z:I

    .line 86
    .line 87
    invoke-virtual {p0, v0, v1}, Lhxe;->w(Laawz;Z)V

    .line 88
    .line 89
    .line 90
    :cond_2
    invoke-virtual {p0, v2, v1}, Lhxe;->q(ZZ)V

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method public final m(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lhxe;->f:Laawz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Lhxe;->w(Laawz;Z)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lhxe;->f:Laawz;

    .line 9
    .line 10
    invoke-virtual {p1}, Laawz;->O()V

    .line 11
    .line 12
    .line 13
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 14
    .line 15
    check-cast p1, Lxtz;

    .line 16
    .line 17
    sget-object v0, Lxtz;->a:Lxtz;

    .line 18
    .line 19
    iget v0, p1, Lxtz;->b:I

    .line 20
    .line 21
    const v1, -0x200001

    .line 22
    .line 23
    .line 24
    and-int/2addr v0, v1

    .line 25
    iput v0, p1, Lxtz;->b:I

    .line 26
    .line 27
    const-wide/16 v0, 0x0

    .line 28
    .line 29
    iput-wide v0, p1, Lxtz;->x:J

    .line 30
    .line 31
    iget-object p0, p0, Lhxe;->f:Laawz;

    .line 32
    .line 33
    invoke-virtual {p0}, Laawz;->O()V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 37
    .line 38
    check-cast p0, Lxtz;

    .line 39
    .line 40
    iget p1, p0, Lxtz;->c:I

    .line 41
    .line 42
    and-int/lit8 p1, p1, -0x5

    .line 43
    .line 44
    iput p1, p0, Lxtz;->c:I

    .line 45
    .line 46
    iput-wide v0, p0, Lxtz;->I:J

    .line 47
    .line 48
    :cond_0
    return-void
.end method

.method public final n(Lrco;Lxty;Lovu;)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    iget-boolean v0, p0, Lhxe;->d:Z

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lqhj;

    .line 18
    .line 19
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 20
    .line 21
    sget-object v1, Lhxj;->b:Lhxj;

    .line 22
    .line 23
    iget-object v2, p0, Lhxe;->h:Lqhs;

    .line 24
    .line 25
    if-ne v0, v1, :cond_0

    .line 26
    .line 27
    iget v0, p3, Lovu;->p:I

    .line 28
    .line 29
    const-string v1, "WritingTools.Trigger"

    .line 30
    .line 31
    invoke-interface {v2, v1, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget v0, p3, Lovu;->p:I

    .line 36
    .line 37
    const-string v1, "WritingTools.Click"

    .line 38
    .line 39
    invoke-interface {v2, v1, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 40
    .line 41
    .line 42
    :cond_1
    :goto_0
    iget-boolean v0, p0, Lhxe;->e:Z

    .line 43
    .line 44
    if-nez v0, :cond_2

    .line 45
    .line 46
    sget-object v0, Lovu;->e:Lovu;

    .line 47
    .line 48
    if-ne p3, v0, :cond_c

    .line 49
    .line 50
    :cond_2
    sget-object v0, Lxtz;->a:Lxtz;

    .line 51
    .line 52
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, Lqhj;

    .line 61
    .line 62
    iget-object v2, v2, Lqhj;->b:Lqic;

    .line 63
    .line 64
    sget-object v3, Lhxj;->b:Lhxj;

    .line 65
    .line 66
    const/16 v4, 0x9

    .line 67
    .line 68
    const/4 v5, 0x2

    .line 69
    if-ne v2, v3, :cond_3

    .line 70
    .line 71
    move v2, v5

    .line 72
    goto :goto_1

    .line 73
    :cond_3
    move v2, v4

    .line 74
    :goto_1
    invoke-virtual {v1}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v3, Lxtz;

    .line 80
    .line 81
    add-int/lit8 v6, v2, -0x1

    .line 82
    .line 83
    iput v6, v3, Lxtz;->d:I

    .line 84
    .line 85
    iget v6, v3, Lxtz;->b:I

    .line 86
    .line 87
    const/4 v7, 0x1

    .line 88
    or-int/2addr v6, v7

    .line 89
    iput v6, v3, Lxtz;->b:I

    .line 90
    .line 91
    if-ne v2, v4, :cond_4

    .line 92
    .line 93
    invoke-static {p3}, Lhxe;->u(Lovu;)I

    .line 94
    .line 95
    .line 96
    move-result p3

    .line 97
    invoke-virtual {v1}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast v3, Lxtz;

    .line 103
    .line 104
    add-int/lit8 p3, p3, -0x1

    .line 105
    .line 106
    iput p3, v3, Lxtz;->F:I

    .line 107
    .line 108
    iget p3, v3, Lxtz;->b:I

    .line 109
    .line 110
    const/high16 v6, -0x80000000

    .line 111
    .line 112
    or-int/2addr p3, v6

    .line 113
    iput p3, v3, Lxtz;->b:I

    .line 114
    .line 115
    :cond_4
    invoke-static {p1}, Lrco;->w(Lrco;)Lxtw;

    .line 116
    .line 117
    .line 118
    move-result-object p3

    .line 119
    if-nez p3, :cond_5

    .line 120
    .line 121
    sget-object p3, Lxtw;->a:Lxtw;

    .line 122
    .line 123
    :cond_5
    invoke-virtual {v1}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v3, Lxtz;

    .line 129
    .line 130
    iget p3, p3, Lxtw;->A:I

    .line 131
    .line 132
    iput p3, v3, Lxtz;->e:I

    .line 133
    .line 134
    iget p3, v3, Lxtz;->b:I

    .line 135
    .line 136
    or-int/2addr p3, v5

    .line 137
    iput p3, v3, Lxtz;->b:I

    .line 138
    .line 139
    invoke-virtual {v1}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast p3, Lxtz;

    .line 145
    .line 146
    iget v3, p2, Lxty;->k:I

    .line 147
    .line 148
    iput v3, p3, Lxtz;->l:I

    .line 149
    .line 150
    iget v3, p3, Lxtz;->b:I

    .line 151
    .line 152
    or-int/lit16 v3, v3, 0x200

    .line 153
    .line 154
    iput v3, p3, Lxtz;->b:I

    .line 155
    .line 156
    invoke-static {p1}, Lrco;->y(Lrco;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object p3

    .line 160
    if-eqz p3, :cond_6

    .line 161
    .line 162
    invoke-static {p3}, Lfhf;->bv(Ljava/lang/CharSequence;)I

    .line 163
    .line 164
    .line 165
    move-result v3

    .line 166
    invoke-virtual {v1}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v6, Lxtz;

    .line 172
    .line 173
    iget v8, v6, Lxtz;->b:I

    .line 174
    .line 175
    or-int/lit16 v8, v8, 0x2000

    .line 176
    .line 177
    iput v8, v6, Lxtz;->b:I

    .line 178
    .line 179
    iput v3, v6, Lxtz;->p:I

    .line 180
    .line 181
    invoke-static {p3}, Lnrp;->ar(Ljava/lang/String;)I

    .line 182
    .line 183
    .line 184
    move-result p3

    .line 185
    invoke-virtual {v1}, Laawz;->O()V

    .line 186
    .line 187
    .line 188
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 189
    .line 190
    check-cast v3, Lxtz;

    .line 191
    .line 192
    iget v6, v3, Lxtz;->b:I

    .line 193
    .line 194
    or-int/lit16 v6, v6, 0x4000

    .line 195
    .line 196
    iput v6, v3, Lxtz;->b:I

    .line 197
    .line 198
    iput p3, v3, Lxtz;->q:I

    .line 199
    .line 200
    :cond_6
    invoke-static {p1}, Lrco;->v(Lrco;)Lrqj;

    .line 201
    .line 202
    .line 203
    move-result-object p3

    .line 204
    if-eqz p3, :cond_7

    .line 205
    .line 206
    invoke-virtual {v1}, Laawz;->O()V

    .line 207
    .line 208
    .line 209
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 210
    .line 211
    check-cast v3, Lxtz;

    .line 212
    .line 213
    iget v6, v3, Lxtz;->b:I

    .line 214
    .line 215
    or-int/lit8 v6, v6, 0x8

    .line 216
    .line 217
    iput v6, v3, Lxtz;->b:I

    .line 218
    .line 219
    iget v6, p3, Lrqj;->b:I

    .line 220
    .line 221
    iput v6, v3, Lxtz;->f:I

    .line 222
    .line 223
    invoke-virtual {v1}, Laawz;->O()V

    .line 224
    .line 225
    .line 226
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 227
    .line 228
    check-cast v3, Lxtz;

    .line 229
    .line 230
    iget v6, v3, Lxtz;->b:I

    .line 231
    .line 232
    or-int/lit8 v6, v6, 0x10

    .line 233
    .line 234
    iput v6, v3, Lxtz;->b:I

    .line 235
    .line 236
    iget p3, p3, Lrqj;->c:I

    .line 237
    .line 238
    iput p3, v3, Lxtz;->g:I

    .line 239
    .line 240
    :cond_7
    invoke-static {v1, p1}, Lhxe;->x(Laawz;Lrco;)V

    .line 241
    .line 242
    .line 243
    sget-object p3, Lovu;->a:Lovu;

    .line 244
    .line 245
    invoke-static {}, Losq;->c()Losq;

    .line 246
    .line 247
    .line 248
    move-result-object p3

    .line 249
    invoke-virtual {p3}, Losq;->l()I

    .line 250
    .line 251
    .line 252
    move-result p3

    .line 253
    add-int/lit8 p3, p3, -0x1

    .line 254
    .line 255
    if-eq p3, v7, :cond_9

    .line 256
    .line 257
    if-eq p3, v5, :cond_8

    .line 258
    .line 259
    sget-object p3, Lovr;->b:Lovr;

    .line 260
    .line 261
    iput-object p3, p0, Lhxe;->c:Lovr;

    .line 262
    .line 263
    invoke-virtual {v1}, Laawz;->O()V

    .line 264
    .line 265
    .line 266
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 267
    .line 268
    check-cast p3, Lxtz;

    .line 269
    .line 270
    iput v5, p3, Lxtz;->H:I

    .line 271
    .line 272
    iget v3, p3, Lxtz;->c:I

    .line 273
    .line 274
    or-int/2addr v3, v5

    .line 275
    iput v3, p3, Lxtz;->c:I

    .line 276
    .line 277
    goto :goto_2

    .line 278
    :cond_8
    sget-object p3, Lovr;->a:Lovr;

    .line 279
    .line 280
    iput-object p3, p0, Lhxe;->c:Lovr;

    .line 281
    .line 282
    invoke-virtual {v1}, Laawz;->O()V

    .line 283
    .line 284
    .line 285
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 286
    .line 287
    check-cast p3, Lxtz;

    .line 288
    .line 289
    const/4 v3, 0x3

    .line 290
    iput v3, p3, Lxtz;->H:I

    .line 291
    .line 292
    iget v3, p3, Lxtz;->c:I

    .line 293
    .line 294
    or-int/2addr v3, v5

    .line 295
    iput v3, p3, Lxtz;->c:I

    .line 296
    .line 297
    goto :goto_2

    .line 298
    :cond_9
    sget-object p3, Lovr;->c:Lovr;

    .line 299
    .line 300
    iput-object p3, p0, Lhxe;->c:Lovr;

    .line 301
    .line 302
    invoke-virtual {v1}, Laawz;->O()V

    .line 303
    .line 304
    .line 305
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 306
    .line 307
    check-cast p3, Lxtz;

    .line 308
    .line 309
    iput v7, p3, Lxtz;->H:I

    .line 310
    .line 311
    iget v3, p3, Lxtz;->c:I

    .line 312
    .line 313
    or-int/2addr v3, v5

    .line 314
    iput v3, p3, Lxtz;->c:I

    .line 315
    .line 316
    :goto_2
    sget-object p3, Lxty;->b:Lxty;

    .line 317
    .line 318
    if-eq p2, p3, :cond_a

    .line 319
    .line 320
    sget-object p3, Lxty;->h:Lxty;

    .line 321
    .line 322
    if-ne p2, p3, :cond_b

    .line 323
    .line 324
    if-ne v2, v4, :cond_b

    .line 325
    .line 326
    :cond_a
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 327
    .line 328
    .line 329
    move-result-object p3

    .line 330
    check-cast p3, Lxtz;

    .line 331
    .line 332
    invoke-virtual {v0, p3}, Laaxe;->o(Laaxe;)Laawz;

    .line 333
    .line 334
    .line 335
    move-result-object p3

    .line 336
    iput-object p3, p0, Lhxe;->f:Laawz;

    .line 337
    .line 338
    iput-object p1, p0, Lhxe;->b:Lrco;

    .line 339
    .line 340
    :cond_b
    invoke-direct {p0, v1, v2, p2}, Lhxe;->z(Laawz;ILxty;)V

    .line 341
    .line 342
    .line 343
    const/4 p1, 0x0

    .line 344
    invoke-virtual {p0, v1, p1}, Lhxe;->w(Laawz;Z)V

    .line 345
    .line 346
    .line 347
    :cond_c
    return-void
.end method

.method public final o(Z)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lqhj;

    .line 14
    .line 15
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 16
    .line 17
    sget-object v1, Lhxj;->e:Lhxj;

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    if-eq v2, p1, :cond_0

    .line 21
    .line 22
    const-string p1, "WritingTools.APAnimation"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const-string p1, "WritingTools.ExpandAPAnimation"

    .line 26
    .line 27
    :goto_0
    if-ne v0, v1, :cond_1

    .line 28
    .line 29
    const-string v0, ".Clicked"

    .line 30
    .line 31
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    goto :goto_1

    .line 36
    :cond_1
    const-string v0, ".Shown"

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    :goto_1
    iget-object p0, p0, Lhxe;->h:Lqhs;

    .line 43
    .line 44
    invoke-interface {p0, p1}, Lqhs;->c(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final p(Lovr;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    iput-object p1, p0, Lhxe;->c:Lovr;

    .line 10
    .line 11
    return-void
.end method

.method public final q(ZZ)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    iput-object v0, p0, Lhxe;->f:Laawz;

    .line 5
    .line 6
    :cond_0
    if-eqz p2, :cond_1

    .line 7
    .line 8
    iput-object v0, p0, Lhxe;->g:Laawz;

    .line 9
    .line 10
    :cond_1
    return-void
.end method

.method public final s(Lxtw;Lxty;Lovu;Ljava/lang/String;IZLj$/time/Duration;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lhxe;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    iget-boolean v0, p0, Lhxe;->d:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lhxe;->h:Lqhs;

    .line 14
    .line 15
    iget v1, p3, Lovu;->p:I

    .line 16
    .line 17
    const-string v2, "WritingTools.Accepted"

    .line 18
    .line 19
    invoke-interface {v0, v2, v1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-boolean v0, p0, Lhxe;->e:Z

    .line 23
    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    sget-object v0, Lovu;->e:Lovu;

    .line 27
    .line 28
    if-ne p3, v0, :cond_4

    .line 29
    .line 30
    :cond_1
    invoke-static {p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    const/4 v1, 0x0

    .line 35
    if-nez v0, :cond_2

    .line 36
    .line 37
    invoke-static {p4}, Lfhf;->bv(Ljava/lang/CharSequence;)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    invoke-static {p4}, Lnrp;->ar(Ljava/lang/String;)I

    .line 42
    .line 43
    .line 44
    move-result p4

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    move p4, v1

    .line 47
    move v0, p4

    .line 48
    :goto_0
    invoke-static {p1}, Lhxe;->k(Lxtw;)Lxtw;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    const/4 v2, 0x5

    .line 53
    invoke-virtual {p0, v2, p1}, Lhxe;->y(ILxtw;)Laawz;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-virtual {p1}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v3, Lxtz;

    .line 63
    .line 64
    sget-object v4, Lxtz;->a:Lxtz;

    .line 65
    .line 66
    iget v4, p2, Lxty;->k:I

    .line 67
    .line 68
    iput v4, v3, Lxtz;->l:I

    .line 69
    .line 70
    iget v4, v3, Lxtz;->b:I

    .line 71
    .line 72
    or-int/lit16 v4, v4, 0x200

    .line 73
    .line 74
    iput v4, v3, Lxtz;->b:I

    .line 75
    .line 76
    invoke-static {p3}, Lhxe;->u(Lovu;)I

    .line 77
    .line 78
    .line 79
    move-result p3

    .line 80
    invoke-virtual {p1}, Laawz;->O()V

    .line 81
    .line 82
    .line 83
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 84
    .line 85
    check-cast v3, Lxtz;

    .line 86
    .line 87
    add-int/lit8 p3, p3, -0x1

    .line 88
    .line 89
    iput p3, v3, Lxtz;->F:I

    .line 90
    .line 91
    iget p3, v3, Lxtz;->b:I

    .line 92
    .line 93
    const/high16 v4, -0x80000000

    .line 94
    .line 95
    or-int/2addr p3, v4

    .line 96
    iput p3, v3, Lxtz;->b:I

    .line 97
    .line 98
    invoke-virtual {p1}, Laawz;->O()V

    .line 99
    .line 100
    .line 101
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 102
    .line 103
    check-cast p3, Lxtz;

    .line 104
    .line 105
    iget v3, p3, Lxtz;->b:I

    .line 106
    .line 107
    or-int/lit16 v3, v3, 0x2000

    .line 108
    .line 109
    iput v3, p3, Lxtz;->b:I

    .line 110
    .line 111
    iput v0, p3, Lxtz;->p:I

    .line 112
    .line 113
    invoke-virtual {p1}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast p3, Lxtz;

    .line 119
    .line 120
    iget v0, p3, Lxtz;->b:I

    .line 121
    .line 122
    or-int/lit16 v0, v0, 0x4000

    .line 123
    .line 124
    iput v0, p3, Lxtz;->b:I

    .line 125
    .line 126
    iput p4, p3, Lxtz;->q:I

    .line 127
    .line 128
    invoke-virtual {p1}, Laawz;->O()V

    .line 129
    .line 130
    .line 131
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 132
    .line 133
    check-cast p3, Lxtz;

    .line 134
    .line 135
    iget p4, p3, Lxtz;->b:I

    .line 136
    .line 137
    or-int/lit16 p4, p4, 0x80

    .line 138
    .line 139
    iput p4, p3, Lxtz;->b:I

    .line 140
    .line 141
    iput p5, p3, Lxtz;->j:I

    .line 142
    .line 143
    invoke-virtual {p1}, Laawz;->O()V

    .line 144
    .line 145
    .line 146
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 147
    .line 148
    check-cast p1, Lxtz;

    .line 149
    .line 150
    iget p3, p1, Lxtz;->b:I

    .line 151
    .line 152
    or-int/lit16 p3, p3, 0x800

    .line 153
    .line 154
    iput p3, p1, Lxtz;->b:I

    .line 155
    .line 156
    iput-boolean p6, p1, Lxtz;->n:Z

    .line 157
    .line 158
    iget-object p1, p0, Lhxe;->f:Laawz;

    .line 159
    .line 160
    if-eqz p1, :cond_3

    .line 161
    .line 162
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object p3

    .line 166
    check-cast p3, Lxtz;

    .line 167
    .line 168
    sget-object p4, Lxtz;->a:Lxtz;

    .line 169
    .line 170
    invoke-virtual {p4, p3}, Laaxe;->o(Laaxe;)Laawz;

    .line 171
    .line 172
    .line 173
    move-result-object p3

    .line 174
    iput-object p3, p0, Lhxe;->g:Laawz;

    .line 175
    .line 176
    invoke-virtual {p7}, Lj$/time/Duration;->toMillis()J

    .line 177
    .line 178
    .line 179
    move-result-wide p3

    .line 180
    invoke-virtual {p1}, Laawz;->O()V

    .line 181
    .line 182
    .line 183
    iget-object p5, p1, Laawz;->b:Laaxe;

    .line 184
    .line 185
    check-cast p5, Lxtz;

    .line 186
    .line 187
    iget p6, p5, Lxtz;->c:I

    .line 188
    .line 189
    or-int/lit8 p6, p6, 0x4

    .line 190
    .line 191
    iput p6, p5, Lxtz;->c:I

    .line 192
    .line 193
    iput-wide p3, p5, Lxtz;->I:J

    .line 194
    .line 195
    invoke-direct {p0, p1, v2, p2}, Lhxe;->z(Laawz;ILxty;)V

    .line 196
    .line 197
    .line 198
    :cond_3
    invoke-virtual {p0, v1}, Lhxe;->m(Z)V

    .line 199
    .line 200
    .line 201
    :cond_4
    return-void
.end method

.method final v(Z)Laawz;
    .locals 0

    .line 1
    iget-object p0, p0, Lhxe;->j:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lfhf;->by(Landroid/content/Context;Z)Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final w(Laawz;Z)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lhxe;->j:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {v2}, Lrme;->b(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x1

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    invoke-virtual {v1}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast v2, Lxtz;

    .line 20
    .line 21
    sget-object v4, Lxtz;->a:Lxtz;

    .line 22
    .line 23
    iget v4, v2, Lxtz;->c:I

    .line 24
    .line 25
    or-int/lit8 v4, v4, 0x40

    .line 26
    .line 27
    iput v4, v2, Lxtz;->c:I

    .line 28
    .line 29
    iput-boolean v3, v2, Lxtz;->M:Z

    .line 30
    .line 31
    :cond_0
    sget-object v2, Lhwk;->D:Lomh;

    .line 32
    .line 33
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Ljava/lang/Boolean;

    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    invoke-virtual {v1}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v2, Lxtz;

    .line 51
    .line 52
    sget-object v4, Lxtz;->a:Lxtz;

    .line 53
    .line 54
    iget v4, v2, Lxtz;->c:I

    .line 55
    .line 56
    or-int/lit8 v4, v4, 0x10

    .line 57
    .line 58
    iput v4, v2, Lxtz;->c:I

    .line 59
    .line 60
    iput-boolean v3, v2, Lxtz;->K:Z

    .line 61
    .line 62
    :cond_1
    invoke-virtual {v0}, Lhxe;->e()Lqia;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    check-cast v4, Lxtz;

    .line 71
    .line 72
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v5, Lxtz;

    .line 75
    .line 76
    iget v6, v5, Lxtz;->b:I

    .line 77
    .line 78
    const/high16 v7, -0x80000000

    .line 79
    .line 80
    and-int/2addr v6, v7

    .line 81
    const/4 v8, 0x2

    .line 82
    if-eqz v6, :cond_5

    .line 83
    .line 84
    iget v6, v5, Lxtz;->F:I

    .line 85
    .line 86
    invoke-static {v6}, Laakf;->b(I)I

    .line 87
    .line 88
    .line 89
    move-result v6

    .line 90
    if-eqz v6, :cond_2

    .line 91
    .line 92
    if-eq v6, v8, :cond_5

    .line 93
    .line 94
    :cond_2
    iget v5, v5, Lxtz;->d:I

    .line 95
    .line 96
    invoke-static {v5}, Lxku;->D(I)I

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    if-eqz v6, :cond_3

    .line 101
    .line 102
    const/16 v9, 0x9

    .line 103
    .line 104
    if-eq v6, v9, :cond_5

    .line 105
    .line 106
    :cond_3
    invoke-static {v5}, Lxku;->D(I)I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    if-eqz v6, :cond_4

    .line 111
    .line 112
    const/4 v9, 0x5

    .line 113
    if-eq v6, v9, :cond_5

    .line 114
    .line 115
    :cond_4
    invoke-static {v5}, Lxku;->D(I)I

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    if-eqz v5, :cond_6

    .line 120
    .line 121
    const/16 v6, 0x11

    .line 122
    .line 123
    if-ne v5, v6, :cond_6

    .line 124
    .line 125
    :cond_5
    iget-object v9, v0, Lhxe;->h:Lqhs;

    .line 126
    .line 127
    invoke-virtual {v0, v3}, Lhxe;->v(Z)Laawz;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    invoke-virtual {v5}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lxqz;

    .line 137
    .line 138
    sget-object v10, Lxqz;->a:Lxqz;

    .line 139
    .line 140
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    iput-object v4, v6, Lxqz;->aS:Lxtz;

    .line 144
    .line 145
    iget v10, v6, Lxqz;->f:I

    .line 146
    .line 147
    or-int/lit16 v10, v10, 0x100

    .line 148
    .line 149
    iput v10, v6, Lxqz;->f:I

    .line 150
    .line 151
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 152
    .line 153
    .line 154
    move-result-object v5

    .line 155
    move-object v10, v5

    .line 156
    check-cast v10, Lxqz;

    .line 157
    .line 158
    check-cast v2, Lqhj;

    .line 159
    .line 160
    iget-wide v12, v2, Lqhj;->c:J

    .line 161
    .line 162
    iget-wide v14, v2, Lqhj;->d:J

    .line 163
    .line 164
    const/16 v11, 0x147

    .line 165
    .line 166
    invoke-interface/range {v9 .. v15}, Lqhs;->f(Lxqz;IJJ)V

    .line 167
    .line 168
    .line 169
    :cond_6
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v1, Lxtz;

    .line 172
    .line 173
    iget v1, v1, Lxtz;->b:I

    .line 174
    .line 175
    and-int/2addr v1, v7

    .line 176
    if-eqz v1, :cond_8

    .line 177
    .line 178
    iget-object v1, v0, Lhxe;->l:Lqhy;

    .line 179
    .line 180
    if-eqz v1, :cond_7

    .line 181
    .line 182
    sget-object v2, Lqrn;->a:Lqrn;

    .line 183
    .line 184
    move/from16 v5, p2

    .line 185
    .line 186
    invoke-virtual {v0, v5}, Lhxe;->v(Z)Laawz;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-virtual {v0}, Laawz;->O()V

    .line 191
    .line 192
    .line 193
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 194
    .line 195
    check-cast v5, Lxqz;

    .line 196
    .line 197
    sget-object v6, Lxqz;->a:Lxqz;

    .line 198
    .line 199
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    iput-object v4, v5, Lxqz;->aS:Lxtz;

    .line 203
    .line 204
    iget v4, v5, Lxqz;->f:I

    .line 205
    .line 206
    or-int/lit16 v4, v4, 0x100

    .line 207
    .line 208
    iput v4, v5, Lxqz;->f:I

    .line 209
    .line 210
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    new-array v4, v8, [Ljava/lang/Object;

    .line 215
    .line 216
    const/4 v5, 0x0

    .line 217
    aput-object v0, v4, v5

    .line 218
    .line 219
    const/16 v0, 0x147

    .line 220
    .line 221
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    aput-object v0, v4, v3

    .line 226
    .line 227
    invoke-interface {v1, v2, v4}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    goto :goto_0

    .line 231
    :cond_7
    sget-object v0, Lhxe;->i:Lxhg;

    .line 232
    .line 233
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    check-cast v0, Lxhd;

    .line 238
    .line 239
    const/16 v1, 0x37c

    .line 240
    .line 241
    const-string v2, "JarvisMetricsProcessor.java"

    .line 242
    .line 243
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/metrics/JarvisMetricsProcessor"

    .line 244
    .line 245
    const-string v4, "logProofreadMetadata"

    .line 246
    .line 247
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Lxhd;

    .line 252
    .line 253
    const-string v1, "metricsDelegate is not set."

    .line 254
    .line 255
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    :cond_8
    :goto_0
    return-void
.end method

.method public final y(ILxtw;)Laawz;
    .locals 2

    .line 1
    iget-object v0, p0, Lhxe;->f:Laawz;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lxtz;->a:Lxtz;

    .line 6
    .line 7
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Lhxe;->f:Laawz;

    .line 12
    .line 13
    :cond_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast p0, Lxtz;

    .line 19
    .line 20
    sget-object v1, Lxtz;->a:Lxtz;

    .line 21
    .line 22
    add-int/lit8 p1, p1, -0x1

    .line 23
    .line 24
    iput p1, p0, Lxtz;->d:I

    .line 25
    .line 26
    iget p1, p0, Lxtz;->b:I

    .line 27
    .line 28
    or-int/lit8 p1, p1, 0x1

    .line 29
    .line 30
    iput p1, p0, Lxtz;->b:I

    .line 31
    .line 32
    invoke-virtual {v0}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast p0, Lxtz;

    .line 38
    .line 39
    iget p1, p2, Lxtw;->A:I

    .line 40
    .line 41
    iput p1, p0, Lxtz;->e:I

    .line 42
    .line 43
    iget p1, p0, Lxtz;->b:I

    .line 44
    .line 45
    or-int/lit8 p1, p1, 0x2

    .line 46
    .line 47
    iput p1, p0, Lxtz;->b:I

    .line 48
    .line 49
    return-object v0
.end method
