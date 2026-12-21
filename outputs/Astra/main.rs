#![windows_subsystem = "windows"]
use std::{env,fs,io,process::Command,path::PathBuf};
mod window;
fn launch() -> io::Result<()> {
    let root = env::current_exe()?.parent().unwrap().to_owned();
    region(&root);
    let profile = PathBuf::from(env::var_os("LOCALAPPDATA").ok_or_else(||io::Error::other("LOCALAPPDATA"))?).join("Astra Browser/Profile");
    fs::create_dir_all(&profile)?;
    let chrome=profile.join("chrome");
    fs::create_dir_all(&chrome)?;
    fs::copy(root.join("userChrome.css"),chrome.join("userChrome.css"))?;
    fs::copy(root.join("astra.svg"),chrome.join("astra.svg"))?;
    let home = root.join("start.html").canonicalize()?;
    let path=home.to_string_lossy();
    let url = path.trim_start_matches(r"\\?\").replace('\\',"/").replace('%',"%25").replace('#',"%23").replace(' ',"%20");
    let prefs=fs::read_to_string(root.join("user.js"))?;
    fs::write(profile.join("user.js"),format!("{prefs}\nuser_pref(\"browser.startup.homepage\", \"file:///{url}\");\n"))?;
    let mut ff=Command::new(root.join("engine/Astra.exe"));
    ff.arg("-profile").arg(&profile);
    if let Some(address)=env::args().nth(1).filter(|s|s.starts_with("https://")||s.starts_with("http://")){
        ff.arg("-new-tab").arg(address);
    }
    else { ff.arg("-new-window").arg(format!("file:///{url}")); }
    if env::args().nth(1).as_deref()!=Some("--icons-only"){ff.spawn()?;}
    window::watch(root,profile);
    Ok(())
}
#[link(name="user32")]
extern "system" { fn MessageBoxW(hwnd:usize,msg:*const u16,title:*const u16,flags:u32)->i32; }
fn main(){
    if let Err(e)=launch(){
        let msg:Vec<u16>=format!("Ошибка запуска Astra Browser. Проверьте файлы в папке программы.\n{e}\0").encode_utf16().collect();
        unsafe {MessageBoxW(0,msg.as_ptr(),std::ptr::null(),16);}
    }
}



#[link(name="kernel32")]
extern "system" { fn GetLocaleInfoEx(name:*const u16,what:u32,out:*mut u16,len:i32)->i32; }
fn region(root:&std::path::Path) {
    let get=|what|{
        let mut buf=[0u16;128];
        let len=unsafe{GetLocaleInfoEx(std::ptr::null(),what,buf.as_mut_ptr(),128)};
        String::from_utf16_lossy(&buf[..(len-1).max(0) as usize])
    };
    let pattern=get(0x1f);
    let first=get(0x100c).parse::<u8>().unwrap_or(0)%7;
    let month_first=pattern.find('M')<pattern.find('d') && pattern.contains('M');
    let script=format!("window.astraRegion={{monthFirst:{month_first},first:{first}}};\n");
    let file=root.join("region.js");
    if fs::read_to_string(&file).ok().as_ref()!=Some(&script){let _=fs::write(file,script);}
}

