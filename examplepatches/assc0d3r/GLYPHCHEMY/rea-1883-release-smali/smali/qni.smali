.class public final Lqni;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqni;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lqni;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lqni;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lyut;
    .locals 12

    .line 1
    iget-object v0, p0, Lqni;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Lqni;->b:Labug;

    .line 10
    .line 11
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    move-object v2, v0

    .line 16
    check-cast v2, Lmph;

    .line 17
    .line 18
    iget-object p0, p0, Lqni;->c:Labug;

    .line 19
    .line 20
    check-cast p0, Link;

    .line 21
    .line 22
    invoke-virtual {p0}, Link;->a()Lyve;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-static {}, Lnqj;->a()Lycf;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    invoke-static {}, Lnqj;->b()Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    invoke-static {}, Lnqj;->c()Lycf;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    const-string p0, "clock"

    .line 39
    .line 40
    invoke-static {v2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    new-instance v7, Lpse;

    .line 44
    .line 45
    const/16 p0, 0x14

    .line 46
    .line 47
    invoke-direct {v7, p0}, Lpse;-><init>(I)V

    .line 48
    .line 49
    .line 50
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 51
    .line 52
    const-wide/32 v8, 0x1b7740

    .line 53
    .line 54
    .line 55
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    new-instance v9, Lwsm;

    .line 60
    .line 61
    invoke-direct {v9, p0}, Lwsm;-><init>(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    sget-wide v10, Lyvd;->a:J

    .line 65
    .line 66
    if-eqz v2, :cond_0

    .line 67
    .line 68
    new-instance v0, Lyut;

    .line 69
    .line 70
    move-object v8, v7

    .line 71
    invoke-direct/range {v0 .. v11}, Lyut;-><init>(Landroid/content/Context;Lmph;Lyve;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Lwsj;Lwsj;Lwsj;J)V

    .line 72
    .line 73
    .line 74
    return-object v0

    .line 75
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 76
    .line 77
    const-string v0, "Null clock"

    .line 78
    .line 79
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqni;->a()Lyut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
