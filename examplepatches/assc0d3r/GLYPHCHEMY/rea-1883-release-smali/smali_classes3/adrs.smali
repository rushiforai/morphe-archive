.class public final Ladrs;
.super Ladzq;
.source "PG"


# instance fields
.field final synthetic a:Ladrt;


# direct methods
.method public constructor <init>(Laeao;Ladrt;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ladrs;->a:Ladrt;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Ladzq;-><init>(Laeao;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Ladrs;->a:Ladrt;

    .line 2
    .line 3
    iget-object v0, v0, Ladrt;->a:Ladtx;

    .line 4
    .line 5
    invoke-virtual {v0}, Ladtx;->close()V

    .line 6
    .line 7
    .line 8
    invoke-super {p0}, Ladzq;->close()V

    .line 9
    .line 10
    .line 11
    return-void
.end method
