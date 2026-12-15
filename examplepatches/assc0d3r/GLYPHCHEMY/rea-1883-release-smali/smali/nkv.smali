.class final Lnkv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Z

.field public c:Z

.field private final d:Ljava/util/function/Supplier;

.field private e:Landroid/view/View;


# direct methods
.method public constructor <init>(Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnkv;->d:Ljava/util/function/Supplier;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method final a()V
    .locals 5

    .line 1
    iget-object v0, p0, Lnkv;->d:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqxf;

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    iget-object v1, p0, Lnkv;->e:Landroid/view/View;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    const v1, 0x7f0e00a8

    .line 16
    .line 17
    .line 18
    invoke-interface {v0, v1}, Lqxf;->c(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iput-object v1, p0, Lnkv;->e:Landroid/view/View;

    .line 23
    .line 24
    :cond_0
    iget-boolean v2, p0, Lnkv;->a:Z

    .line 25
    .line 26
    if-eqz v2, :cond_2

    .line 27
    .line 28
    iget-boolean v2, p0, Lnkv;->c:Z

    .line 29
    .line 30
    if-eqz v2, :cond_2

    .line 31
    .line 32
    sget-object v1, Lmsb;->c:Lomh;

    .line 33
    .line 34
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Ljava/lang/Long;

    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    invoke-static {}, Ltsh;->t()I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    const/16 v3, 0x442

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    if-lez v1, :cond_1

    .line 52
    .line 53
    if-le v2, v1, :cond_1

    .line 54
    .line 55
    sub-int v4, v1, v2

    .line 56
    .line 57
    const v3, 0x8542

    .line 58
    .line 59
    .line 60
    :cond_1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    iget-object v2, p0, Lnkv;->e:Landroid/view/View;

    .line 65
    .line 66
    invoke-virtual {v1, v2}, Lqye;->F(Landroid/view/View;)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v0}, Lqxf;->a()Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-virtual {v1, v2}, Lqye;->e(Landroid/view/View;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v1, v3}, Lqye;->w(I)V

    .line 77
    .line 78
    .line 79
    const/4 v2, 0x1

    .line 80
    invoke-virtual {v1, v2}, Lqye;->x(Z)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, v4}, Lqye;->L(I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1}, Lqye;->c()Lqyi;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-interface {v0, v1}, Lqxf;->v(Lqyi;)V

    .line 91
    .line 92
    .line 93
    iget-object p0, p0, Lnkv;->e:Landroid/view/View;

    .line 94
    .line 95
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_2
    invoke-interface {v0, v1}, Lqxf;->h(Landroid/view/View;)V

    .line 100
    .line 101
    .line 102
    :cond_3
    :goto_0
    return-void
.end method
