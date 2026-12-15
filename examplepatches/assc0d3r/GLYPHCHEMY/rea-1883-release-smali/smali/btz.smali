.class final Lbtz;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lbua;

.field final synthetic c:Lacyv;

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Z

.field private synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbua;Lacyv;Ljava/lang/Object;ZLacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbtz;->b:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbtz;->c:Lacyv;

    .line 4
    .line 5
    iput-object p3, p0, Lbtz;->d:Ljava/lang/Object;

    .line 6
    .line 7
    iput-boolean p4, p0, Lbtz;->e:Z

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lbue;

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
    check-cast p0, Lbtz;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lbtz;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget-object v0, p0, Lbtz;->f:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v3, v0

    .line 4
    check-cast v3, Lbue;

    .line 5
    .line 6
    sget-object v7, Lacwf;->a:Lacwf;

    .line 7
    .line 8
    iget v0, p0, Lbtz;->a:I

    .line 9
    .line 10
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lbtz;->c:Lacyv;

    .line 16
    .line 17
    iget-object v2, p0, Lbtz;->b:Lbua;

    .line 18
    .line 19
    iget-object v4, p0, Lbtz;->d:Ljava/lang/Object;

    .line 20
    .line 21
    iget-boolean v5, p0, Lbtz;->e:Z

    .line 22
    .line 23
    new-instance v0, Lbty;

    .line 24
    .line 25
    const/4 v6, 0x0

    .line 26
    invoke-direct/range {v0 .. v6}, Lbty;-><init>(Lacyv;Lbua;Lbue;Ljava/lang/Object;ZLacvx;)V

    .line 27
    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput-object p1, p0, Lbtz;->f:Ljava/lang/Object;

    .line 31
    .line 32
    const/4 p1, 0x1

    .line 33
    iput p1, p0, Lbtz;->a:I

    .line 34
    .line 35
    invoke-static {v0, p0}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eq p0, v7, :cond_1

    .line 40
    .line 41
    :cond_0
    sget-object v7, Lactx;->a:Lactx;

    .line 42
    .line 43
    :cond_1
    return-object v7
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Lbtz;

    .line 2
    .line 3
    iget-object v1, p0, Lbtz;->b:Lbua;

    .line 4
    .line 5
    iget-object v2, p0, Lbtz;->c:Lacyv;

    .line 6
    .line 7
    iget-object v3, p0, Lbtz;->d:Ljava/lang/Object;

    .line 8
    .line 9
    iget-boolean v4, p0, Lbtz;->e:Z

    .line 10
    .line 11
    move-object v5, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Lbtz;-><init>(Lbua;Lacyv;Ljava/lang/Object;ZLacvx;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Lbtz;->f:Ljava/lang/Object;

    .line 16
    .line 17
    return-object v0
.end method
