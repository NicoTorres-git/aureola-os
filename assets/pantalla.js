// Panel de imagen: tira inferior. <- -> elige control, arriba/abajo cambia el valor.
(()=>{
let abierto=false,f=0,D={},antes=null,t,ocupado=false;
const SUELTOS=["backlight","contrast","saturation","sharpness","color_temperature"];
const MODOS=[[7,"Estándar"],[3,"Vívido"],[2,"Deporte"],[9,"Película"],[0,"Personalizado"]],
TEMP=[[1,"Cálido"],[3,"Estándar"],[2,"Frío"]];
const C=[{k:"mode",n:"Modo",i:"🎬",l:MODOS},{k:"backlight",n:"Brillo",i:"☀️",max:100,p:5},{k:"contrast",n:"Contraste",i:"🌓",max:100,p:5},
{k:"saturation",n:"Color",i:"🎨",max:100,p:5},{k:"sharpness",n:"Nitidez",i:"🔍",max:20,p:1},{k:"color_temperature",n:"Temperatura",i:"🌡️",l:TEMP},{n:"Dejarlo como estaba",i:"↩️"}];
function lee(){D=JSON.parse(Tele.imagen())}
function luego(){clearTimeout(t);t=setTimeout(()=>{if(abierto){lee();pinta()}},2500)}
function pinta(){$("#im-g").innerHTML=C.map((c,i)=>{let v="",b="";
 if(c.l){const o=c.l.find(x=>x[0]==D[c.k]);v=o?o[1]:"—"}else if(c.k){v=D[c.k];b=`<div class="bar"><u style="width:${Math.min(100,100*v/c.max)}%"></u></div>`}
 return`<div class="im${i==f?" f":""}"><i>${c.i}</i><small>${c.n}</small>${c.k?`<b>${esc(v)}</b>`:""}${b}</div>`}).join("");
 $("#im-ayuda").textContent=C[f].k?"← → elegir   ·   ↑ ↓ cambiar   ·   Atrás para salir":"OK para deshacer lo que has tocado"}
function pon(k,v){
 // Tocar un valor de un modo de fabrica hace saltar a Personalizado con otros numeros:
 // se pasa antes a Personalizado y se copian ahi los que se estan viendo.
 if(k!="mode"&&k!="backlight"&&D.mode!=0){
  const q=Object.assign({},D,{[k]:v,mode:0});if(!Tele.ponerImagen("mode",0))return aviso("La tele no me deja cambiar eso");
  ocupado=true;clearTimeout(t);D=q;pinta();
  return void setTimeout(()=>{for(const x of SUELTOS)Tele.ponerImagen(x,q[x]);ocupado=false;luego()},1500)}
 if(!Tele.ponerImagen(k,v))return aviso("La tele no me deja cambiar eso");D[k]=v;pinta();luego()}
function deshaz(){const a=antes;pon("mode",a.mode);
 // el modo carga sus valores de fabrica: los sueltos se reponen despues
 setTimeout(()=>{for(const k of ["backlight","contrast","saturation","sharpness","color_temperature"]){lee();if(D[k]!=a[k])Tele.ponerImagen(k,a[k])}lee();if(abierto)pinta()},2500);
 aviso("Como estaba")}
window.Pantalla={
 get abierto(){return abierto},
 abre(){lee();antes=Object.assign({},D);abierto=true;f=0;$("#im").style.display="block";document.body.classList.add("cc-on");pinta()},
 cierra(){if(!abierto)return;abierto=false;clearTimeout(t);$("#im").style.display="none";document.body.classList.remove("cc-on")},
 tecla(k,rep){const c=C[f];
  if(k=="ArrowLeft"||k=="ArrowRight"){f=(f+(k=="ArrowLeft"?C.length-1:1))%C.length;return pinta()}
  if(k=="Enter"){if(!c.k&&!rep&&!ocupado)deshaz();return}
  if((k!="ArrowUp"&&k!="ArrowDown")||!c.k)return;
  if(ocupado)return;
  const s=k=="ArrowUp"?1:-1;
  if(c.l){if(rep)return;let j=c.l.findIndex(x=>x[0]==D[c.k]);j=(j+s+c.l.length)%c.l.length;return pon(c.k,c.l[j][0])}
  const v=Math.max(0,Math.min(c.max,D[c.k]+s*c.p));if(v!=D[c.k])pon(c.k,v)}};
})();
