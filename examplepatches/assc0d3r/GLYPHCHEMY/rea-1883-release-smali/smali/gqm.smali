.class public final Lgqm;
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
    iput-object p1, p0, Lgqm;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lmmr;
    .locals 4

    .line 1
    iget-object p0, p0, Lgqm;->a:Labug;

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
    move-result-object v0

    .line 13
    invoke-static {}, Lfad;->a()Lgkj;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-static {}, Lnqj;->c()Lycf;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    new-instance v3, Lmmr;

    .line 22
    .line 23
    invoke-direct {v3, p0, v0, v1, v2}, Lmmr;-><init>(Landroid/content/Context;Lqhw;Lgkj;Lycf;)V

    .line 24
    .line 25
    .line 26
    return-object v3
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lgqm;->a()Lmmr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
