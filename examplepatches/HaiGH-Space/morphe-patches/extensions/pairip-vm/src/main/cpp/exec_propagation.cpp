// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// Programs the app process starts lose its hooks, so one that reads the installed APK, such as a
// virtual machine's guest launcher, sees the patched signature. The exec hooks add LD_PRELOAD and
// the path table to the program's environment; preload.cpp then installs the same redirection in
// the program, removes the variables and starts propagating them in turn.

// ReSharper disable CppUnusedIncludeDirective
#include "exec_propagation.h"

#include <dlfcn.h>
#include <sys/syscall.h>

#include <algorithm>
#include <array>
#include <atomic>
#include <cstddef>
#include <span>
#include <string>
#include <string_view>

#include "bytehook.h"
#include "import_file_hooks.h"
#include "logging.h"
#include "program_abi.h"
// ReSharper restore CppUnusedIncludeDirective

namespace {
    constexpr std::string_view preload_variable = "LD_PRELOAD";
    constinit auto diagnostics_entry = std::to_array("IDENTITY_CRISIS_DIAGNOSTICS=1");

    // Built once before the hooks are registered and never freed, since the hooks read them
    // without locking. A null preload entry means that ABI's library is unavailable.
    struct propagation {
        per_abi<std::string *> preload_entries;
        std::string *paths_entry = nullptr;
        std::string *libraries_entry = nullptr;
    };

    constinit std::atomic<const propagation *> state{nullptr};

    // The entries of [environment], or one past the limit when it holds more.
    std::span<char *const> entries(char *const *const environment) {
        if (environment == nullptr) return {};

        char *const *end = environment;
        for (size_t count = 0; *end != nullptr && count <= max_environment_entries; ++count) ++end;
        return {environment, end};
    }

    bool defines(const std::span<char *const> environment, const std::string_view name) {
        return std::ranges::any_of(environment, [name](const std::string_view variable) {
            return variable.starts_with(name) && variable.substr(name.size()).starts_with('=');
        });
    }

    // execve often runs in a vfork child, which shares the parent's memory: this proxy neither
    // allocates nor logs, and builds the new environment on the stack.
    int execve_proxy(const char *const path, char *const *const argv, char *const *const envp) {
        BYTEHOOK_STACK_SCOPE();
        exec_environment buffer{};
        return BYTEHOOK_CALL_PREV(execve_proxy, path, argv,
                                  propagated_environment(path, envp, buffer));
    }

    // The file this library was loaded from, which a zip path names for an uncompressed APK entry.
    const char *library_path() {
        Dl_info info{};
        if (dladdr(reinterpret_cast<const void *>(execve_proxy), &info) == 0) return nullptr;
        return info.dli_fname;
    }

    std::string *new_entry(const std::string_view name, const std::string_view value) {
        return new std::string(std::string(name).append("=").append(value));
    }

    // The path table as preload.cpp reads it. Android's install paths never contain ':', which
    // separates the pairs too.
    std::string joined_paths(const path_mappings &mappings) {
        std::string paths;
        for (const auto &[installed, replacement]: mappings) {
            if (!paths.empty()) paths.push_back(':');
            paths.append(installed).append(":").append(replacement);
        }
        return paths;
    }

    // The environment entries the exec hooks add, for [libraries] of either ABI.
    const propagation *build_propagation(const per_abi<std::string_view> &libraries,
                                         const path_mappings &mappings) {
        const std::string both = std::string(libraries.at(library_abi::bits_64))
                                         .append(":")
                                         .append(libraries.at(library_abi::bits_32));
        auto *const built = new propagation{
            .preload_entries = {},
            .paths_entry = new_entry(paths_variable, joined_paths(mappings)),
            .libraries_entry = new_entry(libraries_variable, both),
        };
        for (const library_abi abi: {library_abi::bits_64, library_abi::bits_32})
            if (!libraries.at(abi).empty())
                built->preload_entries.at(abi) = new_entry(preload_variable, libraries.at(abi));
        return built;
    }

    bool hook_execve() {
        if (const int status = bytehook_init(BYTEHOOK_MODE_AUTOMATIC, false);
            status != BYTEHOOK_STATUS_CODE_OK) {
            LOG_ERROR("bytehook initialization failed: %d", status);
            return false;
        }
        if (bytehook_hook_all(nullptr, "execve", reinterpret_cast<void *>(execve_proxy), nullptr,
                              nullptr) != nullptr)
            return true;
        LOG_ERROR("Hooking execve failed");
        return false;
    }
} // namespace

char *const *propagated_environment(const char *const path, char *const *const envp,
                                    exec_environment &buffer) {
    const propagation *const current = state.load(std::memory_order_acquire);
    const std::span<char *const> inherited = entries(envp);

    // A program that already preloads a library keeps its own LD_PRELOAD.
    if (current == nullptr || inherited.size() > max_environment_entries ||
        defines(inherited, preload_variable) || defines(inherited, paths_variable))
        return envp;

    std::string *const preload = current->preload_entries.at(program_abi(path));
    if (preload == nullptr) return envp;

    auto *next = std::ranges::copy(inherited, buffer.begin()).out;
    *next++ = preload->data();
    *next++ = current->paths_entry->data();
    *next++ = current->libraries_entry->data();
    if (diagnostics_enabled()) *next++ = diagnostics_entry.data();
    *next = nullptr;
    return buffer.data();
}

bool is_exec_syscall(const long number) {
    return number == __NR_execve || number == __NR_execveat;
}

std::array<long, 6> propagated_exec_arguments(const long number, std::array<long, 6> arguments,
                                              exec_environment &buffer) {
    // execveat's path may be relative to a directory descriptor; it then serves only to find the
    // program's ABI.
    const size_t path = number == __NR_execveat ? 1 : 0;
    long &envp = arguments.at(path + 2);
    envp = reinterpret_cast<long>(
            propagated_environment(reinterpret_cast<const char *>(arguments.at(path)),
                                   reinterpret_cast<char *const *>(envp), buffer));
    return arguments;
}

bool propagate_file_redirect_to_children(const std::string_view other_library) {
    if (state.load(std::memory_order_acquire) != nullptr) return true;

    const path_mappings *const mappings = installed_path_mappings();
    if (mappings == nullptr || mappings->empty()) {
        LOG_ERROR("Child process redirection needs the installed path mappings");
        return false;
    }

    const char *const library = library_path();
    if (library == nullptr || *library != '/') {
        LOG_ERROR("Child process redirection cannot locate this library");
        return false;
    }

    per_abi<std::string_view> libraries;
    libraries.at(process_abi) = library;
    libraries.at(other_abi) = other_library;
    const propagation *const built = build_propagation(libraries, *mappings);
    state.store(built, std::memory_order_release);
    if (!hook_execve()) return false;

    LOG_INFO("Programs started with execve preload this library (%s) for %zu path mappings",
             built->libraries_entry->c_str(), mappings->size());
    return true;
}
