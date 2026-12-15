.class public final Ltue;
.super Lttv;
.source "PG"


# static fields
.field public static final a:Lwze;


# instance fields
.field private final d:Loao;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Loam;->g:Loam;

    .line 2
    .line 3
    const-string v1, "tablet"

    .line 4
    .line 5
    sget-object v2, Loam;->h:Loam;

    .line 6
    .line 7
    invoke-static {v0, v1, v2, v1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Ltue;->a:Lwze;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    const v0, 0x7f140d6c

    .line 2
    .line 3
    .line 4
    const-string v1, "device"

    .line 5
    .line 6
    invoke-direct {p0, v0, v1}, Lttv;-><init>(ILjava/lang/String;)V

    .line 7
    .line 8
    .line 9
    new-instance v0, Ltud;

    .line 10
    .line 11
    invoke-direct {v0, p0}, Ltud;-><init>(Ltue;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Ltue;->d:Loao;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method protected final synthetic e(Ljava/lang/Object;)Ltuh;
    .locals 1

    .line 1
    check-cast p1, Ljava/lang/String;

    .line 2
    .line 3
    new-instance p0, Ltva;

    .line 4
    .line 5
    const-string v0, "device"

    .line 6
    .line 7
    invoke-direct {p0, v0, p1}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-object p0
.end method

.method protected final bridge synthetic f()Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object v0, p0, Loam;->j:Ljava/lang/String;

    .line 6
    .line 7
    sget-object v1, Ltue;->a:Lwze;

    .line 8
    .line 9
    invoke-virtual {v1, p0, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/String;

    .line 14
    .line 15
    return-object p0
.end method

.method protected final h()V
    .locals 1

    .line 1
    iget-object p0, p0, Ltue;->d:Loao;

    .line 2
    .line 3
    sget-object v0, Lyav;->a:Lyav;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
