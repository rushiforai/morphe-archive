.class final Lmsu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmti;


# instance fields
.field final synthetic a:Lmsv;

.field final synthetic b:Lmtg;


# direct methods
.method public constructor <init>(Lmsv;Lmtg;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lmsu;->b:Lmtg;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmsu;->a:Lmsv;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(ILandroid/graphics/Rect;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lmsu;->a:Lmsv;

    .line 2
    .line 3
    iget-object p0, p0, Lmsu;->b:Lmtg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lmsv;->m()Lmtg;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eq p0, v1, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lmsv;->s:Lmtg;

    .line 12
    .line 13
    if-ne p0, v1, :cond_9

    .line 14
    .line 15
    :cond_0
    iget-object v1, v0, Lmsv;->f:Lwvy;

    .line 16
    .line 17
    invoke-interface {v1}, Lwvy;->a()Lwvy;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-interface {v1, p0}, Lwvy;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Landroid/view/View;

    .line 26
    .line 27
    const/4 v2, -0x6

    .line 28
    const/4 v3, 0x0

    .line 29
    const/4 v4, -0x1

    .line 30
    if-eq p1, v2, :cond_8

    .line 31
    .line 32
    const/16 v2, 0x11

    .line 33
    .line 34
    if-eq p1, v2, :cond_5

    .line 35
    .line 36
    const/16 v2, 0x21

    .line 37
    .line 38
    if-eq p1, v2, :cond_5

    .line 39
    .line 40
    const/16 v2, 0x42

    .line 41
    .line 42
    if-eq p1, v2, :cond_5

    .line 43
    .line 44
    const/16 v2, 0x82

    .line 45
    .line 46
    if-eq p1, v2, :cond_5

    .line 47
    .line 48
    const/4 p2, 0x1

    .line 49
    if-eq p1, p2, :cond_1

    .line 50
    .line 51
    const/4 v2, 0x2

    .line 52
    if-ne p1, v2, :cond_9

    .line 53
    .line 54
    :cond_1
    iget-object v2, v0, Lmsv;->d:Ljava/util/List;

    .line 55
    .line 56
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    invoke-interface {v2, p0}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    if-eq v6, v4, :cond_9

    .line 65
    .line 66
    move v4, p2

    .line 67
    :goto_0
    if-ge v4, v5, :cond_4

    .line 68
    .line 69
    if-ne p1, p2, :cond_2

    .line 70
    .line 71
    sub-int v7, v6, v4

    .line 72
    .line 73
    add-int/2addr v7, v5

    .line 74
    goto :goto_1

    .line 75
    :cond_2
    add-int v7, v6, v4

    .line 76
    .line 77
    :goto_1
    rem-int/2addr v7, v5

    .line 78
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v7

    .line 82
    check-cast v7, Lmtg;

    .line 83
    .line 84
    invoke-virtual {v0, v7, p1, v3}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    if-eqz v7, :cond_3

    .line 89
    .line 90
    if-eqz v1, :cond_9

    .line 91
    .line 92
    iget-object p0, v0, Lmsv;->c:Lqxf;

    .line 93
    .line 94
    invoke-interface {p0, v1, p1}, Lqxf;->n(Landroid/view/View;I)V

    .line 95
    .line 96
    .line 97
    goto :goto_4

    .line 98
    :cond_3
    add-int/lit8 v4, v4, 0x1

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_4
    invoke-virtual {v0, p0, p1, v3}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 102
    .line 103
    .line 104
    goto :goto_4

    .line 105
    :cond_5
    if-eqz v1, :cond_6

    .line 106
    .line 107
    iget-object v2, v0, Lmsv;->c:Lqxf;

    .line 108
    .line 109
    invoke-interface {v2, v1, p1}, Lqxf;->n(Landroid/view/View;I)V

    .line 110
    .line 111
    .line 112
    :cond_6
    iget-object v1, v0, Lmsv;->d:Ljava/util/List;

    .line 113
    .line 114
    invoke-interface {v1, p0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-eqz v2, :cond_9

    .line 119
    .line 120
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    if-nez v2, :cond_9

    .line 125
    .line 126
    if-eqz p2, :cond_9

    .line 127
    .line 128
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    add-int/2addr v2, v4

    .line 133
    :goto_2
    if-ltz v2, :cond_9

    .line 134
    .line 135
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    check-cast v3, Lmtg;

    .line 140
    .line 141
    if-eq v3, p0, :cond_7

    .line 142
    .line 143
    invoke-virtual {v0, v3, p1, p2}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    if-nez v3, :cond_9

    .line 148
    .line 149
    :cond_7
    add-int/lit8 v2, v2, -0x1

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_8
    iget-object p0, v0, Lmsv;->d:Ljava/util/List;

    .line 153
    .line 154
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 155
    .line 156
    .line 157
    move-result p1

    .line 158
    add-int/2addr p1, v4

    .line 159
    :goto_3
    if-ltz p1, :cond_9

    .line 160
    .line 161
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    check-cast p2, Lmtg;

    .line 166
    .line 167
    invoke-virtual {v0, p2, v2, v3}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 168
    .line 169
    .line 170
    move-result p2

    .line 171
    if-nez p2, :cond_9

    .line 172
    .line 173
    add-int/lit8 p1, p1, -0x1

    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_9
    :goto_4
    return-void
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmsu;->a:Lmsv;

    .line 2
    .line 3
    iget-boolean p0, p0, Lmsv;->m:Z

    .line 4
    .line 5
    return p0
.end method

.method public final c()Z
    .locals 0

    .line 1
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method
