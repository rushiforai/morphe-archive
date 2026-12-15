.class public final synthetic Ljvx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field public final synthetic a:Ljwc;

.field public final synthetic b:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic c:Lkbf;

.field public final synthetic d:I


# direct methods
.method public synthetic constructor <init>(Ljwc;Landroid/view/inputmethod/EditorInfo;Lkbf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljvx;->a:Ljwc;

    .line 5
    .line 6
    iput-object p2, p0, Ljvx;->b:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    iput-object p3, p0, Ljvx;->c:Lkbf;

    .line 9
    .line 10
    const/4 p1, 0x2

    .line 11
    iput p1, p0, Ljvx;->d:I

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 6

    .line 1
    check-cast p1, Ljwe;

    .line 2
    .line 3
    check-cast p2, Ljava/lang/Integer;

    .line 4
    .line 5
    iget-object v0, p1, Ljwe;->b:Ljwi;

    .line 6
    .line 7
    iget-object v1, p0, Ljvx;->a:Ljwc;

    .line 8
    .line 9
    sget-object v2, Ljwi;->b:Ljwi;

    .line 10
    .line 11
    if-ne v0, v2, :cond_0

    .line 12
    .line 13
    iget-object v3, v1, Ljwc;->j:Lgtt;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v3, v1, Ljwc;->i:Lgtt;

    .line 17
    .line 18
    :goto_0
    iget-object v4, p0, Ljvx;->c:Lkbf;

    .line 19
    .line 20
    iget-object p0, p0, Ljvx;->b:Landroid/view/inputmethod/EditorInfo;

    .line 21
    .line 22
    if-ne v0, v2, :cond_1

    .line 23
    .line 24
    const v0, 0x7f140426

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    const v0, 0x7f14043d

    .line 29
    .line 30
    .line 31
    :goto_1
    iget-object v2, v1, Ljwc;->h:Lgto;

    .line 32
    .line 33
    iget-object p1, p1, Ljwe;->a:Lgtr;

    .line 34
    .line 35
    iget-object p1, p1, Lgtr;->a:Lozf;

    .line 36
    .line 37
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    invoke-virtual {v5, p1}, Lgtj;->f(Lozf;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    invoke-virtual {v5, p1}, Lgtj;->h(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5, p0}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v5, v3}, Lgtj;->i(Lgtt;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v5, v0}, Lgtj;->c(I)V

    .line 58
    .line 59
    .line 60
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    new-instance p0, Ljpy;

    .line 64
    .line 65
    const/16 p1, 0x12

    .line 66
    .line 67
    invoke-direct {p0, v4, p1}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    iput-object p0, v5, Lgtj;->c:Ljava/util/function/Consumer;

    .line 71
    .line 72
    invoke-virtual {v5}, Lgtj;->a()Lgtk;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-virtual {v2, p0}, Lgto;->a(Lgtk;)Lorm;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance p1, Lorv;

    .line 81
    .line 82
    invoke-direct {p1}, Lorv;-><init>()V

    .line 83
    .line 84
    .line 85
    new-instance p2, Lezn;

    .line 86
    .line 87
    const/4 v0, 0x5

    .line 88
    invoke-direct {p2, v1, v0}, Lezn;-><init>(Ljwc;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1, p2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 92
    .line 93
    .line 94
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    iget-object p2, p2, Lnqa;->b:Lycf;

    .line 99
    .line 100
    iput-object p2, p1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 101
    .line 102
    invoke-virtual {p1}, Lorv;->a()Lorh;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    invoke-virtual {p0, p1}, Lorm;->E(Lorh;)V

    .line 107
    .line 108
    .line 109
    const/4 p0, 0x0

    .line 110
    invoke-interface {v4, p0}, Lkbf;->g(Z)V

    .line 111
    .line 112
    .line 113
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
