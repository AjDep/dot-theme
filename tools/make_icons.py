import math, os, sys
from PIL import Image, ImageDraw
M=900
def canvas(): 
    im=Image.new("L",(M,M),0); return im, ImageDraw.Draw(im)
W=255
def rr(d,box,r,fill=W,width=0):
    if width: d.rounded_rectangle(box,r,outline=fill,width=width)
    else: d.rounded_rectangle(box,r,fill=fill)
G={}
def g(name):
    def deco(f): G[name]=f; return f
    return deco
@g("phone")
def _(d):
    d.line([(290,230),(330,520),(560,700),(650,640)],fill=W,width=70,joint="curve")
    rr(d,(230,190,360,330),40); rr(d,(560,600,720,710),40)
@g("messages")
def _(d):
    rr(d,(170,220,730,590),90,width=55); d.polygon([(260,560),(240,720),(400,580)],fill=W)
    for x in (330,450,570): d.ellipse((x-38,405-38,x+38,405+38),fill=W)
@g("camera")
def _(d):
    rr(d,(150,290,750,700),70,width=55); rr(d,(330,220,570,320),30)
    d.ellipse((330,370,570,610),outline=W,width=55); d.ellipse((620,340,680,400),fill=W)
@g("gallery")
def _(d):
    rr(d,(170,190,730,710),60,width=55); d.ellipse((520,270,630,380),fill=W)
    d.polygon([(200,680),(380,430),(520,600),(600,520),(710,680)],fill=W)
@g("browser")
def _(d):
    d.ellipse((170,170,730,730),outline=W,width=50); d.ellipse((340,170,560,730),outline=W,width=45)
    d.line([(190,450),(710,450)],fill=W,width=45); d.line([(230,320),(670,320)],fill=W,width=40); d.line([(230,580),(670,580)],fill=W,width=40)
@g("mail")
def _(d):
    rr(d,(160,250,740,650),40,width=55); d.line([(180,280),(450,480),(720,280)],fill=W,width=55,joint="curve")
@g("maps")
def _(d):
    d.ellipse((290,160,610,480),fill=W); d.polygon([(310,390),(590,390),(450,700)],fill=W); d.ellipse((400,270,500,370),fill=0)
    d.ellipse((230,650,670,760),outline=W,width=30)
@g("music")
def _(d):
    d.line([(400,640),(400,230),(680,180),(680,580)],fill=W,width=55); d.ellipse((240,560,420,700),fill=W); d.ellipse((520,510,700,650),fill=W)
@g("streaming")
def _(d):
    d.ellipse((160,160,740,740),outline=W,width=45)
    for y,w,x0,x1 in [(330,60,260,640),(450,50,290,610),(560,45,320,580)]:
        d.arc((x0,y,x1,y+300),210,330,fill=W,width=w)
@g("video")
def _(d):
    rr(d,(140,250,760,650),120); d.polygon([(390,340),(390,560),(570,450)],fill=0)
@g("chat")
def _(d):
    d.ellipse((170,160,730,720),outline=W,width=55); d.polygon([(200,600),(150,760),(330,700)],fill=W)
    d.line([(350,330),(380,460),(500,560),(570,540)],fill=W,width=50,joint="curve")
@g("social")
def _(d):
    rr(d,(170,170,730,730),170,width=55); d.ellipse((330,330,570,570),outline=W,width=55); d.ellipse((580,240,650,310),fill=W)
@g("facebook")
def _(d):
    d.ellipse((160,160,740,740),fill=W)
    d.line([(500,760),(500,420),(540,330),(620,320)],fill=0,width=80,joint="curve"); d.line([(400,480),(610,480)],fill=0,width=70)
@g("telegram")
def _(d):
    d.ellipse((160,160,740,740),outline=W,width=50); d.polygon([(260,460),(640,300),(560,620),(450,520),(390,610),(380,500)],fill=W)
@g("snapchat")
def _(d):
    d.chord((300,190,600,490),180,360,fill=W); d.rectangle((300,340,600,560),fill=W)
    d.polygon([(300,520),(190,620),(330,640),(450,700),(570,640),(710,620),(600,520)],fill=W)
@g("x")
def _(d):
    d.line([(230,200),(670,700)],fill=W,width=90); d.line([(660,200),(240,700)],fill=W,width=45)
@g("netflix")
def _(d):
    d.rectangle((280,180,370,720),fill=W); d.rectangle((530,180,620,720),fill=W); d.polygon([(280,180),(380,180),(620,720),(520,720)],fill=W)
@g("notes")
def _(d):
    rr(d,(220,160,680,740),40,width=50)
    for y in (330,450,570): d.line([(310,y),(590 if y<570 else 480,y)],fill=W,width=45)
@g("files")
def _(d):
    d.polygon([(160,260),(370,260),(430,320),(740,320),(740,680),(160,680)],outline=W,width=55)
    d.line([(160,400),(740,400)],fill=W,width=45)
@g("calendar")
def _(d):
    rr(d,(170,220,730,720),50,width=50); d.rectangle((170,220,730,360),fill=W)
    d.line([(320,160),(320,280)],fill=W,width=50); d.line([(580,160),(580,280)],fill=W,width=50)
    for x in (300,450,600):
        for y in (470,600): d.ellipse((x-35,y-35,x+35,y+35),fill=W)
@g("clock")
def _(d):
    d.ellipse((170,170,730,730),outline=W,width=55); d.line([(450,280),(450,460),(580,540)],fill=W,width=55,joint="curve")
@g("calculator")
def _(d):
    rr(d,(220,150,680,750),60,width=50); rr(d,(300,230,600,360),20)
    for x in (330,450,570):
        for y in (470,580,680):
            d.ellipse((x-35,y-35,x+35,y+35),fill=W)
@g("contacts")
def _(d):
    d.ellipse((340,180,560,400),fill=W); d.chord((210,450,690,890),180,360,fill=W)
@g("weather")
def _(d):
    d.ellipse((380,180,620,420),fill=W)
    for a in range(0,360,45):
        r=math.radians(a); d.line([(500+150*math.cos(r),300+150*math.sin(r)),(500+200*math.cos(r),300+200*math.sin(r))],fill=W,width=35)
    d.ellipse((180,420,420,640),fill=W); d.ellipse((330,370,610,650),fill=W); d.rectangle((300,540,720,650),fill=W); d.ellipse((560,470,740,650),fill=W)
@g("torch")
def _(d):
    d.polygon([(250,180),(650,180),(560,400),(340,400)],fill=W); rr(d,(350,380,550,740),40); d.ellipse((415,500,485,570),fill=0)
@g("store")
def _(d):
    d.polygon([(260,170),(700,450),(260,730)],fill=W); d.line([(260,170),(560,560)],fill=0,width=30); d.line([(260,730),(560,340)],fill=0,width=30)
@g("settings")
def _(d):
    for a in range(0,360,45):
        r=math.radians(a); x,y=450+240*math.cos(r),450+240*math.sin(r); d.ellipse((x-65,y-65,x+65,y+65),fill=W)
    d.ellipse((230,230,670,670),fill=W); d.ellipse((360,360,540,540),fill=0)
@g("claude")
def _(d):
    for a in range(0,360,30):
        r=math.radians(a); d.line([(450,450),(450+290*math.cos(r),450+290*math.sin(r))],fill=W,width=55)
@g("bank")
def _(d):
    d.polygon([(450,170),(740,330),(160,330)],fill=W); d.rectangle((180,650,720,720),fill=W)
    for x in (250,380,520,650): d.rectangle((x-30,380,x+30,620),fill=W)
@g("shop")
def _(d):
    d.polygon([(200,320),(700,320),(650,740),(250,740)],outline=W,width=55); d.arc((330,160,570,420),180,360,fill=W,width=50)

@g("search")
def _(d):
    d.ellipse((190,190,560,560),outline=W,width=60); d.line([(520,520),(720,720)],fill=W,width=80)
@g("mic")
def _(d):
    rr(d,(350,150,550,520),100); d.arc((250,300,650,640),0,180,fill=W,width=50); d.line([(450,640),(450,750)],fill=W,width=50); d.line([(330,750),(570,750)],fill=W,width=50)
N=17
def render(name,bg,fg,size=192):
    m,d=canvas(); G[name](d)
    S=size*4; im=Image.new("RGBA",(S,S),(0,0,0,0)); dd=ImageDraw.Draw(im)
    dd.ellipse([0,0,S-1,S-1],fill=bg)
    area=S*0.7; o=(S-area)/2; cs=area/N
    src=m.resize((N*8,N*8),Image.BOX)
    for j in range(N):
        for i in range(N):
            box=src.crop((i*8,j*8,i*8+8,j*8+8)); cov=sum(box.get_flattened_data())/(64*255)
            if cov<0.22: continue
            r=cs*0.42*(1 if cov>0.55 else 0.7)
            cx=o+i*cs+cs/2; cy=o+j*cs+cs/2
            dd.ellipse([cx-r,cy-r,cx+r,cy+r],fill=fg)
    return im.resize((size,size),Image.LANCZOS)
if __name__=="__main__":
    out=sys.argv[1]; os.makedirs(out,exist_ok=True)
    DARK=(26,27,29); LIGHT=(240,240,238); RED=(215,25,33)
    for st,(bg,fg) in {"dark":(DARK,LIGHT),"light":(LIGHT,DARK),"red":(RED,LIGHT)}.items():
        for n in G: render(n,bg,fg).save(f"{out}/ic_{n}_{st}.png")
    names=list(G); cols=8
    sheet=Image.new("RGB",(cols*110,((len(names)+cols-1)//cols)*110),(90,95,100))
    for k,n in enumerate(names):
        im=Image.open(f"{out}/ic_{n}_dark.png").resize((100,100)); sheet.paste(im,((k%cols)*110,(k//cols)*110),im)
    sheet.save("/tmp/ic2/sheet.png"); print(len(names))
