.class final Lafd;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:J

.field final synthetic c:Laff;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(JLaff;Lacvx;)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lafd;->b:J

    .line 2
    .line 3
    iput-object p3, p0, Lafd;->c:Laff;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lafd;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lafd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget-object v0, p0, Lafd;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladci;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Lafd;->a:I

    .line 8
    .line 9
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    iget-wide v2, p0, Lafd;->b:J

    .line 15
    .line 16
    invoke-static {v2, v3}, Ladba;->k(J)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    iput-object p1, p0, Lafd;->d:Ljava/lang/Object;

    .line 24
    .line 25
    const/4 p1, 0x1

    .line 26
    iput p1, p0, Lafd;->a:I

    .line 27
    .line 28
    invoke-static {v2, v3, p0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    if-eq p1, v1, :cond_1

    .line 33
    .line 34
    :cond_0
    iget-object p0, p0, Lafd;->c:Laff;

    .line 35
    .line 36
    invoke-static {p0}, Laff;->o(Laff;)V

    .line 37
    .line 38
    .line 39
    sget-object v1, Lactx;->a:Lactx;

    .line 40
    .line 41
    :cond_1
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lafd;

    .line 2
    .line 3
    iget-wide v1, p0, Lafd;->b:J

    .line 4
    .line 5
    iget-object p0, p0, Lafd;->c:Laff;

    .line 6
    .line 7
    invoke-direct {v0, v1, v2, p0, p2}, Lafd;-><init>(JLaff;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lafd;->d:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
