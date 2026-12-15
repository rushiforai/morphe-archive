.class public final Ljgk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomj;


# static fields
.field static final a:Lomh;

.field static b:Z

.field public static final synthetic i:I

.field private static final j:Lxhg;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Ljava/util/Set;

.field public final e:Lwyx;

.field public f:Ljava/lang/Runnable;

.field public g:Lpoa;

.field public h:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiExtensionHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljgk;->j:Lxhg;

    .line 8
    .line 9
    const-string v0, "emoji_keyboard_prewarm_enabled"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Ljgk;->a:Lomh;

    .line 17
    .line 18
    sput-boolean v1, Ljgk;->b:Z

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lwyx;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazq;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljgk;->d:Ljava/util/Set;

    .line 11
    .line 12
    iput-object p1, p0, Ljgk;->c:Landroid/content/Context;

    .line 13
    .line 14
    sget-object p1, Ljeu;->a:Lwyx;

    .line 15
    .line 16
    iput-object p1, p0, Ljgk;->e:Lwyx;

    .line 17
    .line 18
    invoke-interface {v0, p2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ljgk;->g:Lpoa;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 6

    .line 1
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lomh;

    .line 16
    .line 17
    sget-object v1, Ljgk;->j:Lxhg;

    .line 18
    .line 19
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lxhd;

    .line 24
    .line 25
    const/16 v2, 0x89

    .line 26
    .line 27
    const-string v3, "EmojiExtensionHelper.java"

    .line 28
    .line 29
    const-string v4, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiExtensionHelper"

    .line 30
    .line 31
    const-string v5, "flagsUpdated"

    .line 32
    .line 33
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lxhd;

    .line 38
    .line 39
    const-string v2, "Received flag change: %s."

    .line 40
    .line 41
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    iget-object p0, p0, Ljgk;->f:Ljava/lang/Runnable;

    .line 46
    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 50
    .line 51
    .line 52
    :cond_1
    return-void
.end method
