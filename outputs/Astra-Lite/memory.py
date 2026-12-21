"""Private resident memory of this instance, including its rendering processes."""
import os
from pathlib import Path

if os.name == "nt":
    import ctypes as c
    from ctypes.wintypes import DWORD, HANDLE, BOOL
    kernel = c.WinDLL("kernel32", use_last_error=True)
    class Entry(c.Structure):
        _fields_ = [("size",DWORD),("usage",DWORD),("pid",DWORD),("heap",c.c_size_t),
                    ("module",DWORD),("threads",DWORD),("parent",DWORD),("priority",c.c_long),
                    ("flags",DWORD),("name",c.c_wchar*260)]
    class Stats(c.Structure):
        _fields_ = [("size",DWORD),("faults",DWORD),("peak",c.c_size_t),("ws",c.c_size_t),
                    ("counters",c.c_size_t*7),("resident",c.c_size_t),("shared",c.c_size_t)]
    def api(name,ret,*args):
        f=getattr(kernel,name)
        f.restype,f.argtypes=ret,args
        return f
    snapshot=api("CreateToolhelp32Snapshot",HANDLE,DWORD,DWORD)
    first=api("Process32FirstW",BOOL,HANDLE,c.POINTER(Entry))
    advance=api("Process32NextW",BOOL,HANDLE,c.POINTER(Entry))
    acquire=api("OpenProcess",HANDLE,DWORD,BOOL,DWORD)
    close=api("CloseHandle",BOOL,HANDLE)
    query=api("K32GetProcessMemoryInfo",BOOL,HANDLE,c.POINTER(Stats),DWORD)
    def tree():
        handle=snapshot(2,0)
        if handle==HANDLE(-1).value:raise c.WinError(c.get_last_error())
        try:
            e=Entry(size=c.sizeof(Entry))
            ok=first(handle,c.byref(e))
            while ok:
                yield e.pid,e.parent,e.name.lower()
                ok=advance(handle,c.byref(e))
        finally:close(handle)
    def resident(pid):
        handle=acquire(0x1000,False,pid)
        if not handle:return None
        try:
            s=Stats(size=c.sizeof(Stats))
            if query(handle,c.byref(s),s.size) and 0<s.resident<=s.ws:return s.resident
        finally:close(handle)
else:
    def tree():
        for path in Path("/proc").iterdir():
            if not path.name.isdigit():continue
            try:
                fields=(path/"stat").read_bytes().rsplit(b") ",1)[1].split()
                yield int(path.name),int(fields[1]),""
            except (OSError,ValueError,IndexError):pass
    def resident(pid):
        try:
            lines=Path(f"/proc/{pid}/smaps_rollup").read_text().splitlines()
            return sum(int(line.split()[1])*1024 for line in lines if line.startswith(("Private_Clean:","Private_Dirty:")))
        except OSError:return None

def measure():
    rows=list(tree())
    root=os.getpid()
    ids={root}
    while True:
        n=len(ids)
        ids.update(pid for pid,parent,_ in rows if parent in ids)
        if n==len(ids):break
    if os.name=="nt":
        ids.update(pid for pid,_,name in rows if pid==os.getppid() and name=="astra lite.exe")
    samples={pid:resident(pid) for pid in ids}
    return sum(v or 0 for v in samples.values()),sum(bool(v) for v in samples.values()),len(ids)
