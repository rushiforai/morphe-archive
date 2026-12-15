.class public final synthetic Lmqy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacid;II)V
    .locals 0

    .line 1
    iput p3, p0, Lmqy;->$cid:I

    .line 2
    .line 3
    iput p2, p0, Lmqy;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lmqy;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 14
    iput p3, p0, Lmqy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmqy;->b:Ljava/lang/Object;

    iput p2, p0, Lmqy;->a:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lmqy;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    iget v0, p0, Lmqy;->a:I

    .line 18
    .line 19
    iget-object p0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lacid;

    .line 22
    .line 23
    iget-object p0, p0, Lacid;->f:Lachb;

    .line 24
    .line 25
    invoke-interface {p0, v0}, Lachb;->g(I)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v0, Lpgv;

    .line 32
    .line 33
    iget-object v0, v0, Lpgv;->a:Lpgw;

    .line 34
    .line 35
    iget p0, p0, Lmqy;->a:I

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Lpgw;->e(I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    sget-object v0, Lpfp;->a:Lxhg;

    .line 42
    .line 43
    iget v0, p0, Lmqy;->a:I

    .line 44
    .line 45
    sget-object v1, Lpfu;->a:Lxhg;

    .line 46
    .line 47
    const-string v1, "InputConnectionUtil.performEditorAction"

    .line 48
    .line 49
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 53
    .line 54
    :try_start_0
    sget-object v1, Lpfu;->b:Locc;

    .line 55
    .line 56
    const-string v2, "performEditorAction(%d)"

    .line 57
    .line 58
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v1, v2, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->performEditorAction(I)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 66
    .line 67
    .line 68
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :catchall_0
    move-exception p0

    .line 73
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 74
    .line 75
    .line 76
    throw p0

    .line 77
    :cond_2
    iget v0, p0, Lmqy;->a:I

    .line 78
    .line 79
    iget-object p0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lpaq;

    .line 82
    .line 83
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 84
    .line 85
    invoke-interface {p0, v0}, Lpac;->G(I)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_3
    iget v0, p0, Lmqy;->a:I

    .line 90
    .line 91
    iget-object p0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p0, Lbku;

    .line 94
    .line 95
    invoke-virtual {p0, v0}, Lbku;->a(I)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    iget-object v0, p0, Lmqy;->b:Ljava/lang/Object;

    .line 100
    .line 101
    check-cast v0, Lmrb;

    .line 102
    .line 103
    iget-object v2, v0, Lmrb;->c:Landroid/view/accessibility/AccessibilityManager;

    .line 104
    .line 105
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityManager;->isEnabled()Z

    .line 106
    .line 107
    .line 108
    move-result v3

    .line 109
    iput-boolean v3, v0, Lmrb;->f:Z

    .line 110
    .line 111
    iget-boolean v3, v0, Lmrb;->f:Z

    .line 112
    .line 113
    const/4 v4, 0x0

    .line 114
    if-eqz v3, :cond_5

    .line 115
    .line 116
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityManager;->isTouchExplorationEnabled()Z

    .line 117
    .line 118
    .line 119
    move-result v2

    .line 120
    if-nez v2, :cond_6

    .line 121
    .line 122
    :cond_5
    move v1, v4

    .line 123
    :cond_6
    iget p0, p0, Lmqy;->a:I

    .line 124
    .line 125
    invoke-virtual {v0, v1}, Lmrb;->l(Z)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v0}, Lmrb;->n()V

    .line 129
    .line 130
    .line 131
    add-int/lit8 p0, p0, -0x1

    .line 132
    .line 133
    invoke-virtual {v0, p0}, Lmrb;->u(I)V

    .line 134
    .line 135
    .line 136
    :goto_0
    return-void
.end method
