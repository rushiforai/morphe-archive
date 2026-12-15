.class final Lnmm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvx;


# instance fields
.field final synthetic a:Lbvz;

.field final synthetic b:Lnml;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 12
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lnmo;Lbvz;Lnml;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lnmm;->a:Lbvz;

    .line 2
    .line 3
    iput-object p3, p0, Lnmm;->b:Lnml;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final b(Lbvz;F)V
    .locals 1

    .line 1
    iget-object p2, p0, Lnmm;->a:Lbvz;

    .line 2
    .line 3
    iget-object v0, p0, Lnmm;->b:Lnml;

    .line 4
    .line 5
    invoke-virtual {p2, v0}, Lbvz;->l(Lbvw;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1, p0}, Lbvz;->f(Lbvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
