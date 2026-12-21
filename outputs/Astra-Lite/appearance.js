const tones=['#bda4ff','#81c9ff','#69e7da','#97e79b','#ffda7c','#ffa27e','#ff9eca','#e1e6f4'];
const names=['Ирис','Небо','Мята','Лайм','Мёд','Коралл','Роза','Лёд'];
const scenes=[
 ['Лунная бухта','radial-gradient(ellipse at 50% 120%,#7652c9,#302566 29%,transparent 59%),radial-gradient(ellipse at 16% 40%,#142345,transparent 52%),#090b1c'],
 ['Сияние','linear-gradient(123deg,transparent 12%,#25efaa55 24%,transparent 35%),linear-gradient(53deg,#081c33 18%,#195c68 45%,#13283d 65%,#0a1125)'],
 ['Закат','linear-gradient(#151229 4%,#562958 47%,#ef826c 81%,#371832)'],
 ['Альпы','linear-gradient(#08182c,#315786 56%,#9fb5cd 83%,#101934)'],
 ['Туманность','radial-gradient(ellipse at 90% 25%,#983f83,transparent 52%),radial-gradient(ellipse at 10% 85%,#4049a8,transparent 56%),#100e26'],
 ['Графит','linear-gradient(140deg,#282b33,#0d0f15 64%)']
];
const el=id=>document.getElementById(id);
let tone=0,scene=-1;
const motion=matchMedia('(prefers-reduced-motion: no-preference)');
function changeScene(index){
 if(index===scene)return;
 const old=document.querySelector('#previous-sky');
 old?.remove();
 if(scene>=0&&motion.matches&&!document.hidden&&c.width&&c.height){
   const layer=document.createElement('canvas');
   layer.id='previous-sky';
   layer.width=c.width;layer.height=c.height;
   layer.style.background=scenes[scene][1];
   layer.getContext('2d').drawImage(c,0,0);
   c.after(layer);
   const fade=layer.animate([{opacity:1},{opacity:0}],{duration:420,easing:'ease-in-out'});
   fade.onfinish=fade.oncancel=()=>layer.remove();
 }
 scene=index;document.body.style.background=scenes[index][1];sky();
}
function read(k,list){try{let v=Number(localStorage.getItem(k));return Number.isInteger(v)&&list[v]?v:0}catch{return 0}}
function setChoice(isTone,index,save){
 const id=isTone?'palette':'gallery';
 const key=isTone?'astraColor':'astraWallpaper';
 if(isTone){tone=index;document.documentElement.style.setProperty('--accent',tones[index])}
 else changeScene(index);
 el(id).querySelectorAll('button').forEach((b,j)=>b.setAttribute('aria-pressed',j===index));
 if(save){try{localStorage.setItem(key,index)}catch{}}
 if(isTone&&(save||tone!==0)&&location.protocol==='file:'){
 history.replaceState(null,'','#astra-color-'+index);
 setTimeout(()=>{if(location.hash==='#astra-color-'+index)history.replaceState(null,'',location.pathname)},350);
 }
}
const panels=[['theme','palette'],['wall','gallery']];
function openPanel(id){
 for(const [trigger,panel] of panels){
   const box=el(panel),button=el(trigger),show=panel===id;
   if((button.getAttribute('aria-expanded')==='true')===show)continue;
   button.setAttribute('aria-expanded',String(show));
   box.getAnimations().forEach(a=>a.cancel());
   if(panel==='gallery'&&show){
     box.querySelectorAll('canvas').forEach((mini,j)=>{
       if(mini.width<=1)drawSky(mini,mini.getContext('2d'),j,220,134);
     });
   }
   box.inert=!show;
   if(!show&&panel==='gallery')setTimeout(()=>{
      if(box.inert)box.querySelectorAll('canvas').forEach(m=>{m.width=m.height=1});
   },180);
   if(!motion.matches){box.hidden=!show;continue}
   box.hidden=false;
   const start={opacity:0,translate:'0 -9px',scale:'.96'};
   const end={opacity:1,translate:'0 0',scale:'1'};
   const anim=box.animate(show?[start,end]:[end,start],{
     duration:show?235:140,easing:show?'cubic-bezier(.16,1,.3,1)':'ease-in',fill:'backwards'
   });
   anim.onfinish=()=>{if(box.inert)box.hidden=true};
 }
}
for(const [trigger,panel] of panels){
 const color=panel==='palette';
 el(trigger).onclick=()=>openPanel(el(trigger).getAttribute('aria-expanded')==='true'?null:panel);
 (color?tones:scenes).forEach((v,j)=>{
 const b=document.createElement('button'),i=document.createElement('i');
 i.style.background=color?v:v[1];
 if(!color){
 const mini=document.createElement("canvas");
 mini.width=mini.height=1;
 i.append(mini);
 }
 b.append(i,color?names[j]:v[0]);
 b.onclick=()=>setChoice(color,j,true);
 el(panel).querySelector('.choices').append(b);
 });
}
document.addEventListener('click',e=>{if(!e.target.closest('aside,header button,#clock-toggle'))openPanel(null)});
document.addEventListener('keydown',e=>{if(e.key==='Escape'){for(const [trigger,panel] of panels)if(!el(panel).hidden)el(trigger).focus();openPanel(null)}});
function syncAppearance(){
 setChoice(false,read('astraWallpaper',scenes),false);
 setChoice(true,read('astraColor',tones),false);
}
addEventListener('storage',e=>{if(e.key?.startsWith('astra'))syncAppearance()});
syncAppearance();


const styles=['Классика','Тонкий','С засечками','Терминал','Контур','Неон'];
panels.push(['clock-toggle','clock-menu']);
const toggle=el('clock-toggle'),grid=document.querySelector('.clock-grid');
toggle.onclick=()=>openPanel(toggle.getAttribute('aria-expanded')==='true'?null:'clock-menu');
function applyClock(index){
 digits.dataset.style=index;
 Array.from(grid.children).forEach((item,j)=>item.setAttribute('aria-pressed',j===index));
}
styles.forEach((name,index)=>{
 const button=document.createElement('button'),sample=document.createElement('span');
 sample.dataset.style=index;sample.textContent=digits.textContent;
 sample.setAttribute('aria-hidden','true');
 button.append(sample,name);
 button.onclick=()=>{
  applyClock(index);
  try{localStorage.setItem('clockStyle',index)}catch{}
  openPanel(null);toggle.focus({preventScroll:true});
 };
 grid.append(button);
});
applyClock(read('clockStyle',styles));
addEventListener('storage',e=>{if(e.key==='clockStyle')applyClock(read('clockStyle',styles))});
panels.push(['date-toggle','calendar']);
const cal=el('calendar'),dateBtn=el('date-toggle'),dates=cal.querySelector('.dates');
let shown;
function renderMonth(offset=0){
 const now=new Date(),base=offset?shown:now;
 shown=new Date(base.getFullYear(),base.getMonth()+offset,1,12);
 const y=shown.getFullYear(),m=shown.getMonth();
 const month=shown.toLocaleDateString('ru-RU',{month:'long'});
 cal.querySelector('h2').textContent=month[0].toUpperCase()+month.slice(1)+' '+y;
 const leading=(shown.getDay()+6-region.first)%7;
 const count=Math.ceil((leading+new Date(y,m+1,0).getDate())/7)*7;
 dates.replaceChildren();
 for(let i=0;i<7+count;i++){
   const cell=document.createElement('span'),weekday=(region.first+i)%7;
   if(weekday>=5)cell.classList.add('weekend');
   if(i<7){
     cell.classList.add('weekday');
     cell.textContent=['Пн','Вт','Ср','Чт','Пт','Сб','Вс'][weekday];
   }else{
     const d=new Date(y,m,i-6-leading,12);
     cell.textContent=d.getDate();
     if(d.getMonth()!==m)cell.classList.add('outside');
     if(shortDate(now)===shortDate(d))cell.setAttribute('aria-current','date');
   }
   dates.append(cell);
 }
}
dateBtn.onclick=()=>{
 const show=dateBtn.getAttribute('aria-expanded')!=='true';
 if(show)renderMonth();
 openPanel(show?'calendar':null);
};
el('prev-month').onclick=()=>renderMonth(-1);
el('next-month').onclick=()=>renderMonth(1);
el('today').onclick=()=>renderMonth();
document.addEventListener('astra-day',()=>{if(!cal.hidden)renderMonth()});
panels.push(['tab-style','tab-panel']);
const tabStyle=el('tab-style'),tabGrid=document.querySelector('.tab-grid');
const tabSides=['top','left','right','bottom'];
function markTabs(){
 let side='top';
 try{const saved=localStorage.getItem('tabSide');if(tabSides.includes(saved))side=saved}catch{}
 for(const b of tabGrid.children)b.setAttribute('aria-pressed',String(b.dataset.side===side));
}
tabStyle.onclick=()=>openPanel(tabStyle.getAttribute('aria-expanded')==='true'?null:'tab-panel');
tabSides.forEach((side,i)=>{
 const b=document.createElement('button');
 b.dataset.side=side;
 b.append(document.createElement('i'),['Сверху','Слева','Справа','Снизу'][i]);
 b.onclick=()=>{
  try{localStorage.setItem('tabSide',side)}catch{}
  markTabs();
  history.replaceState(null,'','#astra-tabs-'+side);
  setTimeout(()=>{if(location.hash==='#astra-tabs-'+side)history.replaceState(null,'',location.pathname)},350);
  openPanel(null);
  tabStyle.focus({preventScroll:true});
 };
 tabGrid.append(b);
});
markTabs();
addEventListener('storage',e=>{if(e.key==='tabSide')markTabs()});

;(()=>{
 const $=id=>document.getElementById("q"+id), nav=document.querySelector("#quick nav"), dialog=$("dialog");
 const key="astra.quick.v1",host=url=>new URL(url).hostname.replace(/^www\./,"");
 const icons=new Map([...nav.children].map(a=>[host(a.href),a.firstElementChild]));
 const defaults=[...nav.children].map(a=>({url:a.href,name:a.lastChild.textContent}));
 function parse(raw){
  const value=raw.trim();
  if(!value||/\s/.test(value))throw Error();
  const url=new URL(/^[a-z][a-z0-9+.-]*:/i.test(value)&&!/^[-.\w]+:\d+([/?#]|$)/.test(value)?value:"https://"+value);
  if(!["https:","http:"].includes(url.protocol)||url.username||url.password||!url.hostname)throw Error();
  return url.href;
 }
 function load(){
  try{
   const data=JSON.parse(localStorage.getItem(key));
   if(Array.isArray(data.hidden)&&Array.isArray(data.pins)&&data.pins.every(p=>parse(p.url)===p.url&&typeof p.name==="string"))return data;
  }catch{}
  return {pins:defaults.slice(),hidden:[],auto:true};
 }
 let state=load(), frequent=[],editing=null;
 function save(){
  localStorage.setItem(key,JSON.stringify(state));render();
 }
 function icon(url){
  const h=host(url);
  if(icons.has(h))return icons.get(h).cloneNode(true);
  const el=document.createElement("i");
  el.textContent=h[0].toUpperCase();el.style.background="hsl("+([...h].reduce((n,c)=>n+c.charCodeAt(0),0)%360)+" 52% 43%)";
  return el;
 }
 function items(){
  const blocked=new Set([...state.hidden,...state.pins.map(p=>host(p.url))]);
  return state.pins.concat(state.auto?frequent.filter(h=>!blocked.has(h)).map(h=>({name:h,url:"https://"+h+"/",auto:true})):[]).slice(0,8);
 }
 function render(){
  nav.replaceChildren();
  for(const p of items()){
   const a=document.createElement("a"),b=document.createElement("b");
   b.textContent=p.name;a.href=p.url;a.title=(p.auto?"Часто посещаемый · ":"")+p.url;
   if(p.auto)a.dataset.auto="";
   a.append(icon(p.url),b);nav.append(a);
  }
  $("add").hidden=state.pins.length>=8;
 }
 function manage(){
  $("fields").hidden=true;$("manage").hidden=false;
  $("title").textContent="Быстрый доступ · "+state.pins.length+"/8";
  $("rows").replaceChildren();
  items().forEach((p,i)=>{
   const row=document.createElement("div"),title=document.createElement("b");
   title.textContent=p.name;title.title=p.url;row.className="qrow";row.append(icon(p.url),title);
   function control(text,name,click,disabled=false){
    const btn=document.createElement("button");btn.textContent=text;btn.title=name;btn.setAttribute("aria-label",name+" · "+p.name);
    btn.disabled=disabled;btn.onclick=click;row.append(btn);
   }
   function move(to){state.pins.splice(to,0,...state.pins.splice(i,1));save();manage()}
   if(!p.auto){
    control("↑","Переместить выше",()=>move(i-1),i===0);
    control("↓","Переместить ниже",()=>move(i+1),i===state.pins.length-1);
   }
   control(p.auto?"＋":"✎",p.auto?"Закрепить":"Изменить",()=>edit(p));
   control("×",p.auto?"Скрыть":"Удалить",()=>{
    if(!p.auto)state.pins.splice(i,1);
    state.hidden=[...new Set([...state.hidden,host(p.url)])];save();manage();
   });
   $("rows").append(row);
  });
  $("new").hidden=state.pins.length>=8;$("auto").checked=state.auto;$("reset").hidden=!state.hidden.length;
  dialog.showModal();
 }
 function edit(p){
  editing=p;$("fields").hidden=false;$("manage").hidden=true;
  $("title").textContent=!p?"Добавить сайт":p.auto?"Закрепить сайт":"Изменить сайт";
  $("name").value=p?.name||"";$("url").value=p?.url||"";$("error").textContent="";
  dialog.showModal();$("name").focus();
 }
 $("save").onclick=()=>{
  let url;
  try{url=parse($("url").value)}catch{$("error").textContent="Укажи адрес сайта с HTTP или HTTPS.";return}
  if(state.pins.some(p=>p!==editing&&p.url===url)){$("error").textContent="Этот адрес уже добавлен.";return}
  const pin={url,name:$("name").value.trim()||host(url)};
  const index=state.pins.indexOf(editing);
  if(index>=0)state.pins[index]=pin;
  else if(state.pins.length<8)state.pins.push(pin);
  else return manage();
  save();dialog.close();
 };
 $("fields").onkeydown=e=>{if(e.key==="Enter"&&e.target.matches("input"))$("save").click()};
 $("reset").onclick=()=>{state.hidden=[];save();manage()};
 $("auto").onchange=()=>{state.auto=$("auto").checked;save();manage()};
 $("add").onclick=$("new").onclick=()=>edit(null);
 $("edit").onclick=$("back").onclick=manage;
 $("close").onclick=()=>dialog.close();
 addEventListener("storage",e=>{if(e.key===key||!e.key){state=load();render();if(dialog.open)manage()}});
 document.addEventListener("astra-frequent",e=>{
  frequent=e.detail.split(",").filter(h=>/^[a-z0-9.-]+$/.test(h));render();
  if(dialog.open&&!$("manage").hidden)manage();
 });
 render();
})();

