.class public final Lnsd;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Lnsc;

.field public final b:Ljava/lang/String;

.field public final c:I

.field public final d:I


# direct methods
.method public constructor <init>(Lnsc;Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnsd;->a:Lnsc;

    .line 5
    .line 6
    iput-object p2, p0, Lnsd;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput p3, p0, Lnsd;->c:I

    .line 9
    .line 10
    iput p4, p0, Lnsd;->d:I

    .line 11
    .line 12
    return-void
.end method

.method public static a(Landroid/content/Context;I)Lnsd;
    .locals 2

    .line 1
    invoke-static {}, Lnsd;->r()Lzye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lnsc;->a:Lnsc;

    .line 6
    .line 7
    iput-object v1, v0, Lzye;->e:Ljava/lang/Object;

    .line 8
    .line 9
    const v1, 0x7f0803bf

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lzye;->f(I)V

    .line 13
    .line 14
    .line 15
    const v1, 0x7f140507

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {v0, p0}, Lzye;->g(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, p1}, Lzye;->h(I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lzye;->e()Lnsd;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public static r()Lzye;
    .locals 2

    .line 1
    new-instance v0, Lzye;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lnsc;->a:Lnsc;

    .line 7
    .line 8
    iput-object v1, v0, Lzye;->e:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Lzye;->h(I)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lnsd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnsd;

    .line 7
    .line 8
    iget v0, p0, Lnsd;->c:I

    .line 9
    .line 10
    iget v2, p1, Lnsd;->c:I

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget v0, p0, Lnsd;->d:I

    .line 15
    .line 16
    iget v2, p1, Lnsd;->d:I

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget-object v0, p0, Lnsd;->a:Lnsc;

    .line 21
    .line 22
    iget-object v2, p1, Lnsd;->a:Lnsc;

    .line 23
    .line 24
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    iget-object p0, p0, Lnsd;->b:Ljava/lang/String;

    .line 31
    .line 32
    iget-object p1, p1, Lnsd;->b:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget v0, p0, Lnsd;->c:I

    .line 2
    .line 3
    iget v1, p0, Lnsd;->d:I

    .line 4
    .line 5
    iget-object v2, p0, Lnsd;->a:Lnsc;

    .line 6
    .line 7
    iget-object p0, p0, Lnsd;->b:Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v0, v1, v2, p0}, La;->ab(IILjava/lang/Object;Ljava/lang/Object;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lnsd;->a:Lnsc;

    .line 2
    .line 3
    iget-object v1, p0, Lnsd;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Lnsd;->c:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x4

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x2

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    iget p0, p0, Lnsd;->d:I

    .line 18
    .line 19
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    const/4 v2, 0x0

    .line 24
    aput-object v0, v3, v2

    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    aput-object v1, v3, v0

    .line 28
    .line 29
    const/4 v0, 0x3

    .line 30
    aput-object p0, v3, v0

    .line 31
    .line 32
    const-string p0, "cardType;errorMessage;errorImageResId;paddingBottom"

    .line 33
    .line 34
    const-string v0, ";"

    .line 35
    .line 36
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    const-string v1, "nsd["

    .line 43
    .line 44
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    array-length v1, p0

    .line 48
    if-ge v2, v1, :cond_1

    .line 49
    .line 50
    aget-object v4, p0, v2

    .line 51
    .line 52
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const/16 v4, 0x3d

    .line 56
    .line 57
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    aget-object v4, v3, v2

    .line 61
    .line 62
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    add-int/lit8 v1, v1, -0x1

    .line 66
    .line 67
    if-eq v2, v1, :cond_0

    .line 68
    .line 69
    const-string v1, ", "

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    const/16 p0, 0x5d

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0
.end method
