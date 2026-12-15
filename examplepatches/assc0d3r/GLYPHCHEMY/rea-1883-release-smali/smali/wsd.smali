.class final Lwsd;
.super Lwps;
.source "PG"


# instance fields
.field final synthetic g:Lzww;


# direct methods
.method public constructor <init>(Lwsg;Ljava/lang/CharSequence;Lzww;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lwsd;->g:Lzww;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lwps;-><init>(Lwsg;Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Lwsd;->g:Lzww;

    .line 2
    .line 3
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ljava/util/regex/Matcher;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->end()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final b(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Lwsd;->g:Lzww;

    .line 2
    .line 3
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ljava/util/regex/Matcher;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/util/regex/Matcher;->find(I)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->start()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, -0x1

    .line 19
    :goto_0
    return p0
.end method
