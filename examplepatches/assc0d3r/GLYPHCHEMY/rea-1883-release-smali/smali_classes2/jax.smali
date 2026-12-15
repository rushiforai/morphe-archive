.class public final Ljax;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lntb;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Ljaw;

.field private final c:Lntb;

.field private final d:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/MimeTypeFilteringContentFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljax;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lntb;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljax;->c:Lntb;

    .line 5
    .line 6
    iput-object p2, p0, Ljax;->d:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    new-instance p1, Ljaw;

    .line 9
    .line 10
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Ljax;->a:Ljaw;

    .line 14
    .line 15
    return-void
.end method

.method private static a()Lwyx;
    .locals 5

    .line 1
    invoke-static {}, Lpmj;->c()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Ljax;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x55

    .line 16
    .line 17
    const-string v2, "MimeTypeFilteringContentFetcher.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/MimeTypeFilteringContentFetcher"

    .line 20
    .line 21
    const-string v4, "getMimeTypesAcceptedByCurrentEditorInfo"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "No current editor info"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sget-object v0, Lxed;->a:Lwyx;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-static {v0}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lntb;->b(Ljava/lang/String;)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lntb;->c(Ljava/lang/String;)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Ljava/lang/String;)Lorm;
    .locals 3

    .line 1
    invoke-static {}, Ljax;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ljax;->c:Lntb;

    .line 6
    .line 7
    invoke-interface {v1, p1}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance v1, Lizo;

    .line 12
    .line 13
    const/4 v2, 0x4

    .line 14
    invoke-direct {v1, p0, v0, v2}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Ljax;->d:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    invoke-virtual {p1, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final e(Lwyx;Ljava/lang/String;I)Lorm;
    .locals 2

    .line 1
    invoke-static {}, Ljax;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ljax;->c:Lntb;

    .line 6
    .line 7
    invoke-interface {v1, p1, p2, p3}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance p2, Lizo;

    .line 12
    .line 13
    const/4 p3, 0x5

    .line 14
    invoke-direct {p2, p0, v0, p3}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Ljax;->d:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    invoke-virtual {p1, p2, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final f()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->f()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final g(I)Lorm;
    .locals 3

    .line 1
    invoke-static {}, Ljax;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ljax;->c:Lntb;

    .line 6
    .line 7
    invoke-interface {v1, p1}, Lntb;->g(I)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance v1, Lizo;

    .line 12
    .line 13
    const/4 v2, 0x6

    .line 14
    invoke-direct {v1, p0, v0, v2}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Ljax;->d:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    invoke-virtual {p1, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final h()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->h()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final i()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->i()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final j()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Ljax;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->j()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final k()Lorm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
