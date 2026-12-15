.class public final synthetic Lgbz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/ToIntFunction;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lgbz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final applyAsInt(Ljava/lang/Object;)I
    .locals 9

    .line 1
    iget p0, p0, Lgbz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lsst;

    .line 9
    .line 10
    iget v0, p1, Lsst;->c:I

    .line 11
    .line 12
    return v0

    .line 13
    :pswitch_0
    check-cast p1, Lsst;

    .line 14
    .line 15
    iget v0, p1, Lsst;->b:I

    .line 16
    .line 17
    return v0

    .line 18
    :pswitch_1
    check-cast p1, Labhv;

    .line 19
    .line 20
    iget v0, p1, Labhv;->d:I

    .line 21
    .line 22
    return v0

    .line 23
    :pswitch_2
    check-cast p1, Lwyx;

    .line 24
    .line 25
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    return v0

    .line 30
    :pswitch_3
    check-cast p1, Ljava/lang/Integer;

    .line 31
    .line 32
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    return v0

    .line 37
    :pswitch_4
    check-cast p1, Ljava/util/Map$Entry;

    .line 38
    .line 39
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lppt;

    .line 44
    .line 45
    iget v0, p0, Lppt;->b:I

    .line 46
    .line 47
    return v0

    .line 48
    :pswitch_5
    check-cast p1, Ljava/util/Map$Entry;

    .line 49
    .line 50
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lppt;

    .line 55
    .line 56
    iget v0, p0, Lppt;->a:I

    .line 57
    .line 58
    return v0

    .line 59
    :pswitch_6
    check-cast p1, Labpj;

    .line 60
    .line 61
    iget v0, p1, Labpj;->d:I

    .line 62
    .line 63
    return v0

    .line 64
    :pswitch_7
    check-cast p1, Lovv;

    .line 65
    .line 66
    iget v0, p1, Lovv;->d:I

    .line 67
    .line 68
    return v0

    .line 69
    :pswitch_8
    check-cast p1, Lnjq;

    .line 70
    .line 71
    sget-object p0, Lnjr;->a:Lxin;

    .line 72
    .line 73
    iget-boolean p0, p1, Lnjq;->d:Z

    .line 74
    .line 75
    if-eqz p0, :cond_0

    .line 76
    .line 77
    return v0

    .line 78
    :pswitch_9
    check-cast p1, Ljava/util/Map$Entry;

    .line 79
    .line 80
    sget-object p0, Lnjr;->a:Lxin;

    .line 81
    .line 82
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, [I

    .line 87
    .line 88
    aget v0, p0, v0

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :pswitch_a
    check-cast p1, Ljava/util/Map$Entry;

    .line 92
    .line 93
    sget-object p0, Lnjr;->a:Lxin;

    .line 94
    .line 95
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, [I

    .line 100
    .line 101
    aget v0, p0, v1

    .line 102
    .line 103
    goto :goto_0

    .line 104
    :pswitch_b
    check-cast p1, Ljava/util/Map$Entry;

    .line 105
    .line 106
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Ljava/lang/Integer;

    .line 111
    .line 112
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    goto :goto_0

    .line 117
    :pswitch_c
    check-cast p1, Lscw;

    .line 118
    .line 119
    sget p0, Lkix;->a:I

    .line 120
    .line 121
    invoke-virtual {p1}, Lscw;->b()Laayi;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    check-cast p0, Lzmy;

    .line 126
    .line 127
    iget v0, p0, Lzmy;->c:I

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :pswitch_d
    check-cast p1, Lnpb;

    .line 131
    .line 132
    iget v0, p1, Lnpb;->b:I

    .line 133
    .line 134
    goto :goto_0

    .line 135
    :pswitch_e
    check-cast p1, Landroid/view/inputmethod/EditorInfo;

    .line 136
    .line 137
    sget-object p0, Lkbe;->a:Lxhg;

    .line 138
    .line 139
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 140
    .line 141
    const/16 v0, 0x22

    .line 142
    .line 143
    if-lt p0, v0, :cond_0

    .line 144
    .line 145
    :try_start_0
    invoke-static {p1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;)I

    .line 146
    .line 147
    .line 148
    move-result v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 149
    goto :goto_0

    .line 150
    :catch_0
    move-exception v0

    .line 151
    move-object v8, v0

    .line 152
    sget-object p0, Lkbe;->a:Lxhg;

    .line 153
    .line 154
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    const/16 v6, 0x311

    .line 159
    .line 160
    const-string v7, "StylusModule.java"

    .line 161
    .line 162
    const-string v3, "getInitialToolType is not supported, maybe the rom is old"

    .line 163
    .line 164
    const-string v4, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 165
    .line 166
    const-string v5, "getInitialToolType"

    .line 167
    .line 168
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    :cond_0
    move v0, v1

    .line 172
    goto :goto_0

    .line 173
    :pswitch_f
    check-cast p1, Lgnc;

    .line 174
    .line 175
    iget v0, p1, Lgnc;->c:I

    .line 176
    .line 177
    goto :goto_0

    .line 178
    :pswitch_10
    check-cast p1, Lwdu;

    .line 179
    .line 180
    iget v0, p1, Lwdu;->b:I

    .line 181
    .line 182
    goto :goto_0

    .line 183
    :pswitch_11
    check-cast p1, Ljava/util/Map$Entry;

    .line 184
    .line 185
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Ljava/lang/Integer;

    .line 190
    .line 191
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    goto :goto_0

    .line 196
    :pswitch_12
    check-cast p1, Lcpv;

    .line 197
    .line 198
    sget-object p0, Lcqa;->a:[I

    .line 199
    .line 200
    iget v0, p1, Lcpv;->b:I

    .line 201
    .line 202
    goto :goto_0

    .line 203
    :pswitch_13
    check-cast p1, Lzeo;

    .line 204
    .line 205
    iget v0, p1, Lzeo;->c:I

    .line 206
    .line 207
    :goto_0
    return v0

    .line 208
    nop

    .line 209
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
