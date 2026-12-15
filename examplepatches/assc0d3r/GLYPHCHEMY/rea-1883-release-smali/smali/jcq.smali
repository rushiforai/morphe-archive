.class public final Ljcq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljcq;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Ljcq;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Ljcq;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Ljcq;->d:Labug;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Ljcp;
    .locals 6

    .line 1
    iget-object v0, p0, Ljcq;->a:Labug;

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
    iget-object v0, p0, Ljcq;->b:Labug;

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
    check-cast v2, Lacwc;

    .line 17
    .line 18
    iget-object v0, p0, Ljcq;->d:Labug;

    .line 19
    .line 20
    check-cast v0, Lgwm;

    .line 21
    .line 22
    iget-object v3, p0, Ljcq;->c:Labug;

    .line 23
    .line 24
    invoke-virtual {v0}, Lgwm;->a()Lguw;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    invoke-static {}, Lppx;->a()Lqhw;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    new-instance v0, Ljcp;

    .line 33
    .line 34
    invoke-direct/range {v0 .. v5}, Ljcp;-><init>(Landroid/content/Context;Lacwc;Lactd;Lguw;Lqhw;)V

    .line 35
    .line 36
    .line 37
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljcq;->a()Ljcp;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
