.class final Lacma;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lacba;

.field public b:Labzl;

.field public c:Z

.field public d:Labzm;


# direct methods
.method public constructor <init>(Lacba;Labzl;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lacma;->c:Z

    .line 6
    .line 7
    sget-object v0, Labzl;->d:Labzl;

    .line 8
    .line 9
    invoke-static {v0}, Labzm;->a(Labzl;)Labzm;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lacma;->d:Labzm;

    .line 14
    .line 15
    iput-object p1, p0, Lacma;->a:Lacba;

    .line 16
    .line 17
    iput-object p2, p0, Lacma;->b:Labzl;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()Labzl;
    .locals 0

    .line 1
    iget-object p0, p0, Lacma;->d:Labzm;

    .line 2
    .line 3
    iget-object p0, p0, Labzm;->a:Labzl;

    .line 4
    .line 5
    return-object p0
.end method

.method public final b(Labzl;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lacma;->b:Labzl;

    .line 2
    .line 3
    sget-object v0, Labzl;->b:Labzl;

    .line 4
    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Labzl;->c:Labzl;

    .line 8
    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Labzl;->d:Labzl;

    .line 12
    .line 13
    if-ne p1, v0, :cond_1

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p1, 0x1

    .line 18
    :goto_0
    iput-boolean p1, p0, Lacma;->c:Z

    .line 19
    .line 20
    :cond_1
    return-void
.end method
