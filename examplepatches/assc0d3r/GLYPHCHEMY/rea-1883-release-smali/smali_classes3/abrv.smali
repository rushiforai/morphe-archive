.class public final Labrv;
.super Labqz;
.source "PG"


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 2

    .line 1
    const/16 p0, -0x80

    .line 2
    .line 3
    const/16 v0, 0xff

    .line 4
    .line 5
    const-string v1, "a byte"

    .line 6
    .line 7
    invoke-static {p1, v1, p0, v0}, Labsf;->b(Labre;Ljava/lang/String;II)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    int-to-byte p0, p0

    .line 12
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final bridge synthetic b(Labrh;Ljava/lang/Object;)V
    .locals 2

    .line 1
    check-cast p2, Ljava/lang/Byte;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p2}, Ljava/lang/Number;->byteValue()B

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    and-int/lit16 p0, p0, 0xff

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-virtual {p1, v0, v1}, Labrh;->f(J)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 17
    .line 18
    const-string p1, "Required value was null."

    .line 19
    .line 20
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "JsonAdapter(Byte)"

    .line 2
    .line 3
    return-object p0
.end method
