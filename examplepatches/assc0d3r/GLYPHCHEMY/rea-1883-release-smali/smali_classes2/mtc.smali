.class final Lmtc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmti;


# instance fields
.field final synthetic a:Landroid/view/View;

.field final synthetic b:Lmtg;

.field final synthetic c:Lmtg;


# direct methods
.method public constructor <init>(Lmtg;Landroid/view/View;Lmtg;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lmtc;->a:Landroid/view/View;

    .line 2
    .line 3
    iput-object p3, p0, Lmtc;->c:Lmtg;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lmtc;->b:Lmtg;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(ILandroid/graphics/Rect;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lmtc;->b:Lmtg;

    .line 2
    .line 3
    iget-object v1, v0, Lmtg;->h:Landroid/view/View;

    .line 4
    .line 5
    iget-object v2, p0, Lmtc;->a:Landroid/view/View;

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-ne v1, v2, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lmtg;->p:Lmtg;

    .line 12
    .line 13
    iget-object v5, p0, Lmtc;->c:Lmtg;

    .line 14
    .line 15
    if-ne v1, v5, :cond_0

    .line 16
    .line 17
    move v1, v3

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v1, v4

    .line 20
    :goto_0
    iget-object v5, v0, Lmtg;->i:Landroid/view/View;

    .line 21
    .line 22
    if-ne v5, v2, :cond_1

    .line 23
    .line 24
    iget-object v2, v0, Lmtg;->q:Lmtg;

    .line 25
    .line 26
    iget-object p0, p0, Lmtc;->c:Lmtg;

    .line 27
    .line 28
    if-ne v2, p0, :cond_1

    .line 29
    .line 30
    move p0, v3

    .line 31
    goto :goto_1

    .line 32
    :cond_1
    move p0, v4

    .line 33
    :goto_1
    if-nez v1, :cond_2

    .line 34
    .line 35
    if-eqz p0, :cond_7

    .line 36
    .line 37
    :cond_2
    const/4 p0, -0x6

    .line 38
    if-eq p1, p0, :cond_6

    .line 39
    .line 40
    const/16 p0, 0x11

    .line 41
    .line 42
    if-eq p1, p0, :cond_5

    .line 43
    .line 44
    const/16 p0, 0x21

    .line 45
    .line 46
    if-eq p1, p0, :cond_5

    .line 47
    .line 48
    const/16 p0, 0x42

    .line 49
    .line 50
    if-eq p1, p0, :cond_5

    .line 51
    .line 52
    const/16 p0, 0x82

    .line 53
    .line 54
    if-eq p1, p0, :cond_5

    .line 55
    .line 56
    if-eq p1, v3, :cond_3

    .line 57
    .line 58
    const/4 p0, 0x2

    .line 59
    if-ne p1, p0, :cond_7

    .line 60
    .line 61
    :cond_3
    if-eq p1, v3, :cond_4

    .line 62
    .line 63
    move v3, v4

    .line 64
    :cond_4
    invoke-virtual {v0, v3, p2}, Lmtg;->i(ILandroid/graphics/Rect;)V

    .line 65
    .line 66
    .line 67
    goto :goto_2

    .line 68
    :cond_5
    invoke-virtual {v0, p1, p2}, Lmtg;->h(ILandroid/graphics/Rect;)V

    .line 69
    .line 70
    .line 71
    goto :goto_2

    .line 72
    :cond_6
    iget-object p1, v0, Lmtg;->j:Lmti;

    .line 73
    .line 74
    if-eqz p1, :cond_7

    .line 75
    .line 76
    invoke-interface {p1, p0, p2}, Lmti;->a(ILandroid/graphics/Rect;)V

    .line 77
    .line 78
    .line 79
    :cond_7
    :goto_2
    return-void
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmtc;->b:Lmtg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmtg;->B()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmtc;->b:Lmtg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmtg;->E()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
