.class public final synthetic Lfyz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lfza;->a:Lfyv;

    .line 2
    .line 3
    return-void
.end method

.method public static a(Landroid/content/Context;)Lfza;
    .locals 3

    .line 1
    sget-object v0, Lfza;->b:Lnik;

    .line 2
    .line 3
    new-instance v1, Lfdr;

    .line 4
    .line 5
    const/16 v2, 0x9

    .line 6
    .line 7
    invoke-direct {v1, p0, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lfza;

    .line 15
    .line 16
    return-object p0
.end method
