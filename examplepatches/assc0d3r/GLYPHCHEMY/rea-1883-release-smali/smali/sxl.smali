.class final Lsxl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field final synthetic a:Lsxo;


# direct methods
.method public constructor <init>(Lsxo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsxl;->a:Lsxo;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    sget-object v0, Lsxo;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x90

    .line 8
    .line 9
    const-string v2, "Interaction.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/Interaction$KeyboardEventStreamObserver"

    .line 12
    .line 13
    const-string v4, "onCompleted"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    iget-object p0, p0, Lsxl;->a:Lsxo;

    .line 22
    .line 23
    const-string v1, "%s completed by the client [SD]"

    .line 24
    .line 25
    iget-object v2, p0, Lsxo;->e:Ljava/lang/String;

    .line 26
    .line 27
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    new-instance v0, Lsfz;

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v0, p0, v2, v1}, Lsfz;-><init>(Lsxo;Lacvx;I)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lsxo;->c:Ladci;

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    const/4 v3, 0x3

    .line 41
    invoke-static {p0, v2, v1, v0, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    const-string v0, "t"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lrkp;

    .line 7
    .line 8
    iget-object p0, p0, Lsxl;->a:Lsxo;

    .line 9
    .line 10
    const/16 v1, 0x12

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-direct {v0, p0, p1, v2, v1}, Lrkp;-><init>(Lsxo;Ljava/lang/Throwable;Lacvx;I)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lsxo;->c:Ladci;

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    const/4 v1, 0x3

    .line 20
    invoke-static {p0, v2, p1, v0, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)V
    .locals 6

    .line 1
    check-cast p1, Lkyo;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const-string v0, "keyboardEvent"

    .line 6
    .line 7
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object p0, p0, Lsxl;->a:Lsxo;

    .line 11
    .line 12
    iget v0, p1, Lkyo;->c:I

    .line 13
    .line 14
    iget-object v1, p0, Lsxo;->b:Lsxy;

    .line 15
    .line 16
    iget-object v2, v1, Lsxy;->s:Lvon;

    .line 17
    .line 18
    invoke-static {v0}, Lkyf;->a(I)Lkyf;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v3, Lsxv;

    .line 23
    .line 24
    invoke-direct {v3, v1, p1}, Lsxv;-><init>(Lsxy;Lkyo;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v2, v0, v3}, Lvon;->i(Ljava/lang/Object;Lyag;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget p1, p1, Lkyo;->c:I

    .line 32
    .line 33
    invoke-static {p1}, Lkyf;->a(I)Lkyf;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    const/4 v0, 0x2

    .line 38
    new-array v3, v0, [Ljava/lang/Object;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    aput-object p1, v3, v0

    .line 42
    .line 43
    const/4 p1, 0x1

    .line 44
    aput-object p0, v3, p1

    .line 45
    .line 46
    new-instance v0, Lcyc;

    .line 47
    .line 48
    const/16 v4, 0x10

    .line 49
    .line 50
    const/4 v5, 0x0

    .line 51
    const-string v2, "Error while handling keyboard event: %s in %s [SD]"

    .line 52
    .line 53
    invoke-direct/range {v0 .. v5}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 54
    .line 55
    .line 56
    sget-object p0, Lyav;->a:Lyav;

    .line 57
    .line 58
    invoke-interface {v1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 59
    .line 60
    .line 61
    return-void
.end method
