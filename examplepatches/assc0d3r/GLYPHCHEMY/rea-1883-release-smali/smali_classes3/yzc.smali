.class public final Lyzc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaxj;


# static fields
.field public static final a:Laaxj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lyzc;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lyzc;->a:Laaxj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(I)Z
    .locals 1

    .line 1
    invoke-static {p1}, Lyxc;->r(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x2

    .line 11
    if-eq p1, p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x3

    .line 14
    if-eq p1, p0, :cond_0

    .line 15
    .line 16
    const/16 p0, 0x5f

    .line 17
    .line 18
    if-eq p1, p0, :cond_0

    .line 19
    .line 20
    const/16 p0, 0x60

    .line 21
    .line 22
    if-eq p1, p0, :cond_0

    .line 23
    .line 24
    sparse-switch p1, :sswitch_data_0

    .line 25
    .line 26
    .line 27
    packed-switch p1, :pswitch_data_0

    .line 28
    .line 29
    .line 30
    packed-switch p1, :pswitch_data_1

    .line 31
    .line 32
    .line 33
    packed-switch p1, :pswitch_data_2

    .line 34
    .line 35
    .line 36
    packed-switch p1, :pswitch_data_3

    .line 37
    .line 38
    .line 39
    packed-switch p1, :pswitch_data_4

    .line 40
    .line 41
    .line 42
    packed-switch p1, :pswitch_data_5

    .line 43
    .line 44
    .line 45
    packed-switch p1, :pswitch_data_6

    .line 46
    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    :cond_0
    :pswitch_0
    :sswitch_0
    return v0

    .line 50
    nop

    .line 51
    :sswitch_data_0
    .sparse-switch
        0x6 -> :sswitch_0
        0x2d -> :sswitch_0
        0x37 -> :sswitch_0
        0x3e -> :sswitch_0
        0x41 -> :sswitch_0
        0x44 -> :sswitch_0
        0x45 -> :sswitch_0
        0x46 -> :sswitch_0
        0x47 -> :sswitch_0
        0x48 -> :sswitch_0
        0x49 -> :sswitch_0
        0x4a -> :sswitch_0
        0x4b -> :sswitch_0
        0x4c -> :sswitch_0
        0x4d -> :sswitch_0
        0x4e -> :sswitch_0
        0x4f -> :sswitch_0
        0x50 -> :sswitch_0
        0x51 -> :sswitch_0
        0x52 -> :sswitch_0
        0x53 -> :sswitch_0
        0x54 -> :sswitch_0
        0x55 -> :sswitch_0
        0x56 -> :sswitch_0
        0x57 -> :sswitch_0
        0x58 -> :sswitch_0
        0x7e -> :sswitch_0
        0xac -> :sswitch_0
        0xb3 -> :sswitch_0
        0xb4 -> :sswitch_0
        0xb5 -> :sswitch_0
        0xb6 -> :sswitch_0
        0xb7 -> :sswitch_0
        0xbf -> :sswitch_0
        0xc6 -> :sswitch_0
        0xc7 -> :sswitch_0
        0xc8 -> :sswitch_0
        0xc9 -> :sswitch_0
        0xcc -> :sswitch_0
        0xd0 -> :sswitch_0
        0xd1 -> :sswitch_0
        0xd2 -> :sswitch_0
        0xd3 -> :sswitch_0
        0xd4 -> :sswitch_0
        0xd5 -> :sswitch_0
        0xd6 -> :sswitch_0
        0xd7 -> :sswitch_0
        0xd8 -> :sswitch_0
        0xd9 -> :sswitch_0
        0xdb -> :sswitch_0
        0xe8 -> :sswitch_0
        0xf4 -> :sswitch_0
        0xf5 -> :sswitch_0
        0xf8 -> :sswitch_0
        0xf9 -> :sswitch_0
        0x109 -> :sswitch_0
        0x114 -> :sswitch_0
        0x115 -> :sswitch_0
        0x116 -> :sswitch_0
        0x117 -> :sswitch_0
        0x118 -> :sswitch_0
        0x119 -> :sswitch_0
        0x11a -> :sswitch_0
        0x11b -> :sswitch_0
        0x122 -> :sswitch_0
        0x123 -> :sswitch_0
        0x124 -> :sswitch_0
        0x12a -> :sswitch_0
        0x134 -> :sswitch_0
        0x135 -> :sswitch_0
        0x136 -> :sswitch_0
        0x13a -> :sswitch_0
        0x13b -> :sswitch_0
        0x13d -> :sswitch_0
        0x145 -> :sswitch_0
        0x146 -> :sswitch_0
        0x149 -> :sswitch_0
        0x14a -> :sswitch_0
        0x14b -> :sswitch_0
        0x150 -> :sswitch_0
        0x151 -> :sswitch_0
        0x152 -> :sswitch_0
        0x153 -> :sswitch_0
        0x154 -> :sswitch_0
        0x155 -> :sswitch_0
        0x156 -> :sswitch_0
        0x157 -> :sswitch_0
        0x15b -> :sswitch_0
        0x15e -> :sswitch_0
        0x164 -> :sswitch_0
        0x168 -> :sswitch_0
        0x16c -> :sswitch_0
        0x185 -> :sswitch_0
        0x186 -> :sswitch_0
        0x187 -> :sswitch_0
        0x188 -> :sswitch_0
        0x18a -> :sswitch_0
        0x18b -> :sswitch_0
        0x18c -> :sswitch_0
        0x18d -> :sswitch_0
        0x194 -> :sswitch_0
        0x195 -> :sswitch_0
        0x196 -> :sswitch_0
        0x197 -> :sswitch_0
        0x198 -> :sswitch_0
        0x199 -> :sswitch_0
        0x19a -> :sswitch_0
        0x19b -> :sswitch_0
        0x19c -> :sswitch_0
        0x19d -> :sswitch_0
        0x1a8 -> :sswitch_0
        0x1b1 -> :sswitch_0
        0x1b7 -> :sswitch_0
        0x1b8 -> :sswitch_0
        0x1ba -> :sswitch_0
        0x1bc -> :sswitch_0
        0x1be -> :sswitch_0
        0x1bf -> :sswitch_0
        0x1cd -> :sswitch_0
        0x1d4 -> :sswitch_0
        0x1d5 -> :sswitch_0
        0x1e2 -> :sswitch_0
        0x1e8 -> :sswitch_0
        0x1ec -> :sswitch_0
        0x1f6 -> :sswitch_0
        0x1f7 -> :sswitch_0
        0x1fb -> :sswitch_0
        0x1fc -> :sswitch_0
        0x1fe -> :sswitch_0
        0x1ff -> :sswitch_0
        0x200 -> :sswitch_0
        0x205 -> :sswitch_0
        0x206 -> :sswitch_0
        0x20e -> :sswitch_0
        0x20f -> :sswitch_0
        0x21a -> :sswitch_0
        0x21b -> :sswitch_0
        0x21c -> :sswitch_0
        0x21d -> :sswitch_0
        0x21e -> :sswitch_0
        0x21f -> :sswitch_0
        0x220 -> :sswitch_0
        0x222 -> :sswitch_0
        0x22b -> :sswitch_0
        0x233 -> :sswitch_0
        0x234 -> :sswitch_0
        0x235 -> :sswitch_0
        0x240 -> :sswitch_0
        0x241 -> :sswitch_0
        0x242 -> :sswitch_0
        0x253 -> :sswitch_0
        0x259 -> :sswitch_0
        0x25a -> :sswitch_0
        0x25b -> :sswitch_0
        0x25c -> :sswitch_0
        0x25d -> :sswitch_0
        0x266 -> :sswitch_0
        0x267 -> :sswitch_0
        0x268 -> :sswitch_0
        0x269 -> :sswitch_0
        0x26a -> :sswitch_0
        0x26b -> :sswitch_0
        0x26c -> :sswitch_0
        0x26d -> :sswitch_0
        0x26e -> :sswitch_0
        0x275 -> :sswitch_0
        0x279 -> :sswitch_0
        0x27d -> :sswitch_0
        0x296 -> :sswitch_0
        0x297 -> :sswitch_0
        0x298 -> :sswitch_0
        0x29b -> :sswitch_0
        0x29c -> :sswitch_0
        0x29d -> :sswitch_0
        0x2a3 -> :sswitch_0
        0x2a8 -> :sswitch_0
        0x2a9 -> :sswitch_0
        0x2aa -> :sswitch_0
        0x2ab -> :sswitch_0
        0x2b5 -> :sswitch_0
        0x2b8 -> :sswitch_0
        0x2b9 -> :sswitch_0
        0x2be -> :sswitch_0
        0x2bf -> :sswitch_0
        0x2c1 -> :sswitch_0
        0x2c7 -> :sswitch_0
        0x2dc -> :sswitch_0
        0x2dd -> :sswitch_0
        0x2de -> :sswitch_0
        0x2df -> :sswitch_0
        0x2e0 -> :sswitch_0
        0x2e1 -> :sswitch_0
        0x2e2 -> :sswitch_0
        0x2eb -> :sswitch_0
        0x2ec -> :sswitch_0
        0x2ed -> :sswitch_0
        0x2f5 -> :sswitch_0
        0x309 -> :sswitch_0
        0x30a -> :sswitch_0
        0x30b -> :sswitch_0
        0x30e -> :sswitch_0
        0x314 -> :sswitch_0
        0x315 -> :sswitch_0
        0x316 -> :sswitch_0
        0x319 -> :sswitch_0
        0x324 -> :sswitch_0
        0x32a -> :sswitch_0
        0x32b -> :sswitch_0
        0x32c -> :sswitch_0
        0x339 -> :sswitch_0
        0x33a -> :sswitch_0
        0x341 -> :sswitch_0
        0x342 -> :sswitch_0
        0x343 -> :sswitch_0
        0x344 -> :sswitch_0
        0x346 -> :sswitch_0
        0x350 -> :sswitch_0
        0x351 -> :sswitch_0
        0x352 -> :sswitch_0
        0x357 -> :sswitch_0
        0x358 -> :sswitch_0
        0x35c -> :sswitch_0
        0x35d -> :sswitch_0
        0x35e -> :sswitch_0
        0x35f -> :sswitch_0
        0x360 -> :sswitch_0
        0x361 -> :sswitch_0
        0x362 -> :sswitch_0
        0x390 -> :sswitch_0
        0x391 -> :sswitch_0
        0x392 -> :sswitch_0
        0x393 -> :sswitch_0
        0x398 -> :sswitch_0
        0x399 -> :sswitch_0
        0x39a -> :sswitch_0
        0x39b -> :sswitch_0
        0x39c -> :sswitch_0
        0x39d -> :sswitch_0
        0x3a6 -> :sswitch_0
        0x3ad -> :sswitch_0
        0x3ae -> :sswitch_0
        0x3b1 -> :sswitch_0
        0x3b2 -> :sswitch_0
        0x3b3 -> :sswitch_0
        0x3b4 -> :sswitch_0
        0x3b6 -> :sswitch_0
        0x3b7 -> :sswitch_0
        0x3b8 -> :sswitch_0
        0x3b9 -> :sswitch_0
        0x3c7 -> :sswitch_0
        0x3c8 -> :sswitch_0
        0x3ca -> :sswitch_0
        0x3cf -> :sswitch_0
        0x3d1 -> :sswitch_0
        0x3d2 -> :sswitch_0
        0x3d3 -> :sswitch_0
        0x3d4 -> :sswitch_0
        0x3d5 -> :sswitch_0
        0x3d6 -> :sswitch_0
        0x3d7 -> :sswitch_0
        0x3d8 -> :sswitch_0
        0x3d9 -> :sswitch_0
        0x3da -> :sswitch_0
        0x3db -> :sswitch_0
        0x3e2 -> :sswitch_0
        0x3e5 -> :sswitch_0
        0x3e7 -> :sswitch_0
        0x3f6 -> :sswitch_0
        0x40a -> :sswitch_0
        0x40c -> :sswitch_0
        0x40d -> :sswitch_0
        0x40f -> :sswitch_0
        0x410 -> :sswitch_0
        0x411 -> :sswitch_0
        0x412 -> :sswitch_0
        0x413 -> :sswitch_0
        0x414 -> :sswitch_0
        0x415 -> :sswitch_0
        0x416 -> :sswitch_0
        0x417 -> :sswitch_0
        0x41c -> :sswitch_0
        0x428 -> :sswitch_0
        0x429 -> :sswitch_0
        0x42a -> :sswitch_0
        0x42b -> :sswitch_0
        0x42c -> :sswitch_0
        0x42d -> :sswitch_0
        0x431 -> :sswitch_0
        0x432 -> :sswitch_0
        0x433 -> :sswitch_0
        0x434 -> :sswitch_0
        0x435 -> :sswitch_0
        0x439 -> :sswitch_0
        0x43a -> :sswitch_0
        0x43b -> :sswitch_0
        0x443 -> :sswitch_0
        0x456 -> :sswitch_0
        0x459 -> :sswitch_0
        0x45a -> :sswitch_0
        0x45b -> :sswitch_0
        0x45c -> :sswitch_0
        0x46a -> :sswitch_0
        0x475 -> :sswitch_0
        0x478 -> :sswitch_0
        0x47a -> :sswitch_0
        0x47d -> :sswitch_0
        0x484 -> :sswitch_0
        0x485 -> :sswitch_0
        0x486 -> :sswitch_0
        0x487 -> :sswitch_0
        0x488 -> :sswitch_0
        0x489 -> :sswitch_0
        0x498 -> :sswitch_0
        0x49c -> :sswitch_0
        0x49d -> :sswitch_0
        0x4a2 -> :sswitch_0
        0x4ad -> :sswitch_0
        0x4ae -> :sswitch_0
        0x4af -> :sswitch_0
        0x4b0 -> :sswitch_0
        0x4b1 -> :sswitch_0
        0x4b2 -> :sswitch_0
        0x4b3 -> :sswitch_0
        0x4b9 -> :sswitch_0
        0x4bd -> :sswitch_0
        0x4c0 -> :sswitch_0
        0x4c1 -> :sswitch_0
        0x4c5 -> :sswitch_0
        0x4cd -> :sswitch_0
        0x4d7 -> :sswitch_0
        0x4d8 -> :sswitch_0
        0x4d9 -> :sswitch_0
        0x4da -> :sswitch_0
        0x4db -> :sswitch_0
        0x4e0 -> :sswitch_0
        0x4e8 -> :sswitch_0
        0x4e9 -> :sswitch_0
        0x4ea -> :sswitch_0
        0x4eb -> :sswitch_0
        0x4ec -> :sswitch_0
        0x4ef -> :sswitch_0
        0x4f0 -> :sswitch_0
        0x500 -> :sswitch_0
        0x501 -> :sswitch_0
        0x502 -> :sswitch_0
        0x503 -> :sswitch_0
        0x504 -> :sswitch_0
        0x505 -> :sswitch_0
        0x506 -> :sswitch_0
        0x507 -> :sswitch_0
        0x508 -> :sswitch_0
        0x509 -> :sswitch_0
        0x50a -> :sswitch_0
        0x511 -> :sswitch_0
        0x512 -> :sswitch_0
        0x517 -> :sswitch_0
        0x519 -> :sswitch_0
        0x51a -> :sswitch_0
        0x51d -> :sswitch_0
        0x51e -> :sswitch_0
        0x523 -> :sswitch_0
        0x528 -> :sswitch_0
        0x537 -> :sswitch_0
        0x538 -> :sswitch_0
        0x53a -> :sswitch_0
        0x540 -> :sswitch_0
        0x544 -> :sswitch_0
        0x545 -> :sswitch_0
        0x550 -> :sswitch_0
        0x551 -> :sswitch_0
        0x554 -> :sswitch_0
        0x555 -> :sswitch_0
        0x56b -> :sswitch_0
        0x56c -> :sswitch_0
        0x577 -> :sswitch_0
        0x578 -> :sswitch_0
        0x584 -> :sswitch_0
        0x586 -> :sswitch_0
        0x587 -> :sswitch_0
        0x588 -> :sswitch_0
        0x58f -> :sswitch_0
        0x599 -> :sswitch_0
        0x5a0 -> :sswitch_0
        0x5a3 -> :sswitch_0
        0x5b0 -> :sswitch_0
        0x5b1 -> :sswitch_0
        0x5b2 -> :sswitch_0
        0x5b3 -> :sswitch_0
        0x5b4 -> :sswitch_0
        0x5b7 -> :sswitch_0
        0x5b8 -> :sswitch_0
        0x5b9 -> :sswitch_0
        0x5ba -> :sswitch_0
    .end sparse-switch

    :pswitch_data_0
    .packed-switch 0x9
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x19
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x21
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_3
    .packed-switch 0x2f
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_4
    .packed-switch 0x77
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_5
    .packed-switch 0x88
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_6
    .packed-switch 0x91
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method
