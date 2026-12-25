// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect_internal.h"
#include <sys/mman.h>
#include <sys/syscall.h>
#include <array>
#include <algorithm>
#include <utility>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    bool contains_address(const redirect_state &state, const uintptr_t address) {
        if (address >= state.start && address <= state.end) return true;

        for (const executable_range *range = state.unpacked_ranges.load(std::memory_order_acquire);
             range != nullptr; range = range->next)
            if (address >= range->start && address <= range->end) return true;

        return false;
    }

    bool supports_syscall(const redirect_state &state, const int number) {
        if (is_open_syscall(number)) return true;
        if (number == __NR_mprotect) return state.redirect_file_contents && state.memory_changed != nullptr;

        if (state.redirect_file_contents &&
            (number == __NR_read || number == __NR_pread64 || number == __NR_close || is_mmap_syscall(number) ||
             is_preadv_syscall(number)
#ifdef __NR_lseek
             || number == __NR_lseek
#endif
#ifdef __NR__llseek
             || number == __NR__llseek
#endif
             ))
            return true;

        return state.preserve_descriptor_identity &&
               (is_readlink_syscall(number) || is_fstat_syscall(number) || is_fstatat_syscall(number));
    }

    namespace {
        // Serves [number] from the file the redirect keeps; [mapping] receives the path mapping it used.
        long redirect_by_kind(const redirect_state &state, const int number, const syscall_arguments &arguments,
                              int &mapping) {
            if (state.redirect_file_contents && !is_open_syscall(number) && !is_readlink_syscall(number) &&
                !is_fstat_syscall(number) && !is_fstatat_syscall(number))
                return redirect_content_io(state, number, arguments, mapping);
            if (state.preserve_descriptor_identity && !is_open_syscall(number))
                return redirect_metadata(state, number, arguments, mapping);
            return redirect_open(state, number, arguments, mapping);
        }
    } // namespace

    long redirect_file_syscall(redirect_state &state, const int number, const syscall_arguments &arguments,
                               const uintptr_t caller) {
        int mapping = -1;
        const long result = number == __NR_mprotect
                                ? identity_crisis_raw_syscall(number, arguments.first, arguments.second,
                                                              arguments.third, 0, 0, 0)
                                : redirect_by_kind(state, number, arguments, mapping);

        report_event(state, number, result, mapping, arguments, caller);
        if (state.memory_changed == nullptr || (result < 0 && result >= -4095)) return result;

        if (number == __NR_mprotect)
            state.memory_changed(caller, static_cast<uintptr_t>(arguments.first),
                                 static_cast<size_t>(arguments.second), static_cast<int>(arguments.third), false);
        else if (is_mmap_syscall(number) &&
                 (static_cast<unsigned long>(arguments.fourth) & static_cast<unsigned long>(MAP_ANONYMOUS)) != 0)
            state.memory_changed(caller, static_cast<uintptr_t>(result), static_cast<size_t>(arguments.second),
                                 static_cast<int>(arguments.third), true);
        return result;
    }

} // namespace identity_crisis::redirect
