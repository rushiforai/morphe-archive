# Full-res avatar viewer & save

**Patch name:** `Full-res avatar viewer & save` · **Default:** `ON` · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Long-press any user's profile avatar in chats, conversation headers, friend lists, or History to preview it in full resolution and save it to `Pictures/Locket`.

## How it works

1. **Passive avatar hook (`AvatarV2InnerCircle`):** Wraps the `profile_picture_url` `FastImage` element in a passive `<View onTouchStart={VolumeKeyModule.addListener.bind(mod, "locket:avatar:" + url)}>` (never claiming the React Native touch responder, so short taps on the top-left Settings avatar button, friend rows, and headers work identically to stock).
2. **Native hold-and-cancel detector + preview modal (`LocketBridgeDispatcher` + `LocketAvatarDialog`):** `MainActivity.dispatchTouchEvent` passively tracks finger lift (`ACTION_UP`), drag (`ACTION_MOVE > 14 dp`), and cancel (`ACTION_CANCEL`), firing `LocketAvatarDialog` only after a clean 520 ms hold. The modal validates the `https://` URL, fetches the full-resolution image off the main thread, displays dimensions & size, and offers one-tap **Save to Gallery** (`MediaStore.Images.Media` → `Pictures/Locket`) and **Copy URL**.
