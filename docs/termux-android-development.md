# Develop and test the Android app from Termux

This workflow uses the phone as the controller and test device, while a
development machine does the Gradle build:

```text
Termux on phone                   Development machine
  termux-android-deploy  --SSH-->  checkout + Gradle + Android SDK
  rish / Shizuku                   builds app and instrumentation APKs
  installs APKs and runs tests <-- SCP -- APKs or compressed deltas
```

The source checkout must already be available on the development machine. The
deploy script does not sync source files; it builds the checkout at the path
configured in the selected profile. Android instrumentation tests run on the
phone itself.

## Requirements

On the **development machine**:

- The project checkout, Android SDK, JDK, and Gradle wrapper dependencies are
  ready to build.
- SSH server access from the phone is available, and `ssh`/`scp` work from
  Termux using an SSH alias or `user@host`.
- For low-data mode, the archive-patcher source checkout is available, and the
  machine has `javac`, `jar`, and `java`.
- An idle Gradle daemon is available. The deploy script checks this before
  building and stops if no daemon is idle.

On the **phone**:

- Termux has `openssh` installed, and the deploy script is on `PATH`. Low-data
  patch mode also requires `java` and `gzip`.
- Termux storage has been enabled with `termux-setup-storage`.
- Shizuku is running and its `rish` command is available to Termux. The script
  uses it to install the APKs and invoke Android instrumentation.
- The phone can reach the development machine over SSH.

Use SSH keys rather than putting passwords in profile configuration.

Copy `scripts/termux-android-deploy` into Termux (for example,
`$HOME/bin/termux-android-deploy`) and make it executable. Add `$HOME/bin` to
Termux's `PATH` if it is not already there.

## Configure a deploy profile

Run `termux-android-deploy` in an interactive Termux session. On first run,
choose **New profile** and enter:

- An SSH alias or `user@host` for the development machine.
- The absolute project checkout path on that machine.
- The app Gradle task and APK path. For example:
  - `:app:assembleDebug`
  - `app/build/outputs/apk/debug/app-debug.apk`
- The remote `JAVA_HOME`, if Java is not on the machine's `PATH`.
- The absolute archive-patcher source path, for low-data patch mode.
- An optional debug keystore path if the machine's default debug key is not
  suitable for updating the installed app.
- The Android test task, APK path, and instrumentation component. The defaults
  target the shared UI tests:
  - `:common:ui:assembleDebugAndroidTest`
  - `common/ui/build/outputs/apk/androidTest/debug/ui-debug-androidTest.apk`
  - `com.github.kentvu.t9vietnamese.ui.test/androidx.test.runner.AndroidJUnitRunner`

Profiles are stored under
`$HOME/.config/termux-android-deploy/profiles/` (or
`$T9_CONFIG_DIR/profiles/`). Keep the profile name simple: letters, digits,
periods, underscores, and hyphens are accepted.

## Build, install, and run tests

1. Make code changes in the configured checkout on the development machine.
2. In Termux, run `termux-android-deploy`, select the project profile, then
   choose a deployment mode:
   - **Low-data patch** builds the APKs remotely and transfers compressed
     archive-patcher deltas. The test APK uses a delta only when it is smaller
     than the full APK and the phone has the matching cached base; otherwise it
     is transferred in full. Without a usable app baseline, the app APK is
     transferred in full.
   - **Full APK** transfers the complete app APK and refreshes its baseline.
3. Answer **y** when prompted to run Android instrumented tests. The script
   verifies APK hashes, installs the app, installs the test APK (using Android's
   test-only install flag), and runs the configured instrumentation component.
4. Read the instrumentation output in Termux. A successful run reports the
   test count and `OK`; failures return a non-zero exit status.

The test APK has its own cached base and patch. It is patched only when the
phone's cached test APK matches the build host's recorded base hash. Otherwise
the script transfers the complete test APK. The app and test APK are verified
against SHA-256 hashes before installation.

## State and troubleshooting

- Phone-side deployment state and APK baselines are stored under
  `$HOME/.local/state/termux-android-deploy/<profile>/` (or `$T9_STATE_DIR`).
- Build-host baselines and per-run artifacts are stored under
  `~/.cache/termux-android-deploy/<profile>/`. Run artifacts are retained for
  inspection.
- If the script reports that there is no idle Gradle daemon, start a build on
  the development machine, let it finish, and retry after the daemon becomes
  idle.
- If Shizuku cannot install an APK, check that Shizuku is running and that
  `rish` works from Termux. The script stages APKs in shared Downloads before
  invoking `rish`.
- If an APK update is rejected because of a signature mismatch, configure the
  profile to use the same debug keystore that signed the installed app, or
  uninstall the existing app before installing the newly signed one.
- A reverse SSH tunnel is optional and is not used by the deploy script: the
  phone initiates the SSH/SCP connection to the build machine. If a separate
  workflow needs the build machine to SSH back into Termux, start Termux's
  `sshd` (by default on port `8022`) and, from the phone, open a reverse
  forward:

  ```sh
  ssh -N -R 127.0.0.1:2222:127.0.0.1:8022 dev-user@dev-host
  ```

  The development machine can then connect to the phone's SSH server through
  `ssh -p 2222 termux-user@127.0.0.1`. Configure SSH keys and the development
  machine's SSH server to permit remote forwarding. The explicit loopback bind
  keeps the forwarded port unavailable to other machines.
