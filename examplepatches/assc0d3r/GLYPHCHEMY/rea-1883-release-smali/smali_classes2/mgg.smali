.class public final Lmgg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgu;


# instance fields
.field public final a:Lmgf;

.field public final b:Lmgy;


# direct methods
.method public constructor <init>(Lmgf;Lmgy;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmgg;->a:Lmgf;

    .line 5
    .line 6
    iput-object p2, p0, Lmgg;->b:Lmgy;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method

.method public final b(Lmgt;)V
    .locals 2

    .line 1
    new-instance v0, Llxj;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p0, p1, v1}, Llxj;-><init>(Lmgg;Lmgt;I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 8
    .line 9
    .line 10
    return-void
.end method
