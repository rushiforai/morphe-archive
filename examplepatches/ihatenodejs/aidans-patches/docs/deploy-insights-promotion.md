# Deploying the insights promotion service

Status: **observe-only deployment**. An `insights-promotion` service is running
on `ovh` behind the reverse proxy at `https://gate.patch.p0ntus.com`, the GitHub
App webhook is connected, and a signed synthetic push was accepted and
reconciled to `REPORT_MISSING`. No production report exists, the gate is not
enforcing, and this document still does not authorize a provider call,
unattended activation, repository protection change, merge, approval, release,
publication, or deploy.

The GitHub App is installed for the single repository with its expected
permissions. The service performs no inference. Production OMP execution
remains `OMP_EXECUTION_BLOCKED`.

Canonical behavior and configuration are in
[`insights-promotion.md`](insights-promotion.md). Proposed repository
protections are in [`insights-ci-governance.md`](insights-ci-governance.md).

## Deployment files

The repository contains reviewed templates; the observed `ovh` deployment uses
the same shape with operator-provisioned paths, secrets and service identities.

| Path                                                                       | Purpose                                                                |
| -------------------------------------------------------------------------- | ---------------------------------------------------------------------- |
| `tools/insights-review/deploy/systemd/insights-promotion.service`          | Hardened long-running webhook and gate service.                        |
| `tools/insights-review/deploy/systemd/insights-promotion-recovery.service` | One no-inference gate revalidation pass for degraded recovery.         |
| `tools/insights-review/deploy/systemd/insights-promotion-recovery.timer`   | Hourly timer for degraded recovery. Disabled by default.               |
| `tools/insights-review/deploy/config/promotion-service.json.example`       | Protected service configuration shape. No secret values.               |
| `tools/insights-review/deploy/config/promotion.env.example`                | systemd `EnvironmentFile` shape for the webhook secret only.           |
| `tools/insights-review/deploy/config/enrollment.json.example`              | Report signer enrollment shape with an untrusted example public key.   |
| `tools/insights-review/deploy/config/build-enrollment.json.example`        | Build authority public-key shape with an untrusted example public key. |
| `tools/insights-review/deploy/reverse-proxy/nginx.conf.example`            | TLS termination and exact-body forwarding to the loopback service.     |

The example public keys are generated placeholders. They confer no authority
and their private halves are not retained. Replace every placeholder before
installing anything.

## Deployment model

- **Host:** Debian 11 or newer with systemd 247 or newer, starting at 2–4 vCPU,
  4–8 GB RAM, and 32 GB storage. Measure before increasing. The T330/Proxmox
  host is suggested, not provisioned.
- **Identity:** a dedicated, unprivileged `insights-promotion` user and group.
  No root service and no login shell.
- **Code:** a read-only release under `/opt/aidans-patches-insights/current`.
  The service never writes the checkout. The release is owned by the service UID
  because Git rejects cross-owned repositories, but every write bit is removed
  and the unit mounts `/opt` read-only.
- **Configuration and keys:** `/etc/insights-promotion` is a root-owned
  directory with group `insights-promotion` and mode `0750`; the service
  traverses it as a group member. Private files inside are service-owned and
  mode `0600`: `promotion-service.json`, `enrollment.json`,
  `build-enrollment.json`, and the App private key. The loader accepts the
  root-owned immediate directory but requires private files to be service-owned
  and owner-only, and it rejects any group- or world-writable directory.
  `promotion.env` stays `root:root` mode `0600` because systemd reads it as
  root.
- **State:** the template makes only `/var/lib/insights-promotion` writable to
  the service. It holds the SQLite ledger, the writer-lock directory with the
  owner-only report socket, an optional group handoff socket, and private
  operational files. To enable the optional group handoff, configure an
  absolute `handoffDirectory` outside the 0700 state directory, add that path to
  `ReadWritePaths`, provision the configured group, and add
  `SupplementaryGroups=<group>` to the unit if it is not the service's primary
  group; do not widen the state directory.
- **Build artifacts:** `/srv/insights-promotion/build-artifacts` is root-owned
  with group `insights-promotion` and mode `0750`, read-only to the service. The
  separate build authority owns each `<revision-sha>` directory and the five
  package files as `root:insights-promotion`; directories use `0750` and files
  `0640`, never group- or world-writable. The loader accepts root-owned build
  directories and files for that separate builder, but still requires exact
  regular-file paths, snapshots the exact bytes, and rejects every symlink.
- **Network:** the service binds only `127.0.0.1:<port>` (the example uses
  `8787`); a local reverse proxy reaches that exact loopback port. If the
  service is containerized, use a private Docker bridge and map the exact port
  only to host `127.0.0.1` (or reach it only from the bridge). Never publish it
  to `0.0.0.0` or a public interface.
- **Health:** `GET /healthz` is HTTP-process liveness only. It returns
  `{"status":"ok"}` when the local listener accepts requests; it does not run
  validation, contact GitHub, prove a report exists, or indicate gate health.
- **Concurrency:** one service instance only. The configuration requires
  `deploymentMode: "single-instance"` and the runtime takes an exclusive local
  SQLite writer lock. There is no cross-host fencing.
- **Inference:** disabled by construction. The service does not invoke a
  provider, and the units carry no provider credentials or model flags.

## Report production host

The promotion service never runs a model. A separate trusted producer host owns
the report signer key and the OMP provider configuration. It runs two commands
in order:

```bash
bun scripts/insights/promotion-build-producer.ts --config <build-config>
bun scripts/insights/promotion-report-producer.ts --config <report-config>
```

The first command signs the already-built candidate and base packages for the
independent builder authority. The second derives every candidate input from
pinned Git revisions, verifies the enrolled build packages, runs the review
engine through the selected provider, and writes one signed envelope. Both
configs and the signer key are owner-only files outside the checkout.

`intendedUse: "real-approval"` requires signed candidate and base packages, an
OMP review provider, a verified OS sandbox boundary (the macOS Seatbelt broker
or the provisioned Linux handoff), finite provider limits, and a non-empty
target set from trusted metadata. `intendedUse:
"controlled-test"` may use the fake provider and Git-only provenance but produces
a non-approvable envelope. The report producer never writes GitHub state,
approves a report, merges, releases or deploys.

Submit the result through the service's private socket, not HTTP:

```bash
bun scripts/insights/promotion-service.ts submit --socket <socket> --report <envelope.json>
```

The service still requires live maintainer approval and its own current-state
revalidation before publishing a success.

## Prerequisites

Complete every item before any start or enable action.

### Public HTTPS endpoint, DNS, and firewall

GitHub must deliver webhook requests to a stable public HTTPS URL, for example:

```text
https://promotion.example.invalid/webhook
```

This is an explicit deployment prerequisite, not an optional convenience:

- A DNS `A` record, and optionally a matching `AAAA` record, must resolve to
  the host or its reverse proxy.
- A publicly trusted TLS certificate must be valid for that hostname. ACME
  HTTP-01 requires inbound port 80 during issuance; DNS-01 does not. If using
  HTTP-01, allow TCP 80 only for issuance and close it afterward.
- The reverse proxy must forward only `POST /webhook` to
  `http://127.0.0.1:8787`, preserve the exact raw request body, and preserve
  `X-Hub-Signature-256`, `X-GitHub-Delivery`, and `X-GitHub-Event`.
- The proxy must not decompress, rewrite, re-encode, or buffer-transform the
  request body. The HMAC is verified over the exact bytes.
- Bound the body at 1 MiB. The service also enforces its own maximum.
- Do not publish `/healthz`; it is a local liveness check, not a gate-health
  signal.
- Inbound policy: deny by default, allow public TCP 443 to the proxy, allow
  administration over SSH from the operator network, and deny the service port
  from every external interface. If applying an allowlist, restrict 443 to the
  current `hooks` ranges from `https://api.github.com/meta` as defense in depth;
  those ranges change, and HMAC verification remains mandatory.
- Outbound policy: allow DNS, NTP, and TCP 443 to `api.github.com` for the
  GitHub App API. Do not allow provider endpoints from these units. If a
  default-deny egress policy is used, verify it before starting.
- Apply firewall rules at both the Proxmox host and the guest where applicable.

Example host firewall commands, **not applied by this repository**:

```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp
sudo ufw allow 443/tcp
sudo ufw deny 8787/tcp
sudo ufw enable
```

The observed endpoint is `https://gate.patch.p0ntus.com` with a connected App
webhook. DNS, certificate, proxy and firewall state are operator-managed and
not verified by this repository; re-verify them before any enforcement change.
Any new endpoint or webhook connection requires separate human approval.

### GitHub and signing material

- The App is installed for the one repository with the expected permissions:
  `checks: write`, `contents: read`, `issues: write`, `metadata: read`, and
  `pull_requests: write`. The installation token is scoped to that repository.
- The App private key is provisioned outside Git, owned by the service identity,
  mode `0600`. The `github-app-setup.ts` flow writes it under
  `~/.config/insights-promotion/` before deployment.
- The webhook secret is provisioned in the systemd environment file and matches
  the App webhook configuration exactly.
- A dedicated Ed25519 producer public key is enrolled in `enrollment.json`.
  The private key is not on this host, not in Git, and not in the service
  configuration.
- A different Ed25519 build-authority public key is enrolled in
  `build-enrollment.json`. It must differ from every report signer key.
- Candidate and base build packages exist under
  `/srv/insights-promotion/build-artifacts/<revision-sha>/` with
  `statement.json`, `signature.txt`, `bundle.mpp`, `metadata.json`, and
  `binding.json`. The builder and signing authority are provisioned separately.
  The `<revision-sha>` directory and files are `root:insights-promotion`
  (directories `0750`, files `0640`), contain no group/world write, and are
  never symlinks. The loader accepts that root ownership but requires the exact
  file names and snapshots the exact bytes. A builder that runs as the service
  UID may instead leave packages service-owned at `0700`/`0600`.
- `derivation.targetBindingPath` refers to a build-package value, and
  `derivation.modelConfigPath` tracks
  `tools/insights-review/config/model.json`. `derivation.bundleVersion` must be
  set to the compiled bundle version for the candidate. Provision the target
  binding and signed build packages through the reviewed build/report path
  before expecting revalidation to succeed.
- `reviewProviderIdentityDigest` is the lowercase SHA-256 of the exact trusted
  production OMP provider identity bytes. The zero digest in the example is a
  placeholder and must not be treated as authorization.

### Host prerequisites

- Bun `1.4.5` or the version pinned by the release, installed root-owned and
  executable by the service. The templates use `/usr/local/bin/bun`; adjust
  every `ExecStart` if the binary lives elsewhere.
- Git, SQLite, and a reverse proxy (`nginx` in the example) are installed by the
  operator. The service reads Git objects; it does not fetch.
- A reviewed clone with full history and local `dev` and `main` branches is
  available for the release. A shallow clone is rejected during ancestry
  verification.
- The release checkout contains `node_modules` installed from the frozen
  lockfile. Do not install dependencies as the service identity.

## Install templates without activating

The commands below are examples for a reviewed release. Replace `<RELEASE>`
with an immutable release identifier. Do not run them until the operator
approves host provisioning and secret placement.

### 1. Create the service identity and directories

```bash
getent group insights-promotion >/dev/null || sudo groupadd --system insights-promotion
id -u insights-promotion >/dev/null 2>&1 || sudo useradd --system \
  --gid insights-promotion \
  --home-dir /var/lib/insights-promotion \
  --shell /usr/sbin/nologin \
  --no-create-home \
  insights-promotion

sudo install -d -o root -g root -m 0755 /opt/aidans-patches-insights
sudo install -d -o root -g root -m 0755 /opt/aidans-patches-insights/releases
sudo install -d -o insights-promotion -g insights-promotion -m 0700 /var/lib/insights-promotion
sudo install -d -o root -g insights-promotion -m 0750 /etc/insights-promotion
sudo install -d -o root -g insights-promotion -m 0750 /srv/insights-promotion
sudo install -d -o root -g insights-promotion -m 0750 /srv/insights-promotion/build-artifacts
```

### 2. Install the read-only release and its Git objects

The service derives the candidate and base from local Git, so the release must
contain a full, non-shallow repository with local `refs/heads/dev` and
`refs/heads/main`. The service never fetches; update those refs only through a
reviewed release process.

```bash
# Clone the committed, reviewed branch; uncommitted work is not included.
git clone --no-hardlinks --branch dev \
  <reviewed-checkout> /var/tmp/insights-release-<RELEASE>
git -C /var/tmp/insights-release-<RELEASE> branch --track main origin/main

sudo mv /var/tmp/insights-release-<RELEASE> \
  /opt/aidans-patches-insights/releases/<RELEASE>
sudo /usr/local/bin/bun install --frozen-lockfile \
  --cwd /opt/aidans-patches-insights/releases/<RELEASE>
sudo chown -R insights-promotion:insights-promotion \
  /opt/aidans-patches-insights/releases/<RELEASE>
sudo chmod -R a-w /opt/aidans-patches-insights/releases/<RELEASE>
sudo ln -sfn /opt/aidans-patches-insights/releases/<RELEASE> \
  /opt/aidans-patches-insights/current

# Confirm the refs and history the service will use.
sudo git -C /opt/aidans-patches-insights/current rev-parse --verify refs/heads/dev
sudo git -C /opt/aidans-patches-insights/current rev-parse --verify refs/heads/main
sudo git -C /opt/aidans-patches-insights/current rev-parse --is-shallow-repository
```

The last command must print `false`. If the source clone is shallow, re-clone
with full history before installing; the service refuses to verify ancestry in
a shallow repository. If the host cannot reach every package source, prepare
`node_modules` in the trusted release build and transfer it with the release.
Do not provision registry or Git credentials for the service identity.

The service user must be able to read and traverse the release. Do not make the
release, its `.git`, its `node_modules`, or the checkout writable by the
service.

### 3. Install protected configuration and secrets

The loader reads `promotion-service.json`, `enrollment.json`, the build
enrollment, and the App private key as the service identity.
`/etc/insights-promotion` is `root:insights-promotion` mode `0750`; the
immediate directory may be root-owned because the loader accepts root or the
service for directories.
Private files must be owned by the service UID and mode `0600`; a root-owned
private file is rejected. Parent directories must be root- or service-owned and
must not be group- or world-writable.

```bash
sudo install -o insights-promotion -g insights-promotion -m 0600 \
  tools/insights-review/deploy/config/promotion-service.json.example \
  /etc/insights-promotion/promotion-service.json
sudo install -o insights-promotion -g insights-promotion -m 0600 \
  tools/insights-review/deploy/config/enrollment.json.example \
  /etc/insights-promotion/enrollment.json
sudo install -o insights-promotion -g insights-promotion -m 0600 \
  tools/insights-review/deploy/config/build-enrollment.json.example \
  /etc/insights-promotion/build-enrollment.json
sudo install -o insights-promotion -g insights-promotion -m 0600 \
  <app-private-key.pem> \
  /etc/insights-promotion/github-app-private-key.pem

sudo install -o root -g root -m 0600 \
  tools/insights-review/deploy/config/promotion.env.example \
  /etc/insights-promotion/promotion.env
```

Edit the protected files as root, then restore the service UID and mode. For
example:

```bash
sudo vi /etc/insights-promotion/promotion-service.json
sudo vi /etc/insights-promotion/enrollment.json
sudo vi /etc/insights-promotion/build-enrollment.json
sudo chown insights-promotion:insights-promotion \
  /etc/insights-promotion/promotion-service.json \
  /etc/insights-promotion/enrollment.json \
  /etc/insights-promotion/build-enrollment.json
sudo chmod 0600 /etc/insights-promotion/promotion-service.json \
  /etc/insights-promotion/enrollment.json \
  /etc/insights-promotion/build-enrollment.json
```

Replace every placeholder, including the repository, App and installation IDs,
bot and check App IDs, bundle version, provider identity digest, and the
candidate-tracked derivation paths. `derivation.bundlePath` must name the
compiled dataset `.mpp` (for example `patches-bundle.mpp`), not the
`patches-bundle.json` release descriptor; the loader rejects any other suffix.
Replace the example enrollment public keys with the separately provisioned
producer and build keys. Never put a private key in an enrollment file.

Then edit `/etc/insights-promotion/promotion.env` as root and replace the
webhook-secret placeholder. Keep it `root:root` mode `0600`. The App private key
is loaded from `privateKeyPath`; do not add provider keys or model flags to this
file.

### 4. Install the units

```bash
sudo install -o root -g root -m 0644 \
  tools/insights-review/deploy/systemd/insights-promotion.service \
  tools/insights-review/deploy/systemd/insights-promotion-recovery.service \
  tools/insights-review/deploy/systemd/insights-promotion-recovery.timer \
  /etc/systemd/system/
sudo systemctl daemon-reload
```

On a new host, do **not** run `systemctl start`, `systemctl enable`, or connect
the webhook until explicit approval. The observed `ovh` deployment is already
running with the webhook connected in observe-only mode; keep the recovery
timer disabled while the service runs.

## Check the installation

Run these checks on the Linux host before activation. They do not contact
GitHub, start the service, or enable a timer.

```bash
# Unit syntax and dependency verification.
sudo systemd-analyze verify \
  /etc/systemd/system/insights-promotion.service \
  /etc/systemd/system/insights-promotion-recovery.service \
  /etc/systemd/system/insights-promotion-recovery.timer

# Inspect the merged unit and its hardening.
systemctl cat insights-promotion.service
systemctl cat insights-promotion-recovery.service
systemctl cat insights-promotion-recovery.timer
systemd-analyze security insights-promotion.service

# Configuration files are valid JSON.
jq empty /etc/insights-promotion/promotion-service.json
jq empty /etc/insights-promotion/enrollment.json
jq empty /etc/insights-promotion/build-enrollment.json

# The service identity can read configuration. The private files are
# owner-writable 0600, so the unit mounts /etc read-only at runtime; the
# directory itself is root:insights-promotion 0750.
sudo -u insights-promotion test -r /etc/insights-promotion/promotion-service.json
sudo -u insights-promotion test -r /etc/insights-promotion/github-app-private-key.pem
sudo -u insights-promotion test -r /etc/insights-promotion/enrollment.json
sudo -u insights-promotion test -r /etc/insights-promotion/build-enrollment.json
sudo -u insights-promotion test ! -w /opt/aidans-patches-insights/current
sudo -u insights-promotion test -r \
  /opt/aidans-patches-insights/current/node_modules/ajv/package.json
stat -c '%U:%G %a' /etc/insights-promotion \
  /etc/insights-promotion/promotion-service.json

# State is writable; the running unit mounts code, config, and build artifacts
# read-only.
sudo -u insights-promotion test -w /var/lib/insights-promotion
sudo -u insights-promotion test ! -w /srv/insights-promotion/build-artifacts
namei -l /etc/insights-promotion/promotion-service.json
namei -l /var/lib/insights-promotion

# The service identity, not root, can resolve the required Git refs.
sudo -u insights-promotion git -C /opt/aidans-patches-insights/current \
  rev-parse --verify refs/heads/dev
sudo -u insights-promotion git -C /opt/aidans-patches-insights/current \
  rev-parse --verify refs/heads/main
sudo -u insights-promotion git -C /opt/aidans-patches-insights/current \
  rev-parse --is-shallow-repository

# Runtime version and CLI availability.
/usr/local/bin/bun --version
sudo -u insights-promotion /usr/local/bin/bun \
  /opt/aidans-patches-insights/current/scripts/insights/promotion-service.ts --help
```

There is no offline command that validates the full service configuration
without constructing the runtime. Do not use `revalidate` as a preflight check:
it contacts GitHub, can publish the dashboard/check, and takes the SQLite writer
lock. Do not start `serve` merely to test configuration before endpoint and
activation approval.

### What was verified for these templates

The repository templates were checked textually: the JSON examples parse, the
unit files have valid section and directive structure, and no secret values are
present. The configuration example was also loaded by
`loadPromotionServiceConfig` with temporary path substitutions, owner-only file
modes, and the example public keys; that validates field shape, not real
credentials, artifacts, or GitHub access. Focused tests cover root-owned
directory and file acceptance, writable and foreign-owner rejection,
build-package round-trip loading, and the `.mpp` bundle-path requirement.
`systemd-analyze verify`,
`systemd-analyze security`, `shellcheck`, TLS issuance, DNS resolution, firewall
rules, and GitHub webhook delivery were **not** run as part of that check.
`shellcheck` is not applicable because this repository adds no shell scripts.
The observed `ovh` deployment accepted a signed synthetic push and reconciled
to `REPORT_MISSING`; that is not evidence of a production report, gate
enforcement, or provider execution. Treat the commands above as required target
host checks, not as completed evidence.

## Start, pause, resume, and stop

Only after the public endpoint, TLS, secrets, build artifacts, and explicit
activation approval are in place:

```bash
# Start the event-driven webhook and gate service.
sudo systemctl start insights-promotion.service
systemctl status insights-promotion.service

# Follow logs. Do not paste secrets into logs or issues.
journalctl -u insights-promotion.service -f

# Local-only liveness check; never proxy this publicly. `ok` means the HTTP
# process accepts requests, not that the gate is healthy or enforcing.
curl --fail --silent http://127.0.0.1:8787/healthz

# Pause without disabling.
sudo systemctl stop insights-promotion.service

# Resume.
sudo systemctl start insights-promotion.service

# Stop and prevent start at boot.
sudo systemctl disable --now insights-promotion.service

# After fixing a repeated failure, clear the start limit.
sudo systemctl reset-failed insights-promotion.service
```

The unit restarts on failure at most three times in five minutes. A failed
startup or a latest-recovery failure is visible in `systemctl status` and the
journal. Do not loop a broken service manually.

After an unclean stop, the service may leave
`/var/lib/insights-promotion/promotion.sqlite.promotion-writer-lock`. Inspect
its owner, mode, type, and every ancestor before removing anything. Stop and
confirm every writer first. The full socket and lock contract is in
[`insights-promotion.md`](insights-promotion.md).

## Recovery timer

`insights-promotion-recovery.service` runs exactly one
`promotion-service.ts revalidate --config ...` pass. It has no provider
credential and no inference path. The timer runs it hourly with jitter.

While `insights-promotion.service` is running, it already revalidates the gate
on startup and every 60 seconds. The separate recovery unit is the documented
**degraded mode** when event delivery or the webhook service is unavailable.
The service and `revalidate` take the same exclusive SQLite writer lock, so the
recovery unit cannot run concurrently with the service. Enable one mode at a
time:

```bash
# Degraded hourly recovery only, with the webhook service stopped.
sudo systemctl disable --now insights-promotion.service
sudo systemctl enable --now insights-promotion-recovery.timer

systemctl list-timers insights-promotion-recovery.timer
journalctl -u insights-promotion-recovery.service

# Return to event-driven service mode.
sudo systemctl disable --now insights-promotion-recovery.timer
sudo systemctl start insights-promotion.service
```

Do not enable the timer and the service together. This is an unresolved
deployment gap: the current `revalidate` command recomputes and republishes the
gate result for the current candidate/base; it does not invoke the
detection-level hourly `runRecovery` sweep that enqueues missed-commit work. A
dedicated recovery command with independent locking and durable enqueue is
still required before both can run concurrently.

## Public endpoint, reverse proxy, and GitHub webhook

Install the TLS-terminating proxy only after DNS and a certificate exist. The
observe-only `ovh` deployment already uses this shape at
`https://gate.patch.p0ntus.com`. For any new host or reconfiguration, start from
the example configuration in
`tools/insights-review/deploy/reverse-proxy/nginx.conf.example`.

```bash
# After replacing the hostname and certificate paths:
sudo install -o root -g root -m 0644 \
  tools/insights-review/deploy/reverse-proxy/nginx.conf.example \
  /etc/nginx/conf.d/insights-promotion.conf
sudo nginx -t
sudo systemctl reload nginx
```

Obtain the certificate through the operator's approved ACME or certificate
process. Do not publish the service port, the proxy's upstream error pages, or
`/healthz`. Verify from an external network that only the intended hostname and
`POST /webhook` reach the service, and that the body and signature headers are
preserved.

The observed deployment has the GitHub App webhook connected in observe-only
mode. Any new URL, event set, or activation change still requires explicit
human approval:

- Payload URL: `https://gate.patch.p0ntus.com/webhook`
- Content type: `application/json`
- Secret: exactly the value in `/etc/insights-promotion/promotion.env`
- SSL verification: enabled
- Events: `push` only for this service; other events are rejected or ignored
- Active: connected for observe-only detection; the gate is not enforcing

Do not assume a `GITHUB_TOKEN`-created pull request suppresses approval-required
workflow runs. The host cannot satisfy a maintainer approval, merge, publish,
release, or deploy.

## Update and rollback

Keep immutable releases and take a state backup before changing code or schema.

```bash
# Stop the service before backing up or swapping releases.
sudo systemctl stop insights-promotion.service

sudo install -d -o root -g root -m 0700 /var/backups/insights-promotion
sudo sqlite3 /var/lib/insights-promotion/promotion.sqlite \
  ".backup '/var/backups/insights-promotion/promotion-$(date -u +%Y%m%dT%H%M%SZ).sqlite'"

# If sqlite3 is unavailable, stop all writers and copy only the database files,
# never the writer-lock directory:
# sudo cp -a /var/lib/insights-promotion/promotion.sqlite \
#   /var/backups/insights-promotion/
# Repeat for promotion.sqlite-wal and promotion.sqlite-shm if they exist.
```

Install the new release under a new immutable path as in the install steps,
point `current` at it, then `sudo systemctl daemon-reload` and start the service.
Verify the journal, local liveness endpoint, and the next revalidation before
considering the update complete.

Roll back code by repointing `current` to the previous release and starting the
service:

```bash
sudo systemctl stop insights-promotion.service
sudo ln -sfn /opt/aidans-patches-insights/releases/<PREVIOUS-RELEASE> \
  /opt/aidans-patches-insights/current
sudo systemctl daemon-reload
sudo systemctl start insights-promotion.service
```

The store applies versioned SQLite migrations at startup. Rolling back code
against a database migrated by a newer release may be unsupported. Restore a
backup only after confirming every writer is stopped and the operator accepts
the state loss:

```bash
sudo systemctl stop insights-promotion.service
sudo rm -f /var/lib/insights-promotion/promotion.sqlite-wal \
  /var/lib/insights-promotion/promotion.sqlite-shm
sudo install -o insights-promotion -g insights-promotion -m 0600 \
  /var/backups/insights-promotion/<BACKUP>.sqlite \
  /var/lib/insights-promotion/promotion.sqlite
sudo systemctl start insights-promotion.service
```

Do not delete another holder's lock, a handoff directory, or evidence. Preserve
the append-only ledger and private artifacts according to the retention policy.

## Remove the deployment

This is destructive and requires explicit operator approval. Stop and disable
first, then remove units and configuration. Keep the state database and
backups until their retention requirement is satisfied.

```bash
sudo systemctl disable --now insights-promotion.service
sudo systemctl disable --now insights-promotion-recovery.timer
sudo systemctl stop insights-promotion-recovery.service

sudo rm -f /etc/systemd/system/insights-promotion.service \
  /etc/systemd/system/insights-promotion-recovery.service \
  /etc/systemd/system/insights-promotion-recovery.timer
sudo systemctl daemon-reload
sudo systemctl reset-failed
```

Do not remove `/var/lib/insights-promotion` recursively, and do not delete
`insights/` research. Remove secrets, keys, enrollments, the service user, and
the state directory only after backup and a separate approval.

## Security invariants and unresolved blockers

The units enforce:

- dedicated non-root service identity and no login shell;
- read-only code, configuration, keys, enrollment, and build artifacts;
- writable state only under `/var/lib/insights-promotion`;
- `NoNewPrivileges=yes`, an empty capability set, and no ambient capabilities;
- `ProtectSystem=strict`, `ProtectHome=yes`, `PrivateTmp=yes`, and
  `PrivateDevices=yes`;
- an explicit `EnvironmentFile` for the webhook secret, read by systemd as root;
- bounded restart attempts and timeouts;
- no provider credentials, model flags, or inference path.

Unresolved before any enforcement change:

- **Public endpoint and TLS:** the observe-only endpoint exists at
  `https://gate.patch.p0ntus.com` and the GitHub webhook is connected. The
  proxy still returns 404 for `/healthz`, exposes only the intended hostname
  and `POST /webhook`, and preserves the raw body and signature headers; those
  properties remain operator-verified, not repository-verified.
- **Recovery concurrency:** the separate recovery unit uses the same writer lock
  as the service and cannot run concurrently; detection-level hourly recovery
  is not exposed as a CLI command.
- **Configuration artifacts:** `target-binding.json`, `model.json`, production
  build packages, producer/build enrollments, and the trusted provider identity
  digest are not provisioned. Production OMP execution is blocked.
- **GitHub enforcement:** the `Insights Promotion Gate` check is not required,
  no strict up-to-date ruleset or merge-queue rule is applied, and the
  dashboard is a code path only.
- **Authorization:** no provider spending, unattended activation, repository
  protection change, publication, or merge is approved by this document.
  Further deployment or activation changes require separate human approval.

Final activation and any stable publication remain human-approved actions.
Automation may prepare templates, dry-run evidence, and a draft change only.
