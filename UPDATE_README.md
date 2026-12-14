# DOSE ONE OS v0.4 — Update Lab
기존 v0.3 UI/로컬 저장 키 및 읽기 전용 BLE 유지. 설정 > 새 버전 확인 추가. ESP32 펌웨어 OTA와 실제 모터 제어는 구현하지 않음.

## 배포 담당자
Android SDK35 / AGP8.7.3 / Gradle8.9 / JDK17. 이전 README 참고. UpdateConfig.java에 실제 HTTPS manifest URL과 RSA 공개키 SPKI DER base64를 설정한다. 배포 키는 별도 보관. 최초 APK 및 모든 업데이트는 동일한 앱 서명키 사용. 앱 ID com.doseone.lab 유지, versionCode 증가.
manifest는 UTF-8, LF 구분 정확히 6줄, 마지막 줄 뒤 개행 없음: DOSE-UPDATE-1 / com.doseone.lab / 정수 versionCode / 표시 버전 / 같은 HTTPS 호스트·포트 APK URL / 소문자 SHA256. manifest URL + .sig 에 RSA SHA256 서명 바이너리 배치. HTTP redirect 미허용.
예: openssl dgst -sha256 -sign release-private.pem -out manifest.sig manifest
실제 서버 및 키 미설정 상태에서는 업데이트 확인 버튼이 미설정 메시지를 표시. 확인은 사용자 버튼을 눌렀을 때만 수행, 자동 설치 없음. 다운로드는 서명된 manifest 및 SHA256, 패키지명·버전 검사 후 Android 설치 화면 사용자 승인. Android가 APK 서명 일치 확인. 설치 권한은 Android 설정에서 직접 허용. 앱 재설치/데이터 삭제 금지.

## 제한
실제 서버, 배포 키, APK 빌드 및 실물 시험 없음. 자동 업데이트 검색/백그라운드, 롤백, ESP32 OTA 미구현. BLE 시험 전용, 모터 연결하지 말 것. 기존 v0.3 README의 빌드 및 BLE 시험 조건 유지. 실제 배포 전 오프라인/잘못된 서명/잘못된 해시/설치 취소/기존 데이터 유지 검증 필요.
