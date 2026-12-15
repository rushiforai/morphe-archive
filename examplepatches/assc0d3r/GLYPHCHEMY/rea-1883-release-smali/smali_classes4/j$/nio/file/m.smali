.class public final synthetic Lj$/nio/file/m;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/nio/file/OpenOption;


# instance fields
.field public final synthetic a:Lj$/nio/file/OpenOption;


# direct methods
.method public synthetic constructor <init>(Lj$/nio/file/OpenOption;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/nio/file/m;->a:Lj$/nio/file/OpenOption;

    .line 5
    .line 6
    return-void
.end method

.method public static synthetic a(Lj$/nio/file/OpenOption;)Ljava/nio/file/OpenOption;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    move-object v0, p0

    .line 5
    check-cast v0, Ljava/nio/file/OpenOption;

    .line 6
    .line 7
    goto :goto_1

    .line 8
    :cond_0
    instance-of v0, p0, Lj$/nio/file/l;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    check-cast p0, Lj$/nio/file/l;

    .line 13
    .line 14
    iget-object p0, p0, Lj$/nio/file/l;->a:Ljava/nio/file/OpenOption;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    instance-of v0, p0, Lj$/nio/file/LinkOption;

    .line 18
    .line 19
    if-eqz v0, :cond_2

    .line 20
    .line 21
    check-cast p0, Lj$/nio/file/LinkOption;

    .line 22
    .line 23
    invoke-static {p0}, Lj$/nio/file/a;->c(Lj$/nio/file/LinkOption;)Ljava/nio/file/LinkOption;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_2
    instance-of v0, p0, Lj$/nio/file/StandardOpenOption;

    .line 29
    .line 30
    if-eqz v0, :cond_3

    .line 31
    .line 32
    check-cast p0, Lj$/nio/file/StandardOpenOption;

    .line 33
    .line 34
    invoke-static {p0}, Lj$/nio/file/a;->e(Lj$/nio/file/StandardOpenOption;)Ljava/nio/file/StandardOpenOption;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    check-cast p0, Ljava/nio/file/OpenOption;

    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_3
    new-instance v0, Lj$/nio/file/m;

    .line 42
    .line 43
    invoke-direct {v0, p0}, Lj$/nio/file/m;-><init>(Lj$/nio/file/OpenOption;)V

    .line 44
    .line 45
    .line 46
    move-object p0, v0

    .line 47
    check-cast p0, Ljava/nio/file/OpenOption;

    .line 48
    .line 49
    :goto_1
    return-object p0
.end method


# virtual methods
.method public final synthetic equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/m;->a:Lj$/nio/file/OpenOption;

    .line 2
    .line 3
    instance-of v0, p1, Lj$/nio/file/m;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Lj$/nio/file/m;

    .line 8
    .line 9
    iget-object p1, p1, Lj$/nio/file/m;->a:Lj$/nio/file/OpenOption;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final synthetic hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/m;->a:Lj$/nio/file/OpenOption;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
