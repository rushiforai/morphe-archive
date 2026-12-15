.class public final Leum;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labss;
.implements Labth;
.implements Labtu;


# instance fields
.field a:Labug;

.field b:Labug;

.field c:Labug;

.field private final d:Leuq;

.field private final e:Leun;

.field private final f:Leum;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 43
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Leuq;Leun;Landroid/app/Activity;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p0, p0, Leum;->f:Leum;

    .line 5
    .line 6
    iput-object p1, p0, Leum;->d:Leuq;

    .line 7
    .line 8
    iput-object p2, p0, Leum;->e:Leun;

    .line 9
    .line 10
    invoke-static {p3}, Labuc;->b(Ljava/lang/Object;)Labub;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Leum;->a:Labug;

    .line 15
    .line 16
    new-instance p2, Labto;

    .line 17
    .line 18
    invoke-direct {p2, p1}, Labto;-><init>(Labug;)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Leum;->b:Labug;

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    invoke-static {p1}, Labuc;->b(Ljava/lang/Object;)Labub;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Leum;->c:Labug;

    .line 29
    .line 30
    new-instance p0, Lwov;

    .line 31
    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-static {p0}, Labuc;->a(Ljava/lang/Object;)Labub;

    .line 36
    .line 37
    .line 38
    sget-object p0, Leui;->a:Labug;

    .line 39
    .line 40
    sget-object p0, Labui;->a:Labub;

    .line 41
    .line 42
    return-void
.end method


# virtual methods
.method public final a()Leuf;
    .locals 3

    .line 1
    new-instance v0, Leuf;

    .line 2
    .line 3
    iget-object v1, p0, Leum;->d:Leuq;

    .line 4
    .line 5
    iget-object v2, p0, Leum;->e:Leun;

    .line 6
    .line 7
    iget-object p0, p0, Leum;->f:Leum;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0}, Leuf;-><init>(Leuq;Leun;Leum;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final b()Laaqj;
    .locals 3

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    const-string v1, "jta"

    .line 4
    .line 5
    const-string v2, "jrs"

    .line 6
    .line 7
    invoke-static {v2, v0, v1, v0}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Labud;

    .line 12
    .line 13
    invoke-direct {v1, v0}, Labud;-><init>(Ljava/util/Map;)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Leuh;

    .line 17
    .line 18
    iget-object v2, p0, Leum;->d:Leuq;

    .line 19
    .line 20
    iget-object p0, p0, Leum;->e:Leun;

    .line 21
    .line 22
    invoke-direct {v0, v2, p0}, Leuh;-><init>(Leuq;Leun;)V

    .line 23
    .line 24
    .line 25
    new-instance p0, Laaqj;

    .line 26
    .line 27
    invoke-direct {p0, v1, v0}, Laaqj;-><init>(Ljava/util/Map;Leuh;)V

    .line 28
    .line 29
    .line 30
    return-object p0
.end method
