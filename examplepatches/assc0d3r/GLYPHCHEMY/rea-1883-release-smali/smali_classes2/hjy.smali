.class public final Lhjy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxc;


# instance fields
.field final synthetic a:Loyz;

.field final synthetic b:Lqxf;

.field final synthetic c:Loyu;

.field final synthetic d:Landroid/view/View;

.field final synthetic e:Ljava/lang/CharSequence;

.field final synthetic f:Z

.field final synthetic g:Lhka;

.field private h:Landroid/view/View$OnLayoutChangeListener;

.field private i:Z


# direct methods
.method public constructor <init>(Lhka;Loyz;Lqxf;Loyu;Landroid/view/View;Ljava/lang/CharSequence;Z)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhjy;->a:Loyz;

    .line 2
    .line 3
    iput-object p3, p0, Lhjy;->b:Lqxf;

    .line 4
    .line 5
    iput-object p4, p0, Lhjy;->c:Loyu;

    .line 6
    .line 7
    iput-object p5, p0, Lhjy;->d:Landroid/view/View;

    .line 8
    .line 9
    iput-object p6, p0, Lhjy;->e:Ljava/lang/CharSequence;

    .line 10
    .line 11
    iput-boolean p7, p0, Lhjy;->f:Z

    .line 12
    .line 13
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lhjy;->g:Lhka;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhjy;->a:Loyz;

    .line 2
    .line 3
    sget-object p1, Loyr;->c:Loyr;

    .line 4
    .line 5
    invoke-static {p0, p1}, Lhka;->i(Loyz;Loyr;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Loyz;->a:Ljava/lang/String;

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    invoke-static {p0, p1, p1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final c(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lhjy;->g:Lhka;

    .line 2
    .line 3
    iget-object v1, p0, Lhjy;->a:Loyz;

    .line 4
    .line 5
    iget-object v1, v1, Loyz;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p1}, Lhka;->g(Ljava/lang/String;Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lhjy;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lhjy;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 19
    .line 20
    :cond_0
    iget-boolean p1, p0, Lhjy;->f:Z

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lhjy;->d:Landroid/view/View;

    .line 25
    .line 26
    invoke-static {p0, v1}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final synthetic d(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhjy;->g:Lhka;

    .line 2
    .line 3
    iget-object v1, p0, Lhjy;->a:Loyz;

    .line 4
    .line 5
    iget-object v2, v1, Loyz;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, v2, p1}, Lhka;->g(Ljava/lang/String;Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object v3, v0, Lhka;->f:Ljava/util/function/Consumer;

    .line 11
    .line 12
    if-eqz v3, :cond_0

    .line 13
    .line 14
    invoke-static {v3, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-boolean v2, v1, Loyz;->j:Z

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    iget-object v2, p0, Lhjy;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 23
    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    iget-object v2, p0, Lhjy;->b:Lqxf;

    .line 27
    .line 28
    iget-object v4, p0, Lhjy;->c:Loyu;

    .line 29
    .line 30
    new-instance v5, Lhwa;

    .line 31
    .line 32
    invoke-direct {v5, v2, p1, v4, v3}, Lhwa;-><init>(Lqxf;Landroid/view/View;Loyu;I)V

    .line 33
    .line 34
    .line 35
    iput-object v5, p0, Lhjy;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 36
    .line 37
    invoke-virtual {p1, v5}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    iget-boolean p1, p0, Lhjy;->i:Z

    .line 41
    .line 42
    if-nez p1, :cond_4

    .line 43
    .line 44
    iput-boolean v3, p0, Lhjy;->i:Z

    .line 45
    .line 46
    invoke-static {v1}, Lhka;->j(Loyz;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, v0, Lhka;->i:Loki;

    .line 50
    .line 51
    iget-object v0, p0, Lhjy;->d:Landroid/view/View;

    .line 52
    .line 53
    iget v1, v1, Loyz;->s:I

    .line 54
    .line 55
    invoke-virtual {p1}, Loki;->dB()Lmrd;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    if-nez v1, :cond_3

    .line 64
    .line 65
    iget-object p1, p0, Lhjy;->e:Ljava/lang/CharSequence;

    .line 66
    .line 67
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-nez v1, :cond_4

    .line 72
    .line 73
    iget-boolean p0, p0, Lhjy;->f:Z

    .line 74
    .line 75
    if-nez p0, :cond_4

    .line 76
    .line 77
    sget-boolean p0, Lmqs;->a:Z

    .line 78
    .line 79
    if-eqz p0, :cond_2

    .line 80
    .line 81
    invoke-interface {v2, p1}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-virtual {v0, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_2
    invoke-interface {v2, p1}, Lmrd;->i(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_3
    invoke-virtual {p1}, Loki;->dB()Lmrd;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    sget-object p1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 98
    .line 99
    invoke-interface {p0, v1, p1}, Lmrd;->D(Landroid/view/View;Lj$/time/Duration;)V

    .line 100
    .line 101
    .line 102
    :cond_4
    :goto_0
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhjy;->g:Lhka;

    .line 2
    .line 3
    iget-object p0, p0, Lhjy;->a:Loyz;

    .line 4
    .line 5
    iget-object p0, p0, Loyz;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, p0, p1}, Lhka;->g(Ljava/lang/String;Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lhjy;->a:Loyz;

    .line 2
    .line 3
    iget-object p1, p1, Loyz;->D:Ljava/util/function/Consumer;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhjy;->d:Landroid/view/View;

    .line 8
    .line 9
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    iget-object p0, p0, Lhjy;->a:Loyz;

    .line 2
    .line 3
    sget-object v0, Loyr;->c:Loyr;

    .line 4
    .line 5
    invoke-static {p0, v0}, Lhka;->i(Loyz;Loyr;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Loyz;->a:Ljava/lang/String;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final i(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lhjy;->g:Lhka;

    .line 2
    .line 3
    iget-object p1, p1, Lhka;->g:Ljava/util/Set;

    .line 4
    .line 5
    iget-object p0, p0, Lhjy;->a:Loyz;

    .line 6
    .line 7
    iget-object p0, p0, Loyz;->a:Ljava/lang/String;

    .line 8
    .line 9
    invoke-interface {p1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    return-void
.end method
