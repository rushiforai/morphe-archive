.class final Lzqe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llua;


# instance fields
.field final synthetic a:Lyco;


# direct methods
.method public constructor <init>(Lzqf;Lyco;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lzqe;->a:Lyco;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(ILjava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Lzqg;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Lzqg;-><init>(ILjava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lzqe;->a:Lyco;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lyco;->o(Ljava/lang/Throwable;)Z

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final b([B[B)V
    .locals 0

    .line 1
    iget-object p0, p0, Lzqe;->a:Lyco;

    .line 2
    .line 3
    invoke-static {p1}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lyco;->n(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    return-void
.end method
