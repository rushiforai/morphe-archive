.class public final Lsat;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrde;


# static fields
.field public static final a:Lsat;

.field private static final b:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lsat;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsat;->a:Lsat;

    .line 7
    .line 8
    new-instance v0, Lwza;

    .line 9
    .line 10
    const/4 v1, 0x4

    .line 11
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const-string v1, "primary_ime_locale"

    .line 15
    .line 16
    sget-object v2, Laayc;->g:Laayc;

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const-string v1, "active_ime_locales"

    .line 22
    .line 23
    sget-object v2, Laayc;->g:Laayc;

    .line 24
    .line 25
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lsat;->b:Lwze;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final a([B)Lrdd;
    .locals 2

    .line 1
    new-instance p0, Lsaa;

    .line 2
    .line 3
    invoke-static {}, Laawt;->a()Laawt;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lzoj;->a:Lzoj;

    .line 8
    .line 9
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Lzoj;

    .line 14
    .line 15
    const/16 v0, 0x11

    .line 16
    .line 17
    invoke-direct {p0, p1, v0}, Lsaa;-><init>(Laaxe;I)V

    .line 18
    .line 19
    .line 20
    return-object p0
.end method

.method public final b(Laayi;)Lrdd;
    .locals 1

    .line 1
    instance-of p0, p1, Lzoj;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lsaa;

    .line 6
    .line 7
    check-cast p1, Lzoj;

    .line 8
    .line 9
    const/16 v0, 0x11

    .line 10
    .line 11
    invoke-direct {p0, p1, v0}, Lsaa;-><init>(Laaxe;I)V

    .line 12
    .line 13
    .line 14
    return-object p0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string p1, "Message is not instance of com.google.inputmethod.keyboard.nebulae.WritingToolsSession"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public final c(Ljava/lang/String;)Laayc;
    .locals 0

    .line 1
    sget-object p0, Lsat;->b:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Laayc;

    .line 8
    .line 9
    return-object p0
.end method

.method public final d()Ljava/util/Collection;
    .locals 0

    .line 1
    sget-object p0, Lsat;->b:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwze;->f()Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
