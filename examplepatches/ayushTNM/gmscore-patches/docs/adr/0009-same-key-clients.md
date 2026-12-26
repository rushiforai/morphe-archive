# Share accounts with same-key YouTube and Music only

Sign-in in Morphe YouTube and Morphe Music needs microG to list accounts and request tokens for them. MicroG-RE does this for any app whose metadata declares an original package and signature. A declaration proves nothing about the caller, so the companion also requires the caller to be signed with the companion's own key, accepts only YouTube and YouTube Music as declared names, and supplies their original certificates itself. The patch opens nothing for other apps, and they get no token identity but their own.

## Considered Options

- Trusting the declaration alone, as MicroG-RE does: rejected, because any installed app can make it.
- Accepting every same-key app: rejected, because Morphe Manager can sign unrelated apps with the same key.

## Consequences

- YouTube, Music and the companion must be patched with the same Manager key. After a key change, sign-in stops until all are signed alike.
- Trust rests on that key: whoever can sign with it can declare YouTube or Music.
- Upstream's own exceptions stay: genuine Google apps with account permission, and apps that the user grants `EXTENDED_ACCESS`.
