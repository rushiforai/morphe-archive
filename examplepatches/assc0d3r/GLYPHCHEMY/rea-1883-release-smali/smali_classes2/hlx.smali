.class public final Lhlx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lwyx;

.field public static final b:Lskp;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "user_dict_3_3"

    .line 2
    .line 3
    const-string v1, "zh_tw_user_dict_3_3"

    .line 4
    .line 5
    const-string v2, "zh_hk_user_dict_3_3"

    .line 6
    .line 7
    const-string v3, "user_dict_3_3_english"

    .line 8
    .line 9
    const-string v4, "user_dict_4_0"

    .line 10
    .line 11
    invoke-static {v2, v3, v4, v0, v1}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhlx;->a:Lwyx;

    .line 16
    .line 17
    sget-object v0, Lskp;->b:Lskp;

    .line 18
    .line 19
    sput-object v0, Lhlx;->b:Lskp;

    .line 20
    .line 21
    return-void
.end method

.method public static a(Landroid/content/Context;)Ljava/io/File;
    .locals 2

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v1, "tmp_hmm_user_history"

    .line 8
    .line 9
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public static b(Landroid/content/Context;Lhkn;)V
    .locals 3

    .line 1
    invoke-static {p0, p1}, Lhlx;->c(Landroid/content/Context;Lhkn;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    invoke-virtual {p1, v0}, Lhkn;->I(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    new-instance v0, Ljava/io/File;

    .line 13
    .line 14
    invoke-static {p0}, Lhlx;->a(Landroid/content/Context;)Ljava/io/File;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-direct {v0, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    sget-object v1, Lhlx;->b:Lskp;

    .line 22
    .line 23
    new-instance v2, Ljava/io/File;

    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-direct {v2, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1, v0, v2}, Lskp;->i(Ljava/io/File;Ljava/io/File;)Z

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public static c(Landroid/content/Context;Lhkn;)Z
    .locals 2

    .line 1
    invoke-static {p1}, Lhlx;->d(Lhkn;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    invoke-virtual {p1, v0}, Lhkn;->I(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    new-instance v0, Ljava/io/File;

    .line 20
    .line 21
    invoke-static {p0}, Lhlx;->a(Landroid/content/Context;)Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-eqz p0, :cond_0

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/io/File;->isFile()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    :cond_0
    return v1
.end method

.method public static d(Lhkn;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhkn;->N()Lhmg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhmg;->a:Lhkr;

    .line 8
    .line 9
    iget p0, p0, Lhkr;->b:I

    .line 10
    .line 11
    const v0, 0x789487c0

    .line 12
    .line 13
    .line 14
    if-le p0, v0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method
