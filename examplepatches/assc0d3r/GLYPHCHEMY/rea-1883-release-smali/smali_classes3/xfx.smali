.class final Lxfx;
.super Lxfz;
.source "PG"


# static fields
.field static final a:Lxfx;

.field private static final b:Lwqz;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lxfx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxfx;->a:Lxfx;

    .line 7
    .line 8
    new-instance v0, Lxfu;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    invoke-direct {v0, v1}, Lxfu;-><init>(I)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lxfx;->b:Lwqz;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Iterable;)Lxgo;
    .locals 0

    .line 1
    sget-object p0, Lxfx;->b:Lwqz;

    .line 2
    .line 3
    invoke-static {p1, p0}, Lxgo;->f(Ljava/lang/Iterable;Lwqz;)Lxgo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
