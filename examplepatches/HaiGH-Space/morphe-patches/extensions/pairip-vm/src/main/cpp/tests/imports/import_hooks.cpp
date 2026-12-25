// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// Checks what the libc import hooks of the default APK file access show app code: an installed
// file reads as its replacement and is described as the installed file with the replacement's
// size, while Android's resource loaders keep the installed file.

// ReSharper disable CppUnusedIncludeDirective
#include "import_file_hooks.h"

#include <fcntl.h>
#include <sys/stat.h>
#include <unistd.h>

#ifdef NDEBUG
#undef NDEBUG
#endif

#include <array>
#include <cassert>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <memory>
#include <string>
#include <string_view>
// ReSharper restore CppUnusedIncludeDirective

#define PROBE_FUNCTIONS(prefix)                                                                \
    extern "C" int prefix##open(const char *path);                                            \
    extern "C" int prefix##stat(const char *path, struct stat *value);                        \
    extern "C" int prefix##lstat(const char *path, struct stat *value);                       \
    extern "C" int prefix##fstatat(const char *path, struct stat *value);                     \
    extern "C" int prefix##fstat(int descriptor, struct stat *value);                         \
    extern "C" ssize_t prefix##readlink(const char *path, char *buffer, size_t size);       \
    extern "C" ssize_t prefix##readlink_chk(const char *path, char *buffer, size_t size);   \
    extern "C" long prefix##syscall_fstat(int descriptor, struct stat *value);                \
    extern "C" long prefix##syscall_fstatat(const char *path, struct stat *value);            \
    extern "C" long prefix##syscall_readlinkat(const char *path, char *buffer, size_t size);

PROBE_FUNCTIONS(app_)
PROBE_FUNCTIONS(resource_)

namespace {
    constexpr std::string_view installed_contents = "installed, patched";
    constexpr std::string_view replacement_contents = "replacement, the original APK";

    std::string write_file(const std::string &path, const std::string_view contents,
                           const mode_t mode) {
        // Select libc's variadic overload explicitly, as FORTIFY adds fixed-argument ones.
        int (*const open_file)(const char *, int, ...) = open;
        const int descriptor =
                open_file(path.c_str(), O_WRONLY | O_CREAT | O_TRUNC | O_CLOEXEC, mode);
        assert(descriptor >= 0);
        assert(write(descriptor, contents.data(), contents.size()) ==
               static_cast<ssize_t>(contents.size()));
        assert(fchmod(descriptor, mode) == 0);
        assert(close(descriptor) == 0);
        return path;
    }

    std::string read_contents(const int descriptor) {
        assert(descriptor >= 0);
        std::array<char, 128> buffer{};
        const ssize_t length = read(descriptor, buffer.data(), buffer.size());
        assert(length >= 0);
        return {buffer.data(), static_cast<size_t>(length)};
    }

    bool same_file(const struct stat &left, const struct stat &right) {
        return left.st_dev == right.st_dev && left.st_ino == right.st_ino;
    }

    // The installed file's identity, owner and permissions, with the replacement's size.
    void expect_installed(const struct stat &value, const struct stat &installed,
                          const struct stat &replacement) {
        assert(same_file(value, installed));
        assert(value.st_mode == installed.st_mode);
        assert(value.st_uid == installed.st_uid);
        assert(value.st_size == replacement.st_size);
    }

    std::string link_target(const int descriptor) {
        const std::string link = "/proc/self/fd/" + std::to_string(descriptor);
        std::array<char, 4096> target{};
        const ssize_t length = app_readlink(link.c_str(), target.data(), target.size());
        assert(length > 0);
        return {target.data(), static_cast<size_t>(length)};
    }
} // namespace

int main() {
    std::string pattern = "/data/local/tmp/identity-crisis-imports-XXXXXX";
    const char *const created = mkdtemp(pattern.data());
    assert(created != nullptr);
    const std::string directory = created;
    // The installed file is readable by everyone and the replacement is private, as on Android.
    const std::string installed_path =
            write_file(directory + "/base.apk", installed_contents, 0644);
    const std::string replacement_path =
            write_file(directory + "/original-base.apk", replacement_contents, 0600);
    const std::string unrelated_path = write_file(directory + "/other.apk", "other", 0600);

    struct stat installed{};
    struct stat replacement{};
    struct stat unrelated{};
    assert(stat(installed_path.c_str(), &installed) == 0);
    assert(stat(replacement_path.c_str(), &replacement) == 0);
    assert(stat(unrelated_path.c_str(), &unrelated) == 0);

    auto table = std::make_unique<path_mappings>();
    table->push_back({.installed = installed_path, .replacement = replacement_path});
    assert(install_file_redirect(std::move(table), true));

    // App code opens the original and sees the installed file's metadata with its size.
    const int redirected = app_open(installed_path.c_str());
    struct stat value{};
    assert(app_fstat(redirected, &value) == 0);
    expect_installed(value, installed, replacement);
    assert(link_target(redirected) == installed_path);
    const std::string fortified_link = "/proc/self/fd/" + std::to_string(redirected);
    std::array<char, 4096> fortified{};
    const ssize_t fortified_length = app_readlink_chk(fortified_link.c_str(), fortified.data(), fortified.size());
    assert(fortified_length > 0);
    assert(std::string_view(fortified.data(), static_cast<size_t>(fortified_length)) == installed_path);
    assert(read_contents(redirected) == replacement_contents);
    assert(close(redirected) == 0);

    // Spelling variants of the installed path are redirected too.
    const int dotted = app_open((directory + "/./x/..//base.apk").c_str());
    assert(read_contents(dotted) == replacement_contents);
    assert(close(dotted) == 0);

    for (const auto lookup: {app_stat, app_lstat, app_fstatat}) {
        assert(lookup(installed_path.c_str(), &value) == 0);
        expect_installed(value, installed, replacement);
    }

    // Libraries that call syscall() directly see the same.
    const int raw = app_open(installed_path.c_str());
    assert(app_syscall_fstat(raw, &value) == 0);
    expect_installed(value, installed, replacement);
    assert(app_syscall_fstatat(installed_path.c_str(), &value) == 0);
    expect_installed(value, installed, replacement);
    const std::string raw_link = "/proc/self/fd/" + std::to_string(raw);
    std::array<char, 4096> raw_target{};
    const long raw_length = app_syscall_readlinkat(raw_link.c_str(), raw_target.data(), raw_target.size());
    assert(raw_length > 0);
    assert(std::string_view(raw_target.data(), static_cast<size_t>(raw_length)) == installed_path);
    assert(close(raw) == 0);

    // A descriptor still on the installed file reads it, so it keeps the installed size. Paths are
    // matched without resolving symlinks.
    const std::string alias_path = directory + "/alias.apk";
    assert(symlink(installed_path.c_str(), alias_path.c_str()) == 0);
    const int direct = app_open(alias_path.c_str());
    assert(app_fstat(direct, &value) == 0);
    assert(same_file(value, installed) && value.st_size == installed.st_size);
    assert(read_contents(direct) == installed_contents);
    assert(close(direct) == 0);

    // Unrelated files are untouched.
    assert(app_stat(unrelated_path.c_str(), &value) == 0);
    assert(same_file(value, unrelated) && value.st_mode == unrelated.st_mode);
    const int other = app_open(unrelated_path.c_str());
    assert(link_target(other) == unrelated_path);
    assert(close(other) == 0);

    // A short readlink buffer receives a prefix of the installed path.
    const int truncated = app_open(installed_path.c_str());
    const std::string link = "/proc/self/fd/" + std::to_string(truncated);
    std::array<char, 8> prefix{};
    assert(app_readlink(link.c_str(), prefix.data(), prefix.size()) ==
           static_cast<ssize_t>(prefix.size()));
    assert(std::string_view(prefix.data(), prefix.size()) ==
           std::string_view(installed_path).substr(0, prefix.size()));
    assert(close(truncated) == 0);

    // Resource loaders read the patched installed file and see its real metadata.
    const int resources = resource_open(installed_path.c_str());
    assert(read_contents(resources) == installed_contents);
    assert(close(resources) == 0);
    assert(resource_stat(installed_path.c_str(), &value) == 0);
    assert(same_file(value, installed) && value.st_size == installed.st_size);

    for (const auto &path: {installed_path, replacement_path, unrelated_path, alias_path})
        assert(unlink(path.c_str()) == 0);
    assert(rmdir(directory.c_str()) == 0);
    puts("Import file hook checks passed");
}
