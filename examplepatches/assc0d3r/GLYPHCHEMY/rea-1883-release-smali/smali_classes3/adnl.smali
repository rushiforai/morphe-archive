.class public final Ladnl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lacxx;

.field public static final b:Ladme;

.field public static final c:Ladme;

.field public static final d:Ladme;

.field public static final e:Ladme;

.field public static final f:Ladme;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lrnn;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Lrnn;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ladnl;->a:Lacxx;

    .line 8
    .line 9
    new-instance v0, Ladme;

    .line 10
    .line 11
    const-string v1, "STATE_REG"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ladme;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ladnl;->b:Ladme;

    .line 17
    .line 18
    new-instance v0, Ladme;

    .line 19
    .line 20
    const-string v1, "STATE_COMPLETED"

    .line 21
    .line 22
    invoke-direct {v0, v1}, Ladme;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Ladnl;->c:Ladme;

    .line 26
    .line 27
    new-instance v0, Ladme;

    .line 28
    .line 29
    const-string v1, "STATE_CANCELLED"

    .line 30
    .line 31
    invoke-direct {v0, v1}, Ladme;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Ladnl;->d:Ladme;

    .line 35
    .line 36
    new-instance v0, Ladme;

    .line 37
    .line 38
    const-string v1, "NO_RESULT"

    .line 39
    .line 40
    invoke-direct {v0, v1}, Ladme;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Ladnl;->e:Ladme;

    .line 44
    .line 45
    new-instance v0, Ladme;

    .line 46
    .line 47
    const-string v1, "PARAM_CLAUSE_0"

    .line 48
    .line 49
    invoke-direct {v0, v1}, Ladme;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Ladnl;->f:Ladme;

    .line 53
    .line 54
    return-void
.end method
