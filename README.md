# jumla
Android app for teaching addition

## Requirements

Install these on the device first:

* [elimu.ai Content Provider](https://github.com/elimu-ai/content-provider): supplies the numbers
* [elimu.ai Analytics](https://github.com/elimu-ai/analytics): stores learning events

Debug builds (`ai.elimu.jumla.debug`) use the `.debug` variants of both apps. Release builds (`ai.elimu.jumla`) use the release variants.

The Analytics utils library is not a direct dependency. It is imported transitively: Analytics → Appstore → Content Provider.

## Build

```
./gradlew clean build
```
