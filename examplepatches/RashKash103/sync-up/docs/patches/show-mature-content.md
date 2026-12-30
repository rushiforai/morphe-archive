---
patch: Show mature content
settings:
  - key: sync_up_mature_content
    where: Settings > Filters
pictures:
  - {shot: setup-mature.webp, caption: "The Mature content page in Sync's setup"}
---
Turns on NSFW posts for an account in one tap, by making it a private community of its own to
moderate and switching on its mature content setting.

## What it changes

- **Why it's needed.** Reddit hides NSFW posts from apps like Sync unless the account moderates
  a community: an NSFW subreddit comes back holding a single post telling you to use Reddit's
  own app.
- **One tap does both steps.** It makes a private community named after the account, seen only
  by it, and turns its mature content setting on, saying each step as it happens.
- **Refusals said plainly.** A name already taken, too many attempts, or an account too new are
  each explained in words.
- **Offered where it's needed.** Under *Settings > Filters*, in Sync's setup, and on a subreddit
  that comes back hidden, where Reddit's stand-in post is reworded to say what is going on.
- **Nothing done twice.** An account that already moderates something is not given a second
  community, and one that already sees mature content is told there is nothing to do.

<!-- settings -->

## Limits

- **It changes your Reddit account.** The community and the setting are made on Reddit, and stay
  there whichever app you use.
