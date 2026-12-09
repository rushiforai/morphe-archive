# Nity Mods feature map

This is a practical feature catalog for the supplied Belanje 5.7.0 (151) APK. It is not a promise that every candidate can be implemented safely or kept compatible with later versions. Only the **included** features below are in this beta.

## Included in 0.2.0 beta

| Area | Included behavior |
| --- | --- |
| More | NITY MODS section before the Everyday section |
| Saved DuitNow QR | Upload, preview, change, remove and reuse one local bank/e-wallet QR image |
| Payment reminders | QR row and attachment switch inside the existing composer; no additional sharing dialog |
| Reminder defaults | Show/hide QR controls; remember whether to attach the saved QR |
| Bill splits | Inline shortcut to the QR manager; show/hide setting; original WhatsApp share handler preserved |
| Local premium flags | Separate Morphe selections for Personal, Business, and local plan caps; reversible in-app after selection |
| About | Patch version, compatibility and testing status |
| Persistence | QR in private no-backup app storage; settings in local app preferences |

The premium option does not create a subscription, change receipts, grant server permissions, or increase backend quotas. Purchase actions and expiry information are preserved; the effective local plan reflects the selected overrides. Server-enforced features may still reject requests.

## Additional features that can be investigated

| Area | Candidates | Main dependency |
| --- | --- | --- |
| QR storage | Multiple saved QR profiles; bank/e-wallet labels; default QR by receiving account; rename/reorder profiles | Local storage and UI work |
| QR validation | Detect whether an imported image contains a QR; show decoded recipient information where available | QR decoder and supported DuitNow payload formats |
| QR sharing | Payment card containing QR, amount and reference; optional QR on bill-split sharing | New sharing/layout work and recipient-app testing |
| QR amounts | Amount-specific QR | Must validate the actual bank-issued payload; not all static QRs support this |
| Reminder text | Saved templates; more tones; preferred language; signature; due-date formatting; reference text | Local message generation |
| Reminder layout | Compact/detailed summary; show/hide note; preview before sharing; per-reminder QR override | Existing composer UI |
| Private balance links | Default on/off; explain expiry; show/hide link in message | UI defaults are local; expiry and access are server controlled |
| Bill splits | Alternate share formats; participant ordering; rounding controls; per-person item breakdown; hide own items in shared text | Local calculations and layout; must preserve stored balances |
| Bill splits UI | Compact cards; expanded-item defaults; larger participant totals; clearer paid/unpaid labels | UI work |
| More/navigation | Reorder shortcuts; hide unused shortcuts; favorites; preferred start tab; compact menu | Local UI/settings |
| Appearance | Font scaling controls; card density; reduced animations; custom accent; improved dark mode | Theme and accessibility work |
| Privacy | Mask amounts; hide account labels in screenshots; omit personal details from share output; clear temporary attachments | Local display/share behavior |
| Transactions | Saved filters; quick category actions; alternate sorting; duplicate warnings; custom entry shortcuts | Local logic and data-shape checks |
| Categories/templates | Favorite categories; template ordering; extra template fields | Local UI; stored data changes need migration testing |
| Budgets/reports | Alternate summary cards; chart presentation; date presets; CSV formatting | Local reports and export code |
| Backups/exports | Manual JSON/CSV export; export previews; selected-account export; local backup reminders | Local file access; cloud sync remains server dependent |
| Notifications | Presentation; reminder text; notification shortcuts; quiet-hour preferences | Android permissions and scheduling behavior |
| Search | Search presets; extra local filters; recent searches | Available local records; remote results require server support |
| Diagnostics | Show patch version; explain unsupported APK; check saved QR state; export non-sensitive patch diagnostics | Local tooling |
| Per-feature mods | Enable/disable individual modifications; reset mod settings without removing app data | Additional patch settings |

## Existing premium-related areas found in this APK

These labels appear in the app's own plan comparison. Enabling a local flag is not proof of usable backend access.

| Area | Local changes that can be reviewed | Possible server dependency |
| --- | --- | --- |
| Accounts & wallets | Local gate and displayed limits | Record creation limits |
| Savings goals | Local gate and displayed limits | Record creation limits |
| Loans & bills | Local gate and displayed limits | Record creation limits |
| Subscriptions | Local gate and displayed limits | Record creation limits |
| Smart automation | UI gates and local rules | Monthly usage, remote processing |
| Receipt OCR & scans | UI access and presentation | OCR service and scan quota |
| Bank statement import | UI access and import display | Parser service and monthly quota |
| Invoices & quotations | UI access and export styling | Creation limits, remote records |
| Money/tax tools and PDF export | Client tool gates and local presentation | Some calculations/exports may use remote services |

Cloud credits, paid AI/OCR capacity, workspace ownership, other users' records, and verified subscription status cannot be granted by this client patch. No server or purchase data is modified.

## Testing limits

The beta passes source-level UI behavior tests, independent Hermes parsing/branch checks, native compilation and Morphe patch application. There is no connected Android device and the supplied base APK lacks required splits. Actual layout, gallery round-trip, accessibility, dark mode and sharing still need device testing.
