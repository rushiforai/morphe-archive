.class public final Lwhu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwid;


# instance fields
.field private final a:Labso;

.field private final b:Labso;

.field private final c:Labso;


# direct methods
.method public constructor <init>(Labso;Labso;Labso;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwhu;->a:Labso;

    .line 5
    .line 6
    iput-object p2, p0, Lwhu;->b:Labso;

    .line 7
    .line 8
    iput-object p3, p0, Lwhu;->c:Labso;

    .line 9
    .line 10
    return-void
.end method

.method private final h()Lwid;
    .locals 1

    .line 1
    iget-object v0, p0, Lwhu;->c:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lwhu;->b:Labso;

    .line 10
    .line 11
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lwid;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lwhu;->a:Labso;

    .line 19
    .line 20
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lwid;

    .line 25
    .line 26
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/util/List;)Lmgt;
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lwid;->a(Ljava/util/List;)Lmgt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final b(Lwig;)Lmgt;
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lwid;->b(Lwig;)Lmgt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final c()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lwid;->c()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final d()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lwid;->d()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final e(Lwio;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lwid;->e(Lwio;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f(Lwio;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lwid;->f(Lwio;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(Lwim;Landroid/app/Activity;I)Z
    .locals 0

    .line 1
    invoke-direct {p0}, Lwhu;->h()Lwid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2, p3}, Lwid;->g(Lwim;Landroid/app/Activity;I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
