// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

#include <array>
#include <cstddef>
#include <string_view>

// The path table a preloaded program reads, as "installed:replacement" pairs joined by ':'.
inline constexpr std::string_view paths_variable = "IDENTITY_CRISIS_APK_PATHS";
// This library for both ABIs, as "64-bit:32-bit"; either may be empty.
inline constexpr std::string_view libraries_variable = "IDENTITY_CRISIS_PRELOADS";

// Larger environments are passed on unchanged rather than copied onto the stack.
inline constexpr size_t max_environment_entries = 1024;

// Room for an inherited environment, the added variables and the terminating null.
using exec_environment = std::array<char *, max_environment_entries + 5>;

// Makes every program this process later starts with execve preload this library with the
// installed path table, so it reads the original APK files too. [other_library] is this library
// for the other ABI, empty when unavailable, for programs of that ABI. Needs install_file_redirect
// first; later calls do nothing.
[[nodiscard]] bool propagate_file_redirect_to_children(std::string_view other_library);

// The environment program [path] started with [envp] gets: [envp] plus the variables that make it
// preload this library for its ABI, built in [buffer] without allocating, since execve may run in a
// vfork child. Returns [envp] itself before propagation starts, when it already sets them, or when
// the program's ABI has no library.
char *const *propagated_environment(const char *path, char *const *envp, exec_environment &buffer);

// Whether syscall() [number] starts a program.
bool is_exec_syscall(long number);

// The syscall() [arguments] of exec [number] with the environment propagated_environment gives the
// program, built in [buffer].
std::array<long, 6> propagated_exec_arguments(long number, std::array<long, 6> arguments,
                                              exec_environment &buffer);
