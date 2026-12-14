import os,re,base64,pathlib,urllib.parse
root=pathlib.Path(__file__).resolve().parents[1]
url=os.environ['DOSE_BASE_URL'].rstrip('/')
u=urllib.parse.urlsplit(url)
assert u.scheme=='https' and u.hostname and not u.username and not u.query and not u.fragment and re.fullmatch(r'https://[A-Za-z0-9.-]+(?:/[A-Za-z0-9._/-]*)?',url)
key=os.environ['DOSE_PUBLIC_KEY'].strip(); base64.b64decode(key,validate=True)
code=int(os.environ['DOSE_VERSION_CODE']); name=os.environ['DOSE_VERSION_NAME']; assert code>=9 and re.fullmatch(r'[A-Za-z0-9. _-]{1,40}',name)
p=root/'app/build.gradle'; s=p.read_text(); s=re.sub(r'versionCode \d+;',f'versionCode {code};',s); s=re.sub(r"versionName '[^']+'",f"versionName '{name}'",s);p.write_text(s)
p=root/'app/src/main/java/com/doseone/lab/UpdateConfig.java';p.write_text('package com.doseone.lab;\nfinal class UpdateConfig {\n static final String MANIFEST_URL="'+url+'/manifest";\n static final String PUBLIC_KEY="'+key+'";\n static final int CURRENT='+str(code)+';\n}\n')
