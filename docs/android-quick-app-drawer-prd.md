# Android Quick App Drawer Product Plan

작성일: 2026-07-02

## 1. 제품 개요

### 1.1 제품명

임시 제품명: **Quick App Drawer**

산업용 러기드 모바일 컴퓨터에서 커스텀 런처 때문에 일반 홈 화면이나 파일 앱에 접근하기 어려운 상황을 해결하기 위한 경량 Android 유틸리티 앱이다.

### 1.2 핵심 컨셉

이 앱은 백그라운드에서 별도 작업을 계속 수행하는 서비스가 아니다. 대신 사용자가 언제든 상단 알림영역에서 앱 목록 화면을 호출할 수 있도록 **ongoing notification + PendingIntent** 구조를 사용한다.

앱이 foreground로 열리면 설치된 실행 가능 앱 목록을 보여주고, 사용자는 원하는 앱을 선택해 실행할 수 있다.

### 1.3 문제 상황

- 산업용 러기드 모바일 컴퓨터에 커스텀 런처가 적용되어 있다.
- 커스텀 런처 정책 때문에 일반 Android 홈 화면으로 나갈 수 없다.
- 파일 앱, 설정 앱, 진단 앱, 보조 업무 앱 등을 직접 열기 어렵다.
- 현장 사용자는 필요한 앱을 실행하기 위해 관리자나 개발자 지원을 받아야 하는 경우가 있다.

### 1.4 해결 방향

- 앱 설치 후 최초 실행 시 상단 알림영역에 고정 알림을 등록한다.
- 사용자가 알림을 탭하면 `MainActivity`가 foreground로 열린다.
- `MainActivity`는 실행 가능한 설치 앱 목록을 표시한다.
- 사용자가 앱을 선택하면 해당 앱의 launch intent를 실행한다.
- 재부팅 후에도 알림 진입점이 다시 등록된다.

## 2. 목표와 비목표

### 2.1 제품 목표

- 커스텀 런처 환경에서도 사용자가 필요한 앱을 빠르게 실행할 수 있게 한다.
- Android 10과 Android 13 러기드 단말에서 안정적으로 동작한다.
- Foreground Service 없이 구현하여 OS 제약, 배터리 영향, 유지보수 부담을 줄인다.
- 현장 사용자가 별도 학습 없이 사용할 수 있는 단순한 앱 목록 UI를 제공한다.
- 파일 앱 또는 파일 선택 기능으로 접근하는 경로를 제공한다.

### 2.2 비목표

- 완전한 홈 런처 대체 앱을 만들지 않는다.
- 시스템 권한이 필요한 MDM/Device Owner 기능은 MVP 범위에 포함하지 않는다.
- 앱 설치, 삭제, 강제 종료, 권한 변경 같은 앱 관리 기능은 제공하지 않는다.
- 루팅, ADB 의존, 제조사 전용 SDK 의존 기능은 기본 구현에 포함하지 않는다.
- 일반 소비자용 Play Store 배포 최적화는 우선순위가 아니다.

## 3. 대상 환경

### 3.1 대상 Android 버전

지원 대상 OS:

- Android 10, API 29
- Android 13, API 33

권장 앱 설정:

- `minSdk`: 29
- `targetSdk`: 33
- `compileSdk`: 개발 환경에서 사용 가능한 안정 버전 사용

### 3.2 주요 OS 차이

Android 10:

- 알림 표시를 위한 런타임 권한이 필요 없다.
- Android 11 이후의 package visibility 제약이 직접 적용되지 않는다.

Android 13:

- 알림 표시를 위해 `POST_NOTIFICATIONS` 런타임 권한이 필요하다.
- `PendingIntent` 생성 시 mutability flag를 명시해야 한다.
- `targetSdk` 30 이상이므로 package visibility 대응을 위해 manifest의 `<queries>` 선언이 필요하다.

## 4. 사용자 시나리오

### 4.1 최초 설정

1. 관리자가 앱을 설치한다.
2. 관리자가 앱을 최초 실행한다.
3. Android 13 기기에서는 앱이 알림 권한을 요청한다.
4. 권한이 허용되면 앱은 ongoing notification을 생성한다.
5. 사용자는 이후 상단 알림영역에서 Quick App Drawer를 열 수 있다.

### 4.2 앱 실행

1. 사용자가 상단 알림영역을 내린다.
2. `Quick App Drawer` 알림을 탭한다.
3. 앱 목록 화면이 열린다.
4. 사용자가 검색하거나 목록을 스크롤한다.
5. 원하는 앱을 탭한다.
6. 선택한 앱이 실행된다.

### 4.3 재부팅 후 사용

1. 단말이 재부팅된다.
2. 앱은 `BOOT_COMPLETED` broadcast를 수신한다.
3. 앱은 ongoing notification을 다시 등록한다.
4. 사용자는 별도 조작 없이 알림영역에서 앱을 다시 열 수 있다.

### 4.4 알림 권한 거부

1. Android 13에서 사용자가 알림 권한을 거부한다.
2. 앱은 메인 화면에 알림 권한이 필요하다는 상태를 표시한다.
3. 사용자는 버튼을 눌러 권한 요청 또는 앱 알림 설정 화면으로 이동할 수 있다.
4. 권한이 허용되기 전까지 상단 알림 진입점은 사용할 수 없다.

## 5. 기능 요구사항

### 5.1 Ongoing Notification

우선순위: P0

요구사항:

- 앱 최초 실행 시 ongoing notification을 생성한다.
- 알림은 사용자가 탭할 수 있어야 한다.
- 알림 탭 시 `MainActivity`를 연다.
- `PendingIntent.getActivity()`를 사용한다.
- `PendingIntent.FLAG_IMMUTABLE`을 사용한다.
- 알림 채널을 생성한다.
- 알림 채널 이름은 사용자에게 이해 가능한 이름이어야 한다.
- 알림 본문은 짧고 명확해야 한다.

권장 문구:

- 알림 제목: `Quick App Drawer`
- 알림 내용: `탭하여 앱 목록 열기`

구현 메모:

- Foreground Service는 사용하지 않는다.
- `NotificationCompat.Builder` 사용을 권장한다.
- 알림 ID는 고정 상수로 관리한다.
- 알림 권한이 없는 경우 알림 생성 시도 전에 권한 상태를 확인한다.

### 5.2 알림 권한 처리

우선순위: P0

요구사항:

- Android 13 이상에서 `POST_NOTIFICATIONS` 권한을 요청한다.
- Android 10에서는 권한 요청 UI를 표시하지 않는다.
- 권한 거부 상태에서도 앱 목록 화면 자체는 사용할 수 있어야 한다.
- 권한 거부 시 사용자가 다시 설정할 수 있는 경로를 제공한다.

수용 기준:

- Android 13 최초 실행 시 권한 요청이 표시된다.
- 권한 허용 후 ongoing notification이 표시된다.
- 권한 거부 후 앱이 crash 없이 동작한다.

### 5.3 앱 목록 조회

우선순위: P0

요구사항:

- 실행 가능한 앱만 목록에 표시한다.
- 기준 intent:
  - `Intent.ACTION_MAIN`
  - `Intent.CATEGORY_LAUNCHER`
- 앱 이름, 패키지명, 앱 아이콘을 표시한다.
- 앱 이름 기준 오름차순 정렬을 기본값으로 한다.
- 자기 자신도 목록에 표시될 수 있으나, 필요하면 설정에서 숨길 수 있도록 확장 가능하게 설계한다.

Manifest 요구사항:

```xml
<queries>
    <intent>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent>
</queries>
```

구현 메모:

- `PackageManager.queryIntentActivities()` 사용을 기본으로 한다.
- `QUERY_ALL_PACKAGES`는 MVP에서 사용하지 않는다.
- 앱 목록은 화면 진입 시 조회하고, pull-to-refresh 또는 refresh 버튼으로 갱신할 수 있게 한다.

### 5.4 앱 실행

우선순위: P0

요구사항:

- 사용자가 앱 항목을 탭하면 해당 앱을 실행한다.
- 실행 intent를 찾을 수 없거나 실행 실패하면 사용자에게 오류 메시지를 표시한다.
- 실행 후 Quick App Drawer는 back stack에 과도하게 남지 않도록 launch flag를 적절히 설정한다.

구현 메모:

- `PackageManager.getLaunchIntentForPackage(packageName)` 사용을 우선 검토한다.
- activity 단위 실행이 필요하면 `ResolveInfo`의 `activityInfo`로 explicit intent를 구성한다.
- 예외 처리는 `ActivityNotFoundException`과 일반 `Exception`을 모두 고려한다.

### 5.5 검색

우선순위: P1

요구사항:

- 앱 이름과 패키지명으로 검색할 수 있다.
- 검색어 입력 즉시 목록이 필터링된다.
- 검색어가 비어 있으면 전체 목록을 표시한다.

수용 기준:

- 대소문자 차이 없이 검색된다.
- 패키지명 일부로도 검색된다.

### 5.6 즐겨찾기

우선순위: P1

요구사항:

- 앱을 즐겨찾기로 지정할 수 있다.
- 즐겨찾기 앱은 목록 상단에 표시한다.
- 즐겨찾기 상태는 앱 재시작 후에도 유지된다.

구현 메모:

- MVP에서는 `SharedPreferences` 또는 Jetpack DataStore 중 하나를 사용한다.
- 단순성을 우선하면 `SharedPreferences`로 충분하다.

### 5.7 최근 실행 앱

우선순위: P2

요구사항:

- 사용자가 Quick App Drawer에서 실행한 앱을 최근 실행 목록에 기록한다.
- 최근 실행 앱은 최대 5개까지 유지한다.
- 중복 실행 시 최신 위치로 이동한다.

### 5.8 파일 앱 접근

우선순위: P1

요구사항:

- 앱 목록에 파일 앱이 보이면 일반 앱처럼 실행할 수 있어야 한다.
- 추가로 `파일 열기` 액션을 제공한다.
- `파일 열기`는 Android 표준 파일 선택 intent를 사용한다.

권장 intent:

- `Intent.ACTION_OPEN_DOCUMENT`
- `Intent.CATEGORY_OPENABLE`
- MIME type: `*/*`

주의사항:

- 기기 제조사, 커스텀 런처, MDM 정책에 따라 기본 파일 앱이 숨겨져 있을 수 있다.
- 파일 앱 패키지명을 하드코딩하지 않는다.
- 표준 intent가 처리되지 않는 경우 오류 메시지를 표시한다.

### 5.9 부팅 후 알림 복구

우선순위: P0

요구사항:

- `RECEIVE_BOOT_COMPLETED` 권한을 선언한다.
- `BOOT_COMPLETED` receiver를 구현한다.
- 재부팅 후 알림 권한이 있는 경우 ongoing notification을 다시 등록한다.
- Android 13에서 알림 권한이 없는 경우 조용히 실패하고 crash가 없어야 한다.

Manifest 요구사항:

```xml
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

<receiver
    android:name=".BootCompletedReceiver"
    android:enabled="true"
    android:exported="false">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
    </intent-filter>
</receiver>
```

## 6. UI/UX 요구사항

### 6.1 화면 구성

메인 화면은 도구형 앱답게 단순하고 빠르게 사용 가능해야 한다.

권장 구성:

- 상단 앱 바
  - 제목: `Quick App Drawer`
  - refresh 버튼
  - 설정 버튼, 선택사항
- 검색 입력 영역
- 즐겨찾기 섹션, 즐겨찾기가 있을 때만 표시
- 앱 목록
  - 아이콘
  - 앱 이름
  - 패키지명
- 하단 또는 상단 보조 액션
  - `파일 열기`

### 6.2 사용성 원칙

- 현장 작업자가 장갑을 낀 상태에서도 누르기 쉽도록 row 높이를 충분히 확보한다.
- 앱 항목 터치 영역은 최소 48dp 이상으로 한다.
- 검색 입력창은 화면 진입 직후 바로 보이도록 한다.
- 앱 이름을 우선 표시하고 패키지명은 보조 정보로 작게 표시한다.
- 네트워크 연결 없이 모든 핵심 기능이 동작해야 한다.

### 6.3 오류 메시지

권장 메시지:

- 앱 실행 실패: `앱을 실행할 수 없습니다.`
- 파일 선택 앱 없음: `파일을 열 수 있는 앱을 찾을 수 없습니다.`
- 알림 권한 없음: `알림 권한이 꺼져 있어 상단바 바로가기를 표시할 수 없습니다.`

## 7. 기술 설계

### 7.1 권장 기술 스택

- Language: Kotlin
- UI: Jetpack Compose
- Minimum SDK: 29
- Target SDK: 33
- Build system: Gradle
- Architecture: 단순 MVVM 또는 단순 state holder 구조

### 7.2 권장 패키지 구조

```text
app/src/main/java/{package}/
  MainActivity.kt
  AppDrawerApplication.kt
  data/
    InstalledApp.kt
    AppRepository.kt
    FavoritesStore.kt
    RecentAppsStore.kt
  notification/
    AppNotificationManager.kt
    BootCompletedReceiver.kt
  ui/
    AppDrawerScreen.kt
    AppRow.kt
    PermissionNotice.kt
  launcher/
    AppLauncher.kt
    FileOpenLauncher.kt
```

### 7.3 주요 컴포넌트

`MainActivity`:

- 알림 권한 요청을 처리한다.
- 앱 목록 화면을 표시한다.
- 앱 시작 시 notification 등록을 시도한다.

`AppNotificationManager`:

- 알림 채널을 생성한다.
- ongoing notification을 생성/갱신한다.
- 알림 권한 상태를 확인한다.

`BootCompletedReceiver`:

- 부팅 완료 후 notification 등록을 시도한다.
- 무거운 작업을 수행하지 않는다.

`AppRepository`:

- `PackageManager`에서 실행 가능 앱 목록을 조회한다.
- 앱 이름, 패키지명, 아이콘 정보를 `InstalledApp` 모델로 변환한다.
- 정렬과 기본 필터링을 담당한다.

`AppLauncher`:

- 선택한 패키지를 실행한다.
- 실행 실패를 결과 타입으로 반환한다.

`FavoritesStore`:

- 즐겨찾기 패키지명 set을 저장하고 불러온다.

### 7.4 데이터 모델

```kotlin
data class InstalledApp(
    val label: String,
    val packageName: String,
    val activityName: String?,
    val icon: Drawable?
)
```

Compose UI에서는 `Drawable`을 직접 다루기보다 필요한 경우 image bitmap 변환 helper를 둔다.

## 8. Android Manifest 초안

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

    <queries>
        <intent>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent>
        <intent>
            <action android:name="android.intent.action.OPEN_DOCUMENT" />
            <category android:name="android.intent.category.OPENABLE" />
            <data android:mimeType="*/*" />
        </intent>
    </queries>

    <application
        android:allowBackup="false"
        android:label="Quick App Drawer"
        android:supportsRtl="true"
        android:theme="@style/Theme.QuickAppDrawer">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <receiver
            android:name=".notification.BootCompletedReceiver"
            android:enabled="true"
            android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
            </intent-filter>
        </receiver>

    </application>
</manifest>
```

## 9. 보안과 정책

### 9.1 권한 최소화

MVP 필수 권한:

- `POST_NOTIFICATIONS`
- `RECEIVE_BOOT_COMPLETED`

MVP에서 사용하지 않을 권한:

- `QUERY_ALL_PACKAGES`
- 저장소 전체 접근 권한
- 접근성 서비스 권한
- overlay 권한
- device admin 권한

### 9.2 개인정보

- 앱 목록은 기기 내부에서만 사용한다.
- 서버 전송 기능은 없다.
- 로그에 전체 앱 목록을 남기지 않는다.

### 9.3 배포 정책

- 산업용 단말 내부 배포 또는 MDM 배포를 우선 가정한다.
- Play Store 배포가 필요해지면 package visibility와 권한 사용 사유를 별도 검토한다.

## 10. 테스트 계획

### 10.1 단위 테스트

- 앱 목록 정렬 로직
- 검색 필터링 로직
- 즐겨찾기 정렬 로직
- 최근 실행 목록 중복 제거 로직

### 10.2 수동 테스트

Android 10 단말:

- 최초 실행 시 알림이 표시된다.
- 알림 탭 시 앱 목록 화면이 열린다.
- 앱 목록이 표시된다.
- 앱 선택 시 해당 앱이 실행된다.
- 재부팅 후 알림이 복구된다.

Android 13 단말:

- 최초 실행 시 알림 권한 요청이 표시된다.
- 권한 허용 시 알림이 표시된다.
- 권한 거부 시 crash 없이 안내가 표시된다.
- 권한 허용 후 알림 탭으로 앱을 열 수 있다.
- 재부팅 후 알림이 복구된다.

파일 열기:

- `파일 열기` 버튼으로 파일 선택 UI가 열린다.
- 처리 가능한 파일 앱이 없으면 오류 메시지가 표시된다.

### 10.3 현장 테스트

- 실제 커스텀 런처 적용 상태에서 알림영역 접근 가능 여부 확인
- 커스텀 런처가 외부 앱 실행 intent를 차단하는지 확인
- 장비 재부팅 후 알림 복구 확인
- 스캐너/업무 앱 등 주요 현장 앱 실행 확인
- 장갑 착용 상태에서 터치 조작성 확인

## 11. 수용 기준

제품 MVP는 다음 조건을 모두 만족하면 완료로 본다.

- Android 10에서 앱 설치 후 ongoing notification이 표시된다.
- Android 13에서 알림 권한 허용 후 ongoing notification이 표시된다.
- 알림을 탭하면 앱 목록 화면이 열린다.
- 실행 가능한 설치 앱 목록이 앱 이름, 패키지명, 아이콘과 함께 표시된다.
- 검색으로 앱 목록을 필터링할 수 있다.
- 앱 항목을 탭하면 해당 앱이 실행된다.
- 실행 실패 시 앱이 crash되지 않고 오류 메시지를 표시한다.
- 재부팅 후 알림이 다시 표시된다.
- `파일 열기` 액션이 제공된다.
- Foreground Service를 사용하지 않는다.
- `QUERY_ALL_PACKAGES` 권한을 사용하지 않는다.

## 12. Codex 개발 지시문

이후 Codex에 다음 목표를 부여한다.

> 이 기획서를 바탕으로 Android 앱 제품을 완성하라. Kotlin과 Jetpack Compose를 사용하고, Android 10(API 29)과 Android 13(API 33)을 지원하라. 핵심 구조는 foreground service가 아니라 ongoing notification + PendingIntent이다. 알림에서 MainActivity를 열고, MainActivity에서 실행 가능한 설치 앱 목록을 검색/표시/실행할 수 있게 하라. Android 13 알림 권한, package visibility queries, 부팅 후 알림 복구, 파일 열기 액션, 기본 오류 처리를 포함하라. MVP 수용 기준을 만족할 때까지 구현하고 빌드/테스트 결과를 보고하라.

## 13. 구현 우선순위

1. Android 프로젝트 생성
2. `minSdk 29`, `targetSdk 33` 설정
3. Compose 기반 `MainActivity` 생성
4. notification channel과 ongoing notification 구현
5. Android 13 `POST_NOTIFICATIONS` 권한 처리
6. launchable app query 구현
7. 앱 목록 UI 구현
8. 앱 실행 구현
9. 검색 구현
10. 부팅 후 알림 복구 구현
11. 파일 열기 액션 구현
12. 즐겨찾기 구현
13. 최근 실행 앱 구현
14. Android 10/13 수동 테스트

## 14. 참고 문서

- Android Foreground services overview: https://developer.android.com/develop/background-work/services/fgs
- Android notification runtime permission: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Android package visibility: https://developer.android.com/training/package-visibility
- Android background activity launch and PendingIntent behavior: https://developer.android.com/guide/components/activities/secure-bal
