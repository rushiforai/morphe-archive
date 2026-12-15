.class public final enum Lnwk;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lnwk;

.field public static final enum b:Lnwk;

.field private static final synthetic i:[Lnwk;


# instance fields
.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:I

.field public final g:I

.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 11

    .line 1
    new-instance v0, Lnwk;

    .line 2
    .line 3
    const v7, 0x7f0e00d2

    .line 4
    .line 5
    .line 6
    const v8, 0x7f0e00d0

    .line 7
    .line 8
    .line 9
    const-string v1, "FLEXBOX"

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    const v3, 0x7f0e007c

    .line 13
    .line 14
    .line 15
    const v4, 0x7f0e00c8

    .line 16
    .line 17
    .line 18
    const v5, 0x7f0e00cd

    .line 19
    .line 20
    .line 21
    const v6, 0x7f0e00c0

    .line 22
    .line 23
    .line 24
    invoke-direct/range {v0 .. v8}, Lnwk;-><init>(Ljava/lang/String;IIIIIII)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lnwk;->a:Lnwk;

    .line 28
    .line 29
    const/4 v1, 0x2

    .line 30
    new-array v1, v1, [Lnwk;

    .line 31
    .line 32
    aput-object v0, v1, v2

    .line 33
    .line 34
    new-instance v2, Lnwk;

    .line 35
    .line 36
    const v9, 0x7f0e00d3

    .line 37
    .line 38
    .line 39
    const v10, 0x7f0e00cf

    .line 40
    .line 41
    .line 42
    const-string v3, "TABLET"

    .line 43
    .line 44
    const/4 v4, 0x1

    .line 45
    const v5, 0x7f0e007d

    .line 46
    .line 47
    .line 48
    const v6, 0x7f0e00ca

    .line 49
    .line 50
    .line 51
    const v7, 0x7f0e00ce

    .line 52
    .line 53
    .line 54
    const v8, 0x7f0e00c2

    .line 55
    .line 56
    .line 57
    invoke-direct/range {v2 .. v10}, Lnwk;-><init>(Ljava/lang/String;IIIIIII)V

    .line 58
    .line 59
    .line 60
    sput-object v2, Lnwk;->b:Lnwk;

    .line 61
    .line 62
    const/4 v0, 0x1

    .line 63
    aput-object v2, v1, v0

    .line 64
    .line 65
    sput-object v1, Lnwk;->i:[Lnwk;

    .line 66
    .line 67
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IIIIIII)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lnwk;->c:I

    .line 5
    .line 6
    iput p4, p0, Lnwk;->d:I

    .line 7
    .line 8
    iput p5, p0, Lnwk;->e:I

    .line 9
    .line 10
    iput p6, p0, Lnwk;->f:I

    .line 11
    .line 12
    iput p7, p0, Lnwk;->g:I

    .line 13
    .line 14
    iput p8, p0, Lnwk;->h:I

    .line 15
    .line 16
    return-void
.end method

.method public static values()[Lnwk;
    .locals 1

    .line 1
    sget-object v0, Lnwk;->i:[Lnwk;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnwk;

    .line 8
    .line 9
    return-object v0
.end method
