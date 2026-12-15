.class final Liqg;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Liqh;


# direct methods
.method public constructor <init>(Liqh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liqg;->a:Liqh;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqg;->a:Liqh;

    .line 2
    .line 3
    iget-object p0, p0, Liqh;->a:Liqf;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Liqf;->d:Liqo;

    .line 8
    .line 9
    iput-object p2, p1, Liqo;->h:Lmsa;

    .line 10
    .line 11
    invoke-virtual {p1}, Liqo;->d()Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Liqf;->e()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method
