.class public final Lfin;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Lgna;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "\\Q[EMOJI:\\E([^\\[\\]]*)\\]"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    const/16 v0, 0x7c

    .line 7
    .line 8
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 13
    .line 14
    .line 15
    const-string v0, "_-"

    .line 16
    .line 17
    invoke-static {v0}, Lwqk;->k(Ljava/lang/CharSequence;)Lwqk;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sget-object v1, Lwqj;->b:Lwqk;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lwqk;->i(Lwqk;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Lgna;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfin;->a:Lgna;

    .line 5
    .line 6
    return-void
.end method
