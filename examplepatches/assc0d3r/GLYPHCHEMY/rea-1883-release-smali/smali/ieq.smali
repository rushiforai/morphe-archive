.class public final Lieq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lyce;

.field public d:Z

.field public final e:Ljava/util/List;

.field public final f:Laawz;

.field public final g:Laawz;

.field private final h:Lqia;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/keyhound/VoiceKeyhoundMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lieq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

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
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    iput-boolean v1, p0, Lieq;->d:Z

    .line 12
    .line 13
    new-instance v1, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lieq;->e:Ljava/util/List;

    .line 19
    .line 20
    sget-object v1, Lzaa;->a:Lzaa;

    .line 21
    .line 22
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iput-object v1, p0, Lieq;->f:Laawz;

    .line 27
    .line 28
    sget-object v1, Lzab;->a:Lzab;

    .line 29
    .line 30
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    iput-object v1, p0, Lieq;->g:Laawz;

    .line 35
    .line 36
    iput-object p1, p0, Lieq;->b:Landroid/content/Context;

    .line 37
    .line 38
    iput-object v0, p0, Lieq;->c:Lyce;

    .line 39
    .line 40
    new-instance p1, Lier;

    .line 41
    .line 42
    invoke-direct {p1, p0}, Lier;-><init>(Lieq;)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Lieq;->h:Lqia;

    .line 46
    .line 47
    return-void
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

.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lieq;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lieq;->g:Laawz;

    .line 10
    .line 11
    iget-object p0, p0, Lieq;->f:Laawz;

    .line 12
    .line 13
    invoke-static {v0}, Laawg;->r(Ljava/lang/Iterable;)Laawg;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {p0}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v3, p0, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v3, Lzaa;

    .line 23
    .line 24
    sget-object v4, Lzaa;->a:Lzaa;

    .line 25
    .line 26
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    iget v4, v3, Lzaa;->b:I

    .line 30
    .line 31
    or-int/lit8 v4, v4, 0x2

    .line 32
    .line 33
    iput v4, v3, Lzaa;->b:I

    .line 34
    .line 35
    iput-object v2, v3, Lzaa;->d:Laawg;

    .line 36
    .line 37
    invoke-virtual {v1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v1, Lzab;

    .line 43
    .line 44
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lzaa;

    .line 49
    .line 50
    sget-object v2, Lzab;->a:Lzab;

    .line 51
    .line 52
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iget-object v2, v1, Lzab;->b:Laaxu;

    .line 56
    .line 57
    invoke-interface {v2}, Laaxu;->c()Z

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-nez v3, :cond_0

    .line 62
    .line 63
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    iput-object v2, v1, Lzab;->b:Laaxu;

    .line 68
    .line 69
    :cond_0
    iget-object v1, v1, Lzab;->b:Laaxu;

    .line 70
    .line 71
    invoke-interface {v1, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 75
    .line 76
    .line 77
    :cond_1
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lieq;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lieq;->f:Laawz;

    .line 7
    .line 8
    invoke-virtual {v0}, Laawz;->R()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lieq;->g:Laawz;

    .line 12
    .line 13
    invoke-virtual {p0}, Laawz;->R()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lieq;->h:Lqia;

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
    sget-object p0, Lier;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
