import * as T from 'three';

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
 const g=group(parent),metal=mat(0x9bb3d5,.72,.25),dark=mat(0x283a56,.7,.3),trim=mat(0x7eeeff,.3,.25,0x36c9ff,1.8),skin=mat(0x94bd95,.05,.65),black=mat(0x080e18,.35,.13);
 ball(g,1,metal,0,0,0,1.65,.25,.88);ball(g,.85,dark,0,-.13,0,1.5,.25,.84);
 const rim=ring(g,1.05,.025,trim,0,-.03,0);rim.rotation.x=Math.PI/2;rim.scale.set(1.45,.8,1);
 for(const side of [-1,1]){const wing=box(g,1.25,.12,.53,metal,side*1.03,0,.1);wing.rotation.y=side*.27;const pod=ball(g,.35,dark,side*1.08,-.12,.55,.55,.5,1.2);box(g,.34,.08,.09,trim,side*1.08,-.1,.84);lightSprite(g,glow,0x4c94ff,.95,side*1.08,-.15,.9)}
 const cabin=group(g,0,.2,-.08);ball(cabin,.54,dark,0,-.09,0,1,.32,.85);
 // Pilot is physically positioned in the cockpit, behind the transparent canopy.
 ball(cabin,.18,mat(0x354b61,.25,.5),0,.03,0,.85,1.15,.7);
 ball(cabin,.23,skin,0,.28,0,.77,1.07,.78);
 for(const s of [-1,1]){const eye=ball(cabin,.079,black,s*.085,.3,-.151,1,.58,.35);eye.rotation.z=s*.24;const arm=ball(cabin,.085,skin,s*.16,.01,-.12,.6,.7,1.4)}
 box(cabin,.38,.045,.12,trim,0,.015,-.23);
 ball(cabin,.55,new T.MeshPhysicalMaterial({color:0x92dfff,metalness:.15,roughness:.12,transparent:true,opacity:.22,depthWrite:false,clearcoat:1,side:T.FrontSide}),0,.11,0,1,.78,.88);
 cyl(g,.24,.33,.13,dark,0,-.25,0);const thr=lightSprite(g,glow,0x4ddfff,1.65,0,-.32,0);g.userData.thr=thr;return g;
}
function astronaut(parent){
 const g=group(parent),white=mat(0xe1e9ee,.18,.55),joint=mat(0x314253,.2,.7),glass=mat(0x214a78,.7,.12),led=mat(0x8defff,0,.3,0x36e4ff,1.2);
 ball(g,.32,white,0,.83,0,.78,1.05,.6);box(g,.38,.47,.25,joint,0,.83,.25);box(g,.25,.13,.035,led,0,.85,-.21);
 ball(g,.24,white,0,1.24,0);ball(g,.212,glass,0,1.26,-.09,1,.78,.75);
 const limbs=[];for(const s of [-1,1]){const arm=group(g,s*.26,1,0);cyl(arm,.085,.085,.35,white,0,-.15,0);ball(arm,.09,joint,0,-.34,0);ball(arm,.095,white,0,-.4,-.01);arm.rotation.z=s*.3;const leg=group(g,s*.13,.58,0);cyl(leg,.105,.09,.43,white,0,-.2,0);ball(leg,.09,joint,0,-.4,0);box(leg,.19,.15,.29,joint,0,-.49,-.04);limbs.push([arm,leg,s])}g.userData.limbs=limbs;return g;
}
function rock(parent,material,random,r){const geo=new T.IcosahedronGeometry(r,2),p=geo.attributes.position;for(let i=0;i<p.count;i++){const v=new T.Vector3().fromBufferAttribute(p,i);const k=1+.15*Math.sin(v.x*9+v.y*4)+.12*Math.cos(v.z*7-v.x*2);v.multiplyScalar(k);p.setXYZ(i,v.x,v.y,v.z)}geo.computeVertexNormals();const a=mesh(geo,material,parent);a.rotation.set(random()*3,random()*3,random()*3);return a}
function terrain(parent,material,water=false){
 const geo=new T.PlaneGeometry(100,100,128,128);geo.rotateX(-Math.PI/2);
 const p=geo.attributes.position;for(let i=0;i<p.count;i++){const x=p.getX(i),z=p.getZ(i);p.setY(i,water?0:.32*Math.sin(x*.3)*Math.cos(z*.22)+.18*Math.sin(x*.8+z*.4))}
 geo.computeVertexNormals();const o=mesh(geo,material,parent,0,-2.8,0);return o;
}
class MosilandSpace extends HTMLElement {
 connectedCallback(){if(this._start||matchMedia('(prefers-reduced-motion: reduce)').matches)return;this._start=true;this._frame=requestAnimationFrame(()=>{try{this.initialize()}catch(e){this.stop();}})}
 initialize(){
 if(!this.isConnected)return;
 const renderer=new T.WebGLRenderer({alpha:false,antialias:true,powerPreference:'high-performance'});this.renderer=renderer;
 renderer.setPixelRatio(Math.min(devicePixelRatio||1,1.65));renderer.outputColorSpace=T.SRGBColorSpace;renderer.toneMapping=T.ACESFilmicToneMapping;renderer.toneMappingExposure=1.15;renderer.setClearColor(0x03040d);
 this.appendChild(renderer.domElement);
 const scene=new T.Scene(),camera=new T.PerspectiveCamera(46,1,.1,350);this.scene=scene;this.camera=camera;
 scene.add(new T.HemisphereLight(0xb9d8ff,0x18233c,1.65));const key=new T.DirectionalLight(0xffe5c8,3.1);key.position.set(-8,10,7);scene.add(key);const fill=new T.DirectionalLight(0x78baff,1.7);fill.position.set(10,3,-8);scene.add(fill);
 const random=rng(847),glow=glowTexture();this.glow=glow;
 const pos=[],colors=[];for(let i=0;i<2200;i++){const phi=random()*TAU,z=random()*2-1,rad=85+random()*80,a=Math.sqrt(1-z*z);pos.push(rad*a*Math.cos(phi),rad*z,rad*a*Math.sin(phi));const c=new T.Color().setHSL(.53+random()*.18,.3+random()*.5,.52+random()*.43);colors.push(c.r,c.g,c.b)}const geo=new T.BufferGeometry();geo.setAttribute('position',new T.Float32BufferAttribute(pos,3));geo.setAttribute('color',new T.Float32BufferAttribute(colors,3));const stars=new T.Points(geo,new T.PointsMaterial({size:.36,map:glow,vertexColors:true,transparent:true,depthWrite:false,blending:T.AdditiveBlending}));scene.add(stars);
 for(let i=0;i<12;i++)lightSprite(scene,glow,i%2?0x352181:0x104a83,65+random()*70,(random()-.5)*140,(random()-.5)*75,-90-random()*20);
 const tex={earth:texture('earth',8),rock:texture('rock',12),mars:texture('mars',42),gas:texture('gas',5),sun:texture('sun',88),water:texture('water',19)};this.textures=Object.values(tex);
 const earthM=new T.MeshStandardMaterial({map:tex.earth,roughness:.85,metalness:.02});const rockM=new T.MeshStandardMaterial({map:tex.rock,bumpMap:tex.rock,bumpScale:.18,roughness:1});
 const chapters=Array.from({length:5},()=>group(scene));const [solar,earth,warp,ocean,landing]=chapters;chapters.forEach(o=>o.visible=false);
 const sun=ball(solar,1.15,new T.MeshBasicMaterial({map:tex.sun,color:0xffc97c}),0,0,0);const sunGlow=lightSprite(solar,glow,0xff8e31,6,0,0,0);const pl=[];
 const info=[[1.8,.16,0x9b9ba0,tex.rock],[2.45,.24,0xe2ac73,null],[3.25,.34,0xffffff,tex.earth],[4.1,.25,0xffffff,tex.mars],[5.2,.69,0xffffff,tex.gas],[6.55,.56,0xd5b187,tex.gas],[7.8,.38,0x6dc1cf,null],[9,.38,0x4364ce,null]];
 info.forEach(([r,size,color,map],i)=>{orbit(solar,r);const pivot=group(solar);const body=group(pivot,r,0,0);ball(body,size,new T.MeshStandardMaterial({color,map,roughness:.9}));if(i===2)atmosphere(body,size,0x62bbff);if(i===5){const sr=ring(body,size*1.7,.025,mat(0xd4c9a7,.1,.9));sr.rotation.x=Math.PI/2;sr.rotation.y=.25}pl.push({pivot,body,speed:.36/(1+i*.35),phase:i*1.23})});
 const little=craft(pl[2].body,glow);little.scale.setScalar(.11);
 const globe=group(earth,2,0,0);ball(globe,2.65,earthM);atmosphere(globe,2.65,0x5dbfff);const earthOrbit=group(earth,2,0,0);orbit(earthOrbit,3.8,0x83d9ff);earthOrbit.rotation.x=.28;const pilot=craft(earthOrbit,glow);pilot.scale.setScalar(.78);
 const moon=ball(earth,.55,rockM,6,2,-3);
 const warpShip=craft(warp,glow);warpShip.position.set(2,.1,0);warpShip.scale.setScalar(1.7);
 const rocks=[];for(let i=0;i<36;i++){const o=rock(warp,rockM,random,.16+random()*.9);rocks.push({o,x:(random()-.5)*19,y:(random()-.5)*12,z:random()*42,spin:random()*.8+.2})}
 const streakPos=new Float32Array(160*6),streakGeo=new T.BufferGeometry();streakGeo.setAttribute('position',new T.BufferAttribute(streakPos,3));const streaks=new T.LineSegments(streakGeo,new T.LineBasicMaterial({color:0x9dcfff,transparent:true,opacity:.55}));warp.add(streaks);const streakData=Array.from({length:160},()=>[(random()-.5)*35,(random()-.5)*23,random()*80]);
 const waterM=new T.MeshPhysicalMaterial({color:0x1a789e,roughness:.24,metalness:.38,clearcoat:1,clearcoatRoughness:.13});const sea=terrain(ocean,waterM,true);
 const horizon=ball(ocean,3.4,new T.MeshStandardMaterial({map:tex.gas,color:0xb1c5d7,roughness:.9}),9,6,-23);
 const station=group(ocean,2,-1.5,-1),steel=mat(0xa6b8cf,.7,.3),dark=mat(0x263951,.55,.4),cyan=mat(0x9beeff,.1,.3,0x42ceff,1.7);
 box(station,6,.32,3.5,steel);box(station,5.8,.25,3.3,dark,0,-.28,0);box(station,5.5,.025,3.25,dark,0,.19,0);
 for(const x of [-2.7,2.7])box(station,.04,.055,3.2,cyan,x,.21,0);
 box(station,1.5,1.2,1.2,steel,-1.8,.76,-.5);box(station,1.35,.45,.04,mat(0x5bc8e4,.5,.15,0x237caa,.45),-1.8,1,-1.12);
 box(station,.15,2.5,.15,steel,2.4,1.2,.3);box(station,1.65,.18,.18,steel,1.65,2.4,.3);box(station,.3,.25,.35,dark,.85,2.2,.3);
 const docking=craft(ocean,glow);docking.scale.setScalar(.85);
 const beam=cyl(ocean,.035,.07,1.5,cyan,0,0,0,12);const beamLight=lightSprite(ocean,glow,0x6ceaff,.9,0,0,0);
 const land=terrain(landing,rockM);for(let i=0;i<22;i++){const a=rock(landing,rockM,random,.2+random()*.55);a.position.set((random()-.5)*30,-2.6,(random()-.5)*24)}
 const distant=ball(landing,4,new T.MeshStandardMaterial({map:tex.mars,color:0xc8a7cc,roughness:.9}),9,7,-27);
 const arrival=craft(landing,glow);arrival.scale.setScalar(1.15);arrival.rotation.y=-.3;
 const crew=[astronaut(landing),astronaut(landing)];crew.forEach(x=>x.scale.setScalar(.85));
 const gateway=group(landing,6,-.6,-1);ring(gateway,1.65,.13,steel);ring(gateway,1.5,.045,cyan);const gateLight=lightSprite(gateway,glow,0x6b9dff,4,0,0,0);box(gateway,3.6,.15,1.6,dark,0,-1.75,0);
 const resize=()=>{const w=this.clientWidth,h=this.clientHeight;if(w>0&&h>0){renderer.setSize(w,h,false);camera.aspect=w/h;camera.updateProjectionMatrix()}};this.observer=new ResizeObserver(resize);this.observer.observe(this);resize();
 const start=performance.now();let last=0;
 const render=(now)=>{if(!this.isConnected)return;this._frame=requestAnimationFrame(render);if(document.hidden||now-last<25)return;last=now;
 const t=(now-start)/1000,idx=Math.floor(t/8)%5,local=t%8;chapters.forEach((o,i)=>o.visible=i===idx);
 const aspect=camera.aspect,portrait=aspect<1;let target=new T.Vector3(),cam=new T.Vector3();
 if(idx===0){pl.forEach(({pivot,body,speed,phase},i)=>{pivot.rotation.y=t*speed+phase;body.rotation.y=t*.19});little.position.set(Math.cos(t*2)*.58,.06,Math.sin(t*2)*.58);little.rotation.y=-t*2;sun.rotation.y=t*.08;sunGlow.material.opacity=.8+.13*Math.sin(t*2);cam.set(0,portrait?20:16,portrait?27:23);target.set(portrait?0:-2.5,0,0)}
 else if(idx===1){globe.rotation.y=t*.18;const a=local/8*TAU;pilot.position.set(Math.cos(a)*3.8,.4,Math.sin(a)*3.8);pilot.rotation.y=-a+Math.PI*.6;pilot.userData.thr.material.opacity=.7+.25*Math.sin(t*5);moon.rotation.y=t*.1;cam.set(0,3,portrait?19:14);target.set(portrait?1:-.8,0,0)}
 else if(idx===2){warpShip.rotation.z=.12*Math.sin(t*1.5);warpShip.rotation.y=-.22+.15*Math.sin(t);warpShip.position.y=.3*Math.sin(t*2);rocks.forEach(({o,x,y,z,spin})=>{o.position.set(x,y,((z+local*9)%42)-29);o.rotation.x=t*spin;o.rotation.y=t*spin*.7});streakData.forEach(([x,y,z],i)=>{const d=((z+local*22)%80)-60;streakPos.set([x,y,d,x,y,d+4],i*6)});streakGeo.attributes.position.needsUpdate=true;cam.set(0,2,portrait?16:12);target.set(portrait?1:-1,0,-3)}
 else if(idx===3){const p=sea.geometry.attributes.position;for(let i=0;i<p.count;i++){const x=p.getX(i),z=p.getZ(i);p.setY(i,.085*Math.sin(x*.8+t*1.5)+.055*Math.cos(z*1.2-t*1.1))}p.needsUpdate=true;if(Math.floor(t*10)%3===0)sea.geometry.computeVertexNormals();station.position.y=-1.5+.08*Math.sin(t*2);const dock=smooth(0,2.5,local),leave=smooth(6.5,8,local);docking.position.set(2.5-5*(1-dock)+leave*6, .7+3*(1-dock)+leave*2,-1);docking.rotation.y=-.25;const fueling=local>2.7&&local<6.5;beam.visible=beamLight.visible=fueling;const from=new T.Vector3(2.85,station.position.y+2.2,-.7),to=docking.position.clone().add(new T.Vector3(.4,0,0));const delta=to.clone().sub(from);beam.position.copy(from).addScaledVector(delta,.5);beam.scale.y=delta.length()/1.5;beam.quaternion.setFromUnitVectors(new T.Vector3(0,1,0),delta.normalize());beamLight.position.copy(from).lerp(to,(t*2)%1);horizon.rotation.y=t*.06;cam.set(0,3,portrait?19:14);target.set(portrait?1:-1,-.6,-1)}
 else {const down=smooth(0,2.8,local);arrival.position.set(1.5,2.2-3.5*down,-1.5);crew.forEach((o,i)=>{const active=smooth(2.5+i*.3,3.5+i*.3,local),jump=Math.abs(Math.sin((local-3)*2+i))*1.05*active;o.visible=active>0;o.position.set(1.8+i*1.4+active*1.4,-2.7+jump,1.1+i*.6);o.rotation.z=.08*Math.sin(t*3+i);for(const [arm,leg,s] of o.userData.limbs){arm.rotation.x=s*Math.sin(t*3)*.35;leg.rotation.x=-s*Math.sin(t*3)*.28}});gateLight.material.opacity=.55+.2*Math.sin(t*2);distant.rotation.y=t*.04;cam.set(0,2.5,portrait?20:15);target.set(portrait?1:-1,-.5,-1)}
 camera.position.copy(cam);camera.lookAt(target);stars.rotation.y=t*.003;
 const fade=Math.min(smooth(0,.4,local),1-smooth(7.6,8,local));renderer.domElement.style.opacity=String(.55+.45*fade);renderer.render(scene,camera);if(!this.hasAttribute('data-ready'))this.setAttribute('data-ready','');
 };
 this._frame=requestAnimationFrame(render);renderer.domElement.addEventListener('webglcontextlost',this._lost=e=>{e.preventDefault();this.stop()},{once:true});
 }
 disconnectedCallback(){this.stop()}
 stop(){cancelAnimationFrame(this._frame);this.observer?.disconnect();this.removeAttribute('data-ready');if(this.scene){const geos=new Set(),mats=new Set(),texs=new Set(this.textures||[]);this.scene.traverse(o=>{if(o.geometry)geos.add(o.geometry);if(o.material)for(const m of Array.isArray(o.material)?o.material:[o.material]){mats.add(m);for(const v of Object.values(m))if(v?.isTexture)texs.add(v)}});geos.forEach(g=>g.dispose());mats.forEach(m=>m.dispose());texs.forEach(t=>t.dispose());this.glow?.dispose();}if(this.renderer){this.renderer.domElement.removeEventListener('webglcontextlost',this._lost);this.renderer.dispose();this.renderer.domElement.remove();}this.renderer=null;this.scene=null;this._start=false}
}
if(!customElements.get('mosiland-space'))customElements.define('mosiland-space',MosilandSpace);
