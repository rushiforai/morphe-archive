.class public final Lnwa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Laawz;

.field private final c:Lqia;

.field private final d:Lqhs;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxqz;->a:Lxqz;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lnwa;->b:Laawz;

    .line 11
    .line 12
    new-instance v0, Lnwb;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lnwb;-><init>(Lnwa;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lnwa;->c:Lqia;

    .line 18
    .line 19
    iput-object p1, p0, Lnwa;->a:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p2, p0, Lnwa;->d:Lqhs;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lnwa;->d:Lqhs;

    .line 2
    .line 3
    invoke-interface {p0}, Lqhs;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Ljava/lang/String;)V
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object p0, p0, Lnwa;->b:Laawz;

    .line 8
    .line 9
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 10
    .line 11
    check-cast v0, Lxqz;

    .line 12
    .line 13
    iget v1, v0, Lxqz;->b:I

    .line 14
    .line 15
    and-int/lit16 v1, v1, 0x80

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    iget-object v0, v0, Lxqz;->m:Lxsh;

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    sget-object v0, Lxsh;->a:Lxsh;

    .line 24
    .line 25
    :cond_0
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    sget-object v0, Lxsh;->a:Lxsh;

    .line 31
    .line 32
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v1, Lxsh;

    .line 42
    .line 43
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    iget v2, v1, Lxsh;->b:I

    .line 47
    .line 48
    or-int/lit8 v2, v2, 0x8

    .line 49
    .line 50
    iput v2, v1, Lxsh;->b:I

    .line 51
    .line 52
    iput-object p1, v1, Lxsh;->f:Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {p0}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast p0, Lxqz;

    .line 60
    .line 61
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxsh;

    .line 66
    .line 67
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iput-object p1, p0, Lxqz;->m:Lxsh;

    .line 71
    .line 72
    iget p1, p0, Lxqz;->b:I

    .line 73
    .line 74
    or-int/lit16 p1, p1, 0x80

    .line 75
    .line 76
    iput p1, p0, Lxqz;->b:I

    .line 77
    .line 78
    :cond_2
    return-void
.end method

.method public final d(Laawz;I)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnwa;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v0, v0, Lqjq;->a:Lxtr;

    .line 8
    .line 9
    invoke-virtual {p1}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v1, Lxqz;

    .line 15
    .line 16
    sget-object v2, Lxqz;->a:Lxqz;

    .line 17
    .line 18
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iput-object v0, v1, Lxqz;->E:Lxtr;

    .line 22
    .line 23
    iget v0, v1, Lxqz;->b:I

    .line 24
    .line 25
    const/high16 v2, 0x40000000    # 2.0f

    .line 26
    .line 27
    or-int/2addr v0, v2

    .line 28
    iput v0, v1, Lxqz;->b:I

    .line 29
    .line 30
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    move-object v1, v0

    .line 35
    check-cast v1, Lxqz;

    .line 36
    .line 37
    iget-object v0, p0, Lnwa;->c:Lqia;

    .line 38
    .line 39
    check-cast v0, Lqhj;

    .line 40
    .line 41
    iget-wide v3, v0, Lqhj;->c:J

    .line 42
    .line 43
    iget-wide v5, v0, Lqhj;->d:J

    .line 44
    .line 45
    iget-object v0, p0, Lnwa;->d:Lqhs;

    .line 46
    .line 47
    move v2, p2

    .line 48
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1}, Laawz;->R()V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnwa;->c:Lqia;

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
    sget-object p0, Lnwb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
