.class public final Llkf;
.super Llka;
.source "PG"


# instance fields
.field public final b:Llln;


# direct methods
.method public constructor <init>(Llln;Llhc;)V
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    invoke-direct {p0, v0, p2}, Llka;-><init>(ILlhc;)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Llkf;->b:Llln;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a(Llky;)I
    .locals 0

    .line 1
    iget-object p1, p1, Llky;->e:Ljava/util/Map;

    .line 2
    .line 3
    iget-object p0, p0, Llkf;->b:Llln;

    .line 4
    .line 5
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lluk;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lluk;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lllt;

    .line 16
    .line 17
    iget p0, p0, Lllt;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final c(Llky;)Z
    .locals 0

    .line 1
    iget-object p1, p1, Llky;->e:Ljava/util/Map;

    .line 2
    .line 3
    iget-object p0, p0, Llkf;->b:Llln;

    .line 4
    .line 5
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lluk;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lluk;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lllt;

    .line 16
    .line 17
    iget-boolean p0, p0, Lllt;->c:Z

    .line 18
    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method public final d(Llky;)[Llhz;
    .locals 0

    .line 1
    iget-object p1, p1, Llky;->e:Ljava/util/Map;

    .line 2
    .line 3
    iget-object p0, p0, Llkf;->b:Llln;

    .line 4
    .line 5
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lluk;

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    return-object p0

    .line 15
    :cond_0
    iget-object p0, p0, Lluk;->c:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lllt;

    .line 18
    .line 19
    iget-object p0, p0, Lllt;->b:[Llhz;

    .line 20
    .line 21
    return-object p0
.end method

.method public final e(Llky;)V
    .locals 2

    .line 1
    iget-object v0, p1, Llky;->e:Ljava/util/Map;

    .line 2
    .line 3
    iget-object v1, p0, Llkf;->b:Llln;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lluk;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object p1, p1, Llky;->b:Llje;

    .line 14
    .line 15
    iget-object p0, p0, Llkf;->a:Llhc;

    .line 16
    .line 17
    iget-object v1, v0, Lluk;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v1, Ladxy;

    .line 20
    .line 21
    iget-object v1, v1, Ladxy;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v1, Lllu;

    .line 24
    .line 25
    iget-object v1, v1, Lllu;->b:Lllv;

    .line 26
    .line 27
    invoke-interface {v1, p1, p0}, Lllv;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Lluk;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lllt;

    .line 33
    .line 34
    iget-object p0, p0, Lllt;->a:Lllp;

    .line 35
    .line 36
    const/4 p1, 0x0

    .line 37
    iput-object p1, p0, Lllp;->a:Llln;

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object p0, p0, Llkf;->a:Llhc;

    .line 41
    .line 42
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Llhc;->l(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method public final bridge synthetic i(Lrig;Z)V
    .locals 0

    .line 1
    return-void
.end method
