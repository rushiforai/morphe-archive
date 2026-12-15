.class public final Lacum;
.super Lacue;
.source "PG"

# interfaces
.implements Ljava/util/RandomAccess;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lacum;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lacum;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Lacue;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, [B

    .line 8
    .line 9
    array-length p0, p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    check-cast p0, [I

    .line 12
    .line 13
    array-length p0, p0

    .line 14
    :goto_0
    return p0
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    instance-of v0, p1, Ljava/lang/Byte;

    .line 7
    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    check-cast p1, Ljava/lang/Number;

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/Number;->byteValue()B

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 17
    .line 18
    const-string v0, "<this>"

    .line 19
    .line 20
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    check-cast p0, [B

    .line 24
    .line 25
    invoke-static {p0, p1}, Lacsp;->m([BB)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-ltz p0, :cond_1

    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    instance-of v0, p1, Ljava/lang/Integer;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    check-cast p1, Ljava/lang/Number;

    .line 38
    .line 39
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, [I

    .line 46
    .line 47
    invoke-static {p0, p1}, Lacsp;->v([II)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    :cond_1
    :goto_0
    return v1
.end method

.method public final synthetic get(I)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, [B

    .line 8
    .line 9
    aget-byte p0, p0, p1

    .line 10
    .line 11
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    check-cast p0, [I

    .line 17
    .line 18
    aget p0, p0, p1

    .line 19
    .line 20
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    return-object p0
.end method

.method public final indexOf(Ljava/lang/Object;)I
    .locals 2

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    instance-of v0, p1, Ljava/lang/Byte;

    .line 7
    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    check-cast p1, Ljava/lang/Number;

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/Number;->byteValue()B

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, [B

    .line 19
    .line 20
    invoke-static {p0, p1}, Lacsp;->m([BB)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    instance-of v0, p1, Ljava/lang/Integer;

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    check-cast p1, Ljava/lang/Number;

    .line 30
    .line 31
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, [I

    .line 38
    .line 39
    invoke-static {p0, p1}, Lacsp;->n([II)I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    :cond_1
    :goto_0
    return v1
.end method

.method public final isEmpty()Z
    .locals 3

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast p0, [B

    .line 10
    .line 11
    array-length p0, p0

    .line 12
    if-nez p0, :cond_1

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    check-cast p0, [I

    .line 16
    .line 17
    array-length p0, p0

    .line 18
    if-eqz p0, :cond_2

    .line 19
    .line 20
    :cond_1
    move v1, v2

    .line 21
    :cond_2
    :goto_0
    return v1
.end method

.method public final lastIndexOf(Ljava/lang/Object;)I
    .locals 4

    .line 1
    iget v0, p0, Lacum;->$cid:I

    .line 2
    .line 3
    const-string v1, "<this>"

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    instance-of v0, p1, Ljava/lang/Byte;

    .line 9
    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    check-cast p1, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Number;->byteValue()B

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    check-cast p0, [B

    .line 24
    .line 25
    array-length v0, p0

    .line 26
    add-int/2addr v0, v2

    .line 27
    if-ltz v0, :cond_2

    .line 28
    .line 29
    :goto_0
    add-int/lit8 v1, v0, -0x1

    .line 30
    .line 31
    aget-byte v3, p0, v0

    .line 32
    .line 33
    if-eq p1, v3, :cond_1

    .line 34
    .line 35
    if-ltz v1, :cond_2

    .line 36
    .line 37
    move v0, v1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    instance-of v0, p1, Ljava/lang/Integer;

    .line 40
    .line 41
    if-eqz v0, :cond_2

    .line 42
    .line 43
    check-cast p1, Ljava/lang/Number;

    .line 44
    .line 45
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    iget-object p0, p0, Lacum;->a:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    check-cast p0, [I

    .line 55
    .line 56
    array-length v0, p0

    .line 57
    add-int/2addr v0, v2

    .line 58
    if-ltz v0, :cond_2

    .line 59
    .line 60
    :goto_1
    add-int/lit8 v1, v0, -0x1

    .line 61
    .line 62
    aget v3, p0, v0

    .line 63
    .line 64
    if-eq p1, v3, :cond_1

    .line 65
    .line 66
    if-ltz v1, :cond_2

    .line 67
    .line 68
    move v0, v1

    .line 69
    goto :goto_1

    .line 70
    :cond_1
    move v2, v0

    .line 71
    :cond_2
    return v2
.end method
