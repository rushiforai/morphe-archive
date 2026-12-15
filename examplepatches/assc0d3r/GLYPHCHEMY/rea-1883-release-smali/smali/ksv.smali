.class public final Lksv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktc;


# static fields
.field private static final e:Lwsg;


# instance fields
.field public final a:Lksp;

.field public final b:Lqzm;

.field public final c:Lqhw;

.field public final d:Lomf;

.field private final f:Lktq;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lnie;->g:Lnie;

    .line 2
    .line 3
    const-wide/16 v1, 0x2

    .line 4
    .line 5
    invoke-virtual {v0, v1, v2}, Lnie;->a(J)J

    .line 6
    .line 7
    .line 8
    const/16 v0, 0x2c

    .line 9
    .line 10
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lksv;->e:Lwsg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 4

    .line 1
    const-string v0, "speech-packs"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lksp;->b(Landroid/content/Context;Ljava/lang/String;)Lksp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-static {p1, v1}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    new-instance v1, Lktq;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    new-instance v2, Lfhl;

    .line 24
    .line 25
    const/16 v3, 0x9

    .line 26
    .line 27
    invoke-direct {v2, p0, v3}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lksv;->d:Lomf;

    .line 31
    .line 32
    iput-object p2, p0, Lksv;->c:Lqhw;

    .line 33
    .line 34
    iput-object v0, p0, Lksv;->a:Lksp;

    .line 35
    .line 36
    iput-object p1, p0, Lksv;->b:Lqzm;

    .line 37
    .line 38
    iput-object v1, p0, Lksv;->f:Lktq;

    .line 39
    .line 40
    sget-object p0, Lsms;->l:Lomh;

    .line 41
    .line 42
    invoke-static {p0}, Lksv;->f(Lomh;)V

    .line 43
    .line 44
    .line 45
    invoke-interface {p0, v2}, Lomh;->i(Lomf;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public static final f(Lomh;)V
    .locals 1

    .line 1
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lksv;->e:Lwsg;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    sget-object p0, Lxej;->a:Lxej;

    .line 24
    .line 25
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lktt;)Lkth;
    .locals 2

    .line 1
    invoke-virtual {p0, p1, p2}, Lksv;->c(Landroid/content/Context;Lktt;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p2, p2, Lktt;->b:Lskw;

    .line 8
    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lksv;->a:Lksp;

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Lksp;->c(Lskw;)Ljava/io/File;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    if-eqz p2, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lksv;->c:Lqhw;

    .line 20
    .line 21
    new-instance v0, Lktb;

    .line 22
    .line 23
    sget-object v1, Lktg;->f:Lktg;

    .line 24
    .line 25
    invoke-direct {v0, p1, p0, p2, v1}, Lktb;-><init>(Landroid/content/Context;Lqhw;Ljava/io/File;Lktg;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 v0, 0x0

    .line 30
    :goto_0
    return-object v0
.end method

.method public final synthetic b(Landroid/content/Context;Lktt;Lsmi;)Lkth;
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2}, Lktd;->a(Landroid/content/Context;Lktt;)Lkth;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lktt;)Z
    .locals 1

    .line 1
    invoke-static {}, Lkvl;->n()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lkvl;->m(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    iget-object p1, p2, Lktt;->c:Ljava/util/Collection;

    .line 14
    .line 15
    invoke-static {p1}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object p1, p2, Lktt;->b:Lskw;

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-object p0, p0, Lksv;->a:Lksp;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lksp;->i(Lskw;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lksv;->a:Lksp;

    .line 2
    .line 3
    invoke-virtual {p0}, Lksp;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e(Lskw;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
