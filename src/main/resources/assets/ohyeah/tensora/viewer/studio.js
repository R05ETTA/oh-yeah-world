'use strict';
const $=id=>document.getElementById(id), assets=window.TENSORA;
const faces={smile:'微笑',joy:'开心',cry:'大哭',annoyed:'不满',angry:'生气',pout:'委屈',near_cry:'快哭了',
 cd_default:'默认',ck_joy:'开心',cm_pout:'委屈',cn_near_cry:'快哭了',co_tears:'含泪',cf_cry:'大哭'};
const common=['smile','joy','cry','annoyed','angry','pout','near_cry'];
const spec={
 adult:['成年','成年天素罗',common,['ears','scarf','feet'],'猫耳、围巾可独立切换。叼物挂点随动作移动，物品由游戏加载。'],
 strong:['强壮','强壮天素罗',common,['ears','scarf','feet'],'与成年共用骨架单位。同框时按 1.5 倍显示。攻击预览仅展示模型动作。'],
 baby:['幼年','幼年天素罗',['cd_default','ck_joy','cm_pout','cn_near_cry','co_tears','cf_cry'],['blink','feet'],'可叠加眨眼。切换至含泪时，会自动显示对应的眼睛和泪珠。'],
 egg:['活卵','天素罗卵',['cd_default','cm_pout','cf_cry'],['blink','shell'],'透明壳可单独隐藏。预览使用近似高光，实际效果由模组按观察方向计算。']
};
const titles={idle:'待机',walk:'走路',sit_down:'坐下',sit:'坐姿待机',stand_up:'站起',lay:'翻倒与起身',nibble:'进食',delight:'开心进食',carry:'叼物行走',swipe:'挥击',rock_40:'无脚球摇晃',ram:'冲撞',sword_pair:'双连斩',axe_slam:'劈砍',idle_bm:'待机 BM',move_bm:'移动 BM',idle_bn:'待机 BN',move_bn:'移动 BN',idle_bo:'待机 BO',move_bo:'移动 BO',blink_once:'眨眼',blink_pair:'连续眨眼',blink_idle:'自然眨眼',hurt:'受击',hurt_sit:'坐姿受击',startle:'受惊',soothe:'安抚',soothe_sit:'坐姿安抚',rock:'无脚球摇晃',rest:'静止'};
const props={ears:'猫耳',scarf:'围巾',feet:'脚球',blink:'眨眼',shell:'卵壳'};
const sizes={adult:1,strong:1.5,baby:.625,egg:.37/.855};
const state={}, ids=Object.keys(spec);
for(const id of ids)state[id]={id,face:spec[id][2][0],feet:true,scarf:false,ears:false,shell:true,blink:true,
 clip:Object.keys(assets[id].clips)[0],time:0};
const pressed=(b,value)=>b.setAttribute('aria-pressed',String(value));
function button(box,label,fn,on){
 const b=document.createElement('button');b.textContent=label;b.onclick=fn;pressed(b,on);box.append(b);return b;
}
const canvas=$('scene');
let current='adult',yaw=23,pitch=8,zoom=1,family=false,auto=false,play=!matchMedia('(prefers-reduced-motion: reduce)').matches,loop=true;
let changed=true,render=null,prev=0;
const dirty=()=>{changed=true};
const duration=s=>assets[s.id].clips[s.clip]?.[0]||0;
const cap=(x,a,b)=>Math.max(a,Math.min(b,x));
const view=()=>{for(const b of document.querySelectorAll('[data-angle]'))pressed(b,Math.abs(yaw-Number(b.dataset.angle))<.01);pressed($('auto'),auto);dirty()};
function camera(angle=23,tilt=8){yaw=angle;pitch=tilt;zoom=1;auto=false;view()}
function playing(){
 $('play').textContent=play?'Ⅱ':'▶';$('play').ariaLabel=play?'暂停':'播放';pressed($('repeat'),loop);dirty();
}
function timeline(s){
 const d=duration(s);
 $('seek').disabled=!d;$('seek').value=d?s.time/d*1000:0;
 $('time').textContent=s.time.toFixed(2)+' / '+d.toFixed(2)+' s';
}
function buttons(){
 const s=state[current];
 for(const key of ['faces','props'])$(key).replaceChildren();
 for(const k of spec[current][2])button($('faces'),faces[k],()=>{s.face=k;buttons();dirty()},s.face===k);
 for(const k of spec[current][3])button($('props'),props[k],()=>{s[k]=!s[k];buttons();dirty()},s[k]);
}
function select(id){
 current=id;const s=state[id],a=assets[id],num=ids.indexOf(id)+1;
 for(const b of $('models').children)pressed(b,b.dataset.id===id);
 $('number').textContent='0'+num;
 $('label').textContent=family?'TENSORA   /   04':'0'+num+'   /   '+id.toUpperCase();
 $('name').textContent=spec[id][1];$('help').textContent=spec[id][4];
 $('counts').textContent=(id==='egg'?(a.count-1)+' 方块 + 1 壳':a.count+' 方块')+' · '+spec[id][2].length+' 表情 · '+Object.keys(a.clips).length+' 动作';
 const module='Tensora_'+id[0].toUpperCase()+id.slice(1)+'.bbmodel';
 $('get').href='models/'+id+'/'+module;$('get').download=module;
 $('anim').replaceChildren();
 for(const k of ['rest',...Object.keys(a.clips)])$('anim').add(new Option(titles[k]+'   ·   '+k,k));
 $('anim').value=s.clip;$('take').textContent=titles[s.clip];
 buttons();playing();timeline(s);
}
for(const k of ids){
 const b=button($('models'),spec[k][0],()=>select(k),false);b.dataset.id=k;
 const img=document.createElement('img');img.src='previews/'+k+'.png';img.alt='';b.prepend(img);
}
$('anim').onchange=()=>{
 const s=state[current],old=s.clip;s.clip=$('anim').value;s.time=0;
 if(s.clip.startsWith('rock'))s.feet=false;
 else if(old.startsWith('rock'))s.feet=true;
 if(s.clip.startsWith('blink')&&!['cd_default','cm_pout','cn_near_cry','co_tears'].includes(s.face))s.face='cd_default';
 play=s.clip!=='rest';select(current);
};
$('family').onclick=()=>{family=!family;pressed($('family'),family);$('family').textContent=family?'返回单体':'同框看比例';camera(family?8:23);select(current)};
$('reset').onclick=()=>camera(family?8:23);canvas.ondblclick=$('reset').onclick;
$('auto').onclick=()=>{auto=!auto;view()};
for(const b of document.querySelectorAll('[data-angle]'))b.onclick=()=>camera(+b.dataset.angle,0);
$('seek').oninput=()=>{const s=state[current];s.time=duration(s)*$('seek').value/1000;play=false;playing();timeline(s)};
$('repeat').onclick=()=>{loop=!loop;playing()};
$('play').onclick=()=>{
 const s=state[current];
 if(!duration(s)) {s.clip=Object.keys(assets[current].clips)[0];play=true;select(current);return}
 if(s.time>=duration(s))s.time=0;
 play=!play;playing();
};
let drag=null;
canvas.onpointerdown=e=>{canvas.setPointerCapture(e.pointerId);drag=[e.clientX,e.clientY];auto=false;view()};
canvas.onpointermove=e=>{
 if(!drag)return;
 yaw=(yaw+(e.clientX-drag[0])*.48)%360;pitch=cap(pitch+(e.clientY-drag[1])*.46,-89,89);
 drag=[e.clientX,e.clientY];view();
};
canvas.onlostpointercapture=canvas.onpointercancel=()=>{drag=null};
canvas.onwheel=e=>{e.preventDefault();zoom=cap(zoom*Math.exp(-.001*e.deltaY),.5,2.7);dirty()};
canvas.onkeydown=e=>{
 if(e.key===' '){$('play').click();e.preventDefault();return}
 if(!e.key.startsWith('Arrow'))return;
 e.preventDefault();yaw+=(e.key==='ArrowRight'?10:e.key==='ArrowLeft'?-10:0);pitch=cap(pitch+(e.key==='ArrowDown'?5:e.key==='ArrowUp'?-5:0),-89,89);view()
};
function layout(){
 const w=canvas.width,h=canvas.height;
 if(!family){
  const s=state[current],full=s.id==='baby'?16:s.id==='egg'?21.2:s.ears?22:20;
  const fit=['lay','rock_40','rock'].includes(s.clip)?1.17:1;
  return [{...s,yaw,pitch,x:0,y:h*.009,size:zoom*Math.min(w*.78,h*(canvas.clientWidth < 480 ? .68 : .747))/(full*fit)}];
 }
 const u=zoom*Math.min(w/70,h/40);
 return ['strong','adult','baby','egg'].map((id,i)=>{
  const s=state[id],t=sizes[id],height=id==='baby'?8:id==='egg'?10.6:s.ears?10.8:10;
  return {...s,yaw,pitch,x:u*[-20.5,1.4,15.8,26.7][i],y:u*(t*height-14.2)*Math.cos(pitch*Math.PI/180),size:t*u};
 });
}
function frame(now){
 const dt=prev?Math.min(.1,(now-prev)/1000):0;prev=now;
 if(auto){yaw=(yaw+dt*25)%360;view()}
 if(play){
  for(const k of family?ids:[current]){
   const s=state[k],d=duration(s);if(!d)continue;s.time+=dt;
   if(s.time>=d){if(loop)s.time%=d;else {s.time=d;if(k===current){play=false;playing()}}}
  }
  timeline(state[current]);dirty();
 }
 if(changed){
  const ratio=Math.min(devicePixelRatio||1,2);
  const w=Math.round(canvas.clientWidth*ratio),h=Math.round(canvas.clientHeight*ratio);
  if(canvas.width!==w||canvas.height!==h){canvas.width=w;canvas.height=h}
  render(layout());changed=false;
 }
 requestAnimationFrame(frame);
}
select(current);view();new ResizeObserver(dirty).observe(canvas);
createStudio(canvas,assets).then(fn=>{render=fn;requestAnimationFrame(frame)}).catch(e=>{$('fallback').hidden=false;$('error').textContent=e.message;console.error(e)});
