.class public final Lumx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lukd;

.field public final b:Ljava/io/File;

.field private final c:Lujf;

.field private final d:Lujl;

.field private final e:Lumb;

.field private final f:Lumc;

.field private g:J

.field private h:Lumb;


# direct methods
.method public constructor <init>(Lvmi;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, -0x1

    .line 5
    .line 6
    iput-wide v0, p0, Lumx;->g:J

    .line 7
    .line 8
    iget-object v0, p1, Lvmi;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Lukd;

    .line 11
    .line 12
    iput-object v0, p0, Lumx;->a:Lukd;

    .line 13
    .line 14
    iget-object v0, p1, Lvmi;->c:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Ljava/io/File;

    .line 17
    .line 18
    iput-object v0, p0, Lumx;->b:Ljava/io/File;

    .line 19
    .line 20
    iget-object v0, p1, Lvmi;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lumb;

    .line 23
    .line 24
    iput-object v0, p0, Lumx;->e:Lumb;

    .line 25
    .line 26
    iget-object v0, p1, Lvmi;->d:Ljava/lang/Object;

    .line 27
    .line 28
    iput-object v0, p0, Lumx;->f:Lumc;

    .line 29
    .line 30
    iget-object v0, p1, Lvmi;->e:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Lujf;

    .line 33
    .line 34
    iput-object v0, p0, Lumx;->c:Lujf;

    .line 35
    .line 36
    iget-object p1, p1, Lvmi;->f:Ljava/lang/Object;

    .line 37
    .line 38
    if-nez p1, :cond_0

    .line 39
    .line 40
    sget-object p1, Lujl;->a:Lujl;

    .line 41
    .line 42
    :cond_0
    check-cast p1, Lujl;

    .line 43
    .line 44
    iput-object p1, p0, Lumx;->d:Lujl;

    .line 45
    .line 46
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lumx;->c()Lumb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lumb;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object p0, p0, Lumx;->c:Lujf;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lujf;->c(I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final b()J
    .locals 4

    .line 1
    iget-wide v0, p0, Lumx;->g:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v2, v0, v2

    .line 6
    .line 7
    if-gez v2, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lumx;->d:Lujl;

    .line 10
    .line 11
    iget-object v1, p0, Lumx;->b:Ljava/io/File;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lujl;->a(Ljava/io/File;)J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    iput-wide v0, p0, Lumx;->g:J

    .line 18
    .line 19
    :cond_0
    return-wide v0
.end method

.method public final c()Lumb;
    .locals 2

    .line 1
    iget-object v0, p0, Lumx;->h:Lumb;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lumx;->e:Lumb;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lumx;->f:Lumc;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Lumx;->a:Lukd;

    .line 15
    .line 16
    invoke-interface {v0, v1}, Lumc;->a(Lukd;)Lumb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lumx;->h:Lumb;

    .line 24
    .line 25
    :cond_1
    return-object v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lumx;->a:Lukd;

    .line 2
    .line 3
    invoke-virtual {p0}, Lukd;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
