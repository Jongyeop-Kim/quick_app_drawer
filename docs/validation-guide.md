# Quick App Drawer 검증 가이드

작성일: 2026-07-02

## 1. 목적

이 문서는 Quick App Drawer가 `android-quick-app-drawer-prd.md`의 MVP 수용 기준을 만족하는지 확인하기 위한 검증 절차를 정의한다.

검증의 핵심은 다음이다.

- Android 10(API 29)과 Android 13(API 33)에서 동작 확인
- Foreground Service 없이 ongoing notification과 `PendingIntent`로 진입점 제공
- 실행 가능한 앱 목록 조회, 검색, 실행, 즐겨찾기, 최근 실행, 파일 열기 동작 확인
- 알림 권한 거부, 앱 실행 실패, 파일 앱 없음 같은 예외 상황에서 crash 없이 안내 표시
- 재부팅 후 알림 진입점 복구

## 2. 검증 대상

앱 정보:

- 제품명: Quick App Drawer
- Application ID: `com.kjyeop.quickappdrawer`
- 최소 SDK: 29
- Target SDK: 33
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

주요 소스:

- `app/src/main/java/com/kjyeop/quickappdrawer/MainActivity.kt`
- `app/src/main/java/com/kjyeop/quickappdrawer/notification/AppNotificationManager.kt`
- `app/src/main/java/com/kjyeop/quickappdrawer/notification/BootCompletedReceiver.kt`
- `app/src/main/java/com/kjyeop/quickappdrawer/data/AppRepository.kt`
- `app/src/main/java/com/kjyeop/quickappdrawer/launcher/AppLauncher.kt`
- `app/src/main/java/com/kjyeop/quickappdrawer/launcher/FileOpenLauncher.kt`
- `app/src/main/AndroidManifest.xml`

## 3. 사전 준비

필수 장비:

- Android 10(API 29) 단말 1대
- Android 13(API 33) 단말 1대
- 가능하면 실제 산업용 러기드 단말 또는 커스텀 런처 적용 단말 1대
- USB 케이블
- ADB 사용 가능한 개발 PC

권장 테스트 앱:

- 설정 앱
- 파일 앱 또는 문서 선택기
- 현장 업무 앱
- 스캐너/진단 앱
- 일반 보조 앱 1개 이상

테스트 전 단말 상태:

- 앱을 새로 설치할 수 있어야 한다.
- Android 13 단말에서는 기존 Quick App Drawer 권한 상태를 초기화하거나 앱 데이터를 삭제한다.
- 커스텀 런처 환경 검증 시 상단 알림영역 접근 가능 여부를 먼저 확인한다.

## 4. 로컬 빌드 검증

PowerShell에서 프로젝트 루트(`D:\src\personal\quick_app_drawer`) 기준으로 실행한다.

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

기대값:

```text
C:\Program Files\Android\Android Studio\jbr
D:\packages\gradle
```

환경변수 확인 후 프로젝트에 포함된 Gradle wrapper로 빌드와 검증을 실행한다.

```powershell
.\gradlew.bat test assembleDebug lintDebug
```

합격 기준:

- `BUILD SUCCESSFUL`이 출력된다.
- 단위 테스트가 통과한다.
- `lintDebug`가 통과한다.
- `app/build/reports/lint-results-debug.xml`에 issue가 없다.
- `app/build/outputs/apk/debug/app-debug.apk`가 생성된다.

현재 구현 기준 마지막 확인 결과:

- `test assembleDebug lintDebug`: 성공
- lint issue: 0
- APK 크기: 약 54.6MB

운영 배포용 release 검증은 release keystore 설정 후 실행한다.

```powershell
.\gradlew.bat test lintRelease assembleRelease
```

합격 기준:

- `BUILD SUCCESSFUL`이 출력된다.
- 단위 테스트가 통과한다.
- `lintRelease`가 통과한다.
- `app/build/outputs/apk/release/app-release.apk`가 생성된다.

## 5. 설치 및 초기화

Debug APK 설치:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

깨끗한 상태로 다시 검증할 때:

```powershell
adb shell pm clear com.kjyeop.quickappdrawer
adb uninstall com.kjyeop.quickappdrawer
adb install app\build\outputs\apk\debug\app-debug.apk
```

Android 13 알림 권한을 명령으로 초기화할 때:

```powershell
adb shell pm revoke com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS
adb shell pm clear-permission-flags com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS user-set
adb shell pm clear-permission-flags com.kjyeop.quickappdrawer android.permission.POST_NOTIFICATIONS user-fixed
```

## 6. 기능 검증 체크리스트

### 6.1 Android 10 최초 실행

절차:

1. Android 10 단말에 APK를 설치한다.
2. Quick App Drawer를 실행한다.
3. 상단 알림영역을 내린다.
4. `Quick App Drawer` 알림이 표시되는지 확인한다.
5. 알림을 탭한다.

합격 기준:

- Android 10에서 알림 권한 요청 UI가 표시되지 않는다.
- ongoing notification이 표시된다.
- 알림 제목은 `Quick App Drawer`이다.
- 알림 내용은 `탭하여 앱 목록 열기`이다.
- 알림 탭 시 앱 목록 화면이 열린다.
- 앱이 crash되지 않는다.

### 6.2 Android 13 최초 실행 및 권한 허용

절차:

1. Android 13 단말에 APK를 설치한다.
2. Quick App Drawer를 실행한다.
3. 알림 권한 요청 다이얼로그가 표시되는지 확인한다.
4. 권한을 허용한다.
5. 상단 알림영역을 내린다.
6. 알림을 탭한다.

합격 기준:

- `POST_NOTIFICATIONS` 권한 요청이 표시된다.
- 권한 허용 후 ongoing notification이 표시된다.
- 알림 탭 시 앱 목록 화면이 열린다.
- 권한 허용 후 앱 재실행 시 알림이 다시 등록된다.

### 6.3 Android 13 알림 권한 거부

절차:

1. Android 13 단말에서 앱 데이터를 초기화한다.
2. Quick App Drawer를 실행한다.
3. 알림 권한 요청을 거부한다.
4. 메인 화면을 확인한다.
5. 앱 목록 검색과 앱 실행을 시도한다.
6. 화면의 `권한 요청` 또는 `설정 열기` 버튼을 사용한다.

합격 기준:

- 권한 거부 후 crash가 발생하지 않는다.
- 앱 목록 화면 자체는 계속 사용할 수 있다.
- `알림 권한이 꺼져 있어 상단바 바로가기를 표시할 수 없습니다.` 안내가 표시된다.
- 사용자가 권한 요청 또는 앱 알림 설정 화면으로 이동할 수 있다.
- 권한을 나중에 허용하면 ongoing notification이 표시된다.

### 6.4 앱 목록 조회

절차:

1. Quick App Drawer를 실행한다.
2. 앱 목록을 확인한다.
3. 화면 상단의 앱 개수 표시를 확인한다.
4. 새로고침 버튼을 누른다.

합격 기준:

- 실행 가능한 앱만 표시된다.
- 각 row에 앱 아이콘, 앱 이름, 패키지명이 표시된다.
- 앱 이름 기준 오름차순 정렬이 기본이다.
- 새로고침 후 목록이 다시 로드된다.
- `QUERY_ALL_PACKAGES` 권한 없이 목록 조회가 동작한다.

참고 확인:

```powershell
adb shell dumpsys package com.kjyeop.quickappdrawer | findstr QUERY_ALL_PACKAGES
```

명령 결과에 `QUERY_ALL_PACKAGES`가 없어야 한다.

### 6.5 검색

절차:

1. 검색창에 앱 이름 일부를 입력한다.
2. 검색창에 패키지명 일부를 입력한다.
3. 대소문자를 바꿔 입력한다.
4. 검색어를 지운다.

합격 기준:

- 앱 이름으로 검색된다.
- 패키지명 일부로 검색된다.
- 대소문자 차이 없이 검색된다.
- 검색어가 비면 전체 목록으로 돌아온다.
- 검색 결과가 없으면 빈 상태 안내가 표시된다.

### 6.6 앱 실행

절차:

1. 목록에서 설정 앱 또는 업무 앱을 탭한다.
2. 선택한 앱이 foreground로 열리는지 확인한다.
3. Quick App Drawer로 돌아온다.
4. 최근 실행 섹션을 확인한다.

합격 기준:

- 선택한 앱이 실행된다.
- 실행 실패 시 crash 없이 `앱을 실행할 수 없습니다.` 메시지가 표시된다.
- 실행한 앱이 최근 실행 목록 상단에 표시된다.
- 최근 실행 앱은 최대 5개만 유지된다.
- 같은 앱을 다시 실행하면 최근 실행 목록의 최신 위치로 이동한다.

### 6.7 즐겨찾기

절차:

1. 앱 row의 별 아이콘을 눌러 즐겨찾기에 추가한다.
2. 앱을 종료한 뒤 다시 실행한다.
3. 즐겨찾기 섹션을 확인한다.
4. 별 아이콘을 다시 눌러 즐겨찾기를 해제한다.

합격 기준:

- 즐겨찾기 앱은 상단 즐겨찾기 섹션에 표시된다.
- 즐겨찾기 상태가 앱 재시작 후에도 유지된다.
- 즐겨찾기 해제 시 일반 앱 목록으로 돌아간다.

### 6.8 파일 열기

절차:

1. `파일 열기` 버튼을 누른다.
2. Android 파일 선택 UI가 열리는지 확인한다.
3. 파일 선택 앱이 없는 정책 단말에서도 버튼을 눌러본다.

합격 기준:

- 표준 `ACTION_OPEN_DOCUMENT` 파일 선택 UI가 열린다.
- 파일 앱 패키지명을 하드코딩하지 않아도 동작한다.
- 처리 가능한 앱이 없으면 crash 없이 `파일을 열 수 있는 앱을 찾을 수 없습니다.` 메시지가 표시된다.

### 6.9 재부팅 후 알림 복구

절차:

1. 앱을 실행하고 알림이 표시된 상태를 만든다.
2. 단말을 재부팅한다.
3. 부팅 완료 후 잠금 해제한다.
4. 상단 알림영역을 확인한다.
5. 알림을 탭한다.

합격 기준:

- `LOCKED_BOOT_COMPLETED` 또는 `BOOT_COMPLETED` 이후 ongoing notification이 다시 표시된다.
- Android 13에서 알림 권한이 없으면 조용히 실패하고 crash가 없다.
- 알림 탭 시 앱 목록 화면이 열린다.

ADB로 재부팅:

```powershell
adb reboot
```

실제 BOOT_COMPLETED 수신을 보려면 단말 로그에서 패키지명을 필터링한다.

```powershell
adb logcat | findstr com.kjyeop.quickappdrawer
```

현재 앱은 전체 앱 목록을 로그로 남기지 않으므로 로그 출력이 적을 수 있다.
부팅 receiver 처리 여부만 볼 때는 다음 태그를 필터링한다.

```powershell
adb logcat | findstr QuickAppDrawerBoot
```

## 7. 현장 검증

커스텀 런처 적용 단말에서 반드시 확인할 항목:

- 사용자가 상단 알림영역을 열 수 있는가
- ongoing notification이 커스텀 런처 또는 MDM 정책에 의해 숨겨지지 않는가
- 알림 탭으로 `MainActivity`가 열리는가
- 커스텀 런처가 외부 앱 실행 intent를 차단하지 않는가
- 파일 선택 intent가 정책상 허용되는가
- 재부팅 후 알림이 복구되는가
- 장갑 착용 상태에서 row, 검색창, 파일 열기 버튼을 누르기 쉬운가

현장 주요 앱별 실행 매트릭스:

| 앱 | 패키지명 | 목록 표시 | 검색 가능 | 실행 가능 | 비고 |
| --- | --- | --- | --- | --- | --- |
| 설정 |  |  |  |  |  |
| 파일/문서 |  |  |  |  |  |
| 업무 앱 1 |  |  |  |  |  |
| 스캐너 앱 |  |  |  |  |  |
| 진단 앱 |  |  |  |  |  |

## 8. 회귀 검증

다음 변경 후에는 최소 회귀 검증을 수행한다.

- AndroidManifest 권한 또는 `<queries>` 변경
- 알림 채널, 알림 ID, `PendingIntent` 변경
- 앱 목록 조회 로직 변경
- 앱 실행 intent 변경
- 파일 열기 intent 변경
- 즐겨찾기 또는 최근 실행 저장 방식 변경
- targetSdk 또는 AndroidX/Compose 버전 변경

최소 회귀 세트:

1. `test assembleDebug lintDebug`
2. Android 13 권한 허용/거부 테스트
3. 앱 목록 조회 및 검색
4. 앱 실행 2개 이상
5. 파일 열기
6. 재부팅 후 알림 복구

## 9. 합격 판정

MVP 합격 조건:

- 빌드, 단위 테스트, lint가 모두 성공한다.
- Android 10에서 최초 실행 후 ongoing notification이 표시된다.
- Android 13에서 알림 권한 허용 후 ongoing notification이 표시된다.
- Android 13에서 알림 권한 거부 후에도 crash 없이 앱 목록을 사용할 수 있다.
- 알림 탭 시 앱 목록 화면이 열린다.
- 실행 가능한 설치 앱 목록이 앱 이름, 패키지명, 아이콘과 함께 표시된다.
- 검색으로 앱 목록을 필터링할 수 있다.
- 앱 항목 탭 시 해당 앱이 실행된다.
- 실행 실패 시 crash 없이 오류 메시지가 표시된다.
- 재부팅 후 알림이 다시 표시된다.
- `파일 열기` 액션이 제공된다.
- Foreground Service를 사용하지 않는다.
- `QUERY_ALL_PACKAGES` 권한을 사용하지 않는다.

## 10. 결함 기록 양식

결함 발견 시 아래 형식으로 기록한다.

```text
결함 ID:
발견일:
단말 모델:
Android 버전/API:
커스텀 런처/MDM 적용 여부:
앱 버전/APK:
재현 절차:
기대 결과:
실제 결과:
스크린샷/동영상:
ADB 로그:
우선순위:
비고:
```
