use std::os::windows::ffi::OsStrExt;
use std::ffi::OsStr;
#[repr(C)] struct Key {guid:[u8;16],pid:u32}
#[repr(C)] struct Value {vt:u64,p:usize,pad:usize}
#[link(name="shell32")] extern "system" {fn SHGetPropertyStoreForWindow(w:usize,i:*const u8,s:*mut *mut *mut usize)->i32;}
#[link(name="ole32")] extern "system" {fn CoInitializeEx(p:usize,f:u32)->i32;}
#[link(name="kernel32")] extern "system" {
 fn OpenProcess(a:u32,b:i32,p:u32)->usize;
 fn QueryFullProcessImageNameW(h:usize,f:u32,s:*mut u16,n:*mut u32)->i32;
 fn CloseHandle(h:usize)->i32;
 fn CreateMutexW(a:usize,b:i32,n:*const u16)->usize;
 fn GetLastError()->u32;
}
#[link(name="user32")] extern "system" {
 fn EnumWindows(cb:unsafe extern "system" fn(usize,usize)->i32,p:usize)->i32;
 fn GetWindowThreadProcessId(w:usize,p:*mut u32)->u32;
 fn GetClassNameW(w:usize,s:*mut u16,n:i32)->i32;
 fn IsWindowVisible(w:usize)->i32;
 fn LoadImageW(a:usize,s:*const u16,t:u32,x:i32,y:i32,f:u32)->usize;
 fn SendMessageTimeoutW(w:usize,m:u32,a:usize,b:usize,f:u32,t:u32,r:*mut usize)->usize;
}
fn wide(s:impl AsRef<OsStr>)->Vec<u16>{s.as_ref().encode_wide().chain([0]).collect()}
struct State{root:PathBuf,icons:[usize;2],found:bool,seen:std::collections::HashSet<usize>,current:std::collections::HashSet<usize>}
unsafe fn properties(w:usize,root:&PathBuf){
 let iid=[0xebu8,0x8e,0x6d,0x88,0xf2,0x8c,0x46,0x44,0x8d,2,0xcd,0xba,0x1d,0xbd,0xcf,0x99];
 let mut obj=std::ptr::null_mut();
 if SHGetPropertyStoreForWindow(w,iid.as_ptr(),&mut obj)!=0{return}
 let table=*obj;
 let set:unsafe extern "system" fn(usize,&Key,&Value)->i32=std::mem::transmute(*table.add(6));
 let release:unsafe extern "system" fn(usize)->u32=std::mem::transmute(*table.add(2));
 for (pid,s) in [(2,format!("\"{}\"",root.join("Astra Browser.exe").display())),(3,format!("{},0",root.join("Astra.ico").display())),(4,"Astra Browser".into()),(5,"Astra.Browser.Desktop".into())]{
 let k=Key{guid:[0x55,0x28,0x4c,0x9f,0x79,0x9f,0x39,0x4b,0xa8,0xd0,0xe1,0xd4,0x2d,0xe1,0xd5,0xf3],pid};
 let data=wide(s);
 let hr=set(obj as usize,&k,&Value{vt:31,p:data.as_ptr() as usize,pad:0});
 println!("window {w} key {pid} result {hr:x}");
 }
 release(obj as usize);
}
unsafe extern "system" fn visit(w:usize,p:usize)->i32{
 let st=&mut *(p as *mut State);
 let mut cls=[0u16;80];
 if IsWindowVisible(w)==0{return 1}
 let len=GetClassNameW(w,cls.as_mut_ptr(),80);
 if String::from_utf16_lossy(&cls[..len as usize])!="MozillaWindowClass"{return 1}
 let mut pid=0;GetWindowThreadProcessId(w,&mut pid);
 let h=OpenProcess(4096,0,pid);if h==0{return 1}
 let mut buf=[0u16;2048];let mut n=2048;
 let ok=QueryFullProcessImageNameW(h,0,buf.as_mut_ptr(),&mut n);CloseHandle(h);
 if ok==0||!String::from_utf16_lossy(&buf[..n as usize]).eq_ignore_ascii_case(&st.root.join("engine/Astra.exe").to_string_lossy().replace('/',"\\")){return 1}
 st.found=true;st.current.insert(w);
 let mut changed=!st.seen.contains(&w);
 for (i,&icon) in st.icons.iter().enumerate(){
 let mut r=0;
 if icon==0||SendMessageTimeoutW(w,127,i,0,2,300,&mut r)==0{continue}
 if r!=icon{
 changed=true;
 SendMessageTimeoutW(w,128,i,icon,2,300,&mut r);
 SendMessageTimeoutW(w,127,i,0,2,300,&mut r);
 println!("window {w} icon {i} verified {}",r==icon);
 }
 }
 if changed{properties(w,&st.root);}
 1
}
pub fn watch(root:PathBuf,profile:PathBuf){unsafe{
 let _mutex=CreateMutexW(0,0,wide("Local\\AstraBrowser.IconManager").as_ptr());
 if GetLastError()==183{return}
 CoInitializeEx(0,2);
 let file=wide(root.join("Astra.ico"));
 let mut st=State{root,icons:[16,48].map(|n|LoadImageW(0,file.as_ptr(),1,n,n,16)),found:false,seen:Default::default(),current:Default::default()};
 let mut left=40;
 let mut last=None;
 while left>0{
 st.found=false;st.current.clear();
 EnumWindows(visit,&mut st as *mut State as usize);
 std::mem::swap(&mut st.seen,&mut st.current);
 if st.found && last.map_or(true,|time:std::time::Instant|time.elapsed().as_secs()>=5){
    sample(&st.root,&profile);last=Some(std::time::Instant::now());
 }
 if st.found{left=4}else{left-=1}
 std::thread::sleep(std::time::Duration::from_millis(if st.found{2500}else{500}));
 }
}}

use std::path::PathBuf;
use std::mem::size_of;
#[repr(C)]
#[derive(Default)]
struct Stats {
    size:u32, faults:u32, peak_ws:usize, ws:usize,
    peak_paged:usize, paged:usize, peak_nonpaged:usize, nonpaged:usize,
    pagefile:usize, peak_pagefile:usize, commit:usize, private_ws:usize, shared_commit:usize
}
#[repr(C)]
struct Entry{
 size:u32,usage:u32,pid:u32,heap:usize,module:u32,threads:u32,parent:u32,
 priority:i32,flags:u32,name:[u16;260]
}
#[link(name="kernel32")]
extern "system" {
 fn K32GetProcessMemoryInfo(h:usize,s:*mut Stats,n:u32)->i32;
 fn CreateToolhelp32Snapshot(flags:u32,id:u32)->usize;
 fn Process32FirstW(h:usize,e:*mut Entry)->i32;
 fn Process32NextW(h:usize,e:*mut Entry)->i32;
}
unsafe fn sample(root:&PathBuf,profile:&PathBuf){
 let snap=CreateToolhelp32Snapshot(2,0);
 if snap==usize::MAX{return}
 let exe=root.join("engine").join("Astra.exe");
 let mut ent:Entry=std::mem::zeroed();
 ent.size=size_of::<Entry>() as u32;
 let mut more=Process32FirstW(snap,&mut ent);
 let mut rows=Vec::new();
 while more!=0 {
    if ent.name[..10]==[65,115,116,114,97,46,101,120,101,0] {
      let h=OpenProcess(4096,0,ent.pid);
      if h!=0 {
        let mut path=[0u16;2048];let mut len=2048;
        if QueryFullProcessImageNameW(h,0,path.as_mut_ptr(),&mut len)!=0 &&
          String::from_utf16_lossy(&path[..len as usize]).eq_ignore_ascii_case(&exe.to_string_lossy()){
            let mut stats=Stats::default();
            let size=size_of::<Stats>() as u32;
            stats.size=size;
            if K32GetProcessMemoryInfo(h,&mut stats,size)!=0&&stats.private_ws>0&&stats.private_ws<=stats.ws {
              rows.push(format!("[{},{}]",ent.pid,stats.private_ws));
            }
        }
        CloseHandle(h);
      }
    }
    more=Process32NextW(snap,&mut ent);
 }
 CloseHandle(snap);
 if rows.is_empty(){return}
 let now=std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).unwrap_or_default().as_millis();
 let tmp=profile.join("astra-memory.tmp");
 if std::fs::write(&tmp,format!("{{\"time\":{},\"values\":[{}]}}",now,rows.join(","))).is_ok(){
    let _=std::fs::rename(tmp,profile.join("astra-memory.json"));
 }
}
