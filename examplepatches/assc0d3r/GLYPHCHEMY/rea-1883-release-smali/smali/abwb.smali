.class public final Labwb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Ljava/lang/String;

.field public static final b:Luci;

.field private static final c:Lachp;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lwno;

    .line 2
    .line 3
    new-instance v1, Labwa;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2}, Labwa;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-direct {v0, v1}, Lwno;-><init>(Lwqz;)V

    .line 10
    .line 11
    .line 12
    new-instance v1, Lxev;

    .line 13
    .line 14
    const-string v2, "CLIENT_LOGGING_PROD"

    .line 15
    .line 16
    invoke-direct {v1, v2}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lwno;->a(Ljava/util/Set;)V

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    iput-boolean v1, v0, Lwno;->a:Z

    .line 24
    .line 25
    invoke-virtual {v0}, Lwno;->d()Lachp;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Labwb;->c:Lachp;

    .line 30
    .line 31
    new-instance v1, Luci;

    .line 32
    .line 33
    const-string v2, "com.google.android.libraries.performance.primes"

    .line 34
    .line 35
    invoke-direct {v1, v2, v0}, Luci;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    sput-object v1, Labwb;->b:Luci;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    sput-object v0, Labwb;->a:Ljava/lang/String;

    .line 42
    .line 43
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
