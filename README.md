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
