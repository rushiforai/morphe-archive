.class public final Lina;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "Okay Gboard"

    .line 2
    .line 3
    const-string v1, "Hey Gboard"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lina;->a:Lxaf;

    .line 10
    .line 11
    const-string v0, "[\\p{L}\\p{N}_\'-]{4,}"

    .line 12
    .line 13
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 14
    .line 15
    .line 16
    return-void
.end method
