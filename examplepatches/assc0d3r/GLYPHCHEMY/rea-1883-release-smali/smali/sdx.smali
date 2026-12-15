.class public final enum Lsdx;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lsdx;

.field public static final enum b:Lsdx;

.field private static final synthetic c:[Lsdx;


# instance fields
.field private final d:Ljava/lang/String;

.field private final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lsdx;

    .line 2
    .line 3
    const-string v1, "TYPING_INTERVAL"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "TypingInterval.Tap"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lsdx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lsdx;->a:Lsdx;

    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    new-array v1, v1, [Lsdx;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lsdx;

    .line 19
    .line 20
    const-string v2, "SELECT_CANDIDATE_INTERVAL"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "TypingInterval.SelectCandidate"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lsdx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lsdx;->b:Lsdx;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    sput-object v1, Lsdx;->c:[Lsdx;

    .line 33
    .line 34
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lsdx;->d:Ljava/lang/String;

    .line 5
    .line 6
    const/4 p1, -0x1

    .line 7
    iput p1, p0, Lsdx;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public static values()[Lsdx;
    .locals 1

    .line 1
    sget-object v0, Lsdx;->c:[Lsdx;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lsdx;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lsdx;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lsdx;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lsdx;->d:Ljava/lang/String;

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
