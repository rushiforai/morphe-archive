.class final Lacin;
.super Lacbd;
.source "PG"


# instance fields
.field final synthetic f:Lacio;

.field private final g:Lacav;


# direct methods
.method public constructor <init>(Lacio;Lacav;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacin;->f:Lacio;

    .line 5
    .line 6
    invoke-direct {p0}, Lacbd;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string p1, "helper"

    .line 10
    .line 11
    invoke-static {p2, p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lacav;

    .line 16
    .line 17
    iput-object p1, p0, Lacin;->g:Lacav;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(Lacaz;)Lacdg;
    .locals 2

    .line 1
    iget-object p1, p0, Lacin;->g:Lacav;

    .line 2
    .line 3
    iget-object p0, p0, Lacin;->f:Lacio;

    .line 4
    .line 5
    iget-object v0, p0, Lacio;->a:Labzl;

    .line 6
    .line 7
    iget-object v1, p0, Lacio;->b:Lacbb;

    .line 8
    .line 9
    invoke-virtual {p1, v0, v1}, Lacav;->f(Labzl;Lacbb;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lacio;->c:Lacdg;

    .line 13
    .line 14
    return-object p0
.end method

.method public final b(Lacdg;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lacin;->g:Lacav;

    .line 2
    .line 3
    iget-object p0, p0, Lacin;->f:Lacio;

    .line 4
    .line 5
    iget-object v0, p0, Lacio;->a:Labzl;

    .line 6
    .line 7
    iget-object p0, p0, Lacio;->b:Lacbb;

    .line 8
    .line 9
    invoke-virtual {p1, v0, p0}, Lacav;->f(Labzl;Lacbb;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method
