.class public Laf;
.super Lmr;
.source "PG"


# instance fields
.field a:Z

.field b:Z

.field c:Z

.field public final d:Lcdc;

.field public final e:Llhc;


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lmr;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lae;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lae;-><init>(Laf;)V

    .line 7
    .line 8
    .line 9
    new-instance v1, Llhc;

    .line 10
    .line 11
    invoke-direct {v1, v0}, Llhc;-><init>(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Laf;->e:Llhc;

    .line 15
    .line 16
    new-instance v0, Lcdc;

    .line 17
    .line 18
    invoke-direct {v0, p0}, Lcdc;-><init>(Lcdh;)V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Laf;->d:Lcdc;

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    iput-boolean v0, p0, Laf;->c:Z

    .line 25
    .line 26
    invoke-virtual {p0}, Lmr;->R()Lckq;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    new-instance v2, Lci;

    .line 31
    .line 32
    invoke-direct {v2, p0, v0}, Lci;-><init>(Lmr;I)V

    .line 33
    .line 34
    .line 35
    const-string v3, "android:support:lifecycle"

    .line 36
    .line 37
    invoke-virtual {v1, v3, v2}, Lckq;->b(Ljava/lang/String;Lcko;)V

    .line 38
    .line 39
    .line 40
    new-instance v1, Lad;

    .line 41
    .line 42
    invoke-direct {v1, p0, v0}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v1}, Lmr;->fA(Lbmr;)V

    .line 46
    .line 47
    .line 48
    new-instance v1, Lad;

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    invoke-direct {v1, p0, v2}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    iget-object v2, p0, Lmr;->i:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 55
    .line 56
    invoke-virtual {v2, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    new-instance v1, Lcj;

    .line 60
    .line 61
    invoke-direct {v1, p0, v0}, Lcj;-><init>(Lmr;I)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0, v1}, Lmr;->jh(Lnj;)V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method private static h(Laz;Lcdb;)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Laz;->j()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_4

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lac;

    .line 21
    .line 22
    if-eqz v1, :cond_3

    .line 23
    .line 24
    iget-object v2, v1, Lac;->D:Lak;

    .line 25
    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    check-cast v2, Lae;

    .line 31
    .line 32
    iget-object v2, v2, Lae;->a:Laf;

    .line 33
    .line 34
    :goto_1
    if-eqz v2, :cond_1

    .line 35
    .line 36
    invoke-virtual {v1}, Lac;->F()Laz;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-static {v2, p1}, Laf;->h(Laz;Lcdb;)Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    or-int/2addr v0, v2

    .line 45
    :cond_1
    iget-object v2, v1, Lac;->aa:Lbm;

    .line 46
    .line 47
    const/4 v3, 0x1

    .line 48
    if-eqz v2, :cond_2

    .line 49
    .line 50
    invoke-virtual {v2}, Lbm;->M()Lcdc;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    iget-object v2, v2, Lcdc;->c:Lcdb;

    .line 55
    .line 56
    sget-object v4, Lcdb;->d:Lcdb;

    .line 57
    .line 58
    invoke-virtual {v2, v4}, Lcdb;->a(Lcdb;)Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_2

    .line 63
    .line 64
    iget-object v0, v1, Lac;->aa:Lbm;

    .line 65
    .line 66
    iget-object v0, v0, Lbm;->a:Lcdc;

    .line 67
    .line 68
    invoke-virtual {v0, p1}, Lcdc;->d(Lcdb;)V

    .line 69
    .line 70
    .line 71
    move v0, v3

    .line 72
    :cond_2
    iget-object v2, v1, Lac;->ae:Lcdc;

    .line 73
    .line 74
    iget-object v2, v2, Lcdc;->c:Lcdb;

    .line 75
    .line 76
    sget-object v4, Lcdb;->d:Lcdb;

    .line 77
    .line 78
    invoke-virtual {v2, v4}, Lcdb;->a(Lcdb;)Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-eqz v2, :cond_3

    .line 83
    .line 84
    iget-object v0, v1, Lac;->ae:Lcdc;

    .line 85
    .line 86
    invoke-virtual {v0, p1}, Lcdc;->d(Lcdb;)V

    .line 87
    .line 88
    .line 89
    move v0, v3

    .line 90
    :cond_3
    goto :goto_0

    .line 91
    :cond_4
    return v0
.end method


# virtual methods
.method public final dump(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Lmr;->dump(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    if-eqz p4, :cond_0

    .line 5
    .line 6
    array-length v0, p4

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    aget-object v0, p4, v0

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    sparse-switch v1, :sswitch_data_0

    .line 17
    .line 18
    .line 19
    goto :goto_1

    .line 20
    :sswitch_0
    const-string v1, "--autofill"

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_2

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :sswitch_1
    const-string v1, "--contentcapture"

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 38
    .line 39
    const/16 v1, 0x1d

    .line 40
    .line 41
    if-lt v0, v1, :cond_0

    .line 42
    .line 43
    return-void

    .line 44
    :sswitch_2
    const-string v1, "--list-dumpables"

    .line 45
    .line 46
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :sswitch_3
    const-string v1, "--dump-dumpable"

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_0

    .line 60
    .line 61
    :goto_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 62
    .line 63
    const/16 v1, 0x21

    .line 64
    .line 65
    if-lt v0, v1, :cond_0

    .line 66
    .line 67
    goto :goto_2

    .line 68
    :sswitch_4
    const-string v1, "--translation"

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_0

    .line 75
    .line 76
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 77
    .line 78
    const/16 v1, 0x1f

    .line 79
    .line 80
    if-ge v0, v1, :cond_2

    .line 81
    .line 82
    :cond_0
    :goto_1
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    const-string v0, "Local FragmentActivity "

    .line 86
    .line 87
    invoke-virtual {p3, v0}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    invoke-static {v0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-virtual {p3, v0}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    const-string v0, " State:"

    .line 102
    .line 103
    invoke-virtual {p3, v0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    const-string v1, "  "

    .line 111
    .line 112
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    invoke-virtual {p3, v0}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    const-string v1, "mCreated="

    .line 120
    .line 121
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    iget-boolean v1, p0, Laf;->a:Z

    .line 125
    .line 126
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Z)V

    .line 127
    .line 128
    .line 129
    const-string v1, " mResumed="

    .line 130
    .line 131
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    iget-boolean v1, p0, Laf;->b:Z

    .line 135
    .line 136
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Z)V

    .line 137
    .line 138
    .line 139
    const-string v1, " mStopped="

    .line 140
    .line 141
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    iget-boolean v1, p0, Laf;->c:Z

    .line 145
    .line 146
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(Z)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p0}, Laf;->getApplication()Landroid/app/Application;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    if-eqz v1, :cond_1

    .line 154
    .line 155
    invoke-static {p0}, Lcex;->a(Lcdh;)Lcex;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    invoke-virtual {v1, v0, p3}, Lcex;->c(Ljava/lang/String;Ljava/io/PrintWriter;)V

    .line 160
    .line 161
    .line 162
    :cond_1
    iget-object p0, p0, Laf;->e:Llhc;

    .line 163
    .line 164
    invoke-virtual {p0}, Llhc;->L()Laz;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-virtual {p0, p1, p2, p3, p4}, Laz;->G(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    :cond_2
    :goto_2
    return-void

    .line 172
    nop

    .line 173
    :sswitch_data_0
    .sparse-switch
        -0x2673d6ef -> :sswitch_4
        0x5fd0f67 -> :sswitch_3
        0x1c2b8816 -> :sswitch_2
        0x4519f64d -> :sswitch_1
        0x56b9c952 -> :sswitch_0
    .end sparse-switch
.end method

.method public final fw()Laz;
    .locals 0

    .line 1
    iget-object p0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {p0}, Llhc;->L()Laz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method final fx(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lak;

    .line 6
    .line 7
    iget-object p0, p0, Lak;->e:Laz;

    .line 8
    .line 9
    iget-object p0, p0, Laz;->d:Lal;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2, p3, p4}, Landroid/view/LayoutInflater$Factory2;->onCreateView(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final fy()V
    .locals 2

    .line 1
    :goto_0
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lcdb;->c:Lcdb;

    .line 6
    .line 7
    invoke-static {v0, v1}, Laf;->h(Laz;Lcdb;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    return-void

    .line 14
    :cond_0
    goto :goto_0
.end method

.method protected onActivityResult(IILandroid/content/Intent;)V
    .locals 1

    .line 1
    iget-object v0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {v0}, Llhc;->M()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2, p3}, Lmr;->onActivityResult(IILandroid/content/Intent;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lmr;->onCreate(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Laf;->d:Lcdc;

    .line 5
    .line 6
    sget-object v0, Lcda;->ON_CREATE:Lcda;

    .line 7
    .line 8
    invoke-virtual {p1, v0}, Lcdc;->b(Lcda;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Laf;->e:Llhc;

    .line 12
    .line 13
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lak;

    .line 16
    .line 17
    iget-object p0, p0, Lak;->e:Laz;

    .line 18
    .line 19
    invoke-virtual {p0}, Laz;->t()V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final onCreateView(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;
    .locals 1

    .line 13
    invoke-virtual {p0, p1, p2, p3, p4}, Laf;->fx(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;

    move-result-object v0

    if-nez v0, :cond_0

    .line 14
    invoke-super {p0, p1, p2, p3, p4}, Lmr;->onCreateView(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;

    move-result-object v0

    :cond_0
    return-object v0
.end method

.method public final onCreateView(Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0, p1, p2, p3}, Laf;->fx(Landroid/view/View;Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    invoke-super {p0, p1, p2, p3}, Lmr;->onCreateView(Ljava/lang/String;Landroid/content/Context;Landroid/util/AttributeSet;)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :cond_0
    return-object v0
.end method

.method protected onDestroy()V
    .locals 1

    .line 1
    invoke-super {p0}, Lmr;->onDestroy()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laf;->e:Llhc;

    .line 5
    .line 6
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lak;

    .line 9
    .line 10
    iget-object v0, v0, Lak;->e:Laz;

    .line 11
    .line 12
    invoke-virtual {v0}, Laz;->u()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Laf;->d:Lcdc;

    .line 16
    .line 17
    sget-object v0, Lcda;->ON_DESTROY:Lcda;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lcdc;->b(Lcda;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public onMenuItemSelected(ILandroid/view/MenuItem;)Z
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Lmr;->onMenuItemSelected(ILandroid/view/MenuItem;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 v0, 0x6

    .line 10
    if-ne p1, v0, :cond_1

    .line 11
    .line 12
    iget-object p0, p0, Laf;->e:Llhc;

    .line 13
    .line 14
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lak;

    .line 17
    .line 18
    iget-object p0, p0, Lak;->e:Laz;

    .line 19
    .line 20
    invoke-virtual {p0, p2}, Laz;->V(Landroid/view/MenuItem;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method protected onPause()V
    .locals 1

    .line 1
    invoke-super {p0}, Lmr;->onPause()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Laf;->b:Z

    .line 6
    .line 7
    iget-object v0, p0, Laf;->e:Llhc;

    .line 8
    .line 9
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lak;

    .line 12
    .line 13
    iget-object v0, v0, Lak;->e:Laz;

    .line 14
    .line 15
    invoke-virtual {v0}, Laz;->A()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Laf;->d:Lcdc;

    .line 19
    .line 20
    sget-object v0, Lcda;->ON_PAUSE:Lcda;

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Lcdc;->b(Lcda;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method protected onPostResume()V
    .locals 2

    .line 1
    invoke-super {p0}, Lmr;->onPostResume()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laf;->d:Lcdc;

    .line 5
    .line 6
    sget-object v1, Lcda;->ON_RESUME:Lcda;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lcdc;->b(Lcda;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Laf;->e:Llhc;

    .line 12
    .line 13
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lak;

    .line 16
    .line 17
    iget-object p0, p0, Lak;->e:Laz;

    .line 18
    .line 19
    invoke-virtual {p0}, Laz;->C()V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final onRequestPermissionsResult(I[Ljava/lang/String;[I)V
    .locals 1

    .line 1
    iget-object v0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {v0}, Llhc;->M()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2, p3}, Lmr;->onRequestPermissionsResult(I[Ljava/lang/String;[I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected onResume()V
    .locals 2

    .line 1
    iget-object v0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {v0}, Llhc;->M()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0}, Lmr;->onResume()V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    iput-boolean v1, p0, Laf;->b:Z

    .line 11
    .line 12
    invoke-virtual {v0}, Llhc;->N()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method protected onStart()V
    .locals 2

    .line 1
    iget-object v0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {v0}, Llhc;->M()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0}, Lmr;->onStart()V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    iput-boolean v1, p0, Laf;->c:Z

    .line 11
    .line 12
    iget-boolean v1, p0, Laf;->a:Z

    .line 13
    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    iput-boolean v1, p0, Laf;->a:Z

    .line 18
    .line 19
    iget-object v1, v0, Llhc;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v1, Lak;

    .line 22
    .line 23
    iget-object v1, v1, Lak;->e:Laz;

    .line 24
    .line 25
    invoke-virtual {v1}, Laz;->r()V

    .line 26
    .line 27
    .line 28
    :cond_0
    invoke-virtual {v0}, Llhc;->N()V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Laf;->d:Lcdc;

    .line 32
    .line 33
    sget-object v1, Lcda;->ON_START:Lcda;

    .line 34
    .line 35
    invoke-virtual {p0, v1}, Lcdc;->b(Lcda;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, v0, Llhc;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Lak;

    .line 41
    .line 42
    iget-object p0, p0, Lak;->e:Laz;

    .line 43
    .line 44
    invoke-virtual {p0}, Laz;->D()V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final onStateNotSaved()V
    .locals 0

    .line 1
    iget-object p0, p0, Laf;->e:Llhc;

    .line 2
    .line 3
    invoke-virtual {p0}, Llhc;->M()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected onStop()V
    .locals 1

    .line 1
    invoke-super {p0}, Lmr;->onStop()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Laf;->c:Z

    .line 6
    .line 7
    invoke-virtual {p0}, Laf;->fy()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Laf;->e:Llhc;

    .line 11
    .line 12
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lak;

    .line 15
    .line 16
    iget-object v0, v0, Lak;->e:Laz;

    .line 17
    .line 18
    invoke-virtual {v0}, Laz;->F()V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Laf;->d:Lcdc;

    .line 22
    .line 23
    sget-object v0, Lcda;->ON_STOP:Lcda;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lcdc;->b(Lcda;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method
