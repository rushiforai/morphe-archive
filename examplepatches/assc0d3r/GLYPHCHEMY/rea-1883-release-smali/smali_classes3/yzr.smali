.class public final enum Lyzr;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lyzr;

.field public static final enum b:Lyzr;

.field public static final synthetic c:Lacwt;

.field private static final synthetic f:[Lyzr;


# instance fields
.field public final d:Ljava/lang/String;

.field public final e:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lyzr;

    .line 2
    .line 3
    const-string v1, "TRAINED_ALGORITHMIC_MEDIA"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "http://cv.iptc.org/newscodes/digitalsourcetype/trainedAlgorithmicMedia"

    .line 7
    .line 8
    const-string v4, "Made with Google AI"

    .line 9
    .line 10
    invoke-direct {v0, v1, v2, v3, v4}, Lyzr;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lyzr;->a:Lyzr;

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    new-array v1, v1, [Lyzr;

    .line 17
    .line 18
    aput-object v0, v1, v2

    .line 19
    .line 20
    new-instance v0, Lyzr;

    .line 21
    .line 22
    const-string v2, "COMPOSITE_WITH_TRAINED_ALGORITHMIC_MEDIA"

    .line 23
    .line 24
    const/4 v3, 0x1

    .line 25
    const-string v4, "http://cv.iptc.org/newscodes/digitalsourcetype/compositeWithTrainedAlgorithmicMedia"

    .line 26
    .line 27
    const-string v5, "Edited with Google AI"

    .line 28
    .line 29
    invoke-direct {v0, v2, v3, v4, v5}, Lyzr;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sput-object v0, Lyzr;->b:Lyzr;

    .line 33
    .line 34
    aput-object v0, v1, v3

    .line 35
    .line 36
    sput-object v1, Lyzr;->f:[Lyzr;

    .line 37
    .line 38
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lyzr;->c:Lacwt;

    .line 43
    .line 44
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lyzr;->d:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p4, p0, Lyzr;->e:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Lyzr;
    .locals 1

    .line 1
    sget-object v0, Lyzr;->f:[Lyzr;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lyzr;

    .line 8
    .line 9
    return-object v0
.end method
