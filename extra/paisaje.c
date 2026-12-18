#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#define W 2880
#define H 1620
typedef struct{float r,g,b;}C;
static C mix(C a,C b,float t){t=t<0?0:t>1?1:t;return (C){a.r+(b.r-a.r)*t,a.g+(b.g-a.g)*t,a.b+(b.b-a.b)*t};}
static C add(C a,C b,float t){return (C){a.r+b.r*t,a.g+b.g*t,a.b+b.b*t};}
static float cl(float t){return t<0?0:t>1?1:t;}
static float ss(float a,float b,float x){float t=cl((x-a)/(b-a));return t*t*(3-2*t);}
static float hsh(int x,int y){unsigned n=(unsigned)x*374761393u+(unsigned)y*668265263u;n=(n^(n>>13))*1274126177u;return ((n^(n>>16))&0xffffff)/16777215.0f;}
static float noise(float x,float y){int i=floorf(x),j=floorf(y);float u=x-i,v=y-j;u=u*u*(3-2*u);v=v*v*(3-2*v);
 float a=hsh(i,j),b=hsh(i+1,j),c=hsh(i,j+1),d=hsh(i+1,j+1);return a+(b-a)*u+(c-a)*v+(a-b-c+d)*u*v;}
static float fbm(float x,float y,int o){float s=0,a=.5;for(int i=0;i<o;i++){s+=a*noise(x,y);float t=1.6f*x+1.2f*y;y=-1.2f*x+1.6f*y;x=t;a*=.5;}return s;}
static float ridge(float x,float y,int o){float s=0,a=.55,p=1;for(int i=0;i<o;i++){float n=1-fabsf(noise(x,y)*2-1);n*=n;s+=a*n*p;p=cl(n*1.4f);float t=1.6f*x+1.2f*y;y=-1.2f*x+1.6f*y;x=t;a*=.5;}return s;}
typedef struct{C top,mid,hor,sun,luz,sombra,niebla,roca,nieve,bosque,agua;float sx,sy,sr,nubes,estrellas,aurora,via,cota,alto,valle,arbol,linea,seed;int tierra,mar;}P;
static float alt(const P*p,float x,float z,int o){float d=fabsf(x)/(z*.55f+2.5f);float borde=p->valle?ss(.05f,.95f,d):1;
 float m=ridge(x*.16f+p->seed,z*.16f,o);return p->alto*(m*(.25f+.95f*borde))*ss(3,13,z)-.12f;}
static C cielo(const P*p,float u,float v){ /* u: -1..1, v: altura sobre horizonte */
 float h=cl(v);C c=h<.25f?mix(p->hor,p->mid,ss(0,.25f,h)):mix(p->mid,p->top,ss(.25f,.75f,h));
 float dx=u-p->sx,dy=v-p->sy,d=sqrtf(dx*dx+dy*dy);
 c=add(c,p->sun,.35f*expf(-d*4)+.25f*expf(-d*14));
 if(p->via>0){float k=(v-.38f)-u*.32f,b=expf(-k*k*40);float n=fbm(u*5+3,v*5,6),n2=fbm(u*14,v*14,4);
   c=add(c,(C){.32f,.30f,.45f},b*p->via*cl(n*1.8f-.45f));c=mix(c,(C){c.r*.5f,c.g*.5f,c.b*.55f},b*cl(n2*2.4f-1.25f));}
 if(p->estrellas>0){float e=hsh((int)((u+2)*900),(int)((v+2)*900));float th=1-p->estrellas*.004f*(1+p->via*3*expf(-pow((v-.38f)-u*.32f,2)*30));
   if(e>th)c=add(c,(C){.9f,.93f,1},powf((e-th)/(1-th),3)*ss(0,.15f,v));}
 if(p->aurora>0)for(int i=0;i<3;i++){float w=u*(1.1f+i*.4f)+i*3+fbm(u*2+i*7,v*.6f,4)*1.1f;float base=.2f+i*.1f+.17f*sinf(w*2.1f)+.08f*fbm(w*3,i,3);
   float t=v-base;if(t>-.03f){float cort=ss(-.03f,.015f,t)*expf(-(t>0?t:0)*(6.5f-i));float rayos=.45f+.9f*powf(fbm(w*26+i*9,v*1.3f,4),2);
   C col=mix((C){.12f,.95f,.55f},(C){.45f,.2f,.8f},ss(.02f,.28f,t));c=add(c,col,p->aurora*cort*rayos*(.55f-i*.12f)*cl(fbm(w*1.3f,i*5,3)*2-.4f));}}
 if(p->nubes>0&&v>0){float py=1/(v+.09f),px=u*py;float n=fbm(px*.9f+p->seed,py*2.2f,8);float k=ss(1-p->nubes,1.02f-p->nubes*.35f,n)*ss(0,.08f,v);
   float n2=fbm(px*.9f+p->seed+(p->sx-u)*.12f,py*2.2f+.18f,6);C nc=mix(p->sombra,add(p->luz,p->sun,expf(-d*2.5f)*.6f),cl(.55f+(n-n2)*5));c=mix(c,nc,k*.92f);}
 if(p->sr>0){c=mix(c,(C){1,.97f,.9f},ss(p->sr,p->sr*.82f,d)*(p->estrellas>0?.95f-.3f*fbm(u*60,v*60,4):1));}
 return c;}
int main(int argc,char**argv){
 static const P E[6]={
 {{.008f,.016f,.05f},{.02f,.07f,.14f},{.05f,.16f,.2f},{.05f,.2f,.15f},{.18f,.42f,.42f},{.01f,.02f,.05f},{.04f,.13f,.17f},{.07f,.09f,.13f},{.45f,.62f,.68f},{.012f,.03f,.04f},{.01f,.03f,.06f}, .9f,.9f,0, 0,.8f,1.1f,0, 0,4.6f,1,1,1.1f,3,1,0},
 {{.09f,.25f,.55f},{.3f,.52f,.8f},{.75f,.83f,.9f},{.5f,.42f,.3f},{1,.94f,.84f},{.34f,.43f,.6f},{.6f,.72f,.86f},{.26f,.23f,.22f},{.96f,.97f,1},{.07f,.14f,.1f},{.08f,.2f,.3f}, -.75f,.52f,0, .46f,0,0,0, 0,5.2f,1,1,1.5f,11,1,0},
 {{.09f,.08f,.22f},{.45f,.22f,.42f},{1,.55f,.28f},{1,.55f,.2f},{1,.6f,.36f},{.2f,.1f,.24f},{.62f,.3f,.36f},{.13f,.07f,.11f},{.8f,.46f,.45f},{.05f,.03f,.06f},{.1f,.06f,.12f}, .12f,.075f,.045f, .5f,0,0,0, 0,3.6f,1,.7f,1.0f,23,1,0},
 {{.006f,.012f,.04f},{.02f,.05f,.12f},{.09f,.17f,.3f},{.3f,.4f,.55f},{.55f,.65f,.82f},{.03f,.05f,.11f},{.08f,.14f,.24f},{0,0,0},{0,0,0},{0,0,0},{.008f,.025f,.055f}, -.34f,.27f,.042f, .42f,.5f,0,0, 0,0,0,0,0,5,0,1},
 {{.16f,.3f,.5f},{.45f,.6f,.76f},{.82f,.84f,.88f},{.35f,.28f,.22f},{.98f,.93f,.88f},{.3f,.4f,.56f},{.68f,.76f,.85f},{.22f,.24f,.27f},{.93f,.95f,.99f},{.05f,.11f,.11f},{.1f,.17f,.22f}, .7f,.3f,0, .55f,0,0,0, 0,4.0f,1,1,2.6f,31,1,0},
 {{.004f,.006f,.022f},{.016f,.026f,.075f},{.09f,.09f,.17f},{.1f,.08f,.14f},{.16f,.2f,.34f},{.008f,.01f,.026f},{.04f,.055f,.11f},{.025f,.028f,.045f},{.22f,.27f,.42f},{.006f,.01f,.018f},{.006f,.012f,.03f}, .9f,.9f,0, 0,1.5f,0,1.2f, 0,3.4f,1,.8f,1.0f,41,1,0}};
 int n=atoi(argv[1]);P p=E[n];
 float hor=H*(p.mar?.56f:.60f),foc=H*1.05f,cam=.55f;
 C*img=malloc(sizeof(C)*W*H);unsigned char*ag=calloc(W*H,1);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){float u=(x-W/2.0f)/(W/2.0f),v=(hor-y)/(float)H;img[y*W+x]=cielo(&p,u,v);if(y>hor){ag[y*W+x]=1;}}
 if(p.tierra){
  float lx=p.sx<0?-.7f:.7f,ly=.45f,lz=-.35f;
  for(int x=0;x<W;x++){int tope=H;float rx=(x-W/2.0f)/foc;
   for(float z=2.2f;z<34&&tope>0;z+=.004f+z*.0016f){
    float wx=rx*z,h=alt(&p,wx,z,7);int agua=h<0;float hh=agua?0:h;
    float tr=0;if(!agua&&hh<p.linea*.55f){float cel=.075f,cx=floorf(wx/cel),cz=floorf(z/cel);float r=hsh((int)cx,(int)cz);
      if(r<p.arbol*cl(fbm(wx*1.7f,z*1.7f,4)*2.4f-.7f)){float fx=fabsf(wx/cel-cx-.5f)*2;tr=(.07f+.09f*hsh((int)cz,(int)cx))*cl(1-fx*1.15f);}}
    int sy=(int)(hor-(hh+tr-cam)/z*foc);if(sy<0)sy=0;if(sy>=tope)continue;
    C col;float f=1-expf(-pow(z/17,1.6f));
    if(agua){col=p.agua;}
    else{float e=.02f+z*.0012f;float hx=alt(&p,wx+e,z,9)-alt(&p,wx-e,z,9),hz=alt(&p,wx,z+e,9)-alt(&p,wx,z-e,9);
     float nx=-hx,ny=2*e,nz=-hz,l=sqrtf(nx*nx+ny*ny+nz*nz);nx/=l;ny/=l;nz/=l;
     float dif=cl((nx*lx+ny*ly+nz*lz)/.9f);float g=fbm(wx*9,z*9,5);
     float nieve=ss(p.linea*.55f,p.linea*1.05f,h+(g-.5f)*.9f)*ss(.35f,.75f,ny+(g-.5f)*.5f);
     if(p.arbol>2)nieve=cl(nieve+ss(.55f,.85f,ny+(g-.5f)*.4f));
     C base=mix(p.roca,(C){p.roca.r*1.5f,p.roca.g*1.45f,p.roca.b*1.4f},ss(.35f,.65f,fbm(wx*3,h*14,5)));
     base=mix(base,p.bosque,ss(p.linea*.6f,p.linea*.2f,h+(g-.5f)*.4f)*ss(.5f,.8f,ny));
     base=mix(base,p.nieve,nieve);
     C ilum=mix(p.sombra,p.luz,dif);col=(C){base.r*(ilum.r*1.12f+.06f),base.g*(ilum.g*1.12f+.06f),base.b*(ilum.b*1.12f+.06f)};}
    for(int y=sy;y<tope;y++){C c=col;
      if(tr>0){float t=(y-sy)/(float)(tope-sy+1);c=mix(p.bosque,p.nieve,p.arbol>2?cl(hsh(x/3,y/3)*1.6f-.85f)*(1-t):0);float m=.55f+.6f*hsh(x/2,y/4);c=(C){c.r*m,c.g*m,c.b*m};}
      if(!agua){c=mix(c,p.niebla,f);img[y*W+x]=c;ag[y*W+x]=0;}else{ag[y*W+x]=1;}}
    tope=sy;}
  }}
 /* agua: refleja lo que hay sobre el horizonte, con ondas */
 for(int y=(int)hor+1;y<H;y++){float prof=(y-hor)/(H-hor);float z=cam*foc/(y-hor);
  for(int x=0;x<W;x++){if(!ag[y*W+x])continue;float wx=(x-W/2.0f)/foc*z;
   float o1=fbm(wx*2.2f,z*9,4)-.47f,o2=fbm(wx*9+4,z*26,3)-.44f;float amp=(p.mar?90:34)*(.12f+prof);
   int rx=x+(int)(o2*amp*.7f),ry=(int)(2*hor-y+o1*amp*2.2f+o2*amp);if(rx<0)rx=0;if(rx>=W)rx=W-1;if(ry<0)ry=0;if(ry>=(int)hor)ry=(int)hor-1;
   C r=img[ry*W+rx];C c=mix(r,p.agua,.22f+.5f*prof);
   if(p.sr>0){float u=(x-W/2.0f)/(W/2.0f),d=(u-p.sx)/(.035f+prof*.22f);float br=expf(-d*d)*cl((fbm(wx*14,z*30,3)-.5f)*7);c=add(c,add(p.sun,p.luz,.6f),br*.55f);}
   c=mix(c,p.niebla,p.tierra?.5f*expf(-prof*14):.6f*expf(-prof*22));img[y*W+x]=c;}}
 printf("P6\n%d %d\n255\n",W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){float u=(x-W/2.0f)/(W/2.0f),v=(y-H/2.0f)/(H/2.0f),vi=1-.16f*(u*u+v*v)/2;C c=img[y*W+x];
  float d=(hsh(x*3,y*7)-.5f)/255*1.5f;float q[3]={c.r,c.g,c.b};for(int k=0;k<3;k++){float s=cl(q[k]*vi+d);putchar((int)(s*255+.5f));}}
 return 0;}
