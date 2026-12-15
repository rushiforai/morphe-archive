.class public Lner;
.super Lrek;
.source "PG"


# static fields
.field public static final synthetic y:I


# instance fields
.field private final A:Lnyp;

.field private final s:Lwqz;

.field private final t:Ljava/util/function/BiConsumer;

.field private final u:Ljava/util/function/BiFunction;

.field private final v:Ljava/lang/String;

.field private final w:Lwqz;

.field public final x:Lnem;

.field private final z:Lwsj;


# direct methods
.method protected constructor <init>(Landroid/view/View;Lwsj;Lwqz;Ljava/util/function/BiConsumer;Ljava/util/function/BiFunction;Lnyp;Lwqz;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lner;->s:Lwqz;

    .line 5
    .line 6
    iput-object p4, p0, Lner;->t:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    iput-object p5, p0, Lner;->u:Ljava/util/function/BiFunction;

    .line 9
    .line 10
    iput-object p6, p0, Lner;->A:Lnyp;

    .line 11
    .line 12
    const p3, 0x7f0b010f

    .line 13
    .line 14
    .line 15
    invoke-static {p1, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lnem;

    .line 20
    .line 21
    iput-object p1, p0, Lner;->x:Lnem;

    .line 22
    .line 23
    invoke-interface {p1}, Lnem;->getContentDescription()Ljava/lang/CharSequence;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const/4 p1, 0x0

    .line 35
    :goto_0
    iput-object p1, p0, Lner;->v:Ljava/lang/String;

    .line 36
    .line 37
    iput-object p7, p0, Lner;->w:Lwqz;

    .line 38
    .line 39
    if-nez p2, :cond_1

    .line 40
    .line 41
    new-instance p2, Lepn;

    .line 42
    .line 43
    const/16 p1, 0xc

    .line 44
    .line 45
    invoke-direct {p2, p1}, Lepn;-><init>(I)V

    .line 46
    .line 47
    .line 48
    :cond_1
    iput-object p2, p0, Lner;->z:Lwsj;

    .line 49
    .line 50
    return-void
.end method

.method public static K()Lneq;
    .locals 2

    .line 1
    new-instance v0, Lneq;

    .line 2
    .line 3
    invoke-direct {v0}, Lneq;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lwrb;->a:Lwrb;

    .line 7
    .line 8
    iput-object v1, v0, Lneq;->c:Lwqz;

    .line 9
    .line 10
    return-object v0
.end method


# virtual methods
.method public G(Ljava/lang/Object;I)V
    .locals 2

    .line 1
    iget-object p2, p0, Lner;->s:Lwqz;

    .line 2
    .line 3
    invoke-interface {p2, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p2, Lozf;

    .line 8
    .line 9
    iget-object v0, p2, Lozf;->j:Landroid/net/Uri;

    .line 10
    .line 11
    iget-object v1, p0, Lner;->A:Lnyp;

    .line 12
    .line 13
    iget-object v1, v1, Lnyp;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {v1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    sget-object v0, Lnet;->a:Lnet;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object v0, Lnet;->b:Lnet;

    .line 25
    .line 26
    :goto_0
    iget-object v1, p0, Lner;->x:Lnem;

    .line 27
    .line 28
    invoke-interface {v1, v0}, Lnem;->d(Lnet;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p2, Lozf;->o:Ljava/lang/String;

    .line 32
    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    iget-object v0, p0, Lner;->v:Ljava/lang/String;

    .line 36
    .line 37
    :cond_1
    invoke-interface {v1, v0}, Lnem;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lner;->z:Lwsj;

    .line 41
    .line 42
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lnev;

    .line 47
    .line 48
    invoke-interface {v1, v0}, Lnem;->e(Lnev;)V

    .line 49
    .line 50
    .line 51
    new-instance v0, Lnep;

    .line 52
    .line 53
    invoke-direct {v0, p0, p1}, Lnep;-><init>(Lner;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p0, p0, Lner;->w:Lwqz;

    .line 57
    .line 58
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lduk;

    .line 63
    .line 64
    invoke-interface {v1, p2, v0, p0}, Lnem;->b(Lozf;Lnel;Lduk;)V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method public I()V
    .locals 3

    .line 1
    iget-object v0, p0, Lner;->x:Lnem;

    .line 2
    .line 3
    invoke-interface {v0}, Lnem;->c()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lner;->t:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0, v2}, Lnem;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v1, p0, Lner;->u:Ljava/util/function/BiFunction;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {v0, v2}, Lnem;->setOnLongClickListener(Landroid/view/View$OnLongClickListener;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    iget-object p0, p0, Lner;->v:Ljava/lang/String;

    .line 22
    .line 23
    invoke-interface {v0, p0}, Lnem;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method protected J(ILjava/lang/Object;)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p1, v0, :cond_1

    .line 3
    .line 4
    iget-object p1, p0, Lner;->t:Ljava/util/function/BiConsumer;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lner;->x:Lnem;

    .line 9
    .line 10
    new-instance v1, Lokr;

    .line 11
    .line 12
    new-instance v2, Lnen;

    .line 13
    .line 14
    invoke-direct {v2, p0, p1, p2}, Lnen;-><init>(Lner;Ljava/util/function/BiConsumer;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x2

    .line 18
    invoke-direct {v1, v2, p1}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v0, v1}, Lnem;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    iget-object p1, p0, Lner;->u:Ljava/util/function/BiFunction;

    .line 25
    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    iget-object v0, p0, Lner;->x:Lnem;

    .line 29
    .line 30
    new-instance v1, Lneo;

    .line 31
    .line 32
    invoke-direct {v1, p0, p1, p2}, Lneo;-><init>(Lner;Ljava/util/function/BiFunction;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v0, v1}, Lnem;->setOnLongClickListener(Landroid/view/View$OnLongClickListener;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    return-void
.end method

.method protected L(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lner;->x:Lnem;

    .line 2
    .line 3
    invoke-interface {v0}, Lnem;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lrek;->N()Lreh;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0, p1}, Lreh;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    const/4 p0, 0x1

    .line 19
    :goto_0
    return p0
.end method

.method public final gA(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    instance-of v0, p1, Lnet;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnet;

    .line 7
    .line 8
    iget-object p0, p0, Lner;->x:Lnem;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lnem;->d(Lnet;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    instance-of v0, p1, Lnev;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    check-cast p1, Lnev;

    .line 19
    .line 20
    iget-object p0, p0, Lner;->x:Lnem;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lnem;->e(Lnev;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const/4 v1, 0x0

    .line 27
    :goto_0
    return v1
.end method
