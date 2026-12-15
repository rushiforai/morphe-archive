.class final Lacld;
.super Lacah;
.source "PG"


# instance fields
.field final b:Lacle;


# direct methods
.method public constructor <init>(Lacle;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lacah;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacld;->b:Lacle;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Laaqn;
    .locals 2

    .line 1
    new-instance v0, Laaqn;

    .line 2
    .line 3
    sget-object v1, Lacdg;->b:Lacdg;

    .line 4
    .line 5
    iget-object p0, p0, Lacld;->b:Lacle;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0}, Laaqn;-><init>(Lacdg;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
