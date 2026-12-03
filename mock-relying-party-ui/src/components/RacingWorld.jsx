import React,{useEffect,useRef,useState} from 'react';
const INTRO_KEY='drivenext:cinema-intro:v2';
const words='Welcome to MOSIP Experience Center'.split(' ');
const reduced=()=>window.matchMedia('(prefers-reduced-motion: reduce)').matches;
function firstVisit(){try{return !reduced()&&!sessionStorage.getItem(INTRO_KEY);}catch{return false;}}

export default function RacingWorld({subdued=false}){
 const video=useRef(null);
 const [intro,setIntro]=useState(()=>!subdued&&firstVisit());
 const [paused,setPaused]=useState(reduced);
 const [failed,setFailed]=useState(false);
 useEffect(()=>{
  if(!intro)return;
  try{sessionStorage.setItem(INTRO_KEY,'seen');}catch{}
  const timer=setTimeout(()=>setIntro(false),7400);
  return()=>clearTimeout(timer);
 },[intro]);
 useEffect(()=>{
  const media=window.matchMedia('(prefers-reduced-motion: reduce)');
  const changed=()=>{setPaused(media.matches);if(media.matches)setIntro(false);};
  media.addEventListener('change',changed);return()=>media.removeEventListener('change',changed);
 },[]);
 useEffect(()=>{
  const element=video.current;if(!element)return;
  const sync=()=>{if(paused||document.hidden)element.pause();else element.play().catch(()=>setPaused(true));};
  sync();document.addEventListener('visibilitychange',sync);
  return()=>document.removeEventListener('visibilitychange',sync);
 },[paused]);
 return <><div className={'cinema-background'+(subdued?' cinema-subdued':'')} aria-hidden="true"><div className="cinema-aura"/><div className="cinema-grid"/></div>
 {!subdued&&<><div className={'cinema-film'+(intro?' cinema-opening':'')} aria-hidden="true"><video ref={video} muted loop playsInline preload="metadata" poster="/media/racing-poster.jpg" onError={()=>{setFailed(true);setPaused(true);}}><source src="/media/racing.mp4" type="video/mp4"/></video><div className="film-shade"/><div className="film-grain"/></div><button className="motion-toggle" disabled={failed} aria-pressed={paused} onClick={()=>{setPaused(!paused);setIntro(false);}}>{failed?'Still image mode':paused?'Play racing film':'Pause racing film'}</button></>}
 {intro&&<div className="race-intro"><button className="intro-skip" onClick={()=>setIntro(false)}>Skip intro</button><div className="intro-fire" aria-hidden="true"/><div className="intro-title" role="status" aria-label={words.join(' ')}><span className="intro-kicker" aria-hidden="true">A NEW WORLD OF MOBILITY</span><div aria-hidden="true">{words.map((word,i)=><span className="intro-word" key={word} style={{animationDelay:`${1.4+i*.18}s`}}>{word} </span>)}</div></div><span className="intro-bottom">MOSIP EXPERIENCE CENTER / DRIVENEXT</span></div>}
 </>;
}

export function DepthCard({children,className='',...props}){
 const ref=useRef(null);
 function move(event){if(reduced()||event.pointerType==='touch')return;const el=ref.current,rect=el.getBoundingClientRect();el.style.setProperty('--rx',`${-(event.clientY-rect.top-rect.height/2)/35}deg`);el.style.setProperty('--ry',`${(event.clientX-rect.left-rect.width/2)/35}deg`);}
 function reset(){ref.current.style.setProperty('--rx','0deg');ref.current.style.setProperty('--ry','0deg');}
 return <button ref={ref} className={className+' depth-card'} onPointerMove={move} onPointerLeave={reset} onBlur={reset} {...props}>{children}</button>;
}
