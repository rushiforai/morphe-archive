.class public final Lbyf;
.super Lccz;
.source "PG"


# instance fields
.field public final a:Lbye;


# direct methods
.method public constructor <init>(Landroid/widget/TextView;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lccz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    new-instance v0, Lbye;

    .line 6
    .line 7
    invoke-direct {v0, p1}, Lbye;-><init>(Landroid/widget/TextView;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lbyf;->a:Lbye;

    .line 11
    .line 12
    return-void
.end method

.method public static final b()Z
    .locals 1

    .line 1
    sget-object v0, Lbxj;->b:Lbxj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x1

    .line 8
    :goto_0
    return v0
.end method
