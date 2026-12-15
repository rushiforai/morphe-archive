.class public final synthetic Lpam;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lpaq;

.field public final synthetic b:Lozm;

.field public final synthetic c:Z


# direct methods
.method public synthetic constructor <init>(Lpaq;Lozm;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpam;->a:Lpaq;

    .line 5
    .line 6
    iput-object p2, p0, Lpam;->b:Lozm;

    .line 7
    .line 8
    iput-boolean p3, p0, Lpam;->c:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lpam;->a:Lpaq;

    .line 2
    .line 3
    iget-object v0, v0, Lpaq;->a:Lpac;

    .line 4
    .line 5
    iget-object v1, p0, Lpam;->b:Lozm;

    .line 6
    .line 7
    iget-boolean p0, p0, Lpam;->c:Z

    .line 8
    .line 9
    invoke-interface {v0, v1, p0}, Lpac;->gt(Lozm;Z)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
