.class final Llks;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgm;


# instance fields
.field final synthetic a:Llhc;

.field final synthetic b:Lrig;


# direct methods
.method public constructor <init>(Lrig;Llhc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Llks;->a:Llhc;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llks;->b:Lrig;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lmgt;)V
    .locals 0

    .line 1
    iget-object p1, p0, Llks;->b:Lrig;

    .line 2
    .line 3
    iget-object p1, p1, Lrig;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Llks;->a:Llhc;

    .line 6
    .line 7
    invoke-interface {p1, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    return-void
.end method
