.class public final synthetic Losh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lwyx;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhzh;Lotf;Lwyx;Lrco;Lotd;Lote;I)V
    .locals 0

    .line 1
    iput p7, p0, Losh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Losh;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Losh;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Losh;->a:Lwyx;

    .line 11
    .line 12
    iput-object p4, p0, Losh;->f:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Losh;->d:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Losh;->b:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public synthetic constructor <init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;I)V
    .locals 0

    .line 19
    iput p7, p0, Losh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Losh;->b:Ljava/lang/Object;

    iput-object p2, p0, Losh;->c:Ljava/lang/Object;

    iput-object p3, p0, Losh;->a:Lwyx;

    iput-object p4, p0, Losh;->d:Ljava/lang/Object;

    iput-object p5, p0, Losh;->e:Ljava/lang/Object;

    iput-object p6, p0, Losh;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Losh;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Losh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Losk;

    .line 11
    .line 12
    iget-object v0, v0, Losk;->c:Lotg;

    .line 13
    .line 14
    iget-object v5, p0, Losh;->f:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v1, p0, Losh;->e:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v2, p0, Losh;->d:Ljava/lang/Object;

    .line 19
    .line 20
    move-object v3, v2

    .line 21
    iget-object v2, p0, Losh;->a:Lwyx;

    .line 22
    .line 23
    iget-object p0, p0, Losh;->c:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Landroid/content/Context;

    .line 26
    .line 27
    check-cast v3, Landroid/view/inputmethod/EditorInfo;

    .line 28
    .line 29
    move-object v4, v1

    .line 30
    check-cast v4, Lotd;

    .line 31
    .line 32
    move-object v1, p0

    .line 33
    invoke-interface/range {v0 .. v5}, Lotg;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Losh;->f:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v0, Lrco;

    .line 41
    .line 42
    iget-object v0, v0, Lrco;->h:Lwyx;

    .line 43
    .line 44
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    new-instance v1, Lhro;

    .line 49
    .line 50
    const/16 v2, 0x14

    .line 51
    .line 52
    invoke-direct {v1, v2}, Lhro;-><init>(I)V

    .line 53
    .line 54
    .line 55
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    iget-object v1, p0, Losh;->a:Lwyx;

    .line 60
    .line 61
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-static {v0, v1}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 70
    .line 71
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    move-object v2, v0

    .line 76
    check-cast v2, Lwyx;

    .line 77
    .line 78
    iget-object v0, p0, Losh;->c:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v0, Lhzh;

    .line 81
    .line 82
    iget-object v3, v0, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 83
    .line 84
    iget-object v1, v0, Lhzh;->b:Landroid/content/Context;

    .line 85
    .line 86
    iget-object v5, p0, Losh;->b:Ljava/lang/Object;

    .line 87
    .line 88
    iget-object v0, p0, Losh;->d:Ljava/lang/Object;

    .line 89
    .line 90
    move-object v4, v0

    .line 91
    iget-object v0, p0, Losh;->e:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast v4, Lotd;

    .line 94
    .line 95
    invoke-interface/range {v0 .. v5}, Lotf;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    goto :goto_0

    .line 100
    :cond_1
    iget-object v0, p0, Losh;->b:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v0, Losk;

    .line 103
    .line 104
    iget-object v0, v0, Losk;->b:Lotg;

    .line 105
    .line 106
    iget-object v5, p0, Losh;->f:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object v1, p0, Losh;->e:Ljava/lang/Object;

    .line 109
    .line 110
    iget-object v2, p0, Losh;->d:Ljava/lang/Object;

    .line 111
    .line 112
    move-object v3, v2

    .line 113
    iget-object v2, p0, Losh;->a:Lwyx;

    .line 114
    .line 115
    iget-object p0, p0, Losh;->c:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Landroid/content/Context;

    .line 118
    .line 119
    check-cast v3, Landroid/view/inputmethod/EditorInfo;

    .line 120
    .line 121
    move-object v4, v1

    .line 122
    check-cast v4, Lotd;

    .line 123
    .line 124
    move-object v1, p0

    .line 125
    invoke-interface/range {v0 .. v5}, Lotg;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    :goto_0
    return-object p0
.end method
