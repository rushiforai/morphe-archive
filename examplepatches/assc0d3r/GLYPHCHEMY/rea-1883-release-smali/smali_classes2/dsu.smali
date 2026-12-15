.class public final Ldsu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:I = 0x1


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static final a(Landroid/content/Context;)Z
    .locals 9

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget v0, Ldsu;->a:I

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x2

    .line 10
    const/4 v3, 0x1

    .line 11
    if-ne v0, v3, :cond_7

    .line 12
    .line 13
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    const/16 v5, 0x24

    .line 17
    .line 18
    if-lt v0, v5, :cond_6

    .line 19
    .line 20
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const-string v6, "android.os.SystemProperties"

    .line 25
    .line 26
    invoke-virtual {v0, v6}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-array v6, v2, [Ljava/lang/Class;

    .line 31
    .line 32
    const-class v7, Ljava/lang/String;

    .line 33
    .line 34
    aput-object v7, v6, v1

    .line 35
    .line 36
    sget-object v7, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 37
    .line 38
    aput-object v7, v6, v3

    .line 39
    .line 40
    const-string v7, "getBoolean"

    .line 41
    .line 42
    invoke-static {v6, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    check-cast v6, [Ljava/lang/Class;

    .line 47
    .line 48
    invoke-virtual {v0, v7, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 49
    .line 50
    .line 51
    move-result-object v6

    .line 52
    const-string v7, "getMethod(...)"

    .line 53
    .line 54
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    new-array v7, v2, [Ljava/lang/Object;

    .line 58
    .line 59
    const-string v8, "is_expressive_design_enabled"

    .line 60
    .line 61
    aput-object v8, v7, v1

    .line 62
    .line 63
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 64
    .line 65
    aput-object v8, v7, v3

    .line 66
    .line 67
    invoke-static {v7, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    invoke-virtual {v6, v0, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v6, "null cannot be cast to non-null type kotlin.Boolean"

    .line 76
    .line 77
    invoke-static {v0, v6}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    check-cast v0, Ljava/lang/Boolean;

    .line 81
    .line 82
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 83
    .line 84
    .line 85
    move-result v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 86
    if-nez v0, :cond_5

    .line 87
    .line 88
    :catch_0
    :goto_0
    const/4 v0, 0x0

    .line 89
    if-eqz p0, :cond_1

    .line 90
    .line 91
    instance-of v6, p0, Landroid/app/Activity;

    .line 92
    .line 93
    if-eqz v6, :cond_0

    .line 94
    .line 95
    move-object v0, p0

    .line 96
    check-cast v0, Landroid/app/Activity;

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_0
    instance-of v6, p0, Landroid/content/ContextWrapper;

    .line 100
    .line 101
    if-eqz v6, :cond_1

    .line 102
    .line 103
    check-cast p0, Landroid/content/ContextWrapper;

    .line 104
    .line 105
    invoke-virtual {p0}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    const-string v0, "getBaseContext(...)"

    .line 110
    .line 111
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_1
    :goto_1
    instance-of p0, v0, Ldsi;

    .line 116
    .line 117
    if-eqz p0, :cond_2

    .line 118
    .line 119
    check-cast v0, Ldsi;

    .line 120
    .line 121
    invoke-interface {v0}, Ldsi;->a()Z

    .line 122
    .line 123
    .line 124
    move-result p0

    .line 125
    goto :goto_2

    .line 126
    :cond_2
    sget-boolean p0, Ldtg;->a:Z

    .line 127
    .line 128
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 129
    .line 130
    if-lt p0, v5, :cond_3

    .line 131
    .line 132
    invoke-static {}, La;->ae()I

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    const v0, 0x387522

    .line 137
    .line 138
    .line 139
    if-lt p0, v0, :cond_3

    .line 140
    .line 141
    move p0, v3

    .line 142
    goto :goto_2

    .line 143
    :cond_3
    sget-boolean p0, Ldtg;->a:Z

    .line 144
    .line 145
    if-nez p0, :cond_4

    .line 146
    .line 147
    invoke-static {}, Ldtg;->a()V

    .line 148
    .line 149
    .line 150
    :cond_4
    sget-boolean p0, Ldtg;->b:Z

    .line 151
    .line 152
    :goto_2
    if-eqz p0, :cond_6

    .line 153
    .line 154
    :cond_5
    move v0, v2

    .line 155
    goto :goto_3

    .line 156
    :cond_6
    move v0, v4

    .line 157
    :goto_3
    sput v0, Ldsu;->a:I

    .line 158
    .line 159
    :cond_7
    if-eq v0, v3, :cond_9

    .line 160
    .line 161
    if-ne v0, v2, :cond_8

    .line 162
    .line 163
    move v1, v3

    .line 164
    :cond_8
    return v1

    .line 165
    :cond_9
    new-instance p0, Ljava/lang/Exception;

    .line 166
    .line 167
    const-string v0, "need to call com.android.settingslib.widget.SettingsThemeHelper.init(Context) first."

    .line 168
    .line 169
    invoke-direct {p0, v0}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    throw p0

    .line 173
    :catch_1
    move-exception p0

    .line 174
    throw p0
.end method
