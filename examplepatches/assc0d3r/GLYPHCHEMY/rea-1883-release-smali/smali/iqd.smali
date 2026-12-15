.class final Liqd;
.super Lmvl;
.source "PG"


# instance fields
.field final synthetic a:Liqf;


# direct methods
.method public constructor <init>(Liqf;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liqd;->a:Liqf;

    .line 5
    .line 6
    invoke-direct {p0}, Lmvl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqd;->a:Liqf;

    .line 2
    .line 3
    iget-object p0, p0, Liqf;->C:Lity;

    .line 4
    .line 5
    invoke-virtual {p0}, Lity;->a()V

    .line 6
    .line 7
    .line 8
    return-void
.end method
