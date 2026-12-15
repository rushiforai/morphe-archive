.class final Lhis;
.super Lnqf;
.source "PG"


# instance fields
.field final synthetic a:Lhit;


# direct methods
.method public constructor <init>(Lhit;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhis;->a:Lhit;

    .line 5
    .line 6
    const-string p1, "FlagUpdate-HandwritingSuperpacksTask"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lnqf;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhis;->a:Lhit;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhit;->c()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lhit;->a()I

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Lhit;->d()V

    .line 10
    .line 11
    .line 12
    return-void
.end method
