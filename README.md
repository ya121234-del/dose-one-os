# DOSE ONE OS 0.3 BLE Lab
기존 v2 HTML UI를 유지한 Android 소스와 ESP32 읽기 전용 시험 코드. 실제 모터 제어, 복용량 전송, OTA 없음. 인증되지 않은 BLE 시험 장치에 읽기만 수행하며 기기 신원 검증은 아님.
## 빌드 담당자용
Android Studio / JDK17 / SDK35 / Gradle 8.9 / AGP8.7.3. Gradle wrapper 미포함. 프로젝트 루트를 열어 Sync 후 Build APK. 기존 P6의 HTTP 제어 코드는 사용하지 않음. ESP32 스케치는 Arduino ESP32 3.x legacy BLE API 기준, ESP32 Dev Module 선택. 모터·PCA9685·외부전원 모두 분리하고 USB만 연결하여 업로드. 기존 모터용 스케치를 덮어쓰므로 원본 보관.
## 시험
1. APK 설치 후 Bluetooth 켜기, 권한 허용 (Android 11 이하 위치 권한/위치 설정이 필요할 수 있음).
2. ESP32 USB 전원 공급. 상태가 BLE 시험 연결 · 제어 잠금으로 표시되는지 확인.
3. USB 분리 후 끊김 표시 확인. 다시 연결 후 앱이 열린 상태에서 자동 재검색 및 읽기 확인.
4. 가상 시험 버튼은 실제 BLE 명령을 보내지 않는지 확인.
5. Wi-Fi/핫스팟 동시 연결 확인. 온라인 업데이트는 아직 없음.
## 검증 범위
JS 구문 및 UUID/상태 문자열 일치 정적 검사만. Android SDK/Gradle/Arduino CLI 부재로 APK와 펌웨어 컴파일 및 실물 검증 미실시. 앱을 닫으면 연결 종료. 첫 검색 대상이 같은 UUID를 가진 시험 장치이므로 실제 기기 제어 전 인증 및 사용자 선택 필요. 권한 거부 후 Android 설정에서 권한 허용 필요. 자동 재검색은 앱 전면 실행 중에만 동작하도록 작성.

## 배포본 0.6.1-tablet-lab (versionCode 11)
- 설치 페이지: https://ya121234-del.github.io/dose-one-os/ · APK: https://ya121234-del.github.io/dose-one-os/dose-one-11.apk
- 0.6.1 변경: 앱 전체(대기 화면·홈·복용·루틴·카트리지·기록·설정·입력 폼·배지·목록·버튼)를 딥 차콜(`#0e0d0c`) + 웜 앰버/테라코타 앰비언트 글래스 UI로 전면 리디자인. Pretendard 가변 폰트(`assets/fonts/PretendardVariable.woff2`)를 내장해 오프라인에서도 서체가 유지됩니다. 기능·저장 키(`dose-one-preview-v1`)·Android JS 브릿지·물리 배출 잠금 / 읽기 전용 BLE 프로토콜은 0.6과 동일합니다.
- APK 크기 2,077,407 B (내장 폰트 2,057,688 B 포함).

## 배포본 0.6-tablet-lab (versionCode 10)
- 설치 페이지: https://ya121234-del.github.io/dose-one-os/ · APK: https://ya121234-del.github.io/dose-one-os/dose-one-10.apk
- 0.6 변경: 크림/올리브 패널 UI, 전용 런처(HOME/DEFAULT intent-filter), 전체화면(immersive), 8인치 태블릿 뷰포트, 설정 화면에서 기본 홈 앱·Wi-Fi/핫스팟·Bluetooth·기기 재검색·온라인 업데이트·Android 시스템 설정 이동. 부팅 자동 실행은 `BOOT_COMPLETED` 리시버 없이 기본 홈 앱 지정에만 의존합니다.

## 배포본 0.5-lab (versionCode 9)
- APK: https://ya121234-del.github.io/dose-one-os/dose-one-9.apk (이전 버전, `docs/`·`gh-pages`에 보관)
- 업데이트 manifest: https://ya121234-del.github.io/dose-one-os/manifest (서명: `manifest.sig`, RSA-3072 / SHA-256)
- 배포 파일은 `gh-pages` 브랜치(사이트 루트)와 `main`의 `docs/`에 있습니다. 앱 서명키와 매니페스트 개인키는 저장소에 두지 않습니다(배포 담당자 보관).
- 빌드: JDK17 · SDK 35 · build-tools 35.0.0 · Gradle 8.9 · AGP 8.7.3 으로 `release/prepare.py` → `assembleRelease` → `zipalign`/`apksigner` → `release/package.py` 순서로 만들었습니다. `targetSdk 32`는 의도된 값이며, 릴리스 lint의 ExpiredTargetSdkVersion 중단만 `lint { checkReleaseBuilds false; abortOnError false }`로 껐습니다.
- GitHub Actions 자동화를 쓰려면 `release/release.yml.example`을 `.github/workflows/release.yml`로 옮기고 저장소 secrets(`APK_KEY_B64`, `APK_PASSWORD`, `MANIFEST_KEY_B64`)와 variable(`DOSE_PUBLIC_KEY`)를 등록해야 합니다.
