import React, {useEffect, useRef, useState} from 'react';
import * as THREE from 'three';

const INTRO_KEY='drivenext:racing-intro:v1';
const words='Welcome to MOSIP Experience Center'.split(' ');
function shouldIntroduce(){
 if(window.matchMedia('(prefers-reduced-motion: reduce)').matches)return false;
 try{return !sessionStorage.getItem(INTRO_KEY);}catch{return false;}
}

// Procedural geometry stays sharp at any viewport size; no remote model requests.
function sportsCar(color){
 const car=new THREE.Group();
 const paint=new THREE.MeshPhysicalMaterial({color,metalness:.8,roughness:.24,clearcoat:1});
 const dark=new THREE.MeshStandardMaterial({color:0x080e19,metalness:.65,roughness:.25});
 function box(w,h,d,x,y,z,material){const mesh=new THREE.Mesh(new THREE.BoxGeometry(w,h,d),material);mesh.position.set(x,y,z);car.add(mesh);return mesh;}
 box(1.85,.38,4,0,.55,0,paint);box(1.72,.24,1.4,0,.76,-1.15,paint);
 const cabin=box(1.48,.52,1.7,0,.99,.1,dark);cabin.rotation.x=-.1;
 box(1.5,.08,1.2,0,1.29,.25,paint);box(1.95,.08,.38,0,1.08,1.65,dark);
 for(const x of [-.7,.7])box(.07,.35,.08,x,.9,1.65,dark);
 const wheels=[];
 for(const x of [-.94,.94])for(const z of [-1.24,1.25]){
  const wheel=new THREE.Mesh(new THREE.CylinderGeometry(.39,.39,.26,20),dark);wheel.rotation.z=Math.PI/2;wheel.position.set(x,.4,z);car.add(wheel);wheels.push(wheel);
  const rim=new THREE.Mesh(new THREE.CylinderGeometry(.25,.25,.275,12),new THREE.MeshStandardMaterial({color:0xabbccc,metalness:1,roughness:.3}));rim.rotation.z=Math.PI/2;rim.position.copy(wheel.position);car.add(rim);
 }
 const head=new THREE.MeshBasicMaterial({color:0xd5faff});const tail=new THREE.MeshBasicMaterial({color:0xff381e});
 for(const x of [-.63,.63]){box(.47,.08,.04,x,.7,-2.02,head);box(.48,.09,.04,x,.7,2.02,tail);}
 box(1.4,.04,3.5,0,.24,0,new THREE.MeshBasicMaterial({color}));
 car.userData.wheels=wheels;return car;
}

export default function RacingWorld({subdued=false}){
 const mount=useRef(null);
 const [intro,setIntro]=useState(()=>!subdued&&shouldIntroduce());
 const [paused,setPaused]=useState(()=>window.matchMedia('(prefers-reduced-motion: reduce)').matches);
 const [available,setAvailable]=useState(true);
 const introRef=useRef(intro),pausedRef=useRef(paused);
 useEffect(()=>{introRef.current=intro;if(intro){try{sessionStorage.setItem(INTRO_KEY,'seen');}catch{}const timer=setTimeout(()=>setIntro(false),8100);return()=>clearTimeout(timer);}},[intro]);
 useEffect(()=>{pausedRef.current=paused;},[paused]);
 useEffect(()=>{
  const media=window.matchMedia('(prefers-reduced-motion: reduce)');
  const change=()=>{setPaused(media.matches);if(media.matches)setIntro(false);};
  media.addEventListener('change',change);return()=>media.removeEventListener('change',change);
 },[]);
 useEffect(()=>{
  const host=mount.current;let renderer;
  try{renderer=new THREE.WebGLRenderer({antialias:true,alpha:true,powerPreference:'low-power'});}catch{setAvailable(false);setIntro(false);return;}
  renderer.setPixelRatio(Math.min(window.devicePixelRatio,2));renderer.setClearColor(0x060b14,1);renderer.toneMapping=THREE.ACESFilmicToneMapping;
  host.appendChild(renderer.domElement);
  const scene=new THREE.Scene();scene.fog=new THREE.FogExp2(0x070d18,.018);
  const camera=new THREE.PerspectiveCamera(48,1,.1,220);
  scene.add(new THREE.HemisphereLight(0xa6dbff,0x080914,3));
  const light=new THREE.DirectionalLight(0xb5eaff,5);light.position.set(-8,12,-10);scene.add(light);
  const warm=new THREE.PointLight(0xff6933,90,35);warm.position.set(8,5,5);scene.add(warm);
  const ground=new THREE.Mesh(new THREE.PlaneGeometry(230,260),new THREE.MeshStandardMaterial({color:0x080f1c,metalness:.6,roughness:.36}));ground.rotation.x=-Math.PI/2;ground.position.z=-75;scene.add(ground);
  const road=new THREE.Mesh(new THREE.PlaneGeometry(15,240),new THREE.MeshStandardMaterial({color:0x172131,metalness:.7,roughness:.28}));road.rotation.x=-Math.PI/2;road.position.set(0,.01,-75);scene.add(road);
  const lines=[];
  for(let i=0;i<48;i++)for(const x of [-2.5,2.5]){const line=new THREE.Mesh(new THREE.PlaneGeometry(.09,2.7),new THREE.MeshBasicMaterial({color:0x87a3b8}));line.rotation.x=-Math.PI/2;line.position.set(x,.025,15-i*5);scene.add(line);lines.push(line);}
  for(const x of [-7.2,7.2]){const edge=new THREE.Mesh(new THREE.BoxGeometry(.07,.06,220),new THREE.MeshBasicMaterial({color:x<0?0x36e5ff:0xff7542}));edge.position.set(x,.08,-75);scene.add(edge);}
  const city=new THREE.Group();scene.add(city);
  for(let i=0;i<66;i++){const side=i%2?1:-1,h=3+(i*13%23),z=18-Math.floor(i/2)*6;const tower=new THREE.Mesh(new THREE.BoxGeometry(3,h,3),new THREE.MeshStandardMaterial({color:0x101b2b,metalness:.4,roughness:.5}));tower.position.set(side*(12+i%5*3),h/2,z);city.add(tower);const strip=new THREE.Mesh(new THREE.BoxGeometry(.04,h,.04),new THREE.MeshBasicMaterial({color:side<0?0x176a87:0x9f4a37}));strip.position.set(tower.position.x-side*1.52,h/2,z+1.52);city.add(strip);}
  const a=sportsCar(0x26d7f3),b=sportsCar(0xf26431);scene.add(a,b);
  const sparks=new THREE.Group();scene.add(sparks);
  for(let i=0;i<55;i++){const p=new THREE.Mesh(new THREE.TetrahedronGeometry(.045+(i%4)*.02),new THREE.MeshBasicMaterial({color:i%3?0xff7624:0xffd48a}));sparks.add(p);}
  let frame,last=0,time=0,start=null;
  const resize=()=>{const w=host.clientWidth,h=host.clientHeight;renderer.setSize(w,h);camera.aspect=w/h;camera.updateProjectionMatrix();};resize();
  const observer=new ResizeObserver(resize);observer.observe(host);
  function draw(now){
   frame=requestAnimationFrame(draw);if(document.hidden){last=now;return;}const dt=Math.min((now-last)/1000,.05);last=now;if(!pausedRef.current)time+=dt;if(start===null)start=now;
   const opening=introRef.current&&!pausedRef.current,elapsed=(now-start)/1000;
   camera.position.set(10,6.5,14);camera.lookAt(-1,0,-12);
   a.position.set(-2.4+Math.sin(time*.65)*.3,0,-2+Math.sin(time*.8)*1.5);b.position.set(2.4,0,-7+Math.sin(time*.8+2)*3);
   a.rotation.set(0,0,0);b.rotation.set(0,0,0);
   if(opening&&elapsed<2.8){const p=Math.min(elapsed/2.8,1);a.position.set(-17+17*p,Math.sin(p*Math.PI)*3.7,-3);b.position.set(17-17*p,Math.sin(p*Math.PI)*4.5,-5);a.rotation.set(0,-Math.PI/2,p*.28);b.rotation.set(0,Math.PI/2,-p*.28);camera.position.set(0,5,20);camera.lookAt(0,1,-4);}
   for(const line of lines)line.position.z=((line.position.z+dt*(pausedRef.current?0:26)+225)%240)-225;
   sparks.visible=opening&&elapsed>2.3&&elapsed<4.2;
   sparks.children.forEach((p,i)=>{const age=Math.max(0,elapsed-2.3),angle=i*2.399;p.position.set(Math.cos(angle)*age*(2+i%7),1+Math.sin(angle)*age*5,-4+Math.sin(i)*age*4);p.scale.setScalar(Math.max(.1,1-age*.45));});
   renderer.render(scene,camera);
  }
  frame=requestAnimationFrame(draw);
  const lost=e=>{e.preventDefault();setAvailable(false);setIntro(false);};renderer.domElement.addEventListener('webglcontextlost',lost);
  return()=>{cancelAnimationFrame(frame);observer.disconnect();renderer.domElement.removeEventListener('webglcontextlost',lost);const geometries=new Set(),materials=new Set();scene.traverse(o=>{if(o.geometry)geometries.add(o.geometry);if(o.material)materials.add(o.material);});geometries.forEach(g=>g.dispose());materials.forEach(m=>m.dispose());renderer.dispose();renderer.domElement.remove();};
 },[]);
 return <><div className={'racing-world'+(subdued?' racing-subdued':'')} aria-hidden="true"><div ref={mount} className="racing-canvas"/><div className="racing-shade"/></div>
 {!subdued&&available&&<button className="motion-toggle" onClick={()=>{setPaused(!paused);setIntro(false);}} aria-pressed={paused}>{paused?'Play scene':'Pause scene'}</button>}
 {intro&&<div className="race-intro"><button className="intro-skip" onClick={()=>setIntro(false)}>Skip intro</button><div className="intro-fire" aria-hidden="true"/><div className="intro-title" role="status" aria-label={words.join(' ')}><span className="intro-kicker" aria-hidden="true">IGNITE YOUR NEXT CHAPTER</span><div aria-hidden="true">{words.map((word,i)=><span className="intro-word" key={word} style={{animationDelay:`${2.5+i*.16}s`}}>{word} </span>)}</div></div></div>}
 </>;
}
