import os, pathlib, hashlib, shutil, subprocess, html
base=os.environ['DOSE_BASE_URL'].rstrip('/'); code=int(os.environ['DOSE_VERSION_CODE']); name=os.environ['DOSE_VERSION_NAME']
p=pathlib.Path('dist');p.mkdir(exist_ok=True); apk=p/f'dose-one-{code}.apk';shutil.copyfile(os.environ['SIGNED_APK'],apk)
manifest=p/'manifest';manifest.write_bytes(('DOSE-UPDATE-1\ncom.doseone.lab\n'+str(code)+'\n'+name+'\n'+base+'/'+apk.name+'\n'+hashlib.sha256(apk.read_bytes()).hexdigest()).encode())
subprocess.run(['openssl','dgst','-sha256','-sign',os.environ['MANIFEST_KEY_FILE'],'-out',str(p/'manifest.sig'),str(manifest)],check=True)
page=f'''<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="theme-color" content="#0e0d0c">
<title>DOSE ONE · {html.escape(name)}</title>
<style>
*{{box-sizing:border-box}}
html,body{{margin:0;min-height:100%}}
body{{
  font-family:'Pretendard',system-ui,-apple-system,'Apple SD Gothic Neo','Noto Sans KR',sans-serif;
  background:#0e0d0c;color:#f4efe7;letter-spacing:-.01em;
  min-height:100vh;display:flex;align-items:center;justify-content:center;padding:6vh 5vw;
  background-image:
    radial-gradient(58% 48% at 12% 0%, rgba(255,176,108,.20), transparent 70%),
    radial-gradient(54% 46% at 96% 12%, rgba(214,102,66,.16), transparent 72%),
    radial-gradient(62% 56% at 76% 102%, rgba(242,121,95,.12), transparent 70%);
}}
.card{{
  width:100%;max-width:560px;padding:clamp(24px,5vw,44px);
  border-radius:24px;border:1px solid rgba(255,255,255,.11);
  background:linear-gradient(155deg,rgba(255,255,255,.075),rgba(255,255,255,.032) 56%,rgba(255,255,255,.018));
  box-shadow:inset 0 1px 0 rgba(255,255,255,.07);
}}
.brand{{display:flex;align-items:center;gap:9px;font-size:12px;font-weight:600;letter-spacing:.34em;text-transform:uppercase;color:#f4efe7}}
.mark{{width:8px;height:8px;border-radius:50%;background:radial-gradient(circle at 34% 28%,#ffe0bb,#eb8f52 68%,#9e4526);box-shadow:0 0 12px rgba(242,178,121,.55)}}
.eyebrow{{margin:clamp(20px,5vh,34px) 0 10px;font-size:10px;font-weight:600;letter-spacing:.3em;color:#f2b279;text-transform:uppercase}}
h1{{margin:0;font-size:clamp(26px,6vw,38px);font-weight:600;letter-spacing:-.03em;line-height:1.15}}
.version{{margin:8px 0 0;color:rgba(244,239,231,.6);font-size:14px;font-variant-numeric:tabular-nums}}
.rule{{height:1px;margin:clamp(20px,4vh,30px) 0;background:linear-gradient(90deg,rgba(242,178,121,.5),rgba(255,255,255,.06) 60%,transparent)}}
p{{margin:0 0 10px;color:rgba(244,239,231,.6);font-size:13.5px;line-height:1.6}}
.note{{
  margin:0 0 22px;padding:11px 13px;border-radius:12px;
  background:rgba(242,121,95,.08);border:1px solid rgba(242,121,95,.2);
  color:#f7c6b6;font-size:13px;font-weight:600;
}}
a.download{{
  display:block;text-align:center;text-decoration:none;
  padding:14px 18px;border-radius:14px;background:#f5f2ed;color:#16130f;
  font-size:15px;font-weight:600;
}}
a.download:active{{background:#e9e4da}}
.foot{{margin:14px 0 0;font-size:11.5px;color:rgba(244,239,231,.36);line-height:1.6}}
</style>
</head>
<body>
<main class="card">
  <div class="brand"><i class="mark"></i><span>DOSE ONE</span></div>
  <div class="eyebrow">Developer build</div>
  <h1>개발 시험 버전</h1>
  <p class="version">{html.escape(name)} · versionCode {code}</p>
  <div class="rule"></div>
  <p class="note">실제 배출 제어 잠금 · 모형 시험 전용</p>
  <a class="download" href="{apk.name}">Android 설치 파일 받기</a>
  <p class="foot">설치는 Android에서 직접 승인하세요. 기존 앱과 서명 키가 다르면 먼저 데이터 보존을 확인해야 합니다. 실제 알약 복용용으로 사용하지 않습니다.</p>
</main>
</body>
</html>
'''
(p/'index.html').write_text(page,encoding='utf-8')
