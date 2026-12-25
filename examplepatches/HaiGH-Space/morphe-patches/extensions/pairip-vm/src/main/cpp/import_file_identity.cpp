// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "import_file_identity.h"

#include <dlfcn.h>
#include <sys/stat.h>
#include <sys/types.h>

#include <algorithm>
#include <atomic>
#include <climits>
#include <cstdlib>
#include <cstring>
#include <memory>
#include <string>
#include <vector>

#include "logging.h"
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::imports {
    namespace {
        // What the app may learn about an installed file and the replacement it reads in its place.
        struct file_identity {
            struct stat installed{};
            struct stat replacement{};
            // The replacement as the kernel names it in /proc/self/fd.
            std::string resolved_replacement;
            const char *installed_path = nullptr;
        };

        using file_identities = std::vector<file_identity>;

        // Parallel to the path mappings, installed with the hooks and never freed.
        constinit std::atomic<const file_identities *> identities{nullptr};

        constinit std::atomic<unsigned> shown_identities{0};

        // Logs who was shown an installed file's identity in place of what the kernel reported.
        void log_shown(const char *const what, const file_identity &identity, const void *const caller) {
            if (!admit_event(shown_identities, 64, "installed file identities")) return;

            const auto [library, offset] = locate(caller);
            LOG_INFO("%s of %s shown as installed to %s+0x%zx", what, identity.installed_path,
                     library, offset);
        }

        constexpr auto resource_loaders =
                std::to_array<std::string_view>({"libandroid_runtime.so", "libandroidfw.so"});

        bool same_file(const struct stat &left, const struct stat &right) {
            return left.st_dev == right.st_dev && left.st_ino == right.st_ino;
        }

        // The caller of the outermost metadata hook on this thread.
        thread_local const void *metadata_caller = nullptr;
    } // namespace

    code_location locate(const void *const address) {
        Dl_info info{};
        if (address == nullptr || dladdr(address, &info) == 0 || info.dli_fname == nullptr)
            return {.library = "unknown", .offset = 0};

        const char *const basename = strrchr(info.dli_fname, '/');
        return {
            .library = basename == nullptr ? info.dli_fname : basename + 1,
            .offset = static_cast<size_t>(static_cast<const char *>(address) -
                                          static_cast<const char *>(info.dli_fbase)),
        };
    }

    bool is_resource_loader(const std::string_view library) {
        return std::ranges::contains(resource_loaders, library);
    }

    bool install_file_identities(const path_mappings &mappings) {
        auto table = std::make_unique<file_identities>();
        for (const auto &[installed_path, replacement_path]: mappings) {
            file_identity identity;
            identity.installed_path = installed_path.c_str();
            std::array<char, PATH_MAX> resolved{};
            if (stat(installed_path.c_str(), &identity.installed) != 0 ||
                stat(replacement_path.c_str(), &identity.replacement) != 0 ||
                realpath(replacement_path.c_str(), resolved.data()) == nullptr) {
                LOG_ERROR("Cannot inspect %s and its replacement %s", installed_path.c_str(),
                          replacement_path.c_str());
                return false;
            }
            identity.resolved_replacement = resolved.data();
            table->push_back(std::move(identity));
        }
        identities.store(table.release(), std::memory_order_release);
        return true;
    }

    // Presents metadata as the installed file with the replacement's size, which is what reads
    // through a redirected open return. A replacement is described entirely as the installed
    // file, so its inode, owner and permissions match the installed descriptors Android opened
    // earlier. The installed file itself gets the replacement's size only when looked up by
    // path, since a descriptor already open on it still reads the installed contents.
    void describe_as_installed(struct stat &value, const bool by_path, const void *const caller) {
        const file_identities *const current = identities.load(std::memory_order_acquire);
        if (current == nullptr) return;

        for (const file_identity &identity: *current) {
            const bool replacement = same_file(value, identity.replacement);
            if (!replacement && !(by_path && same_file(value, identity.installed))) continue;
            if (is_resource_loader(locate(caller).library)) return;

            if (replacement) value = identity.installed;
            value.st_size = identity.replacement.st_size;
            value.st_blocks = identity.replacement.st_blocks;
            log_shown(replacement ? "Metadata" : "Size", identity, caller);
            return;
        }
    }

    // Names a replacement in a link target, such as /proc/self/fd/N, by its installed path.
    ssize_t mask_link_target(const ssize_t length, const char *const target, char *const buffer,
                             const size_t size, const void *const caller) {
        if (length < 0) return length;

        const file_identities *const current = identities.load(std::memory_order_acquire);
        const std::string_view link(target, static_cast<size_t>(length));
        const char *shown = target;
        size_t shown_length = link.size();
        if (current != nullptr) {
            if (const auto match = std::ranges::find(*current, link,
                                                     &file_identity::resolved_replacement);
                match != current->end()) {
                shown = match->installed_path;
                shown_length = strlen(shown);
                log_shown("Link target", *match, caller);
            }
        }

        // readlink truncates silently and never terminates the buffer.
        const size_t copied = std::min(size, shown_length);
        memcpy(buffer, shown, copied);
        return static_cast<ssize_t>(copied);
    }

    metadata_scope::metadata_scope(const void *const direct) : outer(metadata_caller == nullptr) {
        if (outer) metadata_caller = direct;
    }

    metadata_scope::~metadata_scope() {
        if (outer) metadata_caller = nullptr;
    }

    const void *metadata_scope::caller() { return metadata_caller; }
} // namespace identity_crisis::imports
