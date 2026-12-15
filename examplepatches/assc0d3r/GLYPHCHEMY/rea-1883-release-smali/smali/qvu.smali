.class public final Lqvu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqzf;


# instance fields
.field public a:Ljava/lang/Runnable;

.field private final b:Lmtv;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqvt;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lqvt;-><init>(Lqvu;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqvu;->b:Lmtv;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqvu;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    iget-object p0, p0, Lqvu;->b:Lmtv;

    .line 4
    .line 5
    sget-object p1, Lnqi;->a:Lnqi;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lmtv;->c(Ljava/util/concurrent/Executor;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {}, Lmtw;->a()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
