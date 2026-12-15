.class public final synthetic Lpgd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/text/InputFilter;


# instance fields
.field public final synthetic a:Lpge;


# direct methods
.method public synthetic constructor <init>(Lpge;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpgd;->a:Lpge;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final filter(Ljava/lang/CharSequence;IILandroid/text/Spanned;II)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lpgd;->a:Lpge;

    .line 2
    .line 3
    iget-boolean p0, p0, Lpge;->g:Z

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    if-lt p3, p2, :cond_0

    .line 9
    .line 10
    sub-int/2addr p3, p2

    .line 11
    new-array p0, p3, [C

    .line 12
    .line 13
    const/16 p1, 0x2022

    .line 14
    .line 15
    invoke-static {p0, p1}, Ljava/util/Arrays;->fill([CC)V

    .line 16
    .line 17
    .line 18
    invoke-static {p0}, Ljava/lang/String;->valueOf([C)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    :cond_0
    return-object p1
.end method
