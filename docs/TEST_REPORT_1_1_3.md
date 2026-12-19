# YourIPTV 1.1.3 / code56 test report

Recorded December 19, 2026. This report covers the local Play candidate and an isolated phone test installation. It does not establish publication readiness or Google Play approval.

## Automated verification

| Check | Verified result |
| --- | --- |
| Play unit suite | 543 tests in 71 classes; zero failures, errors or skips |
| Customer source selection in the candidate checkout | 593 tests in 75 classes; zero failures, errors or skips |
| Play release lint | Zero errors; 302 warnings remain |
| Customer release lint | Zero errors; 313 warnings remain |
| Python release tooling | 60 tests passed |
| Native Settings defaults | 14 checks passed |
| Native playback progress | 38 checks passed |
| Authentication, cache and retry checks | Seven measured checks passed |

These results apply to the recorded source and diagnostic builds. Any subsequent code correction requires appropriate revalidation. The separate customer checkout was not developed or built independently.

## Verified phone behavior

- Actual provider import accepted a bare-domain Xtream server address. Rejected credentials produced an authentication error; retry updated the same saved playlist entry. Previously committed data and the active source survived failed refreshes and application restart.
- Live video played and continued after a sustained Back hold returned from the guide to fullscreen, without an immediate return to the guide on release.
- Compatible movies and episodes displayed moving video. Resume and Beginning worked; fullscreen return preserved the saved position and paused or playing state. Playback progress remained available across diagnostic build restoration.
- Completing an episode after a near-end seek automatically started the next episode. The completed episode showed Watched, episode history was grouped by series, and autoplay was enabled by default. This was an actual end-of-media transition, not a full uninterrupted episode-length test.
- The guide followed a current half-hour boundary, preserved deliberate past-time browsing across resume, and returned to the current slot through Jump to now.
- Current and past catch-up programmes displayed video. The owner confirmed audible movie, episode and catch-up sound from the phone.
- Sampled application logs contained no fatal exceptions during the recorded successful playback checks. This is bounded observation, not a long-duration stability result.

## Failed or limited observations

- Saved-position catch-up return took approximately 23–49 seconds to produce video in the measured cases. Functional return was observed; acceptable startup latency was not established.
- Two HEVC Main10 provider files were compared in normal and preferred-software modes. Hardware initialization or decoding errors occurred in normal mode, including a software fallback attempt. Preferred-software mode actually allocated a software HEVC decoder, but both files remained black or stalled during the recorded observations. The cause remains unresolved; these results do not prove a universal device limitation. Both software cases were observed for at least 50 seconds. A compatible AVC movie passed earlier normal-mode playback and produced video using the software AVC decoder during the control check. The original effective software-preference setting was restored to Off.

## Skipped or unverified coverage

| Check | Status |
| --- | --- |
| Android TV device acceptance | Skipped at the owner's request |
| Provider catch-up URLs requiring preserved query tokens | Runtime unverified; automated coverage exists |
| Navigation across multiple seasons | Runtime unverified; the exercised series had one season |
| Repeated network interruption and automatic recovery | Unverified |
| Long playback or memory soak | Unverified |
| Source-change and parental guard scenarios | Runtime unverified; applicable logic has automated coverage |
| Final signed AAB, companion APK and release metadata | Pending preparation and verification |

## Preservation and release state

The December 19 comparison found all 304 recorded customer source files and eight archived release files unchanged. Existing production installations, closed-testing configuration and remote repositories were not changed by this local verification work.

No release was uploaded or published. Signed artifact identity, signatures, payload audit and metadata checks remain required before the owner considers publication. Do not interpret this report as an all-tests-passed declaration.
