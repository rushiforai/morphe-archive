// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

// ReSharper disable CppUnusedIncludeDirective
#include <sys/stat.h>
#include <sys/types.h>

#include <array>
#include <cstddef>
#include <optional>
#include <span>
#include <string_view>

#include "import_file_hooks.h"
// ReSharper restore CppUnusedIncludeDirective

// What the libc import hooks show app code about the installed files: metadata and link targets
// describe the installed file, with the size of the replacement that redirected opens read.
namespace identity_crisis::imports {
    struct code_location {
        const char *library;
        size_t offset;
    };

    // Names the library an address belongs to, so logs show who opened a file.
    code_location locate(const void *address);

    // Android loads the app's resources through these. They must read the patched APK and see its
    // real metadata, which also keeps the replacement out of /proc/self/maps.
    bool is_resource_loader(std::string_view library);

    struct import_hook {
        const char *symbol;
        void *proxy;
    };

    // Records each installed file and its replacement. Call before the hooks exist, so these reads
    // see the real files.
    [[nodiscard]] bool install_file_identities(const path_mappings &mappings);

    // Presents metadata as the installed file with the replacement's size, which is what reads
    // through a redirected open return, unless a resource loader called.
    void describe_as_installed(struct stat &value, bool by_path, const void *caller);

    // Names a replacement in a link target, such as /proc/self/fd/N, by its installed path, and
    // copies the result into buffer as readlink would.
    ssize_t mask_link_target(ssize_t length, const char *target, char *buffer, size_t size,
                             const void *caller);

    // Records the caller of the outermost metadata hook on this thread. libc's stat forwards to its
    // own fstatat import, which the hooks replace too, and that inner call follows the outer caller.
    class metadata_scope {
      public:
        explicit metadata_scope(const void *direct);
        ~metadata_scope();
        metadata_scope(const metadata_scope &) = delete;
        metadata_scope &operator=(const metadata_scope &) = delete;
        metadata_scope(metadata_scope &&) = delete;
        metadata_scope &operator=(metadata_scope &&) = delete;

        [[nodiscard]] static const void *caller();

      private:
        bool outer;
    };

    // The libc metadata and link imports the hooks replace.
    std::span<const import_hook> metadata_hooks();

    // The libc descriptor imports of a library whose raw syscalls are redirected: libc calls on the
    // descriptors it opened with raw syscalls must read the original APK too.
    std::span<const import_hook> raw_descriptor_hooks();

    using syscall_forwarder = long (*)(long number, const std::array<long, 6> &arguments);

    // Runs a metadata or link syscall made through libc's syscall() with forward and shows its
    // result as the libc hooks do. Empty for other syscalls, which the caller forwards itself.
    std::optional<long> forward_metadata_syscall(const void *caller, long number,
                                                 const std::array<long, 6> &arguments,
                                                 syscall_forwarder forward);
} // namespace identity_crisis::imports
