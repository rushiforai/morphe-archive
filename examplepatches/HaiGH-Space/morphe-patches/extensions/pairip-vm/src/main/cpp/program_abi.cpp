// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "program_abi.h"

#include <elf.h>
#include <fcntl.h>
#include <sys/syscall.h>

#include <algorithm>
#include <span>
// ReSharper restore CppUnusedIncludeDirective

extern "C" long identity_crisis_raw_syscall(long, long, long, long, long, long, long);

library_abi program_abi(const char *const path) {
    if (path == nullptr) return process_abi;

    const long descriptor = identity_crisis_raw_syscall(
            __NR_openat, AT_FDCWD, reinterpret_cast<long>(path), O_RDONLY | O_CLOEXEC, 0, 0, 0);
    if (descriptor < 0) return process_abi;

    std::array<unsigned char, EI_NIDENT> identity{};
    const long length = identity_crisis_raw_syscall(
            __NR_read, descriptor, reinterpret_cast<long>(identity.data()), identity.size(), 0, 0, 0);
    identity_crisis_raw_syscall(__NR_close, descriptor, 0, 0, 0, 0, 0);
    if (std::cmp_not_equal(length, identity.size()) ||
        !std::ranges::equal(std::span(identity).first(SELFMAG), std::string_view(ELFMAG)))
        return process_abi;
    return identity.at(EI_CLASS) == ELFCLASS32 ? library_abi::bits_32 : library_abi::bits_64;
}

std::optional<std::string_view> other_abi_library(const std::string_view libraries) {
    const size_t separator = libraries.find(':');
    if (separator == std::string_view::npos) return std::nullopt;

    per_abi<std::string_view> parts;
    parts.at(library_abi::bits_64) = libraries.substr(0, separator);
    parts.at(library_abi::bits_32) = libraries.substr(separator + 1);
    return parts.at(other_abi);
}
