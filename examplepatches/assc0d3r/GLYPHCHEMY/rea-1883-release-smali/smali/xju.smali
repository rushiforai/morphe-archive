.class final Lxju;
.super Lxku;
.source "PG"


# instance fields
.field final synthetic a:Ljava/util/Set;

.field private final b:Lxjg;


# direct methods
.method public constructor <init>(Ljava/util/Set;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lxju;->a:Ljava/util/Set;

    .line 2
    .line 3
    invoke-direct {p0}, Lxku;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lxjj;->a:Lxjf;

    .line 7
    .line 8
    new-instance v1, Lxjc;

    .line 9
    .line 10
    invoke-direct {v1, v0}, Lxjc;-><init>(Lxjf;)V

    .line 11
    .line 12
    .line 13
    sget-object v0, Lxjj;->b:Lxje;

    .line 14
    .line 15
    iput-object v0, v1, Lxjc;->d:Lxje;

    .line 16
    .line 17
    invoke-virtual {v1, p1}, Lxjc;->a(Ljava/lang/Iterable;)V

    .line 18
    .line 19
    .line 20
    new-instance p1, Lxjd;

    .line 21
    .line 22
    invoke-direct {p1, v1}, Lxjd;-><init>(Lxjc;)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lxju;->b:Lxjg;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Lxiu;Lxjq;)Ljava/lang/String;
    .locals 1

    .line 1
    iget-object v0, p0, Lxju;->a:Ljava/util/Set;

    .line 2
    .line 3
    invoke-static {p1, p2, v0}, Lxjv;->a(Lxiu;Lxjq;Ljava/util/Set;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p1}, Lxiu;->n()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :try_start_0
    invoke-static {p0}, Lxix;->c(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    goto :goto_0

    .line 18
    :catch_0
    move-exception p1

    .line 19
    invoke-static {p0, p1}, Lxix;->a(Ljava/lang/Object;Ljava/lang/RuntimeException;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-static {p1, v0}, Lxli;->e(Lxiu;Ljava/lang/StringBuilder;)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lxju;->b:Lxjg;

    .line 33
    .line 34
    invoke-static {p2, p0, v0}, Lxjv;->b(Lxjq;Lxjg;Ljava/lang/StringBuilder;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    :goto_0
    return-object p0
.end method
