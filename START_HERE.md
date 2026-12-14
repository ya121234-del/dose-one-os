# DOSE ONE OS — 배포 준비 패키지
기존 v0.4 UI/읽기 전용 BLE를 보존. 실제 모터 제어 및 ESP32 OTA는 잠금/미구현 상태. 이 ZIP은 APK가 아니다.

## 최초 1회 (배포 담당자용)
1. GitHub에 공개 가능한 프로젝트 저장소를 만든다. 공개 저장소는 소스가 공개됨을 사용자가 승인한 경우만 사용한다. 비공개 자료 및 건강정보를 넣지 않는다. Pages 무료 사용 조건은 계정/저장소 설정에 따라 확인한다.
2. 이 폴더 내용을 루트에 올린다. `.github` 및 `.gitignore` 포함. `.secrets` 절대 업로드 금지.
3. 로컬의 안전한 환경에서 `bash release/create_keys.sh` 실행. APK 키 비밀번호를 직접 설정하고 키와 비밀번호를 안전하게 백업한다. 이미 기존 설치용 배포 키가 있다면 새 키를 만들지 말고 동일 키 사용.
4. GitHub Settings > Secrets and variables > Actions: secrets `APK_KEY_B64`(.secrets/app.b64 내용), `APK_PASSWORD`(키 비밀번호), `MANIFEST_KEY_B64`(.secrets/manifest.b64 내용), variable `DOSE_PUBLIC_KEY`(.secrets/public.b64 내용). 키를 채팅이나 공개 문서에 붙이지 않는다.
5. Settings > Pages > Source: GitHub Actions. Actions > Build and publish DOSE ONE lab > Run workflow. 첫 버전 code 9, name 0.5-lab. 다음부터 code를 반드시 증가시킨다. 과거 배포 버전을 재배포하지 않는다.
6. 성공한 deploy job의 page_url을 열고 Android에서 APK 다운로드 및 직접 설치 승인. 실제 URL을 확인하기 전까지 공개 완료 아님. 기존 앱이 다른 키로 설치됐다면 데이터 보존을 먼저 검토한다.
7. 다음 버전은 코드 수정 후 동일 저장소·키로 workflow 실행. 태블릿 설정 > 새 버전 확인. 자동 설치 없음. 새 버전 배포 전에 오프라인/서명·해시 오류/데이터 보존/설치 취소를 실제 기기에서 시험.

## 검증 범위 및 안전
현재 환경에는 Android SDK/Gradle 및 외부 네트워크 접근이 없어서 APK 빌드, GitHub 업로드, HTTPS 배포와 실제 설치는 하지 못했다. 기존 UI 파일은 변경하지 않았다. 서명 매니페스트 Java 단위 시험, 배포 스크립트 문법 및 가짜 APK 데이터로 패키징 시험만 수행. 자동 시작, 자동 업데이트 검색, 실제 모터 제어, 펌웨어 OTA, 실물 시험은 별도 개발 필요. GitHub Pages의 갱신 지연이나 부분 응답 시 검증이 실패하면 기존 앱 유지. 앱 서명키 분실 시 기존 설치의 정상 업데이트 불가. 실제 알약 복용용 사용 금지.
