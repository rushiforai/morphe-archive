# Release safety plan — not implemented

The current CI is preview-only. The merge-request inspector reports point-in-time identity, not authorization. A real publisher must verify the pipeline and successful prerequisites, the protected main target and intended merge SHA using authenticated GitLab data. The inspector currently recognizes a merge commit or, only when there is no merge commit, a squash commit. Non-squash fast-forward merges need a separately verified strategy before they can be supported. A dev-branch inspection normally reports no eligible merge; it is not a test of a real merged request.

## Concurrency and every-merge requirement

- Put all release writes and verification in a single GitLab resource group. GitLab's default process mode is unordered; set and verify an appropriate ordering if releases must be handled in pipeline order. A resource group serializes jobs, not external users/API calls, and does not by itself guarantee every merge is published.
- Define and test how queued merge pipelines are handled when main advances: simply rejecting a stale main prevents incorrect writes, but fails the requirement to release every merge. Do not enable publication until a durable ordered queue or an explicit merge gate ensures each eligible merge is processed exactly once in order.
- Check remote branch and tag identity at each transition and use conditional updates or safe Git ref semantics; don't blindly force push or rely on a preflight GET as a lock. A package existence check followed by upload is not atomic.

## Recovery

- Preserve the exact prepared source commit, bundle, hash and progress outside disposable workspaces for the full recovery period; short-lived CI artifacts alone are not enough. Never rebuild to resume an interrupted release.
- After any uncertain response, inspect remote package bytes, tag target, release and metadata. Resume only when all existing state exactly matches the preserved candidate. Conflicts or unknown results stop for manual investigation. Retries are not rollbacks.
- Update Morphe metadata only after the package, tag and release are verified. Prevent rollback and never overwrite existing release assets blindly. Protect previous 0.1.0 and 0.1.1 releases.
- Test cancellation and failure at each boundary, main movement, duplicate jobs, server-side success with lost response, token permissions, artifact expiry, and a newer merge arriving during release. Establish a documented recovery path before enabling writes.

References: https://docs.gitlab.com/ci/resource_groups/ and https://docs.gitlab.com/ci/jobs/ci_job_token/.
