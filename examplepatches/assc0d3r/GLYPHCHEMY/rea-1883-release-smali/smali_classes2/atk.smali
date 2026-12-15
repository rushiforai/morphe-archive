.class public interface abstract Latk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lavs;
.implements Laro;


# static fields
.field public static final A:Laqw;

.field public static final B:Laqw;

.field public static final C:Laqw;

.field public static final D:Laqw;

.field public static final E:Laqw;

.field public static final o:Laqw;

.field public static final p:Laqw;

.field public static final q:Laqw;

.field public static final r:Laqw;

.field public static final s:Laqw;

.field public static final t:Laqw;

.field public static final u:Laqw;

.field public static final v:Laqw;

.field public static final w:Laqw;

.field public static final x:Laqw;

.field public static final y:Laqw;

.field public static final z:Laqw;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Laqw;

    .line 2
    .line 3
    const-class v1, Lasu;

    .line 4
    .line 5
    const-string v2, "camerax.core.useCase.defaultSessionConfig"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v1, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Latk;->o:Laqw;

    .line 12
    .line 13
    new-instance v0, Laqw;

    .line 14
    .line 15
    const-string v1, "camerax.core.useCase.defaultCaptureConfig"

    .line 16
    .line 17
    const-class v2, Laqv;

    .line 18
    .line 19
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Latk;->p:Laqw;

    .line 23
    .line 24
    new-instance v0, Laqw;

    .line 25
    .line 26
    const-string v1, "camerax.core.useCase.sessionConfigUnpacker"

    .line 27
    .line 28
    const-class v2, Lasq;

    .line 29
    .line 30
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sput-object v0, Latk;->q:Laqw;

    .line 34
    .line 35
    new-instance v0, Laqw;

    .line 36
    .line 37
    const-string v1, "camerax.core.useCase.captureConfigUnpacker"

    .line 38
    .line 39
    const-class v2, Laqu;

    .line 40
    .line 41
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Latk;->r:Laqw;

    .line 45
    .line 46
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 47
    .line 48
    new-instance v1, Laqw;

    .line 49
    .line 50
    const-string v2, "camerax.core.useCase.surfaceOccupancyPriority"

    .line 51
    .line 52
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    sput-object v1, Latk;->s:Laqw;

    .line 56
    .line 57
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 58
    .line 59
    new-instance v1, Laqw;

    .line 60
    .line 61
    const-string v2, "camerax.core.useCase.sessionType"

    .line 62
    .line 63
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    sput-object v1, Latk;->t:Laqw;

    .line 67
    .line 68
    new-instance v0, Laqw;

    .line 69
    .line 70
    const-string v1, "camerax.core.useCase.targetFrameRate"

    .line 71
    .line 72
    const-class v2, Landroid/util/Range;

    .line 73
    .line 74
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    sput-object v0, Latk;->u:Laqw;

    .line 78
    .line 79
    new-instance v0, Laqw;

    .line 80
    .line 81
    const-string v1, "camerax.core.useCase.isStrictFrameRateRequired"

    .line 82
    .line 83
    const-class v2, Ljava/lang/Boolean;

    .line 84
    .line 85
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    sput-object v0, Latk;->v:Laqw;

    .line 89
    .line 90
    new-instance v0, Laqw;

    .line 91
    .line 92
    const-string v1, "camerax.core.useCase.effectResolutionValidator"

    .line 93
    .line 94
    const-class v4, Lbmy;

    .line 95
    .line 96
    invoke-direct {v0, v1, v4, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Latk;->w:Laqw;

    .line 100
    .line 101
    new-instance v0, Laqw;

    .line 102
    .line 103
    const-string v1, "camerax.core.useCase.resolutionToMaxFrameRate"

    .line 104
    .line 105
    const-class v4, Ljava/util/Map;

    .line 106
    .line 107
    invoke-direct {v0, v1, v4, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Latk;->x:Laqw;

    .line 111
    .line 112
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 113
    .line 114
    new-instance v1, Laqw;

    .line 115
    .line 116
    const-string v4, "camerax.core.useCase.zslDisabled"

    .line 117
    .line 118
    invoke-direct {v1, v4, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    sput-object v1, Latk;->y:Laqw;

    .line 122
    .line 123
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 124
    .line 125
    new-instance v1, Laqw;

    .line 126
    .line 127
    const-string v4, "camerax.core.useCase.highResolutionDisabled"

    .line 128
    .line 129
    invoke-direct {v1, v4, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    sput-object v1, Latk;->z:Laqw;

    .line 133
    .line 134
    new-instance v0, Laqw;

    .line 135
    .line 136
    const-string v1, "camerax.core.useCase.captureType"

    .line 137
    .line 138
    const-class v4, Latm;

    .line 139
    .line 140
    invoke-direct {v0, v1, v4, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Latk;->A:Laqw;

    .line 144
    .line 145
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 146
    .line 147
    new-instance v1, Laqw;

    .line 148
    .line 149
    const-string v4, "camerax.core.useCase.previewStabilizationMode"

    .line 150
    .line 151
    invoke-direct {v1, v4, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    sput-object v1, Latk;->B:Laqw;

    .line 155
    .line 156
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 157
    .line 158
    new-instance v1, Laqw;

    .line 159
    .line 160
    const-string v4, "camerax.core.useCase.videoStabilizationMode"

    .line 161
    .line 162
    invoke-direct {v1, v4, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    sput-object v1, Latk;->C:Laqw;

    .line 166
    .line 167
    new-instance v0, Laqw;

    .line 168
    .line 169
    const-string v1, "camerax.core.useCase.isVideoQualitySelectorDefault"

    .line 170
    .line 171
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    new-instance v0, Laqw;

    .line 175
    .line 176
    const-string v1, "camerax.core.useCase.takePictureManagerProvider"

    .line 177
    .line 178
    const-class v2, Laoz;

    .line 179
    .line 180
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    sput-object v0, Latk;->D:Laqw;

    .line 184
    .line 185
    new-instance v0, Laqw;

    .line 186
    .line 187
    const-string v1, "camerax.core.useCase.streamUseCase"

    .line 188
    .line 189
    const-class v2, Lata;

    .line 190
    .line 191
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    sput-object v0, Latk;->E:Laqw;

    .line 195
    .line 196
    return-void
.end method


# virtual methods
.method public abstract A()Lasq;
.end method

.method public abstract B()I
.end method

.method public abstract C()I
.end method

.method public abstract D()Z
.end method

.method public abstract E()Z
.end method

.method public abstract a(Landroid/util/Size;)I
.end method

.method public abstract c()I
.end method

.method public abstract e()I
.end method

.method public abstract f(Landroid/util/Range;)Landroid/util/Range;
.end method

.method public abstract h()Laoz;
.end method

.method public abstract k()Lata;
.end method

.method public abstract l()Latm;
.end method

.method public abstract w()Z
.end method

.method public abstract x()Z
.end method

.method public abstract y()Lasu;
.end method

.method public abstract z()Lbmy;
.end method
