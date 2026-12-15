.class public final synthetic Loqu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lqml;

.field public final synthetic b:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;


# direct methods
.method public synthetic constructor <init>(Lqml;Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loqu;->a:Lqml;

    .line 5
    .line 6
    iput-object p2, p0, Loqu;->b:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 6

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const/4 v1, 0x0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget v2, v0, Lqey;->c:I

    .line 14
    .line 15
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object v2, v1

    .line 21
    :goto_0
    if-eqz v2, :cond_3

    .line 22
    .line 23
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    const/16 v4, -0x2714

    .line 28
    .line 29
    if-ne v3, v4, :cond_1

    .line 30
    .line 31
    sget-object v2, Lqge;->a:Lxhg;

    .line 32
    .line 33
    iget-object v2, v0, Lqey;->e:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-static {v2}, Lqev;->q(Ljava/lang/Object;)Lqge;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_2

    .line 40
    :cond_1
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    const/16 v3, -0x2778

    .line 45
    .line 46
    if-ne v2, v3, :cond_3

    .line 47
    .line 48
    iget-object v2, v0, Lqey;->e:Ljava/lang/Object;

    .line 49
    .line 50
    instance-of v3, v2, Lqgf;

    .line 51
    .line 52
    if-eqz v3, :cond_2

    .line 53
    .line 54
    check-cast v2, Lqgf;

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_2
    move-object v2, v1

    .line 58
    :goto_1
    if-eqz v2, :cond_3

    .line 59
    .line 60
    iget-object v2, v2, Lqgf;->a:Lqge;

    .line 61
    .line 62
    goto :goto_2

    .line 63
    :cond_3
    move-object v2, v1

    .line 64
    :goto_2
    sget-object v3, Lopj;->a:Lqge;

    .line 65
    .line 66
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    const/4 v3, 0x1

    .line 71
    if-eqz v2, :cond_4

    .line 72
    .line 73
    iget-object v2, p0, Loqu;->a:Lqml;

    .line 74
    .line 75
    invoke-interface {v2}, Lqml;->b()J

    .line 76
    .line 77
    .line 78
    move-result-wide v4

    .line 79
    invoke-static {v4, v5}, Lqev;->x(J)Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-nez v2, :cond_8

    .line 84
    .line 85
    :cond_4
    sget-object v2, Loou;->b:Lomh;

    .line 86
    .line 87
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    const/4 v4, 0x0

    .line 98
    if-eqz v2, :cond_7

    .line 99
    .line 100
    invoke-virtual {p1}, Lojj;->k()Z

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    if-nez v2, :cond_7

    .line 105
    .line 106
    iget v2, p1, Lojj;->w:I

    .line 107
    .line 108
    const/4 v5, 0x2

    .line 109
    if-ne v2, v5, :cond_7

    .line 110
    .line 111
    iget-object v2, p1, Lojj;->a:Lqdz;

    .line 112
    .line 113
    sget-object v5, Lqdz;->h:Lqdz;

    .line 114
    .line 115
    if-eq v2, v5, :cond_7

    .line 116
    .line 117
    if-eqz v0, :cond_5

    .line 118
    .line 119
    iget-object v1, v0, Lqey;->d:Lqex;

    .line 120
    .line 121
    :cond_5
    sget-object v0, Lqex;->b:Lqex;

    .line 122
    .line 123
    if-ne v1, v0, :cond_7

    .line 124
    .line 125
    iget-object p0, p0, Loqu;->b:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 126
    .line 127
    iget-wide v0, p1, Lojj;->i:J

    .line 128
    .line 129
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->e:Lj$/time/Duration;

    .line 134
    .line 135
    invoke-virtual {v0, v1}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    sget-object v1, Loou;->d:Lomh;

    .line 140
    .line 141
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    const-string v2, "getValue(...)"

    .line 146
    .line 147
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    check-cast v1, Ljava/lang/Number;

    .line 151
    .line 152
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 153
    .line 154
    .line 155
    move-result-wide v1

    .line 156
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    invoke-virtual {v0, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-lez v0, :cond_6

    .line 165
    .line 166
    iput v3, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->d:I

    .line 167
    .line 168
    goto :goto_3

    .line 169
    :cond_6
    iget v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->d:I

    .line 170
    .line 171
    add-int/2addr v0, v3

    .line 172
    iput v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->d:I

    .line 173
    .line 174
    :goto_3
    iget-wide v0, p1, Lojj;->i:J

    .line 175
    .line 176
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    const-string v0, "ofMillis(...)"

    .line 181
    .line 182
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->e:Lj$/time/Duration;

    .line 186
    .line 187
    :cond_7
    move v3, v4

    .line 188
    :cond_8
    return v3
.end method
