.class final Lggr;
.super Lwla;
.source "PG"


# instance fields
.field private final a:Lgfr;


# direct methods
.method public constructor <init>(Lgfr;Lwmj;)V
    .locals 2

    .line 1
    iget v0, p1, Lgfr;->a:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lwkn;->a:Lwkn;

    .line 8
    .line 9
    invoke-direct {p0, v0, p2, v1}, Lwla;-><init>(Ljava/lang/Integer;Lwmj;Lwkn;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lggr;->a:Lgfr;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lwjn;
    .locals 1

    .line 1
    sget-object v0, Lggs;->a:Lomh;

    .line 2
    .line 3
    invoke-super {p0}, Lwla;->a()Lwjn;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lggr;->a:Lgfr;

    .line 8
    .line 9
    invoke-static {v0, p0}, Lgqi;->U(Lwjn;Lgfr;)Lwjn;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method
