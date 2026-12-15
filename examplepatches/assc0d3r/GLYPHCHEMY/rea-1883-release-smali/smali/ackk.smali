.class public final Lackk;
.super Lacav;
.source "PG"


# instance fields
.field a:Lacbd;

.field public final synthetic b:Lacks;


# direct methods
.method public constructor <init>(Lacks;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lackk;->b:Lacks;

    .line 5
    .line 6
    invoke-direct {p0}, Lacav;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Labzb;
    .locals 0

    .line 1
    iget-object p0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object p0, p0, Lacks;->H:Labzb;

    .line 4
    .line 5
    return-object p0
.end method

.method public final synthetic b(Lacas;)Lacba;
    .locals 1

    .line 1
    iget-object p0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object v0, p0, Lacks;->n:Lacdm;

    .line 4
    .line 5
    invoke-virtual {v0}, Lacdm;->c()V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lacks;->D:Z

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lacgh;

    .line 13
    .line 14
    invoke-direct {v0, p0, p1}, Lacgh;-><init>(Lacks;Lacas;)V

    .line 15
    .line 16
    .line 17
    return-object v0

    .line 18
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 19
    .line 20
    const-string p1, "Channel is being terminated"

    .line 21
    .line 22
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public final c()Lacdm;
    .locals 0

    .line 1
    iget-object p0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object p0, p0, Lacks;->n:Lacdm;

    .line 4
    .line 5
    return-object p0
.end method

.method public final d()Ljava/util/concurrent/ScheduledExecutorService;
    .locals 0

    .line 1
    iget-object p0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object p0, p0, Lacks;->k:Lackq;

    .line 4
    .line 5
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object v0, v0, Lacks;->n:Lacdm;

    .line 4
    .line 5
    invoke-virtual {v0}, Lacdm;->c()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lybo;

    .line 9
    .line 10
    const/16 v2, 0xf

    .line 11
    .line 12
    invoke-direct {v1, p0, v2}, Lybo;-><init>(Lackk;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final f(Labzl;Lacbb;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lackk;->b:Lacks;

    .line 2
    .line 3
    iget-object v1, v0, Lacks;->n:Lacdm;

    .line 4
    .line 5
    invoke-virtual {v1}, Lacdm;->c()V

    .line 6
    .line 7
    .line 8
    if-eqz p1, :cond_2

    .line 9
    .line 10
    if-eqz p2, :cond_1

    .line 11
    .line 12
    iget-object v1, v0, Lacks;->u:Lackk;

    .line 13
    .line 14
    if-ne p0, v1, :cond_0

    .line 15
    .line 16
    iget-boolean p0, v0, Lacks;->v:Z

    .line 17
    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0, p2}, Lacks;->p(Lacbb;)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Labzl;->e:Labzl;

    .line 24
    .line 25
    if-eq p1, p0, :cond_0

    .line 26
    .line 27
    iget-object p0, v0, Lacks;->H:Labzb;

    .line 28
    .line 29
    const/4 v1, 0x2

    .line 30
    new-array v2, v1, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    aput-object p1, v2, v3

    .line 34
    .line 35
    const/4 v3, 0x1

    .line 36
    aput-object p2, v2, v3

    .line 37
    .line 38
    const-string p2, "Entering {0} state with picker: {1}"

    .line 39
    .line 40
    invoke-virtual {p0, v1, p2, v2}, Labzb;->b(ILjava/lang/String;[Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    iget-object p0, v0, Lacks;->p:Lachp;

    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lachp;->a(Labzl;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    return-void

    .line 49
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 50
    .line 51
    const-string p1, "newPicker"

    .line 52
    .line 53
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p0

    .line 57
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 58
    .line 59
    const-string p1, "newState"

    .line 60
    .line 61
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0
.end method
