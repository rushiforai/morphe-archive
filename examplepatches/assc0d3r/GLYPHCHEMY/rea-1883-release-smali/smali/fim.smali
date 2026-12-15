.class public final Lfim;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;


# direct methods
.method public constructor <init>(Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfim;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lgna;
    .locals 8

    .line 1
    iget-object p0, p0, Lfim;->a:Labug;

    .line 2
    .line 3
    check-cast p0, Luch;

    .line 4
    .line 5
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {}, Lppx;->a()Lqhw;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    new-instance v7, Lgna;

    .line 14
    .line 15
    new-instance v0, Ljev;

    .line 16
    .line 17
    invoke-static {p0}, Lgna;->d(Landroid/content/Context;)Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    sget-object v5, Lfkx;->e:Lfkx;

    .line 22
    .line 23
    sget-object v6, Lfkx;->f:Lfkx;

    .line 24
    .line 25
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    iget-object v3, v3, Lnqa;->b:Lycf;

    .line 30
    .line 31
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    iget-object v4, v4, Lnqa;->c:Lycf;

    .line 36
    .line 37
    invoke-direct/range {v0 .. v6}, Ljev;-><init>(Landroid/content/Context;Lqhw;Lycf;Lycf;Lqif;Lqif;)V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 41
    .line 42
    .line 43
    invoke-direct {v7, p0, v0}, Lgna;-><init>(Landroid/content/Context;Ljev;)V

    .line 44
    .line 45
    .line 46
    return-object v7
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lfim;->a()Lgna;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
