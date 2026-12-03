import React,{useEffect,useRef,useState} from 'react';
import {useTranslation} from 'react-i18next';
import './RacingSignIn.css';

const motionQuery='(prefers-reduced-motion: reduce)';
const poster='/media/racing-signin-poster.webp';
const clip='/media/racing-signin-loop.mp4';

export default function RacingSignIn(){
 const {t}=useTranslation();
 const video=useRef(null);
 const [reduced,setReduced]=useState(()=>window.matchMedia(motionQuery).matches);
 const [failed,setFailed]=useState(false);
 useEffect(()=>{
  const media=window.matchMedia(motionQuery);
  const change=()=>setReduced(media.matches);
  media.addEventListener('change',change);
  return()=>media.removeEventListener('change',change);
 },[]);
 useEffect(()=>{
  const element=video.current;
  if(!element)return;
  let active=true;
  const sync=()=>{
   if(document.hidden||reduced){element.pause();return;}
   element.play().catch(error=>{
    if(active&&!document.hidden&&error.name!=='AbortError')setFailed(true);
   });
  };
  sync();
  document.addEventListener('visibilitychange',sync);
  return()=>{active=false;document.removeEventListener('visibilitychange',sync);element.pause();};
 },[reduced,failed]);
 return <section className="racing-signin" aria-busy="true" aria-labelledby="racing-signin-heading">
  <div className="racing-signin-media" aria-hidden="true">
   {!reduced&&!failed&&<video ref={video} muted loop playsInline autoPlay preload="auto" poster={poster} src={clip} onError={()=>{console.warn('DriveNext approved racing clip unavailable; showing its poster.');setFailed(true);}}/>}
  </div>
  {!reduced&&<div className="racing-signin-speed" aria-hidden="true"><i/><i/><i/></div>}
  <div className="racing-signin-shade" aria-hidden="true"/>
  <div className="racing-signin-copy" role="status" aria-live="polite">
   <div className="racing-signin-kicker">{t('SECURE ACCESS')}<span aria-hidden="true"/></div>
   <h2 id="racing-signin-heading">{t('Completing secure sign-in…')}</h2>
   <p>{t('Verifying your identity')}</p>
   <div className="racing-signin-track" aria-hidden="true"><span/></div>
  </div>
 </section>;
}
