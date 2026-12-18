// Centro de control: ajustes de la tele con la estetica de Aureola OS
(()=>{
let abierto=false,editando=false,f=0,p=null,po=0,pila=[],D={},C=[];
const gb=b=>(b/1073741824).toFixed(1).replace(".",",")+" GB";
function lee(){D=JSON.parse(Tele.centro())}
function sub(t,o){if(p)pila.push([p,po]);p={t,o};po=0}
function cierraSub(){if(pila.length)[p,po]=pila.pop();else p=null}
const va=k=>()=>{if(!Tele.abrirSistema(k))aviso("Esta tele no me deja abrirlo")};
function tarjetas(){const du=D.discoTotal-D.discoLibre,ru=D.ramTotal-D.ramLibre,pv=Math.round(100*D.vol/D.volMax);
 const t=(i,s,b,x="")=>`<i>${i}</i><small>${s}</small><b>${b}</b>${x}`,bar=n=>`<div class="bar"><u style="width:${n}%"></u></div>`;
 C=[
 {w:1,h:t("🔊",editando?"← → para ajustar · OK para salir":"Volumen",pv,bar(pv)),ok:()=>{editando=true}},
 {h:t("🌐","Red · "+(D.internet?"internet bien":"sin internet"),esc(D.red)),ok:()=>sub("Red",[["Conexión",D.red],["Dirección IP",D.ip||"—"],["Internet",D.internet?"Conectado":"Sin conexión"],["Cambiar de red","›",va("red")]])},
 {h:t("🌙","Temporizador","Apagar a las…"),ok:va("temporizador")},
 {h:t("💾","Almacenamiento · "+gb(D.discoLibre)+" libres",gb(du).replace(" GB","")+" de "+gb(D.discoTotal),bar(100*du/D.discoTotal)),ok:()=>sub("Almacenamiento",[["En uso",gb(du)],["Libre",gb(D.discoLibre)],["Gestionar","›",va("almacenamiento")]])},
 {h:t("⚡","Memoria · "+gb(D.ramLibre)+" libres",gb(ru).replace(" GB","")+" de "+gb(D.ramTotal),bar(100*ru/D.ramTotal)),ok:()=>sub("Memoria",[["En uso",gb(ru)],["Libre",gb(D.ramLibre)],["Total",gb(D.ramTotal)]])},
 {h:t("📦","Aplicaciones","Gestionar"),ok:()=>sub("Aplicaciones",D.apps.map(a=>[a.nombre,"›",()=>sub(a.nombre,[["Abrir","›",()=>Tele.abrir(a.id)],["Información y desinstalar","›",()=>Tele.infoApp(a.id)]])]))},
 {h:t("🎨","Imagen","Brillo y modos"),ok:()=>{Centro.cierra();Pantalla.abre()}},
 {h:t("🔌","Entradas","HDMI y TDT"),ok:()=>sub("Entradas",D.entradas.map(e=>[e.nombre,"›",()=>{if(!Tele.entrada(e.id))aviso("No he podido cambiar de entrada")}]))},
 {h:t("🎧","Bluetooth y mandos","Dispositivos"),ok:va("bluetooth")},
 {h:t("ℹ️","Esta tele","Aureola OS 1.0"),ok:()=>sub("Esta tele",[["Modelo",D.modelo],["Android",D.android],["Encendida desde hace",Math.floor(D.min/60)+" h "+(D.min%60)+" min"],["Sistema operativo","Aureola OS"]])}];}
function pinta(){tarjetas();
 $("#cc-g").innerHTML=C.map((c,i)=>`<div class="cc${c.w?" w":""}${i==f&&!p?" f":""}${i==0&&editando?" e":""}">${c.h}</div>`).join("");
 $("#cc-and").classList.toggle("f",f==C.length&&!p);
 $("#cc-p").style.display=p?"block":"none";
 if(p){$("#cc-p h2").textContent=p.t;$("#cc-ops").innerHTML=p.o.map((o,i)=>`<div class="cco${i==po?" f":""}">${esc(o[0])}<span>${esc(o[1])}</span></div>`).join("");
  const e=$("#cc-ops").children[po];if(e)e.scrollIntoView({block:"nearest"})}
 $("#cc-hora").textContent=new Date().toLocaleTimeString(LOCAL,{hour:"2-digit",minute:"2-digit"})}
const R=[[0,0,1,2],[3,4,5,6],[7,8,9,9]],col=[0,2,3,0,1,2,3,0,1,2];
window.Centro={
 get abierto(){return abierto},
 abre(){lee();abierto=true;editando=false;f=0;p=null;pila=[];$("#cc").style.display="block";document.body.classList.add("cc-on");pinta()},
 cierra(){abierto=false;editando=false;p=null;pila=[];$("#cc").style.display="none";document.body.classList.remove("cc-on")},
 refresca(){if(abierto){lee();pinta()}},
 atras(){if(editando)editando=false;else if(p)cierraSub();else return this.cierra();pinta()},
 tecla(k,rep){
  if(p){if(k=="ArrowUp")po=Math.max(0,po-1);else if(k=="ArrowDown")po=Math.min(p.o.length-1,po+1);
   else if(k=="ArrowLeft")cierraSub();else if(k=="Enter"){if(rep)return;const a=p.o[po]&&p.o[po][2];if(a)a()}else return;return pinta()}
  if(editando){const paso=Math.max(1,Math.round(D.volMax/20));
   if(k=="ArrowLeft"||k=="ArrowRight"){D.vol=Math.max(0,Math.min(D.volMax,D.vol+(k=="ArrowLeft"?-paso:paso)));Tele.volumen(D.vol)}
   else if(k=="Enter"&&!rep)editando=false;return pinta()}
  const n=C.length;
  if(k=="ArrowRight")f=Math.min(n,f+1);else if(k=="ArrowLeft")f=Math.max(0,f-1);
  else if(k=="ArrowDown"||k=="ArrowUp"){if(f==n){if(k=="ArrowUp")f=8}else{let r=R.findIndex(x=>x.includes(f)),c=col[f];r+=k=="ArrowDown"?1:-1;if(r>2)f=n;else if(r>=0)f=R[r][c]}}
  else if(k=="Enter"){if(rep)return;if(f==n)return va("android")();C[f].ok()}else return;
  pinta()}};
})();
