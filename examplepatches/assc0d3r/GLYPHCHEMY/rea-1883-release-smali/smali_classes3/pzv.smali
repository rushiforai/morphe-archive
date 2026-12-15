.class public final Lpzv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpzv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpzv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lpzv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lwif;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwif;->a()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance v1, Lwin;

    .line 16
    .line 17
    invoke-direct {v1, p0}, Lwin;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    return-object v1

    .line 21
    :pswitch_0
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lwif;

    .line 24
    .line 25
    invoke-virtual {p0}, Lwif;->a()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    new-instance v1, Lwil;

    .line 30
    .line 31
    invoke-direct {v1, p0}, Lwil;-><init>(Landroid/content/Context;)V

    .line 32
    .line 33
    .line 34
    return-object v1

    .line 35
    :pswitch_1
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    move-object v1, p0

    .line 42
    check-cast v1, Lwhu;

    .line 43
    .line 44
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_2
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Lcdy;

    .line 51
    .line 52
    iget-object p0, p0, Lcdy;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Landroid/content/Context;

    .line 55
    .line 56
    invoke-static {p0}, Lwic;->f(Landroid/content/Context;)Lwic;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :pswitch_3
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lwif;

    .line 67
    .line 68
    invoke-virtual {p0}, Lwif;->a()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    const/16 v3, 0x80

    .line 81
    .line 82
    invoke-virtual {v0, v2, v3}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    iget-object v0, v0, Landroid/content/pm/ApplicationInfo;->metaData:Landroid/os/Bundle;
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 87
    .line 88
    if-eqz v0, :cond_0

    .line 89
    .line 90
    const-string v2, "local_testing_dir"

    .line 91
    .line 92
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    if-eqz v0, :cond_0

    .line 97
    .line 98
    new-instance v2, Ljava/io/File;

    .line 99
    .line 100
    invoke-virtual {p0, v1}, Landroid/content/Context;->getExternalFilesDir(Ljava/lang/String;)Ljava/io/File;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    invoke-direct {v2, p0, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    move-object v1, v2

    .line 108
    goto :goto_0

    .line 109
    :pswitch_4
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 110
    .line 111
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    check-cast p0, Ljava/io/File;

    .line 116
    .line 117
    if-eqz p0, :cond_0

    .line 118
    .line 119
    invoke-static {p0}, Lwjd;->a(Ljava/io/File;)Lwja;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    goto :goto_0

    .line 124
    :pswitch_5
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lwif;

    .line 127
    .line 128
    invoke-virtual {p0}, Lwif;->a()Landroid/content/Context;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    new-instance v1, Lwia;

    .line 133
    .line 134
    invoke-direct {v1, p0}, Lwia;-><init>(Landroid/content/Context;)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_6
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Luch;

    .line 141
    .line 142
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance v1, Ljrs;

    .line 147
    .line 148
    invoke-direct {v1, p0}, Ljrs;-><init>(Landroid/content/Context;)V

    .line 149
    .line 150
    .line 151
    goto :goto_0

    .line 152
    :pswitch_7
    iget-object p0, p0, Lpzv;->a:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Luch;

    .line 155
    .line 156
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-static {}, Lppx;->a()Lqhw;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    new-instance v1, Lqai;

    .line 165
    .line 166
    invoke-static {p0}, Lpjh;->bb(Landroid/content/Context;)Landroid/content/SharedPreferences;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    invoke-direct {v1, p0, v2, v0}, Lqai;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Lqhw;)V

    .line 171
    .line 172
    .line 173
    :catch_0
    :cond_0
    :goto_0
    return-object v1

    .line 174
    nop

    .line 175
    :pswitch_data_0
    .packed-switch 0x0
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
