.class public final enum Lqis;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqid;


# static fields
.field public static final enum a:Lqis;

.field public static final enum b:Lqis;

.field public static final enum c:Lqis;

.field private static final synthetic d:[Lqis;


# instance fields
.field private final e:Lqid;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lqis;

    .line 2
    .line 3
    invoke-direct {v0}, Lqis;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqis;->a:Lqis;

    .line 7
    .line 8
    new-instance v1, Lqis;

    .line 9
    .line 10
    const-string v2, "INPUT_VIEW_SESSION"

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    invoke-direct {v1, v2, v3, v0}, Lqis;-><init>(Ljava/lang/String;ILqid;)V

    .line 14
    .line 15
    .line 16
    const/4 v2, 0x3

    .line 17
    new-array v2, v2, [Lqis;

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    aput-object v0, v2, v4

    .line 21
    .line 22
    sput-object v1, Lqis;->b:Lqis;

    .line 23
    .line 24
    new-instance v0, Lqis;

    .line 25
    .line 26
    const-string v4, "IME_SESSION"

    .line 27
    .line 28
    const/4 v5, 0x2

    .line 29
    invoke-direct {v0, v4, v5, v1}, Lqis;-><init>(Ljava/lang/String;ILqid;)V

    .line 30
    .line 31
    .line 32
    aput-object v1, v2, v3

    .line 33
    .line 34
    sput-object v0, Lqis;->c:Lqis;

    .line 35
    .line 36
    aput-object v0, v2, v5

    .line 37
    .line 38
    sput-object v2, Lqis;->d:[Lqis;

    .line 39
    .line 40
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 17
    const-string v0, "INPUT_SESSION"

    const/4 v1, 0x0

    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    const/4 v0, 0x0

    iput-object v0, p0, Lqis;->e:Lqid;

    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILqid;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    if-eqz p3, :cond_0

    .line 5
    .line 6
    iput-object p3, p0, Lqis;->e:Lqid;

    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 10
    .line 11
    const-string p1, "Parent session type is null in constructor, please check if it has circular dependency issue."

    .line 12
    .line 13
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public static values()[Lqis;
    .locals 1

    .line 1
    sget-object v0, Lqis;->d:[Lqis;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lqis;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqis;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Lqid;
    .locals 0

    .line 1
    iget-object p0, p0, Lqis;->e:Lqid;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method
