// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include <sys/stat.h>
#include <sys/syscall.h>
#include <sys/types.h>

#include <array>
#include <cerrno>
#include <cstdint>
#include <optional>
#include <span>

#include "bytehook.h"
#include "import_file_identity.h"
#include "redirect/raw_redirect.h"
// ReSharper restore CppUnusedIncludeDirective

using identity_crisis::imports::import_hook;

namespace {
#ifdef __arm__
    constexpr int descriptor_stat_number = __NR_fstat64;
#else
    constexpr int descriptor_stat_number = __NR_fstat;
#endif

    // The raw redirect's result for a call from a redirected library, in libc's errno convention.
    template <typename Result> std::optional<Result> raw_result(const void *const caller, const int number,
                                                                const long first, const long second = 0,
                                                                const long third = 0, const long fourth = 0,
                                                                const long fifth = 0, const long sixth = 0) {
        const auto result = redirect_native_file_syscall(reinterpret_cast<uintptr_t>(caller), number, first,
                                                         second, third, fourth, fifth, sixth);
        if (!result) return std::nullopt;
        if (*result < 0 && *result >= -4095) {
            errno = static_cast<int>(-*result);
            return static_cast<Result>(-1);
        }
        return static_cast<Result>(*result);
    }

    // Descriptors such a library opened with raw syscalls read the original APK, so libc calls on
    // them must too.
    ssize_t raw_read_proxy(const int descriptor, void *const buffer, const size_t count) {
        BYTEHOOK_STACK_SCOPE();
        if (const auto result = raw_result<ssize_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_read, descriptor,
                                                    reinterpret_cast<long>(buffer), static_cast<long>(count)))
            return *result;
        return BYTEHOOK_CALL_PREV(raw_read_proxy, descriptor, buffer, count);
    }

    ssize_t raw_pread64_proxy(const int descriptor, void *const buffer, const size_t count, const off64_t offset) {
        BYTEHOOK_STACK_SCOPE();
#ifdef __arm__
        const auto position = static_cast<uint64_t>(offset);
        const auto result = raw_result<ssize_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_pread64, descriptor,
                                                reinterpret_cast<long>(buffer), static_cast<long>(count), 0,
                                                static_cast<long>(static_cast<uint32_t>(position)),
                                                static_cast<long>(static_cast<uint32_t>(position >> 32U)));
#else
        const auto result = raw_result<ssize_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_pread64, descriptor,
                                                reinterpret_cast<long>(buffer), static_cast<long>(count), offset);
#endif
        if (result) return *result;
        return BYTEHOOK_CALL_PREV(raw_pread64_proxy, descriptor, buffer, count, offset);
    }

    ssize_t raw_pread_proxy(const int descriptor, void *const buffer, const size_t count, const off_t offset) {
        BYTEHOOK_STACK_SCOPE();
#ifdef __arm__
        const auto position = static_cast<uint64_t>(static_cast<int64_t>(offset));
        const auto result = raw_result<ssize_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_pread64, descriptor,
                                                reinterpret_cast<long>(buffer), static_cast<long>(count), 0,
                                                static_cast<long>(static_cast<uint32_t>(position)),
                                                static_cast<long>(static_cast<uint32_t>(position >> 32U)));
#else
        const auto result = raw_result<ssize_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_pread64, descriptor,
                                                reinterpret_cast<long>(buffer), static_cast<long>(count), offset);
#endif
        if (result) return *result;
        return BYTEHOOK_CALL_PREV(raw_pread_proxy, descriptor, buffer, count, offset);
    }

    off64_t raw_lseek64_proxy(const int descriptor, const off64_t offset, const int whence) {
        BYTEHOOK_STACK_SCOPE();
#ifdef __arm__
        const auto position = static_cast<uint64_t>(offset);
        off64_t adjusted = 0;
        if (const auto result = raw_result<int>(BYTEHOOK_RETURN_ADDRESS(), __NR__llseek, descriptor,
                                                static_cast<long>(static_cast<uint32_t>(position >> 32U)),
                                                static_cast<long>(static_cast<uint32_t>(position)),
                                                reinterpret_cast<long>(&adjusted), whence))
            return *result == 0 ? adjusted : -1;
#else
        if (const auto result =
                raw_result<off64_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_lseek, descriptor, offset, whence))
            return *result;
#endif
        return BYTEHOOK_CALL_PREV(raw_lseek64_proxy, descriptor, offset, whence);
    }

    off_t raw_lseek_proxy(const int descriptor, const off_t offset, const int whence) {
        BYTEHOOK_STACK_SCOPE();
        if (const auto result = raw_result<off_t>(BYTEHOOK_RETURN_ADDRESS(), __NR_lseek, descriptor, offset, whence))
            return *result;
        return BYTEHOOK_CALL_PREV(raw_lseek_proxy, descriptor, offset, whence);
    }

    // On 32-bit Android struct stat has the stat64 layout.
    int raw_fstat_proxy(const int descriptor, struct stat *const value) {
        BYTEHOOK_STACK_SCOPE();
        if (const auto result = raw_result<int>(BYTEHOOK_RETURN_ADDRESS(), descriptor_stat_number, descriptor,
                                                reinterpret_cast<long>(value)))
            return *result;
        return BYTEHOOK_CALL_PREV(raw_fstat_proxy, descriptor, value);
    }

    const auto descriptor_hooks = std::to_array<import_hook>({
        {.symbol = "read", .proxy = reinterpret_cast<void *>(raw_read_proxy)},
        {.symbol = "pread", .proxy = reinterpret_cast<void *>(raw_pread_proxy)},
        {.symbol = "pread64", .proxy = reinterpret_cast<void *>(raw_pread64_proxy)},
        {.symbol = "lseek", .proxy = reinterpret_cast<void *>(raw_lseek_proxy)},
        {.symbol = "lseek64", .proxy = reinterpret_cast<void *>(raw_lseek64_proxy)},
        {.symbol = "fstat", .proxy = reinterpret_cast<void *>(raw_fstat_proxy)},
        {.symbol = "fstat64", .proxy = reinterpret_cast<void *>(raw_fstat_proxy)},
    });
} // namespace

std::span<const import_hook> identity_crisis::imports::raw_descriptor_hooks() {
    return descriptor_hooks;
}
