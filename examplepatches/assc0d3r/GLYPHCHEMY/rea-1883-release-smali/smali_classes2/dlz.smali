.class final Ldlz;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Z

.field final synthetic c:Z

.field final synthetic d:Ldmf;

.field final synthetic e:Ldlr;

.field final synthetic f:Ldlr;


# direct methods
.method public constructor <init>(ZZLdmf;Ldlr;Ldlr;Lacvx;)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Ldlz;->b:Z

    .line 2
    .line 3
    iput-boolean p2, p0, Ldlz;->c:Z

    .line 4
    .line 5
    iput-object p3, p0, Ldlz;->d:Ldmf;

    .line 6
    .line 7
    iput-object p4, p0, Ldlz;->e:Ldlr;

    .line 8
    .line 9
    iput-object p5, p0, Ldlz;->f:Ldlr;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Ldlz;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldlz;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ldlz;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-boolean v2, p0, Ldlz;->b:Z

    .line 11
    .line 12
    iget-boolean v3, p0, Ldlz;->c:Z

    .line 13
    .line 14
    iget-object v4, p0, Ldlz;->d:Ldmf;

    .line 15
    .line 16
    iget-object v5, p0, Ldlz;->e:Ldlr;

    .line 17
    .line 18
    iget-object v6, p0, Ldlz;->f:Ldlr;

    .line 19
    .line 20
    new-instance v1, Ldly;

    .line 21
    .line 22
    const/4 v7, 0x0

    .line 23
    invoke-direct/range {v1 .. v7}, Ldly;-><init>(ZZLdmf;Ldlr;Ldlr;Lacvx;)V

    .line 24
    .line 25
    .line 26
    const/4 p1, 0x1

    .line 27
    iput p1, p0, Ldlz;->a:I

    .line 28
    .line 29
    invoke-static {v1, p0}, Ladcl;->f(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    if-eq p0, v0, :cond_1

    .line 34
    .line 35
    :cond_0
    sget-object v0, Lactx;->a:Lactx;

    .line 36
    .line 37
    :cond_1
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Ldlz;

    .line 2
    .line 3
    iget-boolean v1, p0, Ldlz;->b:Z

    .line 4
    .line 5
    iget-boolean v2, p0, Ldlz;->c:Z

    .line 6
    .line 7
    iget-object v3, p0, Ldlz;->d:Ldmf;

    .line 8
    .line 9
    iget-object v4, p0, Ldlz;->e:Ldlr;

    .line 10
    .line 11
    iget-object v5, p0, Ldlz;->f:Ldlr;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Ldlz;-><init>(ZZLdmf;Ldlr;Ldlr;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
