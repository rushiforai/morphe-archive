.class public final Lmaa;
.super Lllh;
.source "PG"


# instance fields
.field final synthetic a:Llhc;


# direct methods
.method public constructor <init>(Llut;Llhc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lmaa;->a:Llhc;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lllh;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(Lcom/google/android/gms/common/api/Status;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iget-object p0, p0, Lmaa;->a:Llhc;

    .line 3
    .line 4
    invoke-static {p1, v0, p0}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
