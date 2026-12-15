.class public final Lyj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/List;


# instance fields
.field public final b:I


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Lyj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lyj;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const/16 v2, 0x8

    .line 8
    .line 9
    new-array v3, v2, [Lyj;

    .line 10
    .line 11
    aput-object v0, v3, v1

    .line 12
    .line 13
    new-instance v0, Lyj;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-direct {v0, v1}, Lyj;-><init>(I)V

    .line 17
    .line 18
    .line 19
    aput-object v0, v3, v1

    .line 20
    .line 21
    new-instance v0, Lyj;

    .line 22
    .line 23
    const/4 v1, 0x6

    .line 24
    invoke-direct {v0, v1}, Lyj;-><init>(I)V

    .line 25
    .line 26
    .line 27
    const/4 v4, 0x2

    .line 28
    aput-object v0, v3, v4

    .line 29
    .line 30
    new-instance v0, Lyj;

    .line 31
    .line 32
    const/4 v5, 0x5

    .line 33
    invoke-direct {v0, v5}, Lyj;-><init>(I)V

    .line 34
    .line 35
    .line 36
    const/4 v6, 0x3

    .line 37
    aput-object v0, v3, v6

    .line 38
    .line 39
    new-instance v0, Lyj;

    .line 40
    .line 41
    invoke-direct {v0, v4}, Lyj;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const/4 v4, 0x4

    .line 45
    aput-object v0, v3, v4

    .line 46
    .line 47
    new-instance v0, Lyj;

    .line 48
    .line 49
    invoke-direct {v0, v6}, Lyj;-><init>(I)V

    .line 50
    .line 51
    .line 52
    aput-object v0, v3, v5

    .line 53
    .line 54
    new-instance v0, Lyj;

    .line 55
    .line 56
    invoke-direct {v0, v2}, Lyj;-><init>(I)V

    .line 57
    .line 58
    .line 59
    aput-object v0, v3, v1

    .line 60
    .line 61
    new-instance v0, Lyj;

    .line 62
    .line 63
    const/4 v1, 0x7

    .line 64
    invoke-direct {v0, v1}, Lyj;-><init>(I)V

    .line 65
    .line 66
    .line 67
    aput-object v0, v3, v1

    .line 68
    .line 69
    invoke-static {v3}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sput-object v0, Lyj;->a:Ljava/util/List;

    .line 74
    .line 75
    return-void
.end method

.method private synthetic constructor <init>(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lyj;->b:I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lyj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lyj;->b:I

    .line 6
    .line 7
    check-cast p1, Lyj;

    .line 8
    .line 9
    iget p1, p1, Lyj;->b:I

    .line 10
    .line 11
    if-ne p0, p1, :cond_0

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

.method public final hashCode()I
    .locals 0

    .line 1
    iget p0, p0, Lyj;->b:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "AwbMode(value="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget p0, p0, Lyj;->b:I

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x29

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
