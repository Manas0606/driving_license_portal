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
