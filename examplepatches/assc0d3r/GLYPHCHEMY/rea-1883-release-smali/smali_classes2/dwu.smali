.class public final Ldwu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwl;


# instance fields
.field private final a:Ldyz;


# direct methods
.method public constructor <init>(Ldyz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldwu;->a:Ldyz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ldwm;
    .locals 1

    .line 1
    check-cast p1, Ljava/io/InputStream;

    .line 2
    .line 3
    iget-object p0, p0, Ldwu;->a:Ldyz;

    .line 4
    .line 5
    new-instance v0, Ldwv;

    .line 6
    .line 7
    invoke-direct {v0, p1, p0}, Ldwv;-><init>(Ljava/io/InputStream;Ldyz;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public final b()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Ljava/io/InputStream;

    .line 2
    .line 3
    return-object p0
.end method
