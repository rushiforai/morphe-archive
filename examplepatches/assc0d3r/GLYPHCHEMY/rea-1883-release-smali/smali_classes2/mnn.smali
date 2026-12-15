.class public final Lmnn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmnd;


# instance fields
.field private final a:Ljava/lang/String;

.field private final b:Lmnd;


# direct methods
.method public constructor <init>(Ljava/lang/String;Lmnd;)V
    .locals 1

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lmnn;->a:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p2, p0, Lmnn;->b:Lmnd;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmnn;->b:Lmnd;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lmnd;->a(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lmnn;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
