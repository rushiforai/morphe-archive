.class public final Luns;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lunr;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lunt;

    .line 2
    .line 3
    new-instance v1, Lpse;

    .line 4
    .line 5
    const/16 v2, 0xe

    .line 6
    .line 7
    invoke-direct {v1, v2}, Lpse;-><init>(I)V

    .line 8
    .line 9
    .line 10
    const-string v2, "adler32"

    .line 11
    .line 12
    invoke-direct {v0, v2, v1}, Lunt;-><init>(Ljava/lang/String;Lwsj;)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Luns;->a:Lunr;

    .line 16
    .line 17
    return-void
.end method
