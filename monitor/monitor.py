#!/usr/bin/env python3
"""Graficas en vivo de CPU, RAM y procesos de la MiTV (por adb). Solo escucha en 127.0.0.1.
Uso: python3 monitor.py   ->   http://127.0.0.1:8977   (Ctrl+C para parar)"""
import json, re, subprocess, http.server
import os
TV = os.environ.get("AUREOLA_TV", "192.168.1.50:5555")
CMD = "head -1 /proc/stat; top -b -n 2 -d 1 -m 10 -s 2 -o PID,%CPU,RES,ARGS; head -1 /proc/stat; grep -E 'MemTotal|MemAvailable' /proc/meminfo"

def leer():
    try:
        out = subprocess.run(["adb", "-s", TV, "shell", CMD], capture_output=True, text=True, timeout=12).stdout
        cpus = [list(map(int, l.split()[1:9])) for l in out.splitlines() if l.startswith("cpu ")]
        a, b = cpus[0], cpus[1]
        dt, di = sum(b) - sum(a), (b[3] + b[4]) - (a[3] + a[4])
        mem = {k: int(v) // 1024 for k, v in re.findall(r"(MemTotal|MemAvailable):\s+(\d+)", out)}
        procs = []
        for l in re.split(r"(?m)^.*PID.*ARGS.*$", out)[-1].splitlines():
            m = re.match(r"\s*(\d+)\s+([\d.]+)\s+(\S+)\s+(.+)", l)
            if m and not m[4].startswith("top "):
                procs.append({"cpu": round(float(m[2]) / 4, 1), "ram": m[3], "nombre": m[4].strip()[:60]})
        return {"ok": True, "cpu": round(100 * (1 - di / max(dt, 1))), "total": mem["MemTotal"],
                "usada": mem["MemTotal"] - mem["MemAvailable"], "procs": procs[:8]}
    except Exception as e:
        return {"ok": False, "error": type(e).__name__}

PAGINA = r"""<!DOCTYPE html><html lang="es"><meta charset="utf-8"><title>Aureola OS · monitor</title>
<style>
body{margin:0;background:#06101f;color:#e8f1ff;font:16px system-ui;padding:28px}
h1{font-size:22px;margin:0 0 20px}h1 b{color:#7db8ff}
.g{display:grid;grid-template-columns:1fr 1fr;gap:18px}
.c{background:#0a1934;border:1px solid #1c3762;border-radius:18px;padding:18px}
.c.w{grid-column:1/-1}
.t{color:#8fb0e0;font-size:13px;letter-spacing:1.5px;text-transform:uppercase}
.n{font-size:46px;font-weight:300;margin:4px 0 10px}.n small{font-size:17px;color:#8fb0e0}
canvas{width:100%;height:190px;display:block}
table{width:100%;border-collapse:collapse;margin-top:10px}
td{padding:7px 4px;border-top:1px solid #16294c}td.d{text-align:right;width:80px}
.b{height:6px;border-radius:6px;background:#5ea2ff;margin-top:5px;transition:width .5s}
#e{color:#ff8a8a;margin-top:14px}
</style>
<h1>Aureola <b>OS</b> · la tele en directo</h1>
<div class="g"><div class="c"><div class="t">Procesador</div><div class="n" id="nc">–</div><canvas id="gc"></canvas></div>
<div class="c"><div class="t">Memoria</div><div class="n" id="nm">–</div><canvas id="gm"></canvas></div>
<div class="c w"><div class="t">Quién está gastando</div><table id="p"></table><div id="e"></div></div></div>
<script>
const C=[],M=[],$=i=>document.getElementById(i);
const esc=s=>String(s).replace(/[&<>"']/g,c=>"&#"+c.charCodeAt(0)+";");
const N={"org.aureolaos.launcher":"Aureola OS","com.google.android.webview:sandboxed_process0":"WebView (motor web)","surfaceflinger":"Android: dibujar la pantalla","android.hardware.graphics.composer@2.2-service":"Android: componer capas","com.spocky.projengmenu":"Projectivy","com.netflix.ninja":"Netflix"};
function pinta(id,D,color){const c=$(id),w=c.width=c.clientWidth*2,h=c.height=380,g=c.getContext("2d");
 g.strokeStyle="#16294c";g.lineWidth=2;for(let k=0;k<=4;k++){g.beginPath();g.moveTo(0,2+k*(h-4)/4);g.lineTo(w,2+k*(h-4)/4);g.stroke()}
 if(D.length<2)return;const x=i=>w-(D.length-1-i)*w/90,y=v=>h-2-v/100*(h-4);
 g.beginPath();D.forEach((v,i)=>i?g.lineTo(x(i),y(v)):g.moveTo(x(i),y(v)));
 g.strokeStyle=color;g.lineWidth=4;g.lineJoin="round";g.stroke();
 g.lineTo(x(D.length-1),h);g.lineTo(x(0),h);g.fillStyle=color+"33";g.fill()}
async function tic(){try{const d=await(await fetch("/datos")).json();if(!d.ok)throw d.error;
 $("e").textContent="";C.push(d.cpu);const m=100*d.usada/d.total;M.push(m);if(C.length>91){C.shift();M.shift()}
 $("nc").innerHTML=d.cpu+"% <small>de los 4 núcleos</small>";
 $("nm").innerHTML=d.usada+" MB <small>de "+d.total+" MB · "+Math.round(m)+"%</small>";
 $("p").innerHTML=d.procs.map(p=>`<tr><td>${esc(N[p.nombre]||p.nombre)}<div class="b" style="width:${Math.min(100,p.cpu*2.5)}%"></div></td><td class="d">${p.cpu}%</td><td class="d">${esc(p.ram)}</td></tr>`).join("");
 pinta("gc",C,"#5ea2ff");pinta("gm",M,"#b78cff");
}catch(x){$("e").textContent="No llego a la tele ("+x+"). Reintentando…"}
 setTimeout(tic,700)}
tic();
</script></html>"""

class H(http.server.BaseHTTPRequestHandler):
    def log_message(self, *a): pass
    def do_GET(self):
        if self.headers.get("Host") not in ("127.0.0.1:8977", "localhost:8977"):
            return self.send_error(403)
        if self.path == "/datos":
            tipo, cuerpo = "application/json", json.dumps(leer()).encode()
        elif self.path == "/":
            tipo, cuerpo = "text/html; charset=utf-8", PAGINA.encode()
        else:
            return self.send_error(404)
        self.send_response(200)
        self.send_header("Content-Type", tipo); self.send_header("Content-Length", str(len(cuerpo)))
        self.end_headers(); self.wfile.write(cuerpo)

try: http.server.ThreadingHTTPServer(("127.0.0.1", 8977), H).serve_forever()
except KeyboardInterrupt: pass
