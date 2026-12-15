.class abstract Lwzc;
.super Lwze;
.source "PG"


# instance fields
.field private transient b:Lxaf;

.field private transient c:Lxaf;

.field private transient d:Lwyn;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lwze;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public abstract a()Lxfo;
.end method

.method public final d()Lwyn;
    .locals 1

    .line 1
    iget-object v0, p0, Lwzc;->d:Lwyn;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwzm;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwzm;-><init>(Lwze;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwzc;->d:Lwyn;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final bridge synthetic entrySet()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwzc;->js()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final f()Lxaf;
    .locals 1

    .line 1
    iget-object v0, p0, Lwzc;->c:Lxaf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwzi;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwzi;-><init>(Lwze;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwzc;->c:Lxaf;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final js()Lxaf;
    .locals 1

    .line 1
    iget-object v0, p0, Lwzc;->b:Lxaf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwzb;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwzb;-><init>(Lwzc;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwzc;->b:Lxaf;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final bridge synthetic keySet()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwzc;->f()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic values()Ljava/util/Collection;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwzc;->d()Lwyn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public writeReplace()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-super {p0}, Lwze;->writeReplace()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
