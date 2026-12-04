// Browser-only adapter: official eSignet plugin and visual effects.
// All authorization transactions, profile state and UI/business logic are Java.
import { init } from '@mosip/sign-in-with-esignet';
import '@fontsource/space-grotesk/400.css';
import '@fontsource/space-grotesk/600.css';
import '@fontsource/barlow-condensed/700.css';
const reduced = matchMedia('(prefers-reduced-motion: reduce)');
window.driveNextMount = async (host, json, usePar, label, retry) => {
  const element = host.querySelector('#sign-in-with-esignet');
  if (!element) return;
  const oidcConfig = JSON.parse(json);
  oidcConfig.code_challenge = async () => ({
    code_challenge: await host.$server.activate(), code_challenge_method: 'S256'
  });
  if (usePar) {
    oidcConfig.par_callback = async () => await host.$server.pushAuthorization();
    oidcConfig.par_callback_timeout = 12000;
  }
  try {
    element.textContent = '';
    await init({oidcConfig, buttonConfig:{shape:'soft_edges',labelText:label,logoPath:'/esignet-logo.png',width:'100%'},signInElement:element});
  } catch {
    const button = document.createElement('button'); button.type = 'button'; button.className='primary';
    button.textContent = retry; button.onclick = () => host.$server.retrySignIn(); element.replaceChildren(button);
  }
};
window.driveNextFinish = host => requestAnimationFrame(() => requestAnimationFrame(() => host.$server.finish()));
window.driveNextVideo = video => {
  video.muted = true; video.loop = true; video.playsInline = true;
  const sync=()=>{if(reduced.matches||document.hidden) video.pause();else video.play().catch(()=>{});};
  sync(); document.addEventListener('visibilitychange',sync);reduced.addEventListener('change',sync);
  const observer=new MutationObserver(()=>{if(!video.isConnected){document.removeEventListener('visibilitychange',sync);reduced.removeEventListener('change',sync);observer.disconnect();video.pause();}});
  observer.observe(document.body,{subtree:true,childList:true});
};
window.driveNextDepth = card => {
  card.addEventListener('pointermove', e=>{if(reduced.matches||e.pointerType==='touch')return;const r=card.getBoundingClientRect();card.style.setProperty('--rx',-(e.clientY-r.top-r.height/2)/35+'deg');card.style.setProperty('--ry',(e.clientX-r.left-r.width/2)/35+'deg');});
  const reset=()=>{card.style.setProperty('--rx','0deg');card.style.setProperty('--ry','0deg');};
  card.addEventListener('pointerleave',reset);card.addEventListener('blur',reset);
};
window.driveNextIntro = host => {
  if(reduced.matches||host.querySelector('.race-intro'))return;
  try{if(sessionStorage.getItem('drivenext:cinema-intro:v2'))return;sessionStorage.setItem('drivenext:cinema-intro:v2','seen');}catch{return;}
  const intro=document.createElement('div');intro.className='race-intro';
  // Static, developer-authored welcome overlay; no personal values inserted.
  intro.innerHTML='<button type="button" class="intro-skip">Skip intro</button><div class="intro-fire" aria-hidden="true"></div><div class="intro-title" role="status" aria-label="Welcome to MOSIP Experience Center"><span class="intro-kicker">A NEW WORLD OF MOBILITY</span><div aria-hidden="true"></div></div><span class="intro-bottom">MOSIP EXPERIENCE CENTER / DRIVENEXT</span>';
  'Welcome to MOSIP Experience Center'.split(' ').forEach((word,i)=>{const span=document.createElement('span');span.className='intro-word';span.style.animationDelay=1.4+i*.18+'s';span.textContent=word+' ';intro.querySelector('.intro-title div').append(span);});
  host.append(intro);host.querySelector('.cinema-film')?.classList.add('cinema-opening');
  const close=()=>{intro.remove();host.querySelector('.cinema-film')?.classList.remove('cinema-opening');};
  intro.querySelector('button').onclick=close;setTimeout(close,7400);
};
