const style = `
html[astra-ylite] ytd-watch-flexy :is(
 #secondary,#below,#comments,#related,#chat,#chat-container,
 #cinematics,#cinematics-container,ytd-watch-metadata,
 ytd-merch-shelf-renderer,ytd-engagement-panel-section-list-renderer
):not(:has(video)):not(#movie_player *){
 display:none!important
}
html[astra-ylite] ytd-watch-flexy:not([theater]):not([fullscreen]) #primary {
 flex:1 1 auto!important;max-width:100%!important;min-width:0!important
}
html[astra-ylite] ytd-watch-flexy:not([theater]):not([fullscreen]) #columns {
 max-width:min(100%,calc((100vh - 100px) * 1.7778 + 48px))!important;
 margin-inline:auto!important
}
`;
const sheet="data:text/css;charset=utf-8,"+encodeURIComponent(style);
export class AstraYLiteChild extends JSWindowActorChild {
  valid(){
    const u=new URL(this.document.documentURI);
    return u.protocol==="https:"&&["www.youtube.com","youtube.com","m.youtube.com"].includes(u.hostname)&&u.pathname==="/watch"&&u.searchParams.has("v");
  }
  receiveMessage({name}){
    if(name==="status")return !!this.on;
    if(name!=="toggle")return false;
    if(this.on){this.stop();return false}
    const d=this.document;
    if(!this.valid()||!d.querySelector("ytd-watch-flexy #movie_player video"))return "missing";
    const w=this.contentWindow;
    const player=d.querySelector("ytd-watch-flexy #movie_player");
    if(player.getBoundingClientRect().top<0)w.scrollTo(0,0);
    w.windowUtils.loadSheetUsingURIString(sheet,w.windowUtils.USER_SHEET);
    this.on=true;
    d.documentElement.setAttribute("astra-ylite","");
    this.cleanup=()=>this.stop();
    d.addEventListener("yt-navigate-start",this.cleanup,true);
    w.addEventListener("pagehide",this.cleanup,true);
    this.images=new WeakSet();
    const defer=()=>{
      for(const img of d.querySelectorAll("#related img:not([loading]),#comments img:not([loading]),#secondary img:not([loading])")){
        img.loading="lazy";
        this.images.add(img);
      }
    };
    defer();
    this.observer=new w.MutationObserver(()=>{
      if(!this.on||this.timer)return;
      this.timer=w.setTimeout(()=>{this.timer=0;if(this.on)defer()},350);
    });
    for(const node of d.querySelectorAll("ytd-watch-flexy #secondary,ytd-watch-flexy #comments")){
      this.observer.observe(node,{childList:true,subtree:true});
    }
    w.requestAnimationFrame(()=>w.dispatchEvent(new w.Event("resize")));
    const frame=player.querySelector("video").getBoundingClientRect();
    if(frame.width<2||frame.height<2){this.stop();return "missing"}
    return true;
  }
  stop(){
    if(!this.on)return;
    this.on=false;
    const w=this.contentWindow,d=this.document;
    this.observer?.disconnect();
    if(this.timer)w.clearTimeout(this.timer);
    this.timer=0;
    for(const img of d.querySelectorAll("img[loading=lazy]"))if(this.images.has(img))img.removeAttribute("loading");
    this.images=null;
    d.removeEventListener("yt-navigate-start",this.cleanup,true);
    w.removeEventListener("pagehide",this.cleanup,true);
    d.documentElement.removeAttribute("astra-ylite");
    w.windowUtils.removeSheetUsingURIString(sheet,w.windowUtils.USER_SHEET);
    w.requestAnimationFrame(()=>w.dispatchEvent(new w.Event("resize")));
  }
}



