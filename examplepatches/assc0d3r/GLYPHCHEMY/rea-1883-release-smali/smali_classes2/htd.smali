.class public final synthetic Lhtd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lhtf;

.field public final synthetic b:I

.field public final synthetic c:Lovu;

.field public final synthetic d:Lhte;

.field public final synthetic e:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lhtf;ILovu;Lhte;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhtd;->a:Lhtf;

    .line 5
    .line 6
    iput p2, p0, Lhtd;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lhtd;->c:Lovu;

    .line 9
    .line 10
    iput-object p4, p0, Lhtd;->d:Lhte;

    .line 11
    .line 12
    iput-object p5, p0, Lhtd;->e:Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget-object v0, p0, Lhtd;->a:Lhtf;

    .line 2
    .line 3
    iget-object v1, v0, Lhtf;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget v2, p0, Lhtd;->b:I

    .line 10
    .line 11
    if-ne v1, v2, :cond_2

    .line 12
    .line 13
    iget-object v0, v0, Lhtf;->h:Lacjv;

    .line 14
    .line 15
    invoke-virtual {v0}, Lacjv;->af()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_2

    .line 20
    .line 21
    iget-object v1, p0, Lhtd;->c:Lovu;

    .line 22
    .line 23
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v0, Lhsn;

    .line 26
    .line 27
    invoke-virtual {v0}, Lhsn;->f()Lovu;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    if-ne v2, v1, :cond_2

    .line 32
    .line 33
    iget-object v1, p0, Lhtd;->e:Ljava/lang/String;

    .line 34
    .line 35
    iget-object p0, p0, Lhtd;->d:Lhte;

    .line 36
    .line 37
    iget-object v2, p0, Lhte;->a:Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    iget-boolean v1, p0, Lhte;->b:Z

    .line 43
    .line 44
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    iget-object v3, v0, Lhsn;->l:Lhsm;

    .line 49
    .line 50
    sget-object v4, Lhsm;->b:Lhsm;

    .line 51
    .line 52
    if-ne v3, v4, :cond_2

    .line 53
    .line 54
    invoke-virtual {v0}, Lhsn;->f()Lovu;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    iget-object v4, v0, Lhsn;->m:Lovu;

    .line 59
    .line 60
    if-ne v3, v4, :cond_2

    .line 61
    .line 62
    iget-object v0, v0, Lhsn;->G:Lhrk;

    .line 63
    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    const-string v3, "Expected in UI thread, but not."

    .line 67
    .line 68
    invoke-static {v3}, Lpjh;->aC(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iget-object v3, v0, Lhrk;->e:Ljava/util/List;

    .line 72
    .line 73
    iget-object v4, v0, Lhrk;->m:Lhrj;

    .line 74
    .line 75
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    const/4 v5, 0x1

    .line 80
    if-ne v3, v5, :cond_2

    .line 81
    .line 82
    if-eqz v4, :cond_2

    .line 83
    .line 84
    const/4 v3, 0x0

    .line 85
    if-nez v1, :cond_1

    .line 86
    .line 87
    iget v1, v4, Lhrj;->w:I

    .line 88
    .line 89
    iget-object v6, v4, Lhrj;->u:Lhxx;

    .line 90
    .line 91
    invoke-interface {v6, v1}, Lhxx;->v(I)V

    .line 92
    .line 93
    .line 94
    iget-boolean v1, v4, Lhrj;->y:Z

    .line 95
    .line 96
    if-eqz v1, :cond_0

    .line 97
    .line 98
    new-instance v1, Lhrc;

    .line 99
    .line 100
    const/4 v7, 0x2

    .line 101
    invoke-direct {v1, v0, v7}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v6, v1}, Lhxx;->s(Ljava/lang/Runnable;)V

    .line 105
    .line 106
    .line 107
    :cond_0
    invoke-interface {v6, v2}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 108
    .line 109
    .line 110
    const/16 v1, 0x8

    .line 111
    .line 112
    invoke-virtual {v4, v1}, Lhrj;->I(I)V

    .line 113
    .line 114
    .line 115
    iget-object v6, v0, Lhrk;->o:Lhsn;

    .line 116
    .line 117
    invoke-virtual {v6, v1}, Lhsn;->B(I)V

    .line 118
    .line 119
    .line 120
    iget-object v1, v4, Lhrj;->s:Landroid/view/View;

    .line 121
    .line 122
    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 123
    .line 124
    .line 125
    iget-object v1, v0, Lhrk;->d:Landroid/content/Context;

    .line 126
    .line 127
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    const v6, 0x7f070a3a

    .line 132
    .line 133
    .line 134
    invoke-virtual {v1, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    iget-object v6, v4, Lhrj;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 139
    .line 140
    invoke-virtual {v6, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->y(I)V

    .line 141
    .line 142
    .line 143
    :cond_1
    iget-object v1, v4, Lhrj;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 144
    .line 145
    invoke-virtual {v1}, Landroidx/core/widget/NestedScrollView;->getScrollY()I

    .line 146
    .line 147
    .line 148
    move-result v6

    .line 149
    invoke-virtual {v1}, Landroidx/core/widget/NestedScrollView;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 150
    .line 151
    .line 152
    move-result-object v7

    .line 153
    new-instance v8, Lhrh;

    .line 154
    .line 155
    invoke-direct {v8, v0, v1, v6, v3}, Lhrh;-><init>(Lhrk;Landroidx/core/widget/NestedScrollView;II)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v7, v8}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 159
    .line 160
    .line 161
    iget-object v0, v4, Lhrj;->u:Lhxx;

    .line 162
    .line 163
    invoke-interface {v0, v2}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 164
    .line 165
    .line 166
    iput-boolean v5, p0, Lhte;->b:Z

    .line 167
    .line 168
    :cond_2
    return-void
.end method
