.class public final Lmed;
.super Lmeb;
.source "PG"


# instance fields
.field final synthetic a:Llhc;


# direct methods
.method public constructor <init>(Llhc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmed;->a:Llhc;

    .line 2
    .line 3
    invoke-direct {p0}, Lmeb;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final b(Lcom/google/android/gms/common/api/Status;[B)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmed;->a:Llhc;

    .line 2
    .line 3
    invoke-static {p1, p2, p0}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lcom/google/android/gms/common/api/Status;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iget-object p0, p0, Lmed;->a:Llhc;

    .line 3
    .line 4
    invoke-static {p1, v0, p0}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    new-instance v0, Lmdi;

    .line 2
    .line 3
    invoke-direct {v0}, Lmdi;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lmed;->a:Llhc;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
