.class public final enum Lzil;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# annotations
.annotation runtime Ljava/lang/Deprecated;
.end annotation


# static fields
.field public static final enum a:Lzil;

.field public static final enum b:Lzil;

.field public static final enum c:Lzil;

.field private static final synthetic e:[Lzil;


# instance fields
.field public final d:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lzil;

    .line 2
    .line 3
    const-string v1, "UNUSED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lzil;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lzil;->a:Lzil;

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    new-array v4, v1, [Lzil;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lzil;

    .line 18
    .line 19
    const-string v2, "DECODING"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lzil;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lzil;->b:Lzil;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lzil;

    .line 30
    .line 31
    const-string v2, "UPDATING"

    .line 32
    .line 33
    invoke-direct {v0, v2, v5, v1}, Lzil;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lzil;->c:Lzil;

    .line 37
    .line 38
    aput-object v0, v4, v5

    .line 39
    .line 40
    sput-object v4, Lzil;->e:[Lzil;

    .line 41
    .line 42
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lzil;->d:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lzil;
    .locals 1

    .line 1
    sget-object v0, Lzil;->e:[Lzil;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lzil;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lzil;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lzil;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lzil;->d:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
