# Contributing

## Build and CI

Dependency repositories are centralized in `settings.gradle.kts`. Avoid adding
module-level `repositories` blocks unless a module needs a distinct repository;
they can hide repositories configured centrally, including Google Maven used by
Compose dependencies in `webDemo`.

The Kotlin/JS dependency lockfile is `kotlin-js-store/yarn.lock`. After changing
Kotlin/JS dependencies, refresh and commit it with:

```sh
./gradlew kotlinUpgradeYarnLock
```

CI checks the lockfile through `kotlinStoreYarnLock` when running the test tasks.
Verify those tasks locally with:

```sh
./gradlew :common:jvmTest :common:ui:jvmTest :desktop:jvmTest :webDemo:jsBrowserTest
```
