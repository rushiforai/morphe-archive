.class final Lwxy;
.super Lwvq;
.source "PG"


# instance fields
.field final a:Lwyg;

.field final b:Ljava/lang/Object;

.field c:I


# direct methods
.method public constructor <init>(Lwyg;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lwvq;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwxy;->a:Lwyg;

    .line 5
    .line 6
    iget-object p1, p1, Lwyg;->b:[Ljava/lang/Object;

    .line 7
    .line 8
    aget-object p1, p1, p2

    .line 9
    .line 10
    iput-object p1, p0, Lwxy;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput p2, p0, Lwxy;->c:I

    .line 13
    .line 14
    return-void
.end method

.method private final a()V
    .locals 3

    .line 1
    iget v0, p0, Lwxy;->c:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v1, p0, Lwxy;->a:Lwyg;

    .line 7
    .line 8
    iget v2, v1, Lwyg;->c:I

    .line 9
    .line 10
    if-ge v0, v2, :cond_0

    .line 11
    .line 12
    iget-object v2, p0, Lwxy;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v1, v1, Lwyg;->b:[Ljava/lang/Object;

    .line 15
    .line 16
    aget-object v0, v1, v0

    .line 17
    .line 18
    invoke-static {v2, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    :cond_0
    iget-object v0, p0, Lwxy;->a:Lwyg;

    .line 25
    .line 26
    iget-object v1, p0, Lwxy;->b:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lwyg;->e(Ljava/lang/Object;)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iput v0, p0, Lwxy;->c:I

    .line 33
    .line 34
    :cond_1
    return-void
.end method


# virtual methods
.method public final getKey()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lwxy;->b:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getValue()Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-direct {p0}, Lwxy;->a()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lwxy;->c:I

    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Lwxy;->a:Lwyg;

    .line 12
    .line 13
    iget-object p0, p0, Lwyg;->a:[Ljava/lang/Object;

    .line 14
    .line 15
    aget-object p0, p0, v0

    .line 16
    .line 17
    :goto_0
    return-object p0
.end method

.method public final setValue(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-direct {p0}, Lwxy;->a()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lwxy;->c:I

    .line 5
    .line 6
    iget-object v1, p0, Lwxy;->a:Lwyg;

    .line 7
    .line 8
    const/4 v2, -0x1

    .line 9
    if-ne v0, v2, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lwxy;->b:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-virtual {v1, p0, p1}, Lwyg;->l(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v2, v1, Lwyg;->a:[Ljava/lang/Object;

    .line 19
    .line 20
    aget-object v0, v2, v0

    .line 21
    .line 22
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_1

    .line 27
    .line 28
    iget p0, p0, Lwxy;->c:I

    .line 29
    .line 30
    invoke-virtual {v1, p0, p1}, Lwyg;->m(ILjava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    move-object p1, v0

    .line 34
    :cond_1
    :goto_0
    return-object p1
.end method
