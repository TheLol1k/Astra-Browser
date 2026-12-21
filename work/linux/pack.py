import io,os,tarfile,struct,zipfile,subprocess,sys,shutil,re
from pathlib import Path
out=Path('../../outputs')
def squash(name,writer):
 target=name+".tar"
 with tarfile.open(target,mode="w",format=tarfile.GNU_FORMAT) as tar:writer(tar)
 Path(name+".sq").unlink(missing_ok=True)
 p=subprocess.Popen(['usr/bin/sqfstar.exe','-quiet','-no-progress','-no-xattrs','-processors','4','-comp','zstd','-Xcompression-level','6','-b','256K','-all-root',name+'.sq'],stdin=open(target,'rb'))

 if p.wait():raise RuntimeError('squashfs')
def put(t,name,data,mode=0o644):
 if isinstance(data,str):data=data.replace('\r','').encode()
 info=tarfile.TarInfo(name);info.mode=mode;info.size=len(data);info.mtime=1780000000
 t.addfile(info,io.BytesIO(data))
def omni(raw,ui):
 cd=struct.unpack_from('<I',raw,len(raw)-10)[0]
 if raw[4:8]==b'PK\x01\x02':
  raw=raw[:-22]+raw[4:4+cd]+raw[-22:-6]+struct.pack('<I',len(raw)-22)+raw[-2:]
 data=io.BytesIO()
 with zipfile.ZipFile(io.BytesIO(raw)) as z,zipfile.ZipFile(data,'w',zipfile.ZIP_DEFLATED,compresslevel=2) as dst:
  for path in z.namelist():dst.writestr(path,z.read(path))
  for f in ui.glob('Astra*Child.sys.mjs'):dst.writestr('modules/'+f.name,f.read_bytes())
 return data.getvalue()
def firefox(t,ui):
 cfg=(ui/'engine/astra.cfg').read_text(encoding='utf-8-sig').replace('Services.dirsvc.get("GreD",Ci.nsIFile).parent','Services.dirsvc.get("ProfD",Ci.nsIFile).parent').replace('.append("start.html");','.appendRelativePath("home/start.html");')
 cfg=cfg.replace('AboutNewTab.newTabURL=Services.io.newFileURI(file).spec;','AboutNewTab.newTabURL=Services.io.newFileURI(file).spec;\n  Services.prefs.setStringPref("browser.startup.homepage",AboutNewTab.newTabURL);')
 put(t,'firefox/astra.cfg',cfg)
 put(t,'firefox/defaults/pref/astra.js',(ui/'engine/defaults/pref/astra.js').read_bytes())
 put(t,'firefox/distribution/policies.json','{"policies":{"DisableAppUpdate":true,"DontCheckDefaultBrowser":true}}')
 for f in ['user.js','userChrome.css']:put(t,'ui/'+f,(ui/f).read_bytes())
 with tarfile.open('firefox.tar.xz','r|xz') as src:
  for f in src:
   if f.isdir():continue
   if f.name=='firefox/browser/omni.ja':put(t,f.name,omni(src.extractfile(f).read(),ui))
   else:t.addfile(f,src.extractfile(f) if f.isfile() else None)
def lite(t,ui):
 code=(ui/'lite.py').read_text(encoding='utf-8-sig').replace('ROOT/"start.html"','Path(os.environ["ASTRA_LITE_HOME"])/"start.html"')
 put(t,'ui/lite.py',code)
 put(t,'ui/memory.py',(ui/'memory.py').read_bytes())
 put(t,'ui/adblock.py',(ui/'adblock.py').read_bytes())
 with tarfile.open('python.tar.gz','r|gz') as src:
  for f in src:
   if f.isdir() or not (f.name.startswith(('python/lib/','python/licenses/')) or f.name=='python/bin/python3.12') or '/site-packages/' in f.name or '/__pycache__/' in f.name:continue
   t.addfile(f,src.extractfile(f) if f.isfile() else None)
 seen=set()
 for file in ['PySide6_Essentials','PySide6_Addons','PySide6_Pdf','PySide6_WebEngine','shiboken6']:
  with zipfile.ZipFile(file+'.zip') as z:
   for n in z.namelist():
    if n in seen or n.endswith('/'):continue
    if n.startswith('PySide6/Qt/translations/') and not n.endswith(('/ru.pak','/en-US.pak','/qtbase_ru.qm')):continue
    if n.startswith('PySide6/Qt/lib/') and not re.search(r'/lib(icu|Qt6(Core|DBus|Gui|Widgets|Network|Qml|Quick|WebEngine|WebChannel|OpenGL|Pdf|Wayland|PrintSupport|Positioning|Svg|Xcb|Xml|ShaderTools|Concurrent|Sql|Core5Compat|Labs))',n):continue
    if n.startswith('PySide6/Qt/plugins/') and not re.search(r'/plugins/(platforms|platforminputcontexts|platformthemes|wayland[^/]*|xcbglintegrations|imageformats|iconengines|tls|networkinformation|egldeviceintegrations|platformgraphicsbuffers)/',n):continue
    if not (n.startswith(('PySide6/Qt/lib/','PySide6/Qt/resources/','PySide6/Qt/translations/','PySide6/Qt/plugins/','shiboken6/','PySide6/libpyside6')) or n.endswith(('QtWebEngineProcess','.py')) or '/licenses/' in n or re.fullmatch(r'PySide6/Qt(Core|Gui|Widgets|Network|WebEngineCore|WebEngineWidgets|WebChannel|Positioning|PrintSupport|OpenGL|Quick|Qml|WebEngineQuick|Svg)\.abi3\.so',n)):continue
    seen.add(n)
    put(t,'packages/'+n,z.read(n),0o755 if n.endswith('QtWebEngineProcess') else 0o644)
def build(ver):
 name='Astra-'+ver+'-x86_64'
 ui=out/('Astra' if ver=='Browser' else 'Astra-Lite')
 def writer(t):
  tag='astra-'+ver.lower()
  put(t,'AppRun',Path('common').read_text().replace('EDITION',ver.lower())+Path(ver.lower()).read_text(),0o755)
  put(t,tag+'.desktop',f'[Desktop Entry]\nType=Application\nName=Astra {ver}\nExec=AppRun %u\nIcon={tag}\nCategories=Network;WebBrowser;\nMimeType=text/html;x-scheme-handler/http;x-scheme-handler/https;\nTerminal=false\n')
  put(t,tag+'.svg',(ui/'astra.svg').read_bytes())
  ico=(ui/'Astra.ico').read_bytes()
  size,pos=max([struct.unpack_from('<II',ico,14+16*i) for i in range(struct.unpack_from('<H',ico,4)[0])])
  assert ico[pos:pos+4]==b'\x89PNG'
  put(t,'.DirIcon',ico[pos:pos+size]);put(t,tag+'.png',ico[pos:pos+size])
  for f in ['start.html','appearance.js','appearance.css','astra.svg','Astra.ico']:put(t,'ui/'+f,(ui/f).read_bytes())
  put(t,'ui/region.js','/* Intl */')
  (firefox if ver=='Browser' else lite)(t,ui)
 squash(name,writer)
 with (out/(name+'.AppImage')).open('wb') as dst:
  for f in ['runtime',name+'.sq']:
   with open(f,'rb') as src:shutil.copyfileobj(src,dst)
 print('OK',name)
if __name__=='__main__':
 for ver in sys.argv[1:]:build(ver)

