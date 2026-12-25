// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// File reads that reach libc as vectored reads or through its variadic syscall() wrapper.

// ReSharper disable CppUnusedIncludeDirective
#include "hooks/native_hook_internal.h"
#include <sys/syscall.h>
#include <sys/types.h>
#include <sys/uio.h>
#include <array>
#include <cstdarg>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::hooks {
    namespace {
#ifdef __aarch64__
        // The 32-bit ABI splits the offset across two arguments; only the 64-bit one is exact.
        using preadv_function = ssize_t (*)(int, const iovec *, int, off_t);
        using preadv64_function = ssize_t (*)(int, const iovec *, int, off64_t);
        using preadv2_function = ssize_t (*)(int, const iovec *, int, off64_t, int);

        preadv_function original_preadv = nullptr;
        preadv64_function original_preadv64 = nullptr;
        preadv2_function original_preadv2 = nullptr;

        template <typename Offset>
        ssize_t preadv_proxy(const int descriptor, const iovec *const vectors, const int count,
                             const Offset offset) {
            const int previous_errno = errno;
            const auto result =
                redirect_or_forward_syscall(CALLER_ADDRESS, __NR_preadv, descriptor, reinterpret_cast<long>(vectors), count,
                         static_cast<long>(offset));
            return libc_result<ssize_t>(result, previous_errno);
        }

        ssize_t preadv2_proxy(const int descriptor, const iovec *const vectors, const int count,
                              const off64_t offset, const int flags) {
            const int previous_errno = errno;
            const auto result =
                redirect_or_forward_syscall(CALLER_ADDRESS, __NR_preadv2, descriptor, reinterpret_cast<long>(vectors), count, offset,
                         flags);
            return libc_result<ssize_t>(result, previous_errno);
        }
#endif

        using syscall_function = long (*)(long number, ...);
        syscall_function original_syscall = nullptr;

        // Covers protectors that issue file syscalls through libc's variadic syscall() wrapper: the
        // kernel's trap instruction is then inside libc, where a caller-address seccomp filter cannot
        // see it. Every value wider than an int fills its whole eight-byte argument slot; narrower
        // values are truncated by the kernel, as on a direct syscall.
        long syscall_proxy(const long number, ...) {
            va_list arguments;
            va_start(arguments, number);
            const long first = va_arg(arguments, long);
            const long second = va_arg(arguments, long);
            const long third = va_arg(arguments, long);
            const long fourth = va_arg(arguments, long);
            const long fifth = va_arg(arguments, long);
            const long sixth = va_arg(arguments, long);
            va_end(arguments);

            const int previous_errno = errno;
            const auto result = redirect_or_forward_syscall(CALLER_ADDRESS, static_cast<int>(number), first, second, third,
                                         fourth, fifth, sixth);

            const bool failed = result < 0 && result >= -4095;
            errno = failed ? static_cast<int>(-result) : previous_errno;
            return failed ? -1 : result;
        }
    } // namespace

    std::span<const libc_hook> syscall_io_hooks() {
        static const auto hooks = std::to_array({
#ifdef __aarch64__
            make_libc_hook("preadv", preadv_proxy<off_t>, original_preadv, true, false),
            make_libc_hook("preadv64", preadv_proxy<off64_t>, original_preadv64, true, false),
            make_libc_hook("preadv2", preadv2_proxy, original_preadv2, true, false),
#endif
            make_libc_hook("syscall", syscall_proxy, original_syscall, false),
        });
        return hooks;
    }
} // namespace identity_crisis::hooks
