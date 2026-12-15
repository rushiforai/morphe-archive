.class public final Lyzv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyzo;


# static fields
.field public static final a:Lyzv;

.field private static final b:Lyzn;

.field private static final c:[B


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lyzv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lyzv;->a:Lyzv;

    .line 7
    .line 8
    sget-object v0, Lyzn;->a:Lyzn;

    .line 9
    .line 10
    sput-object v0, Lyzv;->b:Lyzn;

    .line 11
    .line 12
    const/4 v0, 0x2

    .line 13
    new-array v0, v0, [B

    .line 14
    .line 15
    fill-array-data v0, :array_0

    .line 16
    .line 17
    .line 18
    sput-object v0, Lyzv;->c:[B

    .line 19
    .line 20
    return-void

    .line 21
    :array_0
    .array-data 1
        -0x1t
        -0x28t
    .end array-data
.end method

.method public static final c(Ljava/io/InputStream;)S
    .locals 4

    .line 1
    sget-object v0, Lyzv;->b:Lyzn;

    .line 2
    .line 3
    const-string v1, "byteOrder"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-static {p0}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-virtual {v0}, Lyzn;->ordinal()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    if-ne v0, v2, :cond_0

    .line 24
    .line 25
    move v3, v1

    .line 26
    move v1, p0

    .line 27
    move p0, v3

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    new-instance p0, Lacti;

    .line 30
    .line 31
    invoke-direct {p0}, Lacti;-><init>()V

    .line 32
    .line 33
    .line 34
    throw p0

    .line 35
    :cond_1
    :goto_0
    shl-int/lit8 v1, v1, 0x8

    .line 36
    .line 37
    or-int/2addr v1, p0

    .line 38
    int-to-short p0, v1

    .line 39
    int-to-char v0, p0

    .line 40
    const/high16 v1, -0x80000000

    .line 41
    .line 42
    xor-int/2addr v1, v0

    .line 43
    const v2, -0x7ffffffe

    .line 44
    .line 45
    .line 46
    invoke-static {v1, v2}, Ljava/lang/Integer;->compare(II)I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-ltz v1, :cond_2

    .line 51
    .line 52
    return p0

    .line 53
    :cond_2
    new-instance p0, Ljava/io/IOException;

    .line 54
    .line 55
    invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    new-instance v1, Ljava/lang/StringBuilder;

    .line 60
    .line 61
    const-string v2, "JPEG segment length="

    .line 62
    .line 63
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    const-string v0, " is invalid"

    .line 70
    .line 71
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method

.method public final b([B)Z
    .locals 0

    .line 1
    const-string p0, "byteArray"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Lyzv;->c:[B

    .line 7
    .line 8
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method
