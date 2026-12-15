.class public final Lykj;
.super Lyds;
.source "PG"


# instance fields
.field public final a:Lzzx;


# direct methods
.method public constructor <init>(Lzzx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lyds;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lykj;->a:Lzzx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lykj;->a:Lzzx;

    .line 2
    .line 3
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v0, Lydv;->d:Lydv;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lykj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lykj;

    .line 7
    .line 8
    iget-object p1, p1, Lykj;->a:Lzzx;

    .line 9
    .line 10
    iget-object p0, p0, Lykj;->a:Lzzx;

    .line 11
    .line 12
    iget-object v0, p1, Lzzx;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v2, p0, Lzzx;->b:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-virtual {v2, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v2, p1, Lzzx;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object p1, p1, Lzzx;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Laawg;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Laawg;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-eqz p0, :cond_0

    .line 45
    .line 46
    const/4 v1, 0x1

    .line 47
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-object p0, p0, Lykj;->a:Lzzx;

    .line 2
    .line 3
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v1, p0, Lzzx;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v2, 0x3

    .line 10
    new-array v2, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v0, v2, v3

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    aput-object v1, v2, v0

    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    aput-object p0, v2, v0

    .line 20
    .line 21
    invoke-static {v2}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object p0, p0, Lykj;->a:Lzzx;

    .line 2
    .line 3
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object v0, v1, v2

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    aput-object p0, v1, v0

    .line 15
    .line 16
    const-string p0, "(typeUrl=%s, outputPrefixType=%s)"

    .line 17
    .line 18
    invoke-static {p0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
