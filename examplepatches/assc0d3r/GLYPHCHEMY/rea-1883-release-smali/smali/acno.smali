.class public final Lacno;
.super Lacit;
.source "PG"


# instance fields
.field public final c:Lacnm;


# direct methods
.method public constructor <init>(Laccq;Lacnm;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lacit;-><init>(Laccq;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lacno;->c:Lacnm;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lacit;->b:Laccq;

    .line 2
    .line 3
    invoke-virtual {v0}, Laccq;->c()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lacno;->c:Lacnm;

    .line 7
    .line 8
    invoke-interface {p0}, Lacnm;->a()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final d(Lzws;)V
    .locals 1

    .line 1
    new-instance v0, Lacnn;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lacnn;-><init>(Lacno;Lzws;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lacit;->b:Laccq;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Laccq;->d(Lzws;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
