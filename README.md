# 고쟁이 공수1 복습 — 설치용 앱 (Android · iPad)

웹 앱과 같은 기능을 그대로 담은 설치용 앱입니다. 문제·해설 이미지는 앱 안에 들어 있어서 인터넷 없이도 동작해요.

| | 갤럭시탭 (Android) | 아이패드 |
|---|---|---|
| 펜으로만 필기, 손가락은 이동·확대 | ✓ | ✓ |
| 펜 버튼 지우개 | S펜 옆 버튼을 누른 채 문지르기 | — |
| 펜 ↔ 지우개 전환 | 펜 끝으로 같은 자리 두 번 톡톡 | 애플펜슬 옆면 더블탭, Pencil Pro 스퀴즈 |
| 기록 저장 | 이 기기 안 | 이 기기 안 |

기기 사이 기록 이동: 앱의 설정(톱니바퀴) → **기록 옮기기**에서 코드를 복사해 다른 기기의 같은 메뉴에 붙여 넣으세요. 웹 앱의 기록도 같은 방법으로 옮길 수 있어요.

---

## 갤럭시탭에 설치하기 (APK)

1. `GojaengiReview.apk` 파일을 갤럭시탭으로 옮깁니다 (카카오톡 나에게 보내기, 구글 드라이브, USB 등).
2. 내 파일 앱에서 APK를 누릅니다. "출처를 알 수 없는 앱" 안내가 나오면 그 앱(내 파일 등)에 **설치 허용**을 켭니다.
3. Play 프로텍트 경고가 나오면 **세부정보 → 무시하고 설치**를 누릅니다. 직접 만든 앱이라 나오는 안내예요.

업데이트할 때: 이 저장소의 APK는 빌드할 때마다 새 디버그 키로 서명돼요. 새 버전이 "앱이 설치되지 않음"으로 막히면, 먼저 앱의 설정 → 기록 옮기기에서 코드를 복사해 두고, 기존 앱을 지운 뒤 설치하고 코드를 붙여 넣으세요. (매번 같은 키로 서명하고 싶다면 저장소 Settings → Secrets and variables → Actions에 `KEYSTORE_BASE64`(키 파일을 base64로 바꾼 글자)와 `KEYSTORE_PASSWORD`를 넣으면 그 키로 서명돼요.)

S펜 팁: 펜 버튼을 누르는 순간 에어 커맨드 메뉴가 뜬다면, 설정 → 유용한 기능 → S펜에서 펜 버튼으로 에어 커맨드를 여는 옵션을 꺼 주세요.

---

## 아이패드에 설치하기 (Windows PC 사용)

아이패드 앱은 Mac에서만 빌드할 수 있어서, GitHub의 무료 Mac 빌드 서버로 ipa 파일을 만든 뒤 Windows의 Sideloadly로 설치합니다.

### 1) GitHub에서 ipa 만들기

1. github.com에 가입하고 **New repository**를 누릅니다. 이름은 자유, 반드시 **Private(비공개)** 로 만듭니다. 책의 문제·해설이 들어 있어서 공개하면 안 돼요.
2. 이 폴더 전체를 저장소에 커밋합니다. 아래 두 방법 중 하나를 쓰세요.
   - **GitHub Desktop / git (추천)**: 저장소를 내 PC에 Clone한 뒤, 이 폴더의 내용(숨김 폴더 `.github`, `.gitignore` 포함)을 그 안에 복사하고 Commit → Push 합니다.
     ```
     git clone https://github.com/<내 아이디>/<저장소 이름>.git
     cd <저장소 이름>
     (이 폴더의 내용을 여기에 복사)
     git add .
     git commit -m "고쟁이 공수1 복습 앱"
     git push
     ```
   - **웹 업로드**: 저장소 화면의 **uploading an existing file**로 끌어다 놓습니다. 한 번에 100개까지만 올라가니 `www/img` 폴더는 따로 한 번 더 올리세요. `.github` 폴더가 안 올라가면 **Add file → Create new file**에서 파일 이름 칸에 `.github/workflows/build.yml`을 입력하고 같은 파일 내용을 붙여 넣으세요.
3. 위쪽 **Actions** 탭 → 왼쪽 **앱 빌드 (APK + iPad ipa)** → **Run workflow**를 누릅니다. (업로드하면 자동으로 시작되기도 해요.)
4. 10분쯤 뒤 초록색 체크가 뜨면 실행 기록을 열고, 아래 **Artifacts**의 `GojaengiReview-ipad`를 내려받아 압축을 풀면 `GojaengiReview.ipa`가 나옵니다. (`GojaengiReview-android`에는 같은 APK가 들어 있어요.)

### 2) Sideloadly로 아이패드에 설치

1. Windows에 **Apple 기기**(또는 iTunes) 앱과 **Sideloadly**(sideloadly.io)를 설치합니다.
2. 아이패드를 USB로 연결하고 "이 컴퓨터를 신뢰" → 신뢰를 누릅니다.
3. Sideloadly에 `GojaengiReview.ipa`를 끌어다 놓고, Apple ID를 입력한 뒤 **Start**를 누릅니다. (무료 Apple ID로 됩니다.)
4. 아이패드에서
   - 설정 → 개인정보 보호 및 보안 → **개발자 모드**를 켜고 재시동합니다. (iPadOS 16 이상, 처음 한 번)
   - 설정 → 일반 → **VPN 및 기기 관리**에서 내 Apple ID를 눌러 **신뢰**합니다.
5. 무료 Apple ID로 설치한 앱은 **7일마다** 다시 설치해야 열립니다. Sideloadly로 같은 ipa를 다시 설치하면 되고, 앱 안의 기록과 필기는 그대로 남아요.

애플펜슬 더블탭 동작은 iPad 설정 → Apple Pencil의 더블탭 설정을 따릅니다. "사용 안 함"이면 전환되지 않아요.

---

## 폴더 구성

- `www/` — 문제·해설 화면 (`index.html` 한 파일에 화면·채점·필기 코드가 모두 있고, `img/`에 문제 `q번호.png`·해설 `s번호.png`)
- `android/` — Android 프로젝트 (Java, WebView). 서명 키는 저장소에 넣지 않아요.
- `ios/` — iPad 프로젝트 (Swift, WKWebView, XcodeGen). `project.yml`로 Xcode 프로젝트를 만듭니다.
- `.github/workflows/build.yml` — GitHub에서 APK와 ipa를 만드는 설정
