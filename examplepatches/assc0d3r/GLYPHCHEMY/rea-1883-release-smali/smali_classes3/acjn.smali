.class final Lacjn;
.super Lacip;
.source "PG"


# instance fields
.field final synthetic a:Lachb;

.field final synthetic b:Lacjo;


# direct methods
.method public constructor <init>(Lacjo;Lachb;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lacjn;->a:Lachb;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lacjn;->b:Lacjo;

    .line 7
    .line 8
    invoke-direct {p0}, Lacip;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final m(Lachd;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacjn;->b:Lacjo;

    .line 2
    .line 3
    iget-object v0, v0, Lacjo;->a:Lacgr;

    .line 4
    .line 5
    invoke-virtual {v0}, Lacgr;->b()V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lacjm;

    .line 9
    .line 10
    invoke-direct {v0, p0, p1}, Lacjm;-><init>(Lacjn;Lachd;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lacjn;->a:Lachb;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Lachb;->m(Lachd;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method protected final p()Lachb;
    .locals 0

    .line 1
    iget-object p0, p0, Lacjn;->a:Lachb;

    .line 2
    .line 3
    return-object p0
.end method
