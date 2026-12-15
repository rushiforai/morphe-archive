.class public final synthetic Lrka;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomf;


# instance fields
.field public final synthetic a:Lrkd;

.field public final synthetic b:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Lrkd;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrka;->a:Lrkd;

    .line 5
    .line 6
    iput-object p2, p0, Lrka;->b:Landroid/content/Context;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final flagUpdated(Lomh;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lrka;->a:Lrkd;

    .line 2
    .line 3
    iget-object p0, p0, Lrka;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {p0}, Lrjw;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    iput-boolean p0, p1, Lrkd;->c:Z

    .line 10
    .line 11
    invoke-virtual {p1}, Lrkd;->b()V

    .line 12
    .line 13
    .line 14
    return-void
.end method
