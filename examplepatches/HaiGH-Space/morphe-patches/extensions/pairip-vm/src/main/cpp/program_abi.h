// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

// ReSharper disable CppUnusedIncludeDirective
#include <array>
#include <cstddef>
#include <cstdint>
#include <optional>
#include <string_view>
#include <utility>
// ReSharper restore CppUnusedIncludeDirective
//
// Which of this library's two builds a program preloads: bionic refuses to start a program whose
// LD_PRELOAD names a library of the other ABI.
enum class library_abi : uint8_t { bits_64, bits_32 };

#ifdef __LP64__
inline constexpr auto process_abi = library_abi::bits_64;
inline constexpr auto other_abi = library_abi::bits_32;
#else
inline constexpr auto process_abi = library_abi::bits_32;
inline constexpr auto other_abi = library_abi::bits_64;
#endif

// Holds one value for each ABI.
template <typename Value>
class per_abi {
public:
    Value &at(const library_abi abi) { return values.at(std::to_underlying(abi)); }
    [[nodiscard]] const Value &at(const library_abi abi) const {
        return values.at(std::to_underlying(abi));
    }

private:
    std::array<Value, 2> values{};
};

// The ABI [path] runs as, read from its ELF header. Anything else, such as a script, runs through
// an interpreter of this process's ABI. Makes only raw syscalls, as a vfork child may, which also
// keeps them out of the file hooks.
library_abi program_abi(const char *path);

// This library for the ABI this process does not run, from a "64-bit:32-bit" pair of paths, or
// none when the value is malformed. Empty when that ABI has no library.
std::optional<std::string_view> other_abi_library(std::string_view libraries);
