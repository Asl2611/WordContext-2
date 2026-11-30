# WordContext

WordContext is an Android vocabulary studio for first-year university students who are learning English at B1–B2. A learner reads a sentence, chooses the word that fits, and learns why their choice works or fails. The next practice set favours words the learner has seen less often.

![Home, practice, answer feedback and statistics in WordContext](docs/learning-journey.png)

Screens rendered from the app with sample progress.

## Open and run

Open the **WordContext** folder containing `settings.gradle.kts` in Android Studio. Use a JDK 17 Gradle runtime and install Android SDK Platform 35 and Build Tools 34.0.0. Sync the project, choose an Android 8.0 (API 26) or newer emulator or phone, and run **app**. Internet access is needed for the initial dependency download. The app requires no account, API key or special device sensor.

From the project root on macOS or Linux:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

To run the Room and Compose tests on a connected emulator or phone:

```sh
./gradlew connectedDebugAndroidTest
```

Windows users can substitute `gradlew.bat`. The debug APK is generated under `app/build/outputs/apk/debug/`.

## Learner journey

| Screen | What a learner can do | Implementation |
| --- | --- | --- |
| Home | Start a five-question set or resume an unfinished one. | A persisted lesson holds the level or review label, item order, position and current choice. |
| Practice | Choose among three words. Read feedback specific to the selected distractor, then optionally open a dictionary definition. | Eighteen original items cover study, society and the environment. A regular set draws from one level. Explanations and scoring work offline. |
| Statistics | Inspect overall accuracy, counts by topic and words to revisit. | Totals include every accepted attempt. A correct retry clears the latest-mistake flag and retains the earlier attempt in the totals. Review sets contain up to five eligible words across both levels. |
| Settings | Change the next lesson’s level, toggle part-of-speech hints or erase learning data. | Settings persist in Room. Erasing asks for confirmation, removes the current lesson, results and dictionary cache, and retains difficulty and hint choices. |

To try the review loop, finish a set with at least one wrong answer. Open **Statistics → Review missed words**. Answer correctly and check how the review list and historical accuracy change. Closing an unfinished lesson leaves it available from Home. Changing level applies to the next regular set.

## Structure and Android APIs

- **UI and navigation.** Material 3 composables observe state with `collectAsStateWithLifecycle`. Navigation Compose provides the Home, Practice, Statistics and Settings destinations. Closing a lesson returns to its entry screen. The system Back action uses the same navigation stack.
- **State and dependency injection.** `MainActivity` gets an activity-scoped `StudyViewModel` from a factory. `WordApp` constructs a Room database, an `OnlineDictionary` and a `StudyRepository`. Constructor injection lets the tests supply a deterministic dictionary or simulate a failed connection.
- **Data integrity.** `StudyRepository.answer` checks the displayed lesson token, position and existing answer inside one Room transaction. It writes the aggregate and the lesson feedback together. Stale taps cannot advance or score a later question. The single active lesson is restored after reopening the database.
- **Networking.** The optional dictionary uses HTTPS, timeouts and a coroutine on the IO dispatcher. It selects a definition matching the authored word’s part of speech and displays the provider, available source and licence. Successful lookups are cached in Room. Missing senses and connection failures leave the course explanation and next-question action available. [Free Dictionary API](https://dictionaryapi.dev/)
- **Project map.** `model/` contains the stable item IDs, content and selection rules. `data/` contains the Room entities, DAO, repository and dictionary client. `ui/` contains the ViewModel, navigation, theme and screen composables. Application code is under `app/src/main/java/edu/wordcontext/`.

## Ethical design

The CP3406 Assessment 2 presentation compared a Strava run with a Top Hat attendance check. Slide 10 proposed a vocabulary quiz without location permission. WordContext follows that decision. The learner can complete every graded action offline. A lookup sends only the authored headword in the request path. The provider receives ordinary connection information, including the IP address. The app explains the exchange before the action. It implements no analytics, login, public rankings or advertising. The manifest disables Android backup, and explicit extraction rules exclude the Room database from Android 12+ cloud backups and device transfers.

Room keeps per-item counts and latest outcomes. The active lesson also keeps the current selection to restore feedback. The app does not store a timestamped answer log. Device-local storage has a trade-off: progress does not sync between phones. The interface uses text feedback alongside colour, scrollable layouts, system-scaled text, accessible control labels and a dark theme.

## Verification

| Test file | Coverage |
| --- | --- |
| `LearningTest.kt` | Item and feedback consistency, distinct level-specific questions, prioritising unseen words, cross-level review and percentage rounding. |
| `DictionaryTest.kt` | Matching the correct part of speech, retaining source attribution and handling missing entries. |
| `RepositoryTest.kt` | Concurrent duplicate submissions, stale navigation, reopening a file-backed Room database, a successful retry, cached lookups and erasure. |
| `LearnerJourneyTest.kt` | Completing a lesson, feedback after a mistake, unavailable dictionary, resuming a lesson, actual statistics, level selection and cancelling erasure. |

The project was checked with a debug build, the instrumentation-test APK build, Android Lint and 14 passing automated tests. The external dictionary returned a matching part of speech for each of the 18 headwords in a separate HTTP check. Physical-device and TalkBack checks remain manual.

The shared Room and Compose suites run locally under Robolectric (API 34) and can also run as instrumentation tests on Android. GUI tests inject an offline fixture, so a public service outage cannot change the result. To exercise the real service manually, finish a question, tap **Look up definition**, then disconnect and reopen the same entry. An uncached word offline should show the retry message.

## Design limits and authorship

The bank contains nine items per level. Its B1/B2 grouping is an instructional design choice. Accuracy measures responses to these items. Delayed recall and transfer to independent writing would require additional learner evaluation.

Prepared for Assylzhan Zhanatuly’s CP3406 Education App assessment with AI assistance in implementation, test creation, documentation and reflection drafting. The repository records the development steps performed during this work.
