.class public final Lzzr;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(I)I
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/16 v0, 0x9

    .line 4
    .line 5
    if-gt p0, v0, :cond_0

    .line 6
    .line 7
    add-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/16 v0, 0xb

    .line 11
    .line 12
    if-eq p0, v0, :cond_1

    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/16 p0, 0xc

    .line 17
    .line 18
    :goto_0
    return p0
.end method

.method public static final b(CLjava/lang/StringBuilder;I)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge v0, p2, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public static final c(Ljava/lang/String;Ljava/lang/StringBuilder;I)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sub-int/2addr p2, v0

    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-gt v0, p2, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    invoke-virtual {p1, p0, v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public static final d(CLjava/lang/StringBuilder;I)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge v0, p2, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public static final e(Ljava/lang/String;Ljava/lang/StringBuilder;I)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sub-int/2addr p2, v0

    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-gt v0, p2, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    invoke-virtual {p1, p0, v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public static final f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p3}, Lzzr;->d(CLjava/lang/StringBuilder;I)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p2, p3}, Lzzr;->b(CLjava/lang/StringBuilder;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static final g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V
    .locals 0

    .line 1
    invoke-static {p0, p2, p4}, Lzzr;->e(Ljava/lang/String;Ljava/lang/StringBuilder;I)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1, p3, p4}, Lzzr;->c(Ljava/lang/String;Ljava/lang/StringBuilder;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static final h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p3}, Lzzr;->e(Ljava/lang/String;Ljava/lang/StringBuilder;I)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p2, p3}, Lzzr;->c(Ljava/lang/String;Ljava/lang/StringBuilder;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static final i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V
    .locals 0

    .line 1
    invoke-static {p0, p2, p4}, Lzzr;->d(CLjava/lang/StringBuilder;I)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1, p3, p4}, Lzzr;->b(CLjava/lang/StringBuilder;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static final j(Ljava/util/concurrent/atomic/AtomicInteger;I)I
    .locals 2

    .line 1
    :goto_0
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    and-int v1, v0, p1

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_1

    .line 11
    :cond_0
    or-int v1, v0, p1

    .line 12
    .line 13
    invoke-virtual {p0, v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    move p0, v1

    .line 20
    :goto_1
    return p0

    .line 21
    :cond_1
    goto :goto_0
.end method
