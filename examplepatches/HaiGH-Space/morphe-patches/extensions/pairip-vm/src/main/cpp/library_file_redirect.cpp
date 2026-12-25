// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect.h"
#include "logging.h"
#include "view/library_view.h"
#include "hooks/libc_inline_hooks.h"
#include "import_file_hooks.h"

#include "shadowhook.h"

#include <elf.h>
#include <dlfcn.h>
#include <link.h>

#include <algorithm>
#include <atomic>
#include <cstdlib>
#include <cstring>
#include <memory>
#include <mutex>
#include <string>
#include <vector>
// ReSharper restore CppUnusedIncludeDirective

namespace {
    struct pending_redirect {
        std::string library;
        std::vector<raw_open_mapping> paths;
        std::atomic<bool> installed{false};
        bool redirect_contents = false;
        bool patch_libc = true;
        bool served_reads_only = false;
    };

    constinit std::mutex pending_mutex;
    // Registered callbacks retain this request until process exit.
    pending_redirect *pending = nullptr;

    // Reads only the module's load segments, which is what the redirect range needs.
    void locate_executable_segments(const dl_phdr_info &info, raw_redirect_options &options) {
        for (ElfW(Half) index = 0; index < info.dlpi_phnum; index++) {
            const auto &segment = info.dlpi_phdr[index];
            if (segment.p_type != PT_LOAD || (segment.p_flags & PF_X) == 0) continue;

            options.start = std::min<uintptr_t>(options.start, info.dlpi_addr + segment.p_vaddr);
            options.end = std::max<uintptr_t>(options.end, info.dlpi_addr + segment.p_vaddr + segment.p_memsz);
        }
    }

    void install_for_module(const dl_phdr_info &info, pending_redirect &request) {
        auto &[library, paths, installed, redirect_contents, patch_libc, served_reads_only] = request;
        if (installed.load(std::memory_order_acquire) || info.dlpi_name == nullptr) return;

        if (const char *const slash = strrchr(info.dlpi_name, '/');
            library != (slash == nullptr ? info.dlpi_name : slash + 1))
            return;

        raw_redirect_options options{.start = UINTPTR_MAX, .preserve_descriptor_identity = true};
        options.redirect_file_contents = redirect_contents;
        options.trap_served_reads_only = served_reads_only;
        options.bypass_current_thread = native_file_hooks_bypassed;
        options.memory_changed = track_raw_memory_change;
        locate_executable_segments(info, options);

        // A protector that notices trapped reads notices the filtered process views too.
        if (redirect_contents && !served_reads_only) {
            constexpr library_view_options view{
                .contains_address = raw_redirect_contains_address,
                .filter_count = raw_redirect_filter_count,
                .enter_worker = bypass_native_file_hooks_for_thread,
            };
            if (!prepare_library_view(library.c_str(), view)) {
                LOG_ERROR("Cannot prepare process views for %s before constructors", library.c_str());
                abort();
            }
            options.snapshot_proc_file = snapshot_proc_file;
        }

        if (!install_raw_file_redirect(library.c_str(), paths, options)) {
            LOG_ERROR("Cannot install APK file redirection for %s before constructors", library.c_str());
            abort();
        }

        if (patch_libc && !prepare_native_file_hooks()) {
            LOG_ERROR("Cannot cover unpacked native file access for %s", library.c_str());
            abort();
        }

        installed.store(true, std::memory_order_release);
        LOG_INFO("APK file redirection installed for %s before constructors", library.c_str());
    }

    // Registering for both constructor and destructor callbacks fixes this signature, and the
    // request arrives as the data argument.
    // ReSharper disable once CppParameterMayBeConstPtrOrRef
    const shadowhook_dl_info_t library_initializing = [](dl_phdr_info *const info, size_t /*size*/,
                                                         void *const data) {
        install_for_module(*info, *static_cast<pending_redirect *>(data));
    };
} // namespace

bool prepare_library_file_redirect(const char *const library,
                                  const std::span<const raw_open_mapping> paths,
                                  const bool redirect_contents, const bool patch_libc,
                                  const bool served_reads_only) {
    const std::scoped_lock lock(pending_mutex);
    
    if (pending != nullptr) return pending->library == library;
    if (paths.empty()) return false;

    auto request = std::make_unique<pending_redirect>();
    request->library = library;
    request->paths.assign_range(paths);
    request->redirect_contents = redirect_contents;
    request->patch_libc = patch_libc;
    request->served_reads_only = served_reads_only;
    
    if (const int initialized = shadowhook_init(SHADOWHOOK_MODE_SHARED, false); initialized != 0) {
        LOG_ERROR("ShadowHook initialization failed: %d", initialized);
        return false;
    }
    
    if (shadowhook_register_dl_init_callback(library_initializing, nullptr, request.get()) != 0) {
        LOG_ERROR("Registering native constructor callback failed: %d", shadowhook_get_errno());
        return false;
    }
    
    pending = request.release();
    
    LOG_INFO("Waiting for %s to install APK file redirection", library);
    return true;
}

bool preload_raw_redirect_library(const char *const path) {
    // The caller's namespace is the app's, so the app's own later load of this path reuses it.
    if (dlopen(path, RTLD_NOW) == nullptr) {
        // NOLINTNEXTLINE(concurrency-mt-unsafe): the Kotlin caller is synchronized, and this only logs.
        LOG_ERROR("Cannot preload %s: %s", path, dlerror());
        return false;
    }

    struct module_query {
        const char *path = nullptr;
        raw_redirect_options options;
    } query{.path = path, .options = {.start = UINTPTR_MAX}};

    // The loader requires a mutable module pointer and an int result in its callback signature.
    // ReSharper disable once CppParameterMayBeConstPtrOrRef
    dl_iterate_phdr(
        [](dl_phdr_info *const info, size_t /*size*/, void *const data) {
            if (auto &[wanted, options] = *static_cast<module_query *>(data);
                info->dlpi_name != nullptr && strcmp(info->dlpi_name, wanted) == 0)
                locate_executable_segments(*info, options);
            return 0;
        },
        &query);

    if (query.options.start >= query.options.end ||
        !extend_raw_file_redirect(query.options.start, query.options.end)) {
        LOG_ERROR("Cannot redirect APK file access for %s", path);
        return false;
    }
    // Its libc imports read files too.
    if (const char *const slash = strrchr(path, '/'); !hook_library_file_imports(slash == nullptr ? path : slash + 1))
        return false;

    LOG_INFO("APK file redirection covers preloaded %s", path);
    return true;
}
