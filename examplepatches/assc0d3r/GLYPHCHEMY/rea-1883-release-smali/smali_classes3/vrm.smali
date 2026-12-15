.class public final synthetic Lvrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbnw;


# instance fields
.field public final synthetic a:Z

.field public final synthetic b:Z

.field public final synthetic c:Z

.field public final synthetic d:Z

.field public final synthetic e:Lbkz;

.field public final synthetic f:Landroid/view/View;


# direct methods
.method public synthetic constructor <init>(ZZZZLbkz;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lvrm;->a:Z

    .line 5
    .line 6
    iput-boolean p2, p0, Lvrm;->b:Z

    .line 7
    .line 8
    iput-boolean p3, p0, Lvrm;->c:Z

    .line 9
    .line 10
    iput-boolean p4, p0, Lvrm;->d:Z

    .line 11
    .line 12
    iput-object p5, p0, Lvrm;->e:Lbkz;

    .line 13
    .line 14
    iput-object p6, p0, Lvrm;->f:Landroid/view/View;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;Lbqj;)Lbqj;
    .locals 7

    .line 1
    const-string v0, "<unused var>"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean p1, p0, Lvrm;->a:Z

    .line 7
    .line 8
    const/16 v0, 0x28f

    .line 9
    .line 10
    invoke-virtual {p2, v0}, Lbqj;->f(I)Lbkz;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget p1, v0, Lbkz;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move p1, v1

    .line 21
    :goto_0
    iget-boolean v2, p0, Lvrm;->b:Z

    .line 22
    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    iget v2, v0, Lbkz;->c:I

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    move v2, v1

    .line 29
    :goto_1
    iget-boolean v3, p0, Lvrm;->c:Z

    .line 30
    .line 31
    if-eqz v3, :cond_2

    .line 32
    .line 33
    iget v3, v0, Lbkz;->d:I

    .line 34
    .line 35
    goto :goto_2

    .line 36
    :cond_2
    move v3, v1

    .line 37
    :goto_2
    iget-boolean v4, p0, Lvrm;->d:Z

    .line 38
    .line 39
    if-eqz v4, :cond_3

    .line 40
    .line 41
    iget v1, v0, Lbkz;->e:I

    .line 42
    .line 43
    :cond_3
    iget-object v0, p0, Lvrm;->f:Landroid/view/View;

    .line 44
    .line 45
    iget-object p0, p0, Lvrm;->e:Lbkz;

    .line 46
    .line 47
    invoke-static {p1, v2, v3, v1}, Lbkz;->e(IIII)Lbkz;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    iget v1, p1, Lbkz;->b:I

    .line 52
    .line 53
    iget v2, p1, Lbkz;->c:I

    .line 54
    .line 55
    iget v3, p1, Lbkz;->d:I

    .line 56
    .line 57
    iget p1, p1, Lbkz;->e:I

    .line 58
    .line 59
    iget v4, p0, Lbkz;->b:I

    .line 60
    .line 61
    add-int/2addr v4, v1

    .line 62
    iget v5, p0, Lbkz;->c:I

    .line 63
    .line 64
    add-int/2addr v5, v2

    .line 65
    iget v6, p0, Lbkz;->d:I

    .line 66
    .line 67
    add-int/2addr v6, v3

    .line 68
    iget p0, p0, Lbkz;->e:I

    .line 69
    .line 70
    add-int/2addr p0, p1

    .line 71
    invoke-static {v4, v5, v6, p0}, Lbkz;->e(IIII)Lbkz;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    iget v4, p0, Lbkz;->b:I

    .line 76
    .line 77
    iget v5, p0, Lbkz;->c:I

    .line 78
    .line 79
    iget v6, p0, Lbkz;->d:I

    .line 80
    .line 81
    iget p0, p0, Lbkz;->e:I

    .line 82
    .line 83
    invoke-virtual {v0, v4, v5, v6, p0}, Landroid/view/View;->setPadding(IIII)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p2, v1, v2, v3, p1}, Lbqj;->m(IIII)Lbqj;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    return-object p0
.end method
