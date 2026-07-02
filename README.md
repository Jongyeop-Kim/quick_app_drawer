# Quick App Drawer

Quick App Drawer is a lightweight Android utility for rugged devices where a custom launcher makes it hard to open ordinary apps.

It uses an ongoing notification with a `PendingIntent` entry point, not a foreground service. The main screen lists launchable apps, supports search, favorites, recent launches, and a standard Android file-open action.

## Documentation

- [Validation Guide](docs/validation-guide.md)
- [Operations Guide](docs/operations-guide.md)
- [Product Plan](docs/android-quick-app-drawer-prd.md)

## Build

This workspace is configured for the local Android SDK at `D:/tools/install/android-sdk`.

The build environment expects these Windows system environment variables:

```text
JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
GRADLE_USER_HOME=D:\packages\gradle
```

After creating or changing system environment variables, reopen PowerShell, Codex, Android Studio, or any other running build tools before building.

Verify the system environment variables:

```powershell
[Environment]::GetEnvironmentVariable('JAVA_HOME','Machine')
[Environment]::GetEnvironmentVariable('GRADLE_USER_HOME','Machine')
```

```powershell
& 'D:\packages\gradle\wrapper\dists\gradle-8.14-all\c2qonpi39x1mddn7hk5gh9iqj\gradle-8.14\bin\gradle.bat' test assembleDebug lintDebug
```
