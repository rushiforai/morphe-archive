.class public final synthetic Lubl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lubl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lubl;->$cid:I

    .line 2
    .line 3
    const-string v0, "Failed to commit migration metadata to disk"

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Landroid/database/Cursor;

    .line 11
    .line 12
    sget p0, Lumt;->c:I

    .line 13
    .line 14
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0

    .line 22
    :pswitch_0
    check-cast p1, Landroid/database/Cursor;

    .line 23
    .line 24
    sget-object p0, Lums;->a:[Ljava/lang/String;

    .line 25
    .line 26
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    if-nez p0, :cond_0

    .line 34
    .line 35
    sget-object p0, Lujt;->a:Lxin;

    .line 36
    .line 37
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxij;

    .line 42
    .line 43
    const-string p1, "Invalid versioned name found in %s, ignoring row..."

    .line 44
    .line 45
    const-string v0, "manifest_table"

    .line 46
    .line 47
    invoke-interface {p0, p1, v0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const/4 p0, 0x0

    .line 51
    return-object p0

    .line 52
    :cond_0
    invoke-interface {p1, v2}, Landroid/database/Cursor;->getInt(I)I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    invoke-static {p0, p1}, Luld;->c(Ljava/lang/String;I)Luld;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0

    .line 61
    :pswitch_1
    check-cast p1, Lukd;

    .line 62
    .line 63
    invoke-virtual {p1, v2}, Lukd;->e(Z)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    return-object p0

    .line 68
    :pswitch_2
    check-cast p1, Luls;

    .line 69
    .line 70
    invoke-virtual {p1, v2, v1}, Luls;->i(ZZ)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0

    .line 75
    :pswitch_3
    check-cast p1, Ltxz;

    .line 76
    .line 77
    sget p0, Ludb;->b:I

    .line 78
    .line 79
    sget-object p0, Ltxz;->a:Ltxz;

    .line 80
    .line 81
    return-object p0

    .line 82
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 83
    .line 84
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :pswitch_5
    check-cast p1, Ltyc;

    .line 88
    .line 89
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-virtual {p0}, Laawz;->R()V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Ltyc;

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :pswitch_6
    check-cast p1, Ljava/io/IOException;

    .line 104
    .line 105
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    new-instance p0, Ljava/lang/Exception;

    .line 109
    .line 110
    const-string v0, "Migration to ChecksumOnly failed."

    .line 111
    .line 112
    invoke-direct {p0, v0, p1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :pswitch_7
    check-cast p1, Ljava/lang/Void;

    .line 119
    .line 120
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 121
    .line 122
    goto :goto_0

    .line 123
    :pswitch_8
    check-cast p1, Ljava/io/IOException;

    .line 124
    .line 125
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :pswitch_9
    check-cast p1, Ljava/lang/Void;

    .line 129
    .line 130
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :pswitch_a
    check-cast p1, Ljava/io/IOException;

    .line 134
    .line 135
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 139
    .line 140
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 141
    .line 142
    goto :goto_0

    .line 143
    :pswitch_c
    check-cast p1, Ljava/io/IOException;

    .line 144
    .line 145
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    new-instance p0, Ljava/lang/Exception;

    .line 149
    .line 150
    const-string v0, "Migration to DownloadTransform failed."

    .line 151
    .line 152
    invoke-direct {p0, v0, p1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 153
    .line 154
    .line 155
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 156
    .line 157
    goto :goto_0

    .line 158
    :pswitch_d
    check-cast p1, Ljava/io/IOException;

    .line 159
    .line 160
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 161
    .line 162
    goto :goto_0

    .line 163
    :pswitch_e
    check-cast p1, Ljava/lang/Void;

    .line 164
    .line 165
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 166
    .line 167
    goto :goto_0

    .line 168
    :pswitch_f
    check-cast p1, Ljava/io/IOException;

    .line 169
    .line 170
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 171
    .line 172
    goto :goto_0

    .line 173
    :pswitch_10
    check-cast p1, Ljava/io/IOException;

    .line 174
    .line 175
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 176
    .line 177
    goto :goto_0

    .line 178
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 179
    .line 180
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 181
    .line 182
    goto :goto_0

    .line 183
    :pswitch_12
    check-cast p1, Ltxv;

    .line 184
    .line 185
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    invoke-virtual {p0}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast p1, Ltxv;

    .line 195
    .line 196
    sget-object v0, Laayr;->a:Laayr;

    .line 197
    .line 198
    iput-object v0, p1, Ltxv;->d:Laaxu;

    .line 199
    .line 200
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    check-cast p0, Ltxv;

    .line 205
    .line 206
    goto :goto_0

    .line 207
    :pswitch_13
    check-cast p1, Ljava/lang/Void;

    .line 208
    .line 209
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 210
    .line 211
    :goto_0
    return-object p0

    .line 212
    nop

    .line 213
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
