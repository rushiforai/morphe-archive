// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

// ReSharper disable CppUnusedIncludeDirective
#include <cstdint>
#include <optional>
#include <span>
// ReSharper restore CppUnusedIncludeDirective

enum class proc_file : uint8_t { maps, status };

struct raw_redirect_options {
    uintptr_t start = 0;
    uintptr_t end = 0;
    // Masks replacement paths and ownership without changing real inodes or content metadata.
    bool preserve_descriptor_identity = false;
    // Keep installed descriptors and mappings while serving original bytes on reads.
    bool redirect_file_contents = false;
    // With redirect_file_contents, traps only reads of the APK descriptors the redirect opened, for a
    // protector that notices when its other reads are trapped. Others keep their installed bytes.
    bool trap_served_reads_only = false;
    // Optional signal-safe provider of a filtered procfs snapshot descriptor.
    int (*snapshot_proc_file)(proc_file, int) = nullptr;
    bool (*bypass_current_thread)() = nullptr;
    // Told about each memory mapping or protection change the trapped code made with a raw syscall,
    // so code it unpacks into its own memory can be covered too. allocated is true for new mappings.
    void (*memory_changed)(uintptr_t caller, uintptr_t address, size_t size, int protection,
                           bool allocated) = nullptr;
    // Holds the filter back until the process first forks and installs it in the parent only. A child
    // that traces its own syscalls, like Pairip's watchdog, would otherwise inherit the trap and lose
    // those syscalls to its tracer, which discards the resulting SIGSYS.
    bool install_after_fork = false;
};

struct raw_open_mapping {
    const char *installed;
    const char *replacement;
};

// Traps raw open/openat syscalls issued from the library's code and opens the replacement of any
// installed path instead. Descriptor mode also handles readlink/readlinkat, fstat/fstat64 and fstatat
// where the ABI provides them. Strings must remain valid until process exit. Only one library can be
// configured per process. Logs according to the diagnostics flag in logging.h.
[[nodiscard]] bool install_raw_file_redirect(const char *library, std::span<const raw_open_mapping> paths,
                                             const raw_redirect_options &options = {});

// Installs after dlopen completes and before Android calls the library's JNI_OnLoad. Without
// patch_libc, libc's code stays unmodified and only raw syscalls are redirected. served_reads_only
// sets raw_redirect_options::trap_served_reads_only and leaves the process views unfiltered.
[[nodiscard]] bool prepare_library_file_redirect(const char *library, std::span<const raw_open_mapping> paths,
                                                 bool redirect_contents = false, bool patch_libc = true,
                                                 bool served_reads_only = false);

// Loads a library without running JNI_OnLoad, adds its code to the installed redirect and hooks its
// libc file imports.
[[nodiscard]] bool preload_raw_redirect_library(const char *path);

// Unpacked code retains its own disjoint range; replay code must never enter that range.
[[nodiscard]] bool raw_redirect_contains_address(uintptr_t address);
[[nodiscard]] bool extend_raw_file_redirect(uintptr_t start, uintptr_t end);
[[nodiscard]] unsigned raw_redirect_filter_count();

// Caller-aware libc hooks share the raw redirect logic. Unrelated callers retain installed files.
[[nodiscard]] std::optional<long> redirect_native_file_syscall(uintptr_t caller, int number, long first,
                                                               long second, long third, long fourth,
                                                               long fifth, long sixth);
