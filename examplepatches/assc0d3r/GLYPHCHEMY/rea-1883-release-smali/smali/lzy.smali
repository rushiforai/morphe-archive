.class final Llzy;
.super Lllh;
.source "PG"


# instance fields
.field final synthetic a:Llzn;

.field final synthetic b:Llhc;


# direct methods
.method public constructor <init>(Llhc;Llzn;)V
    .locals 0

    .line 1
    iput-object p1, p0, Llzy;->b:Llhc;

    .line 2
    .line 3
    iput-object p2, p0, Llzy;->a:Llzn;

    .line 4
    .line 5
    invoke-direct {p0}, Lllh;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final b(Lcom/google/android/gms/common/api/Status;)V
    .locals 2

    .line 1
    iget v0, p1, Lcom/google/android/gms/common/api/Status;->f:I

    .line 2
    .line 3
    iget-object v1, p0, Llzy;->b:Llhc;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Llzy;->a:Llzn;

    .line 8
    .line 9
    new-instance p1, Llut;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p1, p0, v0}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, p1}, Llhc;->l(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p0, Lljf;

    .line 20
    .line 21
    invoke-direct {p0, p1}, Lljf;-><init>(Lcom/google/android/gms/common/api/Status;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, p0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-void
.end method
