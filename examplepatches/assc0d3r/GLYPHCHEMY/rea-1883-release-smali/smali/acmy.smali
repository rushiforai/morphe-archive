.class final Lacmy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacnb;


# instance fields
.field final synthetic a:I


# direct methods
.method public constructor <init>(Lacnk;I)V
    .locals 0

    .line 1
    iput p2, p0, Lacmy;->a:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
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
    .locals 0

    .line 1
    iget-object p1, p1, Lacni;->a:Lachb;

    .line 2
    .line 3
    iget p0, p0, Lacmy;->a:I

    .line 4
    .line 5
    invoke-interface {p1, p0}, Lachb;->g(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
