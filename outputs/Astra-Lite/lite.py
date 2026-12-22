import os, sys, json, traceback, time
from pathlib import Path
from urllib.parse import quote_plus
ROOT = Path(__file__).resolve().parent
DATA = Path(sys.argv[1]).resolve()
TEST = sys.argv[2:] == ["--smoke"]
DATA.mkdir(parents=True,exist_ok=True)

def failure(*args):
    (DATA/"error.log").write_text("".join(traceback.format_exception(*args)),encoding="utf-8")
    if TEST: os._exit(2)
sys.excepthook=failure
sys.path.insert(0,str(ROOT))
import memory
import adblock
import shiboken6

# The Windows GPU process runs in-process in Qt WebEngine. Select software
# rendering before importing Qt or creating the Chromium profile.
if sys.platform=="win32":
    os.environ["QT_QUICK_BACKEND"]="software"
    os.environ["QTWEBENGINE_CHROMIUM_FLAGS"]=(os.environ.get("QTWEBENGINE_CHROMIUM_FLAGS","")+" --disable-gpu").strip()
from PySide6.QtCore import QSize, Qt, QUrl, QTimer, QLockFile, QStandardPaths
from PySide6.QtGui import QPixmap, QIcon, QShortcut, QKeySequence, QColor
from PySide6.QtWidgets import (QApplication,QMainWindow,QWidget,QLineEdit,QTabWidget,
    QVBoxLayout,QHBoxLayout,QToolButton,QMenu,QMessageBox,QFileDialog,QStyle)
from PySide6.QtWebEngineWidgets import QWebEngineView
from PySide6.QtWebEngineCore import QWebEngineScript,QWebEnginePage,QWebEngineProfile,QWebEngineSettings
app=QApplication(["Astra Lite"])
app.setApplicationName("Astra Lite")
app.setWindowIcon(QIcon(str(ROOT/"Astra.ico")))
lock=QLockFile(str(DATA/"session.lock"))
if not lock.tryLock(0):
    QMessageBox.information(None,"Astra Lite","Этот профиль уже открыт.")
    sys.exit(0)
HOME=QUrl.fromLocalFile(str(ROOT/"start.html"))
def home(url):
    return url.isLocalFile() and url.toLocalFile()==str(ROOT/"start.html").replace(chr(92),"/") and not url.hasQuery()
def allowed(url):
    return home(url) or url.scheme() in ("https","http") or url.toString()=="about:blank"
profile=QWebEngineProfile("AstraLite",app)
profile.setPersistentStoragePath(str(DATA/"web"))
profile.setCachePath(str(DATA/"cache"))
profile.setHttpCacheMaximumSize(64*1024*1024)
profile.setSpellCheckEnabled(False)
profile.settings().setAttribute(QWebEngineSettings.WebAttribute.LocalContentCanAccessRemoteUrls,False)
profile.settings().setAttribute(QWebEngineSettings.WebAttribute.FullScreenSupportEnabled,True)
guard=QWebEngineScript()
guard.setName("Astra form guard")
guard.setWorldId(1)
guard.setInjectionPoint(QWebEngineScript.DocumentCreation)
guard.setRunsOnSubFrames(True)
guard.setSourceCode("""for(const type of ['input','change'])addEventListener(type,e=>{
 if(e.isTrusted)globalThis.astraEdited=true
},true)""")
profile.scripts().insert(guard)
adblock_shield=adblock.install(profile)
class Page(QWebEnginePage):
    def acceptNavigationRequest(self,url,kind,main):
        if main and not allowed(url): return False
        if url.isLocalFile() and not home(url): return False
        return super().acceptNavigationRequest(url,kind,main)
class View(QWebEngineView):
    def createWindow(self,kind):
        return window.new(None,kind!=QWebEnginePage.WebWindowType.WebBrowserBackgroundTab)
from PySide6.QtWidgets import QTabBar,QStackedWidget,QBoxLayout,QSizePolicy
from PySide6.QtGui import QPainter,QPainterPath,QPen,QFont
from PySide6.QtCore import QRectF,QRect,QPoint,Signal

class Strip(QTabBar):
    picked=Signal(int)
    def __init__(self):
        super().__init__()
        self.pages=QStackedWidget()
        self.pages.setMinimumSize(0,0)
        self.vertical=False
        self.rail_width=208
        self.accent="#bda4ff"
        self.hot=self.cross=self.drag=-1
        self.setMouseTracking(True)
        self.setExpanding(False)
        self.setDrawBase(False)
        self.setUsesScrollButtons(True)
        self.setDocumentMode(True)
        self.setFocusPolicy(Qt.NoFocus)
        self.currentChanged.connect(self.sync)
        self.tabMoved.connect(lambda *_:self.sync(self.currentIndex()))
        self.setObjectName("strip")
    def add_view(self,view,icon,title):
        self.pages.addWidget(view)
        i=self.addTab(icon,title)
        self.setTabData(i,view)
        if self.currentIndex()==i:self.sync(i)
        self.updateGeometry()
        return i
    def sync(self,i):
        if i>=0 and self.tabData(i) is not None:
            self.pages.setCurrentWidget(self.tabData(i))
            self.picked.emit(i)
    def widget(self,i):return self.tabData(i)
    def currentWidget(self):return self.pages.currentWidget()
    def indexOf(self,v):
        return next((i for i in range(self.count()) if self.tabData(i)==v),-1)
    def removeTab(self,i):
        v=self.widget(i)
        super().removeTab(i)
        self.pages.removeWidget(v)
        self.hot=self.cross=self.drag=-1
        self.updateGeometry()
    def tabSizeHint(self,i):return QSize(self.rail_width if self.vertical else 232,42)
    def minimumTabSizeHint(self,i):return QSize(self.rail_width if self.vertical else 105,42)
    def closeRect(self,i):
        r=self.tabRect(i)
        return QRect(r.right()-30,r.top()+10,22,22)
    def mousePressEvent(self,e):
        i=self.tabAt(e.pos())
        if i<0:return
        if e.button()==Qt.MiddleButton or (e.button()==Qt.LeftButton and self.closeRect(i).contains(e.pos())):
            self.tabCloseRequested.emit(i)
        elif e.button()==Qt.LeftButton:
            self.drag=i
            self.setCurrentIndex(i)
    def mouseReleaseEvent(self,e):self.drag=-1
    def mouseMoveEvent(self,e):
        i=self.tabAt(e.pos())
        self.hot=i
        self.cross=i if i>=0 and self.closeRect(i).contains(e.pos()) else -1
        if self.drag>=0 and i>=0 and e.buttons()&Qt.LeftButton and self.drag!=i:
            self.moveTab(self.drag,i)
            self.drag=i
        self.update()
    def leaveEvent(self,e):
        self.hot=self.cross=-1
        self.update()
    def paintEvent(self,event):
        p=QPainter(self)
        p.setRenderHint(QPainter.Antialiasing)
        active=self.currentIndex()
        for i in range(self.count()):
            r=self.tabRect(i)
            if not r.intersects(event.rect()):continue
            sel=i==active
            hover=i==self.hot
            box=QRectF(r.adjusted(3,3,-3,-3))
            p.setPen(Qt.NoPen)
            if sel or hover:
                bg=QColor(self.accent) if sel else QColor("#ffffff")
                bg.setAlpha(44 if sel else 19)
                p.setBrush(bg)
                if sel:
                    edge=QColor(self.accent)
                    edge.setAlpha(90)
                    p.setPen(QPen(edge,1))
                p.drawRoundedRect(box,11,11)
            elif not self.vertical and i+1<self.count() and i+1!=active and i+1!=self.hot:
                p.setPen(QPen(QColor("#323345"),1))
                p.drawLine(r.right(),r.top()+13,r.right(),r.bottom()-13)
            view=self.widget(i)
            asleep=view and view.page().lifecycleState()==QWebEnginePage.LifecycleState.Discarded
            if asleep:p.setOpacity(.48)
            if self.vertical and self.rail_width<84:
                self.tabIcon(i).paint(p,QRect(r.center().x()-9,r.y()+12,18,18))
                p.setOpacity(1)
                continue
            self.tabIcon(i).paint(p,QRect(r.x()+15,r.y()+12,18,18))
            f=self.font()
            f.setPixelSize(13)
            f.setWeight(QFont.Medium if sel else QFont.Normal)
            p.setFont(f)
            p.setPen(QColor("#fcfaff" if sel else "#c1c4d6"))
            area=r.adjusted(43,0,-38 if sel or hover else -14,0)
            p.drawText(area,Qt.AlignLeft|Qt.AlignVCenter,p.fontMetrics().elidedText(self.tabText(i),Qt.ElideRight,area.width()))
            p.setOpacity(1)
            if not (sel or hover):continue
            x=self.closeRect(i)
            if self.cross==i:
                p.setPen(Qt.NoPen)
                p.setBrush(QColor(255,255,255,30))
                p.drawRoundedRect(QRectF(x),7,7)
            mid=x.center()
            p.setPen(QPen(QColor("#f8f6ff" if sel or hover else "#999cb4"),1.4,Qt.SolidLine,Qt.RoundCap))
            for sign in (-1,1):
                p.drawLine(mid+QPoint(-4,-4*sign),mid+QPoint(4,4*sign))
        p.end()
class Browser(QMainWindow):
    def __init__(self):
        super().__init__()
        self.resize(1240,820)
        self.setWindowTitle("Astra Lite")
        self.tabs=Strip()
        self.tabs.picked.connect(self.selected)
        self.tabs.tabCloseRequested.connect(self.close_tab)
        box=QWidget()
        self.setCentralWidget(box)
        layout=QVBoxLayout(box)
        layout.setContentsMargins(0,0,0,0)
        layout.setSpacing(0)
        self.bar=QWidget()
        tools=QHBoxLayout(self.bar)
        self.bar.setObjectName("toolbar")
        tools.setContentsMargins(13,7,13,8)
        tools.setSpacing(6)
        self.icons={
            "home":"M3 10l9-7 9 7v9q0 2-2 2h-4v-8H9v8H5q-2 0-2-2Z",
            "list":"M5 9l7 7 7-7",
            "back":"M19 12H5M11 5l-7 7 7 7",
            "forward":"M5 12h14M13 5l7 7-7 7",
            "reload":"M20 5v6h-6M20 11a8 8 0 1 0-1.6 6",
            "new":"M5 12h14M12 5v14",
            "menu":"M4 6h16M4 12h16M4 18h16",
            "search":"M16 10a6 6 0 1 1-12 0 6 6 0 1 1 12 0M14.5 14.5L20 20",
            "ram":"M7 5h10q2 0 2 2v10q0 2-2 2H7q-2 0-2-2V7q0-2 2-2ZM9 9h6v6H9ZM9 2v3M15 2v3M9 19v3M15 19v3M2 9h3M2 15h3M19 9h3M19 15h3"
        }
        def button(name,desc,fn):
            b=QToolButton()
            b.setObjectName(name)
            b.setFixedSize(36,36)
            b.setCursor(Qt.PointingHandCursor)
            b.setIconSize(QSize(19,19))
            b.setToolTip(desc)
            b.setAccessibleName(desc)
            b.clicked.connect(lambda:fn())
            tools.addWidget(b)
            return b
        self.logo=button("home","Главная",lambda:self.current().setUrl(HOME))
        self.logo.setIconSize(QSize(18,18))
        tools.addSpacing(4)
        self.back=button("back","Назад · Alt + ←",lambda:self.current().back())
        self.forward=button("forward","Вперёд · Alt + →",lambda:self.current().forward())
        self.reload=button("reload","Обновить · Ctrl + R",lambda:self.current().reload())
        tools.addSpacing(5)
        self.address=QLineEdit()
        self.address.setFixedHeight(38)
        self.search=self.address.addAction(QIcon(),QLineEdit.LeadingPosition)
        self.address.setPlaceholderText("Поиск или адрес сайта")
        self.address.returnPressed.connect(self.navigate)
        tools.addWidget(self.address,1)
        tools.addSpacing(5)
        self.ram=button("ram","Оперативная память",self.memory_menu)
        self.ram.setFixedSize(138,36)
        self.ram.setToolButtonStyle(Qt.ToolButtonTextBesideIcon)
        self.ram.setText("ОЗУ")
        self.add=button("new","Новая вкладка · Ctrl + T",self.new)
        self.more=button("menu","Меню и расширения",self.menu)
        self.memory_timer=QTimer(self)
        self.memory_timer.timeout.connect(self.update_memory)
        self.memory_timer.start(3000)
        QTimer.singleShot(450,self.update_memory)
        self.rail=QWidget()
        self.rail.setObjectName("rail")
        self.row=QBoxLayout(QBoxLayout.LeftToRight,self.rail)
        self.row.setContentsMargins(8,4,8,4)
        self.row.setSpacing(4)
        self.row.addWidget(self.tabs)
        self.add.setFixedSize(31,31)
        self.add.setIconSize(QSize(17,17))
        self.row.addWidget(self.add,0,Qt.AlignCenter)
        self.row.addStretch(1)
        self.list_button=button("list","Все вкладки · Ctrl + Shift + A",self.tab_list)
        self.list_button.setFixedSize(31,31)
        self.row.addWidget(self.list_button,0,Qt.AlignCenter)
        QShortcut(QKeySequence("Ctrl+Shift+A"),self,activated=self.tab_list)
        self.dock=layout
        layout.addWidget(self.rail)
        self.grip=QWidget()
        self.grip.setFixedWidth(5)
        self.grip.setCursor(Qt.SizeHorCursor)
        self.grip.setObjectName("grip")
        self.grip.hide()
        self._resizing=False
        def grip_press(e):
            if e.button()==Qt.LeftButton:self._resizing=True
        def grip_move(e):
            if not self._resizing:return
            gp=self.mapFromGlobal(e.globalPosition().toPoint()).x()
            w=gp if self.side=="left" else self.width()-gp
            self.set_rail_width(max(54,min(320,w)))
        def grip_release(e):
            if self._resizing:
                self._resizing=False
                self.save_ui()
        self.grip.mousePressEvent=grip_press
        self.grip.mouseMoveEvent=grip_move
        self.grip.mouseReleaseEvent=grip_release
        layout.addWidget(self.grip)
        self.content=QWidget()
        column=QVBoxLayout(self.content)
        column.setContentsMargins(0,0,0,0)
        column.setSpacing(0)
        column.addWidget(self.bar)
        column.addWidget(self.tabs.pages,1)
        layout.addWidget(self.content,1)
        self._ui_loaded=False
        self.load_ui()
        self._ui_loaded=True
        self.setMinimumSize(530,380)
        if os.name=="nt":
            import ctypes as ct
            for key,val in [(20,1),(35,0x1b110e)]:
                num=ct.c_int(val)
                ct.windll.dwmapi.DwmSetWindowAttribute(ct.c_void_p(int(self.winId())),key,ct.byref(num),4)
        self.paint(getattr(self,"_saved_color","#bda4ff"))
        self.previous=None
        self.auto=not (DATA/"disable-sleep").exists()
        self.timer=QTimer(self)
        self.timer.timeout.connect(self.freeze)
        self.timer.start(5000)
        for key,fn in [("Ctrl+L",self.focus_url),("Ctrl+T",lambda:self.new()),("Ctrl+W",lambda:self.close_tab(self.tabs.currentIndex())),("Ctrl+R",lambda:self.current().reload()),("Alt+Left",lambda:self.current().back()),("Alt+Right",lambda:self.current().forward()),("Ctrl+Tab",lambda:self.tabs.setCurrentIndex((self.tabs.currentIndex()+1)%self.tabs.count())),("F11",self.fullscreen)]:
            QShortcut(QKeySequence(key),self,activated=fn)
        self.ext=profile.extensionManager()
        self.ext.installFinished.connect(self.installed)
        profile.downloadRequested.connect(self.download)
    def tab_list(self):
        menu=QMenu(self)
        menu.setMaximumWidth(375)
        for i in range(self.tabs.count()):
            a=menu.addAction(self.tabs.tabIcon(i),self.tabs.tabText(i).replace("&","&&"))
            a.setCheckable(True)
            a.setChecked(i==self.tabs.currentIndex())
            a.triggered.connect(lambda checked=False,v=self.tabs.widget(i):self.tabs.setCurrentIndex(self.tabs.indexOf(v)))
        menu.exec(self.list_button.mapToGlobal(self.list_button.rect().bottomLeft()))
        menu.deleteLater()
    def load_ui(self):
        cfg={}
        try:cfg=json.loads((DATA/"ui.json").read_text(encoding="utf-8"))
        except Exception:pass
        self.tabs.rail_width=max(54,min(320,int(cfg.get("rail_width",208))))
        side=cfg.get("side","top")
        if side not in ("top","left","right","bottom"):side="top"
        self.arrange(side,save=False)
        color=cfg.get("color","#bda4ff")
        if isinstance(color,str) and color.startswith("#") and len(color)==7:self._saved_color=color
        else:self._saved_color="#bda4ff"
    def save_ui(self):
        if not getattr(self,"_ui_loaded",False):return
        try:(DATA/"ui.json").write_text(json.dumps({"side":getattr(self,"side","top"),"rail_width":self.tabs.rail_width,"color":self.tabs.accent}),encoding="utf-8")
        except OSError:pass
    def set_rail_width(self,w):
        self.tabs.rail_width=w
        self.rail.setFixedWidth(w)
        self.tabs.updateGeometry()
        self.tabs.update()
    def arrange(self,side,save=True):
        if getattr(self,"side",None)==side:return
        self.side=side
        vertical=side in ("left","right")
        self.tabs.vertical=vertical
        self.row.setAlignment(self.list_button,Qt.AlignCenter)
        self.tabs.setShape(QTabBar.RoundedWest if vertical else QTabBar.RoundedNorth)
        self.row.setDirection(QBoxLayout.TopToBottom if vertical else QBoxLayout.LeftToRight)
        self.tabs.setSizePolicy(QSizePolicy.Fixed if vertical else QSizePolicy.Maximum,QSizePolicy.Maximum if vertical else QSizePolicy.Fixed)
        self.dock.setDirection({"left":QBoxLayout.LeftToRight,"right":QBoxLayout.RightToLeft,"top":QBoxLayout.TopToBottom,"bottom":QBoxLayout.BottomToTop}[side])
        self.grip.setVisible(vertical)
        if vertical:
            self.rail.setFixedWidth(self.tabs.rail_width)
        else:
            self.rail.setMinimumWidth(0)
            self.rail.setMaximumWidth(16777215)
        self.tabs.updateGeometry()
        self.rail.updateGeometry()
        if save:self.save_ui()
    def history_buttons(self):
        v=self.current()
        self.back.setEnabled(bool(v and v.history().canGoBack()))
        self.forward.setEnabled(bool(v and v.history().canGoForward()))
    def update_memory(self):
        try:
            total,count,n=memory.measure()
        except OSError:
            total=count=n=0
        mb=total/1048576
        label=(f"{mb:.0f} МБ" if mb<1024 else f"{mb/1024:.2f} ГБ".replace(".",",")) if count else "— МБ"
        self.ram.setText("  ОЗУ   "+("≥ " if count<n else "")+label)
        self.ram.setToolTip(f"ОЗУ Astra Lite · {label}\nПриватная физическая память\nПроцессы учтены {count} из {n} · обновление раз в 3 с")
        self.ram.setAccessibleName("Оперативная память "+label)
        self.sample=(total,count,n)
    def memory_menu(self):
        self.update_memory()
        total,count,n=self.sample
        frozen=sum(self.tabs.widget(i).page().lifecycleState()!=QWebEnginePage.LifecycleState.Active for i in range(self.tabs.count()))
        m=QMenu(self)
        m.addAction(self.ram.text().strip()).setEnabled(False)
        m.addAction(f"Учтено процессов  {count} из {n}").setEnabled(False)
        m.addAction(f"Спят  {frozen} из {self.tabs.count()}").setEnabled(False)
        m.addSeparator()
        a=m.addAction("Выгружать фоновые через 30 с")
        a.setCheckable(True)
        a.setChecked(self.auto)
        a.toggled.connect(self.set_auto)
        m.addAction("Освободить память сейчас",lambda:self.freeze(True))
        current=self.current()
        keep=m.addAction("Не выгружать эту вкладку")
        keep.setCheckable(True)
        keep.setChecked(current.protected)
        keep.toggled.connect(lambda on:setattr(current,"protected",on))
        m.exec(self.ram.mapToGlobal(self.ram.rect().bottomLeft()))
        m.deleteLater()
    def paint(self,color):
        self.tabs.accent=color
        self.tabs.update()
        self.save_ui()
        def icon(name,ink):
            svg=f'<svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24"><path d="{self.icons[name]}" fill="none" stroke="{ink}" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round"/></svg>'
            pix=QPixmap()
            pix.loadFromData(svg.encode(),"SVG")
            return QIcon(pix)
        for b in (self.back,self.forward,self.reload,self.more,self.logo,self.list_button):
            b.setIcon(icon(b.objectName(),"#e3e3f7"))
        self.search.setIcon(icon("search","#a5a8c9"))
        self.ram.setIcon(icon("ram",color))
        self.add.setIcon(icon("new","#151328"))
        self.setStyleSheet("""
        QMainWindow,QWidget{background:#101120;color:#f0eeff;font-size:14px}
        QWidget#toolbar{background:#191c2b}
        QLineEdit{background:#101320;border:1px solid #303448;border-radius:13px;padding:0 12px;selection-background-color:#62549b}
        QLineEdit:focus{border-color:ACCENT}
        QToolButton{background:transparent;border:1px solid transparent;border-radius:12px}
        QToolButton:hover,QMenu::item:selected{background:#30314c;color:ACCENT}
        QToolButton:pressed{background:#414262}
        QToolButton#ram{padding-left:12px;padding-right:9px;background:TINT;border:1px solid EDGE;border-radius:18px;color:ACCENT;font-size:13px;font-weight:600}
        QToolButton#ram:hover{background:EDGE;border-color:ACCENT}
        QToolButton#new{background:ACCENT;border-radius:12px}
        QToolButton#new:hover{background:LIGHT}
        QToolButton#new:pressed{background:DARK}
        QWidget#rail,QTabBar#strip{background:#0e111b}
        QTabBar QToolButton{background:#202338;border-radius:6px}
        QToolButton#new{border-radius:10px}
        QMenu{padding:7px;border:1px solid #44435e}
        QMenu::item{padding:7px 15px;border-radius:6px}
        QMenu::item:disabled{color:#c3c6e0}
        QMenu::separator{height:1px;background:#373850;margin:5px}
        QToolTip{background:#202239;color:white;border:1px solid EDGE;padding:6px}
        """.replace("ACCENT",color).replace("TINT","#21"+color[1:]).replace("EDGE","#57"+color[1:]).replace("LIGHT",QColor(color).lighter(115).name()).replace("DARK",QColor(color).darker(115).name()))
    def current(self):return self.tabs.currentWidget()
    def new(self,url=HOME,select=True):
        view=View()
        page=Page(profile,view)
        view.setPage(page)
        page.setBackgroundColor(QColor("#101120"))
        page.fullScreenRequested.connect(lambda req:self.video(view,req))
        view.last=time.monotonic()
        view.checking=False
        view.protected=False
        index=self.tabs.add_view(view,app.windowIcon(),"Astra")
        view.loadFinished.connect(lambda ok:self.history_buttons())
        view.urlChanged.connect(lambda u:self.changed(view,u))
        view.titleChanged.connect(lambda title:self.title(view,title))
        view.iconChanged.connect(lambda icon:self.tabs.setTabIcon(self.tabs.indexOf(view),icon if not icon.isNull() else app.windowIcon()))
        if select:self.tabs.setCurrentIndex(index)
        if url is not None:view.setUrl(url)
        return view
    def title(self,view,title):
        i=self.tabs.indexOf(view)
        if i>=0:
            self.tabs.setTabText(i,(title or view.url().host() or "Astra")[:180])
            self.tabs.setTabToolTip(i,title)
    def close_tab(self,i):
        if i<0:return
        v=self.tabs.widget(i)
        self.tabs.removeTab(i)
        v.deleteLater()
        if not self.tabs.count():self.close()
    def selected(self,i):
        if i<0:return
        v=self.current()
        v.page().setLifecycleState(QWebEnginePage.LifecycleState.Active)
        self.changed(v,v.url())
        if self.previous is not v:
            if self.previous is not None and self.tabs.indexOf(self.previous)>=0:self.previous.last=time.monotonic()
            self.previous=v
            v.last=time.monotonic()
        self.tabs.update()
    def changed(self,v,u):
        if v!=self.current():return
        self.history_buttons()
        self.address.setText("" if home(u) else u.toDisplayString())
        if home(u):
            flag=u.fragment()
            colors=["#bda4ff","#81c9ff","#69e7da","#97e79b","#ffda7c","#ffa27e","#ff9eca","#e1e6f4"]
            if flag.startswith("astra-color-") and flag[-1:] in list("01234567"):self.paint(colors[int(flag[-1])])
            positions=dict(top=QTabWidget.North,left=QTabWidget.West,right=QTabWidget.East,bottom=QTabWidget.South)
            if flag.startswith("astra-tabs-") and flag[11:] in positions:self.arrange(flag[11:])
    def focus_url(self):
        self.address.setFocus()
        self.address.selectAll()
    def navigate(self):
        s=self.address.text().strip()
        if not s:return
        if " " not in s and ("." in s or s.startswith(("http://","https://","localhost"))):
            u=QUrl(s if "://" in s else "https://"+s)
        else:u=QUrl("https://www.google.com/search?q="+quote_plus(s))
        if u.isValid() and u.scheme() in ("http","https") and u.host():
            self.current().setUrl(u)
            self.current().setFocus()
        else:self.address.setText(self.current().url().toString())
    def freeze(self,manual=False):
        if not manual and not self.auto:return
        for i in range(self.tabs.count()):
            v=self.tabs.widget(i)
            age=time.monotonic()-v.last
            if v==self.current() or v.protected or v.checking:continue
            if not (home(v.url()) or v.url().scheme() in ("http","https")):continue
            p=v.page()
            state=p.LifecycleState
            if p.lifecycleState()!=state.Active or p.isVisible() or p.recentlyAudible() or p.isLoading():continue
            if p.recommendedState()==state.Active:continue
            if not manual and age<(10 if home(v.url()) else 30):continue
            v.checking=True
            def ready(clean,v=v,p=p,stamp=v.last):
                if not shiboken6.isValid(self.tabs) or self.tabs.indexOf(v)<0:return
                v.checking=False
                if clean is not True or v==self.current() or v.protected or stamp!=v.last:return
                if not manual and not self.auto:return
                if p.isVisible() or p.isLoading() or p.recentlyAudible() or p.recommendedState()==state.Active:return
                if p.lifecycleState()!=state.Active:return
                p.setLifecycleState(state.Frozen)
                def release():
                    if not shiboken6.isValid(self.tabs) or self.tabs.indexOf(v)<0 or v==self.current() or v.protected or stamp!=v.last:return
                    if not manual and not self.auto:return
                    if p.lifecycleState()==state.Frozen and p.recommendedState()==state.Discarded and not p.recentlyAudible() and not p.isVisible():
                        p.setLifecycleState(state.Discarded)
                        self.tabs.update()
                QTimer.singleShot(400,release)
            # Never change lifecycle state inside a WebEngine callback.
            def checked(result,callback=ready):
                if shiboken6.isValid(self.tabs):QTimer.singleShot(0,lambda:callback(result))
            p.runJavaScript("""(()=> !globalThis.astraEdited && !document.pictureInPictureElement &&
                !document.querySelector('[contenteditable=true],input[type=file]') &&
                !Array.from(document.querySelectorAll('audio,video')).some(m=>!m.paused&&!m.ended) &&
                !Array.from(document.querySelectorAll('textarea,input,select')).some(el=>
                  el.tagName==='SELECT' ? (el.multiple||el.querySelector('option[selected]')?Array.from(el.options).some(o=>o.selected!==o.defaultSelected):el.selectedIndex>0) :
                  ['checkbox','radio'].includes(el.type) ? el.checked!==el.defaultChecked : el.type!=='hidden'&&el.value!==el.defaultValue)
                )()""",1,checked)
    def fullscreen(self):
        if self.isFullScreen():self.showNormal()
        else:self.showFullScreen()
    def video(self,v,req):
        if v!=self.current():req.reject();return
        req.accept()
        self.bar.setVisible(not req.toggleOn())
        self.rail.setVisible(not req.toggleOn())
        if req.toggleOn():self.showFullScreen()
        else:self.showNormal()
    def download(self,d):
        name,_=QFileDialog.getSaveFileName(self,"Сохранить файл",str(Path(QStandardPaths.writableLocation(QStandardPaths.DownloadLocation))/Path(d.suggestedFileName()).name))
        if not name:d.cancel();return
        d.setDownloadDirectory(str(Path(name).parent))
        d.setDownloadFileName(Path(name).name)
        d.accept()
    def installed(self,info):
        if info.error():QMessageBox.warning(self,"Расширение",info.error())
        else:self.ext.setExtensionEnabled(info,True)
    def install(self):
        path,_=QFileDialog.getOpenFileName(self,"Доверенное расширение Manifest V3","","ZIP (*.zip)")
        if path and QMessageBox.question(self,"Установка расширения","Расширение может получить доступ к данным сайтов. Доверяете этому архиву?")==QMessageBox.Yes:self.ext.installExtension(path)
    def menu(self):
        m=QMenu(self)
        a=m.addAction("Выгружать фоновые через 30 с")
        a.setCheckable(True)
        a.setChecked(self.auto)
        a.toggled.connect(self.set_auto)
        m.addAction("Установить расширение MV3…",self.install)
        for e in self.ext.extensions():
            sub=m.addMenu(e.name())
            sub.addAction("Отключить" if e.isEnabled() else "Включить",lambda checked=False,e=e:self.ext.setExtensionEnabled(e,not e.isEnabled()))
            sub.addAction("Удалить",lambda checked=False,e=e:self.ext.uninstallExtension(e))
        m.addSeparator()
        m.addAction("О программе",lambda:QMessageBox.information(self,"Astra Lite","Astra Lite • экспериментальная версия\nQt WebEngine / Chromium • Rust / PySide6"))
        m.exec(self.more.mapToGlobal(self.more.rect().bottomLeft()))
        m.deleteLater()
    def set_auto(self,on):
        self.auto=on
        path=DATA/"disable-sleep"
        if on:path.unlink(missing_ok=True)
        else:
            path.touch()
            for i in range(self.tabs.count()):
                p=self.tabs.widget(i).page()
                if p.lifecycleState()==p.LifecycleState.Frozen:p.setLifecycleState(p.LifecycleState.Active)
window=Browser()
if TEST:window.setAttribute(Qt.WA_DontShowOnScreen)
window.show()
if TEST:
    def check(ok):
        if not ok:sys.exit(3)
        def result(value):
            if value!=4:os._exit(4)
            window.update_memory()
            if window.sample[1]<2 or window.ram.icon().isNull():os._exit(8)
            (DATA/"memory.json").write_text(json.dumps(window.sample))
            window.grab().save(str(DATA/"check.png"))
            window.new(None)
            window.close_tab(1)
            window.current().last=0
            window.freeze()
            (DATA/"passed").write_text("ok")
            app.quit()
        QTimer.singleShot(800,lambda:window.current().page().runJavaScript("document.querySelectorAll('nav a').length",result))
    view=window.new(None)
    view.loadFinished.connect(check)
    view.setUrl(HOME)
    QTimer.singleShot(15000,lambda:app.exit(5))
else:
    window.new(QUrl(sys.argv[2]) if len(sys.argv)>2 else HOME)
code=app.exec()
import shiboken6
shiboken6.delete(window)
shiboken6.delete(profile)
lock.unlock()
sys.exit(code)












