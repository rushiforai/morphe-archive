.class public final synthetic Liww;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnKeyListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroidx/preference/SeekBarPreference;I)V
    .locals 0

    .line 1
    iput p2, p0, Liww;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Liww;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Liww;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liww;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onKey(Landroid/view/View;ILandroid/view/KeyEvent;)Z
    .locals 4

    .line 1
    iget v0, p0, Liww;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    if-eq v0, v1, :cond_2

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_0

    .line 11
    .line 12
    const/4 p1, 0x4

    .line 13
    if-ne p2, p1, :cond_5

    .line 14
    .line 15
    iget-object p0, p0, Liww;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lvsi;

    .line 18
    .line 19
    iget-object p1, p0, Lvsi;->d:Landroid/content/Context;

    .line 20
    .line 21
    iget-object p2, p0, Lvsi;->k:Ljava/lang/String;

    .line 22
    .line 23
    iget-object p3, p0, Lvsi;->h:Labge;

    .line 24
    .line 25
    iget-object v0, p0, Lvsi;->f:Labfp;

    .line 26
    .line 27
    invoke-static {v0}, Lvrk;->l(Labfp;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-virtual {p0, p1, p2, p3, v0}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Lvsi;->b:Lvsh;

    .line 35
    .line 36
    invoke-interface {p1}, Lvsh;->dismissAllowingStateLoss()V

    .line 37
    .line 38
    .line 39
    iget-boolean p0, p0, Lvsi;->j:Z

    .line 40
    .line 41
    if-eqz p0, :cond_5

    .line 42
    .line 43
    return v1

    .line 44
    :cond_0
    new-instance p2, Lrxm;

    .line 45
    .line 46
    const-string v0, "NestaSuperInsertItemProvider.onKey"

    .line 47
    .line 48
    invoke-direct {p2, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Liww;->a:Ljava/lang/Object;

    .line 52
    .line 53
    :try_start_0
    instance-of v0, p1, Ldmy;

    .line 54
    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    check-cast p1, Ldmy;

    .line 58
    .line 59
    new-instance v0, Ldqv;

    .line 60
    .line 61
    invoke-direct {v0, p3}, Ldqv;-><init>(Landroid/view/KeyEvent;)V

    .line 62
    .line 63
    .line 64
    invoke-static {v0}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 65
    .line 66
    .line 67
    move-result-object p3

    .line 68
    invoke-static {p0, p3}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-virtual {p1, p0}, Ldmy;->m(Ljava/util/Set;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    move v1, v2

    .line 77
    :goto_0
    invoke-virtual {p2}, Lrxm;->close()V

    .line 78
    .line 79
    .line 80
    goto :goto_4

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    :try_start_1
    invoke-virtual {p2}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :catchall_1
    move-exception p1

    .line 87
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    :goto_1
    throw p0

    .line 91
    :cond_2
    invoke-virtual {p3}, Landroid/view/KeyEvent;->getAction()I

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    if-nez p1, :cond_5

    .line 96
    .line 97
    iget-object p0, p0, Liww;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Landroidx/preference/SeekBarPreference;

    .line 100
    .line 101
    iget-boolean p1, p0, Landroidx/preference/SeekBarPreference;->e:Z

    .line 102
    .line 103
    if-nez p1, :cond_3

    .line 104
    .line 105
    const/16 p1, 0x15

    .line 106
    .line 107
    if-eq p2, p1, :cond_5

    .line 108
    .line 109
    const/16 p1, 0x16

    .line 110
    .line 111
    if-eq p2, p1, :cond_5

    .line 112
    .line 113
    :cond_3
    const/16 p1, 0x17

    .line 114
    .line 115
    if-eq p2, p1, :cond_5

    .line 116
    .line 117
    const/16 p1, 0x42

    .line 118
    .line 119
    if-eq p2, p1, :cond_5

    .line 120
    .line 121
    iget-object p0, p0, Landroidx/preference/SeekBarPreference;->d:Landroid/widget/SeekBar;

    .line 122
    .line 123
    if-nez p0, :cond_4

    .line 124
    .line 125
    const-string p0, "SeekBarPreference"

    .line 126
    .line 127
    const-string p1, "SeekBar view is null and hence cannot be adjusted."

    .line 128
    .line 129
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 130
    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_4
    invoke-virtual {p0, p2, p3}, Landroid/widget/SeekBar;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 134
    .line 135
    .line 136
    move-result v1

    .line 137
    goto :goto_4

    .line 138
    :cond_5
    :goto_2
    move v1, v2

    .line 139
    goto :goto_4

    .line 140
    :cond_6
    new-instance p2, Lrxm;

    .line 141
    .line 142
    const-string v0, "BrowsingHistorySuperInsertItemProvider.onKey"

    .line 143
    .line 144
    invoke-direct {p2, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    iget-object p0, p0, Liww;->a:Ljava/lang/Object;

    .line 148
    .line 149
    :try_start_2
    instance-of v0, p1, Ldmy;

    .line 150
    .line 151
    if-eqz v0, :cond_7

    .line 152
    .line 153
    check-cast p1, Ldmy;

    .line 154
    .line 155
    new-instance v0, Ldqv;

    .line 156
    .line 157
    invoke-direct {v0, p3}, Ldqv;-><init>(Landroid/view/KeyEvent;)V

    .line 158
    .line 159
    .line 160
    invoke-static {v0}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 161
    .line 162
    .line 163
    move-result-object p3

    .line 164
    invoke-static {p0, p3}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-virtual {p1, p0}, Ldmy;->m(Ljava/util/Set;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 169
    .line 170
    .line 171
    goto :goto_3

    .line 172
    :cond_7
    move v1, v2

    .line 173
    :goto_3
    invoke-virtual {p2}, Lrxm;->close()V

    .line 174
    .line 175
    .line 176
    :goto_4
    return v1

    .line 177
    :catchall_2
    move-exception p0

    .line 178
    :try_start_3
    invoke-virtual {p2}, Lrxm;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 179
    .line 180
    .line 181
    goto :goto_5

    .line 182
    :catchall_3
    move-exception p1

    .line 183
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 184
    .line 185
    .line 186
    :goto_5
    throw p0
.end method
