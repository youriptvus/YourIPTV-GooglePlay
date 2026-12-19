# YourIPTV

One Android player for phones and Android TV. The current local production candidate is **1.1.3 / code56**, prepared on `release/1.1.3-production-candidate`. The owner confirmed **1.1.2 / code54** as the highest uploaded Play version on December 12, 2026. The candidate adds held-Back/fullscreen restoration, catch-up URL compatibility, clearer playlist errors, safer retries and guide time-following. Phone checks and final signed-artifact verification are recorded; Android TV testing was skipped by the owner. This is a local candidate with documented playback limitations; changing source does not update an installed app or publish a release.

YourIPTV-GooglePlay is the permanent development master. Approved owner pushes to main activate a controlled one-way export to the YourIPTV customer repository. The first export is prepared on a review branch; later exports update only managed application files. The owner publishes application releases manually.

This candidate is a local Play-only preparation. The signed bundle and matching metadata are in `D:\APK\Releases\YourIPTV\1.1.3\GooglePlay`. Existing closed-test bundles, tester configuration and previous immutable release files remain unchanged. No source synchronization is run, and the independent customer checkout is only a read-only reference for the selected fixes. The optional customer remote-support capture exclusion is not included. See [candidate validation](docs/PRODUCTION_CANDIDATE_1_1_3.md) and the [test report](docs/TEST_REPORT_1_1_3.md) for measured results and remaining limitations.

Shared features include Live TV, EPG, user-selected M3U/Xtream sources, movies and series, resume/history/progress, optional next-episode autoplay and touch/remote navigation. Settings Lock defaults off; an existing saved choice remains in effect. Supply content you have permission to use. HTTP and HTTPS sources are supported; HTTP is unencrypted, HTTPS retains certificate validation and HTTPS-to-HTTP redirects are blocked.

Use JDK21 and the Gradle wrapper. The default distribution is play; customer delivery retains its existing APK updater and customer configuration through selected source hooks. Both use com.youriptv.app.

```text
./gradlew -Pdistribution=play testReleaseUnitTest lintRelease
./gradlew -Pdistribution=customer testReleaseUnitTest lintRelease
```

These checks compile and test source without packaging a new release. Do not rebuild or republish protected 1.1.1 as part of the development migration.

See [Development workflow](docs/DEVELOPMENT_WORKFLOW.md), [Signing and security](docs/SECURITY_AND_SIGNING.md) and [release notes](docs/RELEASE_NOTES.md). Future owner-authorized releases are prepared locally with scripts/prepare_release.py into immutable version folders containing separate signed AAB/APK files and matching JSON records. No workflow uploads packages to Google Play or publishes GitHub releases.
