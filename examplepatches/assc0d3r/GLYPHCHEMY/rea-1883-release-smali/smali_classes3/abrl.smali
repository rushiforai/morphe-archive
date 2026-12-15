.class public final Labrl;
.super Lacui;
.source "PG"


# instance fields
.field final synthetic a:Labro;


# direct methods
.method public constructor <init>(Labro;)V
    .locals 0

    .line 1
    iput-object p1, p0, Labrl;->a:Labro;

    .line 2
    .line 3
    invoke-direct {p0}, Lacui;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Labrl;->a:Labro;

    .line 2
    .line 3
    iget p0, p0, Labro;->b:I

    .line 4
    .line 5
    return p0
.end method

.method public final add(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    new-instance p0, Lactj;

    .line 2
    .line 3
    const-string p1, "An operation is not implemented."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Lactj;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final clear()V
    .locals 0

    .line 1
    iget-object p0, p0, Labrl;->a:Labro;

    .line 2
    .line 3
    invoke-virtual {p0}, Labro;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Labrl;->a:Labro;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Labro;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final iterator()Ljava/util/Iterator;
    .locals 1

    .line 1
    new-instance v0, Labrk;

    .line 2
    .line 3
    iget-object p0, p0, Labrl;->a:Labro;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Labrm;-><init>(Labro;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final remove(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Labrl;->a:Labro;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Labro;->e(Ljava/lang/Object;)Labrn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
