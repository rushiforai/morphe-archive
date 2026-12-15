.class public final synthetic Lire;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:Labbf;

.field public final synthetic b:I


# direct methods
.method public synthetic constructor <init>(Labbf;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lire;->a:Labbf;

    .line 5
    .line 6
    iput p2, p0, Lire;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 12

    .line 1
    check-cast p1, Lhez;

    .line 2
    .line 3
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a:Lxhg;

    .line 4
    .line 5
    sget-object v0, Lovx;->o:Lomh;

    .line 6
    .line 7
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object v1, p0, Lire;->a:Labbf;

    .line 18
    .line 19
    iget p0, p0, Lire;->b:I

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    const/4 v3, 0x3

    .line 23
    const/4 v4, 0x2

    .line 24
    const/4 v5, 0x1

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    iget-object p1, p1, Lhez;->f:Lqhw;

    .line 28
    .line 29
    sget-object v0, Lisg;->k:Lisg;

    .line 30
    .line 31
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    new-array v3, v3, [Ljava/lang/Object;

    .line 36
    .line 37
    aput-object p0, v3, v5

    .line 38
    .line 39
    aput-object v1, v3, v2

    .line 40
    .line 41
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 42
    .line 43
    aput-object p0, v3, v4

    .line 44
    .line 45
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :cond_0
    invoke-virtual {v1}, Labbf;->ordinal()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eq v0, v4, :cond_5

    .line 54
    .line 55
    if-eq v0, v3, :cond_4

    .line 56
    .line 57
    const/4 v6, 0x4

    .line 58
    if-eq v0, v6, :cond_3

    .line 59
    .line 60
    const/4 v6, 0x5

    .line 61
    if-eq v0, v6, :cond_2

    .line 62
    .line 63
    const/4 v6, 0x7

    .line 64
    if-eq v0, v6, :cond_1

    .line 65
    .line 66
    const/16 v6, 0x9

    .line 67
    .line 68
    if-eq v0, v6, :cond_4

    .line 69
    .line 70
    const/16 v6, 0xa

    .line 71
    .line 72
    if-eq v0, v6, :cond_4

    .line 73
    .line 74
    const-string v0, ""

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    iget-object v0, p1, Lhez;->d:Landroid/content/Context;

    .line 78
    .line 79
    const v6, 0x7f140d51

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    goto :goto_0

    .line 87
    :cond_2
    iget-object v0, p1, Lhez;->d:Landroid/content/Context;

    .line 88
    .line 89
    const v6, 0x7f140d4f

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    goto :goto_0

    .line 97
    :cond_3
    iget-object v0, p1, Lhez;->d:Landroid/content/Context;

    .line 98
    .line 99
    const v6, 0x7f140d50

    .line 100
    .line 101
    .line 102
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    goto :goto_0

    .line 107
    :cond_4
    iget-object v0, p1, Lhez;->d:Landroid/content/Context;

    .line 108
    .line 109
    const v6, 0x7f140d4d

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    goto :goto_0

    .line 117
    :cond_5
    iget-object v0, p1, Lhez;->d:Landroid/content/Context;

    .line 118
    .line 119
    const v6, 0x7f140d4e

    .line 120
    .line 121
    .line 122
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    :goto_0
    move-object v7, v0

    .line 127
    iget-object p1, p1, Lhez;->f:Lqhw;

    .line 128
    .line 129
    sget-object v0, Lisg;->k:Lisg;

    .line 130
    .line 131
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    new-array v3, v3, [Ljava/lang/Object;

    .line 136
    .line 137
    aput-object p0, v3, v5

    .line 138
    .line 139
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    xor-int/2addr p0, v5

    .line 144
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    aput-object v1, v3, v2

    .line 149
    .line 150
    aput-object p0, v3, v4

    .line 151
    .line 152
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    if-nez p0, :cond_6

    .line 160
    .line 161
    const/4 v10, 0x0

    .line 162
    const/4 v11, 0x0

    .line 163
    const-string v6, "SmartEditUnsupportedIntent"

    .line 164
    .line 165
    const/4 v9, 0x0

    .line 166
    move-object v8, v7

    .line 167
    invoke-static/range {v6 .. v11}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    sget-object p1, Lhez;->b:Lj$/time/Duration;

    .line 172
    .line 173
    invoke-virtual {p0, p1}, Loyq;->p(Lj$/time/Duration;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {p0, v5}, Loyq;->r(Z)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 184
    .line 185
    .line 186
    :cond_6
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
