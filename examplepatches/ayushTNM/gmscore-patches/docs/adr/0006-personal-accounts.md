# Keep personal accounts in Android AccountManager

Phase 2 keeps microG's account store and personal sign-in from the companion's own Settings rather than introducing a private account store or a separate signing key. This preserves the upstream account model without treating sign-in as permission to share accounts with clients.

## Consequences

The companion limits its own disclosures, but Android defaults and signer relationships prevent a guarantee of package-exclusive visibility. A locally listed account does not establish YouTube or Music access. [Design](../design.md#accounts) has the current rules.
