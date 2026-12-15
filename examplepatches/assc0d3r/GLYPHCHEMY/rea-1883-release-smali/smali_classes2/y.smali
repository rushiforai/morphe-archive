.class final Ly;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loo;


# instance fields
.field final synthetic a:Lac;


# direct methods
.method public constructor <init>(Lac;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ly;->a:Lac;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p0, p0, Ly;->a:Lac;

    .line 4
    .line 5
    iget-object p1, p0, Lac;->D:Lak;

    .line 6
    .line 7
    instance-of v0, p1, Lns;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Lns;->fz()Lnr;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lac;->E()Laf;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    iget-object p0, p0, Lmr;->g:Lnr;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method
