.class public final Llpn;
.super Llpg;
.source "PG"


# instance fields
.field final synthetic a:Llhc;


# direct methods
.method public constructor <init>(Llpq;Llhc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Llpn;->a:Llhc;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Llpg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(Lcom/google/android/gms/common/api/Status;Llpb;)V
    .locals 0

    .line 1
    iget-object p0, p0, Llpn;->a:Llhc;

    .line 2
    .line 3
    invoke-static {p1, p2, p0}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
