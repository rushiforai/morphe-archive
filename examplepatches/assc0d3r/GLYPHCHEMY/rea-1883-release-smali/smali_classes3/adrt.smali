.class public final Ladrt;
.super Ladtf;
.source "PG"


# instance fields
.field public final a:Ladtx;

.field private final b:Ljava/lang/String;

.field private final d:Ljava/lang/String;

.field private final e:Ladzi;


# direct methods
.method public constructor <init>(Ladtx;Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ladtf;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladrt;->a:Ladtx;

    .line 5
    .line 6
    iput-object p2, p0, Ladrt;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Ladrt;->d:Ljava/lang/String;

    .line 9
    .line 10
    const/4 p2, 0x1

    .line 11
    invoke-virtual {p1, p2}, Ladtx;->a(I)Laeao;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    new-instance p2, Ladrs;

    .line 16
    .line 17
    invoke-direct {p2, p1, p0}, Ladrs;-><init>(Laeao;Ladrt;)V

    .line 18
    .line 19
    .line 20
    invoke-static {p2}, Laegz;->o(Laeao;)Ladzi;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Ladrt;->e:Ladzi;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 3

    .line 1
    iget-object p0, p0, Ladrt;->d:Ljava/lang/String;

    .line 2
    .line 3
    const-wide/16 v0, -0x1

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget v2, Ladto;->a:I

    .line 8
    .line 9
    :try_start_0
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 10
    .line 11
    .line 12
    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    :catch_0
    :cond_0
    return-wide v0
.end method

.method public final c()Ladzi;
    .locals 0

    .line 1
    iget-object p0, p0, Ladrt;->e:Ladzi;

    .line 2
    .line 3
    return-object p0
.end method

.method public final jU()Ladsu;
    .locals 1

    .line 1
    iget-object p0, p0, Ladrt;->b:Ljava/lang/String;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object v0, Ladsu;->a:Laday;

    .line 6
    .line 7
    invoke-static {p0}, Laeib;->f(Ljava/lang/String;)Ladsu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method
