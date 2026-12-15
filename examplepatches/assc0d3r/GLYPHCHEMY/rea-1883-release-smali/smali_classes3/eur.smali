.class public final Leur;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labsu;
.implements Labtu;


# instance fields
.field a:Labug;

.field b:Labug;

.field private final c:Leuq;

.field private final d:Leun;

.field private final e:Leur;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 30
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Leuq;Leun;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p0, p0, Leur;->e:Leur;

    .line 5
    .line 6
    iput-object p1, p0, Leur;->c:Leuq;

    .line 7
    .line 8
    iput-object p2, p0, Leur;->d:Leun;

    .line 9
    .line 10
    iget-object p2, p1, Leuq;->a:Labug;

    .line 11
    .line 12
    new-instance v0, Lpzv;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-direct {v0, p2, v1}, Lpzv;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Leur;->a:Labug;

    .line 19
    .line 20
    iget-object p1, p1, Leuq;->bY:Labug;

    .line 21
    .line 22
    new-instance v0, Ljtb;

    .line 23
    .line 24
    invoke-direct {v0, p2, p1}, Ljtb;-><init>(Labug;Labug;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Leur;->b:Labug;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Map;
    .locals 0

    .line 1
    sget-object p0, Lxei;->b:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Ljava/util/Map;
    .locals 3

    .line 1
    iget-object v0, p0, Leur;->a:Labug;

    .line 2
    .line 3
    const-string v1, "jta"

    .line 4
    .line 5
    iget-object p0, p0, Leur;->b:Labug;

    .line 6
    .line 7
    const-string v2, "jrs"

    .line 8
    .line 9
    invoke-static {v2, v0, v1, p0}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v0, Labud;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Labud;-><init>(Ljava/util/Map;)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method
