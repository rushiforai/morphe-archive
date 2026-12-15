.class public final Lgfb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lulk;


# static fields
.field public static final a:Lxin;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lskp;

.field private final d:Lqhw;

.field private final e:Lysr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "SuperDelight"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgfb;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lskp;Lyce;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lgfb;->b:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lgfb;->c:Lskp;

    .line 11
    .line 12
    iput-object p4, p0, Lgfb;->d:Lqhw;

    .line 13
    .line 14
    new-instance p1, Lysr;

    .line 15
    .line 16
    const/4 p2, 0x0

    .line 17
    invoke-direct {p1, p3, p2}, Lysr;-><init>(Lyce;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lgfb;->e:Lysr;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(Lulo;)Lulh;
    .locals 3

    .line 1
    invoke-static {p1}, Lgei;->b(Lulo;)Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p1}, Lulo;->n()Lukc;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v0, "status"

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lukc;->f(Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    const/4 v0, 0x2

    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    const/4 v0, 0x3

    .line 21
    if-ne p0, v0, :cond_2

    .line 22
    .line 23
    :cond_0
    invoke-virtual {p1}, Lulo;->c()J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    invoke-virtual {p1}, Lulo;->k()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    sget p1, Luju;->a:I

    .line 32
    .line 33
    if-eqz p0, :cond_1

    .line 34
    .line 35
    invoke-static {p0}, Luju;->e(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    new-instance p1, Lulh;

    .line 39
    .line 40
    const-string v2, "compressedSize"

    .line 41
    .line 42
    invoke-static {v2, v0, v1}, Lulc;->n(Ljava/lang/String;J)V

    .line 43
    .line 44
    .line 45
    invoke-direct {p1, v0, v1, p0}, Lulh;-><init>(JLjava/lang/String;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    const/4 p1, 0x0

    .line 50
    :goto_0
    return-object p1
.end method

.method public final b(Lukd;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lgfb;->e:Lysr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lysr;->r(Ljava/lang/Object;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Lulo;Luli;Ljava/io/File;)Lycb;
    .locals 6

    .line 1
    iget-object v5, p0, Lgfb;->d:Lqhw;

    .line 2
    .line 3
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    new-instance v0, Lgfa;

    .line 8
    .line 9
    iget-object v1, p0, Lgfb;->b:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v2, p0, Lgfb;->c:Lskp;

    .line 12
    .line 13
    move-object v3, p1

    .line 14
    move-object v4, p3

    .line 15
    invoke-direct/range {v0 .. v5}, Lgfa;-><init>(Landroid/content/Context;Lskp;Lulo;Ljava/io/File;Lqhw;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lgfb;->e:Lysr;

    .line 19
    .line 20
    invoke-virtual {p0, p2, v0}, Lysr;->s(Ljava/lang/Object;Lukz;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SuperDelightResourceLmFetcher"

    .line 2
    .line 3
    return-object p0
.end method
