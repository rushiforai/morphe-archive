.class public final Lqbn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public b:I

.field c:Ltwu;

.field public d:Lqbp;

.field public e:I

.field public f:Lycb;

.field public g:Lbdi;

.field public final h:Lycb;

.field public final synthetic i:Lqbo;


# direct methods
.method public constructor <init>(Lqbo;Ljava/lang/String;I)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqbn;->i:Lqbo;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p1}, Lqbd;->a()Lqbp;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lqbn;->d:Lqbp;

    .line 18
    .line 19
    new-instance p1, Ltsn;

    .line 20
    .line 21
    const/4 v0, 0x1

    .line 22
    invoke-direct {p1, p0, v0}, Ltsn;-><init>(Lqbn;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1}, Lbou;->C(Lbdk;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iput-object p1, p0, Lqbn;->h:Lycb;

    .line 30
    .line 31
    iput-object p2, p0, Lqbn;->a:Ljava/lang/String;

    .line 32
    .line 33
    iput p3, p0, Lqbn;->b:I

    .line 34
    .line 35
    new-instance p2, Lfzc;

    .line 36
    .line 37
    const/16 p3, 0xc

    .line 38
    .line 39
    invoke-direct {p2, p0, p3}, Lfzc;-><init>(Lqbn;I)V

    .line 40
    .line 41
    .line 42
    sget-object p0, Lyav;->a:Lyav;

    .line 43
    .line 44
    new-instance p3, Lybp;

    .line 45
    .line 46
    invoke-direct {p3, p1, p2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {p1, p3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method
