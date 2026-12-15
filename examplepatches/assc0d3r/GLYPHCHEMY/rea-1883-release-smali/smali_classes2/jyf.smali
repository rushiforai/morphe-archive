.class public final Ljyf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljyf;


# instance fields
.field public final b:Lxac;

.field public final c:Lxac;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljyf;

    .line 2
    .line 3
    sget-object v1, Lxac;->a:Lxac;

    .line 4
    .line 5
    invoke-direct {v0, v1, v1}, Ljyf;-><init>(Lxac;Lxac;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Ljyf;->a:Ljyf;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lxac;Lxac;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljyf;->b:Lxac;

    .line 5
    .line 6
    iput-object p2, p0, Ljyf;->c:Lxac;

    .line 7
    .line 8
    return-void
.end method
