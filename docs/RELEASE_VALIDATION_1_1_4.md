# YourIPTV 1.1.4 / code57 validation

This candidate keeps the existing application identity and Play delivery policy. The customer APK is developed and built independently. Neither source changes nor local verification establish remote publication or Google approval.

## Changes

- Full-screen Live TV Right recalls the previous distinct live channel across application restarts and intervening movies, episodes or catch-up. Duplicate preview/full-screen callbacks do not replace that history. Fresh catalog, source and parental checks still apply.
- Returning to Live TV remembers its category, selected channel row and separately playing preview. Category/channel reordering is resolved by identity. An explicit guide request or changed playlist takes priority; missing, hidden or locked content is not automatically replayed.
- App-visible wording uses U.S. English. XMLTV protocol tags retain their required spelling.
- About offers optional YourIPTV Support installation and opening instructions. Installation, Android permissions, screen sharing and remote control require the user's own actions. Play delivery retains no APK self-updater or package-install permission.
- Both delivery selections use a per-install Admin PIN. Transactional initialization and replacement preserve prior authority on failed writes; unavailable Admin storage never enables setup or legacy access. Compatible delivery changes preserve explicit legacy decisions and both initialization markers, including restarts before the first Admin operation. Ordinary Settings defaults and parental/custom PINs remain separate.

## Recorded checks

Completed full suites are preserved rather than repeated. Navigation and Admin changes are checked separately; these results must not be described as a new complete suite on the final source revision.

| Check | Result |
| --- | --- |
| Initial Play release unit suite | 557 tests in72 classes; no failures, errors or skipped tests |
| Initial customer release unit suite | 587 tests in74 classes; no failures, errors or skipped tests |
| Initial release lint | No errors;303 Play and316 customer warnings |
| Preserved Live TV listing-return tests | 6 tests; no failures, errors or skipped tests |
| Preserved category-focus correction tests | 4 tests; no failures, errors or skipped tests |
| New touch-mode focus correction tests | 2 tests; no failures, errors or skipped tests |
| Latest release lint after touch-mode correction | No errors;303 warnings |
| Focused Admin policy and persistence host checks | 30 tests in 3 classes; no failures, errors or skipped tests; preserved before the final cross-update correction |
| Final cross-update host checks | 17 tests in 2 classes; no failures, errors or skipped tests; includes 7 real Settings startup/reconstruction regressions |
| Changed customer-flavor Admin cases in this Play checkout | 3 tests; no failures, errors or skipped tests; selected-source coverage, not independent customer APK validation |
| Latest Play release lint after the Admin cross-update correction | No errors;303 warnings |
| Native Admin persistence checks | 10 isolated cases registered; final test-APK build and actual device execution remain pending |
| New changed-behavior TV checks | Previous-channel toggling, cold restart recall, recall after a movie, category/focus/preview restoration and optional Support entry verified in an isolated installation; production APK/profile preservation verified |
| Final signed artifacts and metadata | Separate release gate; the artifact-specific verification reports and metadata accompany the immutable release files |

The original full-suite XML, lint results and successful invocation records are retained privately. The six listing-return checks, four subsequent category-focus checks and two new touch-mode focus checks are twelve distinct checks across three separate runs per distribution; a fresh twelve-test rerun is not claimed. Targeted checks do not replace the original evidence or certify unexecuted scenarios.

The final 17-case Admin run repeats 10 persistence cases after the cross-update correction and adds 7 actual Settings startup/reconstruction cases. These overlapping runs are not separate complete suites. The navigation TV observations above precede the Admin persistence update; final Admin device verification remains pending. The three customer-flavor cases validate this checkout's source selection only.

## Limits

Earlier phone and TV playback, catch-up, resume/history and episode-completion checks remain prior-candidate evidence. They are not silently repeated or counted as fresh tests of this candidate. Previously documented failures of particular HEVC files in both decoder modes, and provider-dependent catch-up startup delays, are not claimed fixed by these navigation or Admin changes. No universal device/provider compatibility, interruption endurance or long playback soak is claimed.

Actual provider Live TV and movie frames were inspected during the added TV checks. New speaker-output confirmation and new phone testing are not claimed. Recall after a finite interlude was checked after explicitly returning to Live TV; Right inside a movie remains a seek control. The companion launch check opened its existing installation without starting sharing, changing permissions or updating it.

The existing Play closed test, tester membership, groups and opt-in links are preserved. Production access and release review are separate Google decisions.
