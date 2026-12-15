.class public final Ldmy;
.super Landroid/widget/FrameLayout;
.source "PG"

# interfaces
.implements Lbnr;


# static fields
.field public static final synthetic a:[Laczx;


# instance fields
.field private final A:Lacze;

.field private final B:Lacze;

.field private final C:Lacze;

.field private final D:Lacze;

.field private final E:Lacze;

.field private final F:Lacze;

.field private final G:Z

.field private H:Ladds;

.field private final I:Landroid/graphics/Paint;

.field private final J:Lykw;

.field public b:Ladci;

.field public c:Landroid/view/View;

.field public d:Landroid/view/View;

.field public e:Landroid/view/View;

.field public f:Landroid/view/View;

.field public final g:Ldmw;

.field public h:Ldmv;

.field public final i:Lacze;

.field public final j:Lacze;

.field public final k:Lacze;

.field public final l:Ldmq;

.field public final m:Ldmr;

.field public final n:Ldms;

.field public final o:Ldmt;

.field public p:Landroid/util/Size;

.field public q:Ldnk;

.field public final r:Ldir;

.field private final s:Ldoj;

.field private final t:Landroid/widget/FrameLayout;

.field private final u:Lacze;

.field private final v:Lacze;

.field private final w:Lacze;

.field private final x:Lacze;

.field private final y:Lacze;

.field private final z:Lacze;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/16 v0, 0xf

    .line 2
    .line 3
    new-array v0, v0, [Laczx;

    .line 4
    .line 5
    new-instance v1, Lacyp;

    .line 6
    .line 7
    const-string v2, "onServerSideCloseCallback"

    .line 8
    .line 9
    const-string v3, "getOnServerSideCloseCallback()Lcom/android/personalcontext/ace/client/clientsdk/compat/AceEmbeddedSurfaceViewCompat$OnServerSideCloseCallback;"

    .line 10
    .line 11
    const-class v4, Ldmy;

    .line 12
    .line 13
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v1, v0, v2

    .line 18
    .line 19
    new-instance v1, Lacyp;

    .line 20
    .line 21
    const-string v2, "sessionVisibility"

    .line 22
    .line 23
    const-string v3, "getSessionVisibility$third_party_java_android_app_personalcontext_java_com_android_personalcontext_ace_client_clientsdk_compat_compat()Lcom/android/personalcontext/ace/client/clientsdk/state/AceEmbeddedUiVisibility;"

    .line 24
    .line 25
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    aput-object v1, v0, v2

    .line 30
    .line 31
    new-instance v1, Lacyp;

    .line 32
    .line 33
    const-string v2, "hints"

    .line 34
    .line 35
    const-string v3, "getHints()Ljava/util/Set;"

    .line 36
    .line 37
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const/4 v2, 0x2

    .line 41
    aput-object v1, v0, v2

    .line 42
    .line 43
    new-instance v1, Lacyp;

    .line 44
    .line 45
    const-string v2, "backgroundSurfaceColor"

    .line 46
    .line 47
    const-string v3, "getBackgroundSurfaceColor()I"

    .line 48
    .line 49
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    const/4 v2, 0x3

    .line 53
    aput-object v1, v0, v2

    .line 54
    .line 55
    new-instance v1, Lacyp;

    .line 56
    .line 57
    const-string v2, "overlapBehavior"

    .line 58
    .line 59
    const-string v3, "getOverlapBehavior()Lcom/android/personalcontext/ace/client/clientsdk/state/AceEmbeddedOverlapBehavior;"

    .line 60
    .line 61
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    const/4 v2, 0x4

    .line 65
    aput-object v1, v0, v2

    .line 66
    .line 67
    new-instance v1, Lacyp;

    .line 68
    .line 69
    const-string v2, "overlapInsets"

    .line 70
    .line 71
    const-string v3, "getOverlapInsets()Lcom/android/personalcontext/ace/client/clientsdk/utils/NullableRect;"

    .line 72
    .line 73
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const/4 v2, 0x5

    .line 77
    aput-object v1, v0, v2

    .line 78
    .line 79
    new-instance v1, Lacyp;

    .line 80
    .line 81
    const-string v2, "clientNestedScrollAxes"

    .line 82
    .line 83
    const-string v3, "getClientNestedScrollAxes()I"

    .line 84
    .line 85
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    const/4 v2, 0x6

    .line 89
    aput-object v1, v0, v2

    .line 90
    .line 91
    new-instance v1, Lacyp;

    .line 92
    .line 93
    const-string v2, "clientNestedScrollAxisLocked"

    .line 94
    .line 95
    const-string v3, "getClientNestedScrollAxisLocked()Z"

    .line 96
    .line 97
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    const/4 v2, 0x7

    .line 101
    aput-object v1, v0, v2

    .line 102
    .line 103
    new-instance v1, Lacyp;

    .line 104
    .line 105
    const-string v2, "shouldBlur"

    .line 106
    .line 107
    const-string v3, "getShouldBlur()Z"

    .line 108
    .line 109
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    const/16 v2, 0x8

    .line 113
    .line 114
    aput-object v1, v0, v2

    .line 115
    .line 116
    new-instance v1, Lacyp;

    .line 117
    .line 118
    const-string v2, "themeResourceId"

    .line 119
    .line 120
    const-string v3, "getThemeResourceId()I"

    .line 121
    .line 122
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    const/16 v2, 0x9

    .line 126
    .line 127
    aput-object v1, v0, v2

    .line 128
    .line 129
    new-instance v1, Lacyp;

    .line 130
    .line 131
    const-string v2, "extras"

    .line 132
    .line 133
    const-string v3, "getExtras()Landroid/os/Bundle;"

    .line 134
    .line 135
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    const/16 v2, 0xa

    .line 139
    .line 140
    aput-object v1, v0, v2

    .line 141
    .line 142
    new-instance v1, Lacyp;

    .line 143
    .line 144
    const-string v2, "shouldHideOnUpdating"

    .line 145
    .line 146
    const-string v3, "getShouldHideOnUpdating()Z"

    .line 147
    .line 148
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    const/16 v2, 0xb

    .line 152
    .line 153
    aput-object v1, v0, v2

    .line 154
    .line 155
    new-instance v1, Lacyp;

    .line 156
    .line 157
    const-string v2, "zOrderOverrides"

    .line 158
    .line 159
    const-string v3, "getZOrderOverrides$third_party_java_android_app_personalcontext_java_com_android_personalcontext_ace_client_clientsdk_compat_compat()Ljava/util/Map;"

    .line 160
    .line 161
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    const/16 v2, 0xc

    .line 165
    .line 166
    aput-object v1, v0, v2

    .line 167
    .line 168
    new-instance v1, Lacyp;

    .line 169
    .line 170
    const-string v2, "debugBorderEnabled"

    .line 171
    .line 172
    const-string v3, "getDebugBorderEnabled()Z"

    .line 173
    .line 174
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    const/16 v2, 0xd

    .line 178
    .line 179
    aput-object v1, v0, v2

    .line 180
    .line 181
    new-instance v1, Lacyp;

    .line 182
    .line 183
    const-string v2, "debugBorderWidthPx"

    .line 184
    .line 185
    const-string v3, "getDebugBorderWidthPx()F"

    .line 186
    .line 187
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    const/16 v2, 0xe

    .line 191
    .line 192
    aput-object v1, v0, v2

    .line 193
    .line 194
    sput-object v0, Ldmy;->a:[Laczx;

    .line 195
    .line 196
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "context"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-direct {v0, v1, v2, v3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 16
    .line 17
    .line 18
    new-instance v4, Lykw;

    .line 19
    .line 20
    const-wide/16 v5, 0x0

    .line 21
    .line 22
    const/4 v7, 0x7

    .line 23
    invoke-direct {v4, v5, v6, v7}, Lykw;-><init>(JI)V

    .line 24
    .line 25
    .line 26
    iput-object v4, v0, Ldmy;->J:Lykw;

    .line 27
    .line 28
    sget-object v4, Ldoj;->b:Ldoi;

    .line 29
    .line 30
    iput-object v4, v0, Ldmy;->s:Ldoj;

    .line 31
    .line 32
    new-instance v4, Landroid/widget/FrameLayout;

    .line 33
    .line 34
    invoke-virtual {v0}, Ldmy;->getContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    invoke-direct {v4, v5}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    new-instance v5, Landroid/widget/FrameLayout$LayoutParams;

    .line 42
    .line 43
    const/4 v6, -0x1

    .line 44
    invoke-direct {v5, v6, v6}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v4, v5}, Ldmy;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 48
    .line 49
    .line 50
    iput-object v4, v0, Ldmy;->t:Landroid/widget/FrameLayout;

    .line 51
    .line 52
    new-instance v4, Ldmw;

    .line 53
    .line 54
    invoke-direct {v4, v0}, Ldmw;-><init>(Ldmy;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v4, v3}, Landroid/view/View;->setVisibility(I)V

    .line 58
    .line 59
    .line 60
    const/4 v5, 0x1

    .line 61
    invoke-virtual {v4, v5}, Ldmw;->setZOrderOnTop(Z)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v4}, Ldmw;->getHolder()Landroid/view/SurfaceHolder;

    .line 65
    .line 66
    .line 67
    move-result-object v8

    .line 68
    const/4 v9, -0x3

    .line 69
    invoke-interface {v8, v9}, Landroid/view/SurfaceHolder;->setFormat(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v4}, Ldmw;->getHolder()Landroid/view/SurfaceHolder;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    invoke-interface {v8, v3, v3}, Landroid/view/SurfaceHolder;->setFixedSize(II)V

    .line 77
    .line 78
    .line 79
    iput-object v4, v0, Ldmy;->g:Ldmw;

    .line 80
    .line 81
    new-instance v4, Lcsk;

    .line 82
    .line 83
    const/16 v8, 0xe

    .line 84
    .line 85
    invoke-direct {v4, v8}, Lcsk;-><init>(I)V

    .line 86
    .line 87
    .line 88
    new-instance v9, Ldna;

    .line 89
    .line 90
    invoke-direct {v9, v2, v4}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 91
    .line 92
    .line 93
    iput-object v9, v0, Ldmy;->i:Lacze;

    .line 94
    .line 95
    sget-object v4, Ldns;->a:Ldns;

    .line 96
    .line 97
    new-instance v9, Ldmu;

    .line 98
    .line 99
    const/16 v10, 0xb

    .line 100
    .line 101
    invoke-direct {v9, v0, v10}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    new-instance v11, Ldna;

    .line 105
    .line 106
    invoke-direct {v11, v4, v9}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 107
    .line 108
    .line 109
    iput-object v11, v0, Ldmy;->j:Lacze;

    .line 110
    .line 111
    new-instance v4, Ldmu;

    .line 112
    .line 113
    const/16 v9, 0xc

    .line 114
    .line 115
    invoke-direct {v4, v0, v9}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    new-instance v11, Ldmz;

    .line 119
    .line 120
    invoke-direct {v11, v4}, Ldmz;-><init>(Lacxs;)V

    .line 121
    .line 122
    .line 123
    iput-object v11, v0, Ldmy;->u:Lacze;

    .line 124
    .line 125
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    new-instance v11, Ldmu;

    .line 130
    .line 131
    const/16 v12, 0xd

    .line 132
    .line 133
    invoke-direct {v11, v0, v12}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 134
    .line 135
    .line 136
    new-instance v13, Ldna;

    .line 137
    .line 138
    invoke-direct {v13, v4, v11}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 139
    .line 140
    .line 141
    iput-object v13, v0, Ldmy;->v:Lacze;

    .line 142
    .line 143
    sget-object v11, Ldnb;->a:Ldnb;

    .line 144
    .line 145
    new-instance v13, Ldmu;

    .line 146
    .line 147
    invoke-direct {v13, v0, v8}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 148
    .line 149
    .line 150
    new-instance v14, Ldna;

    .line 151
    .line 152
    invoke-direct {v14, v11, v13}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 153
    .line 154
    .line 155
    iput-object v14, v0, Ldmy;->w:Lacze;

    .line 156
    .line 157
    sget-object v11, Ldol;->a:Ldol;

    .line 158
    .line 159
    new-instance v13, Ldmu;

    .line 160
    .line 161
    invoke-direct {v13, v0, v3}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 162
    .line 163
    .line 164
    new-instance v15, Ldna;

    .line 165
    .line 166
    invoke-direct {v15, v11, v13}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 167
    .line 168
    .line 169
    iput-object v15, v0, Ldmy;->x:Lacze;

    .line 170
    .line 171
    const/4 v11, 0x3

    .line 172
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 173
    .line 174
    .line 175
    move-result-object v13

    .line 176
    move/from16 v16, v8

    .line 177
    .line 178
    new-instance v8, Ldmu;

    .line 179
    .line 180
    const/4 v9, 0x2

    .line 181
    invoke-direct {v8, v0, v9}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 182
    .line 183
    .line 184
    new-instance v12, Ldna;

    .line 185
    .line 186
    invoke-direct {v12, v13, v8}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 187
    .line 188
    .line 189
    iput-object v12, v0, Ldmy;->y:Lacze;

    .line 190
    .line 191
    sget-object v8, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 192
    .line 193
    new-instance v13, Ldmu;

    .line 194
    .line 195
    invoke-direct {v13, v0, v11}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    new-instance v10, Ldna;

    .line 199
    .line 200
    invoke-direct {v10, v8, v13}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 201
    .line 202
    .line 203
    iput-object v10, v0, Ldmy;->z:Lacze;

    .line 204
    .line 205
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 206
    .line 207
    new-instance v13, Ldmu;

    .line 208
    .line 209
    const/4 v11, 0x4

    .line 210
    invoke-direct {v13, v0, v11}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 211
    .line 212
    .line 213
    move/from16 v19, v11

    .line 214
    .line 215
    new-instance v11, Ldna;

    .line 216
    .line 217
    invoke-direct {v11, v8, v13}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 218
    .line 219
    .line 220
    iput-object v11, v0, Ldmy;->A:Lacze;

    .line 221
    .line 222
    new-instance v13, Ldmu;

    .line 223
    .line 224
    const/4 v9, 0x5

    .line 225
    invoke-direct {v13, v0, v9}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 226
    .line 227
    .line 228
    move/from16 v20, v9

    .line 229
    .line 230
    new-instance v9, Ldna;

    .line 231
    .line 232
    invoke-direct {v9, v4, v13}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 233
    .line 234
    .line 235
    iput-object v9, v0, Ldmy;->B:Lacze;

    .line 236
    .line 237
    sget-object v4, Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;

    .line 238
    .line 239
    new-instance v9, Ldmu;

    .line 240
    .line 241
    const/4 v13, 0x6

    .line 242
    invoke-direct {v9, v0, v13}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 243
    .line 244
    .line 245
    new-instance v6, Ldna;

    .line 246
    .line 247
    invoke-direct {v6, v4, v9}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 248
    .line 249
    .line 250
    iput-object v6, v0, Ldmy;->C:Lacze;

    .line 251
    .line 252
    new-instance v4, Ldmu;

    .line 253
    .line 254
    invoke-direct {v4, v0, v7}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 255
    .line 256
    .line 257
    new-instance v6, Ldna;

    .line 258
    .line 259
    invoke-direct {v6, v8, v4}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 260
    .line 261
    .line 262
    iput-object v6, v0, Ldmy;->D:Lacze;

    .line 263
    .line 264
    sget-object v4, Lacup;->a:Lacup;

    .line 265
    .line 266
    new-instance v9, Ldmu;

    .line 267
    .line 268
    const/16 v7, 0x8

    .line 269
    .line 270
    invoke-direct {v9, v0, v7}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    new-instance v7, Ldna;

    .line 274
    .line 275
    invoke-direct {v7, v4, v9}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 276
    .line 277
    .line 278
    iput-object v7, v0, Ldmy;->k:Lacze;

    .line 279
    .line 280
    new-instance v4, Ldmu;

    .line 281
    .line 282
    const/16 v7, 0x9

    .line 283
    .line 284
    invoke-direct {v4, v0, v7}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 285
    .line 286
    .line 287
    new-instance v9, Ldna;

    .line 288
    .line 289
    invoke-direct {v9, v8, v4}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 290
    .line 291
    .line 292
    iput-object v9, v0, Ldmy;->E:Lacze;

    .line 293
    .line 294
    invoke-virtual {v0}, Ldmy;->getResources()Landroid/content/res/Resources;

    .line 295
    .line 296
    .line 297
    move-result-object v4

    .line 298
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 299
    .line 300
    .line 301
    move-result-object v4

    .line 302
    const/high16 v8, 0x3f800000    # 1.0f

    .line 303
    .line 304
    invoke-static {v5, v8, v4}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 309
    .line 310
    .line 311
    move-result-object v4

    .line 312
    new-instance v8, Ldmu;

    .line 313
    .line 314
    const/16 v7, 0xa

    .line 315
    .line 316
    invoke-direct {v8, v0, v7}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 317
    .line 318
    .line 319
    new-instance v7, Ldna;

    .line 320
    .line 321
    invoke-direct {v7, v4, v8}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 322
    .line 323
    .line 324
    iput-object v7, v0, Ldmy;->F:Lacze;

    .line 325
    .line 326
    new-instance v4, Ldmq;

    .line 327
    .line 328
    invoke-direct {v4, v0}, Ldmq;-><init>(Ldmy;)V

    .line 329
    .line 330
    .line 331
    iput-object v4, v0, Ldmy;->l:Ldmq;

    .line 332
    .line 333
    new-instance v4, Ldmr;

    .line 334
    .line 335
    invoke-direct {v4, v0}, Ldmr;-><init>(Ldmy;)V

    .line 336
    .line 337
    .line 338
    iput-object v4, v0, Ldmy;->m:Ldmr;

    .line 339
    .line 340
    new-instance v4, Ldms;

    .line 341
    .line 342
    invoke-direct {v4, v0}, Ldms;-><init>(Ldmy;)V

    .line 343
    .line 344
    .line 345
    iput-object v4, v0, Ldmy;->n:Ldms;

    .line 346
    .line 347
    new-instance v4, Ldmt;

    .line 348
    .line 349
    invoke-direct {v4, v0}, Ldmt;-><init>(Ldmy;)V

    .line 350
    .line 351
    .line 352
    iput-object v4, v0, Ldmy;->o:Ldmt;

    .line 353
    .line 354
    new-instance v4, Ldir;

    .line 355
    .line 356
    invoke-direct {v4, v0}, Ldir;-><init>(Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    iput-object v4, v0, Ldmy;->r:Ldir;

    .line 360
    .line 361
    invoke-virtual {v0, v5}, Ldmy;->setNestedScrollingEnabled(Z)V

    .line 362
    .line 363
    .line 364
    iput-boolean v5, v0, Ldmy;->G:Z

    .line 365
    .line 366
    new-instance v4, Landroid/util/Size;

    .line 367
    .line 368
    invoke-direct {v4, v3, v3}, Landroid/util/Size;-><init>(II)V

    .line 369
    .line 370
    .line 371
    iput-object v4, v0, Ldmy;->p:Landroid/util/Size;

    .line 372
    .line 373
    new-instance v4, Landroid/graphics/Paint;

    .line 374
    .line 375
    invoke-direct {v4, v5}, Landroid/graphics/Paint;-><init>(I)V

    .line 376
    .line 377
    .line 378
    sget-object v8, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 379
    .line 380
    invoke-virtual {v4, v8}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 381
    .line 382
    .line 383
    iput-object v4, v0, Ldmy;->I:Landroid/graphics/Paint;

    .line 384
    .line 385
    sget-object v4, Ldlo;->a:[I

    .line 386
    .line 387
    invoke-virtual {v1, v2, v4, v3, v3}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 388
    .line 389
    .line 390
    move-result-object v1

    .line 391
    :try_start_0
    invoke-virtual {v0}, Ldmy;->b()I

    .line 392
    .line 393
    .line 394
    move-result v4

    .line 395
    invoke-virtual {v1, v5, v4}, Landroid/content/res/TypedArray;->getColor(II)I

    .line 396
    .line 397
    .line 398
    move-result v4

    .line 399
    invoke-virtual {v0, v4}, Ldmy;->l(I)V

    .line 400
    .line 401
    .line 402
    const/4 v4, -0x1

    .line 403
    invoke-virtual {v1, v13, v4}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 404
    .line 405
    .line 406
    move-result v4

    .line 407
    sget-object v5, Ldng;->a:Ljava/util/List;

    .line 408
    .line 409
    sget-object v5, Ldng;->a:Ljava/util/List;

    .line 410
    .line 411
    invoke-static {v5, v4}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v4

    .line 415
    check-cast v4, Ldnf;

    .line 416
    .line 417
    if-nez v4, :cond_0

    .line 418
    .line 419
    invoke-virtual {v0}, Ldmy;->f()Ldnf;

    .line 420
    .line 421
    .line 422
    move-result-object v4

    .line 423
    :cond_0
    const-string v5, "<set-?>"

    .line 424
    .line 425
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 426
    .line 427
    .line 428
    sget-object v5, Ldmy;->a:[Laczx;

    .line 429
    .line 430
    aget-object v8, v5, v19

    .line 431
    .line 432
    invoke-interface {v14, v8, v4}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    invoke-virtual {v0}, Ldmy;->h()Ldol;

    .line 436
    .line 437
    .line 438
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v0}, Ldmy;->h()Ldol;

    .line 442
    .line 443
    .line 444
    move-result-object v4

    .line 445
    iget-object v4, v4, Ldol;->b:Ljava/lang/Float;

    .line 446
    .line 447
    const/16 v8, 0x8

    .line 448
    .line 449
    invoke-static {v1, v8, v4}, Ldmy;->s(Landroid/content/res/TypedArray;ILjava/lang/Float;)Ljava/lang/Float;

    .line 450
    .line 451
    .line 452
    move-result-object v4

    .line 453
    invoke-virtual {v0}, Ldmy;->h()Ldol;

    .line 454
    .line 455
    .line 456
    move-result-object v8

    .line 457
    iget-object v8, v8, Ldol;->c:Ljava/lang/Float;

    .line 458
    .line 459
    const/16 v14, 0xa

    .line 460
    .line 461
    invoke-static {v1, v14, v8}, Ldmy;->s(Landroid/content/res/TypedArray;ILjava/lang/Float;)Ljava/lang/Float;

    .line 462
    .line 463
    .line 464
    move-result-object v8

    .line 465
    invoke-virtual {v0}, Ldmy;->h()Ldol;

    .line 466
    .line 467
    .line 468
    move-result-object v14

    .line 469
    iget-object v14, v14, Ldol;->d:Ljava/lang/Float;

    .line 470
    .line 471
    move/from16 v21, v13

    .line 472
    .line 473
    const/16 v13, 0x9

    .line 474
    .line 475
    invoke-static {v1, v13, v14}, Ldmy;->s(Landroid/content/res/TypedArray;ILjava/lang/Float;)Ljava/lang/Float;

    .line 476
    .line 477
    .line 478
    move-result-object v13

    .line 479
    invoke-virtual {v0}, Ldmy;->h()Ldol;

    .line 480
    .line 481
    .line 482
    move-result-object v14

    .line 483
    iget-object v14, v14, Ldol;->e:Ljava/lang/Float;

    .line 484
    .line 485
    const/4 v2, 0x7

    .line 486
    invoke-static {v1, v2, v14}, Ldmy;->s(Landroid/content/res/TypedArray;ILjava/lang/Float;)Ljava/lang/Float;

    .line 487
    .line 488
    .line 489
    move-result-object v14

    .line 490
    new-instance v2, Ldol;

    .line 491
    .line 492
    invoke-direct {v2, v4, v8, v13, v14}, Ldol;-><init>(Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;)V

    .line 493
    .line 494
    .line 495
    aget-object v4, v5, v20

    .line 496
    .line 497
    invoke-interface {v15, v4, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 498
    .line 499
    .line 500
    invoke-virtual {v0}, Ldmy;->c()I

    .line 501
    .line 502
    .line 503
    move-result v2

    .line 504
    const/4 v4, 0x2

    .line 505
    invoke-virtual {v1, v4, v2}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 506
    .line 507
    .line 508
    move-result v2

    .line 509
    aget-object v4, v5, v21

    .line 510
    .line 511
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 512
    .line 513
    .line 514
    move-result-object v2

    .line 515
    invoke-interface {v12, v4, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v0}, Ldmy;->o()Z

    .line 519
    .line 520
    .line 521
    move-result v2

    .line 522
    const/4 v4, 0x3

    .line 523
    invoke-virtual {v1, v4, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 524
    .line 525
    .line 526
    move-result v2

    .line 527
    const/16 v22, 0x7

    .line 528
    .line 529
    aget-object v4, v5, v22

    .line 530
    .line 531
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 532
    .line 533
    .line 534
    move-result-object v2

    .line 535
    invoke-interface {v10, v4, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 536
    .line 537
    .line 538
    invoke-virtual {v0}, Ldmy;->q()Z

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    const/16 v4, 0xb

    .line 543
    .line 544
    invoke-virtual {v1, v4, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 545
    .line 546
    .line 547
    move-result v2

    .line 548
    const/16 v23, 0x8

    .line 549
    .line 550
    aget-object v4, v5, v23

    .line 551
    .line 552
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 553
    .line 554
    .line 555
    move-result-object v2

    .line 556
    invoke-interface {v11, v4, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    invoke-virtual {v0}, Ldmy;->d()I

    .line 560
    .line 561
    .line 562
    move-result v2

    .line 563
    const/16 v4, 0xd

    .line 564
    .line 565
    invoke-virtual {v1, v4, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 566
    .line 567
    .line 568
    move-result v2

    .line 569
    invoke-virtual {v0, v2}, Ldmy;->n(I)V

    .line 570
    .line 571
    .line 572
    invoke-virtual {v0}, Ldmy;->r()Z

    .line 573
    .line 574
    .line 575
    move-result v2

    .line 576
    const/16 v4, 0xc

    .line 577
    .line 578
    invoke-virtual {v1, v4, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 579
    .line 580
    .line 581
    move-result v2

    .line 582
    const/16 v18, 0xb

    .line 583
    .line 584
    aget-object v4, v5, v18

    .line 585
    .line 586
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 587
    .line 588
    .line 589
    move-result-object v2

    .line 590
    invoke-interface {v6, v4, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 591
    .line 592
    .line 593
    invoke-virtual {v1, v3, v3}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 594
    .line 595
    .line 596
    move-result v2

    .line 597
    if-eqz v2, :cond_1

    .line 598
    .line 599
    new-instance v2, Landroid/animation/LayoutTransition;

    .line 600
    .line 601
    invoke-direct {v2}, Landroid/animation/LayoutTransition;-><init>()V

    .line 602
    .line 603
    .line 604
    invoke-virtual {v0, v2}, Ldmy;->setLayoutTransition(Landroid/animation/LayoutTransition;)V

    .line 605
    .line 606
    .line 607
    :cond_1
    invoke-virtual {v0}, Ldmy;->p()Z

    .line 608
    .line 609
    .line 610
    move-result v2

    .line 611
    move/from16 v3, v19

    .line 612
    .line 613
    invoke-virtual {v1, v3, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 614
    .line 615
    .line 616
    move-result v2

    .line 617
    const/16 v17, 0xd

    .line 618
    .line 619
    aget-object v3, v5, v17

    .line 620
    .line 621
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 622
    .line 623
    .line 624
    move-result-object v2

    .line 625
    invoke-interface {v9, v3, v2}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 626
    .line 627
    .line 628
    invoke-virtual {v0}, Ldmy;->a()F

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    move/from16 v2, v20

    .line 633
    .line 634
    invoke-virtual {v1, v2, v0}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 635
    .line 636
    .line 637
    move-result v0

    .line 638
    aget-object v2, v5, v16

    .line 639
    .line 640
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    invoke-interface {v7, v2, v0}, Lacze;->b(Laczx;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 645
    .line 646
    .line 647
    const/4 v0, 0x0

    .line 648
    invoke-static {v1, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 649
    .line 650
    .line 651
    return-void

    .line 652
    :catchall_0
    move-exception v0

    .line 653
    move-object v2, v0

    .line 654
    :try_start_1
    throw v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 655
    :catchall_1
    move-exception v0

    .line 656
    invoke-static {v1, v2}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 657
    .line 658
    .line 659
    throw v0
.end method

.method private static final s(Landroid/content/res/TypedArray;ILjava/lang/Float;)Ljava/lang/Float;
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p2}, Ljava/lang/Float;->floatValue()F

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/high16 p2, 0x7fc00000    # Float.NaN

    .line 9
    .line 10
    :goto_0
    invoke-virtual {p0, p1, p2}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p0}, Ljava/lang/Float;->isNaN(F)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_1

    .line 22
    :cond_1
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_1
    return-object p0
.end method


# virtual methods
.method public final a()F
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->F:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Number;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Number;->floatValue()F

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final b()I
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->v:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final c()I
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->y:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->B:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Number;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method protected final dispatchDraw(Landroid/graphics/Canvas;)V
    .locals 6

    .line 1
    const-string v0, "canvas"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchDraw(Landroid/graphics/Canvas;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Ldmy;->p()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Ldmy;->a()F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    cmpg-float v0, v0, v1

    .line 21
    .line 22
    if-lez v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Ldmy;->a()F

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    const/high16 v1, 0x40000000    # 2.0f

    .line 29
    .line 30
    div-float v1, v0, v1

    .line 31
    .line 32
    invoke-virtual {p0}, Ldmy;->getWidth()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    int-to-float v0, v0

    .line 37
    invoke-virtual {p0}, Ldmy;->getHeight()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    int-to-float v2, v2

    .line 42
    sub-float v3, v0, v1

    .line 43
    .line 44
    cmpg-float v0, v3, v1

    .line 45
    .line 46
    if-lez v0, :cond_1

    .line 47
    .line 48
    sub-float v4, v2, v1

    .line 49
    .line 50
    cmpg-float v0, v4, v1

    .line 51
    .line 52
    if-lez v0, :cond_1

    .line 53
    .line 54
    iget-object v5, p0, Ldmy;->I:Landroid/graphics/Paint;

    .line 55
    .line 56
    invoke-virtual {p0}, Ldmy;->a()F

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    invoke-virtual {v5, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Ldmy;->r:Ldir;

    .line 64
    .line 65
    invoke-virtual {p0}, Ldir;->e()Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    const/4 v0, 0x1

    .line 70
    if-eq v0, p0, :cond_0

    .line 71
    .line 72
    const/high16 p0, -0x10000

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    const p0, -0xff0100

    .line 76
    .line 77
    .line 78
    :goto_0
    invoke-virtual {v5, p0}, Landroid/graphics/Paint;->setColor(I)V

    .line 79
    .line 80
    .line 81
    move v2, v1

    .line 82
    move-object v0, p1

    .line 83
    invoke-virtual/range {v0 .. v5}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 84
    .line 85
    .line 86
    :cond_1
    return-void
.end method

.method public final dispatchNestedFling(FFZ)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3}, Ldmr;->b(FFZ)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final dispatchNestedPreFling(FF)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Ldmr;->c(FF)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final dispatchNestedPreScroll(II[I[I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, p4}, Ldmr;->d(II[I[I)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final dispatchNestedScroll(IIII[I)Z
    .locals 8

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    iget-object v0, p0, Ldmr;->b:Lbns;

    .line 4
    .line 5
    const/4 v6, 0x0

    .line 6
    const/4 v7, 0x0

    .line 7
    move v1, p1

    .line 8
    move v2, p2

    .line 9
    move v3, p3

    .line 10
    move v4, p4

    .line 11
    move-object v5, p5

    .line 12
    invoke-virtual/range {v0 .. v7}, Lbns;->f(IIII[II[I)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final e()Landroid/os/Bundle;
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->C:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Landroid/os/Bundle;

    .line 14
    .line 15
    return-object p0
.end method

.method public final f()Ldnf;
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->w:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ldnf;

    .line 13
    .line 14
    return-object p0
.end method

.method public final g()Ldoe;
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->j:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ldoe;

    .line 13
    .line 14
    return-object p0
.end method

.method public final getLayoutTransition()Landroid/animation/LayoutTransition;
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->t:Landroid/widget/FrameLayout;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getLayoutTransition()Landroid/animation/LayoutTransition;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h()Ldol;
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->x:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ldol;

    .line 13
    .line 14
    return-object p0
.end method

.method public final hasNestedScrollingParent()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    iget-object p0, p0, Ldmr;->b:Lbns;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Lbns;->g(I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final i()Ljava/util/Map;
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->k:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/util/Map;

    .line 14
    .line 15
    return-object p0
.end method

.method public final invalidate()V
    .locals 0

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->invalidate()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Ldmy;->g:Ldmw;

    .line 5
    .line 6
    invoke-virtual {p0}, Ldmw;->invalidate()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final isNestedScrollingEnabled()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    iget-object p0, p0, Ldmr;->b:Lbns;

    .line 4
    .line 5
    iget-boolean p0, p0, Lbns;->b:Z

    .line 6
    .line 7
    return p0
.end method

.method public final j()Ljava/util/Set;
    .locals 3

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    const-string v1, "property"

    .line 7
    .line 8
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ldmy;->u:Lacze;

    .line 12
    .line 13
    check-cast p0, Ldmz;

    .line 14
    .line 15
    iget-object p0, p0, Ldmz;->b:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    return-object p0

    .line 20
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 21
    .line 22
    invoke-interface {v0}, Laczx;->c()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    new-instance v1, Ljava/lang/StringBuilder;

    .line 27
    .line 28
    const-string v2, "Property "

    .line 29
    .line 30
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    const-string v0, " should be initialized before get"

    .line 37
    .line 38
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public final k()Ladci;
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->b:Ladci;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "coroutineScope"

    .line 6
    .line 7
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    :cond_0
    return-object p0
.end method

.method public final l(I)V
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p0, p0, Ldmy;->v:Lacze;

    .line 11
    .line 12
    invoke-interface {p0, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final m(Ljava/util/Set;)V
    .locals 2

    .line 1
    const-string v0, "<set-?>"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ldmy;->a:[Laczx;

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    aget-object v0, v0, v1

    .line 10
    .line 11
    const-string v1, "property"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "value"

    .line 17
    .line 18
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ldmy;->u:Lacze;

    .line 22
    .line 23
    check-cast p0, Ldmz;

    .line 24
    .line 25
    iget-object v0, p0, Ldmz;->b:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    iput-object p1, p0, Ldmz;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object p0, p0, Ldmz;->a:Lacxs;

    .line 36
    .line 37
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void
.end method

.method public final n(I)V
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget-object p0, p0, Ldmy;->B:Lacze;

    .line 12
    .line 13
    invoke-interface {p0, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final o()Z
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmy;->z:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method protected final onAttachedToWindow()V
    .locals 9

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ldmy;->b:Ladci;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    if-nez v0, :cond_a

    .line 10
    .line 11
    move-object v0, p0

    .line 12
    :goto_0
    if-eqz v0, :cond_4

    .line 13
    .line 14
    const v4, 0x7f0b2a25

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v4}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    instance-of v5, v4, Lcdh;

    .line 22
    .line 23
    if-eqz v5, :cond_0

    .line 24
    .line 25
    check-cast v4, Lcdh;

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_0
    move-object v4, v3

    .line 29
    :goto_1
    if-nez v4, :cond_5

    .line 30
    .line 31
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    if-nez v4, :cond_2

    .line 36
    .line 37
    const v4, 0x7f0b2a24

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, v4}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    instance-of v4, v0, Landroid/view/ViewParent;

    .line 45
    .line 46
    if-eqz v4, :cond_1

    .line 47
    .line 48
    move-object v4, v0

    .line 49
    check-cast v4, Landroid/view/ViewParent;

    .line 50
    .line 51
    goto :goto_2

    .line 52
    :cond_1
    move-object v4, v3

    .line 53
    :cond_2
    :goto_2
    instance-of v0, v4, Landroid/view/View;

    .line 54
    .line 55
    if-eqz v0, :cond_3

    .line 56
    .line 57
    check-cast v4, Landroid/view/View;

    .line 58
    .line 59
    move-object v0, v4

    .line 60
    goto :goto_3

    .line 61
    :cond_3
    move-object v0, v3

    .line 62
    :goto_3
    goto :goto_0

    .line 63
    :cond_4
    move-object v4, v3

    .line 64
    :cond_5
    if-eqz v4, :cond_8

    .line 65
    .line 66
    invoke-interface {v4}, Lcdh;->M()Lcdc;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    const-string v4, "<this>"

    .line 71
    .line 72
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    :goto_4
    iget-object v4, v0, Lcdc;->f:Llhc;

    .line 76
    .line 77
    invoke-virtual {v4}, Llhc;->u()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    check-cast v5, Lcdd;

    .line 82
    .line 83
    if-nez v5, :cond_6

    .line 84
    .line 85
    new-instance v5, Lcdd;

    .line 86
    .line 87
    new-instance v6, Ladfb;

    .line 88
    .line 89
    invoke-direct {v6, v3}, Laddu;-><init>(Ladds;)V

    .line 90
    .line 91
    .line 92
    sget-object v7, Ladcx;->a:Ladcf;

    .line 93
    .line 94
    sget-object v7, Ladly;->a:Ladej;

    .line 95
    .line 96
    invoke-virtual {v7}, Ladej;->g()Ladej;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    invoke-static {v6, v8}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    invoke-direct {v5, v0, v6}, Lcdd;-><init>(Lcdc;Lacwc;)V

    .line 105
    .line 106
    .line 107
    iget-object v4, v4, Llhc;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v4, Ljava/util/concurrent/atomic/AtomicReference;

    .line 110
    .line 111
    invoke-static {v4, v5}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    if-eqz v4, :cond_7

    .line 116
    .line 117
    invoke-virtual {v7}, Ladej;->g()Ladej;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    new-instance v4, Lcde;

    .line 122
    .line 123
    invoke-direct {v4, v5, v3, v2}, Lcde;-><init>(Lcdd;Lacvx;I)V

    .line 124
    .line 125
    .line 126
    invoke-static {v5, v0, v2, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 127
    .line 128
    .line 129
    :cond_6
    iget-object v0, v5, Lcdd;->b:Lacwc;

    .line 130
    .line 131
    if-nez v0, :cond_9

    .line 132
    .line 133
    goto :goto_5

    .line 134
    :cond_7
    goto :goto_4

    .line 135
    :cond_8
    :goto_5
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-static {v0}, Lbou;->p(Landroid/os/Looper;)Landroid/os/Handler;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    const-string v4, "createAsync(...)"

    .line 144
    .line 145
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    sget v4, Ladfr;->a:I

    .line 149
    .line 150
    new-instance v4, Ladfp;

    .line 151
    .line 152
    invoke-direct {v4, v0, v3, v2}, Ladfp;-><init>(Landroid/os/Handler;Ljava/lang/String;Z)V

    .line 153
    .line 154
    .line 155
    move-object v0, v4

    .line 156
    :cond_9
    sget-object v4, Ladds;->d:Lcin;

    .line 157
    .line 158
    invoke-interface {v0, v4}, Lacwc;->get(Lacwb;)Lacwa;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    check-cast v4, Ladds;

    .line 163
    .line 164
    new-instance v5, Ladfb;

    .line 165
    .line 166
    invoke-direct {v5, v4}, Laddu;-><init>(Ladds;)V

    .line 167
    .line 168
    .line 169
    invoke-interface {v0, v5}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    iput-object v0, p0, Ldmy;->b:Ladci;

    .line 178
    .line 179
    :cond_a
    iget-object v0, p0, Ldmy;->q:Ldnk;

    .line 180
    .line 181
    if-nez v0, :cond_b

    .line 182
    .line 183
    new-instance v0, Ldnk;

    .line 184
    .line 185
    invoke-virtual {p0}, Ldmy;->getContext()Landroid/content/Context;

    .line 186
    .line 187
    .line 188
    move-result-object v4

    .line 189
    const-string v5, "getContext(...)"

    .line 190
    .line 191
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    invoke-virtual {p0}, Ldmy;->k()Ladci;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    iget-object v6, p0, Ldmy;->J:Lykw;

    .line 199
    .line 200
    iget-object v7, p0, Ldmy;->s:Ldoj;

    .line 201
    .line 202
    invoke-direct {v0, v4, v5, v6, v7}, Ldnk;-><init>(Landroid/content/Context;Ladci;Lykw;Ldoj;)V

    .line 203
    .line 204
    .line 205
    iput-object v0, p0, Ldmy;->q:Ldnk;

    .line 206
    .line 207
    :cond_b
    invoke-virtual {p0}, Ldmy;->k()Ladci;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    new-instance v4, Lcde;

    .line 212
    .line 213
    invoke-direct {v4, p0, v3, v1}, Lcde;-><init>(Ldmy;Lacvx;I)V

    .line 214
    .line 215
    .line 216
    const/4 v1, 0x3

    .line 217
    invoke-static {v0, v3, v2, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    iput-object v0, p0, Ldmy;->H:Ladds;

    .line 222
    .line 223
    iget-object p0, p0, Ldmy;->n:Ldms;

    .line 224
    .line 225
    iget-object v0, p0, Ldms;->b:Ldmy;

    .line 226
    .line 227
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    invoke-virtual {v1}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 232
    .line 233
    .line 234
    move-result v1

    .line 235
    if-eqz v1, :cond_c

    .line 236
    .line 237
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 238
    .line 239
    .line 240
    move-result-object v1

    .line 241
    invoke-virtual {v1, p0}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->addOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 249
    .line 250
    .line 251
    :cond_c
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 2

    .line 1
    iget-object v0, p0, Ldmy;->H:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Ldmy;->H:Ladds;

    .line 10
    .line 11
    invoke-super {p0}, Landroid/widget/FrameLayout;->onDetachedFromWindow()V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Ldmy;->l:Ldmq;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {v0, v1}, Ldmq;->b(Z)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Ldmy;->m:Ldmr;

    .line 21
    .line 22
    iget-object v0, v0, Ldmr;->b:Lbns;

    .line 23
    .line 24
    iget-object v0, v0, Lbns;->a:Landroid/view/View;

    .line 25
    .line 26
    sget-object v1, Lboz;->a:[I

    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/view/View;->stopNestedScroll()V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Ldmy;->n:Ldms;

    .line 32
    .line 33
    iget-object v0, p0, Ldms;->b:Ldmy;

    .line 34
    .line 35
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-virtual {v1}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {v1, p0}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Ldmy;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->removeOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 57
    .line 58
    .line 59
    :cond_1
    return-void
.end method

.method protected final onFinishInflate()V
    .locals 4

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onFinishInflate()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b00bf

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ldmy;->findViewById(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Ldmy;->c:Landroid/view/View;

    .line 12
    .line 13
    const v0, 0x7f0b00c0

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Ldmy;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Ldmy;->d:Landroid/view/View;

    .line 21
    .line 22
    const v0, 0x7f0b00be

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, v0}, Ldmy;->findViewById(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iput-object v0, p0, Ldmy;->f:Landroid/view/View;

    .line 30
    .line 31
    const/4 v1, 0x3

    .line 32
    new-array v1, v1, [Landroid/view/View;

    .line 33
    .line 34
    const/4 v2, 0x2

    .line 35
    aput-object v0, v1, v2

    .line 36
    .line 37
    iget-object v0, p0, Ldmy;->c:Landroid/view/View;

    .line 38
    .line 39
    iget-object v2, p0, Ldmy;->d:Landroid/view/View;

    .line 40
    .line 41
    const/4 v3, 0x0

    .line 42
    aput-object v0, v1, v3

    .line 43
    .line 44
    const/4 v0, 0x1

    .line 45
    aput-object v2, v1, v0

    .line 46
    .line 47
    invoke-static {v1}, Lzws;->an([Ljava/lang/Object;)Ljava/util/List;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    check-cast v1, Landroid/view/View;

    .line 66
    .line 67
    invoke-virtual {p0, v1}, Ldmy;->removeView(Landroid/view/View;)V

    .line 68
    .line 69
    .line 70
    iget-object v2, p0, Ldmy;->t:Landroid/widget/FrameLayout;

    .line 71
    .line 72
    invoke-virtual {v2, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    new-instance v0, Landroid/widget/FrameLayout;

    .line 77
    .line 78
    invoke-virtual {p0}, Ldmy;->getContext()Landroid/content/Context;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    invoke-direct {v0, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 83
    .line 84
    .line 85
    iget-object v1, p0, Ldmy;->t:Landroid/widget/FrameLayout;

    .line 86
    .line 87
    invoke-virtual {v1, v0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 88
    .line 89
    .line 90
    iput-object v0, p0, Ldmy;->e:Landroid/view/View;

    .line 91
    .line 92
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 5
    .line 6
    iget-boolean v0, p0, Ldmq;->c:Z

    .line 7
    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    iget v0, p0, Ldmq;->d:I

    .line 11
    .line 12
    if-eq v0, p1, :cond_0

    .line 13
    .line 14
    iput p1, p0, Ldmq;->d:I

    .line 15
    .line 16
    invoke-virtual {p0}, Ldmq;->a()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget p1, p0, Ldmq;->e:I

    .line 20
    .line 21
    if-eq p1, p2, :cond_1

    .line 22
    .line 23
    iput p2, p0, Ldmq;->e:I

    .line 24
    .line 25
    invoke-virtual {p0}, Ldmq;->a()V

    .line 26
    .line 27
    .line 28
    :cond_1
    const/4 p1, 0x0

    .line 29
    iput-boolean p1, p0, Ldmq;->c:Z

    .line 30
    .line 31
    :cond_2
    return-void
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/widget/FrameLayout;->onSizeChanged(IIII)V

    .line 2
    .line 3
    .line 4
    new-instance p3, Landroid/util/Size;

    .line 5
    .line 6
    invoke-direct {p3, p1, p2}, Landroid/util/Size;-><init>(II)V

    .line 7
    .line 8
    .line 9
    iput-object p3, p0, Ldmy;->p:Landroid/util/Size;

    .line 10
    .line 11
    return-void
.end method

.method public final onStopNestedScroll(Landroid/view/View;)V
    .locals 1

    .line 1
    const-string v0, "child"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 10
    .line 11
    iget-object p0, p0, Ldmr;->b:Lbns;

    .line 12
    .line 13
    iget-object p0, p0, Lbns;->a:Landroid/view/View;

    .line 14
    .line 15
    sget-object p1, Lboz;->a:[I

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/view/View;->stopNestedScroll()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method protected final onVisibilityChanged(Landroid/view/View;I)V
    .locals 1

    .line 1
    const-string v0, "changedView"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onVisibilityChanged(Landroid/view/View;I)V

    .line 7
    .line 8
    .line 9
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 16
    .line 17
    if-nez p2, :cond_0

    .line 18
    .line 19
    const/4 p1, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p1, 0x0

    .line 22
    :goto_0
    invoke-virtual {p0, p1}, Ldmq;->b(Z)V

    .line 23
    .line 24
    .line 25
    :cond_1
    return-void
.end method

.method public final p()Z
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->E:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final q()Z
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->A:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final r()Z
    .locals 2

    .line 1
    sget-object v0, Ldmy;->a:[Laczx;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    aget-object v0, v0, v1

    .line 6
    .line 7
    iget-object p0, p0, Ldmy;->D:Lacze;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final requestLayout()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->requestLayout()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Ldmy;->G:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput-boolean v0, p0, Ldmq;->c:Z

    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final setLayoutTransition(Landroid/animation/LayoutTransition;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->t:Landroid/widget/FrameLayout;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/widget/FrameLayout;->setLayoutTransition(Landroid/animation/LayoutTransition;)V

    .line 6
    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string p1, "You must use app:animateLayoutChanges instead of android:animateLayoutChanges"

    .line 12
    .line 13
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final setNestedScrollingEnabled(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    iget-object p0, p0, Ldmr;->b:Lbns;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lbns;->a(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final startNestedScroll(I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ldmr;->e(I)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final stopNestedScroll()V
    .locals 0

    .line 1
    iget-object p0, p0, Ldmy;->m:Ldmr;

    .line 2
    .line 3
    invoke-virtual {p0}, Ldmr;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
