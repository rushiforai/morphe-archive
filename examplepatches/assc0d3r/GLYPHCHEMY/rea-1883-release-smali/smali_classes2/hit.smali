.class public final Lhit;
.super Lhix;
.source "PG"

# interfaces
.implements Lomj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lomh;

.field public final c:Lomh;

.field public final d:Ljava/util/function/Supplier;

.field public final e:Lrjg;

.field public final f:Lhin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOnlineSuperpacks"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhit;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;Lomh;Lomh;Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    const-string v0, "handwriting_recognition"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, p3, v0}, Lhix;-><init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lhiq;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lhiq;-><init>(Lhit;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lhit;->e:Lrjg;

    .line 12
    .line 13
    iput-object p3, p0, Lhit;->f:Lhin;

    .line 14
    .line 15
    iput-object p4, p0, Lhit;->b:Lomh;

    .line 16
    .line 17
    iput-object p5, p0, Lhit;->c:Lomh;

    .line 18
    .line 19
    iput-object p6, p0, Lhit;->d:Ljava/util/function/Supplier;

    .line 20
    .line 21
    invoke-virtual {p0}, Lhix;->m()V

    .line 22
    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhit;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final b()Lhiv;
    .locals 0

    .line 1
    sget-object p0, Lhiv;->a:Lhiv;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lhit;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method

.method public final d()V
    .locals 4

    .line 1
    invoke-static {}, Lrji;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhit;->m:Lhiw;

    .line 8
    .line 9
    if-eqz p0, :cond_2

    .line 10
    .line 11
    invoke-interface {p0}, Lhiw;->a()V

    .line 12
    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_0
    invoke-static {}, Lphn;->a()Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x0

    .line 24
    :goto_0
    if-ge v2, v1, :cond_2

    .line 25
    .line 26
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, Lpho;

    .line 31
    .line 32
    invoke-static {v3}, Lhjc;->c(Lpho;)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0}, Lhit;->f()V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_1
    goto :goto_0

    .line 45
    :cond_2
    :goto_1
    return-void
.end method

.method public final e()Lfzt;
    .locals 1

    .line 1
    new-instance v0, Lfzs;

    .line 2
    .line 3
    iget-object p0, p0, Lhix;->j:Ljava/lang/String;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/16 p0, 0x1f4

    .line 9
    .line 10
    iput p0, v0, Lfzs;->e:I

    .line 11
    .line 12
    iput p0, v0, Lfzs;->f:I

    .line 13
    .line 14
    new-instance p0, Lfzt;

    .line 15
    .line 16
    invoke-direct {p0, v0}, Lfzt;-><init>(Lfzs;)V

    .line 17
    .line 18
    .line 19
    return-object p0
.end method

.method public final f()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lhix;->j()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lgab;

    .line 6
    .line 7
    const/16 v2, 0xf

    .line 8
    .line 9
    invoke-direct {v1, p0, v2}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Lhit;->h:Ljava/util/concurrent/ExecutorService;

    .line 13
    .line 14
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v1, Lgab;

    .line 19
    .line 20
    const/16 v3, 0x10

    .line 21
    .line 22
    invoke-direct {v1, p0, v3}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    new-instance v1, Lhir;

    .line 30
    .line 31
    iget-object v3, p0, Lhix;->j:Ljava/lang/String;

    .line 32
    .line 33
    invoke-direct {v1, p0, v3}, Lhir;-><init>(Lhit;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final g()Z
    .locals 5

    .line 1
    iget-object v0, p0, Lhit;->d:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/util/Set;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lskw;

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Lhix;->q(Lskw;)Limy;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    const/4 v2, 0x0

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    iget-object v3, v1, Limy;->c:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v1, v1, Limy;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v1, Lfyv;

    .line 37
    .line 38
    invoke-virtual {v1}, Lfyv;->h()Ljava/util/Set;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v3, Lhjh;

    .line 43
    .line 44
    iget-object v4, v3, Lhjh;->c:Ljava/lang/String;

    .line 45
    .line 46
    invoke-interface {v1, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-eqz v4, :cond_1

    .line 51
    .line 52
    iget-object v3, v3, Lhjh;->d:Ljava/lang/String;

    .line 53
    .line 54
    invoke-interface {v1, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    if-eqz v1, :cond_1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    const/4 v2, 0x1

    .line 62
    :cond_1
    return v2
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    new-instance p1, Lhis;

    .line 2
    .line 3
    invoke-direct {p1, p0}, Lhis;-><init>(Lhit;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhit;->h:Ljava/util/concurrent/ExecutorService;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
