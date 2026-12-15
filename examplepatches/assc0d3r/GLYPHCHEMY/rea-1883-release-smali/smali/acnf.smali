.class final Lacnf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacnb;


# instance fields
.field final synthetic a:Lacnk;


# direct methods
.method public constructor <init>(Lacnk;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacnf;->a:Lacnk;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lacni;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lacni;->a:Lachb;

    .line 2
    .line 3
    new-instance v1, Lacnh;

    .line 4
    .line 5
    iget-object p0, p0, Lacnf;->a:Lacnk;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1}, Lacnh;-><init>(Lacnk;Lacni;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Lachb;->m(Lachd;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
