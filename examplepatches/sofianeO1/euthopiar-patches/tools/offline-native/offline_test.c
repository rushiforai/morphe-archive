/*
 * offline_test: prima elaborazione vera sul chip d'immagine Snapdragon (servizio offline Qualcomm).
 *
 * Apre una sessione offline, la configura (ingresso RAW16, uscita YUV), alloca due buffer grafici,
 * riempie l'ingresso con un RAW (file o motivo di prova), manda una richiesta e salva l'uscita YUV.
 *
 * Interfaccia ricostruita da vendor.qti.hardware.camera.offlinecamera-V3-ndk.so (vedi docs/snapdragon-offline.md).
 *
 * Compilazione in Termux (pkg install clang):
 *   clang --target=aarch64-linux-android34 -O2 -o offline_test offline_test.c -lbinder_ndk -lnativewindow -lcamera2ndk -ldl -llog
 *   (se il linker non trova le librerie: aggiungi -L/system/lib64)
 * Uso (root):
 *   su -c "./offline_test mode=1 camera=2 w=4096 h=3072 in=raw.bin out=/data/adb/offline_out"
 *   in=  file RAW16 little-endian w*h (opzionale: senza, motivo di prova)
 *   meta=1  usa le caratteristiche della camera (tag standard) come metadati di configurazione
 *   settings=1  usa gli stessi metadati anche nella richiesta (invece di metadati vuoti)
 *   settings=4  richiesta = metadati del risultato di uno scatto vero (resultmeta=, default /data/adb/offline_raw/result_meta.bin)
 *   mode=   0..6 (indice tradotto dal servizio) oppure un OpMode diretto 0x8001..0x8009
 */
#include <android/binder_ibinder.h>
#include <android/binder_parcel.h>
#include <android/binder_status.h>
#include <android/hardware_buffer.h>
#include <camera/NdkCameraManager.h>
#include <camera/NdkCameraMetadata.h>
#include <dlfcn.h>
#include <errno.h>
#include <stdarg.h>
#include <pthread.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <time.h>
#include <unistd.h>

/* API di sistema non presenti negli header pubblici dell'NDK (esportate da libbinder_ndk/libnativewindow). */
AIBinder *AServiceManager_checkService(const char *instance);
void AIBinder_markVintfStability(AIBinder *binder);
void ABinderProcess_setThreadPoolMaxThreadCount(uint32_t numThreads);
void ABinderProcess_startThreadPool(void);
typedef struct native_handle {
    int version;
    int numFds;
    int numInts;
    int data[0];
} native_handle_t;
const native_handle_t *AHardwareBuffer_getNativeHandle(const AHardwareBuffer *buffer);

#define SERVICE "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraService/default"
#define D_SERVICE "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraService"
#define D_SESSION "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraSession"
#define D_CALLBACK "vendor.qti.hardware.camera.offlinecamera.IOfflineCameraCallback"
#define HASH "d67e971e13a6b0b4af5c00bf84b749b8ddbf498e"

#define FMT_RAW16 0x20
#define FMT_YUV 0x23
#define USAGE_CPU_RW 0x33ULL            /* CPU read/write often */
#define USAGE_CAMERA_READ 0x40000ULL    /* GRALLOC_USAGE_HW_CAMERA_READ */
#define USAGE_CAMERA_WRITE 0x20000ULL   /* GRALLOC_USAGE_HW_CAMERA_WRITE */

/* ---------- metadati: caratteristiche della camera in un camera_metadata_t ---------- */
typedef void camera_metadata_t;
static camera_metadata_t *(*p_allocate)(size_t, size_t);
static int (*p_add)(camera_metadata_t *, uint32_t, const void *, size_t);
static size_t (*p_size)(const camera_metadata_t *);
static const uint8_t *g_meta = NULL;
static size_t g_meta_size = 0;
static int g_use_settings = 0;
static int g_more_keys = 0, g_intent = 2, g_scene = 0, g_nr = 2;
static const char *g_result_file = "/data/adb/offline_raw/result_meta.bin";
static int g_bpsmode = -1;
static float g_bpsgain = -1.0f;
/* addtag=0xTAG:tipo:v1/v2/...  (tipo 0 byte, 1 int32, 2 float, 3 int64) aggiunto ai metadati del risultato (settings=4) */
#define MAXADD 16
static uint32_t g_add_tag[MAXADD]; static int g_add_type[MAXADD], g_add_n[MAXADD], g_nadd = 0;
static uint8_t *g_add_data[MAXADD]; static size_t g_add_total = 0;
static void parse_addtag(const char *v) {
    if (g_nadd >= MAXADD) return;
    static char buf[8192]; snprintf(buf, sizeof buf, "%s", v);
    char *sv = NULL, *sv2 = NULL; char *a = strtok_r(buf, ":", &sv), *b = strtok_r(NULL, ":", &sv), *c = strtok_r(NULL, ":", &sv);
    if (!a || !b || !c) { printf("addtag non valido: %s\n", v); return; }
    int i = g_nadd, t = atoi(b), n = 0;
    static const int sz[] = {1, 4, 4, 8};
    if (t < 0 || t > 3) return;
    g_add_tag[i] = (uint32_t)strtoul(a, NULL, 0); g_add_type[i] = t;
    g_add_data[i] = calloc(1, 1024); g_add_total += 1024;
    for (char *x = strtok_r(c, "/", &sv2); x && (n + 1) * sz[t] <= 1024; x = strtok_r(NULL, "/", &sv2), n++) {
        uint8_t *d = g_add_data[i] + n * sz[t];
        if (t == 0) *d = (uint8_t)strtol(x, NULL, 0);
        else if (t == 1) { int32_t q = (int32_t)strtol(x, NULL, 0); memcpy(d, &q, 4); }
        else if (t == 2) { float q = strtof(x, NULL); memcpy(d, &q, 4); }
        else { int64_t q = strtoll(x, NULL, 0); memcpy(d, &q, 8); }
    }
    g_add_n[i] = n; g_nadd++;
}
/* addzero=0xTAG:N  -> N byte a zero (tipo byte); addfile=0xTAG:FILE -> contenuto del file (tipo byte) */
static void parse_addzero(const char *v, int fromfile) {
    if (g_nadd >= MAXADD) return;
    char buf[512]; snprintf(buf, sizeof buf, "%s", v);
    char *c = strchr(buf, ':'); if (!c) { printf("addzero/addfile non valido: %s\n", v); return; }
    *c++ = 0; int i = g_nadd; size_t n = 0; uint8_t *d = NULL;
    if (fromfile) {
        FILE *f = fopen(c, "rb"); if (!f) { printf("addfile: non apro %s\n", c); return; }
        fseek(f, 0, SEEK_END); n = (size_t)ftell(f); fseek(f, 0, SEEK_SET);
        d = malloc(n ? n : 1); if (fread(d, 1, n, f) != n) { printf("addfile: lettura corta\n"); } fclose(f);
    } else { n = (size_t)strtoul(c, NULL, 0); d = calloc(1, n ? n : 1); }
    g_add_tag[i] = (uint32_t)strtoul(buf, NULL, 0); g_add_type[i] = 0; g_add_data[i] = d; g_add_n[i] = (int)n; g_add_total += n; g_nadd++;
}

static int load_metadata_lib(void) {
    if (p_allocate) return 1;
    void *lib = dlopen("libcamera_metadata.so", RTLD_NOW);
    if (!lib) { printf("libcamera_metadata non caricata: %s\n", dlerror()); return 0; }
    p_allocate = (camera_metadata_t * (*)(size_t, size_t)) dlsym(lib, "allocate_camera_metadata");
    p_add = (int (*)(camera_metadata_t *, uint32_t, const void *, size_t))dlsym(lib, "add_camera_metadata_entry");
    p_size = (size_t(*)(const camera_metadata_t *))dlsym(lib, "get_camera_metadata_size");
    if (!p_allocate || !p_add || !p_size) { printf("funzioni metadati mancanti\n"); return 0; }
    return 1;
}

/* Chiavi di richiesta (capture request) aggiunte ai metadati della richiesta (settings=2/3). */
static int g_have_crop = 0;
static void add_request_keys(camera_metadata_t *m, int w, int h, int *added) {
    int32_t crop[4] = {0, 0, w, h};
    if (!g_have_crop && p_add(m, 0x000D0000u /* ANDROID_SCALER_CROP_REGION */, crop, 4) == 0) (*added)++;
    if (g_more_keys) {
        uint8_t cmode = 1, edge = 2, cc = 2; /* CONTROL_MODE AUTO, EDGE HQ, COLOR_CORRECTION HQ */
        if (g_intent >= 0) { uint8_t v = (uint8_t)g_intent; if (p_add(m, 0x0001000Du /* CAPTURE_INTENT */, &v, 1) == 0) (*added)++; }
        if (g_scene >= 0) { uint8_t v = (uint8_t)g_scene; if (p_add(m, 0x00010010u /* SCENE_MODE */, &v, 1) == 0) (*added)++; }
        if (g_nr >= 0) { uint8_t v = (uint8_t)g_nr; if (p_add(m, 0x000A0000u /* NOISE_REDUCTION_MODE */, &v, 1) == 0) (*added)++; }
        if (p_add(m, 0x0001000Fu, &cmode, 1) == 0) (*added)++;
        if (p_add(m, 0x00030000u, &edge, 1) == 0) (*added)++;
        if (p_add(m, 0x00000000u, &cc, 1) == 0) (*added)++;
    }
}

static const uint8_t *g_req = NULL;
static size_t g_req_size = 0;
static ACameraMetadata *g_chars = NULL;

/* settings=2: solo chiavi di richiesta; settings=3: caratteristiche + chiavi di richiesta. */
static void build_request_metadata(int with_chars, int w, int h) {
    if (!load_metadata_lib()) return;
    int32_t n = 0;
    const uint32_t *tags = NULL;
    size_t data = 4096;
    if (with_chars && g_chars) {
        ACameraMetadata_getAllTags(g_chars, &n, &tags);
        static const size_t tsize[] = {1, 4, 4, 8, 8, 8};
        for (int i = 0; i < n; i++) {
            ACameraMetadata_const_entry e;
            if (ACameraMetadata_getConstEntry(g_chars, tags[i], &e) == ACAMERA_OK && e.type < 6) data += e.count * tsize[e.type] + 8;
        }
    }
    camera_metadata_t *m = p_allocate((size_t)n + 64, data);
    int added = 0;
    for (int i = 0; i < n; i++) {
        ACameraMetadata_const_entry e;
        if (ACameraMetadata_getConstEntry(g_chars, tags[i], &e) == ACAMERA_OK && p_add(m, e.tag, e.data.u8, e.count) == 0) added++;
    }
    int req = 0;
    add_request_keys(m, w, h, &req);
    g_req = (const uint8_t *)m;
    g_req_size = p_size(m);
    printf("metadati richiesta: %d tag caratteristiche + %d chiavi di richiesta, %zu byte\n", added, req, g_req_size);
    fflush(stdout);
}

/* ---- settings=4: metadati del risultato di uno scatto vero (file di capture_raw), tag vendor compresi ---- */
typedef struct vendor_tag_ops {
    int (*get_tag_count)(const struct vendor_tag_ops *v);
    void (*get_all_tags)(const struct vendor_tag_ops *v, uint32_t *tags);
    const char *(*get_section_name)(const struct vendor_tag_ops *v, uint32_t tag);
    const char *(*get_tag_name)(const struct vendor_tag_ops *v, uint32_t tag);
    int (*get_tag_type)(const struct vendor_tag_ops *v, uint32_t tag);
    void *reserved[8];
} vendor_tag_ops_t;
#define MAXV 4096
static uint32_t g_vtag[MAXV];
static int g_vtype[MAXV], g_nv = 0;
static int vt_count(const vendor_tag_ops_t *v) { (void)v; return g_nv; }
static void vt_all(const vendor_tag_ops_t *v, uint32_t *t) { (void)v; memcpy(t, g_vtag, sizeof(uint32_t) * (size_t)g_nv); }
static const char *vt_sec(const vendor_tag_ops_t *v, uint32_t t) { (void)v; (void)t; return "vendor"; }
static const char *vt_name(const vendor_tag_ops_t *v, uint32_t t) { (void)v; (void)t; return "tag"; }
static int vt_type(const vendor_tag_ops_t *v, uint32_t t) {
    (void)v;
    for (int i = 0; i < g_nv; i++) if (g_vtag[i] == t) return g_vtype[i];
    return -1;
}
static vendor_tag_ops_t g_vops = {vt_count, vt_all, vt_sec, vt_name, vt_type, {0}};
static int g_cfgtags = 0;
static int g_waitms = 0;
static const char *g_out_file = NULL; /* outfile= percorso esatto del file NV12 in uscita */  /* attesa prima di leggere l'uscita */
static const char *g_vtypes_file = "/data/adb/jcam/vendor_tags.txt";
/* tipi di TUTTI i tag vendor da file ('0xTAG nome tipo'), registrati in libcamera_metadata */
static void load_vendor_types(void) {
    if (!load_metadata_lib()) return;
    FILE *f = fopen(g_vtypes_file, "r");
    if (!f) { printf("tipi vendor non caricati (%s)\n", g_vtypes_file); return; }
    char line[512]; int n = 0;
    while (fgets(line, sizeof line, f) && g_nv < MAXV) {
        unsigned long t; char name[400]; int ty;
        if (sscanf(line, "%lx %399s %d", &t, name, &ty) == 3) { g_vtag[g_nv] = (uint32_t)t; g_vtype[g_nv++] = ty; n++; }
    }
    fclose(f);
    int (*p_setops)(const vendor_tag_ops_t *) = (int (*)(const vendor_tag_ops_t *))dlsym(dlopen("libcamera_metadata.so", RTLD_NOW), "set_camera_metadata_vendor_ops");
    if (p_setops) p_setops(&g_vops);
    printf("tipi vendor caricati: %d\n", n);
}

static void build_result_metadata(int w, int h) {
    if (!load_metadata_lib()) return;
    FILE *f = fopen(g_result_file, "rb");
    if (!f) { printf("file metadati risultato non trovato: %s\n", g_result_file); return; }
    fseek(f, 0, SEEK_END);
    long len = ftell(f);
    fseek(f, 0, SEEK_SET);
    uint8_t *buf = malloc((size_t)len);
    if (fread(buf, 1, (size_t)len, f) != (size_t)len) { fclose(f); return; }
    fclose(f);
    static const size_t tsize[] = {1, 4, 4, 8, 8, 8};
    /* primo giro: tipi dei tag vendor e dimensioni */
    int n = 0;
    for (long o = 0; o + 9 <= len;) {
        uint32_t tag, count; uint8_t type;
        memcpy(&tag, buf + o, 4); type = buf[o + 4]; memcpy(&count, buf + o + 5, 4);
        if (tag >= 0x80000000u && g_nv < MAXV) { g_vtag[g_nv] = tag; g_vtype[g_nv] = type; g_nv++; }
        o += 9 + (long)(count * tsize[type]);
        n++;
    }
    for (int i = 0; i < g_nadd && g_nv < MAXV; i++) { g_vtag[g_nv] = g_add_tag[i]; g_vtype[g_nv++] = g_add_type[i]; }
    /* tag interni scritti dal client (come fa l'APS OnePlus): com.qti.sensorbps.mode_index (int32), .gain (float) */
    if (g_nv + 2 <= MAXV) { g_vtag[g_nv] = 0x804f0000u; g_vtype[g_nv++] = 1; g_vtag[g_nv] = 0x804f0001u; g_vtype[g_nv++] = 2; }
    int (*p_setops)(const vendor_tag_ops_t *) = (int (*)(const vendor_tag_ops_t *))dlsym(dlopen("libcamera_metadata.so", RTLD_NOW), "set_camera_metadata_vendor_ops");
    if (p_setops) p_setops(&g_vops);
    camera_metadata_t *m = p_allocate((size_t)n + 64, (size_t)len + 4096 + g_add_total);
    int added = 0, vendor = 0, failed = 0, overridden = 0;
    for (long o = 0; o + 9 <= len;) {
        uint32_t tag, count; uint8_t type;
        memcpy(&tag, buf + o, 4); type = buf[o + 4]; memcpy(&count, buf + o + 5, 4);
        const uint8_t *data = buf + o + 9;
        o += 9 + (long)(count * tsize[type]);
        /* chiavi che il selettore del grafo controlla: valori dagli argomenti (se >= 0) */
        if (g_more_keys && ((tag == 0x0001000Du && g_intent >= 0) || (tag == 0x00010010u && g_scene >= 0) || (tag == 0x000A0000u && g_nr >= 0) ||
                            tag == 0x0001000Fu || tag == 0x00030000u || tag == 0x00000000u)) { overridden++; continue; }
        { int ov = 0; for (int i = 0; i < g_nadd; i++) if (g_add_tag[i] == tag) ov = 1; if (ov) { overridden++; continue; } }
        if (tag == 0x000D0000u) g_have_crop = 1;
        if (p_add(m, tag, data, count) == 0) { added++; if (tag >= 0x80000000u) vendor++; }
        else { failed++; if (failed <= 5) printf("tag 0x%08x (tipo %d, %u) non aggiunto\n", tag, type, count); }
    }
    free(buf);
    for (int i = 0; i < g_nadd; i++) printf("addtag 0x%08x tipo %d x%d: %s\n", g_add_tag[i], g_add_type[i], g_add_n[i], p_add(m, g_add_tag[i], g_add_data[i], (size_t)g_add_n[i]) == 0 ? "aggiunto" : "ERRORE");
    if (g_bpsmode >= 0) { int32_t v = g_bpsmode; printf("sensorbps.mode_index=%d: %s\n", v, p_add(m, 0x804f0000u, &v, 1) == 0 ? "aggiunto" : "ERRORE"); }
    if (g_bpsgain >= 0) { float v = g_bpsgain; printf("sensorbps.gain=%f: %s\n", v, p_add(m, 0x804f0001u, &v, 1) == 0 ? "aggiunto" : "ERRORE"); }
    int req = 0;
    add_request_keys(m, w, h, &req);
    g_req = (const uint8_t *)m;
    g_req_size = p_size(m);
    printf("metadati risultato: %d voci nel file, %d aggiunte (%d vendor), %d non aggiunte, %d sostituite + %d chiavi, %zu byte\n",
           n, added, vendor, failed, overridden, req, g_req_size);
    fflush(stdout);
}

static void build_metadata(const char *camera) {
    if (!load_metadata_lib()) return;
    ACameraManager *mgr = ACameraManager_create();
    ACameraMetadata *chars = NULL;
    if (ACameraManager_getCameraCharacteristics(mgr, camera, &chars) != ACAMERA_OK || !chars) {
        printf("caratteristiche camera %s non lette\n", camera);
        return;
    }
    g_chars = chars;
    int32_t n = 0;
    const uint32_t *tags = NULL;
    ACameraMetadata_getAllTags(chars, &n, &tags);
    static const size_t tsize[] = {1, 4, 4, 8, 8, 8};
    size_t data = 0;
    for (int i = 0; i < n; i++) {
        ACameraMetadata_const_entry e;
        if (ACameraMetadata_getConstEntry(chars, tags[i], &e) == ACAMERA_OK && e.type < 6) data += e.count * tsize[e.type] + 8;
    }
    camera_metadata_t *m = p_allocate((size_t)n + 64, data + 16384 + g_add_total);
    int added = 0, skipped = 0;
    for (int i = 0; i < n; i++) {
        ACameraMetadata_const_entry e;
        if (ACameraMetadata_getConstEntry(chars, tags[i], &e) != ACAMERA_OK) continue;
        if (p_add(m, e.tag, e.data.u8, e.count) == 0) added++; else skipped++;
    }
    if (g_cfgtags) {
        for (int i = 0; i < g_nadd; i++) printf("cfg addtag 0x%08x: %s\n", g_add_tag[i], p_add(m, g_add_tag[i], g_add_data[i], (size_t)g_add_n[i]) == 0 ? "aggiunto" : "ERRORE");
        if (g_bpsmode >= 0) { int32_t v = g_bpsmode; p_add(m, 0x804f0000u, &v, 1); }
    }
    g_meta = (const uint8_t *)m;
    g_meta_size = p_size(m);
    printf("metadati camera %s: %d tag aggiunti, %d saltati (vendor), %zu byte\n", camera, added, skipped, g_meta_size);
    fflush(stdout);
}

static pthread_mutex_t g_lock = PTHREAD_MUTEX_INITIALIZER;
static pthread_cond_t g_cond = PTHREAD_COND_INITIALIZER;
static int g_results = 0, g_notifies = 0;

static void msg(const char *fmt, ...) __attribute__((format(printf, 1, 2)));
static void msg(const char *fmt, ...) {
    va_list ap;
    va_start(ap, fmt);
    vprintf(fmt, ap);
    va_end(ap);
    printf("\n");
    fflush(stdout);
}

/* ---------- parcelable: intestazione con la dimensione ---------- */
static int32_t begin(AParcel *p) {
    int32_t s = AParcel_getDataPosition(p);
    AParcel_writeInt32(p, 0);
    return s;
}
static void end(AParcel *p, int32_t s) {
    int32_t e = AParcel_getDataPosition(p);
    AParcel_setDataPosition(p, s);
    AParcel_writeInt32(p, e - s);
    AParcel_setDataPosition(p, e);
}

/* CameraMetadata { byte[] metadata }: le caratteristiche (se meta=1) o un camera_metadata_t vuoto. */
static void write_metadata(AParcel *p, int use) {
    uint32_t h[12] = {48, 1, 0, 0, 0, 48, 0, 0, 48, 0, 0xffffffff, 0xffffffff};
    int32_t s = begin(p);
    if (use >= 2 && g_req) AParcel_writeByteArray(p, (const int8_t *)g_req, (int32_t)g_req_size);
    else if (use && g_meta) AParcel_writeByteArray(p, (const int8_t *)g_meta, (int32_t)g_meta_size);
    else AParcel_writeByteArray(p, (const int8_t *)h, sizeof h);
    end(p, s);
}

/* android.hardware.camera.device.Stream (V3) */
static void write_stream(AParcel *p, int id, int type, int w, int h, int fmt, uint64_t usage, const char *phys) {
    int32_t s = begin(p);
    AParcel_writeInt32(p, id);
    AParcel_writeInt32(p, type);
    AParcel_writeInt32(p, w);
    AParcel_writeInt32(p, h);
    AParcel_writeInt32(p, fmt);
    AParcel_writeInt64(p, (int64_t)usage);
    AParcel_writeInt32(p, 0);  /* dataSpace */
    AParcel_writeInt32(p, 0);  /* rotation */
    AParcel_writeString(p, phys, (int32_t)strlen(phys));
    AParcel_writeInt32(p, 0);  /* bufferSize */
    AParcel_writeInt32(p, -1); /* groupId */
    int32_t modes[1] = {0};
    AParcel_writeInt32Array(p, modes, 1); /* sensorPixelModesUsed */
    AParcel_writeInt64(p, 1);  /* dynamicRangeProfile STANDARD */
    AParcel_writeInt64(p, 0);  /* useCase DEFAULT */
    AParcel_writeInt32(p, -1); /* colorSpace */
    end(p, s);
}

/* NativeHandle { ParcelFileDescriptor[] fds; int[] ints } */
static void write_native_handle(AParcel *p, const native_handle_t *h) {
    int32_t s = begin(p);
    if (!h) {
        AParcel_writeInt32(p, 0);
        AParcel_writeInt32Array(p, NULL, 0);
    } else {
        AParcel_writeInt32(p, h->numFds);
        for (int i = 0; i < h->numFds; i++) AParcel_writeParcelFileDescriptor(p, h->data[i]);
        AParcel_writeInt32Array(p, h->data + h->numFds, h->numInts);
    }
    end(p, s);
}

/* StreamBuffer { int streamId; long bufferId; NativeHandle buffer; int status; NativeHandle acquire; NativeHandle release } */
static void write_stream_buffer(AParcel *p, int stream, int64_t id, const native_handle_t *h) {
    int32_t s = begin(p);
    AParcel_writeInt32(p, stream);
    AParcel_writeInt64(p, id);
    AParcel_writeInt32(p, 1);
    write_native_handle(p, h);
    AParcel_writeInt32(p, 0); /* BufferStatus OK */
    AParcel_writeInt32(p, 1);
    write_native_handle(p, NULL);
    AParcel_writeInt32(p, 1);
    write_native_handle(p, NULL);
    end(p, s);
}

/* OfflineFrameInfo { StreamBuffer[] buffers; int frameNumber; CameraMetadata settings } */
static void write_frame_info(AParcel *p, int stream, int64_t id, const native_handle_t *h, int frame) {
    int32_t s = begin(p);
    AParcel_writeInt32(p, 1);
    AParcel_writeInt32(p, 1);
    write_stream_buffer(p, stream, id, h);
    AParcel_writeInt32(p, frame);
    AParcel_writeInt32(p, 1);
    write_metadata(p, g_use_settings);
    end(p, s);
}

/* ---------- classi binder ---------- */
static void *on_create(void *args) { return args; }
static void on_destroy(void *ud) { (void)ud; }
static binder_status_t client_tx(AIBinder *b, transaction_code_t c, const AParcel *in, AParcel *out) {
    (void)b; (void)c; (void)in; (void)out;
    return STATUS_UNKNOWN_TRANSACTION;
}

static binder_status_t callback_tx(AIBinder *b, transaction_code_t code, const AParcel *in, AParcel *out) {
    (void)b;
    AStatus *ok = AStatus_newOk();
    if (code == 0xffffff) {
        AParcel_writeStatusHeader(out, ok);
        AParcel_writeInt32(out, 3);
    } else if (code == 0xfffffe) {
        AParcel_writeStatusHeader(out, ok);
        AParcel_writeString(out, HASH, (int32_t)strlen(HASH));
    } else {
        msg("callback dal servizio: codice %u, %d byte", code, AParcel_getDataSize(in));
        AParcel_writeStatusHeader(out, ok);
        if (code == 3) { /* requestStreamBuffers -> int stato, array vuoto */
            AParcel_writeInt32(out, 1);
            AParcel_writeInt32(out, 0);
        }
        pthread_mutex_lock(&g_lock);
        if (code == 2) g_results++;
        if (code == 1) g_notifies++;
        pthread_cond_broadcast(&g_cond);
        pthread_mutex_unlock(&g_lock);
    }
    AStatus_delete(ok);
    return STATUS_OK;
}

static int status_of(const AParcel *reply, const char *what) {
    AStatus *st = NULL;
    binder_status_t r = AParcel_readStatusHeader(reply, &st);
    int ok = r == STATUS_OK && st && AStatus_isOk(st);
    if (!ok) {
        msg("%s: errore (trasporto %d, eccezione %d, specifico %d) %s", what, r, st ? AStatus_getExceptionCode(st) : 0,
            st ? AStatus_getServiceSpecificError(st) : 0, st && AStatus_getMessage(st) ? AStatus_getMessage(st) : "");
    }
    if (st) AStatus_delete(st);
    return ok;
}

static AHardwareBuffer *alloc(int w, int h, int fmt, uint64_t usage) {
    AHardwareBuffer_Desc d = {.width = (uint32_t)w, .height = (uint32_t)h, .layers = 1, .format = (uint32_t)fmt, .usage = usage};
    AHardwareBuffer *b = NULL;
    int r = AHardwareBuffer_allocate(&d, &b);
    if (r != 0) {
        msg("allocazione buffer %dx%d formato 0x%x fallita: %d", w, h, fmt, r);
        return NULL;
    }
    AHardwareBuffer_describe(b, &d);
    msg("buffer %dx%d formato 0x%x stride %u", w, h, fmt, d.stride);
    return b;
}

int main(int argc, char **argv) {
    int mode = 1, camera = 2, w = 4096, h = 3072;
    const char *in_file = NULL, *out_dir = "/data/adb/offline_out";
    int use_meta = 0, inframe = 1, outframe = 1, reqframe = 1;
    for (int i = 1; i < argc; i++) {
        char *eq = strchr(argv[i], '=');
        if (!eq) continue;
        *eq = 0;
        const char *k = argv[i], *v = eq + 1;
        if (!strcmp(k, "mode")) mode = (int)strtol(v, NULL, 0);
        else if (!strcmp(k, "camera")) camera = atoi(v);
        else if (!strcmp(k, "w")) w = atoi(v);
        else if (!strcmp(k, "h")) h = atoi(v);
        else if (!strcmp(k, "in")) in_file = v;
        else if (!strcmp(k, "out")) out_dir = v;
        else if (!strcmp(k, "meta")) use_meta = atoi(v);
        else if (!strcmp(k, "settings")) g_use_settings = atoi(v);
        else if (!strcmp(k, "keys")) g_more_keys = atoi(v);
        else if (!strcmp(k, "intent")) g_intent = atoi(v);
        else if (!strcmp(k, "scene")) g_scene = atoi(v);
        else if (!strcmp(k, "nr")) g_nr = atoi(v);
        else if (!strcmp(k, "resultmeta")) g_result_file = v;
        else if (!strcmp(k, "bpsmode")) g_bpsmode = atoi(v);
        else if (!strcmp(k, "addtag")) parse_addtag(v);
        else if (!strcmp(k, "addzero")) parse_addzero(v, 0);
        else if (!strcmp(k, "addfile")) parse_addzero(v, 1);
        else if (!strcmp(k, "cfgtags")) g_cfgtags = atoi(v);
        else if (!strcmp(k, "waitms")) g_waitms = atoi(v);
        else if (!strcmp(k, "outfile")) g_out_file = v;
        else if (!strcmp(k, "vtypes")) g_vtypes_file = v;
        else if (!strcmp(k, "bpsgain")) g_bpsgain = strtof(v, NULL);
        else if (!strcmp(k, "inframe")) inframe = (int)strtol(v, NULL, 0);
        else if (!strcmp(k, "outframe")) outframe = (int)strtol(v, NULL, 0);
        else if (!strcmp(k, "reqframe")) reqframe = (int)strtol(v, NULL, 0);
    }
    mkdir(out_dir, 0755);
    if (strcmp(g_vtypes_file, "0")) load_vendor_types();
    if (use_meta) {
        char cam[8];
        snprintf(cam, sizeof cam, "%d", camera);
        build_metadata(cam);
    }
    if (g_use_settings == 4) build_result_metadata(w, h);
    else if (g_use_settings >= 2) build_request_metadata(g_use_settings == 3, w, h);
    msg("modo 0x%x, camera %d, %dx%d, ingresso %s", mode, camera, w, h, in_file ? in_file : "(motivo di prova)");

    ABinderProcess_setThreadPoolMaxThreadCount(2);
    ABinderProcess_startThreadPool();

    AIBinder_Class *c_service = AIBinder_Class_define(D_SERVICE, on_create, on_destroy, client_tx);
    AIBinder_Class *c_session = AIBinder_Class_define(D_SESSION, on_create, on_destroy, client_tx);
    AIBinder_Class *c_callback = AIBinder_Class_define(D_CALLBACK, on_create, on_destroy, callback_tx);

    AIBinder *svc = AServiceManager_checkService(SERVICE);
    if (!svc) { msg("servizio non trovato"); return 1; }
    AIBinder_associateClass(svc, c_service);

    AIBinder *cb = AIBinder_new(c_callback, NULL);
    AIBinder_markVintfStability(cb);

    /* buffer */
    AHardwareBuffer *bin = alloc(w, h, FMT_RAW16, USAGE_CPU_RW | USAGE_CAMERA_READ);
    AHardwareBuffer *bout = alloc(w, h, FMT_YUV, USAGE_CPU_RW | USAGE_CAMERA_WRITE);
    if (!bin || !bout) return 1;
    {
        AHardwareBuffer_Desc d;
        AHardwareBuffer_describe(bin, &d);
        uint16_t *px = NULL;
        if (AHardwareBuffer_lock(bin, AHARDWAREBUFFER_USAGE_CPU_WRITE_OFTEN, -1, NULL, (void **)&px) != 0) {
            msg("lock ingresso fallito");
            return 1;
        }
        FILE *f = in_file ? fopen(in_file, "rb") : NULL;
        for (int y = 0; y < h; y++) {
            uint16_t *row = px + (size_t)y * d.stride;
            if (f) {
                if (fread(row, 2, (size_t)w, f) != (size_t)w) { msg("file RAW troppo corto alla riga %d", y); break; }
            } else {
                for (int x = 0; x < w; x++) row[x] = (uint16_t)(64 + ((x * 900) / w) + ((y * 300) / h));
            }
        }
        if (f) fclose(f);
        AHardwareBuffer_unlock(bin, NULL);
    }
    const native_handle_t *hin = AHardwareBuffer_getNativeHandle(bin);
    const native_handle_t *hout = AHardwareBuffer_getNativeHandle(bout);
    msg("handle ingresso: %d fd, %d int; uscita: %d fd, %d int", hin->numFds, hin->numInts, hout->numFds, hout->numInts);

    /* 4: openOfflineSeesion(String, callback) */
    AIBinder *session = NULL;
    {
        AParcel *d = NULL, *r = NULL;
        AIBinder_prepareTransaction(svc, &d);
        const char *name = "euthopiar_native";
        AParcel_writeString(d, name, (int32_t)strlen(name));
        AParcel_writeStrongBinder(d, cb);
        binder_status_t t = AIBinder_transact(svc, 4, &d, &r, 0);
        if (t != STATUS_OK) { msg("apertura: trasporto %d", t); return 1; }
        if (!status_of(r, "apertura")) return 1;
        AParcel_readStrongBinder(r, &session);
        AParcel_delete(r);
    }
    if (!session) { msg("nessuna sessione"); return 1; }
    AIBinder_associateClass(session, c_session);
    msg("sessione aperta");

    /* 1: configureOfflineSession(OfflineSessionConfigureInfo) */
    {
        char phys[8];
        snprintf(phys, sizeof phys, "%d", camera);
        AParcel *d = NULL, *r = NULL;
        AIBinder_prepareTransaction(session, &d);
        AParcel_writeInt32(d, 1);
        int32_t s = begin(d);
        /* Il primo campo è l'id della camera come testo: il servizio fa atoi() e lo usa come frameworkCameraId. */
        AParcel_writeString(d, phys, (int32_t)strlen(phys));
        AParcel_writeInt32(d, 2);
        AParcel_writeInt32(d, 1);
        write_stream(d, 0, 1, w, h, FMT_RAW16, USAGE_CAMERA_READ, phys);
        AParcel_writeInt32(d, 1);
        write_stream(d, 1, 0, w, h, FMT_YUV, USAGE_CAMERA_WRITE, phys);
        /* mode: indice 0..6 che il servizio traduce in OpMode (0->0x8001, 1->0x8002, 2->0x8003, 3->0x8005,
         * 4->0x8004, 5->0x8006, 6->0x8007). L'ultimo int, se diverso da 0, è l'OpMode usato direttamente. */
        int index = mode >= 0x8000 ? 0 : mode;
        int direct = mode >= 0x8000 ? mode : 0;
        AParcel_writeInt32(d, index);
        AParcel_writeInt32(d, 1);
        write_metadata(d, 1);
        AParcel_writeInt32(d, direct);
        end(d, s);
        binder_status_t t = AIBinder_transact(session, 1, &d, &r, 0);
        int ok = t == STATUS_OK && status_of(r, "configurazione");
        msg("configurazione: trasporto %d, %s", t, ok ? "ok" : "rifiutata");
        if (r) AParcel_delete(r);
    }

    /* 2: processOfflineRequest(OfflineRequestInfo[]) -> int */
    {
        AParcel *d = NULL, *r = NULL;
        AIBinder_prepareTransaction(session, &d);
        AParcel_writeInt32(d, 1);  /* un solo OfflineRequestInfo */
        AParcel_writeInt32(d, 1);
        int32_t s = begin(d);
        AParcel_writeInt32(d, reqframe);  /* frameNumber */
        AParcel_writeInt32(d, 1);  /* inputs: 1 */
        AParcel_writeInt32(d, 1);
        write_frame_info(d, 0, 1, hin, inframe);
        AParcel_writeInt32(d, 1);  /* output */
        write_frame_info(d, 1, 2, hout, outframe);
        end(d, s);
        binder_status_t t = AIBinder_transact(session, 2, &d, &r, 0);
        int32_t ret = -999;
        int ok = t == STATUS_OK && status_of(r, "richiesta");
        if (ok) AParcel_readInt32(r, &ret);
        msg("richiesta: trasporto %d, %s, ritorno %d", t, ok ? "inviata" : "rifiutata", ret);
        if (r) AParcel_delete(r);
    }

    /* attesa del risultato (max 5 s) */
    {
        struct timespec ts;
        clock_gettime(CLOCK_REALTIME, &ts);
        ts.tv_sec += 5;
        pthread_mutex_lock(&g_lock);
        while (g_results == 0) {
            if (pthread_cond_timedwait(&g_cond, &g_lock, &ts) != 0) break;
        }
        msg("risultati ricevuti: %d, notifiche: %d", g_results, g_notifies);
        pthread_mutex_unlock(&g_lock);
    }

    /* salva l'uscita YUV (anche se vuota, per controllo) */
    if (g_waitms > 0) { msg("attesa %d ms prima di leggere l'uscita", g_waitms); usleep((useconds_t)g_waitms * 1000); }
    {
        AHardwareBuffer_Planes planes;
        if (AHardwareBuffer_lockPlanes(bout, AHARDWAREBUFFER_USAGE_CPU_READ_OFTEN, -1, NULL, &planes) == 0) {
            char path[512];
            if (g_out_file) snprintf(path, sizeof path, "%s", g_out_file);
            else snprintf(path, sizeof path, "%s/uscita_mode%x_meta%d_set%d_%dx%d.nv", out_dir, mode, use_meta, g_use_settings, w, h);
            FILE *f = fopen(path, "wb");
            long nonzero = 0;
            for (int y = 0; y < h && f; y++) {
                uint8_t *row = (uint8_t *)planes.planes[0].data + (size_t)y * planes.planes[0].rowStride;
                fwrite(row, 1, (size_t)w, f);
                for (int x = 0; x < w; x += 64) nonzero += row[x] != 0;
            }
            for (int y = 0; y < h / 2 && f; y++) {
                for (int x = 0; x < w / 2; x++) {
                    uint8_t *u = (uint8_t *)planes.planes[1].data + (size_t)y * planes.planes[1].rowStride + (size_t)x * planes.planes[1].pixelStride;
                    uint8_t *v = (uint8_t *)planes.planes[2].data + (size_t)y * planes.planes[2].rowStride + (size_t)x * planes.planes[2].pixelStride;
                    fputc(*u, f);
                    fputc(*v, f);
                }
            }
            if (f) fclose(f);
            AHardwareBuffer_unlock(bout, NULL);
            msg("uscita salvata in %s (campioni Y non zero: %ld) — formato NV12 (Y poi UV)", path, nonzero);
        } else {
            msg("lock uscita fallito");
        }
    }

    /* 3: closeOfflineSession */
    {
        AParcel *d = NULL, *r = NULL;
        AIBinder_prepareTransaction(session, &d);
        binder_status_t t = AIBinder_transact(session, 3, &d, &r, 0);
        msg("chiusura: trasporto %d", t);
        if (r) AParcel_delete(r);
    }
    usleep(300000);
    return 0;
}
