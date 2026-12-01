/* ARM64 same-process transport. No Dart heap pointers cross JNI. */
#include <jni.h>
#include <stdint.h>
#include <stddef.h>
typedef struct { uint32_t type,flags; uint64_t offset,vaddr,paddr,filesz,memsz,align; } Phdr;
typedef struct { uintptr_t addr; const char *name; const Phdr *phdr; uint16_t phnum; } Info;
extern int dl_iterate_phdr(int (*callback)(Info *,size_t,void *),void *);
#define TABLE 0xac0000u
#define ROWS (2048u*24u)
#define VARIANT 0xc010u
#define EVENTS 0xc020u
#define SLOT_BYTES 28u
#define RING_COUNT 512u
static int suffix(const char *s) {
    const char target[]="libapp.so"; size_t n=0;if(!s)return 0;
    while(s[n])n++;if(n<sizeof(target)-1)return 0;
    if(n>sizeof(target)-1&&s[n-sizeof(target)]!='/')return 0;
    s+=n-(sizeof(target)-1);
    for(size_t i=0;i<sizeof(target);i++)if(s[i]!=target[i])return 0;
    return 1;
}
static int locate(Info *i,size_t size,void *opaque) {
    if(size<offsetof(Info,phnum)+sizeof(i->phnum)||!suffix(i->name)||i->phnum!=7)return 0;
    unsigned rx=0,rw=0;
    for(unsigned p=0;p<i->phnum;p++){
        const Phdr *h=i->phdr+p;if(h->type!=1)continue;
        if(h->flags==5&&h->vaddr==0x420000&&h->filesz==0x687800&&h->memsz==h->filesz)rx++;
        if(h->flags==6&&h->vaddr==0xab0000&&h->filesz==0x80&&h->memsz==0x20000)rw++;
    }
    if(rx!=1||rw!=1)return 0;
    const uint32_t sites[]={0x73786cu,0x873880u,0x873958u,0x873af4u};
    const uint32_t targets[]={0xaa7000u,0xaa7400u,0xaa7420u,0xaa7440u};
    for(unsigned j=0;j<4;j++)if(*(const uint32_t *)(i->addr+sites[j])!=(0x14000000u|(((targets[j]-sites[j])/4u)&0x3ffffffu)))return 0;
    if(*(const uint32_t *)(i->addr+0xaa7000u)!=0x37200400u||*(const uint32_t *)(i->addr+0xaa7040u)!=0xb9400a04u||*(const uint32_t *)(i->addr+0xaa7400u)!=0xaa0003f1u)return 0;
    *(uintptr_t *)opaque=i->addr+TABLE;return 1;
}
static uint32_t *find_table(void){uintptr_t p=0;dl_iterate_phdr(locate,&p);return (uint32_t *)p;}
#define JNI_NAME(name) Java_dev_rikunode_futatabi_imageng_ImageNgNative_##name
JNIEXPORT jint JNICALL JNI_NAME(publish)(JNIEnv *e,jclass c,jint variant,jbyteArray arr){
    (void)c;uint32_t *t=find_table();if(!t||!arr)return -1;
    jsize n=(*e)->GetArrayLength(e,arr);if(n<0||n>ROWS||n%24||variant<0||variant>2||(variant==2&&n))return -2;
    jbyte tmp[ROWS];(*e)->GetByteArrayRegion(e,arr,0,n,tmp);if((*e)->ExceptionCheck(e))return -3;
    for(int i=0;i<n;i+=24){unsigned b=(unsigned char)tmp[i],v=(unsigned char)tmp[i+1],l=(unsigned char)tmp[i+2];
        if(b<1||b>6||v>1||l<10||l>20)return -4;
        for(unsigned j=0;j<l;j++)if(tmp[i+3+j]<'0'||tmp[i+3+j]>'9')return -4;
    }
    uint32_t seq=__atomic_load_n(t,__ATOMIC_ACQUIRE);
    if((seq&1)||seq>=0x7ffffffcU)return -5;
    if(!__atomic_compare_exchange_n(t,&seq,seq+1,0,__ATOMIC_SEQ_CST,__ATOMIC_RELAXED))return -5;
    __atomic_thread_fence(__ATOMIC_SEQ_CST);
    unsigned char *dst=(unsigned char *)(t+2);
    for(int i=0;i<n;i++)__atomic_store_n(dst+i,(unsigned char)tmp[i],__ATOMIC_RELAXED);
    __atomic_store_n((uint32_t *)((unsigned char *)t+VARIANT),(uint32_t)variant,__ATOMIC_RELAXED);
    __atomic_store_n(t+1,(uint32_t)n/24,__ATOMIC_RELAXED);
    __atomic_store_n(t,seq+2,__ATOMIC_RELEASE);return (jint)(seq+2);
}
static uint32_t read_slot(const unsigned char *p,unsigned char row[24]){
    const uint32_t *seq=(const uint32_t *)p;uint32_t first=__atomic_load_n(seq,__ATOMIC_ACQUIRE);
    if(!first||(first&1))return 0;
    for(unsigned j=0;j<24;j++)row[j]=__atomic_load_n(p+4+j,__ATOMIC_RELAXED);
    __atomic_thread_fence(__ATOMIC_ACQUIRE);
    if(__atomic_load_n(seq,__ATOMIC_ACQUIRE)!=first)return 0;
    if(row[0]<1||row[0]>6||row[1]>2||row[2]<10||row[2]>20)return 0;
    for(unsigned j=0;j<row[2];j++)if(row[3+j]<'0'||row[3+j]>'9')return 0;
    return first;
}
static int equal_id(const unsigned char *a,const unsigned char *b){
    if(a[0]!=b[0]||a[2]!=b[2])return 0;
    for(unsigned j=0;j<a[2];j++)if(a[3+j]!=b[3+j])return 0;
    return 1;
}
static void record(unsigned char *out,uint32_t seq,const unsigned char row[24]){
    for(unsigned i=0;i<4;i++)out[i]=(unsigned char)(seq>>(8*i));
    for(unsigned j=0;j<24;j++)out[4+j]=j<3+row[2]?row[j]:0;
}
JNIEXPORT jbyteArray JNICALL JNI_NAME(selected)(JNIEnv *e,jclass c){
    (void)c;uint32_t *t=find_table();if(!t)return 0;
    const unsigned char *event=(const unsigned char *)t+EVENTS;
    unsigned char menu[24],candidate[24],chosen[24];uint32_t seq=read_slot(event+8,menu),best=0;
    if(!seq||menu[1]!=2)return 0;
    for(unsigned i=0;i<RING_COUNT;i++){
        uint32_t s=read_slot(event+0x60+i*SLOT_BYTES,candidate);
        if(s>best&&s<seq&&seq-s<=2*RING_COUNT&&candidate[1]<2&&equal_id(menu,candidate)){
            best=s;for(unsigned j=0;j<24;j++)chosen[j]=candidate[j];
        }
    }
    if(!best||__atomic_load_n((const uint32_t *)(event+8),__ATOMIC_ACQUIRE)!=seq)return 0;
    unsigned char out[28];record(out,seq,chosen);
    jbyteArray result=(*e)->NewByteArray(e,sizeof(out));if(result)(*e)->SetByteArrayRegion(e,result,0,sizeof(out),(const jbyte *)out);return result;
}
JNIEXPORT jbyteArray JNICALL JNI_NAME(observed)(JNIEnv *e,jclass c){
    (void)c;uint32_t *t=find_table();if(!t)return 0;
    const unsigned char *event=(const unsigned char *)t+EVENTS;unsigned char out[RING_COUNT*SLOT_BYTES],row[24];unsigned used=0;
    for(unsigned i=0;i<RING_COUNT;i++){
        uint32_t s=read_slot(event+0x60+i*SLOT_BYTES,row);if(!s||row[1]>1)continue;
        record(out+used,s,row);used+=SLOT_BYTES;
    }
    jbyteArray result=(*e)->NewByteArray(e,used);if(result)(*e)->SetByteArrayRegion(e,result,0,used,(const jbyte *)out);return result;
}
