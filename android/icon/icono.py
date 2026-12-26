# Icono de LinkCraft: dos eslabones de bloques entrelazados. Todo dibujado por código.
import math, random, cairocffi as C
N=8                                   # píxeles de textura por cara
V={}
def ring(cells,mat):
    for c in cells: V[c]=mat
# eslabón de pasto, acostado (plano XZ); eslabón de oro, parado (plano XY) que lo atraviesa
ring([(x,0,z) for x in range(0,5) for z in range(0,5) if x in(0,4) or z in(0,4)],'g')
ring([(x,y,2) for x in range(2,7) for y in range(-2,3) if x in(2,6) or y in(-2,2)],'o')
SUN=(0.42,1.0,0.62)
def solid(p): return (math.floor(p[0]),math.floor(p[1]),math.floor(p[2])) in V
def shadow(p):
    for i in range(1,90):
        t=i*0.07; q=[p[k]+SUN[k]*t for k in range(3)]
        if solid(q): return True
    return False
def ao(p,n):
    h=0; T=0; rnd=random.Random(5)
    for _ in range(26):
        d=[rnd.gauss(0,1) for _ in range(3)]; l=math.sqrt(sum(a*a for a in d)); d=[a/l for a in d]
        if sum(d[k]*n[k] for k in range(3))<0: d=[-a for a in d]
        T+=1
        for s in(0.35,0.8,1.3):
            if solid([p[k]+n[k]*0.03+d[k]*s for k in range(3)]): h+=1; break
    return 1-0.75*h/T
def mixc(a,b,t): return tuple(a[i]+(b[i]-a[i])*t for i in range(3))
def hexc(h): return tuple(int(h[i:i+2],16)/255 for i in(0,2,4))
G=[hexc(c) for c in('7ed957','6cc648','5ab43a','93e86a')]; D=[hexc(c) for c in('9a6a42','8a5c38','7a4f2f','a8784e')]
O=[hexc(c) for c in('ffc83a','ffc02c','fdb822','ffd052')]
def tex(mat,face,u,v,cell):      # u,v en 0..N-1; v=0 arriba
    r=random.Random(hash((mat,face,u,v,cell))&0xffffffff)
    if mat=='g':
        if face=='t': return r.choice(G)
        lip=2+(random.Random(hash((cell,face,u))&0xffff).random()<0.5)
        return mixc(r.choice(G),(0,0,0),0.06) if v<lip else r.choice(D)
    c=r.choice(O[:3]+[O[0]]*3)
    if u==0 or v==0: c=mixc(c,(1,1,.85),0.5)
    if u==N-1 or v==N-1: c=mixc(c,(.55,.25,0),0.45)
    return c
FACES={'t':((0,1,0),lambda u,v:(u,1,v)),'x':((1,0,0),lambda u,v:(1,1-v,1-u)),'z':((0,0,1),lambda u,v:(u,1-v,1))}
K={'t':1.0,'x':0.60,'z':0.80}
c30,s30=math.cos(math.radians(30)),0.5
def proj(p): return ((p[0]-p[2])*c30,(p[0]+p[2])*s30-p[1])
quads=[]
for cell in sorted(V,key=lambda c:c[0]+c[1]+c[2]):
    m=V[cell]
    for f,(n,fn) in FACES.items():
        if tuple(cell[i]+n[i] for i in range(3)) in V: continue
        for v in range(N):
            for u in range(N):
                P=[cell[i]+fn((u+.5)/N,(v+.5)/N)[i] for i in range(3)]
                sh=shadow([P[i]+n[i]*0.02 for i in range(3)]); L=K[f]*(0.62 if sh else 1)*ao(P,n)
                c=tex(m,f,u,v,cell); amb=(0.10,0.13,0.24)
                col=tuple(min(1,c[i]*L*1.12+amb[i]*(1-L)*0.7) for i in range(3))
                quads.append((f,[proj([cell[i]+fn(a/N,b/N)[i] for i in range(3)]) for a,b in((u,v),(u+1,v),(u+1,v+1),(u,v+1))],col))
xs=[p[0] for _,q,_c in quads for p in q]; ys=[p[1] for _,q,_c in quads for p in q]; BX=(min(xs),max(xs),min(ys),max(ys))
def draw_fg(ctx,S,frac,mono=False):
    w,h=BX[1]-BX[0],BX[3]-BX[2]; k=S*frac/max(w,h); ox=S/2-(BX[0]+BX[1])/2*k; oy=S/2-(BX[2]+BX[3])/2*k
    def path(q):
        for i,p in enumerate(q): (ctx.move_to if i==0 else ctx.line_to)(ox+p[0]*k,oy+p[1]*k)
        ctx.close_path()
    if not mono:      # contorno oscuro para que se lea en chico
        ctx.set_source_rgba(0.03,0.05,0.12,1); ctx.set_line_width(k*0.30); ctx.set_line_join(C.LINE_JOIN_ROUND)
        for _,q,_c in quads: path(q); ctx.stroke()
    for f,q,c in quads:
        path(q); ctx.set_operator(C.OPERATOR_SOURCE if mono else C.OPERATOR_OVER); ctx.set_source_rgba(*((1,1,1,{'t':1,'z':.72,'x':.45}[f]) if mono else (*c,1))); ctx.set_antialias(C.ANTIALIAS_NONE if mono else C.ANTIALIAS_DEFAULT); ctx.fill_preserve(); ctx.set_line_width(max(.6,k*0.012)); ctx.new_path() if mono else ctx.stroke()
def draw_bg(ctx,S):
    g=C.LinearGradient(0,0,0,S); g.add_color_stop_rgb(0,.075,.13,.33); g.add_color_stop_rgb(.55,.11,.36,.62); g.add_color_stop_rgb(1,.19,.66,.75); ctx.set_source(g); ctx.paint()
    g=C.RadialGradient(S*.5,S*.52,0,S*.5,S*.52,S*.5); g.add_color_stop_rgba(0,1,.93,.62,.5); g.add_color_stop_rgba(1,1,.9,.6,0); ctx.set_source(g); ctx.paint()
    r=random.Random(11); u=S/64
    for _ in range(26):
        x,y=r.randrange(64),r.randrange(30); ctx.set_source_rgba(1,1,1,r.choice([.35,.6,.85])*(1-y/40)); ctx.rectangle(x*u,y*u,u,u); ctx.fill()
def surf(S,bg=True,fg=.78,shape=None,mono=False,big=4):
    # se dibuja una vez a tamaño grande y cairo reduce con filtro
    s=C.ImageSurface(C.FORMAT_ARGB32,S,S); x=C.Context(s)
    if shape=='round':
        r=S*.22; x.new_path(); x.arc(S-r,r,r,-math.pi/2,0); x.arc(S-r,S-r,r,0,math.pi/2); x.arc(r,S-r,r,math.pi/2,math.pi); x.arc(r,r,r,math.pi,1.5*math.pi); x.close_path(); x.clip()
    if shape=='circle': x.arc(S/2,S/2,S/2,0,2*math.pi); x.clip()
    if bg is True: draw_bg(x,S)
    if fg: draw_fg(x,S,fg,mono)
    return s
if __name__=='__main__':
    import os,sys
    os.environ.setdefault('PYTHONHASHSEED','0')
    from PIL import Image
    def big(**k): surf(1024,**k).write_to_png('/tmp/_i.png'); return Image.open('/tmp/_i.png').convert('RGBA')
    A={'full':big(fg=.82),'round':big(fg=.82,shape='round'),'circle':big(fg=.72,shape='circle'),'mask':big(fg=.64),'fg':big(bg=False,fg=.56),'mono':big(bg=False,fg=.56,mono=True),'bg':big(fg=0)}
    os.makedirs('src',exist_ok=True)
    for k,im in A.items(): im.save(f'src/{k}.png')
    sh=Image.new('RGBA',(1500,560),(235,235,240,255)); x=20
    for k in('full','round','circle','mask'):
        im=A[k].resize((320,320),Image.LANCZOS); sh.alpha_composite(im,(x,20)); x+=350
    x=20
    for z in(192,96,72,48,36): sh.alpha_composite(A['round'].resize((z,z),Image.LANCZOS),(x,355)); x+=z+20
    d=Image.new('RGBA',(180,180),(40,40,60,255)); d.alpha_composite(A['mono'].resize((180,180),Image.LANCZOS)); sh.alpha_composite(d,(x+40,360))
    sh.convert('RGB').save('hoja.png')
