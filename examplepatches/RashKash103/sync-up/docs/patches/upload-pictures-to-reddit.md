---
patch: Upload pictures to Reddit
---

Uploads a picture you attach to Reddit itself, with the account you are signed in with. Sync
uploaded to Imgur with a key shared by every copy of the app, which has long been used up, so
attaching a picture failed.

## What it changes

- **A picture post is posted as a picture.** It is sent so that Reddit publishes the picture
  under the post, as Reddit's own app does. Sync waits up to thirty seconds while Reddit
  processes it, then opens the post.
- **A picture in a comment or a post's text works too.** It is sent as rich text, the only form
  Reddit takes one in, and Reddit's answer is put back into the shape Sync reads. The picture
  is given a line of its own, since Reddit drops words written on the same line as one.
- **Failures are said plainly.** Where processing fails or takes too long, Sync is told the post
  did not happen rather than handed one that is not there. Where a subreddit has turned off
  media in comments, Sync says so in those words.
- **Imgur is still the fallback.** Where Reddit cannot be reached, the app tries Imgur as before,
  so a key of your own set in [Spoof client](#spoof-client) still counts.

## Limits

- **Reddit shows *Processing img* in the comment** until the picture is ready. That is Reddit's
  own placeholder and goes away by itself.
