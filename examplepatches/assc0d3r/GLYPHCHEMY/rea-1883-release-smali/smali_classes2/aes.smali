.class final Laes;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field final synthetic a:Lacyx;

.field final synthetic b:Lacyx;

.field final synthetic c:Laby;


# direct methods
.method public constructor <init>(Lacyx;Lacyx;Laby;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Laes;->a:Lacyx;

    .line 2
    .line 3
    iput-object p2, p0, Laes;->b:Lacyx;

    .line 4
    .line 5
    iput-object p3, p0, Laes;->c:Laby;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Laes;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Laes;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Laes;->a:Lacyx;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p1, Lacyx;->a:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object p1, p0, Laes;->b:Lacyx;

    .line 10
    .line 11
    iget-object p1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Laes;->c:Laby;

    .line 16
    .line 17
    invoke-virtual {p0}, Laby;->b()V

    .line 18
    .line 19
    .line 20
    new-instance p0, Lafm;

    .line 21
    .line 22
    new-instance p1, Lza;

    .line 23
    .line 24
    const/16 v1, 0xd

    .line 25
    .line 26
    invoke-direct {p1, v1}, Lza;-><init>(I)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0, v0, p1}, Lafm;-><init>(Laby;Lza;)V

    .line 30
    .line 31
    .line 32
    move-object v0, p0

    .line 33
    :cond_0
    return-object v0
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Laes;

    .line 2
    .line 3
    iget-object v1, p0, Laes;->a:Lacyx;

    .line 4
    .line 5
    iget-object v2, p0, Laes;->b:Lacyx;

    .line 6
    .line 7
    iget-object p0, p0, Laes;->c:Laby;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Laes;-><init>(Lacyx;Lacyx;Laby;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
