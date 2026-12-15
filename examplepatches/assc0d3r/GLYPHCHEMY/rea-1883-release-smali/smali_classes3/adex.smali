.class public final Ladex;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Z

.field public static final b:Ljava/lang/StackTraceElement;

.field public static final c:Ljava/lang/StackTraceElement;

.field public static final d:Ljava/lang/StackTraceElement;

.field public static final e:Ljava/lang/StackTraceElement;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    sget-boolean v0, Ladkr;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-boolean v0, Ladck;->b:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    :cond_0
    sput-boolean v1, Ladex;->a:Z

    .line 12
    .line 13
    new-instance v0, Ljava/lang/StackTraceElement;

    .line 14
    .line 15
    const-string v1, "launch"

    .line 16
    .line 17
    const-string v2, "kotlinx.coroutines.BuildersKt"

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    const/4 v4, -0x1

    .line 21
    invoke-direct {v0, v2, v1, v3, v4}, Ljava/lang/StackTraceElement;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ladex;->b:Ljava/lang/StackTraceElement;

    .line 25
    .line 26
    new-instance v0, Ljava/lang/StackTraceElement;

    .line 27
    .line 28
    const-string v1, "async"

    .line 29
    .line 30
    invoke-direct {v0, v2, v1, v3, v4}, Ljava/lang/StackTraceElement;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    sput-object v0, Ladex;->c:Ljava/lang/StackTraceElement;

    .line 34
    .line 35
    new-instance v0, Ljava/lang/StackTraceElement;

    .line 36
    .line 37
    const-string v1, "kotlinx.coroutines.guava.ListenableFutureKt"

    .line 38
    .line 39
    const-string v5, "future"

    .line 40
    .line 41
    invoke-direct {v0, v1, v5, v3, v4}, Ljava/lang/StackTraceElement;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Ladex;->d:Ljava/lang/StackTraceElement;

    .line 45
    .line 46
    new-instance v0, Ljava/lang/StackTraceElement;

    .line 47
    .line 48
    const-string v1, "runBlocking"

    .line 49
    .line 50
    invoke-direct {v0, v2, v1, v3, v4}, Ljava/lang/StackTraceElement;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Ladex;->e:Ljava/lang/StackTraceElement;

    .line 54
    .line 55
    return-void
.end method
