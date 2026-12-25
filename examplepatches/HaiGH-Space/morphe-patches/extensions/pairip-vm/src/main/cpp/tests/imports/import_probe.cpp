// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// App code whose libc imports the hooks replace. Built twice: as an app library, and named like
// one of Android's resource loaders, which keep the installed file.

// ReSharper disable CppUnusedIncludeDirective
#include <fcntl.h>
#include <sys/stat.h>
#include <sys/syscall.h>
#include <unistd.h>
// ReSharper restore CppUnusedIncludeDirective

// The hooks name the caller by return address, which a tail call would hand to the test.
#define PROBE_EXPORT extern "C" __attribute__((visibility("default"), disable_tail_calls))
#define PROBE_JOIN(prefix, name) prefix##name
#define PROBE_EXPAND(prefix, name) PROBE_JOIN(prefix, name)
#define PROBE(name) PROBE_EXPAND(IDENTITY_CRISIS_PROBE_PREFIX, name)

PROBE_EXPORT int PROBE(open)(const char *const path) {
    // Select libc's variadic overload explicitly, as FORTIFY adds fixed-argument ones.
    int (*const open_file)(const char *, int, ...) = open;
    return open_file(path, O_RDONLY | O_CLOEXEC, 0);
}

PROBE_EXPORT int PROBE(stat)(const char *const path, struct stat *const value) {
    return stat(path, value);
}

PROBE_EXPORT int PROBE(lstat)(const char *const path, struct stat *const value) {
    return lstat(path, value);
}

PROBE_EXPORT int PROBE(fstatat)(const char *const path, struct stat *const value) {
    return fstatat(AT_FDCWD, path, value, 0);
}

PROBE_EXPORT int PROBE(fstat)(const int descriptor, struct stat *const value) {
    return fstat(descriptor, value);
}

PROBE_EXPORT ssize_t PROBE(readlink)(const char *const path, char *const buffer, const size_t size) {
    return readlink(path, buffer, size);
}

// Weak: the NDK stubs for the minimum API lack it, devices of the tested APIs export it.
extern "C" ssize_t __readlink_chk(const char *path, char *buffer, size_t size, size_t buffer_size)
    __attribute__((weak));

// What a FORTIFY build calls for readlink.
PROBE_EXPORT ssize_t PROBE(readlink_chk)(const char *const path, char *const buffer, const size_t size) {
    return __readlink_chk(path, buffer, size, size);
}

// Raw metadata syscalls whose buffer has libc's struct stat layout, as libraries issue them
// through syscall() to bypass the libc wrappers.
#ifdef __NR_newfstatat
#define PROBE_FSTAT_SYSCALL __NR_fstat
#define PROBE_FSTATAT_SYSCALL __NR_newfstatat
#else
#define PROBE_FSTAT_SYSCALL __NR_fstat64
#define PROBE_FSTATAT_SYSCALL __NR_fstatat64
#endif

// The kernel fills the output buffer, which syscall() takes as a variadic argument.
// NOLINTNEXTLINE(misc-const-correctness)
PROBE_EXPORT long PROBE(syscall_fstat)(const int descriptor, struct stat *const value) {
    return syscall(PROBE_FSTAT_SYSCALL, descriptor, value);
}

// The kernel fills the output buffer, which syscall() takes as a variadic argument.
// NOLINTNEXTLINE(misc-const-correctness)
PROBE_EXPORT long PROBE(syscall_fstatat)(const char *const path, struct stat *const value) {
    return syscall(PROBE_FSTATAT_SYSCALL, AT_FDCWD, path, value, 0);
}

// The kernel fills the output buffer, which syscall() takes as a variadic argument.
// NOLINTNEXTLINE(misc-const-correctness)
PROBE_EXPORT long PROBE(syscall_readlinkat)(const char *const path, char *const buffer,
                                            const size_t size) {
    return syscall(__NR_readlinkat, AT_FDCWD, path, buffer, size);
}
