.class final Lwzb;
.super Lwzg;
.source "PG"


# instance fields
.field final synthetic a:Lwzc;


# direct methods
.method public constructor <init>(Lwzc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwzb;->a:Lwzc;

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
    iget-object p0, p0, Lwzb;->a:Lwzc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final bridge synthetic iterator()Ljava/util/Iterator;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwzb;->k()Lxfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final k()Lxfo;
    .locals 0

    .line 1
    iget-object p0, p0, Lwzb;->a:Lwzc;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwzc;->a()Lxfo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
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
