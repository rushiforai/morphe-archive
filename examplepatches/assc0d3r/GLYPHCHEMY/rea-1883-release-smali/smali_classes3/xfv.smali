.class final Lxfv;
.super Lxfz;
.source "PG"


# static fields
.field static final a:Lxfv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lxfv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxfv;->a:Lxfv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Iterable;)Lxgo;
    .locals 2

    .line 1
    new-instance v0, Lxfu;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, v1}, Lxfu;-><init>(Lxfv;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lxgo;->f(Ljava/lang/Iterable;Lwqz;)Lxgo;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
