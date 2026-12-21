from pack import *
import hashlib
for edition in ('Browser','Lite'):
 tag='Astra-'+edition+'-x86_64'
 f=out/(tag+'.AppImage')
 digest=hashlib.sha256(f.read_bytes()).hexdigest()
 desc=('Внутри Firefox 162.0.2 для Linux x86_64 с настройками Astra, собственным интерфейсом и модулями. Устанавливать системный Firefox не нужно. Оформление системных окон может отличаться от Windows.\nИсходники Firefox и лицензия MPL 2.0\nhttps://archive.mozilla.org/pub/firefox/releases/162.0.2/source/\nhttps://www.mozilla.org/MPL/2.0/\nДополнительные лицензии доступны через about:license. Модули и настройки Astra находятся внутри образа в firefox/astra.cfg, firefox/browser/omni.ja и ui/.' if edition=='Browser' else 'Внутри Python 3.12.16 и PySide6 6.12.1 с Qt WebEngine. Установка через pip не требуется. Расширения Manifest V3 поддерживаются частично. Для совместимости с разными видеодрайверами можно запустить с QT_QUICK_BACKEND=software QTWEBENGINE_CHROMIUM_FLAGS=--disable-gpu. Лицензии компонентов включены в python/licenses и packages/*.dist-info/licenses.\nhttps://doc.qt.io/qt-6/qtwebengine-licensing.html\nhttps://download.qt.io/official_releases/QtForPython/\nhttps://github.com/astral-sh/python-build-standalone/')
 text=f"""Astra {edition} · Linux x86_64 · экспериментальная сборка
Распакуйте архив в домашний каталог Linux, например ~/Applications, на раздел с разрешённым выполнением файлов. Откройте терминал в папке с AppImage. Запускайте от обычного пользователя.

chmod +x {f.name}
./{f.name}

Если монтирование через FUSE недоступно, запустите с временной распаковкой
./{f.name} --appimage-extract-and-run

Профиль хранится в ${{XDG_DATA_HOME:-$HOME/.local/share}}/astra-{edition.lower()}/Profile. Windows-профиль не импортируется. Для обновления закройте браузер и замените файл AppImage новой сборкой. Автоматического обновления образа нет.
Нужен современный графический Linux с glibc и стандартными системными библиотеками рабочего стола, шрифтами, GTK 3, NSS, ALSA, X11/XWayland или Wayland. Минимальный Arch без графической среды не подходит.
Если появились ошибки, сохраните вывод терминала
./{f.name} > astra-{edition.lower()}.log 2>&1
Не публикуйте журнал с личными данными.

{desc}
Загрузчик AppImage https://github.com/AppImage/type2-runtime
"""
 archive=out/('Astra-'+edition+'-Linux-x86_64.tar.gz')
 with tarfile.open(archive,'w:gz',compresslevel=1) as t:
  put(t,tag+'/'+f.name,f.read_bytes(),0o755)
  put(t,tag+'/README.txt',text)
  put(t,tag+'/SHA256SUMS',digest+'  '+f.name+'\n')
 with tarfile.open(archive) as t:
  item=t.getmember(tag+'/'+f.name)
  assert item.mode==0o755 and hashlib.sha256(t.extractfile(item).read()).hexdigest()==digest
 print(archive,archive.stat().st_size)
