.class public final Lvhx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lvhx;


# instance fields
.field public final b:Lwze;

.field public final c:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lvhx;

    .line 2
    .line 3
    sget-object v1, Lxei;->b:Lwze;

    .line 4
    .line 5
    sget-object v2, Lxej;->a:Lxej;

    .line 6
    .line 7
    invoke-direct {v0, v1, v2}, Lvhx;-><init>(Lwze;Lxaf;)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lvhx;->a:Lvhx;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lwze;Lxaf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvhx;->b:Lwze;

    .line 5
    .line 6
    iput-object p2, p0, Lvhx;->c:Lxaf;

    .line 7
    .line 8
    return-void
.end method
