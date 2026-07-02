# Quick App Drawer 운영 가이드

작성일: 2026-07-02

## 1. 목적

이 문서는 Quick App Drawer를 산업용 러기드 Android 단말에 설치, 배포, 운영, 장애 대응하기 위한 절차를 정리한다.

Quick App Drawer는 커스텀 런처 환경에서 일반 홈 화면이나 파일 앱 접근이 어려운 상황을 보완하는 경량 유틸리티다. 백그라운드에서 별도 작업을 계속 수행하는 foreground service가 아니라, 상단 알림영역의 ongoing notification을 앱 목록 화면 진입점으로 사용한다.

## 2. 운영 전제

지원 OS:

- Android 10(API 29)
- Android 13(API 33)

앱 정책:

- Foreground Service 미사용
- `QUERY_ALL_PACKAGES` 미사용
- 저장소 전체 접근 권한 미사용
- 접근성 서비스, overlay, device admin 권한 미사용
- 서버 통신 없음
- 앱 목록은 단말 내부에서만 조회 및 표시

필수 권한:

- `POST_NOTIFICATIONS`: Android 13 이상에서 알림 표시용
- `RECEIVE_BOOT_COMPLETED`: 재부팅 후 알림 복구용

## 3. 배포 산출물

Debug APK:

- `app/build/outputs/apk/debug/app-debug.apk`

Debug APK는 내부 검증과 현장 파일럿 용도다. 운영 배포 전에는 조직 정책에 맞는 release signing key로 release APK를 생성하는 것을 권장한다.

빌드 PC에는 다음 Windows 시스템 환경변수가 필요하다.

```text
JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
GRADLE_USER_HOME=D:\packages\gradle
```

시스템 환경변수를 새로 만들거나 수정한 뒤에는 PowerShell, Codex, Android Studio 등 이미 실행 중인 프로그램을 다시 열어야 한다. 새 터미널에서 다음 명령으로 Machine 범위 값이 보이는지 확인한다.

```powershell
[Environment]::GetEnvironmentVariable('JAVA_HOME','Machine')
[Environment]::GetEnvironmentVariable('GRADLE_USER_HOME','Machine')
```

로컬 debug 빌드 명령:

```powershell
.\gradlew.bat test assembleDebug lintDebug
```

운영 배포용 release APK를 만들려면 프로젝트 루트에 `keystore.properties`를 만들고 release keystore 정보를 설정한다. `keystore.properties`와 keystore 파일은 git에 포함하지 않는다.

```properties
storeFile=release-keystore.jks
storePassword=...
keyAlias=quick-app-drawer
keyPassword=...
```

로컬 release 빌드 명령:

```powershell
.\gradlew.bat test lintRelease assembleRelease
```

Release APK:

- `app/build/outputs/apk/release/app-release.apk`

운영 배포 전 확인:

- 검증 가이드의 MVP 합격 조건을 통과했는가
- 배포 대상 단말의 Android 버전이 지원 범위에 포함되는가
- 커스텀 런처 또는 MDM이 상단 알림영역 접근을 허용하는가
- 커스텀 런처 또는 MDM이 외부 앱 실행 intent를 차단하지 않는가
- Android 13 이상에서 알림 권한 부여 정책이 정해졌는가

## 4. 설치 절차

### 4.1 ADB 수동 설치

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

설치 확인:

```powershell
adb shell pm list packages | findstr quickappdrawer
```

기대 결과:

```text
package:com.kjyeop.quickappdrawer
```

### 4.2 MDM 또는 내부 배포

MDM으로 배포할 때 확인할 항목:

- 앱 설치가 silent install 또는 관리 설치로 가능한가
- Android 13 이상에서 알림 권한을 MDM 정책으로 사전 허용할 수 있는가
- 부팅 완료 broadcast 수신이 정책상 차단되지 않는가
- 커스텀 런처가 Quick App Drawer 최초 실행을 허용하는가
- 커스텀 런처가 알림 탭으로 activity를 여는 동작을 허용하는가

MDM에서 알림 권한을 자동 허용하지 못하는 경우, 최초 설정자가 앱을 한 번 열고 권한을 허용해야 한다.

## 5. 최초 설정 절차

Android 10:

1. 앱을 설치한다.
2. Quick App Drawer를 한 번 실행한다.
3. 상단 알림영역에 `Quick App Drawer` 알림이 표시되는지 확인한다.
4. 알림을 탭해 앱 목록 화면이 열리는지 확인한다.

Android 13:

1. 앱을 설치한다.
2. Quick App Drawer를 한 번 실행한다.
3. 알림 권한 요청이 표시되면 허용한다.
4. 상단 알림영역에 `Quick App Drawer` 알림이 표시되는지 확인한다.
5. 알림을 탭해 앱 목록 화면이 열리는지 확인한다.

권한을 거부한 경우:

1. Quick App Drawer 화면의 안내를 확인한다.
2. `권한 요청`을 다시 누르거나 `설정 열기`로 이동한다.
3. Android 앱 알림 설정에서 Quick App Drawer 알림을 허용한다.
4. 앱으로 돌아와 알림이 표시되는지 확인한다.

## 6. 사용자 운영 절차

일상 사용:

1. 사용자가 상단 알림영역을 내린다.
2. `Quick App Drawer` 알림을 탭한다.
3. 검색창에 앱 이름 또는 패키지명 일부를 입력한다.
4. 앱 row를 탭해 실행한다.

즐겨찾기:

- 별 아이콘을 누르면 즐겨찾기에 추가된다.
- 즐겨찾기는 앱 재시작 후에도 유지된다.
- 즐겨찾기 앱은 목록 상단의 즐겨찾기 섹션에 표시된다.

최근 실행:

- Quick App Drawer에서 실행한 앱은 최근 실행 섹션에 표시된다.
- 최근 실행은 최대 5개까지 유지된다.
- 같은 앱을 다시 실행하면 최신 위치로 이동한다.

파일 열기:

- `파일 열기` 버튼을 누르면 Android 표준 파일 선택 UI가 열린다.
- 파일 선택 앱이 없는 단말 또는 정책상 차단된 단말에서는 오류 메시지가 표시될 수 있다.

## 7. 재부팅 후 운영

앱은 `LOCKED_BOOT_COMPLETED` 또는 `BOOT_COMPLETED` broadcast를 받아 알림을 다시 등록한다. APK 업데이트 직후에는 `MY_PACKAGE_REPLACED`를 받아 알림을 다시 등록한다.

운영 확인 절차:

1. Quick App Drawer 알림이 표시된 상태에서 단말을 재부팅한다.
2. 부팅 완료 후 잠금 해제한다.
3. 상단 알림영역에 `Quick App Drawer` 알림이 다시 표시되는지 확인한다.
4. 알림 탭 시 앱 목록 화면이 열리는지 확인한다.

주의:

- Android 13 이상에서 알림 권한이 꺼져 있으면 재부팅 후 알림은 표시되지 않는다.
- 이 경우 앱은 crash 없이 조용히 실패하며, 사용자가 앱을 직접 열어 권한 안내를 확인해야 한다.
- 일부 MDM 또는 제조사 정책은 부팅 직후 broadcast 동작, 백그라운드 제한, 알림 표시를 별도로 제한할 수 있다.

## 8. 업데이트 절차

ADB 업데이트:

```powershell
adb install -r app\build\outputs\apk\release\app-release.apk
```

기존에 debug APK를 설치한 단말은 서명이 달라 그대로 업데이트할 수 없다. 이 경우 한 번 제거한 뒤 release APK를 설치한다.

```powershell
adb uninstall com.kjyeop.quickappdrawer
adb install app\build\outputs\apk\release\app-release.apk
```

업데이트 후 확인:

- 앱이 기존 즐겨찾기와 최근 실행 데이터를 유지하는가
- 알림이 계속 표시되는가
- 알림 탭으로 앱 목록 화면이 열리는가
- 앱 목록 새로고침, 검색, 앱 실행, 파일 열기가 동작하는가

데이터 초기화가 필요한 경우:

```powershell
adb shell pm clear com.kjyeop.quickappdrawer
```

주의:

- `pm clear`는 즐겨찾기와 최근 실행 데이터를 삭제한다.
- 일반 업데이트에는 `pm clear`를 사용하지 않는다.

## 9. 롤백 절차

운영 중 새 버전에 문제가 있으면 이전 APK로 롤백한다.

일반 롤백:

```powershell
adb install -r 이전버전.apk
```

버전 코드가 낮아 설치가 거부되는 경우:

```powershell
adb uninstall com.kjyeop.quickappdrawer
adb install 이전버전.apk
```

주의:

- uninstall 후 재설치하면 즐겨찾기와 최근 실행 데이터가 삭제된다.
- MDM 배포 환경에서는 해당 MDM의 앱 버전 정책과 데이터 보존 정책을 따른다.

## 10. 제거 절차

ADB 제거:

```powershell
adb uninstall com.kjyeop.quickappdrawer
```

제거 후 확인:

```powershell
adb shell pm list packages | findstr quickappdrawer
```

결과가 없으면 제거가 완료된 것이다.

## 11. 장애 대응

### 11.1 알림이 표시되지 않음

확인 순서:

1. 앱을 한 번 실행했는지 확인한다.
2. Android 13 이상이면 알림 권한이 허용되어 있는지 확인한다.
3. 앱 알림 설정에서 Quick App Drawer 알림이 차단되어 있지 않은지 확인한다.
4. MDM 또는 커스텀 런처가 알림 표시를 제한하는지 확인한다.
5. 앱을 강제 종료한 뒤 다시 실행한다.
6. 단말을 재부팅한다.

ADB 확인:

```powershell
adb shell dumpsys notification | findstr quickappdrawer
```

권한 재설정 후 재검증:

```powershell
adb shell pm revoke com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS
adb shell pm clear-permission-flags com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS user-set
adb shell pm clear-permission-flags com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS user-fixed
```

### 11.2 알림 탭 시 앱이 열리지 않음

확인 순서:

1. 알림이 Quick App Drawer의 알림인지 확인한다.
2. 커스텀 런처 또는 MDM이 activity launch를 차단하는지 확인한다.
3. 앱을 직접 실행했을 때 화면이 열리는지 확인한다.
4. 앱을 업데이트하거나 재설치한다.

가능 원인:

- MDM의 앱 실행 제한
- 제조사 커스텀 OS의 백그라운드 activity launch 제한
- 앱 설치 손상

### 11.3 앱 목록이 비어 있음

확인 순서:

1. 새로고침 버튼을 누른다.
2. 검색어가 입력되어 있으면 지운다.
3. 단말에 실행 가능한 앱이 설치되어 있는지 확인한다.
4. 커스텀 런처 또는 MDM이 package visibility 또는 launchable activity를 제한하는지 확인한다.

참고:

- 앱은 `ACTION_MAIN` + `CATEGORY_LAUNCHER` 기준으로 실행 가능한 앱만 조회한다.
- 시스템 내부 앱이나 launcher category가 없는 앱은 표시되지 않을 수 있다.

### 11.4 특정 앱이 실행되지 않음

확인 순서:

1. 해당 앱이 단말에서 직접 실행 가능한지 확인한다.
2. Quick App Drawer 목록에서 패키지명이 올바른지 확인한다.
3. MDM이 해당 앱 실행을 차단하는지 확인한다.
4. 앱 실행 시 오류 메시지가 표시되는지 확인한다.

가능 원인:

- 대상 앱 비활성화
- 대상 앱 삭제 또는 손상
- launch activity 없음
- MDM 실행 제한
- 제조사 커스텀 런처 정책

### 11.5 파일 열기가 동작하지 않음

확인 순서:

1. 단말에 파일 선택 앱 또는 DocumentsUI가 있는지 확인한다.
2. MDM이 파일 앱 또는 문서 선택 intent를 차단하는지 확인한다.
3. 다른 앱에서 파일 선택 기능이 동작하는지 확인한다.

참고:

- Quick App Drawer는 파일 앱 패키지명을 하드코딩하지 않는다.
- `ACTION_OPEN_DOCUMENT`, `CATEGORY_OPENABLE`, MIME type `*/*`를 사용한다.

### 11.6 재부팅 후 알림이 복구되지 않음

확인 순서:

1. Android 13 이상이면 알림 권한이 허용되어 있는지 확인한다.
2. 앱이 설치된 사용자 프로필에서 실행 가능한 상태인지 확인한다.
3. MDM이 `BOOT_COMPLETED` receiver 동작을 제한하는지 확인한다.
4. 단말 제조사 배터리/백그라운드 정책을 확인한다.
5. 앱을 직접 실행해 알림이 표시되는지 확인한다.

ADB로 receiver 선언 확인:

```powershell
adb shell dumpsys package com.kjyeop.quickappdrawer | findstr BOOT_COMPLETED
```

부팅/업데이트 broadcast 처리 로그 확인:

```powershell
adb logcat | findstr QuickAppDrawerBoot
```

## 12. 로그 수집

기본 로그:

```powershell
adb logcat -d > quick-app-drawer-logcat.txt
```

패키지명 필터:

```powershell
adb logcat -d | findstr com.kjyeop.quickappdrawer > quick-app-drawer-logcat-filtered.txt
```

단말 정보:

```powershell
adb shell getprop ro.product.manufacturer
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
```

결함 보고 시 포함할 정보:

- 단말 제조사/모델
- Android 버전/API
- 커스텀 런처/MDM 적용 여부
- 앱 APK 버전
- 재현 절차
- 기대 결과와 실제 결과
- 스크린샷 또는 동영상
- ADB 로그

## 13. 보안 및 개인정보 운영 원칙

운영 원칙:

- 앱 목록은 단말 내부에서만 사용한다.
- 서버 전송 기능이 없으므로 네트워크 연결이 없어도 핵심 기능이 동작한다.
- 전체 앱 목록을 로그로 남기지 않는다.
- 운영상 필요하지 않은 Android 권한을 추가하지 않는다.
- `QUERY_ALL_PACKAGES`, 저장소 전체 접근, 접근성 서비스, overlay 권한은 사용하지 않는다.

데이터 저장:

- 즐겨찾기와 최근 실행 목록은 앱 내부 `SharedPreferences`에 저장된다.
- 앱 삭제 또는 `pm clear` 실행 시 저장 데이터가 삭제된다.
- 백업/기기 전송 규칙은 앱 내부 데이터를 백업하지 않도록 설정되어 있다.

## 14. 운영 변경 관리

다음 변경은 운영 영향이 크므로 배포 전 검증 가이드의 회귀 검증을 수행한다.

- `targetSdk` 변경
- AndroidX/Compose/AGP 버전 변경
- AndroidManifest 권한 변경
- `<queries>` 변경
- 알림 채널 ID 또는 알림 ID 변경
- `PendingIntent` flag 변경
- 앱 목록 조회 기준 변경
- 앱 실행 intent 변경
- 파일 열기 intent 변경
- 즐겨찾기/최근 실행 저장 방식 변경

운영 배포 전 체크:

- 릴리스 노트 작성
- APK 해시 기록
- 대상 단말 그룹 기록
- 롤백 APK 준비
- 현장 담당자에게 권한 허용 절차 공유
- 최소 1대의 Android 10 단말과 1대의 Android 13 단말에서 수동 검증

## 15. 빠른 체크리스트

현장 담당자용 최소 확인:

1. 앱 설치 완료
2. 앱 최초 실행 완료
3. Android 13이면 알림 권한 허용
4. 상단 알림영역에 `Quick App Drawer` 표시
5. 알림 탭 시 앱 목록 열림
6. 검색 가능
7. 업무 앱 실행 가능
8. 파일 열기 가능
9. 재부팅 후 알림 복구
10. 커스텀 런처 환경에서 동일하게 동작
