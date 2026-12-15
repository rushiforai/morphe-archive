.class public final synthetic Lpre;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLongClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/search/widget/SearchCandidateListHolderView;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpre;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpre;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Lprf;I)V
    .locals 0

    .line 12
    iput p2, p0, Lpre;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpre;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onLongClick(Landroid/view/View;)Z
    .locals 8

    .line 1
    iget v0, p0, Lpre;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lpre;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/widget/SearchCandidateListHolderView;

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/widget/SearchCandidateListHolderView;->f:Ljni;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/widget/SearchCandidateListHolderView;->b:Ljava/util/List;

    .line 16
    .line 17
    invoke-interface {v0, p1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-ltz p1, :cond_1

    .line 22
    .line 23
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/widget/SearchCandidateListHolderView;->f:Ljni;

    .line 24
    .line 25
    iget-object v0, p0, Ljni;->c:Lnrb;

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-object v0, p0, Ljni;->b:Ljava/util/List;

    .line 30
    .line 31
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-ge p1, v0, :cond_0

    .line 36
    .line 37
    iget-object v0, p0, Ljni;->c:Lnrb;

    .line 38
    .line 39
    iget-object p0, p0, Ljni;->b:Ljava/util/List;

    .line 40
    .line 41
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lozm;

    .line 46
    .line 47
    iget-object p1, p0, Lozm;->d:Ljava/lang/CharSequence;

    .line 48
    .line 49
    invoke-static {p1}, Lkvl;->ag(Ljava/lang/CharSequence;)I

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    iget-object v3, v0, Lnrb;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;

    .line 56
    .line 57
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->b:Lqhw;

    .line 58
    .line 59
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->H()I

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    sget-object v6, Lgyn;->o:Lgyn;

    .line 64
    .line 65
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    const/4 v7, 0x2

    .line 70
    new-array v7, v7, [Ljava/lang/Object;

    .line 71
    .line 72
    aput-object v5, v7, v2

    .line 73
    .line 74
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    aput-object v2, v7, v1

    .line 79
    .line 80
    invoke-interface {v4, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    const/4 v2, 0x3

    .line 84
    if-ne p1, v2, :cond_3

    .line 85
    .line 86
    iget-object p1, v3, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 87
    .line 88
    if-eqz p1, :cond_3

    .line 89
    .line 90
    iget-object p1, v0, Lnrb;->b:Ljava/lang/Object;

    .line 91
    .line 92
    new-instance v0, Ljnl;

    .line 93
    .line 94
    invoke-direct {v0, v3, p0}, Ljnl;-><init>(Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;Lozm;)V

    .line 95
    .line 96
    .line 97
    iput-object v0, v3, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->c:Lndy;

    .line 98
    .line 99
    iget-object p0, v3, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->c:Lndy;

    .line 100
    .line 101
    invoke-virtual {p0}, Lndy;->g()V

    .line 102
    .line 103
    .line 104
    sget-object p0, Lnds;->a:Lndt;

    .line 105
    .line 106
    check-cast p1, Landroid/content/Context;

    .line 107
    .line 108
    const-string v0, "DeleteSearchHistory"

    .line 109
    .line 110
    invoke-interface {p0, p1, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_0
    sget-object v0, Ljni;->a:Lxhg;

    .line 115
    .line 116
    sget-object v2, Lood;->a:Lood;

    .line 117
    .line 118
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    const/16 v2, 0x109

    .line 123
    .line 124
    const-string v3, "SearchCandidateListController.java"

    .line 125
    .line 126
    const-string v4, "com/google/android/apps/inputmethod/libs/search/keyboard/SearchCandidateListController"

    .line 127
    .line 128
    const-string v5, "onRequestDeleteCandidate"

    .line 129
    .line 130
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    check-cast v0, Lxhd;

    .line 135
    .line 136
    iget-object p0, p0, Ljni;->b:Ljava/util/List;

    .line 137
    .line 138
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    const-string v2, "Tried to delete a candidate at position %d [size=%d]"

    .line 143
    .line 144
    invoke-interface {v0, v2, p1, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_1
    move v1, v2

    .line 149
    goto :goto_0

    .line 150
    :cond_2
    check-cast p0, Lprf;

    .line 151
    .line 152
    iget-object p0, p0, Lprf;->j:Lpsd;

    .line 153
    .line 154
    invoke-static {p0}, Lprf;->f(Lpsd;)V

    .line 155
    .line 156
    .line 157
    :cond_3
    :goto_0
    return v1
.end method
