.class public final Lvlw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lwys;

    const/4 v1, 0x4

    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    iput-object v0, p0, Lvlw;->a:Ljava/lang/Object;

    new-instance v0, Lwys;

    .line 33
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    iput-object v0, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/app/Activity;Lbmr;)V
    .locals 0

    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvlw;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/lang/Object;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Lvlw;->a:Ljava/lang/Object;

    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p1

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B)V
    .locals 0

    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    move-result-object p1

    iput-object p1, p0, Lvlw;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laxn;Lso;)V
    .locals 0

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvlw;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcdh;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcdc;

    .line 5
    .line 6
    invoke-direct {v0, p1}, Lcdc;-><init>(Lcdh;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance p1, Landroid/os/Handler;

    .line 12
    .line 13
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-direct {p1, v0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Leuq;Leun;)V
    .locals 0

    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvlw;->a:Ljava/lang/Object;

    iput-object p2, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 25
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lfuh;->a:Lfuh;

    iput-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvlw;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lyqg;Llgb;)V
    .locals 0

    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvlw;->a:Ljava/lang/Object;

    iput-object p2, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Lvlw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Lvlw;->c:Ljava/lang/Object;

    iput-object p1, p0, Lvlw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lvlw;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 5

    .line 1
    sget-object v0, Lyqi;->a:Lyqi;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v2, Lyqi;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x2

    .line 15
    .line 16
    iput p1, v2, Lyqi;->b:I

    .line 17
    .line 18
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Lyqi;

    .line 23
    .line 24
    iget-object v1, p0, Lvlw;->b:Ljava/lang/Object;

    .line 25
    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    iget-object v2, p0, Lvlw;->c:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v2, Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {v2}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    sget-object v3, Lyqh;->a:Lyqh;

    .line 37
    .line 38
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    iget-object p0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-virtual {v3}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v4, Lyqh;

    .line 50
    .line 51
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    check-cast p0, Lyqg;

    .line 55
    .line 56
    iput-object p0, v4, Lyqh;->c:Lyqg;

    .line 57
    .line 58
    iget p0, v4, Lyqh;->b:I

    .line 59
    .line 60
    or-int/lit8 p0, p0, 0x1

    .line 61
    .line 62
    iput p0, v4, Lyqh;->b:I

    .line 63
    .line 64
    invoke-virtual {v0, p1}, Laaxe;->o(Laaxe;)Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-virtual {p0}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast p1, Lyqi;

    .line 74
    .line 75
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    iput-object v2, p1, Lyqi;->c:Ljava/lang/String;

    .line 79
    .line 80
    invoke-virtual {v3}, Laawz;->O()V

    .line 81
    .line 82
    .line 83
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 84
    .line 85
    check-cast p1, Lyqh;

    .line 86
    .line 87
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lyqi;

    .line 92
    .line 93
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    iput-object p0, p1, Lyqh;->d:Lyqi;

    .line 97
    .line 98
    iget p0, p1, Lyqh;->b:I

    .line 99
    .line 100
    or-int/lit8 p0, p0, 0x4

    .line 101
    .line 102
    iput p0, p1, Lyqh;->b:I

    .line 103
    .line 104
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast v1, Llgb;

    .line 109
    .line 110
    invoke-virtual {v1, p0}, Llgb;->f(Laayi;)Llga;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const-string p1, "EXPRESSION"

    .line 115
    .line 116
    iput-object p1, p0, Llfx;->h:Ljava/lang/String;

    .line 117
    .line 118
    invoke-virtual {p0}, Llfx;->c()Lmgt;

    .line 119
    .line 120
    .line 121
    :cond_0
    return-void
.end method

.method public final b()Lvhs;
    .locals 3

    .line 1
    iget-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 2
    .line 3
    const-string v1, "Must call internal() or external() when building a SourcePolicy."

    .line 4
    .line 5
    invoke-static {v0, v1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lvhs;

    .line 9
    .line 10
    iget-object v1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v1, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    iget-object v2, p0, Lvlw;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v2, Lwys;

    .line 21
    .line 22
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    iget-object p0, p0, Lvlw;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lwys;

    .line 29
    .line 30
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-direct {v0, v1, v2, p0}, Lvhs;-><init>(ZLwyx;Lwyx;)V

    .line 35
    .line 36
    .line 37
    return-object v0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    :goto_0
    const-string v1, "A SourcePolicy can only set internal() or external() once."

    .line 9
    .line 10
    invoke-static {v0, v1}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 14
    .line 15
    iput-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method

.method public final d()Ljava/io/File;
    .locals 2

    .line 1
    iget-object v0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lvlw;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Landroid/content/Context;

    .line 11
    .line 12
    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Ljava/io/File;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iput-object v1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 19
    .line 20
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    check-cast p0, Ljava/io/File;

    .line 22
    .line 23
    return-object p0

    .line 24
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_0
.end method

.method public final e()V
    .locals 1

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    iput-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 4
    .line 5
    return-void
.end method

.method public final f()Lgxx;
    .locals 3

    .line 1
    new-instance v0, Lgxx;

    .line 2
    .line 3
    iget-object v1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Lwrk;

    .line 6
    .line 7
    iget-object v2, p0, Lvlw;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v2, Lwrk;

    .line 10
    .line 11
    iget-object p0, p0, Lvlw;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lwrk;

    .line 14
    .line 15
    invoke-direct {v0, v1, v2, p0}, Lgxx;-><init>(Lwrk;Lwrk;Lwrk;)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method

.method public final g(Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final h(Lcty;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v0, Lblx;

    .line 4
    .line 5
    const/16 v1, 0xc

    .line 6
    .line 7
    invoke-direct {v0, p0, p1, v1}, Lblx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final i(Lcda;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lvlw;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast v0, Lcef;

    .line 6
    .line 7
    invoke-virtual {v0}, Lcef;->run()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v1, Lcef;

    .line 13
    .line 14
    check-cast v0, Lcdc;

    .line 15
    .line 16
    invoke-direct {v1, v0, p1}, Lcef;-><init>(Lcdc;Lcda;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object p0, p0, Lvlw;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Landroid/os/Handler;

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Landroid/os/Handler;->postAtFrontOfQueue(Ljava/lang/Runnable;)Z

    .line 26
    .line 27
    .line 28
    return-void
.end method
