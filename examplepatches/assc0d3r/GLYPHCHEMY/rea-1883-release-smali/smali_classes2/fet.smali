.class public final synthetic Lfet;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lals;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;Lbdi;I)V
    .locals 0

    .line 1
    iput p8, p0, Lfet;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfet;->e:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfet;->f:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfet;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfet;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Lfet;->a:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Lfet;->g:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p7, p0, Lfet;->b:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method

.method public synthetic constructor <init>(Lffh;[Z[Ljava/lang/Runnable;Landroid/view/View;Loki;Ljava/lang/Runnable;Ljava/lang/Runnable;I)V
    .locals 0

    .line 21
    iput p8, p0, Lfet;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfet;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfet;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfet;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfet;->d:Ljava/lang/Object;

    iput-object p5, p0, Lfet;->g:Ljava/lang/Object;

    iput-object p6, p0, Lfet;->e:Ljava/lang/Object;

    iput-object p7, p0, Lfet;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Lfet;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lfet;->e:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v0, Lals;

    .line 10
    .line 11
    iget-boolean v3, v0, Lals;->m:Z

    .line 12
    .line 13
    iget-object v4, p0, Lfet;->b:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v5, p0, Lfet;->g:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v6, p0, Lfet;->c:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v7, p0, Lfet;->f:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz v3, :cond_2

    .line 22
    .line 23
    invoke-interface {v7}, Lamm;->e()Lamg;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    invoke-interface {v3}, Lamg;->d()Latg;

    .line 28
    .line 29
    .line 30
    move-result-object v9

    .line 31
    invoke-interface {v7}, Lamm;->e()Lamg;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-interface {v3}, Lamg;->c()J

    .line 36
    .line 37
    .line 38
    move-result-wide v10

    .line 39
    iget-boolean v3, v0, Lals;->c:Z

    .line 40
    .line 41
    if-nez v3, :cond_0

    .line 42
    .line 43
    iget v1, v0, Lals;->a:I

    .line 44
    .line 45
    :cond_0
    move v12, v1

    .line 46
    iget-object v0, p0, Lfet;->a:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object p0, p0, Lfet;->d:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {v7}, Lamm;->e()Lamg;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-interface {v1}, Lamg;->a()I

    .line 55
    .line 56
    .line 57
    move-result v14

    .line 58
    new-instance v8, Lamo;

    .line 59
    .line 60
    move-object v13, p0

    .line 61
    check-cast v13, Landroid/graphics/Matrix;

    .line 62
    .line 63
    invoke-direct/range {v8 .. v14}, Lamo;-><init>(Latg;JILandroid/graphics/Matrix;I)V

    .line 64
    .line 65
    .line 66
    new-instance p0, Lang;

    .line 67
    .line 68
    invoke-direct {p0, v6, v2, v8}, Lang;-><init>(Lamm;Landroid/util/Size;Lamg;)V

    .line 69
    .line 70
    .line 71
    check-cast v0, Landroid/graphics/Rect;

    .line 72
    .line 73
    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-nez v1, :cond_1

    .line 78
    .line 79
    invoke-interface {p0, v0}, Lamm;->g(Landroid/graphics/Rect;)V

    .line 80
    .line 81
    .line 82
    :cond_1
    :try_start_0
    invoke-interface {v5, p0}, Lall;->a(Lamm;)V

    .line 83
    .line 84
    .line 85
    move-object p0, v4

    .line 86
    check-cast p0, Lbdi;

    .line 87
    .line 88
    invoke-virtual {p0, v2}, Lbdi;->b(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :catch_0
    move-exception v0

    .line 93
    move-object p0, v0

    .line 94
    invoke-static {v6, v7}, Lals;->f(Lamm;Lamm;)V

    .line 95
    .line 96
    .line 97
    check-cast v4, Lbdi;

    .line 98
    .line 99
    invoke-virtual {v4, p0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_2
    invoke-static {v6, v7}, Lals;->f(Lamm;Lamm;)V

    .line 104
    .line 105
    .line 106
    new-instance p0, Lblv;

    .line 107
    .line 108
    const-string v0, "ImageAnalysis is detached"

    .line 109
    .line 110
    invoke-direct {p0, v0}, Lblv;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    check-cast v4, Lbdi;

    .line 114
    .line 115
    invoke-virtual {v4, p0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_3
    iget-object v0, p0, Lfet;->b:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v0, [Z

    .line 122
    .line 123
    const/4 v3, 0x1

    .line 124
    aput-boolean v3, v0, v1

    .line 125
    .line 126
    iget-object v0, p0, Lfet;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Lffh;

    .line 129
    .line 130
    iget-object v4, v0, Lffh;->d:Ljava/lang/Runnable;

    .line 131
    .line 132
    iget-object v5, p0, Lfet;->c:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v5, [Ljava/lang/Runnable;

    .line 135
    .line 136
    aget-object v1, v5, v1

    .line 137
    .line 138
    invoke-static {v4, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    if-eqz v1, :cond_4

    .line 143
    .line 144
    iput-object v2, v0, Lffh;->d:Ljava/lang/Runnable;

    .line 145
    .line 146
    :cond_4
    iget-object v1, p0, Lfet;->d:Ljava/lang/Object;

    .line 147
    .line 148
    iget-object v4, v0, Lffh;->c:Landroid/view/View;

    .line 149
    .line 150
    invoke-static {v4, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    if-eqz v4, :cond_5

    .line 155
    .line 156
    iput-object v2, v0, Lffh;->c:Landroid/view/View;

    .line 157
    .line 158
    :cond_5
    iget-object v4, v0, Lffh;->b:Landroid/view/View;

    .line 159
    .line 160
    invoke-static {v4, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    move-result v1

    .line 164
    if-eqz v1, :cond_6

    .line 165
    .line 166
    iput-object v2, v0, Lffh;->b:Landroid/view/View;

    .line 167
    .line 168
    :cond_6
    iget-object v0, p0, Lfet;->f:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object v1, p0, Lfet;->e:Ljava/lang/Object;

    .line 171
    .line 172
    iget-object p0, p0, Lfet;->g:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, Loki;

    .line 175
    .line 176
    invoke-static {p0, v3}, Lffh;->d(Loki;Z)V

    .line 177
    .line 178
    .line 179
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 180
    .line 181
    .line 182
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 183
    .line 184
    .line 185
    :goto_0
    return-void
.end method
