.class public final enum Limi;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Limi;

.field public static final enum b:Limi;

.field public static final enum c:Limi;

.field public static final enum d:Limi;

.field public static final enum e:Limi;

.field private static final synthetic f:[Limi;


# instance fields
.field private final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Limi;

    .line 2
    .line 3
    const-string v1, "DECODE_JAPANESE_DECODER"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "Decoder.Japanese-time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Limi;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Limi;->a:Limi;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Limi;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Limi;

    .line 19
    .line 20
    const-string v2, "MOZC_CANDIDATE_SUBMIT_FROM_VISIBLE_ROW"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "Mozc.CandFromVisibleRow-time"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Limi;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Limi;->b:Limi;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Limi;

    .line 33
    .line 34
    const-string v2, "MOZC_CANDIDATE_SUBMIT_FROM_INVISIBLE_ROW"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "Mozc.CandFromInvisibleRow-time"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Limi;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Limi;->c:Limi;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Limi;

    .line 47
    .line 48
    const-string v2, "MOZC_CANDIDATE_SUBMIT_SINGLE_KANJI"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "Mozc.CandSubmitSoloKanji-time"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Limi;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Limi;->d:Limi;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Limi;

    .line 61
    .line 62
    const-string v2, "MOZC_CANDIDATE_SUBMIT_TRANSLITERATION"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "Mozc.CandSubmitT13n-time"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Limi;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Limi;->e:Limi;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    sput-object v1, Limi;->f:[Limi;

    .line 75
    .line 76
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Limi;->g:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Limi;
    .locals 1

    .line 1
    sget-object v0, Limi;->f:[Limi;

    .line 2
    .line 3
    invoke-virtual {v0}, [Limi;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Limi;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Limi;->g:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
