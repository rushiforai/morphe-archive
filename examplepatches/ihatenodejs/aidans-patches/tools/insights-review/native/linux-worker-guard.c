/*
 * linux-worker-guard — Linux worker launcher and isolation guard for one
 * insights-review provider worker.
 *
 * This is the enforceable Linux counterpart to the (macOS-only, inert) seatbelt
 * profile builder in `src/provider/sandbox-profile.ts`. It is a single
 * self-contained C file with no third-party dependencies. It is NOT a generic
 * sandbox: it launches exactly one fixed worker executable with one fixed code
 * tree, inside a private root, with no network, no host home, no inherited
 * credentials, and it owns the whole process tree's lifetime.
 *
 * What it enforces:
 *
 *   - private user, mount, PID, network, IPC, and UTS namespaces (no
 *     setuid helper, no root, no system packages);
 *   - an empty network namespace: only an administratively DOWN loopback
 *     exists, so there is no route, no DNS, no host loopback, and no shared
 *     TCP/UDP; a seccomp filter additionally denies AF_INET/AF_INET6/
 *     AF_PACKET socket creation and io_uring_setup/enter/register in the
 *     worker;
 *   - a Landlock EXECUTE ruleset (Linux 5.13+, ABI 1) that permits execve()
 *     only for the fixed runtime and its dynamic loader; every other
 *     executable file in the read-only library tree is visible but cannot be
 *     started;
 *   - a private tmpfs root containing the single runtime binary, a read-only
 *     code tree, a read-only library tree, a read-only minimal `/etc`, four
 *     character devices, a fresh `/proc`, an ephemeral `/tmp`, exactly one
 *     host-backed writable directory (`/job`), and the broker's Unix socket
 *     file bound read-only at the fixed guest path `/job/broker.sock`;
 *   - a fixed, credential-free environment and closed file descriptors beyond
 *     stdio (close_range, else complete /proc enumeration; any close denial is
 *     fatal);
 *   - a non-dumpable namespace init that refuses ptrace and drops all
 *     capabilities after building the root, before forking the worker; the
 *     worker therefore cannot ptrace/process_vm_writev the init to reacquire
 *     mount capabilities or clear read-only attributes;
 *   - whole-process-tree cancellation: the guard's namespace init reaps every
 *     descendant, and killing the init destroys the PID namespace (the kernel
 *     kills all remaining members); the guard also kills the tree when its
 *     parent (the TypeScript launcher) dies or closes stdin, on SIGTERM/
 *     SIGINT/SIGHUP, and on wall-clock timeout.
 *
 * What it does not constrain, and does not claim to:
 *
 *   - the runtime is an interpreter (and Bun has a JIT). Landlock and the
 *     seccomp filter restrict which programs execve() may start, but the
 *     worker owns the bytes the runtime interprets (its pinned code tree, its
 *     job directory, `/tmp`) and a JIT ultimately emits native code. Run a
 *     runtime whose code-loading policy you trust; the guard cannot
 *     distinguish "the pinned entry point" from another JS file the worker
 *     writes.
 *   - read-only library directories are mounted whole so shared objects load.
 *     Landlock prevents execve() of helper binaries inside them; the worker
 *     can still map library code, which yields no host capability.
 *   - the dynamic loader is executable by the worker (the kernel needs it for
 *     the runtime's PT_INTERP, and Landlock's path rule cannot distinguish
 *     loader-as-interpreter from loader-as-program). A JIT-capable runtime
 *     already permits native code, so this is not treated as an exec fence.
 *   - there is no cgroup, no general seccomp policy beyond the socket-ABI
 *     filter, no syscall logging, and no resource cgroup accounting.
 *     Memory/CPU limits are the parent's and the deployment's responsibility.
 *   - mount attributes require mount_setattr(2) with AT_RECURSIVE; the classic
 *     MS_REMOUNT fallback cannot recurse and is deliberately not used. A
 *     kernel without mount_setattr fails closed.
 *   - the guard trusts its invoker to choose the job directory, broker socket,
 *     runtime, and code root. It validates them (absolute, canonical,
 *     non-overlapping, private job directory, broker socket and directory
 *     permissions/access) and refuses on failure, but it is not a boundary
 *     against the process that starts it.
 *   - the guard must be launched as the worker's own service identity. It maps
 *     the invoking UID/GID to guest 0/0; it cannot create a distinct UID
 *     without privilege. Distinct worker-vs-broker UIDs and supplementary
 *     group retention are therefore deployment properties: the worker unit
 *     runs as its own UID in the broker's dedicated group. The guard never
 *     calls setgroups/initgroups and never adds capabilities.
 *
 * Exit codes (also read by the TypeScript launcher):
 *   0        worker exited 0
 *   1..123   worker's own exit status
 *   2        invalid usage or configuration
 *   3        required kernel facility unavailable (fail closed): unprivileged
 *            user namespaces, mount/network/PID namespaces, procfs, seccomp,
 *            or Landlock (Linux 5.13+, ABI 1)
 *   4        sandbox setup failed (fail closed)
 *   124      wall-clock timeout
 *   125      cancelled (parent died, stdin closed, or a terminating signal)
 *   126      guard internal failure
 *   127      worker exec failed
 *   128+N    worker or guard terminated by signal N
 *
 * Build: `cc -O2 -Wall -Wextra -std=c11 -o linux-worker-guard \
 *         native/linux-worker-guard.c`
 */

#define _GNU_SOURCE

#include <dirent.h>
#include <errno.h>
#include <fcntl.h>
#include <grp.h>
#include <limits.h>
#include <linux/audit.h>
#include <linux/capability.h>
#include <linux/filter.h>
#include <linux/prctl.h>
#include <linux/seccomp.h>
#include <sched.h>
#include <poll.h>
#include <signal.h>
#include <stdarg.h>
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/mount.h>
#include <sys/prctl.h>
#include <sys/resource.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/syscall.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <time.h>
#include <unistd.h>

#ifndef MS_NOSUID
#define MS_NOSUID (1UL << 1)
#endif
#ifndef MS_NODEV
#define MS_NODEV (1UL << 2)
#endif
#ifndef MS_NOEXEC
#define MS_NOEXEC (1UL << 3)
#endif

#if defined(__x86_64__)
#define GUARD_SYS_socket 41
#elif defined(__aarch64__)
#define GUARD_SYS_socket 198
#else
#error "linux-worker-guard supports only x86_64 and aarch64"
#endif

/* Landlock ABI constants kept local so the guard does not depend on how new
 * the distribution's kernel headers are. */
#define GUARD_LANDLOCK_CREATE_RULESET_VERSION 1U
#define GUARD_LANDLOCK_RULE_PATH_BENEATH 1
#ifndef LANDLOCK_ACCESS_FS_EXECUTE
#define LANDLOCK_ACCESS_FS_EXECUTE (1ULL << 0)
#endif
struct guard_landlock_ruleset_attr {
  uint64_t handled_access_fs;
};
struct guard_landlock_path_beneath_attr {
  uint64_t allowed_access;
  int32_t parent_fd;
} __attribute__((packed));
#ifndef SYS_close_range
#define SYS_close_range 436
#endif
#ifndef SYS_landlock_create_ruleset
#define SYS_landlock_create_ruleset 444
#endif
#ifndef SYS_landlock_add_rule
#define SYS_landlock_add_rule 445
#endif
#ifndef SYS_landlock_restrict_self
#define SYS_landlock_restrict_self 446
#endif

#ifndef SYS_mount_setattr
#define SYS_mount_setattr 442
#endif
#define GUARD_MOUNT_ATTR_RDONLY (1ULL << 0)
#define GUARD_MOUNT_ATTR_NOSUID (1ULL << 1)
#define GUARD_MOUNT_ATTR_NODEV (1ULL << 2)
#define GUARD_MOUNT_ATTR_NOEXEC (1ULL << 3)
#define GUARD_AT_RECURSIVE 0x8000
struct guard_mount_attr {
  uint64_t attr_set;
  uint64_t attr_clr;
  uint64_t propagation;
  uint64_t userns_fd;
};

#define GUARD_DIE_USAGE 2
#define GUARD_DIE_UNSUPPORTED 3
#define GUARD_DIE_SETUP 4
#define GUARD_EXIT_TIMEOUT 124
#define GUARD_EXIT_CANCELLED 125
#define GUARD_EXIT_INTERNAL 126
#define GUARD_DIE_INTERNAL 126

#define PATH_BUFFER (PATH_MAX + 1)

struct guard_config {
  char job_dir[PATH_BUFFER];
  char broker_socket[PATH_BUFFER];
  char broker_dir[PATH_BUFFER];
  char runtime[PATH_BUFFER];
  char code_root[PATH_BUFFER];
  char entry[PATH_BUFFER];
  char entry_absolute[PATH_BUFFER];
  char stage[PATH_BUFFER];
  long timeout_ms;
  bool probe;
  bool test_deny_close_range;
  bool test_deny_close;
};

static void guard_log(const char *format, ...) {
  va_list args;
  fputs("linux-worker-guard: ", stderr);
  va_start(args, format);
  vfprintf(stderr, format, args);
  va_end(args);
  fputc('\n', stderr);
}

/* Async-signal-safe failure used after fork; never allocates. */
static void child_fail(int code, const char *message) {
  char buffer[512];
  int length = snprintf(buffer, sizeof(buffer), "linux-worker-guard: %s\n",
                        message);
  if (length > 0) {
    size_t written = 0;
    size_t total = (size_t)length < sizeof(buffer) ? (size_t)length
                                                   : sizeof(buffer) - 1;
    while (written < total) {
      ssize_t n = write(STDERR_FILENO, buffer + written, total - written);
      if (n <= 0)
        break;
      written += (size_t)n;
    }
  }
  _exit(code);
}

static bool is_absolute_path(const char *path) {
  return path != NULL && path[0] == '/' && path[1] != '\0';
}

/* Reject '' segments, '.' and '..'. Callers feed canonical absolute paths. */
static bool has_dot_components(const char *path) {
  const char *start = path[0] == '/' ? path + 1 : path;
  while (*start != '\0') {
    const char *slash = strchr(start, '/');
    size_t length = slash == NULL ? strlen(start) : (size_t)(slash - start);
    if (length == 0 || (length == 1 && start[0] == '.') ||
        (length == 2 && start[0] == '.' && start[1] == '.')) {
      return true;
    }
    if (slash == NULL)
      break;
    start = slash + 1;
  }
  return false;
}

static bool path_is_within(const char *parent, const char *child) {
  size_t length = strlen(parent);
  if (strcmp(parent, child) == 0)
    return true;
  return strncmp(parent, child, length) == 0 && child[length] == '/';
}

static int canonical_path(const char *value, const char *label, char *out) {
  if (!is_absolute_path(value)) {
    guard_log("%s must be an absolute path: %s", label, value ? value : "");
    return -1;
  }
  if (strchr(value, '\0') == NULL && strlen(value) >= PATH_MAX) {
    guard_log("%s is too long", label);
    return -1;
  }
  if (has_dot_components(value)) {
    guard_log("%s must not contain '.', '..', or empty segments: %s", label,
              value);
    return -1;
  }
  char resolved[PATH_BUFFER];
  if (realpath(value, resolved) == NULL) {
    guard_log("%s cannot be resolved: %s: %s", label, value, strerror(errno));
    return -1;
  }
  if (strlen(resolved) >= PATH_MAX) {
    guard_log("%s resolves to an over-long path", label);
    return -1;
  }
  memcpy(out, resolved, strlen(resolved) + 1);
  return 0;
}

static int require_private_dir(const char *path, const char *label) {
  struct stat status;
  if (lstat(path, &status) != 0) {
    guard_log("%s is inaccessible: %s: %s", label, path, strerror(errno));
    return -1;
  }
  if (!S_ISDIR(status.st_mode)) {
    guard_log("%s must be a directory: %s", label, path);
    return -1;
  }
  if (status.st_uid != geteuid()) {
    guard_log("%s must be owned by the invoking user: %s", label, path);
    return -1;
  }
  if ((status.st_mode & 0077) != 0) {
    guard_log("%s must be private (mode 0700): %s", label, path);
    return -1;
  }
  return 0;
}

static int require_empty_dir(const char *path, const char *label) {
  DIR *directory = opendir(path);
  if (directory == NULL) {
    guard_log("%s cannot be opened: %s: %s", label, path, strerror(errno));
    return -1;
  }
  struct dirent *entry;
  int result = 0;
  while ((entry = readdir(directory)) != NULL) {
    if (strcmp(entry->d_name, ".") == 0 || strcmp(entry->d_name, "..") == 0)
      continue;
    guard_log("%s must be empty: %s", label, path);
    result = -1;
    break;
  }
  closedir(directory);
  return result;
}

static int validate_entry(struct guard_config *config) {
  if (config->entry[0] == '\0' || config->entry[0] == '/') {
    guard_log("--entry must be a non-empty path relative to --code-root");
    return -1;
  }
  if (has_dot_components(config->entry) ||
      strstr(config->entry, "\\") != NULL) {
    guard_log("--entry must not contain '.', '..', empty segments, or '\\'");
    return -1;
  }
  char joined[PATH_BUFFER];
  int length = snprintf(joined, sizeof(joined), "%s/%s", config->code_root,
                        config->entry);
  if (length < 0 || (size_t)length >= sizeof(joined)) {
    guard_log("--entry path is too long");
    return -1;
  }
  char resolved[PATH_BUFFER];
  if (realpath(joined, resolved) == NULL) {
    guard_log("--entry cannot be resolved: %s: %s", joined, strerror(errno));
    return -1;
  }
  if (!path_is_within(config->code_root, resolved) ||
      strcmp(config->code_root, resolved) == 0) {
    guard_log("--entry escapes --code-root");
    return -1;
  }
  struct stat status;
  if (stat(resolved, &status) != 0 || !S_ISREG(status.st_mode)) {
    guard_log("--entry must resolve to a regular file: %s", resolved);
    return -1;
  }
  memcpy(config->entry_absolute, resolved, strlen(resolved) + 1);
  return 0;
}

static int validate_runtime(const char *path) {
  struct stat status;
  if (stat(path, &status) != 0) {
    guard_log("--runtime is inaccessible: %s: %s", path, strerror(errno));
    return -1;
  }
  if (!S_ISREG(status.st_mode)) {
    guard_log("--runtime must be a regular file: %s", path);
    return -1;
  }
  if ((status.st_mode & (S_IXUSR | S_IXGRP | S_IXOTH)) == 0) {
    guard_log("--runtime is not executable: %s", path);
    return -1;
  }
  return 0;
}

static int validate_config(struct guard_config *config) {
  {
    char resolved[PATH_BUFFER];
    if (canonical_path(config->job_dir, "--job", resolved) != 0)
      return -1;
    memcpy(config->job_dir, resolved, strlen(resolved) + 1);
  }
  if (require_private_dir(config->job_dir, "--job") != 0)
    return -1;
  if (require_empty_dir(config->stage, "--stage") != 0)
    return -1;

  {
    char resolved[PATH_BUFFER];
    if (canonical_path(config->broker_socket, "--broker-socket", resolved) != 0)
      return -1;
    memcpy(config->broker_socket, resolved, strlen(resolved) + 1);
    const char *slash = strrchr(config->broker_socket, '/');
    if (slash == NULL || strcmp(slash + 1, "broker.sock") != 0) {
      guard_log("--broker-socket must end in /broker.sock: %s",
                config->broker_socket);
      return -1;
    }
    size_t directory_length = (size_t)(slash - config->broker_socket);
    if (directory_length == 0 || directory_length >= PATH_MAX) {
      guard_log("--broker-socket directory is invalid");
      return -1;
    }
    memcpy(config->broker_dir, config->broker_socket, directory_length);
    config->broker_dir[directory_length] = '\0';
  }

  struct stat broker_dir_status;
  if (lstat(config->broker_dir, &broker_dir_status) != 0 ||
      !S_ISDIR(broker_dir_status.st_mode)) {
    guard_log("broker directory is not a real directory: %s",
              config->broker_dir);
    return -1;
  }
  /* 0700/0600 owner mode and 0710/0620 group mode are both allowed. The
   * socket bind is read-only; world access is never. The worker must be able
   * to traverse the directory and write the socket inode to connect. */
  if ((broker_dir_status.st_mode & 0007) != 0 ||
      (broker_dir_status.st_mode & 0020) != 0) {
    guard_log("broker directory must not be world-accessible or group-writable: %s",
              config->broker_dir);
    return -1;
  }
  if (access(config->broker_dir, X_OK) != 0) {
    guard_log("broker directory is not traversable by this identity: %s: %s",
              config->broker_dir, strerror(errno));
    return -1;
  }
  struct stat broker_status;
  if (lstat(config->broker_socket, &broker_status) != 0) {
    guard_log("broker socket is missing: %s: %s", config->broker_socket,
              strerror(errno));
    return -1;
  }
  if (!S_ISSOCK(broker_status.st_mode)) {
    guard_log("broker path is not a Unix socket: %s", config->broker_socket);
    return -1;
  }
  if ((broker_status.st_mode & 0007) != 0) {
    guard_log("broker socket must not be world-accessible: %s",
              config->broker_socket);
    return -1;
  }
  if (access(config->broker_socket, W_OK) != 0) {
    guard_log("broker socket is not writable by this identity: %s: %s",
              config->broker_socket, strerror(errno));
    return -1;
  }

  {
    char resolved[PATH_BUFFER];
    if (canonical_path(config->runtime, "--runtime", resolved) != 0)
      return -1;
    memcpy(config->runtime, resolved, strlen(resolved) + 1);
  }
  if (validate_runtime(config->runtime) != 0)
    return -1;
  {
    char resolved[PATH_BUFFER];
    if (canonical_path(config->code_root, "--code-root", resolved) != 0)
      return -1;
    memcpy(config->code_root, resolved, strlen(resolved) + 1);
  }
  struct stat code_status;
  if (stat(config->code_root, &code_status) != 0 ||
      !S_ISDIR(code_status.st_mode)) {
    guard_log("--code-root must be a directory: %s", config->code_root);
    return -1;
  }
  if (validate_entry(config) != 0)
    return -1;

  if (path_is_within(config->job_dir, config->code_root) ||
      path_is_within(config->code_root, config->job_dir)) {
    guard_log("--job and --code-root must not overlap");
    return -1;
  }
  if (path_is_within(config->job_dir, config->runtime)) {
    guard_log("--runtime must not be inside the writable --job directory");
    return -1;
  }
  if (path_is_within(config->job_dir, config->stage) ||
      path_is_within(config->code_root, config->stage)) {
    guard_log("--stage must not be inside --job or --code-root");
    return -1;
  }
  if (path_is_within(config->job_dir, config->entry_absolute)) {
    guard_log("--entry must not be inside the writable --job directory");
    return -1;
  }
  if (path_is_within(config->job_dir, config->broker_dir) ||
      path_is_within(config->broker_dir, config->job_dir)) {
    guard_log("--broker-socket must live outside the writable --job directory");
    return -1;
  }
  if (path_is_within(config->stage, config->broker_dir) ||
      path_is_within(config->code_root, config->broker_socket)) {
    guard_log("--broker-socket must not overlap --stage or --code-root");
    return -1;
  }
  return 0;
}

static int write_text_file(const char *path, const char *text, mode_t mode) {
  int fd = open(path, O_WRONLY | O_CREAT | O_EXCL | O_CLOEXEC, mode);
  if (fd < 0)
    return -1;
  size_t length = strlen(text);
  size_t written = 0;
  while (written < length) {
    ssize_t n = write(fd, text + written, length - written);
    if (n <= 0) {
      close(fd);
      return -1;
    }
    written += (size_t)n;
  }
  return close(fd) == 0 ? 0 : -1;
}

static int make_dir(const char *root, const char *relative, mode_t mode) {
  char path[PATH_BUFFER];
  int length = snprintf(path, sizeof(path), "%s/%s", root, relative);
  if (length < 0 || (size_t)length >= sizeof(path))
    return -1;
  if (mkdir(path, mode) != 0 && errno != EEXIST)
    return -1;
  return 0;
}

static int make_empty_file(const char *root, const char *relative,
                           mode_t mode) {
  char path[PATH_BUFFER];
  int length = snprintf(path, sizeof(path), "%s/%s", root, relative);
  if (length < 0 || (size_t)length >= sizeof(path))
    return -1;
  int fd = open(path, O_WRONLY | O_CREAT | O_EXCL | O_CLOEXEC, mode);
  if (fd < 0)
    return -1;
  return close(fd) == 0 ? 0 : -1;
}

static int bind_mount(const char *source, const char *target,
                      unsigned long remount_flags, bool recursive) {
  unsigned long bind_flags = MS_BIND | (recursive ? MS_REC : 0);
  if (mount(source, target, NULL, bind_flags, NULL) != 0) {
    guard_log("bind mount failed: %s -> %s: %s", source, target,
              strerror(errno));
    return -1;
  }
  if (remount_flags != 0) {
    struct guard_mount_attr attr;
    memset(&attr, 0, sizeof(attr));
    if ((remount_flags & MS_RDONLY) != 0)
      attr.attr_set |= GUARD_MOUNT_ATTR_RDONLY;
    if ((remount_flags & MS_NOSUID) != 0)
      attr.attr_set |= GUARD_MOUNT_ATTR_NOSUID;
    if ((remount_flags & MS_NODEV) != 0)
      attr.attr_set |= GUARD_MOUNT_ATTR_NODEV;
    if ((remount_flags & MS_NOEXEC) != 0)
      attr.attr_set |= GUARD_MOUNT_ATTR_NOEXEC;
    /* AT_RECURSIVE is mandatory for directory binds: a top-only
     * mount_setattr leaves writable/executable submounts exposed. There is no
     * equivalent classic-remount fallback (MS_REMOUNT does not recurse), so a
     * failure is fatal rather than a silent weakening. */
    unsigned int setattr_flags = recursive ? GUARD_AT_RECURSIVE : 0;
    if (syscall(SYS_mount_setattr, AT_FDCWD, target, setattr_flags, &attr,
                sizeof(attr)) != 0) {
      guard_log("%s mount attributes failed: %s: %s",
                recursive ? "recursive" : "mount", target, strerror(errno));
      return -1;
    }
  }
  return 0;
}

static int mount_library_tree(const char *root, const char *host_path,
                              const char *relative) {
  struct stat status;
  if (stat(host_path, &status) != 0)
    return 0; /* optional directory is absent on this distribution */
  if (!S_ISDIR(status.st_mode))
    return 0;
  if (make_dir(root, relative, 0755) != 0) {
    guard_log("cannot create %s in the private root: %s", relative,
              strerror(errno));
    return -1;
  }
  char target[PATH_BUFFER];
  int length = snprintf(target, sizeof(target), "%s/%s", root, relative);
  if (length < 0 || (size_t)length >= sizeof(target))
    return -1;
  return bind_mount(host_path, target,
                    MS_RDONLY | MS_NOSUID | MS_NODEV, true);
}

static int mount_optional_tree(const char *root, const char *host_path,
                               const char *relative, unsigned long flags) {
  struct stat status;
  if (stat(host_path, &status) != 0)
    return 0;
  if (make_dir(root, relative, 0755) != 0)
    return -1;
  char target[PATH_BUFFER];
  int length = snprintf(target, sizeof(target), "%s/%s", root, relative);
  if (length < 0 || (size_t)length >= sizeof(target))
    return -1;
  return bind_mount(host_path, target, flags, true);
}

static int bind_device(const char *root, const char *name) {
  char host_path[PATH_BUFFER];
  int host_length = snprintf(host_path, sizeof(host_path), "/dev/%s", name);
  if (host_length < 0 || (size_t)host_length >= sizeof(host_path))
    return -1;
  struct stat status;
  if (stat(host_path, &status) != 0 || !S_ISCHR(status.st_mode)) {
    guard_log("required device is unavailable: %s", host_path);
    return -1;
  }
  char relative[PATH_BUFFER];
  int relative_length = snprintf(relative, sizeof(relative), "dev/%s", name);
  if (relative_length < 0 || (size_t)relative_length >= sizeof(relative))
    return -1;
  if (make_empty_file(root, relative, 0600) != 0) {
    guard_log("cannot create /dev/%s: %s", name, strerror(errno));
    return -1;
  }
  char target[PATH_BUFFER];
  int length = snprintf(target, sizeof(target), "%s/%s", root, relative);
  if (length < 0 || (size_t)length >= sizeof(target))
    return -1;
  return bind_mount(host_path, target, 0, false);
}

/*
 * Build the private root. Runs as PID 1 of the new PID namespace, before the
 * worker is forked, so the worker inherits a fully formed tree.
 *
 * Layout:
 *   /bin/runtime      the one executable (read-only bind of --runtime)
 *   /code             read-only bind of --code-root
 *   /job              the only host-backed writable directory
 *   /job/home         worker HOME
 *   /job/broker.sock  the broker's Unix socket (created by the parent)
 *   /usr/lib, /lib, /lib64, /usr/lib64, /usr/local/lib
 *                     read-only library trees (execution gated by Landlock)
 *   /usr/share/zoneinfo
 *                     read-only timezone data when present
 *   /dev/null, /dev/zero, /dev/random, /dev/urandom
 *   /proc             fresh procfs for only this PID namespace
 *   /tmp              ephemeral tmpfs
 *   /etc              synthetic identity files only; no host /etc
 */
static int setup_private_root(const struct guard_config *config) {
  const char *root = config->stage;

  if (mount(NULL, "/", NULL, MS_REC | MS_PRIVATE, NULL) != 0) {
    guard_log("cannot make the mount namespace private: %s", strerror(errno));
    return -1;
  }

  if (mount("tmpfs", root, "tmpfs", MS_NOSUID | MS_NODEV,
            "mode=0700,size=16m") != 0) {
    guard_log("cannot mount the private root tmpfs: %s", strerror(errno));
    return -1;
  }

  static const char *const directories[] = {
      "bin",  "code", "job",  "job/home", "tmp",    "dev",
      "proc", "etc",  "usr",  "usr/lib",  "usr/lib64", "lib",
      "lib64", "usr/local", "usr/local/lib", "usr/share",
      "usr/share/zoneinfo",
  };
  for (size_t i = 0; i < sizeof(directories) / sizeof(directories[0]); i++) {
    if (make_dir(root, directories[i], 0755) != 0) {
      guard_log("cannot create /%s: %s", directories[i], strerror(errno));
      return -1;
    }
  }
  if (make_dir(root, "job/home", 0700) != 0) {
    guard_log("cannot create /job/home: %s", strerror(errno));
    return -1;
  }
  /* Expose the broker's socket at the fixed guest path without copying it or
   * granting write access to the broker directory. The target is an empty
   * file in the (writable) job directory; the bind is read-only. */
  if (make_empty_file(root, "job/broker.sock", 0600) != 0) {
    guard_log("cannot create /job/broker.sock: %s", strerror(errno));
    return -1;
  }
  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/job/broker.sock", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (bind_mount(config->broker_socket, target,
                   MS_RDONLY | MS_NOSUID | MS_NODEV, false) != 0)
      return -1;
  }

  /* The single fixed executable at a fixed, non-host path. */
  if (make_empty_file(root, "bin/runtime", 0700) != 0) {
    guard_log("cannot create /bin/runtime: %s", strerror(errno));
    return -1;
  }
  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/bin/runtime", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (bind_mount(config->runtime, target, MS_RDONLY | MS_NOSUID, false) != 0)
      return -1;
  }

  /* Pinned code tree: read-only, not executable via Landlock. */
  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/code", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (bind_mount(config->code_root, target,
                   MS_RDONLY | MS_NOSUID | MS_NODEV, true) != 0)
      return -1;
  }

  /* The one writable host-backed directory. */
  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/job", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (bind_mount(config->job_dir, target, MS_NOSUID | MS_NODEV, true) != 0)
      return -1;
  }
  /* HOME must exist in the writable job directory, not on the hidden tmpfs
   * skeleton that the bind mount replaced. */
  if (make_dir(root, "job/home", 0700) != 0) {
    guard_log("cannot create /job/home: %s", strerror(errno));
    return -1;
  }
  /* Expose the broker's socket at the fixed guest path without copying it or
   * granting write access to the broker directory. The target is an empty
   * file in the (writable) job directory; the bind is read-only. */
  if (make_empty_file(root, "job/broker.sock", 0600) != 0) {
    guard_log("cannot create /job/broker.sock: %s", strerror(errno));
    return -1;
  }
  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/job/broker.sock", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (bind_mount(config->broker_socket, target,
                   MS_RDONLY | MS_NOSUID | MS_NODEV, false) != 0)
      return -1;
  }

  /*
   * Library trees are mounted read-only. `noexec` is deliberately not used:
   * the kernel refuses to load a dynamic interpreter from a noexec mount, so
   * the worker's Landlock EXECUTE ruleset (installed before exec) is the
   * execution gate instead. Shared objects map normally.
   */
  static const struct {
    const char *host;
    const char *relative;
  } libraries[] = {
      {"/usr/lib", "usr/lib"},         {"/usr/lib64", "usr/lib64"},
      {"/lib", "lib"},                 {"/lib64", "lib64"},
      {"/usr/local/lib", "usr/local/lib"},
  };
  int library_trees = 0;
  for (size_t i = 0; i < sizeof(libraries) / sizeof(libraries[0]); i++) {
    struct stat status;
    if (stat(libraries[i].host, &status) != 0)
      continue;
    if (mount_library_tree(root, libraries[i].host, libraries[i].relative) != 0)
      return -1;
    library_trees++;
  }
  if (library_trees == 0) {
    guard_log("no library directories found; refusing to start");
    return -1;
  }
  if (mount_optional_tree(root, "/usr/share/zoneinfo", "usr/share/zoneinfo",
                          MS_RDONLY | MS_NOSUID | MS_NODEV | MS_NOEXEC) != 0)
    return -1;

  static const char *const devices[] = {"null", "zero", "random", "urandom"};
  for (size_t i = 0; i < sizeof(devices) / sizeof(devices[0]); i++) {
    if (bind_device(root, devices[i]) != 0)
      return -1;
  }

  /*
   * Synthetic identity files. No host /etc is mounted: the host's passwd,
   * group, hosts, resolver configuration, and credential-adjacent files are
   * structurally absent. DNS is impossible both for the absent resolver
   * configuration and for the empty network namespace.
   */
  static const struct {
    const char *relative;
    const char *text;
  } identity_files[] = {
      {"etc/passwd", "worker:x:0:0:insights worker:/job/home:/sbin/nologin\n"},
      {"etc/group", "worker:x:0:\n"},
      {"etc/nsswitch.conf", "passwd: files\ngroup: files\nhosts: files\n"},
      {"etc/hostname", "insights-worker\n"},
      {"etc/hosts", "127.0.0.1 localhost\n::1 localhost\n"},
  };
  for (size_t i = 0; i < sizeof(identity_files) / sizeof(identity_files[0]);
       i++) {
    char path[PATH_BUFFER];
    int length = snprintf(path, sizeof(path), "%s/%s", root,
                          identity_files[i].relative);
    if (length < 0 || (size_t)length >= sizeof(path))
      return -1;
    if (write_text_file(path, identity_files[i].text, 0444) != 0) {
      guard_log("cannot create /%s: %s", identity_files[i].relative,
                strerror(errno));
      return -1;
    }
  }

  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/proc", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (mount("proc", target, "proc",
              MS_NOSUID | MS_NODEV | MS_NOEXEC, "hidepid=2") != 0) {
      /* `hidepid` is unsupported on some kernels; a plain procfs in this PID
       * namespace still exposes nothing but namespace members. */
      if (errno != EINVAL && errno != EPERM && errno != ENODEV) {
        guard_log("cannot mount /proc: %s", strerror(errno));
        return -1;
      }
      if (mount("proc", target, "proc", MS_NOSUID | MS_NODEV | MS_NOEXEC,
                NULL) != 0) {
        guard_log("cannot mount /proc: %s", strerror(errno));
        return -1;
      }
    }
  }

  {
    char target[PATH_BUFFER];
    int length = snprintf(target, sizeof(target), "%s/tmp", root);
    if (length < 0 || (size_t)length >= sizeof(target))
      return -1;
    if (mount("tmpfs", target, "tmpfs", MS_NOSUID | MS_NODEV,
              "mode=1777,size=256m") != 0) {
      guard_log("cannot mount /tmp: %s", strerror(errno));
      return -1;
    }
  }

  /* With capabilities dropped, a uid-0 worker can create files only where a
   * directory is writable. Only /job (host-backed) and /tmp (ephemeral) may
   * be writable; everything in the skeleton becomes read-only. */
  static const char *const readonly_dirs[] = {
      "", "bin", "dev", "etc", "usr", "usr/local", "usr/share",
  };
  for (size_t i = 0; i < sizeof(readonly_dirs) / sizeof(readonly_dirs[0]); i++) {
    char path[PATH_BUFFER];
    int length = readonly_dirs[i][0] == 0
                     ? snprintf(path, sizeof(path), "%s", root)
                     : snprintf(path, sizeof(path), "%s/%s", root,
                                readonly_dirs[i]);
    if (length < 0 || (size_t)length >= sizeof(path))
      return -1;
    if (chmod(path, 0555) != 0) {
      guard_log("cannot make /%s read-only: %s", readonly_dirs[i],
                strerror(errno));
      return -1;
    }
  }
  {
    char path[PATH_BUFFER];
    snprintf(path, sizeof(path), "%s/etc", root);
    DIR *directory = opendir(path);
    if (directory == NULL)
      return -1;
    struct dirent *entry;
    while ((entry = readdir(directory)) != NULL) {
      if (strcmp(entry->d_name, ".") == 0 || strcmp(entry->d_name, "..") == 0)
        continue;
      char file[PATH_BUFFER];
      int length = snprintf(file, sizeof(file), "%s/%s", path, entry->d_name);
      if (length < 0 || (size_t)length >= sizeof(file)) {
        closedir(directory);
        return -1;
      }
      if (chmod(file, 0444) != 0) {
        closedir(directory);
        return -1;
      }
    }
    closedir(directory);
  }

  return 0;
}

static int install_socket_filter(void);
static int install_exec_landlock(const char *allow_dir);
static int write_all(int fd, const char *text);
static int drop_capabilities(void);

/* Probe mode: exercise the same namespaces, mount operations, and seccomp
 * installation without a runtime or worker. Exits 0 only when every facility
 * the launcher depends on actually works on this host. */
static int setup_probe_root(const struct guard_config *config) {
  const char *root = config->stage;
  if (mount(NULL, "/", NULL, MS_REC | MS_PRIVATE, NULL) != 0) {
    guard_log("cannot make the mount namespace private: %s", strerror(errno));
    return -1;
  }
  if (mount("tmpfs", root, "tmpfs", MS_NOSUID | MS_NODEV,
            "mode=0700,size=16m") != 0) {
    guard_log("cannot mount a probe tmpfs: %s", strerror(errno));
    return -1;
  }
  static const char *const directories[] = {"dev", "proc", "tmp", "usr",
                                            "usr/lib", "lib", "lib64"};
  for (size_t i = 0; i < sizeof(directories) / sizeof(directories[0]); i++) {
    if (make_dir(root, directories[i], 0755) != 0)
      return -1;
  }
  int library_trees = 0;
  static const struct {
    const char *host;
    const char *relative;
  } libraries[] = {
      {"/usr/lib", "usr/lib"}, {"/lib", "lib"}, {"/lib64", "lib64"},
  };
  for (size_t i = 0; i < sizeof(libraries) / sizeof(libraries[0]); i++) {
    struct stat status;
    if (stat(libraries[i].host, &status) != 0 ||
        !S_ISDIR(status.st_mode))
      continue;
    if (mount_library_tree(root, libraries[i].host, libraries[i].relative) != 0)
      return -1;
    library_trees++;
  }
  if (library_trees == 0) {
    guard_log("no library directories found; refusing to claim support");
    return -1;
  }
  static const char *const devices[] = {"null", "zero", "random", "urandom"};
  for (size_t i = 0; i < sizeof(devices) / sizeof(devices[0]); i++) {
    if (bind_device(root, devices[i]) != 0)
      return -1;
  }
  char target[PATH_BUFFER];
  snprintf(target, sizeof(target), "%s/proc", root);
  if (mount("proc", target, "proc", MS_NOSUID | MS_NODEV | MS_NOEXEC,
            NULL) != 0) {
    guard_log("cannot mount probe /proc: %s", strerror(errno));
    return -1;
  }
  snprintf(target, sizeof(target), "%s/tmp", root);
  if (mount("tmpfs", target, "tmpfs", MS_NOSUID | MS_NODEV,
            "mode=1777,size=16m") != 0) {
    guard_log("cannot mount probe /tmp: %s", strerror(errno));
    return -1;
  }
  if (chdir(root) != 0 || chroot(root) != 0 || chdir("/") != 0)
    return -1;
  if (install_socket_filter() != 0) {
    guard_log("cannot install the probe seccomp filter: %s", strerror(errno));
    return -1;
  }
  if (install_exec_landlock(NULL) != 0) {
    guard_log("Landlock execute restriction is unavailable: %s",
              strerror(errno));
    return -1;
  }
  return 0;
}

static int probe_init(const struct guard_config *config, int setup_fd) {
  if (prctl(PR_SET_PDEATHSIG, SIGKILL, 0, 0, 0) != 0)
    child_fail(GUARD_DIE_SETUP, "cannot arm parent-death signal");
  if (setup_probe_root(config) != 0)
    _exit(GUARD_DIE_UNSUPPORTED);
  if (write_all(setup_fd, "S") != 0)
    _exit(GUARD_DIE_SETUP);
  close(setup_fd);
  _exit(0);
}

static int install_socket_filter(void) {
#if defined(__x86_64__)
  /* Verify the native ABI and reject x32 syscalls (x32 reuses the x86-64
   * AUDIT_ARCH but sets bit 30 on every syscall number). */
  struct sock_filter filter[] = {
      /* 0: load architecture */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, arch)),
      /* 1: require AUDIT_ARCH_X86_64, else kill (18) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AUDIT_ARCH_X86_64, 0, 16),
      /* 2: load syscall number */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, nr)),
      /* 3: x32 bit set -> kill (4); clear -> 5 */
      BPF_JUMP(BPF_JMP | BPF_JSET | BPF_K, 0x40000000U, 0, 1),
      /* 4: KILL */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_KILL_PROCESS),
      /* 5: io_uring_setup -> EPERM (6) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_setup, 0, 1),
      /* 6: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 7: io_uring_enter -> EPERM (8) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_enter, 0, 1),
      /* 8: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 9: io_uring_register -> EPERM (10) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_register, 0, 1),
      /* 10: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 11: not socket -> ALLOW (17) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)GUARD_SYS_socket, 0, 5),
      /* 12: load socket(domain) */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, args[0])),
      /* 13: AF_INET -> 16 */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_INET, 2, 0),
      /* 14: AF_INET6 -> 16 */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_INET6, 1, 0),
      /* 15: AF_PACKET -> 16, else ALLOW (17) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_PACKET, 0, 1),
      /* 16: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 17: ALLOW */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ALLOW),
      /* 18: KILL (arch mismatch) */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_KILL_PROCESS),
  };
#else
  /* aarch64 has a single ABI; still verify the architecture field. */
  struct sock_filter filter[] = {
      /* 0: load architecture */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, arch)),
      /* 1: require AUDIT_ARCH_AARCH64, else kill (16) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AUDIT_ARCH_AARCH64, 0, 14),
      /* 2: load syscall number */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, nr)),
      /* 3: io_uring_setup -> EPERM (4) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_setup, 0, 1),
      /* 4: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 5: io_uring_enter -> EPERM (6) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_enter, 0, 1),
      /* 6: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 7: io_uring_register -> EPERM (8) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_io_uring_register, 0, 1),
      /* 8: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 9: not socket -> ALLOW (15) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)GUARD_SYS_socket, 0, 5),
      /* 10: load socket(domain) */
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, args[0])),
      /* 11: AF_INET -> 14 */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_INET, 2, 0),
      /* 12: AF_INET6 -> 14 */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_INET6, 1, 0),
      /* 13: AF_PACKET -> 14, else ALLOW (15) */
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)AF_PACKET, 0, 1),
      /* 14: EPERM */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
      /* 15: ALLOW */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ALLOW),
      /* 16: KILL (arch mismatch) */
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_KILL_PROCESS),
  };
#endif
  struct sock_fprog program = {
      .len = (unsigned short)(sizeof(filter) / sizeof(filter[0])),
      .filter = filter,
  };
  if (prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0)
    return -1;
  if (prctl(PR_SET_SECCOMP, SECCOMP_MODE_FILTER, &program) != 0)
    return -1;
  return 0;
}

static int landlock_allow_exec(int ruleset, const char *path) {
  int fd = open(path, O_PATH | O_CLOEXEC);
  if (fd < 0)
    return -1;
  struct guard_landlock_path_beneath_attr path_attr;
  memset(&path_attr, 0, sizeof(path_attr));
  path_attr.allowed_access = LANDLOCK_ACCESS_FS_EXECUTE;
  path_attr.parent_fd = fd;
  long added = syscall(SYS_landlock_add_rule, ruleset,
                       GUARD_LANDLOCK_RULE_PATH_BENEATH, &path_attr, 0);
  int saved = errno;
  close(fd);
  errno = saved;
  return added == 0 ? 0 : -1;
}

/*
 * Restrict execve() to the one runtime and the dynamic loader the kernel
 * needs for it. Landlock EXECUTE is evaluated per execve target; the loader is
 * loaded by the kernel for the runtime's PT_INTERP, so it needs its own file
 * rule. Mapped shared libraries do not need an execute rule (mmap is not
 * execve), so the library trees stay non-executable from the worker's view.
 *
 * `allow_dir` is the directory containing the runtime (`/bin` in production).
 * Probe mode passes NULL and installs an empty EXECUTE ruleset to validate the
 * ABI without a runtime.
 */
static int install_exec_landlock(const char *allow_dir) {
  long abi = syscall(SYS_landlock_create_ruleset, NULL, 0,
                     GUARD_LANDLOCK_CREATE_RULESET_VERSION);
  if (abi < 1)
    return -1;
  struct guard_landlock_ruleset_attr ruleset_attr;
  memset(&ruleset_attr, 0, sizeof(ruleset_attr));
  ruleset_attr.handled_access_fs = LANDLOCK_ACCESS_FS_EXECUTE;
  int ruleset = (int)syscall(SYS_landlock_create_ruleset, &ruleset_attr,
                             sizeof(ruleset_attr), 0);
  if (ruleset < 0)
    return -1;

  if (allow_dir != NULL) {
    char runtime_path[PATH_BUFFER];
    snprintf(runtime_path, sizeof(runtime_path), "%s/runtime", allow_dir);
    if (landlock_allow_exec(ruleset, runtime_path) != 0) {
      close(ruleset);
      return -1;
    }
    static const char *const interpreters[] = {
        "/lib64/ld-linux-x86-64.so.2", "/lib/ld-linux-x86-64.so.2",
        "/lib64/ld-linux-aarch64.so.1", "/lib/ld-linux-aarch64.so.1",
        "/lib/ld-musl-x86_64.so.1", "/lib/ld-musl-aarch64.so.1",
    };
    for (size_t i = 0; i < sizeof(interpreters) / sizeof(interpreters[0]);
         i++) {
      (void)landlock_allow_exec(ruleset, interpreters[i]);
    }
  }

  if (prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0) {
    close(ruleset);
    return -1;
  }
  long restricted = syscall(SYS_landlock_restrict_self, ruleset, 0);
  close(ruleset);
  return restricted == 0 ? 0 : -1;
}

/* Return 1 when /proc/self/fd was enumerated and every close succeeded
 * (EBADF is the benign readdir/close race), 0 when /proc is unavailable, and
 * -1 when a close failed or enumeration was incomplete. */
static int close_fds_via_proc(void) {
  DIR *directory = opendir("/proc/self/fd");
  if (directory == NULL)
    return 0;
  int directory_fd = dirfd(directory);
  int result = 1;
  for (;;) {
    errno = 0;
    struct dirent *entry = readdir(directory);
    if (entry == NULL) {
      if (errno != 0)
        result = -1;
      break;
    }
    if (entry->d_name[0] == '.')
      continue;
    char *end = NULL;
    long value = strtol(entry->d_name, &end, 10);
    if (end == entry->d_name || *end != '\0' || value <= 2 ||
        value > INT_MAX)
      continue;
    if ((int)value == directory_fd)
      continue;
    if (close((int)value) != 0 && errno != EBADF) {
      result = -1;
      break;
    }
  }
  if (closedir(directory) != 0 && result == 1)
    result = -1;
  return result;
}

/* Close every descriptor above stdio. close_range is the fast path; the /proc
 * enumeration handles kernels/seccomp policies where close_range is blocked.
 * Every close must succeed (EBADF is the race-safe exception). If enumeration
 * is unavailable or a close is denied, fail closed: a numeric loop cannot
 * cover descriptors above a lowered soft limit. */
static int close_extra_fds(void) {
#ifdef SYS_close_range
  if (syscall(SYS_close_range, 3U, ~0U, 0U) == 0)
    return 0;
#endif
  return close_fds_via_proc() == 1 ? 0 : -1;
}

/* Test-only diagnostics: force the descriptor fallback or its failure path so
 * the fail-closed behavior is exercised deterministically. They only make the
 * guard stricter and cannot grant access. */
static int install_close_test_filter(bool deny_close) {
  struct sock_fprog program;
  if (deny_close) {
    struct sock_filter filter[] = {
        BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
                 (uint32_t)offsetof(struct seccomp_data, nr)),
        BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_close_range, 0, 1),
        BPF_STMT(BPF_RET | BPF_K,
                 SECCOMP_RET_ERRNO | (ENOSYS & SECCOMP_RET_DATA)),
        BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_close, 0, 1),
        BPF_STMT(BPF_RET | BPF_K,
                 SECCOMP_RET_ERRNO | (EPERM & SECCOMP_RET_DATA)),
        BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ALLOW),
    };
    program.len = (unsigned short)(sizeof(filter) / sizeof(filter[0]));
    program.filter = filter;
    if (prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0)
      return -1;
    if (prctl(PR_SET_SECCOMP, SECCOMP_MODE_FILTER, &program) != 0)
      return -1;
    return 0;
  }
  struct sock_filter filter[] = {
      BPF_STMT(BPF_LD | BPF_W | BPF_ABS,
               (uint32_t)offsetof(struct seccomp_data, nr)),
      BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, (uint32_t)SYS_close_range, 0, 1),
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ERRNO | (ENOSYS & SECCOMP_RET_DATA)),
      BPF_STMT(BPF_RET | BPF_K, SECCOMP_RET_ALLOW),
  };
  program.len = (unsigned short)(sizeof(filter) / sizeof(filter[0]));
  program.filter = filter;
  if (prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0)
    return -1;
  if (prctl(PR_SET_SECCOMP, SECCOMP_MODE_FILTER, &program) != 0)
    return -1;
  return 0;
}
static int bounding_set_state(void) {
  /* 1 = empty, 0 = non-empty, -1 = read error. */
  for (int capability = 0; capability <= CAP_LAST_CAP; capability++) {
    int present = prctl(PR_CAPBSET_READ, capability, 0, 0, 0);
    if (present == 1)
      return 0;
    if (present < 0 && errno != EINVAL) {
      guard_log("cannot read bounding capability %d: %s", capability,
                strerror(errno));
      return -1;
    }
  }
  return 1;
}

/* Idempotent: the namespace init drops capabilities before forking the
 * worker, so the worker starts already empty and only re-verifies. A
 * non-empty bounding set without effective CAP_SETPCAP is fatal. */
static int drop_capabilities(void) {
  struct __user_cap_header_struct header = {
      .version = _LINUX_CAPABILITY_VERSION_3,
      .pid = 0,
  };
  struct __user_cap_data_struct current[2] = {{0, 0, 0}, {0, 0, 0}};
  if (syscall(SYS_capget, &header, current) != 0) {
    guard_log("cannot read capabilities: %s", strerror(errno));
    return -1;
  }
  int bounding = bounding_set_state();
  if (bounding < 0)
    return -1;
  if (bounding == 0) {
    if ((current[0].effective & (1U << CAP_SETPCAP)) == 0) {
      guard_log("bounding set is non-empty but CAP_SETPCAP is unavailable");
      return -1;
    }
    for (int capability = 0; capability <= CAP_LAST_CAP; capability++) {
      if (prctl(PR_CAPBSET_DROP, capability, 0, 0, 0) != 0 &&
          errno != EINVAL) {
        guard_log("cannot drop capability %d from the bounding set: %s",
                  capability, strerror(errno));
        return -1;
      }
    }
  }
  if (prctl(PR_CAP_AMBIENT, PR_CAP_AMBIENT_CLEAR_ALL, 0, 0, 0) != 0) {
    guard_log("cannot clear ambient capabilities: %s", strerror(errno));
    return -1;
  }
  struct __user_cap_data_struct empty[2] = {{0, 0, 0}, {0, 0, 0}};
  if (syscall(SYS_capset, &header, empty) != 0) {
    guard_log("cannot clear capabilities: %s", strerror(errno));
    return -1;
  }
  struct __user_cap_data_struct actual[2] = {{0, 0, 0}, {0, 0, 0}};
  if (syscall(SYS_capget, &header, actual) != 0) {
    guard_log("cannot verify capabilities: %s", strerror(errno));
    return -1;
  }
  for (int i = 0; i < 2; i++) {
    if (actual[i].effective != 0 || actual[i].permitted != 0 ||
        actual[i].inheritable != 0) {
      guard_log("capabilities remain after drop");
      return -1;
    }
  }
  return 0;
}

static char *const worker_environment[] = {
    "PATH=/bin",
    "HOME=/job/home",
    "PWD=/job",
    "TMPDIR=/tmp",
    "TMP=/tmp",
    "TZ=UTC",
    "LANG=C",
    "LC_ALL=C",
    "INSIGHTS_JOB_DIR=/job",
    "INSIGHTS_BROKER_SOCKET=/job/broker.sock",
    NULL,
};

static int run_worker(const struct guard_config *config) {
  char runtime_inside[PATH_BUFFER];
  char entry_inside[PATH_BUFFER];
  snprintf(runtime_inside, sizeof(runtime_inside), "/bin/runtime");
  snprintf(entry_inside, sizeof(entry_inside), "/code/%s", config->entry);

  char *const argv[] = {runtime_inside, entry_inside, NULL};

  if (chdir("/job") != 0)
    child_fail(GUARD_DIE_SETUP, "cannot chdir to /job");
  int null_fd = open("/dev/null", O_RDONLY | O_CLOEXEC);
  if (null_fd < 0)
    child_fail(GUARD_DIE_SETUP, "cannot open /dev/null");
  if (dup2(null_fd, STDIN_FILENO) < 0)
    child_fail(GUARD_DIE_SETUP, "cannot redirect stdin");
  if (null_fd != STDIN_FILENO)
    close(null_fd);

  prctl(PR_SET_DUMPABLE, 0, 0, 0, 0);
  struct rlimit core_limit = {0, 0};
  (void)setrlimit(RLIMIT_CORE, &core_limit);

  if (config->test_deny_close_range || config->test_deny_close) {
    if (install_close_test_filter(config->test_deny_close) != 0)
      child_fail(GUARD_DIE_SETUP, "cannot install the close test filter");
  }
  if (close_extra_fds() != 0)
    child_fail(GUARD_DIE_SETUP, "cannot close inherited descriptors");
  if (drop_capabilities() != 0)
    child_fail(GUARD_DIE_SETUP, "cannot drop capabilities");
  if (install_socket_filter() != 0)
    child_fail(GUARD_DIE_SETUP, "cannot install the socket seccomp filter");
  if (install_exec_landlock("/bin") != 0)
    child_fail(GUARD_DIE_UNSUPPORTED,
               "Landlock execute restriction is unavailable");

  execve(runtime_inside, argv, worker_environment);
  {
    char message[256];
    snprintf(message, sizeof(message), "cannot exec the worker runtime: %s",
             strerror(errno));
    child_fail(127, message);
  }
  return 127;
}

/* PID 1 of the worker namespace: mount, fork the worker, reap, then kill the
 * remaining namespace members on worker exit. */
static int namespace_init(const struct guard_config *config, int setup_fd) {
  if (prctl(PR_SET_PDEATHSIG, SIGKILL, 0, 0, 0) != 0)
    child_fail(GUARD_DIE_SETUP, "cannot arm parent-death signal");
  if (prctl(PR_SET_DUMPABLE, 0, 0, 0, 0) != 0)
    child_fail(GUARD_DIE_SETUP, "cannot make the namespace init non-dumpable");
  if (prctl(PR_SET_PTRACER, 0, 0, 0, 0) != 0 && errno != EINVAL)
    child_fail(GUARD_DIE_SETUP, "cannot deny ptrace of the namespace init");
  if (fcntl(3, F_GETFD) != -1)
    close(3);

  if (setup_private_root(config) != 0)
    _exit(GUARD_DIE_SETUP);

  if (chdir(config->stage) != 0 || chroot(config->stage) != 0 ||
      chdir("/") != 0)
    child_fail(GUARD_DIE_SETUP, "cannot enter the private root");

  if (access("/job/broker.sock", W_OK) != 0)
    child_fail(GUARD_DIE_SETUP,
               "broker socket is not writable by the worker identity");
  /* The init needs no capabilities after the root is built: it only forks,
   * reaps, and signals same-UID namespace members. Dropping here also denies
   * a compromised worker any ptrace target with CAP_SYS_ADMIN. */
  if (drop_capabilities() != 0)
    child_fail(GUARD_DIE_SETUP,
               "cannot drop namespace-init capabilities");
  if (write_all(setup_fd, "S") != 0)
    child_fail(GUARD_DIE_SETUP, "cannot signal sandbox readiness");
  close(setup_fd);

  pid_t worker = fork();
  if (worker < 0)
    child_fail(GUARD_DIE_SETUP, "cannot fork the worker");
  if (worker == 0)
    return run_worker(config);

  int worker_status = -1;
  for (;;) {
    int status = 0;
    pid_t reaped = waitpid(-1, &status, 0);
    if (reaped < 0) {
      if (errno == EINTR)
        continue;
      break;
    }
    if (reaped == worker) {
      worker_status = status;
      break;
    }
  }
  /* Kill every remaining member of the namespace; this is safe and cannot
   * signal a process outside it. */
  kill(-1, SIGKILL);
  if (worker_status < 0)
    _exit(GUARD_EXIT_INTERNAL);
  if (WIFEXITED(worker_status))
    _exit(WEXITSTATUS(worker_status));
  if (WIFSIGNALED(worker_status))
    _exit(128 + WTERMSIG(worker_status));
  _exit(GUARD_EXIT_INTERNAL);
}

static int write_all(int fd, const char *text) {
  size_t length = strlen(text);
  size_t written = 0;
  while (written < length) {
    ssize_t n = write(fd, text + written, length - written);
    if (n < 0 && errno == EINTR)
      continue;
    if (n <= 0)
      return -1;
    written += (size_t)n;
  }
  return 0;
}

static int write_proc_file(pid_t pid, const char *name, const char *value) {
  char path[128];
  snprintf(path, sizeof(path), "/proc/%ld/%s", (long)pid, name);
  int fd = open(path, O_WRONLY | O_CLOEXEC);
  if (fd < 0)
    return -1;
  int result = write_all(fd, value);
  if (close(fd) != 0)
    result = -1;
  return result;
}

/* Create the user namespace for `child`, map the invoking uid/gid, and release
 * it to continue. Called by the outside process (which must remain in the
 * parent user namespace). Returns 0 on success. */
static int configure_user_namespace(pid_t child, int sync_fd, int release_fd) {
  char byte = 0;
  if (read(sync_fd, &byte, 1) != 1 || byte != 'R') {
    guard_log("child failed to create the user namespace: %s",
              strerror(errno));
    return -1;
  }

  char map[128];
  snprintf(map, sizeof(map), "0 %ld 1", (long)geteuid());
  if (write_proc_file(child, "setgroups", "deny") != 0) {
    guard_log("cannot deny setgroups in the user namespace: %s",
              strerror(errno));
    return -1;
  }
  if (write_proc_file(child, "uid_map", map) != 0) {
    guard_log("cannot write uid_map: %s", strerror(errno));
    return -1;
  }
  snprintf(map, sizeof(map), "0 %ld 1", (long)getegid());
  if (write_proc_file(child, "gid_map", map) != 0) {
    guard_log("cannot write gid_map: %s", strerror(errno));
    return -1;
  }
  if (write_all(release_fd, "G") != 0) {
    guard_log("cannot release the user namespace child: %s", strerror(errno));
    return -1;
  }
  return 0;
}

static volatile sig_atomic_t guard_stop = 0;
static volatile sig_atomic_t supervisor_pid = 0;

static void on_guard_signal(int signal_number) {
  pid_t target = (pid_t)supervisor_pid;
  if (target > 0)
    kill(target, signal_number);
  else
    guard_stop = 1;
}


static int64_t monotonic_ms(void) {
  struct timespec now;
  if (clock_gettime(CLOCK_MONOTONIC, &now) != 0)
    return 0;
  return (int64_t)now.tv_sec * 1000 + now.tv_nsec / 1000000;
}

/* Wait for the namespace init, enforcing parent-death, stdio-close, signal, and
 * timeout cancellation. */
static int supervise(pid_t init_pid, long timeout_ms, bool watch_stdin,
                     bool *cancelled, bool *timed_out) {
  *cancelled = false;
  *timed_out = false;
  int64_t started = monotonic_ms();
  struct pollfd input = {.fd = STDIN_FILENO, .events = POLLIN};

  for (;;) {
    int status = 0;
    pid_t reaped = waitpid(init_pid, &status, WNOHANG);
    if (reaped == init_pid)
      return status;
    if (reaped < 0 && errno != EINTR)
      return -1;

    int timeout = 100;
    if (timeout_ms > 0) {
      int64_t elapsed = monotonic_ms() - started;
      if (elapsed >= timeout_ms) {
        guard_log("wall-clock timeout reached; killing the worker tree");
        *timed_out = true;
        kill(init_pid, SIGKILL);
        waitpid(init_pid, &status, 0);
        return status;
      }
      int64_t remaining = timeout_ms - elapsed;
      if (remaining < timeout)
        timeout = (int)remaining;
    }

    if (guard_stop) {
      guard_log("terminating signal received; killing the worker tree");
      *cancelled = true;
      kill(init_pid, SIGKILL);
      waitpid(init_pid, &status, 0);
      return status;
    }

    if (!watch_stdin) {
      struct timespec pause = {0, (long)timeout * 1000000L};
      nanosleep(&pause, NULL);
      continue;
    }

    int ready = poll(&input, 1, timeout);
    if (ready > 0 && (input.revents & (POLLIN | POLLHUP | POLLERR))) {
      char buffer[64];
      ssize_t n = read(STDIN_FILENO, buffer, sizeof(buffer));
      if (n == 0) {
        guard_log("launcher stdin closed; killing the worker tree");
        *cancelled = true;
        kill(init_pid, SIGKILL);
        waitpid(init_pid, &status, 0);
        return status;
      }
      if (n < 0 && errno != EINTR && errno != EAGAIN) {
        guard_log("launcher stdin error; killing the worker tree");
        *cancelled = true;
        kill(init_pid, SIGKILL);
        waitpid(init_pid, &status, 0);
        return status;
      }
    }
  }
}

/* Best-effort teardown of host-visible helper files created for the sandbox.
 * Runs in the user-namespace child after the namespace init has exited; its
 * mount namespace still holds the bind mounts. */
static void cleanup_visible_mounts(const struct guard_config *config) {
  char target[PATH_BUFFER];
  int length = snprintf(target, sizeof(target), "%s/job/broker.sock",
                        config->stage);
  if (length > 0 && (size_t)length < sizeof(target)) {
    (void)umount2(target, MNT_DETACH);
    struct stat status;
    if (lstat(target, &status) == 0 && S_ISREG(status.st_mode))
      (void)unlink(target);
  }
  (void)umount2(config->stage, MNT_DETACH);
}

/* Runs in the freshly forked user-namespace child. */
static int namespace_child(const struct guard_config *config, int sync_fd,
                           int release_fd) {
  char byte = 0;
  if (unshare(CLONE_NEWUSER) != 0) {
    child_fail(GUARD_DIE_UNSUPPORTED, "unprivileged user namespaces are unavailable");
  }
  if (write_all(sync_fd, "R") != 0)
    child_fail(GUARD_DIE_INTERNAL, "cannot signal the user namespace");
  ssize_t got = read(release_fd, &byte, 1);
  if (got != 1 || byte != 'G')
    child_fail(GUARD_DIE_SETUP, "user namespace mapping was not configured");

  if (unshare(CLONE_NEWNS | CLONE_NEWNET | CLONE_NEWIPC | CLONE_NEWUTS |
              CLONE_NEWPID) != 0) {
    child_fail(GUARD_DIE_UNSUPPORTED,
               "mount/network/PID namespaces are unavailable");
  }

  int setup_pipe[2];
  if (pipe2(setup_pipe, O_CLOEXEC) != 0)
    child_fail(GUARD_DIE_INTERNAL, "cannot create the setup pipe");

  /* The child forked here becomes PID 1 of the new PID namespace. */
  pid_t init_pid = fork();
  if (init_pid < 0)
    child_fail(GUARD_DIE_INTERNAL, "cannot fork the namespace init");
  if (init_pid == 0) {
    close(setup_pipe[0]);
    if (config->probe)
      return probe_init(config, setup_pipe[1]);
    return namespace_init(config, setup_pipe[1]);
  }
  close(setup_pipe[1]);

  /* Announce only after the private root exists. A setup failure produces EOF
   * on this pipe and no announcement, so the launcher never mistakes a failed
   * sandbox for a running worker. */
  char ready = 0;
  ssize_t ready_bytes;
  do {
    ready_bytes = read(setup_pipe[0], &ready, 1);
  } while (ready_bytes < 0 && errno == EINTR);
  close(setup_pipe[0]);
  if (ready_bytes != 1 || ready != 'S') {
    int failed_status = 0;
    while (waitpid(init_pid, &failed_status, 0) < 0 && errno == EINTR) {
    }
    if (!config->probe)
      cleanup_visible_mounts(config);
    if (config->probe)
      return GUARD_DIE_UNSUPPORTED;
    if (WIFEXITED(failed_status))
      return WEXITSTATUS(failed_status);
    return GUARD_DIE_SETUP;
  }

  char announcement[64];
  int length = snprintf(announcement, sizeof(announcement), "init %ld\n",
                        (long)init_pid);
  if (length < 0)
    length = 0;
  if ((size_t)length >= sizeof(announcement))
    length = 0;
  /* Report the init PID on file descriptor 3 when the launcher supplied it. */
  if (fcntl(3, F_GETFD) != -1) {
    (void)write_all(3, announcement);
    close(3);
  }

  struct stat stdin_status;
  bool stdin_is_pipe = fstat(STDIN_FILENO, &stdin_status) == 0 &&
                       (S_ISFIFO(stdin_status.st_mode) ||
                        S_ISSOCK(stdin_status.st_mode));

  bool cancelled = false;
  bool timed_out = false;
  int status = supervise(init_pid, config->timeout_ms,
                         !config->probe && stdin_is_pipe, &cancelled,
                         &timed_out);
  cleanup_visible_mounts(config);

  if (timed_out)
    return GUARD_EXIT_TIMEOUT;
  if (cancelled)
    return GUARD_EXIT_CANCELLED;
  if (status < 0)
    return GUARD_EXIT_INTERNAL;
  if (WIFEXITED(status))
    return WEXITSTATUS(status);
  if (WIFSIGNALED(status))
    return 128 + WTERMSIG(status);
  return GUARD_EXIT_INTERNAL;
}

static int run_guard(struct guard_config *config) {
  int sync_pipe[2];
  int release_pipe[2];
  if (pipe2(sync_pipe, O_CLOEXEC) != 0 || pipe2(release_pipe, O_CLOEXEC) != 0) {
    guard_log("cannot create synchronisation pipes: %s", strerror(errno));
    return GUARD_EXIT_INTERNAL;
  }

  pid_t child = fork();
  if (child < 0) {
    guard_log("cannot fork: %s", strerror(errno));
    return GUARD_EXIT_INTERNAL;
  }
  if (child == 0) {
    close(sync_pipe[0]);
    close(release_pipe[1]);
    int result = namespace_child(config, sync_pipe[1], release_pipe[0]);
    _exit(result);
  }

  close(sync_pipe[1]);
  close(release_pipe[0]);
  supervisor_pid = (sig_atomic_t)child;

  int result;
  if (configure_user_namespace(child, sync_pipe[0], release_pipe[1]) != 0) {
    kill(child, SIGKILL);
    waitpid(child, NULL, 0);
    result = GUARD_DIE_UNSUPPORTED;
  } else {
    int status = 0;
    pid_t reaped;
    do {
      reaped = waitpid(child, &status, 0);
    } while (reaped < 0 && errno == EINTR);
    if (reaped < 0)
      result = GUARD_EXIT_INTERNAL;
    else if (WIFEXITED(status))
      result = WEXITSTATUS(status);
    else if (WIFSIGNALED(status))
      result = 128 + WTERMSIG(status);
    else
      result = GUARD_EXIT_INTERNAL;
  }

  /* The child's mount namespace is destroyed with it; the host-visible stage
   * directory is empty again. Best-effort removal only. */
  (void)rmdir(config->stage);

  close(sync_pipe[0]);
  close(release_pipe[1]);
  return result;
}

/*
 * Probe mode: perform the same namespace and mount setup (without a worker)
 * and exit 0. Used by the TypeScript layer to distinguish "facilities
 * unavailable" from "guard misconfigured"; it never runs user code.
 */
static int probe_guard(struct guard_config *config) {
  if (require_private_dir(config->stage, "--stage") != 0)
    return GUARD_DIE_USAGE;
  if (require_empty_dir(config->stage, "--stage") != 0)
    return GUARD_DIE_USAGE;

  int result = run_guard(config);
  if (result == 0) {
    if (write_all(STDOUT_FILENO, "probe ok\n") != 0)
      return GUARD_EXIT_INTERNAL;
  }
  return result;
}

/*
 * Sudo may invoke this fixed entry as the worker identity. Establish
 * no_new_privs before executing the handoff supervisor, so neither it nor a
 * subsequently executed guard/runtime can gain privilege from file metadata.
 * This mode is not setuid and does not choose or change identities.
 */
static int handoff_exec(int argc, char **argv) {
  uid_t real_uid, effective_uid, saved_uid;
  gid_t real_gid, effective_gid, saved_gid;
  struct __user_cap_header_struct header = {
      .version = _LINUX_CAPABILITY_VERSION_3, .pid = 0};
  struct __user_cap_data_struct caps[2] = {{0}, {0}};
  if (argc != 4 || argv[2][0] != '/' || argv[3][0] != '/' ||
      getresuid(&real_uid, &effective_uid, &saved_uid) != 0 ||
      getresgid(&real_gid, &effective_gid, &saved_gid) != 0 ||
      real_uid == 0 || real_uid != effective_uid || real_uid != saved_uid ||
      real_gid == 0 || real_gid != effective_gid || real_gid != saved_gid ||
      syscall(SYS_capget, &header, caps) != 0 ||
      caps[0].effective || caps[0].permitted || caps[0].inheritable ||
      caps[1].effective || caps[1].permitted || caps[1].inheritable ||
      prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) != 0) {
    guard_log("cannot establish unprivileged handoff identity");
    return GUARD_DIE_USAGE;
  }
  char *const args[] = {argv[2], argv[3], "--linux-handoff-worker", NULL};
  execv(argv[2], args);
  guard_log("cannot execute handoff supervisor");
  return GUARD_EXIT_INTERNAL;
}

int main(int argc, char **argv) {
  if (argc > 1 && strcmp(argv[1], "--handoff-exec") == 0)
    return handoff_exec(argc, argv);
  struct guard_config config;
  memset(&config, 0, sizeof(config));
  config.probe = false;
  config.timeout_ms = 0;

  for (int index = 1; index < argc; index++) {
    const char *argument = argv[index];
    if (strcmp(argument, "--probe") == 0) {
      config.probe = true;
      continue;
    }
    if (strcmp(argument, "--test-deny-close-range") == 0) {
      config.test_deny_close_range = true;
      continue;
    }
    if (strcmp(argument, "--test-deny-close") == 0) {
      config.test_deny_close = true;
      continue;
    }
    if (strcmp(argument, "--help") == 0) {
      printf("usage: linux-worker-guard --job DIR --broker-socket FILE "
             "--runtime FILE --code-root DIR --entry REL --stage DIR "
             "[--timeout-ms MS] [--probe]\n");
      return 0;
    }
    if (index + 1 >= argc) {
      guard_log("missing value for %s", argument);
      return GUARD_DIE_USAGE;
    }
    const char *value = argv[++index];
    if (strcmp(argument, "--job") == 0) {
      snprintf(config.job_dir, sizeof(config.job_dir), "%s", value);
    } else if (strcmp(argument, "--broker-socket") == 0) {
      snprintf(config.broker_socket, sizeof(config.broker_socket), "%s", value);
    } else if (strcmp(argument, "--runtime") == 0) {
      snprintf(config.runtime, sizeof(config.runtime), "%s", value);
    } else if (strcmp(argument, "--code-root") == 0) {
      snprintf(config.code_root, sizeof(config.code_root), "%s", value);
    } else if (strcmp(argument, "--entry") == 0) {
      snprintf(config.entry, sizeof(config.entry), "%s", value);
    } else if (strcmp(argument, "--stage") == 0) {
      snprintf(config.stage, sizeof(config.stage), "%s", value);
    } else if (strcmp(argument, "--timeout-ms") == 0) {
      char *end = NULL;
      long parsed = strtol(value, &end, 10);
      if (end == value || *end != '\0' || parsed <= 0 || parsed > 86400000L) {
        guard_log("--timeout-ms must be a positive integer up to 86400000");
        return GUARD_DIE_USAGE;
      }
      config.timeout_ms = parsed;
    } else {
      guard_log("unknown argument: %s", argument);
      return GUARD_DIE_USAGE;
    }
  }

  if (config.stage[0] == '\0') {
    guard_log("--stage is required");
    return GUARD_DIE_USAGE;
  }
  char stage[PATH_BUFFER];
  if (canonical_path(config.stage, "--stage", stage) != 0)
    return GUARD_DIE_USAGE;
  if (require_private_dir(stage, "--stage") != 0)
    return GUARD_DIE_USAGE;
  memcpy(config.stage, stage, strlen(stage) + 1);

  if (config.probe)
    return probe_guard(&config);

  if (config.job_dir[0] == '\0' || config.broker_socket[0] == '\0' ||
      config.runtime[0] == '\0' || config.code_root[0] == '\0' ||
      config.entry[0] == '\0') {
    guard_log("--job, --broker-socket, --runtime, --code-root, and --entry are required");
    return GUARD_DIE_USAGE;
  }
  if (validate_config(&config) != 0)
    return GUARD_DIE_USAGE;

  struct sigaction action;
  memset(&action, 0, sizeof(action));
  action.sa_handler = on_guard_signal;
  sigemptyset(&action.sa_mask);
  sigaction(SIGTERM, &action, NULL);
  sigaction(SIGINT, &action, NULL);
  sigaction(SIGHUP, &action, NULL);

  return run_guard(&config);
}
