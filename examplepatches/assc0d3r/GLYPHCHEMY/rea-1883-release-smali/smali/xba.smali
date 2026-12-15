.class public final Lxba;
.super Lxfc;
.source "PG"


# instance fields
.field final synthetic a:Lwqz;


# direct methods
.method public constructor <init>(Ljava/util/Iterator;Lwqz;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lxba;->a:Lwqz;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lxfc;-><init>(Ljava/util/Iterator;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lxba;->a:Lwqz;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
