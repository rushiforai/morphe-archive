.class public final Loff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnil;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/support/v7/widget/RecyclerView;

.field public c:Logo;

.field public d:Logx;

.field public e:Lohb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/DefaultEmojiPickerHeader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loff;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loff;->b:Landroid/support/v7/widget/RecyclerView;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lwyx;Logx;Logv;Logj;)V
    .locals 8

    .line 1
    iput-object p3, p0, Loff;->d:Logx;

    .line 2
    .line 3
    iget v0, p3, Logx;->q:I

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    move v1, v2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v1, 0x0

    .line 12
    :goto_0
    new-instance v3, Landroid/support/v7/widget/LinearLayoutManager;

    .line 13
    .line 14
    invoke-direct {v3, v1}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Loff;->b:Landroid/support/v7/widget/RecyclerView;

    .line 18
    .line 19
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 20
    .line 21
    .line 22
    invoke-static {v1}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 23
    .line 24
    .line 25
    if-ne v0, v2, :cond_1

    .line 26
    .line 27
    new-instance v0, Lohb;

    .line 28
    .line 29
    invoke-direct {v0, p3}, Lohb;-><init>(Logx;)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Loff;->e:Lohb;

    .line 33
    .line 34
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 35
    .line 36
    .line 37
    move v5, v2

    .line 38
    goto :goto_1

    .line 39
    :cond_1
    move v5, v0

    .line 40
    :goto_1
    iget-boolean v6, p3, Logx;->p:Z

    .line 41
    .line 42
    new-instance v2, Logo;

    .line 43
    .line 44
    invoke-static {p5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    new-instance v7, Lacjv;

    .line 48
    .line 49
    invoke-direct {v7, p5}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    move-object v3, p1

    .line 53
    move-object v4, p2

    .line 54
    invoke-direct/range {v2 .. v7}, Logo;-><init>(Landroid/content/Context;Lwyx;IZLacjv;)V

    .line 55
    .line 56
    .line 57
    iput-object v2, p0, Loff;->c:Logo;

    .line 58
    .line 59
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 60
    .line 61
    .line 62
    new-instance p0, Lofi;

    .line 63
    .line 64
    invoke-direct {p0, v1, p4}, Lofi;-><init>(Landroid/support/v7/widget/RecyclerView;Logv;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1, p0}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Loff;->b:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    invoke-static {v0}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Loff;->c:Logo;

    .line 17
    .line 18
    iput-object v1, p0, Loff;->d:Logx;

    .line 19
    .line 20
    iput-object v1, p0, Loff;->e:Lohb;

    .line 21
    .line 22
    return-void
.end method
