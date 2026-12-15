.class public final Lutl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lutp;


# instance fields
.field public final a:Lmph;


# direct methods
.method public constructor <init>(Lmph;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lutl;->a:Lmph;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lutd;Laawz;)V
    .locals 3

    .line 1
    iget-object p0, p1, Lutd;->e:Laaxu;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_3

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lusz;

    .line 18
    .line 19
    iget v0, p1, Lusz;->b:I

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    if-ne v0, v1, :cond_2

    .line 23
    .line 24
    if-ne v0, v1, :cond_0

    .line 25
    .line 26
    iget-object p1, p1, Lusz;->c:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p1, Luta;

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    sget-object p1, Luta;->a:Luta;

    .line 32
    .line 33
    :goto_1
    iget-object p1, p1, Luta;->c:Laazg;

    .line 34
    .line 35
    if-nez p1, :cond_1

    .line 36
    .line 37
    sget-object p1, Laazg;->a:Laazg;

    .line 38
    .line 39
    :cond_1
    invoke-static {p1}, Labak;->a(Laazg;)J

    .line 40
    .line 41
    .line 42
    move-result-wide v0

    .line 43
    invoke-virtual {p2}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 47
    .line 48
    check-cast p1, Ladoz;

    .line 49
    .line 50
    sget-object v2, Ladoz;->a:Ladoz;

    .line 51
    .line 52
    iget v2, p1, Ladoz;->b:I

    .line 53
    .line 54
    or-int/lit8 v2, v2, 0x20

    .line 55
    .line 56
    iput v2, p1, Ladoz;->b:I

    .line 57
    .line 58
    iput-wide v0, p1, Ladoz;->h:J

    .line 59
    .line 60
    :cond_2
    goto :goto_0

    .line 61
    :cond_3
    return-void
.end method

.method public final b()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lutn;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lutn;-><init>(Lutl;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
