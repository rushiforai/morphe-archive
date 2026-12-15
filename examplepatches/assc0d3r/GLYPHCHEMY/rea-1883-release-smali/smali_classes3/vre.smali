.class public final Lvre;
.super Landroid/text/style/ClickableSpan;
.source "PG"


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Landroid/app/Activity;

.field final synthetic c:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;Landroid/app/Activity;Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lvre;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput-object p2, p0, Lvre;->b:Landroid/app/Activity;

    .line 4
    .line 5
    iput-object p3, p0, Lvre;->c:Ljava/lang/String;

    .line 6
    .line 7
    invoke-direct {p0}, Landroid/text/style/ClickableSpan;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    new-instance p1, Ladnf;

    .line 2
    .line 3
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lvre;->a:Ljava/lang/String;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lvre;->b:Landroid/app/Activity;

    .line 11
    .line 12
    invoke-static {v1, v0}, Lswj;->t(Landroid/content/Context;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    :try_start_0
    iget-object v0, p0, Lvre;->b:Landroid/app/Activity;

    .line 17
    .line 18
    invoke-static {v0}, Lvrk;->j(Landroid/content/Context;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    const/4 v2, 0x1

    .line 23
    const/4 v3, 0x0

    .line 24
    if-eq v2, v1, :cond_1

    .line 25
    .line 26
    move v1, v3

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/high16 v1, 0x10000000

    .line 29
    .line 30
    :goto_0
    iget-object v2, p0, Lvre;->c:Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    if-eqz v2, :cond_3

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-nez v4, :cond_3

    .line 42
    .line 43
    new-instance v4, Landroid/content/Intent;

    .line 44
    .line 45
    const-string v5, "com.google.android.gms.accountsettings.action.VIEW_SETTINGS"

    .line 46
    .line 47
    invoke-direct {v4, v5}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    const-string v5, "com.google.android.gms"

    .line 51
    .line 52
    invoke-virtual {v4, v5}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    invoke-virtual {v4, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    const-string v5, "extra.accountName"

    .line 61
    .line 62
    invoke-virtual {v4, v5, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    const-string v4, "extra.screenId"

    .line 67
    .line 68
    const/16 v5, 0x1f4

    .line 69
    .line 70
    invoke-virtual {v2, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    invoke-virtual {v2, v4}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    if-nez v4, :cond_2

    .line 83
    .line 84
    invoke-static {v0, v1}, Lvge;->d(Landroid/content/Context;I)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    invoke-virtual {v0, v2, v3}, Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V

    .line 89
    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_3
    invoke-static {v0, v1}, Lvge;->d(Landroid/content/Context;I)V
    :try_end_0
    .catch Lvgd; {:try_start_0 .. :try_end_0} :catch_0

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :catch_0
    move-exception v0

    .line 97
    iget-object v0, v0, Lvgd;->a:Ljava/lang/String;

    .line 98
    .line 99
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    const-string v1, "ResourceUtils"

    .line 104
    .line 105
    const-string v2, "No app found to open URL: "

    .line 106
    .line 107
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 112
    .line 113
    .line 114
    :goto_1
    iget-object v4, p0, Lvre;->b:Landroid/app/Activity;

    .line 115
    .line 116
    iget-object v5, p0, Lvre;->c:Ljava/lang/String;

    .line 117
    .line 118
    sget-object p0, Lvri;->c:Lswj;

    .line 119
    .line 120
    sget-object p0, Lvri;->b:Landroid/content/Context;

    .line 121
    .line 122
    invoke-static {p0}, Labxh;->a(Landroid/content/Context;)Z

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    invoke-static {p0}, Lvri;->c(Z)Z

    .line 127
    .line 128
    .line 129
    move-result p0

    .line 130
    if-eqz p0, :cond_4

    .line 131
    .line 132
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    sget-object p0, Labdx;->a:Labdx;

    .line 137
    .line 138
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    invoke-virtual {p0}, Laawz;->O()V

    .line 143
    .line 144
    .line 145
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 146
    .line 147
    check-cast v1, Labdx;

    .line 148
    .line 149
    const/4 v2, 0x2

    .line 150
    invoke-static {v2}, La;->ar(I)I

    .line 151
    .line 152
    .line 153
    move-result v2

    .line 154
    iput v2, v1, Labdx;->b:I

    .line 155
    .line 156
    invoke-virtual {p0}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast v1, Labdx;

    .line 162
    .line 163
    const/4 v2, 0x4

    .line 164
    invoke-static {v2}, La;->ao(I)I

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    iput v2, v1, Labdx;->c:I

    .line 169
    .line 170
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    move-object v1, p0

    .line 175
    check-cast v1, Labdx;

    .line 176
    .line 177
    invoke-virtual {p1}, Ladnf;->b()Laazg;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    invoke-virtual {p1}, Ladnf;->a()Laawq;

    .line 182
    .line 183
    .line 184
    move-result-object v3

    .line 185
    invoke-virtual/range {v0 .. v5}, Lvrj;->d(Labdx;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    :cond_4
    return-void
.end method
