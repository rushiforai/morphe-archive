.class final Lfek;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvw;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lfem;


# direct methods
.method public constructor <init>(Lfem;I)V
    .locals 0

    .line 12
    iput p2, p0, Lfek;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfek;->a:Lfem;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfem;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lfek;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfek;->a:Lfem;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lfem;I[C)V
    .locals 0

    .line 13
    iput p2, p0, Lfek;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfek;->a:Lfem;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 2

    .line 1
    iget v0, p0, Lfek;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    invoke-static {}, Lskm;->j()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lfek;->a:Lfem;

    .line 15
    .line 16
    iget-boolean p0, p0, Lfem;->k:Z

    .line 17
    .line 18
    if-nez p0, :cond_2

    .line 19
    .line 20
    :cond_0
    const/4 v1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    iget-object p0, p0, Lfek;->a:Lfem;

    .line 23
    .line 24
    iget-boolean v1, p0, Lfem;->k:Z

    .line 25
    .line 26
    :cond_2
    :goto_0
    return v1
.end method

.method public final synthetic d()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final gi(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 1

    .line 1
    iget p0, p0, Lfek;->$cid:I

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    const/4 v0, 0x1

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    if-nez p2, :cond_2

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    if-nez p2, :cond_2

    .line 13
    .line 14
    :cond_1
    :goto_0
    move p1, v0

    .line 15
    :cond_2
    return p1
.end method

.method public final synthetic gj()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
