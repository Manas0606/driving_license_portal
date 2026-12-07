import * as T from 'three';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';

/* Rendering only: no identity information, storage, requests or auth events. */
const TAU=Math.PI*2;
const clamp=(n,a,b)=>Math.min(b,Math.max(a,n));
const smooth=(a,b,x)=>{const k=clamp((x-a)/(b-a),0,1);return k*k*(3-2*k)};
function rng(seed){return ()=>{seed=(1664525*seed+1013904223)>>>0;return seed/4294967296}}
function mesh(g,m,parent,x=0,y=0,z=0){const o=new T.Mesh(g,m);o.position.set(x,y,z);parent.add(o);return o}
function group(parent,x=0,y=0,z=0){const o=new T.Group();o.position.set(x,y,z);parent.add(o);return o}
function mat(color,metalness=0,roughness=.6,emissive=0,emissiveIntensity=0){return new T.MeshStandardMaterial({color,metalness,roughness,emissive,emissiveIntensity})}
function ball(parent,r,m,x=0,y=0,z=0,sx=1,sy=1,sz=1){const o=mesh(new T.SphereGeometry(r,40,28),m,parent,x,y,z);o.scale.set(sx,sy,sz);return o}
function box(parent,w,h,d,m,x=0,y=0,z=0){return mesh(new T.BoxGeometry(w,h,d),m,parent,x,y,z)}
function cyl(parent,a,b,h,m,x=0,y=0,z=0,n=32){return mesh(new T.CylinderGeometry(a,b,h,n),m,parent,x,y,z)}
function ring(parent,r,t,m,x=0,y=0,z=0){return mesh(new T.TorusGeometry(r,t,10,96),m,parent,x,y,z)}
function texture(kind,seed=1){
 const c=document.createElement('canvas');c.width=1024;c.height=512;const ctx=c.getContext('2d'),im=ctx.createImageData(c.width,c.height);
 const random=rng(seed),grid=new Float32Array(128*64);for(let i=0;i<grid.length;i++)grid[i]=random();
 const sample=(x,y,f)=>{x=x*f;y=y*f;const ix=Math.floor(x),iy=Math.floor(y),u=x-ix,v=y-iy;const a=u*u*(3-2*u),b=v*v*(3-2*v);const p=(i,j)=>grid[((j%64+64)%64)*128+((i%128+128)%128)];return (p(ix,iy)*(1-a)+p(ix+1,iy)*a)*(1-b)+(p(ix,iy+1)*(1-a)+p(ix+1,iy+1)*a)*b};
 for(let y=0;y<512;y++)for(let x=0;x<1024;x++){
 const u=x/1024,v=y/512,n=.55*sample(u*16,v*8,1)+.27*sample(u*16,v*8,2)+.12*sample(u*16,v*8,4)+.06*sample(u*16,v*8,8);
 const d=(random()-.5)*16,lat=Math.abs(v-.5)*2;let rgb;
 if(kind==='earth'){const h=n+.08*Math.sin(u*TAU*3+v*6)-lat*.06;if(lat>.88)rgb=[205,224,232];else if(h>.51){const arid=sample(u*12,v*6,2);rgb=arid>.57?[160,133,86]:[65+65*h,92+68*h,60+30*h]}else rgb=[12+25*n,41+64*n,87+96*n];const cloud=sample(u*15+v*3,v*10,3)*.65+sample(u*15,v*10,5)*.35;if(cloud>.63){const a=clamp((cloud-.63)*4,0,.88);rgb=rgb.map((k,i)=>k*(1-a)+[231,242,250][i]*a)}}
 else if(kind==='sun')rgb=[255,95+140*n,8+100*n];
 else if(kind==='gas') {const b=.5+.5*Math.sin(v*85+3*n);rgb=[145+75*b,94+75*b,66+87*b]}
 else if(kind==='water')rgb=[12+28*n,60+80*n,102+95*n];
 else if(kind==='mars')rgb=[110+90*n,43+75*n,28+45*n];
 else rgb=[55+120*n,60+105*n,70+105*n];
 const i=(y*1024+x)*4;im.data[i]=rgb[0]+d;im.data[i+1]=rgb[1]+d;im.data[i+2]=rgb[2]+d;im.data[i+3]=255}
 ctx.putImageData(im,0,0);const tex=new T.CanvasTexture(c);tex.colorSpace=T.SRGBColorSpace;tex.wrapS=T.RepeatWrapping;return tex;
}
function glowTexture(){const c=document.createElement('canvas');c.width=c.height=128;const x=c.getContext('2d'),g=x.createRadialGradient(64,64,1,64,64,64);g.addColorStop(0,'rgba(255,255,255,1)');g.addColorStop(.15,'rgba(255,255,255,.7)');g.addColorStop(.5,'rgba(255,255,255,.12)');g.addColorStop(1,'rgba(255,255,255,0)');x.fillStyle=g;x.fillRect(0,0,128,128);return new T.CanvasTexture(c)}
function lightSprite(parent,tex,color,size,x,y,z){const s=new T.Sprite(new T.SpriteMaterial({map:tex,color,transparent:true,depthWrite:false,blending:T.AdditiveBlending}));s.scale.set(size,size,1);s.position.set(x,y,z);parent.add(s);return s}
function orbit(parent,r,color=0x668bc2){const pts=[];for(let i=0;i<=128;i++){const a=i/128*TAU;pts.push(new T.Vector3(Math.cos(a)*r,0,Math.sin(a)*r))}const o=new T.Line(new T.BufferGeometry().setFromPoints(pts),new T.LineBasicMaterial({color,transparent:true,opacity:.28}));parent.add(o);return o}
function atmosphere(parent,r,color){return mesh(new T.SphereGeometry(r*1.035,48,32),new T.ShaderMaterial({uniforms:{tint:{value:new T.Color(color)}},vertexShader:'varying vec3 n; varying vec3 v; void main(){vec4 p=modelViewMatrix*vec4(position,1.); n=normalize(normalMatrix*normal);v=normalize(-p.xyz);gl_Position=projectionMatrix*p;}',fragmentShader:'uniform vec3 tint; varying vec3 n; varying vec3 v; void main(){float a=pow(1.-abs(dot(normalize(n),normalize(v))),3.);gl_FragColor=vec4(tint,a*.65);}',transparent:true,depthWrite:false,blending:T.AdditiveBlending,side:T.FrontSide}),parent)}
function craft(parent,glow){
 const g=group(parent),metal=mat(0x9bb3d5,.87,.25),dark=mat(0x283a56,.7,.3),trim=mat(0x7eeeff,.3,.25,0x36c9ff,1.8),skin=mat(0x94bd95,.05,.65),black=mat(0x080e18,.35,.13);
 ball(g,1,metal,0,0,0,1.65,.25,.88);ball(g,.85,dark,0,-.13,0,1.5,.25,.84);
 const rim=ring(g,1.05,.025,trim,0,-.03,0);rim.rotation.x=Math.PI/2;rim.scale.set(1.45,.8,1);
 for(const side of [-1,1]){const wing=box(g,1.25,.12,.53,metal,side*1.03,0,.1);wing.rotation.y=side*.27;const pod=ball(g,.35,dark,side*1.08,-.12,.55,.55,.5,1.2);box(g,.34,.08,.09,trim,side*1.08,-.1,.84);lightSprite(g,glow,0x4c94ff,.95,side*1.08,-.15,.9)}
 const cabin=group(g,0,.2,-.08);ball(cabin,.54,dark,0,-.09,0,1,.32,.85);
 // Pilot is physically positioned in the cockpit, behind the transparent canopy.
 ball(cabin,.18,mat(0x354b61,.25,.5),0,.03,0,.85,1.15,.7);
 ball(cabin,.23,skin,0,.28,0,.77,1.07,.78);
 for(const s of [-1,1]){const eye=ball(cabin,.079,black,s*.085,.3,-.151,1,.58,.35);eye.rotation.z=s*.24;eye.position.z=-.151;const arm=ball(cabin,.085,skin,s*.16,.01,-.12,.6,.7,1.4)}
 box(cabin,.38,.045,.12,trim,0,.015,-.23);
 ball(cabin,.55,new T.MeshPhysicalMaterial({color:0x92dfff,metalness:.15,roughness:.12,transparent:true,opacity:.22,depthWrite:false,clearcoat:1,side:T.FrontSide}),0,.11,0,1,.78,.88);
 cyl(g,.24,.33,.13,dark,0,-.25,0);const thr=lightSprite(g,glow,0x4ddfff,1.65,0,-.32,0);g.userData.thr=thr;
 // Additional surface panels, recessed vents, bolts and illuminated engine nozzles.
 for(const side of [-1,1]){
   for(let i=0;i<7;i++){const v=box(g,.055,.025,.17,dark,side*(.63+i*.1),.19,.22+i*.035);v.rotation.y=side*.12;}
   for(let i=0;i<5;i++)ball(g,.022,metal,side*(.45+i*.17),.18,-.35+i*.035);
   const nozzle=cyl(g,.18,.23,.24,dark,side*1.03,-.12,.88,24);nozzle.rotation.x=Math.PI/2;
   const e=ring(g,.16,.022,trim,side*1.03,-.12,1.0);
   lightSprite(g,glow,0x66cfff,.8,side*1.03,-.12,1.04);
 }
 const collar=ring(cabin,.53,.023,metal,0,.07,0);collar.rotation.x=Math.PI/2;collar.scale.set(1,.88,1);
 g.userData.cabin=cabin;
 return g;
}
function rock(parent,material,random,r){const geo=new T.IcosahedronGeometry(r,2),p=geo.attributes.position;for(let i=0;i<p.count;i++){const v=new T.Vector3().fromBufferAttribute(p,i);const k=1+.15*Math.sin(v.x*9+v.y*4)+.12*Math.cos(v.z*7-v.x*2);v.multiplyScalar(k);p.setXYZ(i,v.x,v.y,v.z)}geo.computeVertexNormals();const a=mesh(geo,material,parent);a.rotation.set(random()*3,random()*3,random()*3);return a}

/** Continuous Design 02 scene. The renderer never reads portal state or personal data. */
class MosilandOrbital extends HTMLElement {
 connectedCallback(){
  if(this.started||matchMedia('(prefers-reduced-motion: reduce)').matches)return;
  this.started=true;this.frame=requestAnimationFrame(()=>{try{this.initialize()}catch(e){this.stop()}});
 }
 initialize(){
  if(!this.isConnected)return;
  const renderer=new T.WebGLRenderer({antialias:true,alpha:true,powerPreference:'high-performance'});
  this.renderer=renderer;renderer.setPixelRatio(Math.min(devicePixelRatio||1,1.8));renderer.outputColorSpace=T.SRGBColorSpace;renderer.toneMapping=T.ACESFilmicToneMapping;renderer.toneMappingExposure=1.15;renderer.setClearColor(0x030510,0);
  this.append(renderer.domElement);
  const scene=new T.Scene(),camera=new T.PerspectiveCamera(43,1,.1,250);this.scene=scene;
  const room=new RoomEnvironment();const pmrem=new T.PMREMGenerator(renderer);this.environment=pmrem.fromScene(room,.05);scene.environment=this.environment.texture;room.dispose();pmrem.dispose();scene.environmentIntensity=.66;
  const hemi=new T.HemisphereLight(0xa9ccff,0x191630,.7);scene.add(hemi);
  const sun=new T.DirectionalLight(0xffe8cc,3.5);sun.position.set(-12,10,7);scene.add(sun);
  const rim=new T.DirectionalLight(0x56a9ff,2.7);rim.position.set(12,2,-6);scene.add(rim);
  const violet=new T.DirectionalLight(0xb49aff,1.3);violet.position.set(2,-5,6);scene.add(violet);
  const random=rng(721),glow=glowTexture();this.glow=glow;
  const pos=[],colors=[];
  for(let i=0;i<2800;i++){const a=random()*TAU,z=random()*2-1,rad=65+random()*95,k=Math.sqrt(1-z*z);pos.push(rad*k*Math.cos(a),rad*z,rad*k*Math.sin(a));const c=new T.Color().setHSL(.51+random()*.22,.18+random()*.42,.53+random()*.43);colors.push(c.r,c.g,c.b)}
  const starGeo=new T.BufferGeometry();starGeo.setAttribute('position',new T.Float32BufferAttribute(pos,3));starGeo.setAttribute('color',new T.Float32BufferAttribute(colors,3));
  const stars=new T.Points(starGeo,new T.PointsMaterial({size:.23,map:glow,vertexColors:true,transparent:true,depthWrite:false,blending:T.AdditiveBlending}));scene.add(stars);
  const earthTex=texture('earth',72),rockTex=texture('rock',8),gasTex=texture('gas',31);this.textures=[earthTex,rockTex,gasTex];
  for(const t of this.textures)t.anisotropy=Math.min(8,renderer.capabilities.getMaxAnisotropy());
  const world=group(scene,0,.25,-3);
  const sphere=new T.SphereGeometry(3.15,96,64);
  const planet=mesh(sphere,new T.MeshStandardMaterial({map:earthTex,roughness:.78,metalness:.03,bumpMap:earthTex,bumpScale:.035}),world);
  const atmo=atmosphere(world,3.15,0x75c8ff);
  // A second, slightly elevated cloud layer with independently moving clouds.
  const cloudCanvas=document.createElement('canvas');cloudCanvas.width=1024;cloudCanvas.height=512;
  const cx=cloudCanvas.getContext('2d'),cloud=cx.createImageData(1024,512);
  const cr=rng(331),grid=new Float32Array(64*32);for(let i=0;i<grid.length;i++)grid[i]=cr();
  const sample=(u,v)=>{const x=u*64,y=v*32,a=Math.floor(x),b=Math.floor(y),fx=x-a,fy=y-b,k=fx*fx*(3-2*fx),l=fy*fy*(3-2*fy),p=(i,j)=>grid[((j%32+32)%32)*64+((i%64+64)%64)];return (p(a,b)*(1-k)+p(a+1,b)*k)*(1-l)+(p(a,b+1)*(1-k)+p(a+1,b+1)*k)*l;};
  for(let y=0;y<512;y++)for(let x=0;x<1024;x++){const u=x/1024,v=y/512,n=.55*sample(u,v)+.28*sample(u*2+.1,v*2)+.17*sample(u*4,v*4);const i=(y*1024+x)*4;cloud.data[i]=220;cloud.data[i+1]=237;cloud.data[i+2]=250;cloud.data[i+3]=Math.round(clamp((n-.56)*440,0,165));}
  cx.putImageData(cloud,0,0);const ct=new T.CanvasTexture(cloudCanvas);ct.colorSpace=T.SRGBColorSpace;ct.wrapS=T.RepeatWrapping;this.textures.push(ct);
  const clouds=mesh(new T.SphereGeometry(3.18,96,64),new T.MeshStandardMaterial({map:ct,transparent:true,depthWrite:false,roughness:.96,opacity:.87}),world);
  const band=group(world);band.rotation.set(.98,0,.45);
  for(let i=0;i<17;i++){const radius=3.58+i*.115;const geometry=new T.RingGeometry(radius,radius+.08,180);const ringMat=new T.MeshStandardMaterial({color:i%4===0?0xcdd8df:0x809bb5,transparent:true,opacity:.13+(i%5)*.037,side:T.DoubleSide,depthWrite:false,roughness:.8});mesh(geometry,ringMat,band)}
  const moonPivot=group(world);moonPivot.rotation.z=.34;const moon=ball(moonPivot,.58,new T.MeshStandardMaterial({map:rockTex,bumpMap:rockTex,bumpScale:.11,roughness:1}),5,0,0);
  const distant=ball(scene,1.28,new T.MeshStandardMaterial({map:gasTex,color:0xc3b5d4,roughness:.9}),-8,4,-19);
  lightSprite(scene,glow,0x548dff,12,0,0,-7);
  const belt=group(scene);const rockM=new T.MeshStandardMaterial({map:rockTex,bumpMap:rockTex,bumpScale:.15,roughness:.94,metalness:.1});
  const asteroids=[];
  for(let i=0;i<22;i++){const a=rock(belt,rockM,random,.13+random()*.49);asteroids.push({a,phase:random()*TAU,r:4.4+random()*6,y:(random()-.5)*5,rate:.035+random()*.085,spin:.1+random()*.3})}
  const ship=craft(scene,glow);ship.scale.setScalar(1.36);
  // Foreground transport flies a continuous elliptical path around the planet.
  const shipTrail=lightSprite(scene,glow,0x2e77ff,2,0,0,0);
  const beacon=lightSprite(scene,glow,0xffdcb6,2.4,-6,4,-7);
  const resize=()=>{const w=this.clientWidth,h=this.clientHeight;if(w>0&&h>0){renderer.setSize(w,h,false);camera.aspect=w/h;camera.updateProjectionMatrix();}};
  this.observer=new ResizeObserver(resize);this.observer.observe(this);resize();
  const start=performance.now();let last=0;
  const frame=now=>{if(!this.isConnected)return;this.frame=requestAnimationFrame(frame);if(document.hidden||now-last<25)return;last=now;
   const t=(now-start)/1000,portrait=camera.aspect<.9,offset=portrait?.7:2.65;
   world.position.x=offset;world.position.y=portrait?1.4:.25;
   planet.rotation.y=t*.055;clouds.rotation.y=t*.068;clouds.rotation.z=.045;moonPivot.rotation.y=t*.105;
   moon.rotation.y=t*.08;distant.rotation.y=t*.035;band.rotation.z=.45+Math.sin(t*.12)*.035;
   for(const {a,phase,r,y,rate,spin} of asteroids){const angle=phase+t*rate;a.position.set(offset+Math.cos(angle)*r,y+Math.sin(angle*.7)*.6,Math.sin(angle)*r-3);a.rotation.x=t*spin;a.rotation.y=t*spin*.7;}
   const angle=t*.27+.7;
   ship.position.set(offset+Math.cos(angle)*4.7,world.position.y-.65+Math.sin(angle)*1.2,Math.sin(angle)*3.9+.8);
   ship.rotation.y=-angle+.25;ship.rotation.z=Math.sin(t*.7)*.10;ship.rotation.x=.08+Math.cos(t*.5)*.06;
   ship.userData.thr.material.opacity=.72+.23*Math.sin(t*5);shipTrail.position.copy(ship.position).add(new T.Vector3(0,-.42,.32));shipTrail.material.opacity=.3+.14*Math.sin(t*3);
   beacon.material.opacity=.65+.2*Math.sin(t*.7);stars.rotation.y=t*.002;
   camera.position.set(Math.sin(t*.12)*.38,1.9+Math.sin(t*.16)*.24,portrait?19:15.5);
   camera.lookAt(portrait?0:0,portrait?.35:0,-1.1);
   renderer.render(scene,camera);
   if(!this.hasAttribute('data-ready'))this.setAttribute('data-ready','');
  };
  this.frame=requestAnimationFrame(frame);
  renderer.domElement.addEventListener('webglcontextlost',this.lost=e=>{e.preventDefault();this.stop()},{once:true});
 }
 disconnectedCallback(){this.stop()}
 stop(){
  cancelAnimationFrame(this.frame);this.observer?.disconnect();this.removeAttribute('data-ready');
  if(this.scene){const geos=new Set(),mats=new Set(),texs=new Set(this.textures||[]);this.scene.traverse(o=>{if(o.geometry)geos.add(o.geometry);if(o.material)for(const m of Array.isArray(o.material)?o.material:[o.material]){mats.add(m);for(const v of Object.values(m))if(v?.isTexture)texs.add(v)}});geos.forEach(g=>g.dispose());mats.forEach(m=>m.dispose());texs.forEach(t=>t.dispose());}
  this.glow?.dispose();this.environment?.dispose();if(this.renderer){this.renderer.domElement.removeEventListener('webglcontextlost',this.lost);this.renderer.dispose();this.renderer.domElement.remove();}
  this.scene=null;this.renderer=null;this.started=false;
 }
}
if(!customElements.get('mosiland-orbital'))customElements.define('mosiland-orbital',MosilandOrbital);
