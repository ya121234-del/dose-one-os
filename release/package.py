import os, pathlib, hashlib, shutil, subprocess, html
base=os.environ['DOSE_BASE_URL'].rstrip('/'); code=int(os.environ['DOSE_VERSION_CODE']); name=os.environ['DOSE_VERSION_NAME']
p=pathlib.Path('dist');p.mkdir(exist_ok=True); apk=p/f'dose-one-{code}.apk';shutil.copyfile(os.environ['SIGNED_APK'],apk)
manifest=p/'manifest';manifest.write_bytes(('DOSE-UPDATE-1\ncom.doseone.lab\n'+str(code)+'\n'+name+'\n'+base+'/'+apk.name+'\n'+hashlib.sha256(apk.read_bytes()).hexdigest()).encode())
subprocess.run(['openssl','dgst','-sha256','-sign',os.environ['MANIFEST_KEY_FILE'],'-out',str(p/'manifest.sig'),str(manifest)],check=True)
(p/'index.html').write_text(f'<!doctype html><html lang="ko"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>DOSE ONE</title><body style="background:#f5f2ed;color:#242820;font:18px system-ui;padding:8vw"><h1>dose one.</h1><p>개발 시험 버전 {html.escape(name)}</p><p>실제 배출 제어 잠금 · 모형 시험 전용</p><a href="{apk.name}">Android 설치 파일 받기</a><p>설치는 Android에서 직접 승인하세요.</p></body></html>',encoding='utf-8')
