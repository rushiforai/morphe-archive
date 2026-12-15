.class final Lsri;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvgg;


# instance fields
.field private final a:Lacjv;

.field private final b:Lacjv;


# direct methods
.method public constructor <init>(Lacjv;Lacjv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsri;->b:Lacjv;

    .line 5
    .line 6
    iput-object p2, p0, Lsri;->a:Lacjv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lwoh;)Lycb;
    .locals 5

    .line 1
    sget-object v0, Laban;->a:Laban;

    .line 2
    .line 3
    const-class v0, Laban;

    .line 4
    .line 5
    const-string v1, "dictate_args"

    .line 6
    .line 7
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p1, v1, v0}, Lswj;->f(Lwoh;Ljava/lang/String;Laayo;)Laayi;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Laban;

    .line 16
    .line 17
    iget-object p1, p1, Laban;->b:Ljava/lang/String;

    .line 18
    .line 19
    sget-object v0, Lkxw;->a:Lkxw;

    .line 20
    .line 21
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sget-object v1, Labib;->a:Labib;

    .line 26
    .line 27
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v1}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v2, Labib;

    .line 37
    .line 38
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    iget v3, v2, Labib;->b:I

    .line 42
    .line 43
    const/4 v4, 0x1

    .line 44
    or-int/2addr v3, v4

    .line 45
    iput v3, v2, Labib;->b:I

    .line 46
    .line 47
    iput-object p1, v2, Labib;->c:Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v1}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast p1, Labib;

    .line 55
    .line 56
    iget v2, p1, Labib;->b:I

    .line 57
    .line 58
    or-int/lit8 v2, v2, 0x2

    .line 59
    .line 60
    iput v2, p1, Labib;->b:I

    .line 61
    .line 62
    iput-boolean v4, p1, Labib;->d:Z

    .line 63
    .line 64
    invoke-virtual {v0, v1}, Laawz;->dk(Laawz;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Lkxw;

    .line 72
    .line 73
    iget-object v0, p0, Lsri;->a:Lacjv;

    .line 74
    .line 75
    invoke-virtual {v0, p1}, Lacjv;->o(Lkxw;)V

    .line 76
    .line 77
    .line 78
    iget-object p0, p0, Lsri;->b:Lacjv;

    .line 79
    .line 80
    invoke-virtual {p0}, Lacjv;->E()V

    .line 81
    .line 82
    .line 83
    sget-object p0, Lvgh;->a:Lwoi;

    .line 84
    .line 85
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    return-object p0
.end method
