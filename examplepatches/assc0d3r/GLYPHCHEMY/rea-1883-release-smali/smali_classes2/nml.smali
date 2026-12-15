.class final Lnml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field final synthetic a:Z

.field final synthetic b:Lnmk;

.field final synthetic c:Lnmn;

.field final synthetic d:Lbwb;

.field final synthetic e:Lbvz;

.field final synthetic f:Lnmj;

.field final synthetic g:Ljava/util/Set;

.field final synthetic h:Ljava/util/List;

.field final synthetic i:Ljava/util/List;

.field final synthetic j:Lnmo;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 28
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lnmo;ZLnmk;Lnmn;Lbwb;Lbvz;Lnmj;Ljava/util/Set;Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Lnml;->a:Z

    .line 2
    .line 3
    iput-object p3, p0, Lnml;->b:Lnmk;

    .line 4
    .line 5
    iput-object p4, p0, Lnml;->c:Lnmn;

    .line 6
    .line 7
    iput-object p5, p0, Lnml;->d:Lbwb;

    .line 8
    .line 9
    iput-object p6, p0, Lnml;->e:Lbvz;

    .line 10
    .line 11
    iput-object p7, p0, Lnml;->f:Lnmj;

    .line 12
    .line 13
    iput-object p8, p0, Lnml;->g:Ljava/util/Set;

    .line 14
    .line 15
    iput-object p9, p0, Lnml;->h:Ljava/util/List;

    .line 16
    .line 17
    iput-object p10, p0, Lnml;->i:Ljava/util/List;

    .line 18
    .line 19
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Lnml;->j:Lnmo;

    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 5

    .line 1
    iget-boolean p3, p0, Lnml;->a:Z

    .line 2
    .line 3
    if-eqz p3, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lnml;->b:Lnmk;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lnml;->c:Lnmn;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    cmpl-float v3, p4, v2

    .line 15
    .line 16
    if-eqz v3, :cond_1

    .line 17
    .line 18
    if-nez p2, :cond_1

    .line 19
    .line 20
    iget-object p2, p0, Lnml;->j:Lnmo;

    .line 21
    .line 22
    iget-object p3, p0, Lnml;->d:Lbwb;

    .line 23
    .line 24
    invoke-virtual {p2, p3}, Lnmo;->a(Lbwb;)Lbwe;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    iput p4, v1, Lnmn;->a:F

    .line 29
    .line 30
    cmpg-float p3, p4, v2

    .line 31
    .line 32
    if-gez p3, :cond_0

    .line 33
    .line 34
    iget p3, v0, Lnmk;->a:F

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    iget p3, v0, Lnmk;->b:F

    .line 38
    .line 39
    :goto_0
    iput p3, v1, Lnmn;->b:F

    .line 40
    .line 41
    invoke-virtual {v1, p2}, Lnmn;->a(Lbwe;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p2}, Lbvz;->j()V

    .line 45
    .line 46
    .line 47
    iget-object p2, p0, Lnml;->e:Lbvz;

    .line 48
    .line 49
    iget-object p3, p0, Lnml;->f:Lnmj;

    .line 50
    .line 51
    invoke-virtual {p2, p3}, Lbvz;->f(Lbvx;)V

    .line 52
    .line 53
    .line 54
    goto :goto_5

    .line 55
    :cond_1
    iget-object p2, p0, Lnml;->j:Lnmo;

    .line 56
    .line 57
    iget-object p4, p0, Lnml;->d:Lbwb;

    .line 58
    .line 59
    invoke-virtual {p2, p4}, Lnmo;->d(Lbwb;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    iget-object v1, p0, Lnml;->g:Ljava/util/Set;

    .line 64
    .line 65
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    check-cast v2, Lbwb;

    .line 80
    .line 81
    invoke-virtual {p2, v2}, Lnmo;->d(Lbwb;)Z

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    if-eqz v2, :cond_2

    .line 86
    .line 87
    const/4 p2, 0x1

    .line 88
    goto :goto_2

    .line 89
    :cond_2
    goto :goto_1

    .line 90
    :cond_3
    const/4 p2, 0x0

    .line 91
    :goto_2
    if-nez v0, :cond_6

    .line 92
    .line 93
    iget-object v1, p0, Lnml;->h:Ljava/util/List;

    .line 94
    .line 95
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_5

    .line 104
    .line 105
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    check-cast v2, Lnnf;

    .line 110
    .line 111
    iget-object v3, v2, Lnnf;->a:Lnng;

    .line 112
    .line 113
    iget-object v4, v2, Lnnf;->b:Lbwb;

    .line 114
    .line 115
    iget v2, v2, Lnnf;->c:F

    .line 116
    .line 117
    if-ne p4, v4, :cond_4

    .line 118
    .line 119
    iget-object v3, v3, Lnng;->a:Landroid/view/View;

    .line 120
    .line 121
    invoke-virtual {p4, v3, v2}, Lbwb;->b(Ljava/lang/Object;F)V

    .line 122
    .line 123
    .line 124
    :cond_4
    goto :goto_3

    .line 125
    :cond_5
    iget-object p4, p0, Lnml;->e:Lbvz;

    .line 126
    .line 127
    iget-object v1, p0, Lnml;->f:Lnmj;

    .line 128
    .line 129
    invoke-virtual {p4, v1}, Lbvz;->f(Lbvx;)V

    .line 130
    .line 131
    .line 132
    :cond_6
    if-nez p2, :cond_7

    .line 133
    .line 134
    iget-object p2, p0, Lnml;->i:Ljava/util/List;

    .line 135
    .line 136
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    :goto_4
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result p4

    .line 144
    if-eqz p4, :cond_7

    .line 145
    .line 146
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p4

    .line 150
    check-cast p4, Ljava/lang/Runnable;

    .line 151
    .line 152
    invoke-interface {p4}, Ljava/lang/Runnable;->run()V

    .line 153
    .line 154
    .line 155
    goto :goto_4

    .line 156
    :cond_7
    if-nez p3, :cond_8

    .line 157
    .line 158
    if-nez v0, :cond_9

    .line 159
    .line 160
    :cond_8
    :goto_5
    invoke-virtual {p1, p0}, Lbvz;->e(Lbvw;)V

    .line 161
    .line 162
    .line 163
    :cond_9
    return-void
.end method
