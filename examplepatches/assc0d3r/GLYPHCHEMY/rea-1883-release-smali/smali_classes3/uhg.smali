.class public final Luhg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Luhi;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Labyt;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Luhi;->a:Luhh;

    .line 7
    .line 8
    iput-object v1, v0, Labyt;->b:Ljava/lang/Object;

    .line 9
    .line 10
    sget-object v1, Lulo;->o:Lwyx;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Labyt;->j(Lwyx;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0}, Labyt;->i()Luhi;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Luhg;->a:Luhi;

    .line 20
    .line 21
    return-void
.end method
