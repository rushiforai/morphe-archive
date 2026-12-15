.class public final Lbyp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final A:[B

.field private static final B:[B

.field private static final C:[Ljava/util/HashMap;

.field private static final D:[Ljava/util/HashMap;

.field private static final E:Ljava/util/Set;

.field private static final F:Ljava/util/HashMap;

.field private static final G:Ljava/util/regex/Pattern;

.field private static final H:Ljava/util/regex/Pattern;

.field private static final I:Ljava/util/regex/Pattern;

.field private static final Q:[Lwnk;

.field private static final R:[Lwnk;

.field private static final S:[Lwnk;

.field private static final T:[Lwnk;

.field private static final U:[Lwnk;

.field private static final V:Lwnk;

.field private static final W:[Lwnk;

.field private static final X:[Lwnk;

.field private static final Y:[Lwnk;

.field private static final Z:[Lwnk;

.field public static final a:[I

.field private static final aa:[[Lwnk;

.field private static final ab:[Lwnk;

.field public static final b:[I

.field static final c:[B

.field public static final d:[B

.field public static final e:[B

.field public static final f:[Ljava/lang/String;

.field public static final g:[I

.field public static final h:[B

.field public static final i:Ljava/nio/charset/Charset;

.field public static final j:[B

.field public static final k:[B

.field private static final s:[B

.field private static final t:[B

.field private static final u:[B

.field private static final v:[B

.field private static final w:[B

.field private static final x:[B

.field private static final y:[B

.field private static final z:[B


# instance fields
.field private J:Landroid/content/res/AssetManager$AssetInputStream;

.field private final K:[Ljava/util/HashMap;

.field private final L:Ljava/util/Set;

.field private M:Ljava/nio/ByteOrder;

.field private N:I

.field private O:I

.field private P:I

.field public l:Ljava/lang/String;

.field public m:Ljava/io/FileDescriptor;

.field public n:I

.field public o:Z

.field public p:Z

.field public q:I

.field public r:Lbyn;


# direct methods
.method static constructor <clinit>()V
    .locals 42

    const/4 v0, 0x1

    .line 1
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v2, 0x4

    .line 2
    new-array v3, v2, [Ljava/lang/Integer;

    const/4 v4, 0x0

    .line 3
    aput-object v1, v3, v4

    const/4 v5, 0x6

    .line 4
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    aput-object v6, v3, v0

    const/4 v6, 0x3

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v7

    const/4 v8, 0x2

    .line 5
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    .line 6
    aput-object v7, v3, v8

    const/16 v10, 0x8

    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    aput-object v11, v3, v6

    .line 7
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 8
    new-array v3, v2, [Ljava/lang/Integer;

    .line 9
    aput-object v9, v3, v4

    const/4 v12, 0x7

    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    aput-object v13, v3, v0

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    aput-object v14, v3, v8

    const/4 v14, 0x5

    .line 10
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v15

    aput-object v15, v3, v6

    .line 11
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    filled-new-array {v10, v10, v10}, [I

    move-result-object v3

    sput-object v3, Lbyp;->a:[I

    filled-new-array {v10}, [I

    move-result-object v3

    sput-object v3, Lbyp;->b:[I

    new-array v3, v6, [B

    fill-array-data v3, :array_0

    sput-object v3, Lbyp;->c:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_1

    sput-object v3, Lbyp;->s:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_2

    sput-object v3, Lbyp;->t:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_3

    sput-object v3, Lbyp;->u:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_4

    sput-object v3, Lbyp;->v:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_5

    sput-object v3, Lbyp;->w:[B

    new-array v3, v5, [B

    fill-array-data v3, :array_6

    sput-object v3, Lbyp;->x:[B

    const/16 v3, 0xa

    move/from16 v16, v4

    new-array v4, v3, [B

    fill-array-data v4, :array_7

    sput-object v4, Lbyp;->y:[B

    new-array v4, v10, [B

    fill-array-data v4, :array_8

    sput-object v4, Lbyp;->d:[B

    const-string v4, "XML:com.adobe.xmp\u0000\u0000\u0000\u0000\u0000"

    move/from16 v17, v3

    .line 12
    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v4, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v3

    sput-object v3, Lbyp;->e:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_9

    sput-object v3, Lbyp;->z:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_a

    sput-object v3, Lbyp;->A:[B

    new-array v3, v2, [B

    fill-array-data v3, :array_b

    sput-object v3, Lbyp;->B:[B

    const-string v3, "VP8X"

    .line 13
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    const-string v3, "VP8L"

    .line 14
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    const-string v3, "VP8 "

    .line 15
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    const-string v3, "ANIM"

    .line 16
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    const-string v3, "ANMF"

    .line 17
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    new-instance v3, Lbyj;

    .line 18
    new-instance v3, Lbyk;

    .line 19
    const-string v30, "DOUBLE"

    const-string v31, "IFD"

    const-string v18, ""

    const-string v19, "BYTE"

    const-string v20, "STRING"

    const-string v21, "USHORT"

    const-string v22, "ULONG"

    const-string v23, "URATIONAL"

    const-string v24, "SBYTE"

    const-string v25, "UNDEFINED"

    const-string v26, "SSHORT"

    const-string v27, "SLONG"

    const-string v28, "SRATIONAL"

    const-string v29, "SINGLE"

    filled-new-array/range {v18 .. v31}, [Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lbyp;->f:[Ljava/lang/String;

    const/16 v3, 0xe

    new-array v4, v3, [I

    fill-array-data v4, :array_c

    sput-object v4, Lbyp;->g:[I

    new-array v4, v10, [B

    fill-array-data v4, :array_d

    sput-object v4, Lbyp;->h:[B

    const/16 v4, 0x2a

    new-array v4, v4, [Lwnk;

    move/from16 v18, v3

    new-instance v3, Lwnk;

    move/from16 v19, v10

    const-string v10, "NewSubfileType"

    move/from16 v20, v0

    const/16 v0, 0xfe

    invoke-direct {v3, v10, v0, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v4, v16

    new-instance v0, Lwnk;

    const-string v3, "SubfileType"

    const/16 v10, 0xff

    invoke-direct {v0, v3, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v20

    new-instance v21, Lwnk;

    const/16 v25, 0x4

    const/16 v26, 0x0

    const-string v22, "ImageWidth"

    const/16 v23, 0x100

    const/16 v24, 0x3

    invoke-direct/range {v21 .. v26}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v21, v4, v8

    new-instance v21, Lwnk;

    const-string v22, "ImageLength"

    const/16 v23, 0x101

    invoke-direct/range {v21 .. v26}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v21, v4, v6

    new-instance v0, Lwnk;

    const-string v3, "BitsPerSample"

    const/16 v10, 0x102

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v2

    new-instance v0, Lwnk;

    const-string v3, "Compression"

    const/16 v10, 0x103

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v14

    new-instance v0, Lwnk;

    const-string v3, "PhotometricInterpretation"

    const/16 v10, 0x106

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v5

    new-instance v0, Lwnk;

    const-string v3, "ImageDescription"

    const/16 v10, 0x10e

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v12

    new-instance v0, Lwnk;

    const-string v3, "Make"

    const/16 v10, 0x10f

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v0, v4, v19

    new-instance v0, Lwnk;

    const-string v3, "Model"

    const/16 v10, 0x110

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x9

    aput-object v0, v4, v3

    new-instance v21, Lwnk;

    const-string v22, "StripOffsets"

    const/16 v23, 0x111

    invoke-direct/range {v21 .. v26}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v21, v4, v17

    new-instance v0, Lwnk;

    const-string v10, "Orientation"

    move/from16 v21, v3

    const/16 v3, 0x112

    invoke-direct {v0, v10, v3, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0xb

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v10, "SamplesPerPixel"

    move/from16 v22, v3

    const/16 v3, 0x115

    invoke-direct {v0, v10, v3, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0xc

    aput-object v0, v4, v3

    new-instance v23, Lwnk;

    const/16 v27, 0x4

    const/16 v28, 0x0

    const-string v24, "RowsPerStrip"

    const/16 v25, 0x116

    const/16 v26, 0x3

    invoke-direct/range {v23 .. v28}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v0, 0xd

    aput-object v23, v4, v0

    new-instance v23, Lwnk;

    const-string v24, "StripByteCounts"

    const/16 v25, 0x117

    invoke-direct/range {v23 .. v28}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v23, v4, v18

    new-instance v10, Lwnk;

    move/from16 v23, v0

    const-string v0, "XResolution"

    move/from16 v24, v3

    const/16 v3, 0x11a

    invoke-direct {v10, v0, v3, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v0, 0xf

    aput-object v10, v4, v0

    new-instance v3, Lwnk;

    const-string v10, "YResolution"

    move/from16 v25, v0

    const/16 v0, 0x11b

    invoke-direct {v3, v10, v0, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v0, 0x10

    aput-object v3, v4, v0

    new-instance v3, Lwnk;

    const-string v10, "PlanarConfiguration"

    move/from16 v26, v0

    const/16 v0, 0x11c

    invoke-direct {v3, v10, v0, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v0, 0x11

    aput-object v3, v4, v0

    new-instance v3, Lwnk;

    const-string v10, "ResolutionUnit"

    move/from16 v27, v0

    const/16 v0, 0x128

    invoke-direct {v3, v10, v0, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v0, 0x12

    aput-object v3, v4, v0

    new-instance v3, Lwnk;

    const-string v10, "TransferFunction"

    move/from16 v28, v0

    const/16 v0, 0x12d

    invoke-direct {v3, v10, v0, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v0, 0x13

    aput-object v3, v4, v0

    new-instance v0, Lwnk;

    const-string v3, "Software"

    const/16 v10, 0x131

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x14

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "DateTime"

    const/16 v10, 0x132

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x15

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "Artist"

    const/16 v10, 0x13b

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x16

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "WhitePoint"

    const/16 v10, 0x13e

    invoke-direct {v0, v3, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x17

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v10, "PrimaryChromaticities"

    const/16 v3, 0x13f

    invoke-direct {v0, v10, v3, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x18

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "SubIFDPointer"

    const/16 v10, 0x14a

    invoke-direct {v0, v3, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x19

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "JPEGInterchangeFormat"

    const/16 v10, 0x201

    invoke-direct {v0, v3, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1a

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v10, "JPEGInterchangeFormatLength"

    move/from16 v30, v3

    const/16 v3, 0x202

    invoke-direct {v0, v10, v3, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1b

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "YCbCrCoefficients"

    const/16 v10, 0x211

    invoke-direct {v0, v3, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1c

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "YCbCrSubSampling"

    const/16 v10, 0x212

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1d

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "YCbCrPositioning"

    const/16 v10, 0x213

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1e

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "ReferenceBlackWhite"

    const/16 v10, 0x214

    invoke-direct {v0, v3, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1f

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "Copyright"

    const v10, 0x8298

    invoke-direct {v0, v3, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x20

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "ExifIFDPointer"

    const v10, 0x8769

    invoke-direct {v0, v3, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x21

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "GPSInfoIFDPointer"

    const v10, 0x8825

    invoke-direct {v0, v3, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x22

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "SensorTopBorder"

    invoke-direct {v0, v3, v2, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x23

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "SensorLeftBorder"

    invoke-direct {v0, v3, v14, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x24

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "SensorBottomBorder"

    invoke-direct {v0, v3, v5, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x25

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "SensorRightBorder"

    invoke-direct {v0, v3, v12, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x26

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "ISO"

    const/16 v10, 0x17

    invoke-direct {v0, v3, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x27

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "JpgFromRaw"

    const/16 v10, 0x2e

    invoke-direct {v0, v3, v10, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x28

    aput-object v0, v4, v3

    new-instance v0, Lwnk;

    const-string v3, "Xmp"

    const/16 v10, 0x2bc

    move/from16 v31, v5

    move/from16 v5, v20

    invoke-direct {v0, v3, v10, v5}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x29

    aput-object v0, v4, v3

    sput-object v4, Lbyp;->Q:[Lwnk;

    const/16 v0, 0x4a

    new-array v0, v0, [Lwnk;

    new-instance v3, Lwnk;

    const-string v5, "ExposureTime"

    const v10, 0x829a

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v16

    new-instance v3, Lwnk;

    const-string v5, "FNumber"

    const v10, 0x829d

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v20, 0x1

    aput-object v3, v0, v20

    new-instance v3, Lwnk;

    const-string v5, "ExposureProgram"

    const v10, 0x8822

    invoke-direct {v3, v5, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v8

    new-instance v3, Lwnk;

    const-string v5, "SpectralSensitivity"

    const v10, 0x8824

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v6

    new-instance v3, Lwnk;

    const-string v5, "PhotographicSensitivity"

    const v10, 0x8827

    invoke-direct {v3, v5, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v2

    new-instance v3, Lwnk;

    const-string v5, "OECF"

    const v10, 0x8828

    invoke-direct {v3, v5, v10, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v14

    new-instance v3, Lwnk;

    const-string v5, "SensitivityType"

    const v10, 0x8830

    invoke-direct {v3, v5, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v31

    new-instance v3, Lwnk;

    const-string v5, "StandardOutputSensitivity"

    const v10, 0x8831

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v12

    new-instance v3, Lwnk;

    const-string v5, "RecommendedExposureIndex"

    const v10, 0x8832

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v19

    new-instance v3, Lwnk;

    const-string v5, "ISOSpeed"

    const v10, 0x8833

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v21

    new-instance v3, Lwnk;

    const-string v5, "ISOSpeedLatitudeyyy"

    const v10, 0x8834

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v17

    new-instance v3, Lwnk;

    const-string v5, "ISOSpeedLatitudezzz"

    const v10, 0x8835

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v22

    new-instance v3, Lwnk;

    const-string v5, "ExifVersion"

    const v10, 0x9000

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v24

    new-instance v3, Lwnk;

    const-string v5, "DateTimeOriginal"

    const v10, 0x9003

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v23

    new-instance v3, Lwnk;

    const-string v5, "DateTimeDigitized"

    const v10, 0x9004

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v18

    new-instance v3, Lwnk;

    const-string v5, "OffsetTime"

    const v10, 0x9010

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v25

    new-instance v3, Lwnk;

    const-string v5, "OffsetTimeOriginal"

    const v10, 0x9011

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v26

    new-instance v3, Lwnk;

    const-string v5, "OffsetTimeDigitized"

    const v10, 0x9012

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v27

    new-instance v3, Lwnk;

    const-string v5, "ComponentsConfiguration"

    const v10, 0x9101

    invoke-direct {v3, v5, v10, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v0, v28

    new-instance v3, Lwnk;

    const-string v5, "CompressedBitsPerPixel"

    const v10, 0x9102

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x13

    aput-object v3, v0, v5

    new-instance v3, Lwnk;

    const-string v5, "ShutterSpeedValue"

    const v10, 0x9201

    move/from16 v2, v17

    invoke-direct {v3, v5, v10, v2}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v2, 0x14

    aput-object v3, v0, v2

    new-instance v2, Lwnk;

    const-string v3, "ApertureValue"

    const v5, 0x9202

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x15

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "BrightnessValue"

    const v5, 0x9203

    const/16 v10, 0xa

    invoke-direct {v2, v3, v5, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x16

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "ExposureBiasValue"

    const v5, 0x9204

    invoke-direct {v2, v3, v5, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v29, 0x17

    aput-object v2, v0, v29

    new-instance v2, Lwnk;

    const-string v3, "MaxApertureValue"

    const v5, 0x9205

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x18

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubjectDistance"

    const v5, 0x9206

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x19

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "MeteringMode"

    const v5, 0x9207

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v2, v0, v30

    new-instance v2, Lwnk;

    const-string v3, "LightSource"

    const v5, 0x9208

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1b

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "Flash"

    const v5, 0x9209

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1c

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FocalLength"

    const v5, 0x920a

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1d

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubjectArea"

    const v5, 0x9214

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1e

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "MakerNote"

    const v5, 0x927c

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x1f

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "UserComment"

    const v5, 0x9286

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x20

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubSecTime"

    const v5, 0x9290

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x21

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubSecTimeOriginal"

    const v5, 0x9291

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x22

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubSecTimeDigitized"

    const v5, 0x9292

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x23

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FlashpixVersion"

    const v5, 0xa000

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x24

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "ColorSpace"

    const v5, 0xa001

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x25

    aput-object v2, v0, v3

    new-instance v33, Lwnk;

    const/16 v37, 0x4

    const/16 v38, 0x0

    const-string v34, "PixelXDimension"

    const v35, 0xa002

    const/16 v36, 0x3

    invoke-direct/range {v33 .. v38}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v2, 0x26

    aput-object v33, v0, v2

    new-instance v33, Lwnk;

    const-string v34, "PixelYDimension"

    const v35, 0xa003

    invoke-direct/range {v33 .. v38}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v2, 0x27

    aput-object v33, v0, v2

    new-instance v2, Lwnk;

    const-string v3, "RelatedSoundFile"

    const v5, 0xa004

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x28

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "InteroperabilityIFDPointer"

    const v5, 0xa005

    const/4 v10, 0x4

    invoke-direct {v2, v3, v5, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x29

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FlashEnergy"

    const v5, 0xa20b

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2a

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SpatialFrequencyResponse"

    const v5, 0xa20c

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2b

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FocalPlaneXResolution"

    const v5, 0xa20e

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2c

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FocalPlaneYResolution"

    const v5, 0xa20f

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2d

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FocalPlaneResolutionUnit"

    const v5, 0xa210

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2e

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubjectLocation"

    const v5, 0xa214

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x2f

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "ExposureIndex"

    const v5, 0xa215

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x30

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SensingMethod"

    const v5, 0xa217

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x31

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FileSource"

    const v5, 0xa300

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x32

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SceneType"

    const v5, 0xa301

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x33

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "CFAPattern"

    const v5, 0xa302

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x34

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "CustomRendered"

    const v5, 0xa401

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x35

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "ExposureMode"

    const v5, 0xa402

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x36

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "WhiteBalance"

    const v5, 0xa403

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x37

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "DigitalZoomRatio"

    const v5, 0xa404

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x38

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "FocalLengthIn35mmFilm"

    const v5, 0xa405

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x39

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SceneCaptureType"

    const v5, 0xa406

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3a

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "GainControl"

    const v5, 0xa407

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3b

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "Contrast"

    const v5, 0xa408

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3c

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "Saturation"

    const v5, 0xa409

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3d

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "Sharpness"

    const v5, 0xa40a

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3e

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "DeviceSettingDescription"

    const v5, 0xa40b

    invoke-direct {v2, v3, v5, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x3f

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "SubjectDistanceRange"

    const v5, 0xa40c

    invoke-direct {v2, v3, v5, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x40

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "ImageUniqueID"

    const v5, 0xa420

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x41

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "CameraOwnerName"

    const v5, 0xa430

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x42

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "BodySerialNumber"

    const v5, 0xa431

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x43

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "LensSpecification"

    const v5, 0xa432

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x44

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "LensMake"

    const v5, 0xa433

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x45

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "LensModel"

    const v5, 0xa434

    invoke-direct {v2, v3, v5, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x46

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "Gamma"

    const v5, 0xa500

    invoke-direct {v2, v3, v5, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x47

    aput-object v2, v0, v3

    new-instance v2, Lwnk;

    const-string v3, "DNGVersion"

    const v5, 0xc612

    const/4 v10, 0x1

    invoke-direct {v2, v3, v5, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v3, 0x48

    aput-object v2, v0, v3

    new-instance v33, Lwnk;

    const-string v34, "DefaultCropSize"

    const v35, 0xc620

    invoke-direct/range {v33 .. v38}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v2, 0x49

    aput-object v33, v0, v2

    sput-object v0, Lbyp;->R:[Lwnk;

    const/16 v2, 0x20

    new-array v2, v2, [Lwnk;

    new-instance v3, Lwnk;

    const-string v5, "GPSVersionID"

    move/from16 v12, v16

    const/4 v10, 0x1

    invoke-direct {v3, v5, v12, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v12

    new-instance v3, Lwnk;

    const-string v5, "GPSLatitudeRef"

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v34, Lwnk;

    const/16 v38, 0xa

    const/16 v39, 0x0

    const-string v35, "GPSLatitude"

    const/16 v36, 0x2

    const/16 v37, 0x5

    invoke-direct/range {v34 .. v39}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v34, v2, v8

    new-instance v3, Lwnk;

    const-string v5, "GPSLongitudeRef"

    invoke-direct {v3, v5, v6, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v6

    new-instance v34, Lwnk;

    const-string v35, "GPSLongitude"

    const/16 v36, 0x4

    invoke-direct/range {v34 .. v39}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v32, 0x4

    aput-object v34, v2, v32

    new-instance v3, Lwnk;

    const-string v5, "GPSAltitudeRef"

    const/4 v10, 0x1

    invoke-direct {v3, v5, v14, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v14

    new-instance v3, Lwnk;

    const-string v5, "GPSAltitude"

    move/from16 v10, v31

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSTimeStamp"

    const/4 v10, 0x7

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSSatellites"

    move/from16 v10, v19

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSStatus"

    move/from16 v10, v21

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSMeasureMode"

    const/16 v10, 0xa

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSDOP"

    move/from16 v10, v22

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSSpeedRef"

    move/from16 v10, v24

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSSpeed"

    move/from16 v10, v23

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSTrackRef"

    move/from16 v10, v18

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSTrack"

    move/from16 v10, v25

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSImgDirectionRef"

    move/from16 v10, v26

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSImgDirection"

    move/from16 v10, v27

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSMapDatum"

    move/from16 v10, v28

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSDestLatitudeRef"

    const/16 v10, 0x13

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x13

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestLatitude"

    const/16 v10, 0x14

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x14

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestLongitudeRef"

    const/16 v10, 0x15

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x15

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestLongitude"

    const/16 v10, 0x16

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x16

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestBearingRef"

    const/16 v10, 0x17

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSDestBearing"

    const/16 v10, 0x18

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x18

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestDistanceRef"

    const/16 v10, 0x19

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x19

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDestDistance"

    move/from16 v10, v30

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v3, v2, v10

    new-instance v3, Lwnk;

    const-string v5, "GPSProcessingMethod"

    const/16 v10, 0x1b

    const/4 v12, 0x7

    invoke-direct {v3, v5, v10, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x1b

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSAreaInformation"

    const/16 v10, 0x1c

    invoke-direct {v3, v5, v10, v12}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x1c

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDateStamp"

    const/16 v10, 0x1d

    invoke-direct {v3, v5, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x1d

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSDifferential"

    const/16 v10, 0x1e

    invoke-direct {v3, v5, v10, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x1e

    aput-object v3, v2, v5

    new-instance v3, Lwnk;

    const-string v5, "GPSHPositioningError"

    const/16 v10, 0x1f

    invoke-direct {v3, v5, v10, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v5, 0x1f

    aput-object v3, v2, v5

    sput-object v2, Lbyp;->S:[Lwnk;

    const/4 v10, 0x1

    new-array v3, v10, [Lwnk;

    new-instance v5, Lwnk;

    const-string v12, "InteroperabilityIndex"

    invoke-direct {v5, v12, v10, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v16, 0x0

    aput-object v5, v3, v16

    sput-object v3, Lbyp;->T:[Lwnk;

    const/16 v5, 0x25

    new-array v5, v5, [Lwnk;

    new-instance v10, Lwnk;

    const-string v12, "NewSubfileType"

    move/from16 v34, v14

    const/16 v14, 0xfe

    move/from16 v35, v8

    const/4 v8, 0x4

    invoke-direct {v10, v12, v14, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v10, v5, v16

    new-instance v10, Lwnk;

    const-string v12, "SubfileType"

    const/16 v14, 0xff

    invoke-direct {v10, v12, v14, v8}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v20, 0x1

    aput-object v10, v5, v20

    new-instance v36, Lwnk;

    const/16 v40, 0x4

    const/16 v41, 0x0

    const-string v37, "ThumbnailImageWidth"

    const/16 v38, 0x100

    const/16 v39, 0x3

    invoke-direct/range {v36 .. v41}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v36, v5, v35

    new-instance v36, Lwnk;

    const-string v37, "ThumbnailImageLength"

    const/16 v38, 0x101

    invoke-direct/range {v36 .. v41}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    aput-object v36, v5, v6

    new-instance v8, Lwnk;

    const-string v10, "BitsPerSample"

    const/16 v12, 0x102

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v32, 0x4

    aput-object v8, v5, v32

    new-instance v8, Lwnk;

    const-string v10, "Compression"

    const/16 v12, 0x103

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v8, v5, v34

    new-instance v8, Lwnk;

    const-string v10, "PhotometricInterpretation"

    const/16 v12, 0x106

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v31, 0x6

    aput-object v8, v5, v31

    new-instance v8, Lwnk;

    const-string v10, "ImageDescription"

    const/16 v12, 0x10e

    move/from16 v14, v35

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v33, 0x7

    aput-object v8, v5, v33

    new-instance v8, Lwnk;

    const-string v10, "Make"

    const/16 v12, 0x10f

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v19, 0x8

    aput-object v8, v5, v19

    new-instance v8, Lwnk;

    const-string v10, "Model"

    const/16 v12, 0x110

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v21, 0x9

    aput-object v8, v5, v21

    new-instance v36, Lwnk;

    const-string v37, "StripOffsets"

    const/16 v38, 0x111

    invoke-direct/range {v36 .. v41}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v17, 0xa

    aput-object v36, v5, v17

    new-instance v8, Lwnk;

    const-string v10, "ThumbnailOrientation"

    const/16 v12, 0x112

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v22, 0xb

    aput-object v8, v5, v22

    new-instance v8, Lwnk;

    const-string v10, "SamplesPerPixel"

    const/16 v12, 0x115

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v24, 0xc

    aput-object v8, v5, v24

    new-instance v36, Lwnk;

    const-string v37, "RowsPerStrip"

    const/16 v38, 0x116

    invoke-direct/range {v36 .. v41}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v23, 0xd

    aput-object v36, v5, v23

    new-instance v36, Lwnk;

    const-string v37, "StripByteCounts"

    const/16 v38, 0x117

    invoke-direct/range {v36 .. v41}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v18, 0xe

    aput-object v36, v5, v18

    new-instance v8, Lwnk;

    const-string v10, "XResolution"

    const/16 v12, 0x11a

    move/from16 v14, v34

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v25, 0xf

    aput-object v8, v5, v25

    new-instance v8, Lwnk;

    const-string v10, "YResolution"

    const/16 v12, 0x11b

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v26, 0x10

    aput-object v8, v5, v26

    new-instance v8, Lwnk;

    const-string v10, "PlanarConfiguration"

    const/16 v12, 0x11c

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v27, 0x11

    aput-object v8, v5, v27

    new-instance v8, Lwnk;

    const-string v10, "ResolutionUnit"

    const/16 v12, 0x128

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v28, 0x12

    aput-object v8, v5, v28

    new-instance v8, Lwnk;

    const-string v10, "TransferFunction"

    const/16 v12, 0x12d

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x13

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "Software"

    const/16 v12, 0x131

    const/4 v14, 0x2

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x14

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "DateTime"

    const/16 v12, 0x132

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x15

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "Artist"

    const/16 v12, 0x13b

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x16

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "WhitePoint"

    const/16 v12, 0x13e

    const/4 v14, 0x5

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v29, 0x17

    aput-object v8, v5, v29

    new-instance v8, Lwnk;

    const-string v10, "PrimaryChromaticities"

    const/16 v12, 0x13f

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x18

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "SubIFDPointer"

    const/16 v12, 0x14a

    const/4 v14, 0x4

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x19

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "JPEGInterchangeFormat"

    const/16 v12, 0x201

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v30, 0x1a

    aput-object v8, v5, v30

    new-instance v8, Lwnk;

    const-string v10, "JPEGInterchangeFormatLength"

    const/16 v12, 0x202

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x1b

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "YCbCrCoefficients"

    const/16 v12, 0x211

    const/4 v14, 0x5

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x1c

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "YCbCrSubSampling"

    const/16 v12, 0x212

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x1d

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "YCbCrPositioning"

    const/16 v12, 0x213

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x1e

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "ReferenceBlackWhite"

    const/16 v12, 0x214

    const/4 v14, 0x5

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x1f

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "Copyright"

    const v12, 0x8298

    const/4 v14, 0x2

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x20

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "ExifIFDPointer"

    const v12, 0x8769

    const/4 v14, 0x4

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x21

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "GPSInfoIFDPointer"

    const v12, 0x8825

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x22

    aput-object v8, v5, v10

    new-instance v8, Lwnk;

    const-string v10, "DNGVersion"

    const v12, 0xc612

    const/4 v14, 0x1

    invoke-direct {v8, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v10, 0x23

    aput-object v8, v5, v10

    new-instance v22, Lwnk;

    const/16 v26, 0x4

    const/16 v27, 0x0

    const-string v23, "DefaultCropSize"

    const v24, 0xc620

    const/16 v25, 0x3

    invoke-direct/range {v22 .. v27}, Lwnk;-><init>(Ljava/lang/String;III[B)V

    const/16 v8, 0x24

    aput-object v22, v5, v8

    sput-object v5, Lbyp;->U:[Lwnk;

    new-instance v8, Lwnk;

    const-string v10, "StripOffsets"

    const/16 v12, 0x111

    invoke-direct {v8, v10, v12, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    sput-object v8, Lbyp;->V:Lwnk;

    new-array v8, v6, [Lwnk;

    new-instance v10, Lwnk;

    const-string v12, "ThumbnailImage"

    const/16 v14, 0x100

    const/4 v6, 0x7

    invoke-direct {v10, v12, v14, v6}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v16, 0x0

    aput-object v10, v8, v16

    new-instance v6, Lwnk;

    const-string v10, "CameraSettingsIFDPointer"

    const/16 v12, 0x2020

    const/4 v14, 0x4

    invoke-direct {v6, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v20, 0x1

    aput-object v6, v8, v20

    new-instance v6, Lwnk;

    const-string v10, "ImageProcessingIFDPointer"

    const/16 v12, 0x2040

    invoke-direct {v6, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/4 v10, 0x2

    aput-object v6, v8, v10

    sput-object v8, Lbyp;->W:[Lwnk;

    new-array v6, v10, [Lwnk;

    new-instance v10, Lwnk;

    const-string v12, "PreviewImageStart"

    move-object/from16 v22, v0

    const/16 v0, 0x101

    invoke-direct {v10, v12, v0, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v16, 0x0

    aput-object v10, v6, v16

    new-instance v0, Lwnk;

    const-string v10, "PreviewImageLength"

    const/16 v12, 0x102

    invoke-direct {v0, v10, v12, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/4 v10, 0x1

    aput-object v0, v6, v10

    sput-object v6, Lbyp;->X:[Lwnk;

    new-array v0, v10, [Lwnk;

    new-instance v12, Lwnk;

    const-string v14, "AspectFrame"

    const/16 v10, 0x1113

    move-object/from16 v23, v0

    const/4 v0, 0x3

    invoke-direct {v12, v14, v10, v0}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v16, 0x0

    aput-object v12, v23, v16

    sput-object v23, Lbyp;->Y:[Lwnk;

    const/4 v10, 0x1

    new-array v12, v10, [Lwnk;

    new-instance v14, Lwnk;

    move/from16 v20, v10

    const-string v10, "ColorSpace"

    move-object/from16 v18, v2

    const/16 v2, 0x37

    invoke-direct {v14, v10, v2, v0}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v14, v12, v16

    sput-object v12, Lbyp;->Z:[Lwnk;

    const/16 v10, 0xa

    new-array v2, v10, [[Lwnk;

    aput-object v4, v2, v16

    aput-object v22, v2, v20

    const/16 v35, 0x2

    aput-object v18, v2, v35

    aput-object v3, v2, v0

    const/4 v14, 0x4

    aput-object v5, v2, v14

    const/16 v34, 0x5

    aput-object v4, v2, v34

    const/4 v10, 0x6

    aput-object v8, v2, v10

    const/16 v33, 0x7

    aput-object v6, v2, v33

    const/16 v19, 0x8

    aput-object v23, v2, v19

    const/16 v21, 0x9

    aput-object v12, v2, v21

    sput-object v2, Lbyp;->aa:[[Lwnk;

    new-array v0, v10, [Lwnk;

    new-instance v2, Lwnk;

    const-string v3, "SubIFDPointer"

    const/16 v4, 0x14a

    invoke-direct {v2, v3, v4, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v16, 0x0

    aput-object v2, v0, v16

    new-instance v2, Lwnk;

    const-string v3, "ExifIFDPointer"

    const v4, 0x8769

    invoke-direct {v2, v3, v4, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v20, 0x1

    aput-object v2, v0, v20

    new-instance v2, Lwnk;

    const-string v3, "GPSInfoIFDPointer"

    const v4, 0x8825

    invoke-direct {v2, v3, v4, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v35, 0x2

    aput-object v2, v0, v35

    new-instance v2, Lwnk;

    const-string v3, "InteroperabilityIFDPointer"

    const v4, 0xa005

    invoke-direct {v2, v3, v4, v14}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v18, 0x3

    aput-object v2, v0, v18

    new-instance v2, Lwnk;

    const-string v3, "CameraSettingsIFDPointer"

    const/16 v4, 0x2020

    const/4 v10, 0x1

    invoke-direct {v2, v3, v4, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    aput-object v2, v0, v14

    new-instance v2, Lwnk;

    const-string v3, "ImageProcessingIFDPointer"

    const/16 v4, 0x2040

    invoke-direct {v2, v3, v4, v10}, Lwnk;-><init>(Ljava/lang/String;II)V

    const/16 v34, 0x5

    aput-object v2, v0, v34

    sput-object v0, Lbyp;->ab:[Lwnk;

    const/16 v10, 0xa

    .line 20
    new-array v0, v10, [Ljava/util/HashMap;

    sput-object v0, Lbyp;->C:[Ljava/util/HashMap;

    new-array v0, v10, [Ljava/util/HashMap;

    sput-object v0, Lbyp;->D:[Ljava/util/HashMap;

    new-instance v0, Ljava/util/HashSet;

    const-string v2, "ExposureTime"

    const-string v3, "SubjectDistance"

    const-string v4, "FNumber"

    const-string v5, "DigitalZoomRatio"

    filled-new-array {v4, v5, v2, v3}, [Ljava/lang/String;

    move-result-object v2

    .line 21
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v2

    invoke-direct {v0, v2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 22
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    move-result-object v0

    sput-object v0, Lbyp;->E:Ljava/util/Set;

    new-instance v0, Ljava/util/HashMap;

    .line 23
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, Lbyp;->F:Ljava/util/HashMap;

    const-string v0, "US-ASCII"

    .line 24
    invoke-static {v0}, Ljava/nio/charset/Charset;->forName(Ljava/lang/String;)Ljava/nio/charset/Charset;

    move-result-object v0

    sput-object v0, Lbyp;->i:Ljava/nio/charset/Charset;

    const-string v2, "Exif\u0000\u0000"

    .line 25
    invoke-virtual {v2, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v2

    sput-object v2, Lbyp;->j:[B

    const-string v2, "http://ns.adobe.com/xap/1.0/\u0000"

    .line 26
    invoke-virtual {v2, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v0

    sput-object v0, Lbyp;->k:[B

    const/4 v12, 0x0

    :goto_0
    sget-object v0, Lbyp;->aa:[[Lwnk;

    .line 27
    array-length v2, v0

    const/16 v10, 0xa

    if-ge v12, v10, :cond_1

    new-instance v2, Ljava/util/HashMap;

    .line 28
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    sget-object v3, Lbyp;->C:[Ljava/util/HashMap;

    aput-object v2, v3, v12

    new-instance v2, Ljava/util/HashMap;

    .line 29
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    sget-object v3, Lbyp;->D:[Ljava/util/HashMap;

    aput-object v2, v3, v12

    .line 30
    aget-object v0, v0, v12

    array-length v2, v0

    const/4 v3, 0x0

    :goto_1
    if-ge v3, v2, :cond_0

    aget-object v4, v0, v3

    sget-object v5, Lbyp;->C:[Ljava/util/HashMap;

    .line 31
    aget-object v5, v5, v12

    iget v6, v4, Lwnk;->b:I

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-virtual {v5, v6, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    sget-object v5, Lbyp;->D:[Ljava/util/HashMap;

    .line 32
    aget-object v5, v5, v12

    iget-object v6, v4, Lwnk;->d:Ljava/lang/Object;

    invoke-virtual {v5, v6, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    :cond_0
    add-int/lit8 v12, v12, 0x1

    goto :goto_0

    :cond_1
    sget-object v0, Lbyp;->ab:[Lwnk;

    const/16 v16, 0x0

    .line 33
    aget-object v2, v0, v16

    iget v2, v2, Lwnk;->b:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    sget-object v3, Lbyp;->F:Ljava/util/HashMap;

    invoke-virtual {v3, v2, v15}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v20, 0x1

    .line 34
    aget-object v2, v0, v20

    iget v2, v2, Lwnk;->b:I

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    invoke-virtual {v3, v2, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v35, 0x2

    .line 35
    aget-object v1, v0, v35

    iget v1, v1, Lwnk;->b:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-virtual {v3, v1, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v18, 0x3

    .line 36
    aget-object v1, v0, v18

    iget v1, v1, Lwnk;->b:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-virtual {v3, v1, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v32, 0x4

    .line 37
    aget-object v1, v0, v32

    iget v1, v1, Lwnk;->b:I

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-virtual {v3, v1, v13}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/16 v34, 0x5

    .line 38
    aget-object v0, v0, v34

    iget v0, v0, Lwnk;->b:I

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    invoke-virtual {v3, v0, v11}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, ".*[1-9].*"

    .line 39
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    const-string v0, "^(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 40
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbyp;->G:Ljava/util/regex/Pattern;

    const-string v0, "^(\\d{4}):(\\d{2}):(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 41
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbyp;->H:Ljava/util/regex/Pattern;

    const-string v0, "^(\\d{4})-(\\d{2})-(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 42
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbyp;->I:Ljava/util/regex/Pattern;

    return-void

    nop

    :array_0
    .array-data 1
        -0x1t
        -0x28t
        -0x1t
    .end array-data

    :array_1
    .array-data 1
        0x66t
        0x74t
        0x79t
        0x70t
    .end array-data

    :array_2
    .array-data 1
        0x6dt
        0x69t
        0x66t
        0x31t
    .end array-data

    :array_3
    .array-data 1
        0x68t
        0x65t
        0x69t
        0x63t
    .end array-data

    :array_4
    .array-data 1
        0x61t
        0x76t
        0x69t
        0x66t
    .end array-data

    :array_5
    .array-data 1
        0x61t
        0x76t
        0x69t
        0x73t
    .end array-data

    :array_6
    .array-data 1
        0x4ft
        0x4ct
        0x59t
        0x4dt
        0x50t
        0x0t
    .end array-data

    nop

    :array_7
    .array-data 1
        0x4ft
        0x4ct
        0x59t
        0x4dt
        0x50t
        0x55t
        0x53t
        0x0t
        0x49t
        0x49t
    .end array-data

    nop

    :array_8
    .array-data 1
        -0x77t
        0x50t
        0x4et
        0x47t
        0xdt
        0xat
        0x1at
        0xat
    .end array-data

    :array_9
    .array-data 1
        0x52t
        0x49t
        0x46t
        0x46t
    .end array-data

    :array_a
    .array-data 1
        0x57t
        0x45t
        0x42t
        0x50t
    .end array-data

    :array_b
    .array-data 1
        0x45t
        0x58t
        0x49t
        0x46t
    .end array-data

    :array_c
    .array-data 4
        0x0
        0x1
        0x1
        0x2
        0x4
        0x8
        0x1
        0x1
        0x2
        0x4
        0x8
        0x4
        0x8
        0x1
    .end array-data

    :array_d
    .array-data 1
        0x41t
        0x53t
        0x43t
        0x49t
        0x49t
        0x0t
        0x0t
        0x0t
    .end array-data
.end method

.method public constructor <init>(Ljava/io/InputStream;)V
    .locals 3

    .line 78
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbyp;->aa:[[Lwnk;

    array-length v0, v0

    const/16 v0, 0xa

    new-array v1, v0, [Ljava/util/HashMap;

    iput-object v1, p0, Lbyp;->K:[Ljava/util/HashMap;

    new-instance v1, Ljava/util/HashSet;

    .line 79
    invoke-direct {v1, v0}, Ljava/util/HashSet;-><init>(I)V

    iput-object v1, p0, Lbyp;->L:Ljava/util/Set;

    sget-object v0, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    iput-object v0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    const/4 v0, 0x0

    iput-object v0, p0, Lbyp;->l:Ljava/lang/String;

    .line 80
    instance-of v1, p1, Landroid/content/res/AssetManager$AssetInputStream;

    if-eqz v1, :cond_0

    .line 81
    move-object v1, p1

    check-cast v1, Landroid/content/res/AssetManager$AssetInputStream;

    iput-object v1, p0, Lbyp;->J:Landroid/content/res/AssetManager$AssetInputStream;

    iput-object v0, p0, Lbyp;->m:Ljava/io/FileDescriptor;

    goto :goto_1

    .line 82
    :cond_0
    instance-of v1, p1, Ljava/io/FileInputStream;

    if-eqz v1, :cond_1

    move-object v1, p1

    check-cast v1, Ljava/io/FileInputStream;

    .line 83
    invoke-virtual {v1}, Ljava/io/FileInputStream;->getFD()Ljava/io/FileDescriptor;

    move-result-object v2

    invoke-static {v2}, Lbyp;->v(Ljava/io/FileDescriptor;)Z

    move-result v2

    if-eqz v2, :cond_1

    iput-object v0, p0, Lbyp;->J:Landroid/content/res/AssetManager$AssetInputStream;

    .line 84
    invoke-virtual {v1}, Ljava/io/FileInputStream;->getFD()Ljava/io/FileDescriptor;

    move-result-object v0

    goto :goto_0

    :cond_1
    iput-object v0, p0, Lbyp;->J:Landroid/content/res/AssetManager$AssetInputStream;

    :goto_0
    iput-object v0, p0, Lbyp;->m:Ljava/io/FileDescriptor;

    .line 85
    :goto_1
    invoke-direct {p0, p1}, Lbyp;->o(Ljava/io/InputStream;)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lbyp;->aa:[[Lwnk;

    .line 5
    .line 6
    array-length v0, v0

    .line 7
    const/16 v0, 0xa

    .line 8
    .line 9
    new-array v1, v0, [Ljava/util/HashMap;

    .line 10
    .line 11
    iput-object v1, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 12
    .line 13
    new-instance v1, Ljava/util/HashSet;

    .line 14
    .line 15
    invoke-direct {v1, v0}, Ljava/util/HashSet;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lbyp;->L:Ljava/util/Set;

    .line 19
    .line 20
    sget-object v0, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 21
    .line 22
    iput-object v0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lbyp;->J:Landroid/content/res/AssetManager$AssetInputStream;

    .line 28
    .line 29
    iput-object p1, p0, Lbyp;->l:Ljava/lang/String;

    .line 30
    .line 31
    :try_start_0
    new-instance v1, Ljava/io/FileInputStream;

    .line 32
    .line 33
    invoke-direct {v1, p1}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 34
    .line 35
    .line 36
    :try_start_1
    invoke-virtual {v1}, Ljava/io/FileInputStream;->getFD()Ljava/io/FileDescriptor;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-static {p1}, Lbyp;->v(Ljava/io/FileDescriptor;)Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/io/FileInputStream;->getFD()Ljava/io/FileDescriptor;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iput-object p1, p0, Lbyp;->m:Ljava/io/FileDescriptor;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iput-object v0, p0, Lbyp;->m:Ljava/io/FileDescriptor;

    .line 54
    .line 55
    :goto_0
    invoke-direct {p0, v1}, Lbyp;->o(Ljava/io/InputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    .line 57
    .line 58
    invoke-static {v1}, Lrfl;->W(Ljava/io/Closeable;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    move-object v0, v1

    .line 64
    goto :goto_1

    .line 65
    :catchall_1
    move-exception p0

    .line 66
    :goto_1
    invoke-static {v0}, Lrfl;->W(Ljava/io/Closeable;)V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 71
    .line 72
    const-string p1, "filename cannot be null"

    .line 73
    .line 74
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw p0
.end method

.method private static final A([B)I
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    :try_start_0
    new-instance v2, Lbym;

    .line 4
    .line 5
    invoke-direct {v2, p0}, Lbym;-><init>([B)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 6
    .line 7
    .line 8
    :try_start_1
    invoke-virtual {v2}, Lbym;->readInt()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    int-to-long v3, p0

    .line 13
    const/4 p0, 0x4

    .line 14
    new-array v0, p0, [B

    .line 15
    .line 16
    invoke-virtual {v2, v0}, Lbym;->readFully([B)V

    .line 17
    .line 18
    .line 19
    sget-object v5, Lbyp;->s:[B

    .line 20
    .line 21
    invoke-static {v0, v5}, Ljava/util/Arrays;->equals([B[B)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_8

    .line 26
    .line 27
    const-wide/16 v5, 0x1

    .line 28
    .line 29
    cmp-long v0, v3, v5

    .line 30
    .line 31
    const-wide/16 v7, 0x8

    .line 32
    .line 33
    if-nez v0, :cond_0

    .line 34
    .line 35
    invoke-virtual {v2}, Lbym;->readLong()J

    .line 36
    .line 37
    .line 38
    move-result-wide v3

    .line 39
    const-wide/16 v9, 0x10

    .line 40
    .line 41
    cmp-long v0, v3, v9

    .line 42
    .line 43
    if-ltz v0, :cond_8

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    move-wide v9, v7

    .line 47
    :goto_0
    const-wide/16 v11, 0x1388

    .line 48
    .line 49
    cmp-long v0, v3, v11

    .line 50
    .line 51
    if-lez v0, :cond_1

    .line 52
    .line 53
    move-wide v3, v11

    .line 54
    :cond_1
    sub-long/2addr v3, v9

    .line 55
    cmp-long v0, v3, v7

    .line 56
    .line 57
    if-ltz v0, :cond_8

    .line 58
    .line 59
    new-array p0, p0, [B
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    .line 61
    const-wide/16 v7, 0x0

    .line 62
    .line 63
    move v0, v1

    .line 64
    move v9, v0

    .line 65
    move v10, v9

    .line 66
    :goto_1
    const/4 v11, 0x2

    .line 67
    shr-long v11, v3, v11

    .line 68
    .line 69
    cmp-long v11, v7, v11

    .line 70
    .line 71
    if-gez v11, :cond_8

    .line 72
    .line 73
    :try_start_2
    invoke-virtual {v2, p0}, Lbym;->readFully([B)V
    :try_end_2
    .catch Ljava/io/EOFException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 74
    .line 75
    .line 76
    cmp-long v11, v7, v5

    .line 77
    .line 78
    if-eqz v11, :cond_7

    .line 79
    .line 80
    :try_start_3
    sget-object v11, Lbyp;->t:[B

    .line 81
    .line 82
    invoke-static {p0, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 83
    .line 84
    .line 85
    move-result v11

    .line 86
    const/4 v12, 0x1

    .line 87
    if-eqz v11, :cond_2

    .line 88
    .line 89
    move v0, v12

    .line 90
    goto :goto_2

    .line 91
    :cond_2
    sget-object v11, Lbyp;->u:[B

    .line 92
    .line 93
    invoke-static {p0, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 94
    .line 95
    .line 96
    move-result v11

    .line 97
    if-eqz v11, :cond_3

    .line 98
    .line 99
    move v9, v12

    .line 100
    goto :goto_2

    .line 101
    :cond_3
    sget-object v11, Lbyp;->v:[B

    .line 102
    .line 103
    invoke-static {p0, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 104
    .line 105
    .line 106
    move-result v11

    .line 107
    if-nez v11, :cond_4

    .line 108
    .line 109
    sget-object v11, Lbyp;->w:[B

    .line 110
    .line 111
    invoke-static {p0, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 112
    .line 113
    .line 114
    move-result v11
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 115
    if-eqz v11, :cond_5

    .line 116
    .line 117
    :cond_4
    move v10, v12

    .line 118
    :cond_5
    :goto_2
    if-eqz v0, :cond_7

    .line 119
    .line 120
    if-eqz v9, :cond_6

    .line 121
    .line 122
    invoke-virtual {v2}, Lbym;->close()V

    .line 123
    .line 124
    .line 125
    const/16 v1, 0xc

    .line 126
    .line 127
    goto :goto_5

    .line 128
    :cond_6
    if-eqz v10, :cond_7

    .line 129
    .line 130
    invoke-virtual {v2}, Lbym;->close()V

    .line 131
    .line 132
    .line 133
    const/16 v1, 0xf

    .line 134
    .line 135
    goto :goto_5

    .line 136
    :cond_7
    add-long/2addr v7, v5

    .line 137
    goto :goto_1

    .line 138
    :catch_0
    :cond_8
    invoke-virtual {v2}, Lbym;->close()V

    .line 139
    .line 140
    .line 141
    goto :goto_5

    .line 142
    :catchall_0
    move-exception p0

    .line 143
    move-object v0, v2

    .line 144
    goto :goto_3

    .line 145
    :catch_1
    move-object v0, v2

    .line 146
    goto :goto_4

    .line 147
    :catchall_1
    move-exception p0

    .line 148
    :goto_3
    if-eqz v0, :cond_9

    .line 149
    .line 150
    invoke-virtual {v0}, Lbym;->close()V

    .line 151
    .line 152
    .line 153
    :cond_9
    throw p0

    .line 154
    :catch_2
    :goto_4
    if-eqz v0, :cond_a

    .line 155
    .line 156
    invoke-virtual {v0}, Lbym;->close()V

    .line 157
    .line 158
    .line 159
    :cond_a
    :goto_5
    return v1
.end method

.method private static final B(Lbym;)Ljava/nio/ByteOrder;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lbym;->readShort()S

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/16 v0, 0x4949

    .line 6
    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/16 v0, 0x4d4d

    .line 10
    .line 11
    if-ne p0, v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v0, Ljava/io/IOException;

    .line 17
    .line 18
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-string v1, "Invalid byte order: "

    .line 27
    .line 28
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-direct {v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    throw v0

    .line 36
    :cond_1
    sget-object p0, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 37
    .line 38
    :goto_0
    return-object p0
.end method

.method public static a(Ljava/lang/String;Ljava/lang/String;)D
    .locals 11

    .line 1
    const-string v0, "/"

    .line 2
    .line 3
    :try_start_0
    const-string v1, ","

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const/4 v1, 0x0

    .line 11
    aget-object v3, p0, v1

    .line 12
    .line 13
    invoke-virtual {v3, v0, v2}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    aget-object v4, v3, v1

    .line 18
    .line 19
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    invoke-static {v4}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 24
    .line 25
    .line 26
    move-result-wide v4

    .line 27
    const/4 v6, 0x1

    .line 28
    aget-object v3, v3, v6

    .line 29
    .line 30
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-static {v3}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 35
    .line 36
    .line 37
    move-result-wide v7

    .line 38
    div-double/2addr v4, v7

    .line 39
    aget-object v3, p0, v6

    .line 40
    .line 41
    invoke-virtual {v3, v0, v2}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    aget-object v7, v3, v1

    .line 46
    .line 47
    invoke-virtual {v7}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-static {v7}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 52
    .line 53
    .line 54
    move-result-wide v7

    .line 55
    aget-object v3, v3, v6

    .line 56
    .line 57
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-static {v3}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 62
    .line 63
    .line 64
    move-result-wide v9

    .line 65
    div-double/2addr v7, v9

    .line 66
    const/4 v3, 0x2

    .line 67
    aget-object p0, p0, v3

    .line 68
    .line 69
    invoke-virtual {p0, v0, v2}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    aget-object v0, p0, v1

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 80
    .line 81
    .line 82
    move-result-wide v0

    .line 83
    aget-object p0, p0, v6

    .line 84
    .line 85
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 90
    .line 91
    .line 92
    move-result-wide v2

    .line 93
    div-double/2addr v0, v2

    .line 94
    const-wide/high16 v2, 0x404e000000000000L    # 60.0

    .line 95
    .line 96
    div-double/2addr v7, v2

    .line 97
    add-double/2addr v4, v7

    .line 98
    const-wide v2, 0x40ac200000000000L    # 3600.0

    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    div-double/2addr v0, v2

    .line 104
    add-double/2addr v4, v0

    .line 105
    const-string p0, "S"

    .line 106
    .line 107
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    if-nez p0, :cond_0

    .line 112
    .line 113
    const-string p0, "W"

    .line 114
    .line 115
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    if-nez p0, :cond_0

    .line 120
    .line 121
    const-string p0, "N"

    .line 122
    .line 123
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    if-nez p0, :cond_1

    .line 128
    .line 129
    const-string p0, "E"

    .line 130
    .line 131
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    if-nez p0, :cond_1

    .line 136
    .line 137
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 138
    .line 139
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 140
    .line 141
    .line 142
    throw p0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/ArrayIndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 143
    :cond_0
    neg-double v4, v4

    .line 144
    :cond_1
    return-wide v4

    .line 145
    :catch_0
    move-exception p0

    .line 146
    goto :goto_0

    .line 147
    :catch_1
    move-exception p0

    .line 148
    :goto_0
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 149
    .line 150
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/Throwable;)V

    .line 151
    .line 152
    .line 153
    throw p1
.end method

.method private static f(I)I
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/16 v0, 0x9

    .line 5
    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/16 v0, 0xf

    .line 9
    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/16 v0, 0xc

    .line 13
    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const/16 v0, 0xd

    .line 17
    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x2

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const/4 p0, 0x3

    .line 25
    :goto_0
    return p0
.end method

.method private static g(Ljava/lang/String;)Landroid/util/Pair;
    .locals 10

    .line 1
    const-string v0, ","

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    const/4 v4, 0x2

    .line 10
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object v5

    .line 14
    const/4 v6, -0x1

    .line 15
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v7

    .line 19
    if-eqz v1, :cond_7

    .line 20
    .line 21
    invoke-virtual {p0, v0, v6}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    aget-object v0, p0, v2

    .line 26
    .line 27
    invoke-static {v0}, Lbyp;->g(Ljava/lang/String;)Landroid/util/Pair;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v1, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v1, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eq v1, v4, :cond_e

    .line 40
    .line 41
    :goto_0
    array-length v1, p0

    .line 42
    if-ge v3, v1, :cond_e

    .line 43
    .line 44
    aget-object v1, p0, v3

    .line 45
    .line 46
    invoke-static {v1}, Lbyp;->g(Ljava/lang/String;)Landroid/util/Pair;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iget-object v2, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v2, Ljava/lang/Integer;

    .line 53
    .line 54
    iget-object v4, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-virtual {v2, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_0

    .line 61
    .line 62
    iget-object v2, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v2, Ljava/lang/Integer;

    .line 65
    .line 66
    iget-object v4, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-virtual {v2, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_0

    .line 73
    .line 74
    move v2, v6

    .line 75
    goto :goto_1

    .line 76
    :cond_0
    iget-object v2, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v2, Ljava/lang/Integer;

    .line 79
    .line 80
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    :goto_1
    iget-object v4, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v4, Ljava/lang/Integer;

    .line 87
    .line 88
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-eq v4, v6, :cond_2

    .line 93
    .line 94
    iget-object v4, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast v4, Ljava/lang/Integer;

    .line 97
    .line 98
    iget-object v8, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-virtual {v4, v8}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    if-nez v4, :cond_1

    .line 105
    .line 106
    iget-object v1, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v1, Ljava/lang/Integer;

    .line 109
    .line 110
    iget-object v4, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 111
    .line 112
    invoke-virtual {v1, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    if-eqz v1, :cond_2

    .line 117
    .line 118
    :cond_1
    iget-object v1, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v1, Ljava/lang/Integer;

    .line 121
    .line 122
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    goto :goto_2

    .line 127
    :cond_2
    move v1, v6

    .line 128
    :goto_2
    if-ne v2, v6, :cond_4

    .line 129
    .line 130
    if-eq v1, v6, :cond_3

    .line 131
    .line 132
    move v2, v6

    .line 133
    goto :goto_3

    .line 134
    :cond_3
    new-instance v0, Landroid/util/Pair;

    .line 135
    .line 136
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    return-object v0

    .line 140
    :cond_4
    :goto_3
    if-ne v2, v6, :cond_5

    .line 141
    .line 142
    new-instance v0, Landroid/util/Pair;

    .line 143
    .line 144
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    goto :goto_4

    .line 152
    :cond_5
    if-ne v1, v6, :cond_6

    .line 153
    .line 154
    new-instance v0, Landroid/util/Pair;

    .line 155
    .line 156
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    :cond_6
    :goto_4
    add-int/lit8 v3, v3, 0x1

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_7
    const-string v0, "/"

    .line 167
    .line 168
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    const-wide/16 v8, 0x0

    .line 173
    .line 174
    if-eqz v1, :cond_b

    .line 175
    .line 176
    invoke-virtual {p0, v0, v6}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    array-length v0, p0

    .line 181
    if-ne v0, v4, :cond_a

    .line 182
    .line 183
    :try_start_0
    aget-object v0, p0, v2

    .line 184
    .line 185
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 186
    .line 187
    .line 188
    move-result-wide v0

    .line 189
    double-to-long v0, v0

    .line 190
    aget-object p0, p0, v3

    .line 191
    .line 192
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 193
    .line 194
    .line 195
    move-result-wide v2

    .line 196
    double-to-long v2, v2

    .line 197
    cmp-long p0, v0, v8

    .line 198
    .line 199
    const/16 v4, 0xa

    .line 200
    .line 201
    if-ltz p0, :cond_9

    .line 202
    .line 203
    cmp-long p0, v2, v8

    .line 204
    .line 205
    if-ltz p0, :cond_9

    .line 206
    .line 207
    const-wide/32 v8, 0x7fffffff

    .line 208
    .line 209
    .line 210
    cmp-long p0, v0, v8

    .line 211
    .line 212
    const/4 v0, 0x5

    .line 213
    if-gtz p0, :cond_8

    .line 214
    .line 215
    cmp-long p0, v2, v8

    .line 216
    .line 217
    if-gtz p0, :cond_8

    .line 218
    .line 219
    new-instance p0, Landroid/util/Pair;

    .line 220
    .line 221
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-direct {p0, v1, v0}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    goto :goto_5

    .line 233
    :cond_8
    new-instance p0, Landroid/util/Pair;

    .line 234
    .line 235
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-direct {p0, v0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    :goto_5
    move-object v0, p0

    .line 243
    goto :goto_6

    .line 244
    :cond_9
    new-instance v0, Landroid/util/Pair;

    .line 245
    .line 246
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-direct {v0, p0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 251
    .line 252
    .line 253
    goto :goto_6

    .line 254
    :catch_0
    :cond_a
    new-instance v0, Landroid/util/Pair;

    .line 255
    .line 256
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    goto :goto_6

    .line 260
    :cond_b
    :try_start_1
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 261
    .line 262
    .line 263
    move-result-wide v0

    .line 264
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 265
    .line 266
    .line 267
    move-result-object v2

    .line 268
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 269
    .line 270
    .line 271
    cmp-long v3, v0, v8

    .line 272
    .line 273
    const/4 v4, 0x4

    .line 274
    if-ltz v3, :cond_c

    .line 275
    .line 276
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 277
    .line 278
    .line 279
    const-wide/32 v8, 0xffff

    .line 280
    .line 281
    .line 282
    cmp-long v0, v0, v8

    .line 283
    .line 284
    if-gtz v0, :cond_c

    .line 285
    .line 286
    new-instance v0, Landroid/util/Pair;

    .line 287
    .line 288
    const/4 v1, 0x3

    .line 289
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 290
    .line 291
    .line 292
    move-result-object v1

    .line 293
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    invoke-direct {v0, v1, v2}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    goto :goto_6

    .line 301
    :cond_c
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 302
    .line 303
    .line 304
    if-gez v3, :cond_d

    .line 305
    .line 306
    new-instance v0, Landroid/util/Pair;

    .line 307
    .line 308
    const/16 v1, 0x9

    .line 309
    .line 310
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 311
    .line 312
    .line 313
    move-result-object v1

    .line 314
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    goto :goto_6

    .line 318
    :cond_d
    new-instance v0, Landroid/util/Pair;

    .line 319
    .line 320
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 325
    .line 326
    .line 327
    goto :goto_6

    .line 328
    :catch_1
    :try_start_2
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 329
    .line 330
    .line 331
    new-instance v0, Landroid/util/Pair;

    .line 332
    .line 333
    const/16 p0, 0xc

    .line 334
    .line 335
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    invoke-direct {v0, p0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_2

    .line 340
    .line 341
    .line 342
    goto :goto_6

    .line 343
    :catch_2
    new-instance v0, Landroid/util/Pair;

    .line 344
    .line 345
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 346
    .line 347
    .line 348
    :cond_e
    :goto_6
    return-object v0
.end method

.method private final h(Ljava/lang/String;)Lbyn;
    .locals 4

    .line 1
    const-string v0, "ISOSpeedRatings"

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-ne v1, v0, :cond_0

    .line 9
    .line 10
    const-string p1, "PhotographicSensitivity"

    .line 11
    .line 12
    :cond_0
    const-string v0, "Xmp"

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    iget v1, p0, Lbyp;->n:I

    .line 22
    .line 23
    invoke-static {v1}, Lbyp;->f(I)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    const/4 v3, 0x2

    .line 28
    if-ne v1, v3, :cond_1

    .line 29
    .line 30
    iget-object v1, p0, Lbyp;->r:Lbyn;

    .line 31
    .line 32
    if-nez v1, :cond_4

    .line 33
    .line 34
    :cond_1
    :goto_0
    sget-object v1, Lbyp;->aa:[[Lwnk;

    .line 35
    .line 36
    array-length v1, v1

    .line 37
    const/16 v1, 0xa

    .line 38
    .line 39
    if-ge v2, v1, :cond_2

    .line 40
    .line 41
    iget-object v1, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 42
    .line 43
    aget-object v1, v1, v2

    .line 44
    .line 45
    invoke-virtual {v1, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Lbyn;

    .line 50
    .line 51
    if-nez v1, :cond_4

    .line 52
    .line 53
    add-int/lit8 v2, v2, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_3

    .line 61
    .line 62
    iget-object v1, p0, Lbyp;->r:Lbyn;

    .line 63
    .line 64
    if-nez v1, :cond_4

    .line 65
    .line 66
    :cond_3
    const/4 v1, 0x0

    .line 67
    :cond_4
    return-object v1
.end method

.method private final i()V
    .locals 6

    .line 1
    const-string v0, "DateTimeOriginal"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const-string v2, "DateTime"

    .line 11
    .line 12
    invoke-virtual {p0, v2}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    if-nez v3, :cond_0

    .line 17
    .line 18
    iget-object v3, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 19
    .line 20
    aget-object v3, v3, v1

    .line 21
    .line 22
    invoke-static {v0}, Lbyn;->d(Ljava/lang/String;)Lbyn;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v3, v2, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    :cond_0
    const-string v0, "ImageWidth"

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    const-wide/16 v3, 0x0

    .line 36
    .line 37
    if-nez v2, :cond_1

    .line 38
    .line 39
    iget-object v2, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 40
    .line 41
    aget-object v2, v2, v1

    .line 42
    .line 43
    iget-object v5, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 44
    .line 45
    invoke-static {v3, v4, v5}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    invoke-virtual {v2, v0, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    :cond_1
    const-string v0, "ImageLength"

    .line 53
    .line 54
    invoke-virtual {p0, v0}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    if-nez v2, :cond_2

    .line 59
    .line 60
    iget-object v2, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 61
    .line 62
    aget-object v2, v2, v1

    .line 63
    .line 64
    iget-object v5, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 65
    .line 66
    invoke-static {v3, v4, v5}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    invoke-virtual {v2, v0, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    :cond_2
    const-string v0, "Orientation"

    .line 74
    .line 75
    invoke-virtual {p0, v0}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    if-nez v2, :cond_3

    .line 80
    .line 81
    iget-object v2, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 82
    .line 83
    aget-object v1, v2, v1

    .line 84
    .line 85
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 86
    .line 87
    invoke-static {v3, v4, v2}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    :cond_3
    const-string v0, "LightSource"

    .line 95
    .line 96
    invoke-virtual {p0, v0}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    if-nez v1, :cond_4

    .line 101
    .line 102
    iget-object v1, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 103
    .line 104
    const/4 v2, 0x1

    .line 105
    aget-object v1, v1, v2

    .line 106
    .line 107
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 108
    .line 109
    invoke-static {v3, v4, p0}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-virtual {v1, v0, p0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    :cond_4
    return-void
.end method

.method private final j(Lbym;II)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    sget-object v3, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    iput-object v3, v1, Lbym;->c:Ljava/nio/ByteOrder;

    .line 10
    .line 11
    invoke-virtual {v1}, Lbym;->readByte()B

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, -0x1

    .line 16
    if-ne v3, v4, :cond_d

    .line 17
    .line 18
    invoke-virtual {v1}, Lbym;->readByte()B

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    const/16 v5, -0x28

    .line 23
    .line 24
    if-ne v3, v5, :cond_c

    .line 25
    .line 26
    const/4 v3, 0x2

    .line 27
    :goto_0
    invoke-virtual {v1}, Lbym;->readByte()B

    .line 28
    .line 29
    .line 30
    move-result v5

    .line 31
    if-ne v5, v4, :cond_b

    .line 32
    .line 33
    :goto_1
    invoke-virtual {v1}, Lbym;->readByte()B

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    add-int/lit8 v6, v3, 0x1

    .line 38
    .line 39
    if-eq v5, v4, :cond_a

    .line 40
    .line 41
    const/16 v6, -0x27

    .line 42
    .line 43
    if-eq v5, v6, :cond_9

    .line 44
    .line 45
    const/16 v6, -0x26

    .line 46
    .line 47
    if-eq v5, v6, :cond_9

    .line 48
    .line 49
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    add-int/lit8 v7, v6, -0x2

    .line 54
    .line 55
    add-int/lit8 v3, v3, 0x4

    .line 56
    .line 57
    const-string v8, "Invalid length"

    .line 58
    .line 59
    if-ltz v7, :cond_8

    .line 60
    .line 61
    const/16 v9, -0x1f

    .line 62
    .line 63
    const/4 v10, 0x0

    .line 64
    if-eq v5, v9, :cond_3

    .line 65
    .line 66
    const/4 v9, -0x2

    .line 67
    const/4 v11, 0x1

    .line 68
    if-eq v5, v9, :cond_2

    .line 69
    .line 70
    packed-switch v5, :pswitch_data_0

    .line 71
    .line 72
    .line 73
    packed-switch v5, :pswitch_data_1

    .line 74
    .line 75
    .line 76
    packed-switch v5, :pswitch_data_2

    .line 77
    .line 78
    .line 79
    packed-switch v5, :pswitch_data_3

    .line 80
    .line 81
    .line 82
    goto/16 :goto_6

    .line 83
    .line 84
    :pswitch_0
    invoke-virtual {v1, v11}, Lbym;->b(I)V

    .line 85
    .line 86
    .line 87
    iget-object v5, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 88
    .line 89
    aget-object v7, v5, v2

    .line 90
    .line 91
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 92
    .line 93
    .line 94
    move-result v9

    .line 95
    int-to-long v9, v9

    .line 96
    iget-object v11, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 97
    .line 98
    invoke-static {v9, v10, v11}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 99
    .line 100
    .line 101
    move-result-object v9

    .line 102
    const/4 v10, 0x4

    .line 103
    if-eq v2, v10, :cond_0

    .line 104
    .line 105
    const-string v11, "ImageLength"

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_0
    const-string v11, "ThumbnailImageLength"

    .line 109
    .line 110
    :goto_2
    invoke-virtual {v7, v11, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    aget-object v5, v5, v2

    .line 114
    .line 115
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    int-to-long v11, v7

    .line 120
    iget-object v7, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 121
    .line 122
    invoke-static {v11, v12, v7}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 123
    .line 124
    .line 125
    move-result-object v7

    .line 126
    if-eq v2, v10, :cond_1

    .line 127
    .line 128
    const-string v9, "ImageWidth"

    .line 129
    .line 130
    goto :goto_3

    .line 131
    :cond_1
    const-string v9, "ThumbnailImageWidth"

    .line 132
    .line 133
    :goto_3
    invoke-virtual {v5, v9, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    add-int/lit8 v7, v6, -0x7

    .line 137
    .line 138
    goto :goto_6

    .line 139
    :cond_2
    new-array v5, v7, [B

    .line 140
    .line 141
    invoke-virtual {v1, v5}, Lbym;->readFully([B)V

    .line 142
    .line 143
    .line 144
    const-string v6, "UserComment"

    .line 145
    .line 146
    invoke-virtual {v0, v6}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    if-nez v7, :cond_6

    .line 151
    .line 152
    iget-object v7, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 153
    .line 154
    aget-object v7, v7, v11

    .line 155
    .line 156
    new-instance v9, Ljava/lang/String;

    .line 157
    .line 158
    sget-object v11, Lbyp;->i:Ljava/nio/charset/Charset;

    .line 159
    .line 160
    invoke-direct {v9, v5, v11}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 161
    .line 162
    .line 163
    invoke-static {v9}, Lbyn;->d(Ljava/lang/String;)Lbyn;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    invoke-virtual {v7, v6, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    goto :goto_5

    .line 171
    :cond_3
    new-array v5, v7, [B

    .line 172
    .line 173
    invoke-virtual {v1, v5}, Lbym;->readFully([B)V

    .line 174
    .line 175
    .line 176
    add-int v6, v3, v7

    .line 177
    .line 178
    sget-object v9, Lbyp;->j:[B

    .line 179
    .line 180
    invoke-static {v5, v9}, Lbow;->d([B[B)Z

    .line 181
    .line 182
    .line 183
    move-result v11

    .line 184
    if-eqz v11, :cond_4

    .line 185
    .line 186
    array-length v9, v9

    .line 187
    invoke-static {v5, v9, v7}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 188
    .line 189
    .line 190
    move-result-object v5

    .line 191
    add-int v3, p2, v3

    .line 192
    .line 193
    add-int/2addr v3, v9

    .line 194
    iput v3, v0, Lbyp;->q:I

    .line 195
    .line 196
    invoke-direct {v0, v5, v2}, Lbyp;->q([BI)V

    .line 197
    .line 198
    .line 199
    new-instance v3, Lbym;

    .line 200
    .line 201
    invoke-direct {v3, v5}, Lbym;-><init>([B)V

    .line 202
    .line 203
    .line 204
    invoke-direct {v0, v3}, Lbyp;->s(Lbym;)V

    .line 205
    .line 206
    .line 207
    goto :goto_4

    .line 208
    :cond_4
    sget-object v9, Lbyp;->k:[B

    .line 209
    .line 210
    invoke-static {v5, v9}, Lbow;->d([B[B)Z

    .line 211
    .line 212
    .line 213
    move-result v11

    .line 214
    if-eqz v11, :cond_5

    .line 215
    .line 216
    array-length v9, v9

    .line 217
    add-int/2addr v3, v9

    .line 218
    invoke-static {v5, v9, v7}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 219
    .line 220
    .line 221
    move-result-object v5

    .line 222
    new-instance v11, Lbyn;

    .line 223
    .line 224
    array-length v13, v5

    .line 225
    int-to-long v14, v3

    .line 226
    const/4 v12, 0x1

    .line 227
    move-object/from16 v16, v5

    .line 228
    .line 229
    invoke-direct/range {v11 .. v16}, Lbyn;-><init>(IIJ[B)V

    .line 230
    .line 231
    .line 232
    iput-object v11, v0, Lbyp;->r:Lbyn;

    .line 233
    .line 234
    :cond_5
    :goto_4
    move v3, v6

    .line 235
    :cond_6
    :goto_5
    move v7, v10

    .line 236
    :goto_6
    if-ltz v7, :cond_7

    .line 237
    .line 238
    invoke-virtual {v1, v7}, Lbym;->b(I)V

    .line 239
    .line 240
    .line 241
    add-int/2addr v3, v7

    .line 242
    goto/16 :goto_0

    .line 243
    .line 244
    :cond_7
    new-instance v0, Ljava/io/IOException;

    .line 245
    .line 246
    invoke-direct {v0, v8}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    throw v0

    .line 250
    :cond_8
    new-instance v0, Ljava/io/IOException;

    .line 251
    .line 252
    invoke-direct {v0, v8}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    throw v0

    .line 256
    :cond_9
    iget-object v0, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 257
    .line 258
    iput-object v0, v1, Lbym;->c:Ljava/nio/ByteOrder;

    .line 259
    .line 260
    return-void

    .line 261
    :cond_a
    move v3, v6

    .line 262
    goto/16 :goto_1

    .line 263
    .line 264
    :cond_b
    and-int/lit16 v5, v5, 0xff

    .line 265
    .line 266
    new-instance v0, Ljava/io/IOException;

    .line 267
    .line 268
    invoke-static {v5}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    const-string v2, "Invalid marker:"

    .line 277
    .line 278
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    throw v0

    .line 286
    :cond_c
    new-instance v0, Ljava/io/IOException;

    .line 287
    .line 288
    const-string v1, "Invalid marker: ff"

    .line 289
    .line 290
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    throw v0

    .line 294
    :cond_d
    and-int/lit16 v3, v3, 0xff

    .line 295
    .line 296
    new-instance v0, Ljava/io/IOException;

    .line 297
    .line 298
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v1

    .line 302
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    const-string v2, "Invalid marker: "

    .line 307
    .line 308
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 313
    .line 314
    .line 315
    throw v0

    .line 316
    nop

    .line 317
    :pswitch_data_0
    .packed-switch -0x40
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    :pswitch_data_1
    .packed-switch -0x3b
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 330
    .line 331
    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    :pswitch_data_2
    .packed-switch -0x37
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    :pswitch_data_3
    .packed-switch -0x33
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method private final k(Lbym;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 6
    .line 7
    iput-object v2, v1, Lbym;->c:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    iget v2, v1, Lbym;->b:I

    .line 10
    .line 11
    sget-object v3, Lbyp;->d:[B

    .line 12
    .line 13
    array-length v3, v3

    .line 14
    const/16 v3, 0x8

    .line 15
    .line 16
    invoke-virtual {v1, v3}, Lbym;->b(I)V

    .line 17
    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    move v4, v3

    .line 21
    move v5, v4

    .line 22
    :goto_0
    if-eqz v4, :cond_0

    .line 23
    .line 24
    if-nez v5, :cond_3

    .line 25
    .line 26
    move v5, v3

    .line 27
    :cond_0
    :try_start_0
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 32
    .line 33
    .line 34
    move-result v7

    .line 35
    iget v8, v1, Lbym;->b:I

    .line 36
    .line 37
    add-int v9, v8, v6

    .line 38
    .line 39
    sub-int/2addr v8, v2

    .line 40
    const/16 v10, 0x10

    .line 41
    .line 42
    if-ne v8, v10, :cond_2

    .line 43
    .line 44
    const v8, 0x49484452

    .line 45
    .line 46
    .line 47
    if-ne v7, v8, :cond_1

    .line 48
    .line 49
    move v8, v10

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    new-instance v0, Ljava/io/IOException;

    .line 52
    .line 53
    const-string v1, "Encountered invalid PNG file--IHDR chunk should appear as the first chunk"

    .line 54
    .line 55
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw v0

    .line 59
    :cond_2
    :goto_1
    const v10, 0x49454e44    # 808164.25f

    .line 60
    .line 61
    .line 62
    if-ne v7, v10, :cond_4

    .line 63
    .line 64
    :cond_3
    return-void

    .line 65
    :cond_4
    const/4 v10, 0x1

    .line 66
    const v11, 0x65584966

    .line 67
    .line 68
    .line 69
    if-ne v7, v11, :cond_6

    .line 70
    .line 71
    if-nez v4, :cond_7

    .line 72
    .line 73
    iput v8, v0, Lbyp;->q:I

    .line 74
    .line 75
    new-array v4, v6, [B

    .line 76
    .line 77
    invoke-virtual {v1, v4}, Lbym;->readFully([B)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    new-instance v7, Ljava/util/zip/CRC32;

    .line 85
    .line 86
    invoke-direct {v7}, Ljava/util/zip/CRC32;-><init>()V

    .line 87
    .line 88
    .line 89
    const/16 v8, 0x65

    .line 90
    .line 91
    invoke-virtual {v7, v8}, Ljava/util/zip/CRC32;->update(I)V

    .line 92
    .line 93
    .line 94
    const/16 v8, 0x6558

    .line 95
    .line 96
    invoke-virtual {v7, v8}, Ljava/util/zip/CRC32;->update(I)V

    .line 97
    .line 98
    .line 99
    const v8, 0x655849

    .line 100
    .line 101
    .line 102
    invoke-virtual {v7, v8}, Ljava/util/zip/CRC32;->update(I)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v7, v11}, Ljava/util/zip/CRC32;->update(I)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v7, v4}, Ljava/util/zip/CRC32;->update([B)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v7}, Ljava/util/zip/CRC32;->getValue()J

    .line 112
    .line 113
    .line 114
    move-result-wide v11

    .line 115
    long-to-int v8, v11

    .line 116
    if-ne v8, v6, :cond_5

    .line 117
    .line 118
    invoke-direct {v0, v4, v3}, Lbyp;->q([BI)V

    .line 119
    .line 120
    .line 121
    invoke-direct {v0}, Lbyp;->u()V

    .line 122
    .line 123
    .line 124
    new-instance v6, Lbym;

    .line 125
    .line 126
    invoke-direct {v6, v4}, Lbym;-><init>([B)V

    .line 127
    .line 128
    .line 129
    invoke-direct {v0, v6}, Lbyp;->s(Lbym;)V

    .line 130
    .line 131
    .line 132
    move v4, v10

    .line 133
    goto :goto_2

    .line 134
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 135
    .line 136
    new-instance v1, Ljava/lang/StringBuilder;

    .line 137
    .line 138
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 139
    .line 140
    .line 141
    const-string v2, "Encountered invalid CRC value for PNG-EXIF chunk.\n recorded CRC value: "

    .line 142
    .line 143
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    const-string v2, ", calculated CRC value: "

    .line 150
    .line 151
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    invoke-virtual {v7}, Ljava/util/zip/CRC32;->getValue()J

    .line 155
    .line 156
    .line 157
    move-result-wide v2

    .line 158
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    throw v0

    .line 169
    :cond_6
    const v8, 0x69545874

    .line 170
    .line 171
    .line 172
    if-ne v7, v8, :cond_7

    .line 173
    .line 174
    if-nez v5, :cond_7

    .line 175
    .line 176
    sget-object v7, Lbyp;->e:[B

    .line 177
    .line 178
    array-length v8, v7

    .line 179
    if-lt v6, v8, :cond_7

    .line 180
    .line 181
    new-array v11, v8, [B

    .line 182
    .line 183
    invoke-virtual {v1, v11}, Lbym;->readFully([B)V

    .line 184
    .line 185
    .line 186
    invoke-static {v11, v7}, Ljava/util/Arrays;->equals([B[B)Z

    .line 187
    .line 188
    .line 189
    move-result v7

    .line 190
    if-eqz v7, :cond_7

    .line 191
    .line 192
    iget v5, v1, Lbym;->b:I

    .line 193
    .line 194
    sub-int/2addr v5, v2

    .line 195
    sub-int v13, v6, v8

    .line 196
    .line 197
    new-array v6, v13, [B

    .line 198
    .line 199
    invoke-virtual {v1, v6}, Lbym;->readFully([B)V

    .line 200
    .line 201
    .line 202
    new-instance v11, Lbyn;

    .line 203
    .line 204
    const/4 v12, 0x1

    .line 205
    int-to-long v14, v5

    .line 206
    move-object/from16 v16, v6

    .line 207
    .line 208
    invoke-direct/range {v11 .. v16}, Lbyn;-><init>(IIJ[B)V

    .line 209
    .line 210
    .line 211
    iput-object v11, v0, Lbyp;->r:Lbyn;

    .line 212
    .line 213
    move v5, v10

    .line 214
    :cond_7
    :goto_2
    iget v6, v1, Lbym;->b:I

    .line 215
    .line 216
    add-int/lit8 v9, v9, 0x4

    .line 217
    .line 218
    sub-int/2addr v9, v6

    .line 219
    invoke-virtual {v1, v9}, Lbym;->b(I)V
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 220
    .line 221
    .line 222
    goto/16 :goto_0

    .line 223
    .line 224
    :catch_0
    move-exception v0

    .line 225
    new-instance v1, Ljava/io/IOException;

    .line 226
    .line 227
    const-string v2, "Encountered corrupt PNG file."

    .line 228
    .line 229
    invoke-direct {v1, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 230
    .line 231
    .line 232
    throw v1
.end method

.method private final l(Lbym;)V
    .locals 6

    .line 1
    sget-object v0, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 2
    .line 3
    iput-object v0, p1, Lbym;->c:Ljava/nio/ByteOrder;

    .line 4
    .line 5
    sget-object v0, Lbyp;->z:[B

    .line 6
    .line 7
    array-length v0, v0

    .line 8
    const/4 v0, 0x4

    .line 9
    invoke-virtual {p1, v0}, Lbym;->b(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Lbym;->readInt()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    add-int/lit8 v1, v1, 0x8

    .line 17
    .line 18
    sget-object v2, Lbyp;->A:[B

    .line 19
    .line 20
    array-length v2, v2

    .line 21
    invoke-virtual {p1, v0}, Lbym;->b(I)V

    .line 22
    .line 23
    .line 24
    const/16 v2, 0xc

    .line 25
    .line 26
    :goto_0
    :try_start_0
    new-array v3, v0, [B

    .line 27
    .line 28
    invoke-virtual {p1, v3}, Lbym;->readFully([B)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1}, Lbym;->readInt()I

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    add-int/lit8 v2, v2, 0x8

    .line 36
    .line 37
    sget-object v5, Lbyp;->B:[B

    .line 38
    .line 39
    invoke-static {v5, v3}, Ljava/util/Arrays;->equals([B[B)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_1

    .line 44
    .line 45
    new-array v0, v4, [B

    .line 46
    .line 47
    invoke-virtual {p1, v0}, Lbym;->readFully([B)V

    .line 48
    .line 49
    .line 50
    sget-object p1, Lbyp;->j:[B

    .line 51
    .line 52
    invoke-static {v0, p1}, Lbow;->d([B[B)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    array-length p1, p1

    .line 59
    invoke-static {v0, p1, v4}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    :cond_0
    iput v2, p0, Lbyp;->q:I

    .line 64
    .line 65
    const/4 p1, 0x0

    .line 66
    invoke-direct {p0, v0, p1}, Lbyp;->q([BI)V

    .line 67
    .line 68
    .line 69
    new-instance p1, Lbym;

    .line 70
    .line 71
    invoke-direct {p1, v0}, Lbym;-><init>([B)V

    .line 72
    .line 73
    .line 74
    invoke-direct {p0, p1}, Lbyp;->s(Lbym;)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    rem-int/lit8 v3, v4, 0x2

    .line 79
    .line 80
    const/4 v5, 0x1

    .line 81
    if-ne v3, v5, :cond_2

    .line 82
    .line 83
    add-int/lit8 v4, v4, 0x1

    .line 84
    .line 85
    :cond_2
    add-int/2addr v2, v4

    .line 86
    if-ne v2, v1, :cond_3

    .line 87
    .line 88
    :goto_1
    return-void

    .line 89
    :cond_3
    if-gt v2, v1, :cond_4

    .line 90
    .line 91
    invoke-virtual {p1, v4}, Lbym;->b(I)V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_4
    new-instance p0, Ljava/io/IOException;

    .line 96
    .line 97
    const-string p1, "Encountered WebP file with invalid chunk size"

    .line 98
    .line 99
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 103
    :catch_0
    move-exception p0

    .line 104
    new-instance p1, Ljava/io/IOException;

    .line 105
    .line 106
    const-string v0, "Encountered corrupt WebP file."

    .line 107
    .line 108
    invoke-direct {p1, v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    throw p1
.end method

.method private final m(Lbym;Ljava/util/HashMap;)V
    .locals 3

    .line 1
    const-string v0, "JPEGInterchangeFormat"

    .line 2
    .line 3
    invoke-virtual {p2, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lbyn;

    .line 8
    .line 9
    const-string v1, "JPEGInterchangeFormatLength"

    .line 10
    .line 11
    invoke-virtual {p2, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, Lbyn;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    if-eqz p2, :cond_1

    .line 20
    .line 21
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p2, v1}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    iget v1, p0, Lbyp;->n:I

    .line 34
    .line 35
    const/4 v2, 0x7

    .line 36
    if-ne v1, v2, :cond_0

    .line 37
    .line 38
    iget v1, p0, Lbyp;->N:I

    .line 39
    .line 40
    add-int/2addr v0, v1

    .line 41
    :cond_0
    if-lez v0, :cond_1

    .line 42
    .line 43
    if-lez p2, :cond_1

    .line 44
    .line 45
    const/4 v1, 0x1

    .line 46
    iput-boolean v1, p0, Lbyp;->o:Z

    .line 47
    .line 48
    iget-object v1, p0, Lbyp;->l:Ljava/lang/String;

    .line 49
    .line 50
    if-nez v1, :cond_1

    .line 51
    .line 52
    iget-object v1, p0, Lbyp;->J:Landroid/content/res/AssetManager$AssetInputStream;

    .line 53
    .line 54
    if-nez v1, :cond_1

    .line 55
    .line 56
    iget-object p0, p0, Lbyp;->m:Ljava/io/FileDescriptor;

    .line 57
    .line 58
    if-nez p0, :cond_1

    .line 59
    .line 60
    new-array p0, p2, [B

    .line 61
    .line 62
    invoke-virtual {p1, v0}, Lbym;->b(I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, p0}, Lbym;->readFully([B)V

    .line 66
    .line 67
    .line 68
    :cond_1
    return-void
.end method

.method private final n(Lbym;Ljava/util/HashMap;)V
    .locals 13

    .line 1
    const-string v0, "StripOffsets"

    .line 2
    .line 3
    invoke-virtual {p2, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lbyn;

    .line 8
    .line 9
    const-string v1, "StripByteCounts"

    .line 10
    .line 11
    invoke-virtual {p2, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, Lbyn;

    .line 16
    .line 17
    if-eqz v0, :cond_6

    .line 18
    .line 19
    if-eqz p2, :cond_6

    .line 20
    .line 21
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {v0}, Lbow;->e(Ljava/lang/Object;)[J

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 32
    .line 33
    invoke-virtual {p2, v1}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    invoke-static {p2}, Lbow;->e(Ljava/lang/Object;)[J

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    const-string v1, "ExifInterface"

    .line 42
    .line 43
    if-eqz v0, :cond_5

    .line 44
    .line 45
    array-length v2, v0

    .line 46
    if-eqz v2, :cond_5

    .line 47
    .line 48
    if-eqz p2, :cond_4

    .line 49
    .line 50
    array-length v3, p2

    .line 51
    if-eqz v3, :cond_4

    .line 52
    .line 53
    if-ne v2, v3, :cond_3

    .line 54
    .line 55
    const/4 v1, 0x0

    .line 56
    const-wide/16 v4, 0x0

    .line 57
    .line 58
    move v6, v1

    .line 59
    :goto_0
    if-ge v6, v3, :cond_0

    .line 60
    .line 61
    aget-wide v7, p2, v6

    .line 62
    .line 63
    add-long/2addr v4, v7

    .line 64
    add-int/lit8 v6, v6, 0x1

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    long-to-int v3, v4

    .line 68
    new-array v3, v3, [B

    .line 69
    .line 70
    const/4 v4, 0x1

    .line 71
    iput-boolean v4, p0, Lbyp;->p:Z

    .line 72
    .line 73
    iput-boolean v4, p0, Lbyp;->o:Z

    .line 74
    .line 75
    move v4, v1

    .line 76
    move v5, v4

    .line 77
    move v6, v5

    .line 78
    :goto_1
    if-ge v4, v2, :cond_2

    .line 79
    .line 80
    aget-wide v7, v0, v4

    .line 81
    .line 82
    long-to-int v7, v7

    .line 83
    aget-wide v8, p2, v4

    .line 84
    .line 85
    long-to-int v8, v8

    .line 86
    add-int/lit8 v9, v2, -0x1

    .line 87
    .line 88
    if-ge v4, v9, :cond_1

    .line 89
    .line 90
    add-int/lit8 v9, v4, 0x1

    .line 91
    .line 92
    add-int v10, v7, v8

    .line 93
    .line 94
    aget-wide v11, v0, v9

    .line 95
    .line 96
    int-to-long v9, v10

    .line 97
    cmp-long v9, v9, v11

    .line 98
    .line 99
    if-eqz v9, :cond_1

    .line 100
    .line 101
    iput-boolean v1, p0, Lbyp;->p:Z

    .line 102
    .line 103
    :cond_1
    sub-int/2addr v7, v5

    .line 104
    if-ltz v7, :cond_6

    .line 105
    .line 106
    :try_start_0
    invoke-virtual {p1, v7}, Lbym;->b(I)V
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_0

    .line 107
    .line 108
    .line 109
    add-int/2addr v5, v7

    .line 110
    new-array v7, v8, [B

    .line 111
    .line 112
    :try_start_1
    invoke-virtual {p1, v7}, Lbym;->readFully([B)V
    :try_end_1
    .catch Ljava/io/EOFException; {:try_start_1 .. :try_end_1} :catch_0

    .line 113
    .line 114
    .line 115
    add-int/lit8 v4, v4, 0x1

    .line 116
    .line 117
    add-int/2addr v5, v8

    .line 118
    invoke-static {v7, v1, v3, v6, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 119
    .line 120
    .line 121
    add-int/2addr v6, v8

    .line 122
    goto :goto_1

    .line 123
    :cond_2
    iget-boolean p0, p0, Lbyp;->p:Z

    .line 124
    .line 125
    if-eqz p0, :cond_6

    .line 126
    .line 127
    aget-wide p0, v0, v1

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_3
    const-string p0, "stripOffsets and stripByteCounts should have same length."

    .line 131
    .line 132
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 133
    .line 134
    .line 135
    goto :goto_2

    .line 136
    :cond_4
    const-string p0, "stripByteCounts should not be null or have zero length."

    .line 137
    .line 138
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 139
    .line 140
    .line 141
    goto :goto_2

    .line 142
    :cond_5
    const-string p0, "stripOffsets should not be null or have zero length."

    .line 143
    .line 144
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 145
    .line 146
    .line 147
    :catch_0
    :cond_6
    :goto_2
    return-void
.end method

.method private final o(Ljava/io/InputStream;)V
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "PhotographicSensitivity"

    .line 4
    .line 5
    const-string v2, "yes"

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    :goto_0
    :try_start_0
    sget-object v5, Lbyp;->aa:[[Lwnk;

    .line 9
    .line 10
    array-length v5, v5

    .line 11
    const/16 v5, 0xa

    .line 12
    .line 13
    if-ge v4, v5, :cond_0

    .line 14
    .line 15
    iget-object v5, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 16
    .line 17
    new-instance v6, Ljava/util/HashMap;

    .line 18
    .line 19
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 20
    .line 21
    .line 22
    aput-object v6, v5, v4

    .line 23
    .line 24
    add-int/lit8 v4, v4, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v4, Ljava/io/BufferedInputStream;

    .line 28
    .line 29
    const/16 v6, 0x1388

    .line 30
    .line 31
    move-object/from16 v7, p1

    .line 32
    .line 33
    invoke-direct {v4, v7, v6}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v4, v6}, Ljava/io/BufferedInputStream;->mark(I)V

    .line 37
    .line 38
    .line 39
    new-array v6, v6, [B

    .line 40
    .line 41
    invoke-virtual {v4, v6}, Ljava/io/BufferedInputStream;->read([B)I

    .line 42
    .line 43
    .line 44
    invoke-virtual {v4}, Ljava/io/BufferedInputStream;->reset()V

    .line 45
    .line 46
    .line 47
    const/4 v7, 0x0

    .line 48
    :goto_1
    sget-object v8, Lbyp;->c:[B

    .line 49
    .line 50
    array-length v9, v8

    .line 51
    const/16 v9, 0xe

    .line 52
    .line 53
    const/16 v10, 0xd

    .line 54
    .line 55
    const/16 v11, 0x9

    .line 56
    .line 57
    const/4 v12, 0x3

    .line 58
    const/16 v13, 0x8

    .line 59
    .line 60
    const/4 v14, 0x7

    .line 61
    const/4 v15, 0x0

    .line 62
    const/16 v16, 0x0

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const/16 v17, 0x1

    .line 66
    .line 67
    if-ge v7, v12, :cond_f

    .line 68
    .line 69
    move/from16 p1, v12

    .line 70
    .line 71
    aget-byte v12, v6, v7

    .line 72
    .line 73
    aget-byte v8, v8, v7

    .line 74
    .line 75
    if-eq v12, v8, :cond_e

    .line 76
    .line 77
    const-string v7, "FUJIFILMCCD-RAW"

    .line 78
    .line 79
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    invoke-virtual {v7, v8}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    move/from16 v8, v16

    .line 88
    .line 89
    :goto_2
    array-length v12, v7

    .line 90
    if-ge v8, v12, :cond_d

    .line 91
    .line 92
    aget-byte v12, v6, v8

    .line 93
    .line 94
    aget-byte v5, v7, v8

    .line 95
    .line 96
    if-eq v12, v5, :cond_c

    .line 97
    .line 98
    invoke-static {v6}, Lbyp;->A([B)I

    .line 99
    .line 100
    .line 101
    move-result v5
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_7
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 102
    if-nez v5, :cond_10

    .line 103
    .line 104
    :try_start_1
    new-instance v5, Lbym;

    .line 105
    .line 106
    invoke-direct {v5, v6}, Lbym;-><init>([B)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 107
    .line 108
    .line 109
    :try_start_2
    invoke-static {v5}, Lbyp;->B(Lbym;)Ljava/nio/ByteOrder;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    iput-object v7, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 114
    .line 115
    iput-object v7, v5, Lbym;->c:Ljava/nio/ByteOrder;

    .line 116
    .line 117
    invoke-virtual {v5}, Lbym;->readShort()S

    .line 118
    .line 119
    .line 120
    move-result v7
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 121
    const/16 v8, 0x4f52

    .line 122
    .line 123
    if-eq v7, v8, :cond_1

    .line 124
    .line 125
    const/16 v8, 0x5352

    .line 126
    .line 127
    if-eq v7, v8, :cond_1

    .line 128
    .line 129
    move/from16 v7, v16

    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_1
    move/from16 v7, v17

    .line 133
    .line 134
    :goto_3
    :try_start_3
    invoke-virtual {v5}, Lbym;->close()V

    .line 135
    .line 136
    .line 137
    if-eqz v7, :cond_3

    .line 138
    .line 139
    move v5, v14

    .line 140
    goto/16 :goto_9

    .line 141
    .line 142
    :catchall_0
    move-exception v0

    .line 143
    move-object v15, v5

    .line 144
    goto :goto_4

    .line 145
    :catchall_1
    move-exception v0

    .line 146
    :goto_4
    if-eqz v15, :cond_2

    .line 147
    .line 148
    invoke-virtual {v15}, Lbym;->close()V

    .line 149
    .line 150
    .line 151
    :cond_2
    throw v0

    .line 152
    :catch_0
    move-object v5, v15

    .line 153
    :catch_1
    if-eqz v5, :cond_3

    .line 154
    .line 155
    invoke-virtual {v5}, Lbym;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_3 .. :try_end_3} :catch_7
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 156
    .line 157
    .line 158
    :cond_3
    :try_start_4
    new-instance v5, Lbym;

    .line 159
    .line 160
    invoke-direct {v5, v6}, Lbym;-><init>([B)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 161
    .line 162
    .line 163
    :try_start_5
    invoke-static {v5}, Lbyp;->B(Lbym;)Ljava/nio/ByteOrder;

    .line 164
    .line 165
    .line 166
    move-result-object v7

    .line 167
    iput-object v7, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 168
    .line 169
    iput-object v7, v5, Lbym;->c:Ljava/nio/ByteOrder;

    .line 170
    .line 171
    invoke-virtual {v5}, Lbym;->readShort()S

    .line 172
    .line 173
    .line 174
    move-result v7
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 175
    :try_start_6
    invoke-virtual {v5}, Lbym;->close()V

    .line 176
    .line 177
    .line 178
    const/16 v5, 0x55

    .line 179
    .line 180
    if-ne v7, v5, :cond_5

    .line 181
    .line 182
    const/16 v5, 0xa

    .line 183
    .line 184
    goto/16 :goto_9

    .line 185
    .line 186
    :catchall_2
    move-exception v0

    .line 187
    move-object v15, v5

    .line 188
    goto :goto_5

    .line 189
    :catchall_3
    move-exception v0

    .line 190
    :goto_5
    if-eqz v15, :cond_4

    .line 191
    .line 192
    invoke-virtual {v15}, Lbym;->close()V

    .line 193
    .line 194
    .line 195
    :cond_4
    throw v0

    .line 196
    :catch_2
    move-object v5, v15

    .line 197
    :catch_3
    if-eqz v5, :cond_5

    .line 198
    .line 199
    invoke-virtual {v5}, Lbym;->close()V

    .line 200
    .line 201
    .line 202
    :cond_5
    move/from16 v5, v16

    .line 203
    .line 204
    :goto_6
    sget-object v7, Lbyp;->d:[B

    .line 205
    .line 206
    array-length v8, v7

    .line 207
    if-ge v5, v13, :cond_b

    .line 208
    .line 209
    aget-byte v8, v6, v5

    .line 210
    .line 211
    aget-byte v7, v7, v5

    .line 212
    .line 213
    if-eq v8, v7, :cond_a

    .line 214
    .line 215
    move/from16 v5, v16

    .line 216
    .line 217
    :goto_7
    sget-object v7, Lbyp;->z:[B

    .line 218
    .line 219
    array-length v8, v7

    .line 220
    if-ge v5, v3, :cond_6

    .line 221
    .line 222
    aget-byte v8, v6, v5

    .line 223
    .line 224
    aget-byte v7, v7, v5

    .line 225
    .line 226
    if-ne v8, v7, :cond_7

    .line 227
    .line 228
    add-int/lit8 v5, v5, 0x1

    .line 229
    .line 230
    goto :goto_7

    .line 231
    :cond_6
    move/from16 v5, v16

    .line 232
    .line 233
    :goto_8
    sget-object v8, Lbyp;->A:[B

    .line 234
    .line 235
    array-length v12, v8

    .line 236
    if-ge v5, v3, :cond_9

    .line 237
    .line 238
    array-length v12, v7

    .line 239
    add-int/lit8 v12, v5, 0x8

    .line 240
    .line 241
    aget-byte v12, v6, v12

    .line 242
    .line 243
    aget-byte v8, v8, v5

    .line 244
    .line 245
    if-eq v12, v8, :cond_8

    .line 246
    .line 247
    :cond_7
    move/from16 v5, v16

    .line 248
    .line 249
    goto :goto_9

    .line 250
    :cond_8
    add-int/lit8 v5, v5, 0x1

    .line 251
    .line 252
    goto :goto_8

    .line 253
    :cond_9
    move v5, v9

    .line 254
    goto :goto_9

    .line 255
    :cond_a
    add-int/lit8 v5, v5, 0x1

    .line 256
    .line 257
    goto :goto_6

    .line 258
    :cond_b
    move v5, v10

    .line 259
    goto :goto_9

    .line 260
    :cond_c
    add-int/lit8 v8, v8, 0x1

    .line 261
    .line 262
    goto/16 :goto_2

    .line 263
    .line 264
    :cond_d
    move v5, v11

    .line 265
    goto :goto_9

    .line 266
    :cond_e
    add-int/lit8 v7, v7, 0x1

    .line 267
    .line 268
    goto/16 :goto_1

    .line 269
    .line 270
    :cond_f
    move/from16 p1, v12

    .line 271
    .line 272
    move v5, v3

    .line 273
    :cond_10
    :goto_9
    iput v5, v1, Lbyp;->n:I
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_6 .. :try_end_6} :catch_7
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 274
    .line 275
    const-string v6, "ImageLength"

    .line 276
    .line 277
    const-string v7, "ImageWidth"

    .line 278
    .line 279
    const/4 v8, 0x5

    .line 280
    if-eq v5, v3, :cond_29

    .line 281
    .line 282
    if-eq v5, v11, :cond_29

    .line 283
    .line 284
    if-eq v5, v10, :cond_29

    .line 285
    .line 286
    if-eq v5, v9, :cond_29

    .line 287
    .line 288
    :try_start_7
    new-instance v5, Lbym;

    .line 289
    .line 290
    invoke-direct {v5, v4, v15}, Lbym;-><init>(Ljava/io/InputStream;[B)V

    .line 291
    .line 292
    .line 293
    iget v4, v1, Lbyp;->n:I

    .line 294
    .line 295
    const/16 v9, 0xc

    .line 296
    .line 297
    const/16 v10, 0xf

    .line 298
    .line 299
    const/4 v11, 0x6

    .line 300
    if-eq v4, v9, :cond_19

    .line 301
    .line 302
    if-eq v4, v10, :cond_19

    .line 303
    .line 304
    if-ne v4, v14, :cond_16

    .line 305
    .line 306
    invoke-direct {v1, v5}, Lbyp;->x(Lbym;)V

    .line 307
    .line 308
    .line 309
    iget-object v0, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 310
    .line 311
    aget-object v2, v0, v17

    .line 312
    .line 313
    const-string v4, "MakerNote"

    .line 314
    .line 315
    invoke-virtual {v2, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v2

    .line 319
    check-cast v2, Lbyn;

    .line 320
    .line 321
    if-eqz v2, :cond_27

    .line 322
    .line 323
    new-instance v4, Lbym;

    .line 324
    .line 325
    iget-object v2, v2, Lbyn;->d:[B

    .line 326
    .line 327
    invoke-direct {v4, v2, v15}, Lbym;-><init>([B[B)V

    .line 328
    .line 329
    .line 330
    iget-object v2, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 331
    .line 332
    iput-object v2, v4, Lbym;->c:Ljava/nio/ByteOrder;

    .line 333
    .line 334
    sget-object v2, Lbyp;->x:[B

    .line 335
    .line 336
    array-length v9, v2

    .line 337
    new-array v9, v11, [B

    .line 338
    .line 339
    invoke-virtual {v4, v9}, Lbym;->readFully([B)V

    .line 340
    .line 341
    .line 342
    move v12, v13

    .line 343
    move/from16 v18, v14

    .line 344
    .line 345
    const-wide/16 v13, 0x0

    .line 346
    .line 347
    invoke-virtual {v4, v13, v14}, Lbym;->c(J)V

    .line 348
    .line 349
    .line 350
    sget-object v10, Lbyp;->y:[B

    .line 351
    .line 352
    array-length v13, v10

    .line 353
    const/16 v13, 0xa

    .line 354
    .line 355
    new-array v13, v13, [B

    .line 356
    .line 357
    invoke-virtual {v4, v13}, Lbym;->readFully([B)V

    .line 358
    .line 359
    .line 360
    invoke-static {v9, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 361
    .line 362
    .line 363
    move-result v2

    .line 364
    if-eqz v2, :cond_11

    .line 365
    .line 366
    const-wide/16 v9, 0x8

    .line 367
    .line 368
    invoke-virtual {v4, v9, v10}, Lbym;->c(J)V

    .line 369
    .line 370
    .line 371
    goto :goto_a

    .line 372
    :cond_11
    invoke-static {v13, v10}, Ljava/util/Arrays;->equals([B[B)Z

    .line 373
    .line 374
    .line 375
    move-result v2

    .line 376
    if-eqz v2, :cond_12

    .line 377
    .line 378
    const-wide/16 v9, 0xc

    .line 379
    .line 380
    invoke-virtual {v4, v9, v10}, Lbym;->c(J)V

    .line 381
    .line 382
    .line 383
    :cond_12
    :goto_a
    invoke-direct {v1, v4, v11}, Lbyp;->y(Lbym;I)V

    .line 384
    .line 385
    .line 386
    aget-object v2, v0, v18

    .line 387
    .line 388
    const-string v4, "PreviewImageStart"

    .line 389
    .line 390
    invoke-virtual {v2, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v2

    .line 394
    check-cast v2, Lbyn;

    .line 395
    .line 396
    aget-object v4, v0, v18

    .line 397
    .line 398
    const-string v9, "PreviewImageLength"

    .line 399
    .line 400
    invoke-virtual {v4, v9}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    check-cast v4, Lbyn;

    .line 405
    .line 406
    if-eqz v2, :cond_13

    .line 407
    .line 408
    if-eqz v4, :cond_13

    .line 409
    .line 410
    aget-object v9, v0, v8

    .line 411
    .line 412
    const-string v10, "JPEGInterchangeFormat"

    .line 413
    .line 414
    invoke-virtual {v9, v10, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    aget-object v2, v0, v8

    .line 418
    .line 419
    const-string v8, "JPEGInterchangeFormatLength"

    .line 420
    .line 421
    invoke-virtual {v2, v8, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    :cond_13
    aget-object v2, v0, v12

    .line 425
    .line 426
    const-string v4, "AspectFrame"

    .line 427
    .line 428
    invoke-virtual {v2, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 429
    .line 430
    .line 431
    move-result-object v2

    .line 432
    check-cast v2, Lbyn;

    .line 433
    .line 434
    if-eqz v2, :cond_27

    .line 435
    .line 436
    iget-object v4, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 437
    .line 438
    invoke-virtual {v2, v4}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v2

    .line 442
    check-cast v2, [I

    .line 443
    .line 444
    if-eqz v2, :cond_15

    .line 445
    .line 446
    array-length v4, v2

    .line 447
    if-ne v4, v3, :cond_15

    .line 448
    .line 449
    const/4 v3, 0x2

    .line 450
    aget v3, v2, v3

    .line 451
    .line 452
    aget v4, v2, v16

    .line 453
    .line 454
    if-le v3, v4, :cond_27

    .line 455
    .line 456
    aget v8, v2, p1

    .line 457
    .line 458
    aget v2, v2, v17

    .line 459
    .line 460
    if-le v8, v2, :cond_27

    .line 461
    .line 462
    sub-int/2addr v3, v4

    .line 463
    add-int/lit8 v3, v3, 0x1

    .line 464
    .line 465
    sub-int/2addr v8, v2

    .line 466
    add-int/lit8 v8, v8, 0x1

    .line 467
    .line 468
    if-ge v3, v8, :cond_14

    .line 469
    .line 470
    add-int/2addr v3, v8

    .line 471
    sub-int v8, v3, v8

    .line 472
    .line 473
    sub-int/2addr v3, v8

    .line 474
    :cond_14
    iget-object v2, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 475
    .line 476
    invoke-static {v3, v2}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 477
    .line 478
    .line 479
    move-result-object v2

    .line 480
    iget-object v3, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 481
    .line 482
    invoke-static {v8, v3}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 483
    .line 484
    .line 485
    move-result-object v3

    .line 486
    aget-object v4, v0, v16

    .line 487
    .line 488
    invoke-virtual {v4, v7, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    aget-object v0, v0, v16

    .line 492
    .line 493
    invoke-virtual {v0, v6, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    goto/16 :goto_e

    .line 497
    .line 498
    :cond_15
    const-string v0, "ExifInterface"

    .line 499
    .line 500
    const-string v3, "Invalid aspect frame values. frame="

    .line 501
    .line 502
    invoke-static {v2}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 507
    .line 508
    .line 509
    move-result-object v2

    .line 510
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 515
    .line 516
    .line 517
    goto/16 :goto_e

    .line 518
    .line 519
    :cond_16
    const/16 v13, 0xa

    .line 520
    .line 521
    if-ne v4, v13, :cond_18

    .line 522
    .line 523
    invoke-direct {v1, v5}, Lbyp;->x(Lbym;)V

    .line 524
    .line 525
    .line 526
    iget-object v2, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 527
    .line 528
    aget-object v3, v2, v16

    .line 529
    .line 530
    const-string v4, "JpgFromRaw"

    .line 531
    .line 532
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    move-result-object v3

    .line 536
    check-cast v3, Lbyn;

    .line 537
    .line 538
    if-eqz v3, :cond_17

    .line 539
    .line 540
    new-instance v4, Lbym;

    .line 541
    .line 542
    iget-object v6, v3, Lbyn;->d:[B

    .line 543
    .line 544
    invoke-direct {v4, v6}, Lbym;-><init>([B)V

    .line 545
    .line 546
    .line 547
    iget-wide v6, v3, Lbyn;->c:J

    .line 548
    .line 549
    long-to-int v3, v6

    .line 550
    invoke-direct {v1, v4, v3, v8}, Lbyp;->j(Lbym;II)V

    .line 551
    .line 552
    .line 553
    :cond_17
    aget-object v3, v2, v16

    .line 554
    .line 555
    const-string v4, "ISO"

    .line 556
    .line 557
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 558
    .line 559
    .line 560
    move-result-object v3

    .line 561
    check-cast v3, Lbyn;

    .line 562
    .line 563
    aget-object v4, v2, v17

    .line 564
    .line 565
    invoke-virtual {v4, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v4

    .line 569
    check-cast v4, Lbyn;

    .line 570
    .line 571
    if-eqz v3, :cond_27

    .line 572
    .line 573
    if-nez v4, :cond_27

    .line 574
    .line 575
    aget-object v2, v2, v17

    .line 576
    .line 577
    invoke-virtual {v2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    goto/16 :goto_e

    .line 581
    .line 582
    :cond_18
    invoke-direct {v1, v5}, Lbyp;->x(Lbym;)V

    .line 583
    .line 584
    .line 585
    goto/16 :goto_e

    .line 586
    .line 587
    :cond_19
    move v12, v13

    .line 588
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 589
    .line 590
    const/16 v3, 0x1c

    .line 591
    .line 592
    if-lt v0, v3, :cond_28

    .line 593
    .line 594
    const/16 v0, 0x1f

    .line 595
    .line 596
    if-ne v4, v10, :cond_1a

    .line 597
    .line 598
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 599
    .line 600
    if-ge v3, v0, :cond_1a

    .line 601
    .line 602
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 603
    .line 604
    const-string v2, "Reading EXIF from AVIF files is supported from SDK 31 and above"

    .line 605
    .line 606
    invoke-direct {v0, v2}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 607
    .line 608
    .line 609
    throw v0

    .line 610
    :cond_1a
    new-instance v3, Landroid/media/MediaMetadataRetriever;

    .line 611
    .line 612
    invoke-direct {v3}, Landroid/media/MediaMetadataRetriever;-><init>()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_7 .. :try_end_7} :catch_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 613
    .line 614
    .line 615
    :try_start_8
    new-instance v4, Lbyl;

    .line 616
    .line 617
    invoke-direct {v4, v5}, Lbyl;-><init>(Lbym;)V

    .line 618
    .line 619
    .line 620
    invoke-virtual {v3, v4}, Landroid/media/MediaMetadataRetriever;->setDataSource(Landroid/media/MediaDataSource;)V

    .line 621
    .line 622
    .line 623
    const/16 v4, 0x21

    .line 624
    .line 625
    invoke-virtual {v3, v4}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 626
    .line 627
    .line 628
    move-result-object v4

    .line 629
    const/16 v8, 0x22

    .line 630
    .line 631
    invoke-virtual {v3, v8}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 632
    .line 633
    .line 634
    move-result-object v8

    .line 635
    const/16 v9, 0x1a

    .line 636
    .line 637
    invoke-virtual {v3, v9}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 638
    .line 639
    .line 640
    move-result-object v9

    .line 641
    const/16 v10, 0x11

    .line 642
    .line 643
    invoke-virtual {v3, v10}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 644
    .line 645
    .line 646
    move-result-object v10

    .line 647
    invoke-virtual {v2, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 648
    .line 649
    .line 650
    move-result v9

    .line 651
    if-eqz v9, :cond_1b

    .line 652
    .line 653
    const/16 v2, 0x1d

    .line 654
    .line 655
    invoke-virtual {v3, v2}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 656
    .line 657
    .line 658
    move-result-object v15

    .line 659
    const/16 v2, 0x1e

    .line 660
    .line 661
    invoke-virtual {v3, v2}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 662
    .line 663
    .line 664
    move-result-object v2

    .line 665
    invoke-virtual {v3, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 666
    .line 667
    .line 668
    move-result-object v0

    .line 669
    move-object/from16 v19, v2

    .line 670
    .line 671
    move-object v2, v0

    .line 672
    move-object/from16 v0, v19

    .line 673
    .line 674
    goto :goto_b

    .line 675
    :cond_1b
    invoke-virtual {v2, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 676
    .line 677
    .line 678
    move-result v0

    .line 679
    if-eqz v0, :cond_1c

    .line 680
    .line 681
    const/16 v0, 0x12

    .line 682
    .line 683
    invoke-virtual {v3, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 684
    .line 685
    .line 686
    move-result-object v15

    .line 687
    const/16 v0, 0x13

    .line 688
    .line 689
    invoke-virtual {v3, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    const/16 v2, 0x18

    .line 694
    .line 695
    invoke-virtual {v3, v2}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 696
    .line 697
    .line 698
    move-result-object v2

    .line 699
    goto :goto_b

    .line 700
    :cond_1c
    move-object v0, v15

    .line 701
    move-object v2, v0

    .line 702
    :goto_b
    if-eqz v15, :cond_1d

    .line 703
    .line 704
    iget-object v9, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 705
    .line 706
    aget-object v9, v9, v16

    .line 707
    .line 708
    invoke-static {v15}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 709
    .line 710
    .line 711
    move-result v10

    .line 712
    iget-object v13, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 713
    .line 714
    invoke-static {v10, v13}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 715
    .line 716
    .line 717
    move-result-object v10

    .line 718
    invoke-virtual {v9, v7, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    :cond_1d
    if-eqz v0, :cond_1e

    .line 722
    .line 723
    iget-object v7, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 724
    .line 725
    aget-object v7, v7, v16

    .line 726
    .line 727
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 728
    .line 729
    .line 730
    move-result v0

    .line 731
    iget-object v9, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 732
    .line 733
    invoke-static {v0, v9}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    invoke-virtual {v7, v6, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    :cond_1e
    if-eqz v2, :cond_22

    .line 741
    .line 742
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 743
    .line 744
    .line 745
    move-result v0

    .line 746
    const/16 v2, 0x5a

    .line 747
    .line 748
    if-eq v0, v2, :cond_20

    .line 749
    .line 750
    const/16 v2, 0xb4

    .line 751
    .line 752
    if-eq v0, v2, :cond_1f

    .line 753
    .line 754
    const/16 v2, 0x10e

    .line 755
    .line 756
    if-eq v0, v2, :cond_21

    .line 757
    .line 758
    move/from16 v12, v17

    .line 759
    .line 760
    goto :goto_c

    .line 761
    :cond_1f
    move/from16 v12, p1

    .line 762
    .line 763
    goto :goto_c

    .line 764
    :cond_20
    move v12, v11

    .line 765
    :cond_21
    :goto_c
    iget-object v0, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 766
    .line 767
    aget-object v0, v0, v16

    .line 768
    .line 769
    const-string v2, "Orientation"

    .line 770
    .line 771
    iget-object v6, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 772
    .line 773
    invoke-static {v12, v6}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 774
    .line 775
    .line 776
    move-result-object v6

    .line 777
    invoke-virtual {v0, v2, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 778
    .line 779
    .line 780
    :cond_22
    if-eqz v4, :cond_25

    .line 781
    .line 782
    if-eqz v8, :cond_25

    .line 783
    .line 784
    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 785
    .line 786
    .line 787
    move-result v0

    .line 788
    invoke-static {v8}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 789
    .line 790
    .line 791
    move-result v2

    .line 792
    if-le v2, v11, :cond_24

    .line 793
    .line 794
    int-to-long v6, v0

    .line 795
    invoke-virtual {v5, v6, v7}, Lbym;->c(J)V

    .line 796
    .line 797
    .line 798
    new-array v4, v11, [B

    .line 799
    .line 800
    invoke-virtual {v5, v4}, Lbym;->readFully([B)V

    .line 801
    .line 802
    .line 803
    add-int/2addr v0, v11

    .line 804
    add-int/lit8 v2, v2, -0x6

    .line 805
    .line 806
    sget-object v6, Lbyp;->j:[B

    .line 807
    .line 808
    invoke-static {v4, v6}, Ljava/util/Arrays;->equals([B[B)Z

    .line 809
    .line 810
    .line 811
    move-result v4

    .line 812
    if-eqz v4, :cond_23

    .line 813
    .line 814
    new-array v2, v2, [B

    .line 815
    .line 816
    invoke-virtual {v5, v2}, Lbym;->readFully([B)V

    .line 817
    .line 818
    .line 819
    iput v0, v1, Lbyp;->q:I

    .line 820
    .line 821
    move/from16 v0, v16

    .line 822
    .line 823
    invoke-direct {v1, v2, v0}, Lbyp;->q([BI)V

    .line 824
    .line 825
    .line 826
    goto :goto_d

    .line 827
    :cond_23
    new-instance v0, Ljava/io/IOException;

    .line 828
    .line 829
    const-string v2, "Invalid identifier"

    .line 830
    .line 831
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 832
    .line 833
    .line 834
    throw v0

    .line 835
    :cond_24
    new-instance v0, Ljava/io/IOException;

    .line 836
    .line 837
    const-string v2, "Invalid exif length"

    .line 838
    .line 839
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 840
    .line 841
    .line 842
    throw v0

    .line 843
    :cond_25
    :goto_d
    const/16 v0, 0x29

    .line 844
    .line 845
    invoke-virtual {v3, v0}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 846
    .line 847
    .line 848
    move-result-object v0

    .line 849
    const/16 v2, 0x2a

    .line 850
    .line 851
    invoke-virtual {v3, v2}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 852
    .line 853
    .line 854
    move-result-object v2

    .line 855
    if-eqz v0, :cond_26

    .line 856
    .line 857
    if-eqz v2, :cond_26

    .line 858
    .line 859
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 860
    .line 861
    .line 862
    move-result v0

    .line 863
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 864
    .line 865
    .line 866
    move-result v8

    .line 867
    int-to-long v9, v0

    .line 868
    invoke-virtual {v5, v9, v10}, Lbym;->c(J)V

    .line 869
    .line 870
    .line 871
    new-array v11, v8, [B

    .line 872
    .line 873
    invoke-virtual {v5, v11}, Lbym;->readFully([B)V

    .line 874
    .line 875
    .line 876
    new-instance v6, Lbyn;

    .line 877
    .line 878
    const/4 v7, 0x1

    .line 879
    invoke-direct/range {v6 .. v11}, Lbyn;-><init>(IIJ[B)V

    .line 880
    .line 881
    .line 882
    iput-object v6, v1, Lbyp;->r:Lbyn;
    :try_end_8
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_5
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 883
    .line 884
    :cond_26
    :try_start_9
    invoke-virtual {v3}, Landroid/media/MediaMetadataRetriever;->release()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_4
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_9 .. :try_end_9} :catch_7
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 885
    .line 886
    .line 887
    :catch_4
    :cond_27
    :goto_e
    :try_start_a
    iget v0, v1, Lbyp;->q:I

    .line 888
    .line 889
    int-to-long v2, v0

    .line 890
    invoke-virtual {v5, v2, v3}, Lbym;->c(J)V

    .line 891
    .line 892
    .line 893
    invoke-direct {v1, v5}, Lbyp;->s(Lbym;)V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_a .. :try_end_a} :catch_7
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 894
    .line 895
    .line 896
    goto/16 :goto_10

    .line 897
    .line 898
    :catch_5
    move-exception v0

    .line 899
    :try_start_b
    new-instance v2, Ljava/lang/UnsupportedOperationException;

    .line 900
    .line 901
    const-string v4, "Failed to read EXIF from HEIF file. Given stream is either malformed or unsupported."

    .line 902
    .line 903
    invoke-direct {v2, v4, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 904
    .line 905
    .line 906
    throw v2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 907
    :catchall_4
    move-exception v0

    .line 908
    :try_start_c
    invoke-virtual {v3}, Landroid/media/MediaMetadataRetriever;->release()V
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_6
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_c .. :try_end_c} :catch_7
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 909
    .line 910
    .line 911
    :catch_6
    :try_start_d
    throw v0

    .line 912
    :cond_28
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 913
    .line 914
    const-string v2, "Reading EXIF from HEIC files is supported from SDK 28 and above"

    .line 915
    .line 916
    invoke-direct {v0, v2}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 917
    .line 918
    .line 919
    throw v0

    .line 920
    :cond_29
    new-instance v0, Lbym;

    .line 921
    .line 922
    invoke-direct {v0, v4}, Lbym;-><init>(Ljava/io/InputStream;)V

    .line 923
    .line 924
    .line 925
    iget v2, v1, Lbyp;->n:I

    .line 926
    .line 927
    if-ne v2, v3, :cond_2a

    .line 928
    .line 929
    const/4 v4, 0x0

    .line 930
    invoke-direct {v1, v0, v4, v4}, Lbyp;->j(Lbym;II)V

    .line 931
    .line 932
    .line 933
    goto/16 :goto_10

    .line 934
    .line 935
    :cond_2a
    if-ne v2, v10, :cond_2b

    .line 936
    .line 937
    invoke-direct {v1, v0}, Lbyp;->k(Lbym;)V

    .line 938
    .line 939
    .line 940
    goto/16 :goto_10

    .line 941
    .line 942
    :cond_2b
    if-ne v2, v11, :cond_2d

    .line 943
    .line 944
    const/16 v2, 0x54

    .line 945
    .line 946
    invoke-virtual {v0, v2}, Lbym;->b(I)V

    .line 947
    .line 948
    .line 949
    new-array v2, v3, [B

    .line 950
    .line 951
    new-array v4, v3, [B

    .line 952
    .line 953
    new-array v3, v3, [B

    .line 954
    .line 955
    invoke-virtual {v0, v2}, Lbym;->readFully([B)V

    .line 956
    .line 957
    .line 958
    invoke-virtual {v0, v4}, Lbym;->readFully([B)V

    .line 959
    .line 960
    .line 961
    invoke-virtual {v0, v3}, Lbym;->readFully([B)V

    .line 962
    .line 963
    .line 964
    invoke-static {v2}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 965
    .line 966
    .line 967
    move-result-object v2

    .line 968
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->getInt()I

    .line 969
    .line 970
    .line 971
    move-result v2

    .line 972
    invoke-static {v4}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 973
    .line 974
    .line 975
    move-result-object v4

    .line 976
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getInt()I

    .line 977
    .line 978
    .line 979
    move-result v4

    .line 980
    invoke-static {v3}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 981
    .line 982
    .line 983
    move-result-object v3

    .line 984
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->getInt()I

    .line 985
    .line 986
    .line 987
    move-result v3

    .line 988
    new-array v4, v4, [B

    .line 989
    .line 990
    iget v5, v0, Lbym;->b:I

    .line 991
    .line 992
    sub-int v5, v2, v5

    .line 993
    .line 994
    invoke-virtual {v0, v5}, Lbym;->b(I)V

    .line 995
    .line 996
    .line 997
    invoke-virtual {v0, v4}, Lbym;->readFully([B)V

    .line 998
    .line 999
    .line 1000
    new-instance v5, Lbym;

    .line 1001
    .line 1002
    invoke-direct {v5, v4}, Lbym;-><init>([B)V

    .line 1003
    .line 1004
    .line 1005
    invoke-direct {v1, v5, v2, v8}, Lbyp;->j(Lbym;II)V

    .line 1006
    .line 1007
    .line 1008
    iget v2, v0, Lbym;->b:I

    .line 1009
    .line 1010
    sub-int/2addr v3, v2

    .line 1011
    invoke-virtual {v0, v3}, Lbym;->b(I)V

    .line 1012
    .line 1013
    .line 1014
    sget-object v2, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 1015
    .line 1016
    iput-object v2, v0, Lbym;->c:Ljava/nio/ByteOrder;

    .line 1017
    .line 1018
    invoke-virtual {v0}, Lbym;->readInt()I

    .line 1019
    .line 1020
    .line 1021
    move-result v2

    .line 1022
    const/4 v3, 0x0

    .line 1023
    :goto_f
    if-ge v3, v2, :cond_2e

    .line 1024
    .line 1025
    invoke-virtual {v0}, Lbym;->readUnsignedShort()I

    .line 1026
    .line 1027
    .line 1028
    move-result v4

    .line 1029
    invoke-virtual {v0}, Lbym;->readUnsignedShort()I

    .line 1030
    .line 1031
    .line 1032
    move-result v5

    .line 1033
    sget-object v8, Lbyp;->V:Lwnk;

    .line 1034
    .line 1035
    iget v8, v8, Lwnk;->b:I

    .line 1036
    .line 1037
    if-ne v4, v8, :cond_2c

    .line 1038
    .line 1039
    invoke-virtual {v0}, Lbym;->readShort()S

    .line 1040
    .line 1041
    .line 1042
    move-result v2

    .line 1043
    invoke-virtual {v0}, Lbym;->readShort()S

    .line 1044
    .line 1045
    .line 1046
    move-result v0

    .line 1047
    iget-object v3, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 1048
    .line 1049
    invoke-static {v2, v3}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v2

    .line 1053
    iget-object v3, v1, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 1054
    .line 1055
    invoke-static {v0, v3}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 1056
    .line 1057
    .line 1058
    move-result-object v0

    .line 1059
    iget-object v3, v1, Lbyp;->K:[Ljava/util/HashMap;

    .line 1060
    .line 1061
    const/16 v16, 0x0

    .line 1062
    .line 1063
    aget-object v4, v3, v16

    .line 1064
    .line 1065
    invoke-virtual {v4, v6, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1066
    .line 1067
    .line 1068
    aget-object v2, v3, v16

    .line 1069
    .line 1070
    invoke-virtual {v2, v7, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1071
    .line 1072
    .line 1073
    goto :goto_10

    .line 1074
    :cond_2c
    invoke-virtual {v0, v5}, Lbym;->b(I)V

    .line 1075
    .line 1076
    .line 1077
    add-int/lit8 v3, v3, 0x1

    .line 1078
    .line 1079
    goto :goto_f

    .line 1080
    :cond_2d
    if-ne v2, v9, :cond_2e

    .line 1081
    .line 1082
    invoke-direct {v1, v0}, Lbyp;->l(Lbym;)V
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_7
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_d .. :try_end_d} :catch_7
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 1083
    .line 1084
    .line 1085
    goto :goto_10

    .line 1086
    :catchall_5
    move-exception v0

    .line 1087
    invoke-direct {v1}, Lbyp;->i()V

    .line 1088
    .line 1089
    .line 1090
    throw v0

    .line 1091
    :catch_7
    :cond_2e
    :goto_10
    invoke-direct {v1}, Lbyp;->i()V

    .line 1092
    .line 1093
    .line 1094
    return-void
.end method

.method private final p(Lbym;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lbyp;->B(Lbym;)Ljava/nio/ByteOrder;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 6
    .line 7
    iput-object v0, p1, Lbym;->c:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    invoke-virtual {p1}, Lbym;->readUnsignedShort()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget p0, p0, Lbyp;->n:I

    .line 14
    .line 15
    const/4 v1, 0x7

    .line 16
    if-eq p0, v1, :cond_0

    .line 17
    .line 18
    const/16 v1, 0xa

    .line 19
    .line 20
    if-eq p0, v1, :cond_0

    .line 21
    .line 22
    const/16 p0, 0x2a

    .line 23
    .line 24
    if-eq v0, p0, :cond_0

    .line 25
    .line 26
    new-instance p0, Ljava/io/IOException;

    .line 27
    .line 28
    invoke-static {v0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const-string v0, "Invalid start code: "

    .line 37
    .line 38
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :cond_0
    invoke-virtual {p1}, Lbym;->readInt()I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    const/16 v0, 0x8

    .line 51
    .line 52
    if-lt p0, v0, :cond_2

    .line 53
    .line 54
    add-int/lit8 p0, p0, -0x8

    .line 55
    .line 56
    if-lez p0, :cond_1

    .line 57
    .line 58
    invoke-virtual {p1, p0}, Lbym;->b(I)V

    .line 59
    .line 60
    .line 61
    :cond_1
    return-void

    .line 62
    :cond_2
    new-instance p1, Ljava/io/IOException;

    .line 63
    .line 64
    const-string v0, "Invalid first Ifd offset: "

    .line 65
    .line 66
    invoke-static {p0, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw p1
.end method

.method private final q([BI)V
    .locals 2

    .line 1
    new-instance v0, Lbym;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p1, v1}, Lbym;-><init>([B[B)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, v0}, Lbyp;->p(Lbym;)V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0, v0, p2}, Lbyp;->y(Lbym;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final r(ILjava/lang/String;Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v0, p0, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/HashMap;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    aget-object v0, p0, p1

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    aget-object v0, p0, p1

    .line 20
    .line 21
    invoke-virtual {v0, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lbyn;

    .line 26
    .line 27
    invoke-virtual {v0, p3, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    aget-object p0, p0, p1

    .line 31
    .line 32
    invoke-virtual {p0, p2}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method private final s(Lbym;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    const-string v1, "Compression"

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Lbyn;

    .line 13
    .line 14
    if-eqz v1, :cond_4

    .line 15
    .line 16
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    const/4 v2, 0x6

    .line 23
    const/4 v3, 0x1

    .line 24
    if-eq v1, v3, :cond_1

    .line 25
    .line 26
    if-eq v1, v2, :cond_0

    .line 27
    .line 28
    const/4 v4, 0x7

    .line 29
    if-eq v1, v4, :cond_1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-direct {p0, p1, v0}, Lbyp;->m(Lbym;Ljava/util/HashMap;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    const-string v1, "BitsPerSample"

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lbyn;

    .line 43
    .line 44
    if-eqz v1, :cond_5

    .line 45
    .line 46
    iget-object v4, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 47
    .line 48
    invoke-virtual {v1, v4}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, [I

    .line 53
    .line 54
    sget-object v4, Lbyp;->a:[I

    .line 55
    .line 56
    invoke-static {v4, v1}, Ljava/util/Arrays;->equals([I[I)Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-nez v5, :cond_3

    .line 61
    .line 62
    iget v5, p0, Lbyp;->n:I

    .line 63
    .line 64
    const/4 v6, 0x3

    .line 65
    if-ne v5, v6, :cond_5

    .line 66
    .line 67
    const-string v5, "PhotometricInterpretation"

    .line 68
    .line 69
    invoke-virtual {v0, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    check-cast v5, Lbyn;

    .line 74
    .line 75
    if-eqz v5, :cond_5

    .line 76
    .line 77
    iget-object v6, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 78
    .line 79
    invoke-virtual {v5, v6}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    if-ne v5, v3, :cond_2

    .line 84
    .line 85
    sget-object v2, Lbyp;->b:[I

    .line 86
    .line 87
    invoke-static {v1, v2}, Ljava/util/Arrays;->equals([I[I)Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-nez v1, :cond_3

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_2
    if-ne v5, v2, :cond_5

    .line 95
    .line 96
    invoke-static {v1, v4}, Ljava/util/Arrays;->equals([I[I)Z

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    if-eqz v1, :cond_5

    .line 101
    .line 102
    :cond_3
    invoke-direct {p0, p1, v0}, Lbyp;->n(Lbym;Ljava/util/HashMap;)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_4
    invoke-direct {p0, p1, v0}, Lbyp;->m(Lbym;Ljava/util/HashMap;)V

    .line 107
    .line 108
    .line 109
    :cond_5
    :goto_0
    return-void
.end method

.method private final t(II)V
    .locals 6

    .line 1
    iget-object v0, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v1, v0, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    aget-object v1, v0, p2

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    aget-object v1, v0, p1

    .line 20
    .line 21
    const-string v2, "ImageLength"

    .line 22
    .line 23
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lbyn;

    .line 28
    .line 29
    aget-object v3, v0, p1

    .line 30
    .line 31
    const-string v4, "ImageWidth"

    .line 32
    .line 33
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lbyn;

    .line 38
    .line 39
    aget-object v5, v0, p2

    .line 40
    .line 41
    invoke-virtual {v5, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Lbyn;

    .line 46
    .line 47
    aget-object v5, v0, p2

    .line 48
    .line 49
    invoke-virtual {v5, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Lbyn;

    .line 54
    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    if-eqz v3, :cond_0

    .line 58
    .line 59
    if-eqz v2, :cond_0

    .line 60
    .line 61
    if-eqz v4, :cond_0

    .line 62
    .line 63
    iget-object v5, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 64
    .line 65
    invoke-virtual {v1, v5}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    iget-object v5, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 70
    .line 71
    invoke-virtual {v3, v5}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    iget-object v5, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 76
    .line 77
    invoke-virtual {v2, v5}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 82
    .line 83
    invoke-virtual {v4, p0}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 84
    .line 85
    .line 86
    move-result p0

    .line 87
    if-ge v1, v2, :cond_0

    .line 88
    .line 89
    if-ge v3, p0, :cond_0

    .line 90
    .line 91
    aget-object p0, v0, p1

    .line 92
    .line 93
    aget-object v1, v0, p2

    .line 94
    .line 95
    aput-object v1, v0, p1

    .line 96
    .line 97
    aput-object p0, v0, p2

    .line 98
    .line 99
    :cond_0
    return-void
.end method

.method private final u()V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x5

    .line 3
    invoke-direct {p0, v0, v1}, Lbyp;->t(II)V

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x4

    .line 7
    invoke-direct {p0, v0, v2}, Lbyp;->t(II)V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0, v1, v2}, Lbyp;->t(II)V

    .line 11
    .line 12
    .line 13
    iget-object v3, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    aget-object v5, v3, v4

    .line 17
    .line 18
    const-string v6, "PixelXDimension"

    .line 19
    .line 20
    invoke-virtual {v5, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, Lbyn;

    .line 25
    .line 26
    aget-object v4, v3, v4

    .line 27
    .line 28
    const-string v6, "PixelYDimension"

    .line 29
    .line 30
    invoke-virtual {v4, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Lbyn;

    .line 35
    .line 36
    const-string v6, "ImageWidth"

    .line 37
    .line 38
    const-string v7, "ImageLength"

    .line 39
    .line 40
    if-eqz v5, :cond_0

    .line 41
    .line 42
    if-eqz v4, :cond_0

    .line 43
    .line 44
    aget-object v8, v3, v0

    .line 45
    .line 46
    invoke-virtual {v8, v6, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    aget-object v5, v3, v0

    .line 50
    .line 51
    invoke-virtual {v5, v7, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    :cond_0
    aget-object v4, v3, v2

    .line 55
    .line 56
    invoke-virtual {v4}, Ljava/util/HashMap;->isEmpty()Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-eqz v4, :cond_1

    .line 61
    .line 62
    aget-object v4, v3, v1

    .line 63
    .line 64
    invoke-direct {p0, v4}, Lbyp;->w(Ljava/util/HashMap;)Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    if-eqz v4, :cond_1

    .line 69
    .line 70
    aget-object v4, v3, v1

    .line 71
    .line 72
    aput-object v4, v3, v2

    .line 73
    .line 74
    new-instance v4, Ljava/util/HashMap;

    .line 75
    .line 76
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 77
    .line 78
    .line 79
    aput-object v4, v3, v1

    .line 80
    .line 81
    :cond_1
    aget-object v3, v3, v2

    .line 82
    .line 83
    invoke-direct {p0, v3}, Lbyp;->w(Ljava/util/HashMap;)Z

    .line 84
    .line 85
    .line 86
    const-string v3, "ThumbnailOrientation"

    .line 87
    .line 88
    const-string v4, "Orientation"

    .line 89
    .line 90
    invoke-direct {p0, v0, v3, v4}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    const-string v5, "ThumbnailImageLength"

    .line 94
    .line 95
    invoke-direct {p0, v0, v5, v7}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    const-string v8, "ThumbnailImageWidth"

    .line 99
    .line 100
    invoke-direct {p0, v0, v8, v6}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-direct {p0, v1, v3, v4}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-direct {p0, v1, v5, v7}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-direct {p0, v1, v8, v6}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-direct {p0, v2, v4, v3}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-direct {p0, v2, v7, v5}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    invoke-direct {p0, v2, v6, v8}, Lbyp;->r(ILjava/lang/String;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    return-void
.end method

.method private static v(Ljava/io/FileDescriptor;)Z
    .locals 3

    .line 1
    :try_start_0
    sget v0, Landroid/system/OsConstants;->SEEK_CUR:I

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    invoke-static {p0, v1, v2, v0}, Landroid/system/Os;->lseek(Ljava/io/FileDescriptor;JI)J
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :catch_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method private final w(Ljava/util/HashMap;)Z
    .locals 2

    .line 1
    const-string v0, "ImageLength"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lbyn;

    .line 8
    .line 9
    const-string v1, "ImageWidth"

    .line 10
    .line 11
    invoke-virtual {p1, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lbyn;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p1, p0}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    const/16 p1, 0x200

    .line 34
    .line 35
    if-gt v0, p1, :cond_0

    .line 36
    .line 37
    if-gt p0, p1, :cond_0

    .line 38
    .line 39
    const/4 p0, 0x1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/4 p0, 0x0

    .line 42
    :goto_0
    return p0
.end method

.method private final x(Lbym;)V
    .locals 4

    .line 1
    invoke-direct {p0, p1}, Lbyp;->p(Lbym;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-direct {p0, p1, v0}, Lbyp;->y(Lbym;I)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, p1, v0}, Lbyp;->z(Lbym;I)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x5

    .line 12
    invoke-direct {p0, p1, v0}, Lbyp;->z(Lbym;I)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x4

    .line 16
    invoke-direct {p0, p1, v0}, Lbyp;->z(Lbym;I)V

    .line 17
    .line 18
    .line 19
    invoke-direct {p0}, Lbyp;->u()V

    .line 20
    .line 21
    .line 22
    iget p1, p0, Lbyp;->n:I

    .line 23
    .line 24
    const/16 v0, 0x8

    .line 25
    .line 26
    if-ne p1, v0, :cond_0

    .line 27
    .line 28
    iget-object p1, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 29
    .line 30
    const/4 v0, 0x1

    .line 31
    aget-object v1, p1, v0

    .line 32
    .line 33
    const-string v2, "MakerNote"

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lbyn;

    .line 40
    .line 41
    if-eqz v1, :cond_0

    .line 42
    .line 43
    iget-object v1, v1, Lbyn;->d:[B

    .line 44
    .line 45
    new-instance v2, Lbym;

    .line 46
    .line 47
    const/4 v3, 0x0

    .line 48
    invoke-direct {v2, v1, v3}, Lbym;-><init>([B[B)V

    .line 49
    .line 50
    .line 51
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 52
    .line 53
    iput-object v1, v2, Lbym;->c:Ljava/nio/ByteOrder;

    .line 54
    .line 55
    const/4 v1, 0x6

    .line 56
    invoke-virtual {v2, v1}, Lbym;->b(I)V

    .line 57
    .line 58
    .line 59
    const/16 v1, 0x9

    .line 60
    .line 61
    invoke-direct {p0, v2, v1}, Lbyp;->y(Lbym;I)V

    .line 62
    .line 63
    .line 64
    aget-object p0, p1, v1

    .line 65
    .line 66
    const-string v1, "ColorSpace"

    .line 67
    .line 68
    invoke-virtual {p0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lbyn;

    .line 73
    .line 74
    if-eqz p0, :cond_0

    .line 75
    .line 76
    aget-object p1, p1, v0

    .line 77
    .line 78
    invoke-virtual {p1, v1, p0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    :cond_0
    return-void
.end method

.method private final y(Lbym;I)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget v3, v1, Lbym;->b:I

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    iget-object v4, v0, Lbyp;->L:Ljava/util/Set;

    .line 14
    .line 15
    invoke-interface {v4, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    invoke-virtual {v1}, Lbym;->readShort()S

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-lez v3, :cond_20

    .line 23
    .line 24
    const/4 v6, 0x0

    .line 25
    :goto_0
    const/4 v9, 0x4

    .line 26
    if-ge v6, v3, :cond_1e

    .line 27
    .line 28
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 29
    .line 30
    .line 31
    move-result v10

    .line 32
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 33
    .line 34
    .line 35
    move-result v11

    .line 36
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 37
    .line 38
    .line 39
    move-result v14

    .line 40
    iget v12, v1, Lbym;->b:I

    .line 41
    .line 42
    int-to-long v12, v12

    .line 43
    sget-object v15, Lbyp;->C:[Ljava/util/HashMap;

    .line 44
    .line 45
    aget-object v15, v15, v2

    .line 46
    .line 47
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v10

    .line 51
    invoke-virtual {v15, v10}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v15

    .line 55
    check-cast v15, Lwnk;

    .line 56
    .line 57
    const-wide/16 v16, 0x0

    .line 58
    .line 59
    const/4 v7, 0x7

    .line 60
    if-eqz v15, :cond_0

    .line 61
    .line 62
    if-lez v11, :cond_9

    .line 63
    .line 64
    sget-object v5, Lbyp;->g:[I

    .line 65
    .line 66
    array-length v8, v5

    .line 67
    const/16 v8, 0xe

    .line 68
    .line 69
    if-lt v11, v8, :cond_1

    .line 70
    .line 71
    :cond_0
    move/from16 v18, v9

    .line 72
    .line 73
    move-wide/from16 v7, v16

    .line 74
    .line 75
    const/4 v5, 0x0

    .line 76
    move v9, v6

    .line 77
    goto :goto_5

    .line 78
    :cond_1
    iget v8, v15, Lwnk;->c:I

    .line 79
    .line 80
    if-eq v8, v7, :cond_7

    .line 81
    .line 82
    if-eq v11, v7, :cond_7

    .line 83
    .line 84
    if-eq v8, v11, :cond_7

    .line 85
    .line 86
    iget v7, v15, Lwnk;->a:I

    .line 87
    .line 88
    if-eq v7, v11, :cond_5

    .line 89
    .line 90
    if-eq v8, v9, :cond_3

    .line 91
    .line 92
    if-ne v7, v9, :cond_2

    .line 93
    .line 94
    move v7, v9

    .line 95
    move/from16 v18, v7

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_2
    move/from16 v18, v9

    .line 99
    .line 100
    goto :goto_2

    .line 101
    :cond_3
    move/from16 v18, v9

    .line 102
    .line 103
    :goto_1
    const/4 v9, 0x3

    .line 104
    if-eq v11, v9, :cond_6

    .line 105
    .line 106
    :goto_2
    const/16 v9, 0x9

    .line 107
    .line 108
    if-eq v8, v9, :cond_4

    .line 109
    .line 110
    if-ne v7, v9, :cond_a

    .line 111
    .line 112
    :cond_4
    const/16 v7, 0x8

    .line 113
    .line 114
    if-eq v11, v7, :cond_6

    .line 115
    .line 116
    goto :goto_4

    .line 117
    :cond_5
    move/from16 v18, v9

    .line 118
    .line 119
    :cond_6
    const/4 v7, 0x7

    .line 120
    goto :goto_3

    .line 121
    :cond_7
    move/from16 v18, v9

    .line 122
    .line 123
    :goto_3
    if-ne v11, v7, :cond_8

    .line 124
    .line 125
    move v11, v8

    .line 126
    :cond_8
    int-to-long v7, v14

    .line 127
    aget v5, v5, v11

    .line 128
    .line 129
    move v9, v6

    .line 130
    int-to-long v5, v5

    .line 131
    mul-long/2addr v7, v5

    .line 132
    cmp-long v5, v7, v16

    .line 133
    .line 134
    if-ltz v5, :cond_b

    .line 135
    .line 136
    const-wide/32 v5, 0x7fffffff

    .line 137
    .line 138
    .line 139
    cmp-long v5, v7, v5

    .line 140
    .line 141
    if-gtz v5, :cond_b

    .line 142
    .line 143
    const/4 v5, 0x1

    .line 144
    goto :goto_5

    .line 145
    :cond_9
    move/from16 v18, v9

    .line 146
    .line 147
    :cond_a
    :goto_4
    move v9, v6

    .line 148
    move-wide/from16 v7, v16

    .line 149
    .line 150
    :cond_b
    const/4 v5, 0x0

    .line 151
    :goto_5
    const-wide/16 v19, 0x4

    .line 152
    .line 153
    add-long v12, v12, v19

    .line 154
    .line 155
    if-nez v5, :cond_c

    .line 156
    .line 157
    invoke-virtual {v1, v12, v13}, Lbym;->c(J)V

    .line 158
    .line 159
    .line 160
    move/from16 v19, v3

    .line 161
    .line 162
    move/from16 v20, v9

    .line 163
    .line 164
    goto/16 :goto_c

    .line 165
    .line 166
    :cond_c
    cmp-long v5, v7, v19

    .line 167
    .line 168
    const-string v6, "Compression"

    .line 169
    .line 170
    if-lez v5, :cond_10

    .line 171
    .line 172
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    move/from16 v19, v3

    .line 177
    .line 178
    iget v3, v0, Lbyp;->n:I

    .line 179
    .line 180
    move/from16 v20, v9

    .line 181
    .line 182
    const/4 v9, 0x7

    .line 183
    if-ne v3, v9, :cond_f

    .line 184
    .line 185
    iget-object v3, v15, Lwnk;->d:Ljava/lang/Object;

    .line 186
    .line 187
    const-string v9, "MakerNote"

    .line 188
    .line 189
    invoke-virtual {v9, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result v9

    .line 193
    if-eqz v9, :cond_d

    .line 194
    .line 195
    iput v5, v0, Lbyp;->N:I

    .line 196
    .line 197
    goto :goto_7

    .line 198
    :cond_d
    const/4 v9, 0x6

    .line 199
    if-ne v2, v9, :cond_f

    .line 200
    .line 201
    const-string v9, "ThumbnailImage"

    .line 202
    .line 203
    invoke-virtual {v9, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    if-eqz v3, :cond_e

    .line 208
    .line 209
    iput v5, v0, Lbyp;->O:I

    .line 210
    .line 211
    iput v14, v0, Lbyp;->P:I

    .line 212
    .line 213
    iget-object v3, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 214
    .line 215
    const/4 v9, 0x6

    .line 216
    invoke-static {v9, v3}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 217
    .line 218
    .line 219
    move-result-object v3

    .line 220
    iget v9, v0, Lbyp;->O:I

    .line 221
    .line 222
    move/from16 v21, v14

    .line 223
    .line 224
    move-object/from16 v22, v15

    .line 225
    .line 226
    int-to-long v14, v9

    .line 227
    iget-object v9, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 228
    .line 229
    invoke-static {v14, v15, v9}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 230
    .line 231
    .line 232
    move-result-object v9

    .line 233
    iget v14, v0, Lbyp;->P:I

    .line 234
    .line 235
    int-to-long v14, v14

    .line 236
    iget-object v2, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 237
    .line 238
    invoke-static {v14, v15, v2}, Lbyn;->e(JLjava/nio/ByteOrder;)Lbyn;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    iget-object v14, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 243
    .line 244
    aget-object v15, v14, v18

    .line 245
    .line 246
    invoke-virtual {v15, v6, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    aget-object v3, v14, v18

    .line 250
    .line 251
    const-string v15, "JPEGInterchangeFormat"

    .line 252
    .line 253
    invoke-virtual {v3, v15, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    aget-object v3, v14, v18

    .line 257
    .line 258
    const-string v9, "JPEGInterchangeFormatLength"

    .line 259
    .line 260
    invoke-virtual {v3, v9, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    goto :goto_6

    .line 264
    :cond_e
    move/from16 v21, v14

    .line 265
    .line 266
    move-object/from16 v22, v15

    .line 267
    .line 268
    :goto_6
    const/4 v9, 0x6

    .line 269
    goto :goto_8

    .line 270
    :cond_f
    :goto_7
    move/from16 v21, v14

    .line 271
    .line 272
    move-object/from16 v22, v15

    .line 273
    .line 274
    move/from16 v9, p2

    .line 275
    .line 276
    :goto_8
    int-to-long v2, v5

    .line 277
    invoke-virtual {v1, v2, v3}, Lbym;->c(J)V

    .line 278
    .line 279
    .line 280
    goto :goto_9

    .line 281
    :cond_10
    move/from16 v19, v3

    .line 282
    .line 283
    move/from16 v20, v9

    .line 284
    .line 285
    move/from16 v21, v14

    .line 286
    .line 287
    move-object/from16 v22, v15

    .line 288
    .line 289
    move/from16 v9, p2

    .line 290
    .line 291
    :goto_9
    sget-object v2, Lbyp;->F:Ljava/util/HashMap;

    .line 292
    .line 293
    invoke-virtual {v2, v10}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    check-cast v2, Ljava/lang/Integer;

    .line 298
    .line 299
    if-eqz v2, :cond_17

    .line 300
    .line 301
    const/4 v3, 0x3

    .line 302
    if-eq v11, v3, :cond_14

    .line 303
    .line 304
    move/from16 v3, v18

    .line 305
    .line 306
    if-eq v11, v3, :cond_13

    .line 307
    .line 308
    const/16 v7, 0x8

    .line 309
    .line 310
    if-eq v11, v7, :cond_12

    .line 311
    .line 312
    const/16 v9, 0x9

    .line 313
    .line 314
    if-eq v11, v9, :cond_11

    .line 315
    .line 316
    const/16 v3, 0xd

    .line 317
    .line 318
    if-eq v11, v3, :cond_11

    .line 319
    .line 320
    const-wide/16 v5, -0x1

    .line 321
    .line 322
    goto :goto_b

    .line 323
    :cond_11
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 324
    .line 325
    .line 326
    move-result v3

    .line 327
    goto :goto_a

    .line 328
    :cond_12
    invoke-virtual {v1}, Lbym;->readShort()S

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    goto :goto_a

    .line 333
    :cond_13
    invoke-virtual {v1}, Lbym;->a()J

    .line 334
    .line 335
    .line 336
    move-result-wide v5

    .line 337
    goto :goto_b

    .line 338
    :cond_14
    invoke-virtual {v1}, Lbym;->readUnsignedShort()I

    .line 339
    .line 340
    .line 341
    move-result v3

    .line 342
    :goto_a
    int-to-long v5, v3

    .line 343
    :goto_b
    cmp-long v3, v5, v16

    .line 344
    .line 345
    if-lez v3, :cond_16

    .line 346
    .line 347
    iget v3, v1, Lbym;->d:I

    .line 348
    .line 349
    const/4 v7, -0x1

    .line 350
    if-eq v3, v7, :cond_15

    .line 351
    .line 352
    int-to-long v7, v3

    .line 353
    cmp-long v3, v5, v7

    .line 354
    .line 355
    if-gez v3, :cond_16

    .line 356
    .line 357
    :cond_15
    long-to-int v3, v5

    .line 358
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    invoke-interface {v4, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 363
    .line 364
    .line 365
    move-result v3

    .line 366
    if-nez v3, :cond_16

    .line 367
    .line 368
    invoke-virtual {v1, v5, v6}, Lbym;->c(J)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    invoke-direct {v0, v1, v2}, Lbyp;->y(Lbym;I)V

    .line 376
    .line 377
    .line 378
    :cond_16
    invoke-virtual {v1, v12, v13}, Lbym;->c(J)V

    .line 379
    .line 380
    .line 381
    goto/16 :goto_c

    .line 382
    .line 383
    :cond_17
    iget v2, v1, Lbym;->b:I

    .line 384
    .line 385
    iget v3, v0, Lbyp;->q:I

    .line 386
    .line 387
    add-int/2addr v2, v3

    .line 388
    long-to-int v3, v7

    .line 389
    new-array v3, v3, [B

    .line 390
    .line 391
    invoke-virtual {v1, v3}, Lbym;->readFully([B)V

    .line 392
    .line 393
    .line 394
    int-to-long v7, v2

    .line 395
    move-wide v13, v12

    .line 396
    new-instance v12, Lbyn;

    .line 397
    .line 398
    move-object/from16 v17, v3

    .line 399
    .line 400
    move-wide v15, v7

    .line 401
    move-wide v7, v13

    .line 402
    move/from16 v14, v21

    .line 403
    .line 404
    move-object/from16 v2, v22

    .line 405
    .line 406
    move v13, v11

    .line 407
    invoke-direct/range {v12 .. v17}, Lbyn;-><init>(IIJ[B)V

    .line 408
    .line 409
    .line 410
    iget-object v3, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 411
    .line 412
    aget-object v3, v3, v9

    .line 413
    .line 414
    iget-object v2, v2, Lwnk;->d:Ljava/lang/Object;

    .line 415
    .line 416
    invoke-virtual {v3, v2, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    const-string v3, "DNGVersion"

    .line 420
    .line 421
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 422
    .line 423
    .line 424
    move-result v3

    .line 425
    if-eqz v3, :cond_18

    .line 426
    .line 427
    const/4 v3, 0x3

    .line 428
    iput v3, v0, Lbyp;->n:I

    .line 429
    .line 430
    :cond_18
    const-string v3, "Make"

    .line 431
    .line 432
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 433
    .line 434
    .line 435
    move-result v3

    .line 436
    if-nez v3, :cond_19

    .line 437
    .line 438
    const-string v3, "Model"

    .line 439
    .line 440
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 441
    .line 442
    .line 443
    move-result v3

    .line 444
    if-eqz v3, :cond_1a

    .line 445
    .line 446
    :cond_19
    iget-object v3, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 447
    .line 448
    invoke-virtual {v12, v3}, Lbyn;->l(Ljava/nio/ByteOrder;)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v3

    .line 452
    const-string v5, "PENTAX"

    .line 453
    .line 454
    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 455
    .line 456
    .line 457
    move-result v3

    .line 458
    if-nez v3, :cond_1b

    .line 459
    .line 460
    :cond_1a
    invoke-virtual {v6, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 461
    .line 462
    .line 463
    move-result v2

    .line 464
    if-eqz v2, :cond_1c

    .line 465
    .line 466
    iget-object v2, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 467
    .line 468
    invoke-virtual {v12, v2}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 469
    .line 470
    .line 471
    move-result v2

    .line 472
    const v3, 0xffff

    .line 473
    .line 474
    .line 475
    if-ne v2, v3, :cond_1c

    .line 476
    .line 477
    :cond_1b
    const/16 v2, 0x8

    .line 478
    .line 479
    iput v2, v0, Lbyp;->n:I

    .line 480
    .line 481
    :cond_1c
    iget v2, v1, Lbym;->b:I

    .line 482
    .line 483
    int-to-long v2, v2

    .line 484
    cmp-long v2, v2, v7

    .line 485
    .line 486
    if-eqz v2, :cond_1d

    .line 487
    .line 488
    invoke-virtual {v1, v7, v8}, Lbym;->c(J)V

    .line 489
    .line 490
    .line 491
    :cond_1d
    :goto_c
    add-int/lit8 v6, v20, 0x1

    .line 492
    .line 493
    int-to-short v6, v6

    .line 494
    move/from16 v2, p2

    .line 495
    .line 496
    move/from16 v3, v19

    .line 497
    .line 498
    goto/16 :goto_0

    .line 499
    .line 500
    :cond_1e
    const-wide/16 v16, 0x0

    .line 501
    .line 502
    invoke-virtual {v1}, Lbym;->readInt()I

    .line 503
    .line 504
    .line 505
    move-result v2

    .line 506
    int-to-long v5, v2

    .line 507
    cmp-long v3, v5, v16

    .line 508
    .line 509
    if-lez v3, :cond_20

    .line 510
    .line 511
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 512
    .line 513
    .line 514
    move-result-object v2

    .line 515
    invoke-interface {v4, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    move-result v2

    .line 519
    if-nez v2, :cond_20

    .line 520
    .line 521
    invoke-virtual {v1, v5, v6}, Lbym;->c(J)V

    .line 522
    .line 523
    .line 524
    iget-object v2, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 525
    .line 526
    const/4 v3, 0x4

    .line 527
    aget-object v4, v2, v3

    .line 528
    .line 529
    invoke-virtual {v4}, Ljava/util/HashMap;->isEmpty()Z

    .line 530
    .line 531
    .line 532
    move-result v4

    .line 533
    if-eqz v4, :cond_1f

    .line 534
    .line 535
    invoke-direct {v0, v1, v3}, Lbyp;->y(Lbym;I)V

    .line 536
    .line 537
    .line 538
    goto :goto_d

    .line 539
    :cond_1f
    const/4 v3, 0x5

    .line 540
    aget-object v2, v2, v3

    .line 541
    .line 542
    invoke-virtual {v2}, Ljava/util/HashMap;->isEmpty()Z

    .line 543
    .line 544
    .line 545
    move-result v2

    .line 546
    if-eqz v2, :cond_20

    .line 547
    .line 548
    invoke-direct {v0, v1, v3}, Lbyp;->y(Lbym;I)V

    .line 549
    .line 550
    .line 551
    :cond_20
    :goto_d
    return-void
.end method

.method private final z(Lbym;I)V
    .locals 11

    .line 1
    iget-object v0, p0, Lbyp;->K:[Ljava/util/HashMap;

    .line 2
    .line 3
    aget-object v1, v0, p2

    .line 4
    .line 5
    const-string v2, "DefaultCropSize"

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Lbyn;

    .line 12
    .line 13
    aget-object v2, v0, p2

    .line 14
    .line 15
    const-string v3, "SensorTopBorder"

    .line 16
    .line 17
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lbyn;

    .line 22
    .line 23
    aget-object v3, v0, p2

    .line 24
    .line 25
    const-string v4, "SensorLeftBorder"

    .line 26
    .line 27
    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lbyn;

    .line 32
    .line 33
    aget-object v4, v0, p2

    .line 34
    .line 35
    const-string v5, "SensorBottomBorder"

    .line 36
    .line 37
    invoke-virtual {v4, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, Lbyn;

    .line 42
    .line 43
    aget-object v5, v0, p2

    .line 44
    .line 45
    const-string v6, "SensorRightBorder"

    .line 46
    .line 47
    invoke-virtual {v5, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    check-cast v5, Lbyn;

    .line 52
    .line 53
    const-string v6, "ImageWidth"

    .line 54
    .line 55
    const-string v7, "ImageLength"

    .line 56
    .line 57
    if-eqz v1, :cond_3

    .line 58
    .line 59
    iget p1, v1, Lbyn;->a:I

    .line 60
    .line 61
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 62
    .line 63
    const/4 v3, 0x1

    .line 64
    const/4 v4, 0x0

    .line 65
    const/4 v5, 0x2

    .line 66
    const-string v8, "ExifInterface"

    .line 67
    .line 68
    const-string v9, "Invalid crop size values. cropSize="

    .line 69
    .line 70
    const/4 v10, 0x5

    .line 71
    if-ne p1, v10, :cond_1

    .line 72
    .line 73
    invoke-virtual {v1, v2}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p1, [Lbyo;

    .line 78
    .line 79
    if-eqz p1, :cond_0

    .line 80
    .line 81
    array-length v1, p1

    .line 82
    if-ne v1, v5, :cond_0

    .line 83
    .line 84
    aget-object v1, p1, v4

    .line 85
    .line 86
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 87
    .line 88
    invoke-static {v1, v2}, Lbyn;->g(Lbyo;Ljava/nio/ByteOrder;)Lbyn;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    aget-object p1, p1, v3

    .line 93
    .line 94
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 95
    .line 96
    invoke-static {p1, p0}, Lbyn;->g(Lbyo;Ljava/nio/ByteOrder;)Lbyn;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :cond_0
    invoke-static {p1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-virtual {v9, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-static {v8, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :cond_1
    invoke-virtual {v1, v2}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, [I

    .line 122
    .line 123
    if-eqz p1, :cond_2

    .line 124
    .line 125
    array-length v1, p1

    .line 126
    if-ne v1, v5, :cond_2

    .line 127
    .line 128
    aget v1, p1, v4

    .line 129
    .line 130
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 131
    .line 132
    invoke-static {v1, v2}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    aget p1, p1, v3

    .line 137
    .line 138
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 139
    .line 140
    invoke-static {p1, p0}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    :goto_0
    aget-object p1, v0, p2

    .line 145
    .line 146
    invoke-virtual {p1, v6, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    aget-object p1, v0, p2

    .line 150
    .line 151
    invoke-virtual {p1, v7, p0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :cond_2
    invoke-static {p1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-virtual {v9, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-static {v8, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :cond_3
    if-eqz v2, :cond_4

    .line 172
    .line 173
    if-eqz v3, :cond_4

    .line 174
    .line 175
    if-eqz v4, :cond_4

    .line 176
    .line 177
    if-eqz v5, :cond_4

    .line 178
    .line 179
    iget-object p1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 180
    .line 181
    invoke-virtual {v2, p1}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 182
    .line 183
    .line 184
    move-result p1

    .line 185
    iget-object v1, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 186
    .line 187
    invoke-virtual {v4, v1}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 188
    .line 189
    .line 190
    move-result v1

    .line 191
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 192
    .line 193
    invoke-virtual {v5, v2}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    iget-object v4, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 198
    .line 199
    invoke-virtual {v3, v4}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 200
    .line 201
    .line 202
    move-result v3

    .line 203
    if-le v1, p1, :cond_6

    .line 204
    .line 205
    if-le v2, v3, :cond_6

    .line 206
    .line 207
    iget-object v4, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 208
    .line 209
    sub-int/2addr v1, p1

    .line 210
    invoke-static {v1, v4}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 215
    .line 216
    sub-int/2addr v2, v3

    .line 217
    invoke-static {v2, p0}, Lbyn;->i(ILjava/nio/ByteOrder;)Lbyn;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    aget-object v1, v0, p2

    .line 222
    .line 223
    invoke-virtual {v1, v7, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    aget-object p1, v0, p2

    .line 227
    .line 228
    invoke-virtual {p1, v6, p0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :cond_4
    aget-object v1, v0, p2

    .line 233
    .line 234
    invoke-virtual {v1, v7}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    check-cast v1, Lbyn;

    .line 239
    .line 240
    aget-object v2, v0, p2

    .line 241
    .line 242
    invoke-virtual {v2, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v2

    .line 246
    check-cast v2, Lbyn;

    .line 247
    .line 248
    if-eqz v1, :cond_5

    .line 249
    .line 250
    if-nez v2, :cond_6

    .line 251
    .line 252
    :cond_5
    aget-object v1, v0, p2

    .line 253
    .line 254
    const-string v2, "JPEGInterchangeFormat"

    .line 255
    .line 256
    invoke-virtual {v1, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    check-cast v1, Lbyn;

    .line 261
    .line 262
    aget-object v0, v0, p2

    .line 263
    .line 264
    const-string v2, "JPEGInterchangeFormatLength"

    .line 265
    .line 266
    invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    check-cast v0, Lbyn;

    .line 271
    .line 272
    if-eqz v1, :cond_6

    .line 273
    .line 274
    if-eqz v0, :cond_6

    .line 275
    .line 276
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 277
    .line 278
    invoke-virtual {v1, v2}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    iget-object v2, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 283
    .line 284
    invoke-virtual {v0, v2}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    int-to-long v2, v1

    .line 289
    invoke-virtual {p1, v2, v3}, Lbym;->c(J)V

    .line 290
    .line 291
    .line 292
    new-array v0, v0, [B

    .line 293
    .line 294
    invoke-virtual {p1, v0}, Lbym;->readFully([B)V

    .line 295
    .line 296
    .line 297
    new-instance p1, Lbym;

    .line 298
    .line 299
    invoke-direct {p1, v0}, Lbym;-><init>([B)V

    .line 300
    .line 301
    .line 302
    invoke-direct {p0, p1, v1, p2}, Lbyp;->j(Lbym;II)V

    .line 303
    .line 304
    .line 305
    :cond_6
    :goto_1
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;D)D
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lbyp;->h(Ljava/lang/String;)Lbyn;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    :try_start_0
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    invoke-virtual {p1, p0}, Lbyn;->a(Ljava/nio/ByteOrder;)D

    .line 10
    .line 11
    .line 12
    move-result-wide p2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    :catch_0
    :cond_0
    return-wide p2
.end method

.method public final c(Ljava/lang/String;I)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lbyp;->h(Ljava/lang/String;)Lbyn;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    :try_start_0
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    invoke-virtual {p1, p0}, Lbyn;->b(Ljava/nio/ByteOrder;)I

    .line 10
    .line 11
    .line 12
    move-result p2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    :catch_0
    :cond_0
    return p2
.end method

.method public final d(Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    if-eqz p1, :cond_5

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lbyp;->h(Ljava/lang/String;)Lbyn;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_4

    .line 9
    .line 10
    const-string v2, "GPSTimeStamp"

    .line 11
    .line 12
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_2

    .line 17
    .line 18
    iget p1, v0, Lbyn;->a:I

    .line 19
    .line 20
    const/4 v2, 0x5

    .line 21
    const-string v3, "ExifInterface"

    .line 22
    .line 23
    if-eq p1, v2, :cond_0

    .line 24
    .line 25
    const/16 v2, 0xa

    .line 26
    .line 27
    if-eq p1, v2, :cond_0

    .line 28
    .line 29
    const-string p0, "GPS Timestamp format is not rational. format="

    .line 30
    .line 31
    invoke-static {p1, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {v3, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 40
    .line 41
    invoke-virtual {v0, p0}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, [Lbyo;

    .line 46
    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    array-length p1, p0

    .line 50
    const/4 v0, 0x3

    .line 51
    if-ne p1, v0, :cond_1

    .line 52
    .line 53
    const/4 p1, 0x0

    .line 54
    aget-object v1, p0, p1

    .line 55
    .line 56
    iget-wide v2, v1, Lbyo;->a:J

    .line 57
    .line 58
    long-to-float v2, v2

    .line 59
    iget-wide v3, v1, Lbyo;->b:J

    .line 60
    .line 61
    long-to-float v1, v3

    .line 62
    div-float/2addr v2, v1

    .line 63
    float-to-int v1, v2

    .line 64
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    new-array v0, v0, [Ljava/lang/Object;

    .line 69
    .line 70
    aput-object v1, v0, p1

    .line 71
    .line 72
    const/4 p1, 0x1

    .line 73
    aget-object v1, p0, p1

    .line 74
    .line 75
    iget-wide v2, v1, Lbyo;->a:J

    .line 76
    .line 77
    long-to-float v2, v2

    .line 78
    iget-wide v3, v1, Lbyo;->b:J

    .line 79
    .line 80
    long-to-float v1, v3

    .line 81
    div-float/2addr v2, v1

    .line 82
    float-to-int v1, v2

    .line 83
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    aput-object v1, v0, p1

    .line 88
    .line 89
    const/4 p1, 0x2

    .line 90
    aget-object p0, p0, p1

    .line 91
    .line 92
    iget-wide v1, p0, Lbyo;->a:J

    .line 93
    .line 94
    long-to-float v1, v1

    .line 95
    iget-wide v2, p0, Lbyo;->b:J

    .line 96
    .line 97
    long-to-float p0, v2

    .line 98
    div-float/2addr v1, p0

    .line 99
    float-to-int p0, v1

    .line 100
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    aput-object p0, v0, p1

    .line 105
    .line 106
    const-string p0, "%02d:%02d:%02d"

    .line 107
    .line 108
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    goto :goto_0

    .line 113
    :cond_1
    invoke-static {p0}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    const-string p1, "Invalid GPS Timestamp array. array="

    .line 122
    .line 123
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    invoke-static {v3, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 128
    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_2
    sget-object v2, Lbyp;->E:Ljava/util/Set;

    .line 132
    .line 133
    invoke-interface {v2, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result p1

    .line 137
    if-eqz p1, :cond_3

    .line 138
    .line 139
    :try_start_0
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 140
    .line 141
    invoke-virtual {v0, p0}, Lbyn;->a(Ljava/nio/ByteOrder;)D

    .line 142
    .line 143
    .line 144
    move-result-wide p0

    .line 145
    invoke-static {p0, p1}, Ljava/lang/Double;->toString(D)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 149
    goto :goto_0

    .line 150
    :cond_3
    iget-object p0, p0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 151
    .line 152
    invoke-virtual {v0, p0}, Lbyn;->l(Ljava/nio/ByteOrder;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    :catch_0
    :cond_4
    :goto_0
    return-object v1

    .line 157
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 158
    .line 159
    const-string p1, "tag shouldn\'t be null"

    .line 160
    .line 161
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    throw p0
.end method

.method public final e(Ljava/lang/String;Ljava/lang/String;)V
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    if-eqz v1, :cond_22

    .line 8
    .line 9
    const-string v3, "ISOSpeedRatings"

    .line 10
    .line 11
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, 0x1

    .line 16
    if-ne v4, v3, :cond_0

    .line 17
    .line 18
    const-string v1, "PhotographicSensitivity"

    .line 19
    .line 20
    :cond_0
    const-string v5, "/"

    .line 21
    .line 22
    if-eqz v2, :cond_b

    .line 23
    .line 24
    sget-object v7, Lbyp;->E:Ljava/util/Set;

    .line 25
    .line 26
    invoke-interface {v7, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v7

    .line 30
    const-string v8, "ExifInterface"

    .line 31
    .line 32
    const-string v9, " : "

    .line 33
    .line 34
    const-string v10, "Invalid value for "

    .line 35
    .line 36
    if-eqz v7, :cond_5

    .line 37
    .line 38
    invoke-virtual {v2, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 39
    .line 40
    .line 41
    move-result v7

    .line 42
    if-nez v7, :cond_5

    .line 43
    .line 44
    :try_start_0
    invoke-static {v2}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 45
    .line 46
    .line 47
    move-result-wide v11

    .line 48
    const-wide/high16 v13, 0x43e0000000000000L    # 9.223372036854776E18

    .line 49
    .line 50
    cmpl-double v7, v11, v13

    .line 51
    .line 52
    const-wide/16 v15, 0x0

    .line 53
    .line 54
    const-wide/16 v13, 0x1

    .line 55
    .line 56
    if-gez v7, :cond_3

    .line 57
    .line 58
    const-wide/high16 v17, -0x3c20000000000000L    # -9.223372036854776E18

    .line 59
    .line 60
    cmpg-double v7, v11, v17

    .line 61
    .line 62
    if-lez v7, :cond_3

    .line 63
    .line 64
    invoke-static {v11, v12}, Ljava/lang/Math;->abs(D)D

    .line 65
    .line 66
    .line 67
    move-result-wide v17

    .line 68
    const-wide v19, 0x3e45798ee2308c3aL    # 1.0E-8

    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    mul-double v19, v19, v17

    .line 74
    .line 75
    const-wide/16 v21, 0x0

    .line 76
    .line 77
    move-wide/from16 v23, v13

    .line 78
    .line 79
    move-wide/from16 v27, v17

    .line 80
    .line 81
    move-wide/from16 v25, v21

    .line 82
    .line 83
    move-wide/from16 v21, v23

    .line 84
    .line 85
    move-wide/from16 v13, v25

    .line 86
    .line 87
    :goto_0
    const-wide/high16 v29, 0x3ff0000000000000L    # 1.0

    .line 88
    .line 89
    rem-double v31, v27, v29

    .line 90
    .line 91
    div-double v29, v29, v31

    .line 92
    .line 93
    sub-double v6, v27, v31

    .line 94
    .line 95
    double-to-long v6, v6

    .line 96
    mul-long v27, v6, v13

    .line 97
    .line 98
    add-long v3, v27, v21

    .line 99
    .line 100
    move-wide/from16 v21, v6

    .line 101
    .line 102
    long-to-double v6, v3

    .line 103
    mul-long v21, v21, v23

    .line 104
    .line 105
    move-wide/from16 v27, v6

    .line 106
    .line 107
    add-long v6, v21, v25

    .line 108
    .line 109
    move-wide/from16 v21, v11

    .line 110
    .line 111
    long-to-double v11, v6

    .line 112
    div-double v11, v11, v27

    .line 113
    .line 114
    sub-double v11, v17, v11

    .line 115
    .line 116
    invoke-static {v11, v12}, Ljava/lang/Math;->abs(D)D

    .line 117
    .line 118
    .line 119
    move-result-wide v11

    .line 120
    cmpl-double v11, v11, v19

    .line 121
    .line 122
    if-gtz v11, :cond_2

    .line 123
    .line 124
    new-instance v11, Lbyo;

    .line 125
    .line 126
    cmpg-double v12, v21, v15

    .line 127
    .line 128
    if-gez v12, :cond_1

    .line 129
    .line 130
    neg-long v6, v6

    .line 131
    :cond_1
    invoke-direct {v11, v6, v7, v3, v4}, Lbyo;-><init>(JJ)V

    .line 132
    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_2
    move-wide/from16 v11, v21

    .line 136
    .line 137
    move-wide/from16 v25, v23

    .line 138
    .line 139
    move-wide/from16 v27, v29

    .line 140
    .line 141
    move-wide/from16 v23, v6

    .line 142
    .line 143
    move-wide/from16 v21, v13

    .line 144
    .line 145
    move-wide v13, v3

    .line 146
    goto :goto_0

    .line 147
    :cond_3
    move-wide/from16 v21, v11

    .line 148
    .line 149
    cmpl-double v3, v21, v15

    .line 150
    .line 151
    if-lez v3, :cond_4

    .line 152
    .line 153
    const-wide v3, 0x7fffffffffffffffL

    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_4
    const-wide/high16 v3, -0x8000000000000000L

    .line 160
    .line 161
    :goto_1
    new-instance v11, Lbyo;

    .line 162
    .line 163
    invoke-direct {v11, v3, v4, v13, v14}, Lbyo;-><init>(JJ)V

    .line 164
    .line 165
    .line 166
    :goto_2
    invoke-virtual {v11}, Lbyo;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 170
    goto/16 :goto_4

    .line 171
    .line 172
    :catch_0
    invoke-static {v2, v1, v10, v9}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :cond_5
    const-string v3, "GPSTimeStamp"

    .line 181
    .line 182
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    if-eqz v3, :cond_7

    .line 187
    .line 188
    sget-object v3, Lbyp;->G:Ljava/util/regex/Pattern;

    .line 189
    .line 190
    invoke-virtual {v3, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    .line 195
    .line 196
    .line 197
    move-result v4

    .line 198
    if-nez v4, :cond_6

    .line 199
    .line 200
    invoke-static {v2, v1, v10, v9}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 205
    .line 206
    .line 207
    return-void

    .line 208
    :cond_6
    new-instance v2, Ljava/lang/StringBuilder;

    .line 209
    .line 210
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 211
    .line 212
    .line 213
    const/4 v4, 0x1

    .line 214
    invoke-virtual {v3, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v6

    .line 218
    invoke-static {v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 219
    .line 220
    .line 221
    move-result v4

    .line 222
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    const-string v4, "/1,"

    .line 226
    .line 227
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 228
    .line 229
    .line 230
    const/4 v6, 0x2

    .line 231
    invoke-virtual {v3, v6}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v7

    .line 235
    invoke-static {v7}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 236
    .line 237
    .line 238
    move-result v6

    .line 239
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 240
    .line 241
    .line 242
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 243
    .line 244
    .line 245
    const/4 v4, 0x3

    .line 246
    invoke-virtual {v3, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    const-string v3, "/1"

    .line 258
    .line 259
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    goto :goto_4

    .line 267
    :cond_7
    const-string v3, "DateTime"

    .line 268
    .line 269
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    if-nez v3, :cond_8

    .line 274
    .line 275
    const-string v3, "DateTimeOriginal"

    .line 276
    .line 277
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 278
    .line 279
    .line 280
    move-result v3

    .line 281
    if-nez v3, :cond_8

    .line 282
    .line 283
    const-string v3, "DateTimeDigitized"

    .line 284
    .line 285
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    move-result v3

    .line 289
    if-eqz v3, :cond_b

    .line 290
    .line 291
    :cond_8
    sget-object v3, Lbyp;->H:Ljava/util/regex/Pattern;

    .line 292
    .line 293
    invoke-virtual {v3, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 294
    .line 295
    .line 296
    move-result-object v3

    .line 297
    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    .line 298
    .line 299
    .line 300
    move-result v3

    .line 301
    sget-object v4, Lbyp;->I:Ljava/util/regex/Pattern;

    .line 302
    .line 303
    invoke-virtual {v4, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    .line 308
    .line 309
    .line 310
    move-result v4

    .line 311
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 312
    .line 313
    .line 314
    move-result v6

    .line 315
    const/16 v7, 0x13

    .line 316
    .line 317
    if-ne v6, v7, :cond_a

    .line 318
    .line 319
    if-nez v3, :cond_9

    .line 320
    .line 321
    if-eqz v4, :cond_a

    .line 322
    .line 323
    goto :goto_3

    .line 324
    :cond_9
    if-eqz v4, :cond_b

    .line 325
    .line 326
    :goto_3
    const-string v3, "-"

    .line 327
    .line 328
    const-string v4, ":"

    .line 329
    .line 330
    invoke-virtual {v2, v3, v4}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    goto :goto_4

    .line 335
    :cond_a
    invoke-static {v2, v1, v10, v9}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 340
    .line 341
    .line 342
    return-void

    .line 343
    :cond_b
    :goto_4
    const-string v3, "Xmp"

    .line 344
    .line 345
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 346
    .line 347
    .line 348
    move-result v4

    .line 349
    const/4 v6, 0x0

    .line 350
    if-eqz v4, :cond_10

    .line 351
    .line 352
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 353
    .line 354
    aget-object v7, v4, v6

    .line 355
    .line 356
    invoke-virtual {v7, v3}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 357
    .line 358
    .line 359
    move-result v7

    .line 360
    if-nez v7, :cond_c

    .line 361
    .line 362
    const/4 v7, 0x5

    .line 363
    aget-object v4, v4, v7

    .line 364
    .line 365
    invoke-virtual {v4, v3}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    move-result v3

    .line 369
    if-nez v3, :cond_c

    .line 370
    .line 371
    move v3, v6

    .line 372
    goto :goto_5

    .line 373
    :cond_c
    const/4 v3, 0x1

    .line 374
    :goto_5
    iget v4, v0, Lbyp;->n:I

    .line 375
    .line 376
    invoke-static {v4}, Lbyp;->f(I)I

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    const/4 v7, 0x2

    .line 381
    if-ne v4, v7, :cond_d

    .line 382
    .line 383
    iget-object v4, v0, Lbyp;->r:Lbyn;

    .line 384
    .line 385
    if-nez v4, :cond_e

    .line 386
    .line 387
    if-eqz v3, :cond_e

    .line 388
    .line 389
    const/4 v3, 0x1

    .line 390
    const/4 v4, 0x2

    .line 391
    :cond_d
    const/4 v7, 0x3

    .line 392
    if-ne v4, v7, :cond_10

    .line 393
    .line 394
    if-nez v3, :cond_10

    .line 395
    .line 396
    :cond_e
    if-eqz v2, :cond_f

    .line 397
    .line 398
    invoke-static {v2}, Lbyn;->c(Ljava/lang/String;)Lbyn;

    .line 399
    .line 400
    .line 401
    move-result-object v1

    .line 402
    goto :goto_6

    .line 403
    :cond_f
    const/4 v1, 0x0

    .line 404
    :goto_6
    iput-object v1, v0, Lbyp;->r:Lbyn;

    .line 405
    .line 406
    return-void

    .line 407
    :cond_10
    move v3, v6

    .line 408
    :goto_7
    sget-object v4, Lbyp;->aa:[[Lwnk;

    .line 409
    .line 410
    array-length v4, v4

    .line 411
    const/16 v4, 0xa

    .line 412
    .line 413
    if-ge v3, v4, :cond_21

    .line 414
    .line 415
    const/4 v7, 0x4

    .line 416
    if-ne v3, v7, :cond_12

    .line 417
    .line 418
    iget-boolean v3, v0, Lbyp;->o:Z

    .line 419
    .line 420
    if-nez v3, :cond_11

    .line 421
    .line 422
    move-object v9, v5

    .line 423
    move/from16 p1, v6

    .line 424
    .line 425
    goto/16 :goto_14

    .line 426
    .line 427
    :cond_11
    move v3, v7

    .line 428
    :cond_12
    sget-object v7, Lbyp;->D:[Ljava/util/HashMap;

    .line 429
    .line 430
    aget-object v7, v7, v3

    .line 431
    .line 432
    invoke-virtual {v7, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v7

    .line 436
    check-cast v7, Lwnk;

    .line 437
    .line 438
    if-eqz v7, :cond_20

    .line 439
    .line 440
    if-nez v2, :cond_13

    .line 441
    .line 442
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 443
    .line 444
    aget-object v4, v4, v3

    .line 445
    .line 446
    invoke-virtual {v4, v1}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    goto/16 :goto_12

    .line 450
    .line 451
    :cond_13
    invoke-static {v2}, Lbyp;->g(Ljava/lang/String;)Landroid/util/Pair;

    .line 452
    .line 453
    .line 454
    move-result-object v8

    .line 455
    iget-object v9, v8, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast v9, Ljava/lang/Integer;

    .line 458
    .line 459
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 460
    .line 461
    .line 462
    move-result v9

    .line 463
    iget v10, v7, Lwnk;->c:I

    .line 464
    .line 465
    const/4 v11, -0x1

    .line 466
    if-eq v10, v9, :cond_16

    .line 467
    .line 468
    iget-object v9, v8, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 469
    .line 470
    check-cast v9, Ljava/lang/Integer;

    .line 471
    .line 472
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 473
    .line 474
    .line 475
    move-result v9

    .line 476
    if-eq v10, v9, :cond_16

    .line 477
    .line 478
    iget v7, v7, Lwnk;->a:I

    .line 479
    .line 480
    if-eq v7, v11, :cond_15

    .line 481
    .line 482
    iget-object v9, v8, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 483
    .line 484
    check-cast v9, Ljava/lang/Integer;

    .line 485
    .line 486
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 487
    .line 488
    .line 489
    move-result v9

    .line 490
    if-eq v7, v9, :cond_14

    .line 491
    .line 492
    iget-object v8, v8, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 493
    .line 494
    check-cast v8, Ljava/lang/Integer;

    .line 495
    .line 496
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 497
    .line 498
    .line 499
    move-result v8

    .line 500
    if-ne v7, v8, :cond_15

    .line 501
    .line 502
    :cond_14
    move v10, v7

    .line 503
    goto :goto_8

    .line 504
    :cond_15
    const/4 v4, 0x1

    .line 505
    if-eq v10, v4, :cond_1f

    .line 506
    .line 507
    const/4 v4, 0x7

    .line 508
    if-eq v10, v4, :cond_1e

    .line 509
    .line 510
    const/4 v7, 0x2

    .line 511
    if-ne v10, v7, :cond_20

    .line 512
    .line 513
    goto/16 :goto_11

    .line 514
    .line 515
    :cond_16
    :goto_8
    const-string v8, ","

    .line 516
    .line 517
    packed-switch v10, :pswitch_data_0

    .line 518
    .line 519
    .line 520
    :pswitch_0
    goto/16 :goto_12

    .line 521
    .line 522
    :pswitch_1
    invoke-virtual {v2, v8, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object v8

    .line 526
    array-length v14, v8

    .line 527
    new-array v9, v14, [Lbyo;

    .line 528
    .line 529
    move v10, v6

    .line 530
    :goto_9
    if-ge v10, v14, :cond_17

    .line 531
    .line 532
    aget-object v12, v8, v10

    .line 533
    .line 534
    invoke-virtual {v12, v5, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 535
    .line 536
    .line 537
    move-result-object v12

    .line 538
    new-instance v13, Lbyo;

    .line 539
    .line 540
    aget-object v15, v12, v6

    .line 541
    .line 542
    move/from16 p1, v6

    .line 543
    .line 544
    invoke-static {v15}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 545
    .line 546
    .line 547
    move-result-wide v6

    .line 548
    double-to-long v6, v6

    .line 549
    const/16 v31, 0x1

    .line 550
    .line 551
    aget-object v12, v12, v31

    .line 552
    .line 553
    move/from16 p2, v4

    .line 554
    .line 555
    move-object/from16 v19, v5

    .line 556
    .line 557
    invoke-static {v12}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 558
    .line 559
    .line 560
    move-result-wide v4

    .line 561
    double-to-long v4, v4

    .line 562
    invoke-direct {v13, v6, v7, v4, v5}, Lbyo;-><init>(JJ)V

    .line 563
    .line 564
    .line 565
    aput-object v13, v9, v10

    .line 566
    .line 567
    add-int/lit8 v10, v10, 0x1

    .line 568
    .line 569
    move/from16 v6, p1

    .line 570
    .line 571
    move/from16 v4, p2

    .line 572
    .line 573
    move-object/from16 v5, v19

    .line 574
    .line 575
    goto :goto_9

    .line 576
    :cond_17
    move/from16 p2, v4

    .line 577
    .line 578
    move-object/from16 v19, v5

    .line 579
    .line 580
    move/from16 p1, v6

    .line 581
    .line 582
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 583
    .line 584
    aget-object v4, v4, v3

    .line 585
    .line 586
    iget-object v5, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 587
    .line 588
    sget-object v6, Lbyp;->g:[I

    .line 589
    .line 590
    aget v6, v6, p2

    .line 591
    .line 592
    mul-int/2addr v6, v14

    .line 593
    new-array v6, v6, [B

    .line 594
    .line 595
    invoke-static {v6}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 596
    .line 597
    .line 598
    move-result-object v6

    .line 599
    invoke-virtual {v6, v5}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 600
    .line 601
    .line 602
    move/from16 v5, p1

    .line 603
    .line 604
    :goto_a
    if-ge v5, v14, :cond_18

    .line 605
    .line 606
    aget-object v7, v9, v5

    .line 607
    .line 608
    iget-wide v10, v7, Lbyo;->a:J

    .line 609
    .line 610
    long-to-int v8, v10

    .line 611
    invoke-virtual {v6, v8}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 612
    .line 613
    .line 614
    iget-wide v7, v7, Lbyo;->b:J

    .line 615
    .line 616
    long-to-int v7, v7

    .line 617
    invoke-virtual {v6, v7}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 618
    .line 619
    .line 620
    add-int/lit8 v5, v5, 0x1

    .line 621
    .line 622
    goto :goto_a

    .line 623
    :cond_18
    new-instance v12, Lbyn;

    .line 624
    .line 625
    const-wide/16 v15, -0x1

    .line 626
    .line 627
    invoke-virtual {v6}, Ljava/nio/ByteBuffer;->array()[B

    .line 628
    .line 629
    .line 630
    move-result-object v17

    .line 631
    const/16 v13, 0xa

    .line 632
    .line 633
    invoke-direct/range {v12 .. v17}, Lbyn;-><init>(IIJ[B)V

    .line 634
    .line 635
    .line 636
    invoke-virtual {v4, v1, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    goto :goto_d

    .line 640
    :pswitch_2
    move-object/from16 v19, v5

    .line 641
    .line 642
    move/from16 p1, v6

    .line 643
    .line 644
    invoke-virtual {v2, v8, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 645
    .line 646
    .line 647
    move-result-object v4

    .line 648
    array-length v7, v4

    .line 649
    new-array v5, v7, [I

    .line 650
    .line 651
    :goto_b
    if-ge v6, v7, :cond_19

    .line 652
    .line 653
    aget-object v8, v4, v6

    .line 654
    .line 655
    invoke-static {v8}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 656
    .line 657
    .line 658
    move-result v8

    .line 659
    aput v8, v5, v6

    .line 660
    .line 661
    add-int/lit8 v6, v6, 0x1

    .line 662
    .line 663
    goto :goto_b

    .line 664
    :cond_19
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 665
    .line 666
    aget-object v4, v4, v3

    .line 667
    .line 668
    iget-object v6, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 669
    .line 670
    sget-object v8, Lbyp;->g:[I

    .line 671
    .line 672
    const/16 v9, 0x9

    .line 673
    .line 674
    aget v8, v8, v9

    .line 675
    .line 676
    mul-int/2addr v8, v7

    .line 677
    new-array v8, v8, [B

    .line 678
    .line 679
    invoke-static {v8}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 680
    .line 681
    .line 682
    move-result-object v8

    .line 683
    invoke-virtual {v8, v6}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 684
    .line 685
    .line 686
    move/from16 v6, p1

    .line 687
    .line 688
    :goto_c
    if-ge v6, v7, :cond_1a

    .line 689
    .line 690
    aget v9, v5, v6

    .line 691
    .line 692
    invoke-virtual {v8, v9}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 693
    .line 694
    .line 695
    add-int/lit8 v6, v6, 0x1

    .line 696
    .line 697
    goto :goto_c

    .line 698
    :cond_1a
    new-instance v5, Lbyn;

    .line 699
    .line 700
    move-object v6, v8

    .line 701
    const-wide/16 v8, -0x1

    .line 702
    .line 703
    invoke-virtual {v6}, Ljava/nio/ByteBuffer;->array()[B

    .line 704
    .line 705
    .line 706
    move-result-object v10

    .line 707
    const/16 v6, 0x9

    .line 708
    .line 709
    invoke-direct/range {v5 .. v10}, Lbyn;-><init>(IIJ[B)V

    .line 710
    .line 711
    .line 712
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    :goto_d
    move-object/from16 v9, v19

    .line 716
    .line 717
    goto/16 :goto_13

    .line 718
    .line 719
    :pswitch_3
    move-object/from16 v19, v5

    .line 720
    .line 721
    move/from16 p1, v6

    .line 722
    .line 723
    invoke-virtual {v2, v8, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 724
    .line 725
    .line 726
    move-result-object v4

    .line 727
    array-length v5, v4

    .line 728
    new-array v6, v5, [Lbyo;

    .line 729
    .line 730
    move/from16 v7, p1

    .line 731
    .line 732
    :goto_e
    if-ge v7, v5, :cond_1b

    .line 733
    .line 734
    aget-object v8, v4, v7

    .line 735
    .line 736
    move-object/from16 v9, v19

    .line 737
    .line 738
    invoke-virtual {v8, v9, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 739
    .line 740
    .line 741
    move-result-object v8

    .line 742
    new-instance v10, Lbyo;

    .line 743
    .line 744
    aget-object v12, v8, p1

    .line 745
    .line 746
    invoke-static {v12}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 747
    .line 748
    .line 749
    move-result-wide v12

    .line 750
    double-to-long v12, v12

    .line 751
    const/16 v31, 0x1

    .line 752
    .line 753
    aget-object v8, v8, v31

    .line 754
    .line 755
    invoke-static {v8}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 756
    .line 757
    .line 758
    move-result-wide v14

    .line 759
    double-to-long v14, v14

    .line 760
    invoke-direct {v10, v12, v13, v14, v15}, Lbyo;-><init>(JJ)V

    .line 761
    .line 762
    .line 763
    aput-object v10, v6, v7

    .line 764
    .line 765
    add-int/lit8 v7, v7, 0x1

    .line 766
    .line 767
    goto :goto_e

    .line 768
    :cond_1b
    move-object/from16 v9, v19

    .line 769
    .line 770
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 771
    .line 772
    aget-object v4, v4, v3

    .line 773
    .line 774
    iget-object v5, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 775
    .line 776
    invoke-static {v6, v5}, Lbyn;->h([Lbyo;Ljava/nio/ByteOrder;)Lbyn;

    .line 777
    .line 778
    .line 779
    move-result-object v5

    .line 780
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 781
    .line 782
    .line 783
    goto/16 :goto_13

    .line 784
    .line 785
    :pswitch_4
    move-object v9, v5

    .line 786
    move/from16 p1, v6

    .line 787
    .line 788
    invoke-virtual {v2, v8, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 789
    .line 790
    .line 791
    move-result-object v4

    .line 792
    array-length v5, v4

    .line 793
    new-array v6, v5, [J

    .line 794
    .line 795
    move/from16 v7, p1

    .line 796
    .line 797
    :goto_f
    if-ge v7, v5, :cond_1c

    .line 798
    .line 799
    aget-object v8, v4, v7

    .line 800
    .line 801
    invoke-static {v8}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 802
    .line 803
    .line 804
    move-result-wide v10

    .line 805
    aput-wide v10, v6, v7

    .line 806
    .line 807
    add-int/lit8 v7, v7, 0x1

    .line 808
    .line 809
    goto :goto_f

    .line 810
    :cond_1c
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 811
    .line 812
    aget-object v4, v4, v3

    .line 813
    .line 814
    iget-object v5, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 815
    .line 816
    invoke-static {v6, v5}, Lbyn;->f([JLjava/nio/ByteOrder;)Lbyn;

    .line 817
    .line 818
    .line 819
    move-result-object v5

    .line 820
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 821
    .line 822
    .line 823
    goto :goto_13

    .line 824
    :pswitch_5
    move-object v9, v5

    .line 825
    move/from16 p1, v6

    .line 826
    .line 827
    invoke-virtual {v2, v8, v11}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 828
    .line 829
    .line 830
    move-result-object v4

    .line 831
    array-length v5, v4

    .line 832
    new-array v6, v5, [I

    .line 833
    .line 834
    move/from16 v7, p1

    .line 835
    .line 836
    :goto_10
    if-ge v7, v5, :cond_1d

    .line 837
    .line 838
    aget-object v8, v4, v7

    .line 839
    .line 840
    invoke-static {v8}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 841
    .line 842
    .line 843
    move-result v8

    .line 844
    aput v8, v6, v7

    .line 845
    .line 846
    add-int/lit8 v7, v7, 0x1

    .line 847
    .line 848
    goto :goto_10

    .line 849
    :cond_1d
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 850
    .line 851
    aget-object v4, v4, v3

    .line 852
    .line 853
    iget-object v5, v0, Lbyp;->M:Ljava/nio/ByteOrder;

    .line 854
    .line 855
    invoke-static {v6, v5}, Lbyn;->j([ILjava/nio/ByteOrder;)Lbyn;

    .line 856
    .line 857
    .line 858
    move-result-object v5

    .line 859
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 860
    .line 861
    .line 862
    goto :goto_13

    .line 863
    :cond_1e
    :goto_11
    :pswitch_6
    move-object v9, v5

    .line 864
    move/from16 p1, v6

    .line 865
    .line 866
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 867
    .line 868
    aget-object v4, v4, v3

    .line 869
    .line 870
    invoke-static {v2}, Lbyn;->d(Ljava/lang/String;)Lbyn;

    .line 871
    .line 872
    .line 873
    move-result-object v5

    .line 874
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 875
    .line 876
    .line 877
    goto :goto_13

    .line 878
    :cond_1f
    :pswitch_7
    move-object v9, v5

    .line 879
    move/from16 p1, v6

    .line 880
    .line 881
    iget-object v4, v0, Lbyp;->K:[Ljava/util/HashMap;

    .line 882
    .line 883
    aget-object v4, v4, v3

    .line 884
    .line 885
    invoke-static {v2}, Lbyn;->c(Ljava/lang/String;)Lbyn;

    .line 886
    .line 887
    .line 888
    move-result-object v5

    .line 889
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 890
    .line 891
    .line 892
    goto :goto_13

    .line 893
    :cond_20
    :goto_12
    move-object v9, v5

    .line 894
    move/from16 p1, v6

    .line 895
    .line 896
    :goto_13
    move v7, v3

    .line 897
    :goto_14
    const/16 v31, 0x1

    .line 898
    .line 899
    add-int/lit8 v3, v7, 0x1

    .line 900
    .line 901
    move/from16 v6, p1

    .line 902
    .line 903
    move-object v5, v9

    .line 904
    goto/16 :goto_7

    .line 905
    .line 906
    :cond_21
    return-void

    .line 907
    :cond_22
    new-instance v0, Ljava/lang/NullPointerException;

    .line 908
    .line 909
    const-string v1, "tag shouldn\'t be null"

    .line 910
    .line 911
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 912
    .line 913
    .line 914
    throw v0

    .line 915
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_0
        :pswitch_6
        :pswitch_0
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method
