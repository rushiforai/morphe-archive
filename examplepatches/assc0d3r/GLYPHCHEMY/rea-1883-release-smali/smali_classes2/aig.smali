.class public final Laig;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:Landroid/util/Size;

.field public final c:I

.field public final d:Ljava/lang/String;

.field public final e:Laav;

.field public final f:Laba;

.field public final g:Laau;

.field public final h:Laay;

.field public final i:Laaw;

.field public final j:Laaz;

.field public final k:Z

.field public l:Lzt;


# direct methods
.method public constructor <init>(ILandroid/util/Size;ILjava/lang/String;Laav;Laba;Laau;Laay;Laaw;Laaz;)V
    .locals 1

    .line 1
    const-string v0, "size"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "camera"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput p1, p0, Laig;->a:I

    .line 15
    .line 16
    iput-object p2, p0, Laig;->b:Landroid/util/Size;

    .line 17
    .line 18
    iput p3, p0, Laig;->c:I

    .line 19
    .line 20
    iput-object p4, p0, Laig;->d:Ljava/lang/String;

    .line 21
    .line 22
    iput-object p5, p0, Laig;->e:Laav;

    .line 23
    .line 24
    iput-object p6, p0, Laig;->f:Laba;

    .line 25
    .line 26
    iput-object p7, p0, Laig;->g:Laau;

    .line 27
    .line 28
    iput-object p8, p0, Laig;->h:Laay;

    .line 29
    .line 30
    iput-object p9, p0, Laig;->i:Laaw;

    .line 31
    .line 32
    iput-object p10, p0, Laig;->j:Laaz;

    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    iput-boolean p1, p0, Laig;->k:Z

    .line 36
    .line 37
    return-void
.end method


# virtual methods
.method public final a()Lzt;
    .locals 0

    .line 1
    iget-object p0, p0, Laig;->l:Lzt;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "stream"

    .line 6
    .line 7
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    :cond_0
    return-object p0
.end method

.method public final synthetic b()Z
    .locals 8

    .line 1
    iget-object v0, p0, Laig;->h:Laay;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide v0, v0, Laay;->a:J

    .line 6
    .line 7
    const-wide/16 v2, 0x0

    .line 8
    .line 9
    invoke-static {v0, v1, v2, v3}, La;->q(JJ)Z

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    if-nez v4, :cond_0

    .line 14
    .line 15
    const-wide/16 v4, 0x1

    .line 16
    .line 17
    invoke-static {v0, v1, v4, v5}, La;->q(JJ)Z

    .line 18
    .line 19
    .line 20
    move-result v6

    .line 21
    if-nez v6, :cond_0

    .line 22
    .line 23
    const-wide/16 v6, 0x3

    .line 24
    .line 25
    invoke-static {v0, v1, v6, v7}, La;->q(JJ)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    iget-object p0, p0, Laig;->j:Laaz;

    .line 32
    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    iget-wide v0, p0, Laaz;->a:J

    .line 36
    .line 37
    invoke-static {v0, v1, v2, v3}, La;->q(JJ)Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-nez p0, :cond_0

    .line 42
    .line 43
    invoke-static {v0, v1, v4, v5}, La;->q(JJ)Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    if-nez p0, :cond_0

    .line 48
    .line 49
    const/4 p0, 0x0

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    const/4 p0, 0x1

    .line 52
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Laig;->a:I

    .line 2
    .line 3
    invoke-static {p0}, Laap;->a(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
