/*
 * 64-bit replacement for the app's 32-bit serial port library, which is built from
 * android-serialport-api. Implements the same two native methods.
 * Build with build.sh.
 */
#include <errno.h>
#include <fcntl.h>
#include <jni.h>
#include <string.h>
#include <termios.h>
#include <unistd.h>
#include <android/log.h>

#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "SerialPort", __VA_ARGS__)

static const struct { jint baud; speed_t speed; } SPEEDS[] = {
        {0, B0}, {50, B50}, {75, B75}, {110, B110}, {134, B134}, {150, B150}, {200, B200},
        {300, B300}, {600, B600}, {1200, B1200}, {1800, B1800}, {2400, B2400}, {4800, B4800},
        {9600, B9600}, {19200, B19200}, {38400, B38400}, {57600, B57600}, {115200, B115200},
        {230400, B230400}, {460800, B460800}, {500000, B500000}, {576000, B576000},
        {921600, B921600}, {1000000, B1000000}, {1152000, B1152000}, {1500000, B1500000},
        {2000000, B2000000}, {2500000, B2500000}, {3000000, B3000000}, {3500000, B3500000},
        {4000000, B4000000},
};

static jfieldID descriptor_field(JNIEnv *env) {
    jclass clazz = (*env)->FindClass(env, "java/io/FileDescriptor");
    return clazz ? (*env)->GetFieldID(env, clazz, "descriptor", "I") : NULL;
}

/* Returns null on failure, which the app turns into an IOException. */
JNIEXPORT jobject JNICALL
Java_android_1serialport_1api_SerialPort_open(JNIEnv *env, jclass type, jstring path,
                                              jint baud, jint flags) {
    int found = 0;
    speed_t speed = B0;
    for (size_t i = 0; i < sizeof(SPEEDS) / sizeof(SPEEDS[0]); i++) {
        if (SPEEDS[i].baud == baud) {
            speed = SPEEDS[i].speed;
            found = 1;
        }
    }
    if (!found) {
        LOGE("Invalid baud rate %d", baud);
        return NULL;
    }

    const char *name = (*env)->GetStringUTFChars(env, path, NULL);
    if (!name) return NULL;
    int fd = open(name, O_RDWR | flags);
    int error = errno;
    if (fd < 0) LOGE("Cannot open %s: %s", name, strerror(error));
    (*env)->ReleaseStringUTFChars(env, path, name);
    if (fd < 0) return NULL;

    struct termios config;
    if (tcgetattr(fd, &config)) {
        LOGE("tcgetattr failed: %s", strerror(errno));
        close(fd);
        return NULL;
    }
    cfmakeraw(&config);
    cfsetispeed(&config, speed);
    cfsetospeed(&config, speed);
    if (tcsetattr(fd, TCSANOW, &config)) {
        LOGE("tcsetattr failed: %s", strerror(errno));
        close(fd);
        return NULL;
    }

    jclass clazz = (*env)->FindClass(env, "java/io/FileDescriptor");
    jmethodID init = clazz ? (*env)->GetMethodID(env, clazz, "<init>", "()V") : NULL;
    jobject result = init ? (*env)->NewObject(env, clazz, init) : NULL;
    jfieldID field = result ? descriptor_field(env) : NULL;
    if (!field) {
        close(fd);
        return NULL;
    }
    (*env)->SetIntField(env, result, field, fd);
    return result;
}

/*
 * The descriptor is read through the input stream, as the name of the field that holds it is
 * obfuscated in the app.
 */
JNIEXPORT void JNICALL
Java_android_1serialport_1api_SerialPort_close(JNIEnv *env, jobject port) {
    jmethodID get_stream = (*env)->GetMethodID(env, (*env)->GetObjectClass(env, port),
                                               "getInputStream", "()Ljava/io/InputStream;");
    if (!get_stream) return;
    jobject stream = (*env)->CallObjectMethod(env, port, get_stream);
    if ((*env)->ExceptionCheck(env) || !stream) return;

    jclass stream_class = (*env)->FindClass(env, "java/io/FileInputStream");
    jmethodID get_fd = stream_class
            ? (*env)->GetMethodID(env, stream_class, "getFD", "()Ljava/io/FileDescriptor;") : NULL;
    if (!get_fd) return;
    jobject descriptor = (*env)->CallObjectMethod(env, stream, get_fd);
    if ((*env)->ExceptionCheck(env)) {
        /* The stream has no descriptor, so there is nothing to close. */
        (*env)->ExceptionClear(env);
        return;
    }

    jfieldID field = descriptor_field(env);
    if (!field) return;
    int fd = (*env)->GetIntField(env, descriptor, field);
    if (fd < 0) return;
    /* Cleared first, so a second close cannot close a reused descriptor. */
    (*env)->SetIntField(env, descriptor, field, -1);
    close(fd);
}
