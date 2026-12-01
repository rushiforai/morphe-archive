/* Test-only publisher for the isolated clone's hash-guarded ELF.
 * Build with Android arm64 clang, -shared -fPIC -mno-outline-atomics -ldl.
 * Android's linker exports dl_iterate_phdr through libdl.so; the test
 * library must declare DT_NEEDED libdl.so (not just libc.so).
 */
#include <jni.h>
#include <stdint.h>
#include <stddef.h>

typedef struct { uint32_t type,flags; uint64_t offset,vaddr,paddr,filesz,memsz,align; } Phdr;
typedef struct { uintptr_t addr; const char *name; const Phdr *phdr; uint16_t phnum; } Info;
extern int dl_iterate_phdr(int (*callback)(Info *,size_t,void *),void *);
#define TABLE 0xac0000u
#define ROWS (2048u*24u)
#define SITE 0x73786cu
#define CAVE 0xaa7000u
#ifdef NG_CAPTURE
#define RX_SIZE 0x687800u
#else
#define RX_SIZE 0x687400u
#endif
static int suffix(const char *s) {
    const char target[]="libapp.so"; size_t n=0; if(!s)return 0;
    while(s[n])n++; if(n<sizeof(target)-1)return 0;
    if(n>sizeof(target)-1 && s[n-sizeof(target)]!='/')return 0;
    s+=n-(sizeof(target)-1);
    for(size_t i=0;i<sizeof(target);i++)if(s[i]!=target[i])return 0;
    return 1;
}
static int locate(Info *i,size_t size,void *opaque) {
    (void)size;
    if(!suffix(i->name)||i->phnum!=7)return 0;
    unsigned rx=0,rw=0;
    for(unsigned p=0;p<i->phnum;p++) {
        const Phdr *h=i->phdr+p;
        if(h->type!=1)continue;
        if(h->flags==5&&h->vaddr==0x420000&&h->filesz==RX_SIZE&&h->memsz==h->filesz)rx++;
        if(h->flags==6&&h->vaddr==0xab0000&&h->filesz==0x80&&h->memsz==0x20000)rw++;
    }
    if(rx!=1||rw!=1)return 0;
    uint32_t branch=0x14000000u|(((CAVE-SITE)/4u)&0x3ffffffu);
    if(*(const uint32_t *)(i->addr+SITE)!=branch)return 0;
    if(*(const uint32_t *)(i->addr+CAVE)!=0x37200400u)return 0;
#ifdef NG_CAPTURE
    const uint32_t sites[]={0x873880u,0x873958u,0x873af4u};
    const uint32_t targets[]={0xaa7400u,0xaa7420u,0xaa7440u};
    for(unsigned j=0;j<3;j++)if(*(const uint32_t *)(i->addr+sites[j])!=
        (0x14000000u|(((targets[j]-sites[j])/4u)&0x3ffffffu)))return 0;
    if(*(const uint32_t *)(i->addr+0xaa7400u)!=0xaa0003f1u)return 0;
#endif
    *(uintptr_t *)opaque=i->addr+TABLE;
    return 1;
}
static uint32_t *find_table(void) {
    uintptr_t p=0; dl_iterate_phdr(locate,&p); return (uint32_t *)p;
}
JNIEXPORT jint JNICALL Java_dev_rikunode_futatabi_morpheprobe_NgRuntimeGate_publish(JNIEnv *e,jclass c,jbyteArray arr) {
    (void)c; uint32_t *t=find_table(); if(!t||!arr)return -1;
    jsize n=(*e)->GetArrayLength(e,arr); if(n<0||n>ROWS||n%24)return -2;
    jbyte tmp[ROWS]; (*e)->GetByteArrayRegion(e,arr,0,n,tmp);
    if((*e)->ExceptionCheck(e))return -3;
    for(int i=0;i<n;i+=24) {
        unsigned b=(unsigned char)tmp[i],v=(unsigned char)tmp[i+1],l=(unsigned char)tmp[i+2];
        if(b<1||b>6||v>1||l<10||l>20)return -4;
        for(unsigned j=0;j<l;j++)if(tmp[i+3+j]<'0'||tmp[i+3+j]>'9')return -4;
    }
    uint32_t seq=__atomic_load_n(t,__ATOMIC_ACQUIRE);
    if((seq&1)||seq>=0xfffffffcU)return -5;
    if(!__atomic_compare_exchange_n(t,&seq,seq+1,0,__ATOMIC_SEQ_CST,__ATOMIC_RELAXED))return -5;
    __atomic_thread_fence(__ATOMIC_SEQ_CST);
    unsigned char *dst=(unsigned char *)(t+2);
    for(int i=0;i<n;i++)__atomic_store_n(dst+i,(unsigned char)tmp[i],__ATOMIC_RELAXED);
    __atomic_store_n(t+1,(uint32_t)n/24,__ATOMIC_RELAXED);
    __atomic_store_n(t,seq+2,__ATOMIC_RELEASE);
    return (jint)(seq+2);
}
JNIEXPORT jlong JNICALL Java_dev_rikunode_futatabi_morpheprobe_NgRuntimeGate_counters(JNIEnv *e,jclass c) {
    (void)e;(void)c;uint32_t *t=find_table();if(!t)return -1;
    uint32_t *p=(uint32_t *)((unsigned char *)(t+2)+ROWS);
    return ((uint64_t)__atomic_load_n(p,__ATOMIC_ACQUIRE)<<32)|__atomic_load_n(p+1,__ATOMIC_ACQUIRE);
}
