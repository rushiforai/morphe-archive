.class public final synthetic Lfbm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic a:Lfbs;

.field public final synthetic b:Lgx;

.field public final synthetic c:I


# direct methods
.method public synthetic constructor <init>(Lfbs;Lgx;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfbm;->a:Lfbs;

    .line 5
    .line 6
    iput-object p2, p0, Lfbm;->b:Lgx;

    .line 7
    .line 8
    iput p3, p0, Lfbm;->c:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 2

    .line 1
    iget-object p1, p0, Lfbm;->b:Lgx;

    .line 2
    .line 3
    invoke-virtual {p1}, Lgx;->getText()Landroid/text/Editable;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const-string p2, "\\s+"

    .line 16
    .line 17
    const-string v0, " "

    .line 18
    .line 19
    invoke-virtual {p1, p2, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result p2

    .line 27
    const/4 v0, 0x0

    .line 28
    if-nez p2, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    const/16 v1, 0x100

    .line 35
    .line 36
    if-le p2, v1, :cond_1

    .line 37
    .line 38
    :cond_0
    move-object p1, v0

    .line 39
    :cond_1
    if-eqz p1, :cond_3

    .line 40
    .line 41
    iget p2, p0, Lfbm;->c:I

    .line 42
    .line 43
    iget-object p0, p0, Lfbm;->a:Lfbs;

    .line 44
    .line 45
    if-ltz p2, :cond_2

    .line 46
    .line 47
    iget-object v0, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-ge p2, v1, :cond_2

    .line 54
    .line 55
    invoke-virtual {v0, p2, p1}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    iget-object p2, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 60
    .line 61
    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    :goto_0
    invoke-virtual {p0}, Lfbs;->aB()V

    .line 65
    .line 66
    .line 67
    :cond_3
    return-void
.end method
