.class final Ltrs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loht;


# instance fields
.field final synthetic a:Ltrt;


# direct methods
.method public constructor <init>(Ltrt;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltrs;->a:Ltrt;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final e(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Ltrs;->a:Ltrt;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltrt;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final hm(Lohs;)V
    .locals 0

    .line 1
    sget-object p1, Lohu;->instance:Lohu;

    .line 2
    .line 3
    invoke-virtual {p1}, Lohu;->i()Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ltrs;->a:Ltrt;

    .line 10
    .line 11
    invoke-virtual {p0}, Ltrt;->b()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
