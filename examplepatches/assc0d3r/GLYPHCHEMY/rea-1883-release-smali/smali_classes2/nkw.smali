.class public final Lnkw;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnkw;->a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 4

    .line 1
    const/4 p3, 0x0

    .line 2
    const/4 p4, 0x1

    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    move p2, p4

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    move p2, p3

    .line 8
    :goto_0
    invoke-static {p1, p2}, Lnoe;->d(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iget-object p0, p0, Lnkw;->a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 13
    .line 14
    if-eqz p1, :cond_3

    .line 15
    .line 16
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->a:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 17
    .line 18
    if-eqz p1, :cond_4

    .line 19
    .line 20
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->o:Landroid/content/Context;

    .line 21
    .line 22
    invoke-static {p2}, Lnoe;->e(Landroid/content/Context;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_4

    .line 27
    .line 28
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const v1, 0x7f1408f2

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1, p3}, Lcgm;->x(IZ)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_1

    .line 40
    .line 41
    const-string v1, "toolbar_drag_tooltip_shown_times"

    .line 42
    .line 43
    invoke-virtual {v0, v1, p3}, Lcgm;->b(Ljava/lang/String;I)I

    .line 44
    .line 45
    .line 46
    move-result p3

    .line 47
    int-to-long v0, p3

    .line 48
    const-wide/16 v2, 0x2

    .line 49
    .line 50
    cmp-long p3, v0, v2

    .line 51
    .line 52
    if-gez p3, :cond_4

    .line 53
    .line 54
    invoke-static {p2}, Lnok;->a(Landroid/content/Context;)Lj$/time/Duration;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    const-wide/16 v2, 0x12c

    .line 59
    .line 60
    mul-long/2addr v0, v2

    .line 61
    const-wide/16 v2, 0x5

    .line 62
    .line 63
    add-long/2addr v0, v2

    .line 64
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p3, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 69
    .line 70
    .line 71
    move-result p3

    .line 72
    if-ltz p3, :cond_4

    .line 73
    .line 74
    :cond_1
    iget-object p3, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->d:Lnxo;

    .line 75
    .line 76
    if-nez p3, :cond_2

    .line 77
    .line 78
    iget-object p3, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->p:Lqml;

    .line 79
    .line 80
    new-instance v0, Lnxo;

    .line 81
    .line 82
    invoke-interface {p3}, Lqml;->k()Lqhw;

    .line 83
    .line 84
    .line 85
    move-result-object p3

    .line 86
    invoke-direct {v0, p2, p3}, Lnxo;-><init>(Landroid/content/Context;Lqhw;)V

    .line 87
    .line 88
    .line 89
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->d:Lnxo;

    .line 90
    .line 91
    :cond_2
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->d:Lnxo;

    .line 92
    .line 93
    iput-boolean p4, p0, Lnxo;->a:Z

    .line 94
    .line 95
    invoke-static {}, Lnod;->a()Lnob;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    const-string p3, "toolbar_drag_toolbar_tooltip"

    .line 100
    .line 101
    iput-object p3, p2, Lnob;->a:Ljava/lang/String;

    .line 102
    .line 103
    invoke-virtual {p2, p4}, Lnob;->f(Z)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p2, p1}, Lnob;->b(Landroid/view/View;)V

    .line 107
    .line 108
    .line 109
    const p1, 0x7f0804f5

    .line 110
    .line 111
    .line 112
    invoke-virtual {p2, p1}, Lnob;->k(I)V

    .line 113
    .line 114
    .line 115
    const p1, 0x7f1411f5

    .line 116
    .line 117
    .line 118
    invoke-virtual {p2, p1}, Lnob;->l(I)V

    .line 119
    .line 120
    .line 121
    sget-object p1, Lnoe;->a:Lj$/time/Duration;

    .line 122
    .line 123
    invoke-virtual {p2, p1}, Lnob;->d(Lj$/time/Duration;)V

    .line 124
    .line 125
    .line 126
    new-instance p1, Lnbe;

    .line 127
    .line 128
    const/4 p3, 0x7

    .line 129
    invoke-direct {p1, p0, p3}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 130
    .line 131
    .line 132
    iput-object p1, p2, Lnob;->e:Ljava/lang/Runnable;

    .line 133
    .line 134
    new-instance p1, Lnbe;

    .line 135
    .line 136
    const/16 p3, 0x8

    .line 137
    .line 138
    invoke-direct {p1, p0, p3}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    iput-object p1, p2, Lnob;->f:Ljava/lang/Runnable;

    .line 142
    .line 143
    sget-object p1, Lnoe;->b:Lj$/time/Duration;

    .line 144
    .line 145
    iput-object p1, p2, Lnob;->d:Lj$/time/Duration;

    .line 146
    .line 147
    invoke-virtual {p2, p4}, Lnob;->c(Z)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p2}, Lnob;->a()Lnod;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    iput-object p1, p0, Lnxo;->d:Ljava/lang/Object;

    .line 155
    .line 156
    iget-object p0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast p0, Lnod;

    .line 159
    .line 160
    invoke-static {p0}, Lnny;->a(Lnod;)V

    .line 161
    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->b()V

    .line 165
    .line 166
    .line 167
    :cond_4
    :goto_1
    return-void
.end method
