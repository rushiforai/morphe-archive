// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// A process outside the app, such as an executable the app has adb shell run, loads this library
// through LD_PRELOAD. Before that process's code runs, the library redirects its opens of the APK
// files IDENTITY_CRISIS_APK_PATHS lists as "installed:replacement" pairs, joined by ':' as well,
// since Android's install paths never contain one. It then removes its variables and LD_PRELOAD,
// and adds them back for each program the process starts, so a program that starts others, as a
// userspace kernel starts each guest process, keeps the redirection in all of them.

// ReSharper disable CppUnusedIncludeDirective
#include <unistd.h>

#include <array>
#include <memory>
#include <optional>
#include <ranges>
#include <string>
#include <string_view>

#include "exec_propagation.h"
#include "import_file_hooks.h"
#include "program_abi.h"
#include "logging.h"
// ReSharper restore CppUnusedIncludeDirective

namespace {
    constexpr std::string_view diagnostics_variable = "IDENTITY_CRISIS_DIAGNOSTICS";
    constexpr std::string_view preload_variable = "LD_PRELOAD";

    // An inert entry that takes a removed variable's place.
    constinit auto removed_entry = std::to_array("IDENTITY_CRISIS_REMOVED=");

    // Removes [name] from the environment and returns its value. The constructor runs while the
    // dynamic linker loads the process, before any other thread exists, so it edits environ in
    // place rather than through getenv and unsetenv, which other threads could race. exec passes
    // environ on, so the processes this one starts no longer see the variable. The entry is
    // replaced rather than dropped: environ is the array on the initial stack, and programs such
    // as a userspace kernel find the auxiliary vector right after its terminating null.
    std::optional<std::string> take_variable(const std::string_view name) {
        if (environ == nullptr) return std::nullopt;

        std::optional<std::string> value;
        for (char **entry = environ; *entry != nullptr; ++entry) {
            if (const std::string_view variable(*entry);
                variable.starts_with(name) && variable.substr(name.size()).starts_with('=')) {
                value.emplace(variable.substr(name.size() + 1));
                *entry = removed_entry.data();
            }
        }
        return value;
    }

    std::unique_ptr<path_mappings> parse_mappings(const std::string_view value) {
        auto table = std::make_unique<path_mappings>();
        std::optional<std::string> installed;
        for (const auto path: value | std::views::split(':')) {
            std::string text(path.begin(), path.end());
            if (!installed) {
                installed = std::move(text);
                continue;
            }

            LOG_DEBUG("Preloaded path mapping: %s -> %s", installed->c_str(), text.c_str());
            table->push_back({.installed = std::move(*installed), .replacement = std::move(text)});
            installed.reset();
        }

        if (table->empty() || installed) {
            LOG_ERROR("Rejected preloaded path mappings: %.*s", static_cast<int>(value.size()),
                      value.data());
            return nullptr;
        }
        return table;
    }

    [[gnu::constructor]] void install_preloaded_file_redirect() {
        // Without mappings, this is the app process or another one that loaded the library itself.
        const std::optional<std::string> paths = take_variable(paths_variable);
        if (!paths) return;

        const std::optional<std::string> enabled = take_variable(diagnostics_variable);
        diagnostics.store(enabled == "1", std::memory_order_relaxed);
        take_variable(preload_variable);

        auto table = parse_mappings(*paths);
        if (table == nullptr) return;

        if (!install_file_redirect(std::move(table), true)) {
            LOG_ERROR("Preloaded file redirection failed");
            return;
        }

        // A program that starts others from its own executable, as a userspace kernel starts each
        // guest process, needs the redirection in all of them, whichever their ABI.
        const std::string libraries = take_variable(libraries_variable).value_or(":");
        if (const std::optional<std::string_view> other_library = other_abi_library(libraries);
            !other_library || !propagate_file_redirect_to_children(*other_library))
            LOG_ERROR("Preloaded file redirection cannot reach child processes");
    }
} // namespace
