.class final Lwpv;
.super Lwqe;
.source "PG"


# static fields
.field static final a:Lwqk;

.field public static final synthetic b:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lwpv;

    .line 2
    .line 3
    invoke-direct {v0}, Lwpv;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lwpv;->a:Lwqk;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    const-string v0, "CharMatcher.any()"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lwqe;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c(C)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final d(Ljava/lang/CharSequence;)I
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, -0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final e(Ljava/lang/CharSequence;I)I
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p2, p0}, Lwcs;->bD(II)V

    .line 6
    .line 7
    .line 8
    if-ne p2, p0, :cond_0

    .line 9
    .line 10
    const/4 p2, -0x1

    .line 11
    :cond_0
    return p2
.end method

.method public final f(Ljava/lang/CharSequence;C)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    new-array p0, p0, [C

    .line 6
    .line 7
    const/16 p1, 0x20

    .line 8
    .line 9
    invoke-static {p0, p1}, Ljava/util/Arrays;->fill([CC)V

    .line 10
    .line 11
    .line 12
    new-instance p1, Ljava/lang/String;

    .line 13
    .line 14
    invoke-direct {p1, p0}, Ljava/lang/String;-><init>([C)V

    .line 15
    .line 16
    .line 17
    return-object p1
.end method

.method public final g(Ljava/lang/CharSequence;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method

.method public final h(Ljava/lang/CharSequence;)Z
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final i(Lwqk;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
