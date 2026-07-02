# Quick App Drawer

Quick App Drawer는 산업용 러기드 Android 단말에서 커스텀 런처 때문에 일반 앱, 설정 앱, 파일 앱에 접근하기 어려운 상황을 보완하는 경량 유틸리티입니다.

앱은 foreground service를 사용하지 않습니다. 대신 상단 알림영역에 ongoing notification을 등록하고, 사용자가 알림을 탭하면 `PendingIntent`로 앱 목록 화면을 엽니다.

## 주요 기능

- 실행 가능한 설치 앱 목록 표시
- 앱 이름과 패키지명 검색
- 즐겨찾기 앱 상단 표시 및 저장
- 최근 실행 앱 최대 5개 기록
- Android 표준 파일 열기 액션 제공
- Android 13 이상 `POST_NOTIFICATIONS` 권한 처리
- 재부팅 또는 앱 업데이트 후 알림 진입점 복구
- `QUERY_ALL_PACKAGES`, foreground service, 저장소 전체 접근 권한 미사용

## 대상 환경

- Android 10(API 29)
- Android 13(API 33)
- Kotlin + Jetpack Compose
- Gradle Android Plugin 9.2.1
- Java 17

앱 설정:

```text
applicationId: com.kjyeop.quickappdrawer
minSdk: 29
targetSdk: 33
compileSdk: 35
```

## 프로젝트 구조

```text
app/src/main/java/com/kjyeop/quickappdrawer/
  MainActivity.kt
  AppDrawerApplication.kt
  data/          앱 목록 조회, 즐겨찾기, 최근 실행 저장
  launcher/      앱 실행 및 파일 열기
  notification/  ongoing notification과 부팅 후 복구
  ui/            Compose UI
```

## 빌드 환경

이 저장소는 로컬 Android SDK 경로를 `D:/tools/install/android-sdk`로 사용하는 Windows 개발 환경을 기준으로 합니다.

빌드 전 Windows 시스템 환경변수가 필요합니다.

```text
JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
GRADLE_USER_HOME=D:\packages\gradle
```

환경변수를 새로 만들거나 변경했다면 PowerShell, Codex, Android Studio 등 이미 실행 중인 프로그램을 다시 열어야 합니다.

환경변수 확인:

```powershell
[Environment]::GetEnvironmentVariable('JAVA_HOME','Machine')
[Environment]::GetEnvironmentVariable('GRADLE_USER_HOME','Machine')
```

## 빌드 및 검증

프로젝트 루트에서 Gradle wrapper를 사용합니다.

```powershell
.\gradlew.bat test assembleDebug lintDebug
```

Debug APK는 다음 경로에 생성됩니다.

```text
app/build/outputs/apk/debug/app-debug.apk
```

단말 설치:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Release APK를 만들려면 프로젝트 루트에 `keystore.properties`를 만들고 release keystore 정보를 설정합니다. `keystore.properties`와 keystore 파일은 git에 포함하지 않습니다.

```properties
storeFile=release-keystore.jks
storePassword=...
keyAlias=quick-app-drawer
keyPassword=...
```

Release 빌드:

```powershell
.\gradlew.bat test lintRelease assembleRelease
```

Release APK는 다음 경로에 생성됩니다.

```text
app/build/outputs/apk/release/app-release.apk
```

## 문서

- [제품 기획서](docs/android-quick-app-drawer-prd.md)
- [검증 가이드](docs/validation-guide.md)
- [운영 가이드](docs/operations-guide.md)

## 운영 메모

- Android 13 이상에서는 최초 실행 시 알림 권한을 허용해야 상단바 진입점이 표시됩니다.
- 커스텀 런처 또는 MDM 정책이 알림 표시, activity 실행, 파일 선택 intent를 제한할 수 있으므로 현장 단말 검증이 필요합니다.
- 앱 목록과 즐겨찾기/최근 실행 데이터는 단말 내부에서만 사용하며 서버로 전송하지 않습니다.
