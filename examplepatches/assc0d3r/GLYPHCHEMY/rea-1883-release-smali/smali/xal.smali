.class final Lxal;
.super Lwzg;
.source "PG"


# instance fields
.field final synthetic a:Lxan;


# direct methods
.method public constructor <init>(Lxan;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxal;->a:Lxan;

    .line 5
    .line 6
    invoke-direct {p0}, Lwzg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Lwze;
    .locals 0

    .line 1
    iget-object p0, p0, Lxal;->a:Lxan;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Lwyx;
    .locals 1

    .line 1
    new-instance v0, Lxak;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lxak;-><init>(Lxal;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final bridge synthetic iterator()Ljava/util/Iterator;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lxal;->k()Lxfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final k()Lxfo;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwyn;->g()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public writeReplace()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-super {p0}, Lwzg;->writeReplace()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
