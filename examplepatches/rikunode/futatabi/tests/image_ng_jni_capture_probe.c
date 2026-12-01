/* Test-only extension of the verified JNI publisher. Build with -DNG_CAPTURE
 * and link libdl.so on Android; do not package the host linker stub. */
#define NG_CAPTURE 1
#include "image_ng_jni_probe.c"

#define EVENTS 0xc020u
#define SLOT_BYTES 28u
#define RING_COUNT 512u

static uint32_t read_slot(const unsigned char *p,unsigned char row[24]) {
    const uint32_t *seq=(const uint32_t *)p;
    uint32_t first=__atomic_load_n(seq,__ATOMIC_ACQUIRE);
    if(!first||(first&1))return 0;
    for(unsigned j=0;j<24;j++)row[j]=__atomic_load_n(p+4+j,__ATOMIC_RELAXED);
    __atomic_thread_fence(__ATOMIC_ACQUIRE);
    if(__atomic_load_n(seq,__ATOMIC_ACQUIRE)!=first)return 0;
    if(row[0]<1||row[0]>6||row[1]>2||row[2]<10||row[2]>20)return 0;
    for(unsigned j=0;j<row[2];j++)if(row[3+j]<'0'||row[3+j]>'9')return 0;
    return first;
}
static int equal_id(const unsigned char *a,const unsigned char *b) {
    if(a[0]!=b[0]||a[2]!=b[2])return 0;
    for(unsigned j=0;j<a[2];j++)if(a[3+j]!=b[3+j])return 0;
    return 1;
}
JNIEXPORT jbyteArray JNICALL Java_dev_rikunode_futatabi_morpheprobe_NgRuntimeGate_selected(JNIEnv *e,jclass c) {
    (void)c;uint32_t *t=find_table();if(!t)return 0;
    const unsigned char *event=(const unsigned char *)t+EVENTS;
    unsigned char menu[24],candidate[24],chosen[24];
    uint32_t seq=read_slot(event+8,menu),best=0;
    if(!seq||menu[1]!=2)return 0;
    for(unsigned i=0;i<RING_COUNT;i++) {
        uint32_t s=read_slot(event+0x60+i*SLOT_BYTES,candidate);
        if(s>best&&s<seq&&seq-s<=2*RING_COUNT&&candidate[1]<2&&equal_id(menu,candidate)) {
            best=s;for(unsigned j=0;j<24;j++)chosen[j]=candidate[j];
        }
    }
    if(!best||__atomic_load_n((const uint32_t *)(event+8),__ATOMIC_ACQUIRE)!=seq)return 0;
    unsigned char out[28]={0};
    for(unsigned i=0;i<4;i++)out[i]=(unsigned char)(seq>>(8*i));
    for(unsigned j=0;j<3+chosen[2];j++)out[4+j]=chosen[j];
    jbyteArray result=(*e)->NewByteArray(e,sizeof(out));
    if(result)(*e)->SetByteArrayRegion(e,result,0,sizeof(out),(const jbyte *)out);
    return result;
}
