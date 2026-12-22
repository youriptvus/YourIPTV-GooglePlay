# YourIPTV 1.1.4 / code57 validation

This candidate keeps the existing application identity and Play delivery policy. The customer APK is developed and built independently. Neither source changes nor local verification establish remote publication or Google approval.

## Changes

- Full-screen Live TV Right recalls the previous distinct live channel across application restarts and intervening movies, episodes or catch-up. Duplicate preview/full-screen callbacks do not replace that history. Fresh catalog, source and parental checks still apply.
- Returning to Live TV remembers its category, selected channel row and separately playing preview. Category/channel reordering is resolved by identity. An explicit guide request or changed playlist takes priority; missing, hidden or locked content is not automatically replayed.
- App-visible wording uses U.S. English. XMLTV protocol tags retain their required spelling.
- About offers optional YourIPTV Support installation and opening instructions. Installation, Android permissions, screen sharing and remote control require the user's own actions. Play delivery retains no APK self-updater or package-install permission.

## Recorded checks

Completed full suites are preserved rather than repeated. The latest navigation change is checked separately; these results must not be described as a new complete suite on the final source revision.

| Check | Result |
| --- | --- |
| Initial Play release unit suite | 557 tests in72 classes; no failures, errors or skipped tests |
| Initial customer release unit suite | 587 tests in74 classes; no failures, errors or skipped tests |
| Initial release lint | No errors;303 Play and316 customer warnings |
| New Live TV listing-return tests | 6 tests; no failures, errors or skipped tests |
| Updated release lint | No errors;303 warnings |
| New changed-behavior device checks | Pending |
| Final signed artifacts and metadata | Pending |

The original full-suite XML, lint results and successful invocation records are retained privately. Targeted checks do not replace that evidence or certify unexecuted scenarios.

## Limits

Earlier phone and TV playback, catch-up, resume/history and episode-completion checks remain prior-candidate evidence. They are not silently repeated or counted as fresh tests of this candidate. Previously documented failures of particular HEVC files in both decoder modes, and provider-dependent catch-up startup delays, are not claimed fixed by these navigation changes. No universal device/provider compatibility, interruption endurance or long playback soak is claimed.

The existing Play closed test, tester membership, groups and opt-in links are preserved. Production access and release review are separate Google decisions.
