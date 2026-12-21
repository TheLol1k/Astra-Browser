#![cfg_attr(windows,windows_subsystem="windows")]
use std::{io,env,fs,path::PathBuf,process::Command};
#[cfg(all(windows,not(lite)))] mod window;
fn launch()->io::Result<()>{
    let root=env::current_exe()?.parent().unwrap().to_owned();
    let test=env::args().nth(1).as_deref()==Some("--smoke");
    let base=if test {env::temp_dir().join(format!("AstraTest-{}",std::process::id()))}
      else if cfg!(windows){PathBuf::from(env::var_os("LOCALAPPDATA").ok_or(io::ErrorKind::NotFound)?)}
      else{env::var_os("XDG_DATA_HOME").map(PathBuf::from).unwrap_or_else(||PathBuf::from(env::var_os("HOME").unwrap_or_default()).join(".local/share"))};
    let profile=base.join(if cfg!(lite){"Astra Lite"}else{"Astra Gecko"}).join("Profile");
    fs::create_dir_all(&profile)?;
    let address=env::args().nth(1).filter(|s|s.starts_with("https://")||s.starts_with("http://"));
    #[cfg(lite)] {
      let mut cmd=Command::new(if cfg!(windows){root.join("runtime/pythonw.exe")}else{PathBuf::from("python3")});
      cmd.current_dir(&root).arg("-B").arg(root.join("lite.py")).arg(&profile);
      if test {cmd.arg("--smoke");} else if let Some(url)=address{cmd.arg(url);}
      if !cmd.status()?.success(){return Err(io::Error::other("Qt WebEngine"))}
    }
    #[cfg(not(lite))] {
      let chrome=profile.join("chrome");
      fs::create_dir_all(&chrome)?;
      if cfg!(windows){for name in ["userChrome.css","astra.svg"]{fs::copy(root.join(name),chrome.join(name))?;}}
      let path=root.join("start.html");
      let text=path.to_string_lossy().replace('\\',"/").replace('%',"%25").replace('#',"%23").replace(' ',"%20").replace('"',"%22").replace('?',"%3F");
      let home=format!("file:///{}",text.trim_start_matches('/'));
      let prefs=fs::read_to_string(root.join("user.js"))?;
      fs::write(profile.join("user.js"),format!("{prefs}\nuser_pref(\"browser.startup.homepage\", \"{home}\");\n"))?;
      let mut cmd=Command::new(if cfg!(windows){root.join("engine/Astra.exe")}else{PathBuf::from("firefox")});
      cmd.arg("-profile").arg(&profile);
      if test{
        let shot=profile.join("check.png");
        if !cmd.args(["-no-remote","-headless","-screenshot"]).arg(&shot).arg(home).status()?.success()||!shot.is_file(){return Err(io::Error::other("Gecko"))}
      }else{
        cmd.arg("-new-window").arg(address.unwrap_or(home)).spawn()?;
        #[cfg(windows)] window::watch(root,profile);
      }
    }
    Ok(())
}
fn main(){
 if let Err(e)=launch(){
   eprintln!("{e}");
   #[cfg(windows)] if env::args().nth(1).as_deref()!=Some("--smoke"){
     #[link(name="user32")]extern "system"{fn MessageBoxW(hwnd:usize,msg:*const u16,title:*const u16,flags:u32)->i32;}
     let s:Vec<u16>=format!("Ошибка запуска Astra. {e}\0").encode_utf16().collect();
     unsafe{MessageBoxW(0,s.as_ptr(),std::ptr::null(),16);}
   }
   std::process::exit(1)
 }
}
