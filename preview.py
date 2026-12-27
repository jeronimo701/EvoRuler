# Host rendering from matching Canvas dimensions; NOT Android screenshot.
from PIL import Image,ImageDraw,ImageFont
from math import cos,sin,pi
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf';bold='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
AM='#ffbf43';FG='#f4f4f4';BG='#202124'
def render(W,H,name,left=30,right=80,both=False,special=False,overlay=False,dp=3,active=1,cm=False):
 u=min(W/900,H/450);ppm=12;im=Image.new('RGB',(W,H),BG);d=ImageDraw.Draw(im)
 def tx(s,x,y,sz,col=FG,b=True):
  d.text((x,y),s,font=ImageFont.truetype(bold if b else font,max(1,int(sz*u))),fill=col,anchor='mm')
 def ln(pts,col=FG,sw=2.7):d.line([(x,y) for x,y in pts],fill=col,width=max(1,round(sw*u)),joint='curve')
 l,r=left*ppm,right*ppm;end=H-112*u
 d.rectangle((l,0,r,end),fill='#403b29')
 for n in range(int((W-1)/ppm)+1) if not special else []:
  x=n*ppm;maj=n%10==0;half=n%5==0;ln([(x,0),(x,(33 if maj else 24 if half else 12)*u)],FG,2.2 if maj else 1.1)
  if maj:tx(str(n),max(14*u,min(W-25*u,x)),48*u,18,b=False)
 if special:
  last=[24*u,0]
  for n,lab in [(0,'0'),(9.728,'G 1/8'),(13.157,'G 1/4'),(16.662,'G 3/8'),(20.955,'G 1/2'),(26.441,'G 3/4'),(33.249,'G 1'),(41.91,'G 1¼'),(47.803,'G 1½'),(59.614,'G 2'),(75.184,'G 2½'),(87.884,'G 3'),(100.33,'G 3½'),(113.03,'G 4')]:
   x=n*ppm;ln([(x,0),(x,28*u)],AM,2);tw=ImageFont.truetype(font,round(12*u)).getlength(lab)/2;center=max(tw+2*u,min(W-tw-2*u,x));row=0 if center-tw>last[0]+4*u else 1 if center-tw>last[1]+4*u else -1
   if row>=0:tx(lab,center,(44+row*15)*u,12,b=False);last[row]=center+tw
  cx=W*.65;cy=H*.43;rr=20.955*ppm/2;d.ellipse((cx-rr,cy-rr,cx+rr,cy+rr),outline=AM,width=round(2.4*u));tx('G 1/2',cx,cy-rr-8*u,13,AM)
 # Reproduce Special.arrows geometry at the selected display density.
 hh=max(29*u,24*dp);ah=max(23*u,24*dp);gap=max(8*u,6*dp);margin=2*u;limit=W/9
 if hh>limit or ah>limit:hh=min(hh,limit);ah=min(ah,limit);gap=min(gap,limit/3)
 drawHalf=min(ah,22*u);dd=hh+gap+ah;outer=dd+ah+margin;sep=dd+ah+gap+hh
 h0=max(hh,min(W-hh,l));h1=max(hh,min(W-hh,r));baseSep=2*hh+gap
 if h1-h0<baseSep:
  h0=max(hh,min(W-hh-baseSep,(h0+h1-baseSep)/2));h1=h0+baseSep
 if not overlay and ah<=37*u and W>=outer+sep+hh+margin:
  ac=l if active==0 else r;other=r if active==0 else l;deficit=max(0,sep-abs(ac-other));lo=outer if active==0 else max(outer,hh+margin+sep);hi=min(W-outer,W-hh-margin-sep) if active==0 else W-outer
  cx=max(lo,min(hi,ac+(-1 if active==0 else 1)*deficit/2))
  if active==0:h0=cx;h1=max(cx+sep,min(W-hh-margin,r))
  else:h1=cx;h0=max(hh+margin,min(cx-sep,l))
  ax=[cx-dd,cx+dd];my=end
 else:
  cx=max(2*ah+gap+margin,min(W-2*ah-gap-margin,h0 if active==0 else h1));ax=[cx-ah-gap/2,cx+ah+gap/2];my=end-(hh+gap+ah)
 for i,(x,cx) in enumerate(zip((l,r),(h0,h1))):
  rad=min(12*u,abs(cx-x));direction=1 if cx>x else -1;wy=end-min(23*u,abs(cx-x))
  ln([(x,0),(x,33*u)],AM,3.5);ln([(x,62*u),(x,wy-rad)],AM,3.5)
  if rad:
   points=[((1-t)**2*x+2*t*(1-t)*x+t*t*(x+direction*rad),(1-t)**2*(wy-rad)+2*t*(1-t)*wy+t*t*wy) for t in [k/16 for k in range(17)]]
   ln(points+[(cx,wy),(cx,end)],AM,3.5)
  d.rounded_rectangle((cx-24*u,end-23*u,cx+24*u,end+23*u),radius=13*u,fill='#ffc84f' if i==active else '#e8a52c',outline='#ffdd8b' if i==active else None,width=round(2*u))
  for n in [-1,0,1]:ln([(cx-11*u,end+n*7*u),(cx+11*u,end+n*7*u)],BG,3)
 first=f'{right-left:.1f}'.replace('.',',')+' мм';
 if cm:
  tenths=round((right-left)*10);rest=tenths%100;first=f'{tenths//100} см {rest//10}'+(f',{rest%10}' if rest%10 else '')+' мм'
 n=round((right-left)/25.4*16);whole,rem=divmod(n,16);div=16
 while rem and rem%2==0:rem//=2;div//=2
 second='≈ '+(str(whole) if rem==0 else ((str(whole)+' ') if whole else '')+str(rem)+'/'+str(div))+'″';f1=ImageFont.truetype(bold,round(60*u));f2=ImageFont.truetype(bold,round(28.8*u));mw=max(f1.getlength(first),f2.getlength(second) if both else 0)
 padding=10*u;span=r-l;before=l;after=W-r
 if span>=mw+2*padding:x,space=(l+r)/2,span
 elif before>=after:x,space=before/2,before
 else:x,space=(r+W)/2,after
 if space<mw+2*padding and span>space:x,space=(l+r)/2,span
 if space<=2*padding:x,space=W/2,W
 if special:
  before=cx-rr;after=W-cx-rr;space=max(before,after);x=before/2 if before>=after else (cx+rr+W)/2
 fac=min(1,max(.1,(space-2*padding)/max(1,mw)));size=60*u*fac;sub=28.8*u*fac;total=size+(sub+8*u if both else 0);top=min(H-135*u-total,max(66*u,H*.46-total/2))
 tx(first,x,top+size*.45,size/u)
 if both:tx(second,x,top+size+8*u+sub*.45,sub/u)
 tx('Автомасштаб по DPI',W-105*u,H-78*u,12,'#bdbdbd',False)
 ids=['mirror','mode','unit','lock','level','settings','overflow'];weights=[1,1,1.65,1,1,1,1];gap=17*u;bw=min((W-80*u-gap*6)/sum(weights),76*u);x=(W-bw*sum(weights)-gap*6)/2;cy=H-50*u
 for id,weight in zip(ids,weights):
  width=bw*weight;x1=x+width;rr=(x,cy-23*u,x1,cy+23*u)
  glass=Image.new('RGB',(max(1,round(width)),round(46*u)));gd=ImageDraw.Draw(glass)
  for yy in range(glass.height):
   t=yy/max(1,glass.height-1);v=round(58-15*(1-abs(2*t-1)));gd.line((0,yy,glass.width,yy),fill=(v,v+1,v+3))
  mask=Image.new('L',glass.size);md=ImageDraw.Draw(mask);md.rounded_rectangle((0,0,glass.width-1,glass.height-1),radius=round(23*u),fill=255);im.paste(glass,(round(x),round(cy-23*u)),mask);d.rounded_rectangle(rr,radius=23*u,outline='#76787c',width=round(1.6*u))
  cx=(x+x1)/2
  def p(pts,col=FG):ln([(cx+px*u,cy+py*u) for px,py in pts],col)
  if id=='mirror':
   p([(0,-12),(0,12)]);p([(-5,-7),(0,-12),(5,-7)]);p([(-5,7),(0,12),(5,7)])
  if id=='mode':
   p([(-13,8),(13,8)])
   for t in [-12,-6,0,6,12]:p([(t,8),(t,4)])
   for t in [-8,8]:p([(t,-10),(t,1)],AM)
  if id=='unit':
   d.rounded_rectangle((x+5*u,cy-18*u,cx-3*u,cy+18*u),radius=18*u,fill=AM);tx('мм',(x+cx)/2,cy,15,BG);tx('½″',(x1+cx)/2,cy,14)
  if id=='lock':
   d.rounded_rectangle((cx-10*u,cy-2*u,cx+10*u,cy+11*u),radius=2*u,outline=FG,width=round(2.7*u));d.arc((cx-6*u,cy-14*u,cx+6*u,cy+2*u),180,320,fill=FG,width=round(2.7*u));p([(0,3),(0,7)])
  if id=='nudge':
   ln([(cx,cy-15*u),(cx,cy+15*u)],'#727478',1.2);d.rounded_rectangle((cx+5*u,cy-19*u,x1-5*u,cy+19*u),radius=19*u,outline=AM,width=round(2.5*u))
   for xx,col in [((x+cx)/2,FG),((cx+x1)/2,AM)]:ln([(xx-8*u,cy),(xx+8*u,cy)],col)
   xx=(cx+x1)/2;ln([(xx,cy-8*u),(xx,cy+8*u)],AM)
  if id=='level':
   d.rounded_rectangle((cx-20*u,cy-8*u,cx+20*u,cy+8*u),radius=8*u,outline=FG,width=round(2.7*u));d.ellipse((cx-4*u,cy-4*u,cx+4*u,cy+4*u),outline=FG,width=round(2.7*u));p([(-9,-5),(-9,5)]);p([(9,-5),(9,5)])
  if id=='overflow':p([(-9,-4 if overlay else 4),(0,5 if overlay else -5),(9,-4 if overlay else 4)])
  if id=='settings':
   pts=[(cx+cos(2*pi*i/32)*(10 if i%4 in(0,3) else 14)*u,cy+sin(2*pi*i/32)*(10 if i%4 in(0,3) else 14)*u) for i in range(32)];d.polygon(pts,fill=FG);d.ellipse((cx-5*u,cy-5*u,cx+5*u,cy+5*u),fill='#35373a')
  x=x1+gap
 if not overlay:
  for i,px in enumerate(ax):
   half=drawHalf;d.rounded_rectangle((px-half,my-half,px+half,my+half),radius=9*u,fill='#36383c',outline='#96999b',width=round(1.4*u));q=half/21
   ln([(px-9*q,my),(px+9*q,my)],AM);sg=-1 if i==0 else 1
   ln([(px-sg*q,my-7*q),(px+sg*8*q,my),(px-sg*q,my+7*q)],AM)
 else:
  ww=155*u;gap=12*u;x=(W-2*ww-gap)/2;cy=H-167*u
  for label in ['Спецшкала','Шаблоны 1:1']:
   d.rounded_rectangle((x,cy-19*u,x+ww,cy+19*u),radius=19*u,fill='#36383c',outline='#85888b',width=round(1.3*u));tx(label,x+ww/2,cy,14);x+=ww+gap
 if special:tx('Ближайший размер: G 1/2 · Ø 20,955 мм · шаг 1,814 мм',W/2,H-150*u,14,AM)
 im.save('dist/'+name+'.png')
render(2048,914,'Preview-20x9',30,86,False,dp=3,cm=True)
render(1800,1500,'Preview-folded-wide',30,80,True)
render(2048,914,'Preview-narrow-span',60,63.5,True,dp=3)
render(2048,914,'Preview-edge',0.0,1.0,True,dp=3,active=0)
render(1800,810,'Preview-special',10,31,False,True,False)
render(1800,810,'Preview-overflow',30,80,False,False,True)
def calibration():
 W,H=1800,810;u=min(W/900,H/450);im=Image.new('RGB',(W,H),BG);d=ImageDraw.Draw(im);base=H*.43;span=53.98*12;l=(W-span)/2;r=l+span
 d.rounded_rectangle((l,base-span*85.6/53.98,r,base),radius=12*u,fill='#454546',outline=AM,width=round(2.2*u))
 for i,x in enumerate((l,r)):
  d.line((x,base,x,base+25*u),fill=AM,width=round(2*u));y=base+25*u
  d.rounded_rectangle((x-24*u,y-23*u,x+24*u,y+23*u),radius=13*u,fill='#ffc84f' if i else '#e8a52c')
  for t in [-1,0,1]:d.line((x-11*u,y+t*7*u,x+11*u,y+t*7*u),fill=BG,width=round(3*u))
 for x,vertical,good in [(W/2-40*u,False,False),(W/2+40*u,True,True)]:
  y=H*.61;cw=(30 if vertical else 48)*u;ch=(48 if vertical else 30)*u;d.rounded_rectangle((x-cw/2,y-ch/2,x+cw/2,y+ch/2),radius=4*u,fill='#424347',outline='#97999c',width=round(1.1*u));yy=y+33*u
  if good:d.line((x-5*u,yy,x-u,yy+5*u,x+7*u,yy-5*u),fill=AM,width=round(2.7*u))
  else:
   d.line((x-5*u,yy-5*u,x+5*u,yy+5*u),fill='#b2b2b2',width=round(2.7*u));d.line((x-5*u,yy+5*u,x+5*u,yy-5*u),fill='#b2b2b2',width=round(2.7*u))
 d.text((W/2,H*.78),'Совместите с короткой стороной карты',font=ImageFont.truetype(font,round(min(18*u,W/50))),fill=FG,anchor='mm')
 gap=12*u;bw=min((W-28*u-2*gap)/3,135*u);x=(W-3*bw-2*gap)/2;cy=H-50*u
 for label in ('Отмена','−  +','Готово'):
  d.rounded_rectangle((x,cy-23*u,x+bw,cy+23*u),radius=23*u,fill='#303236',outline='#85888b',width=round(1.6*u));d.text((x+bw/2,cy),label,font=ImageFont.truetype(bold,round(17*u)),fill=FG,anchor='mm');x+=bw+gap
 im.save('dist/Preview-calibration.png')
calibration()
def rulerCalibration():
 W,H=1800,810;u=min(W/900,H/450);base=H*.43;span=30*12;l=(W-span)/2;r=l+span;im=Image.new('RGB',(W,H),BG);d=ImageDraw.Draw(im)
 d.rectangle((l,0,r,base),fill='#403b29')
 for n in range(31):
  x=l+span*n/30;maj=n%10==0;half=n%5==0;d.line((x,0,x,(33 if maj else 23 if half else 12)*u),fill=FG,width=round((2.2 if maj else 1.1)*u))
  if maj:d.text((x,46*u),str(n//10),font=ImageFont.truetype(font,round(16*u)),fill=FG,anchor='mm')
 for i,x in enumerate((l,r)):
  d.line((x,0,x,base+25*u),fill=AM,width=round(3*u));y=base+25*u
  d.rounded_rectangle((x-24*u,y-23*u,x+24*u,y+23*u),radius=13*u,fill='#ffc84f' if i else '#e8a52c')
  for t in [-1,0,1]:d.line((x-11*u,y+t*7*u,x+11*u,y+t*7*u),fill=BG,width=round(3*u))
 d.text((W/2,H*.65),'Совместите шкалу с настоящей линейкой',font=ImageFont.truetype(bold,round(20*u)),fill=FG,anchor='mm')
 d.text((W/2,H*.73),'Отмерьте 30,0 мм (3,00 см)',font=ImageFont.truetype(font,round(20*u)),fill=AM,anchor='mm')
 gap=12*u;bw=min((W-28*u-2*gap)/3,135*u);x=(W-3*bw-2*gap)/2;cy=H-50*u
 for label in ('Отмена','−  +','Готово'):
  d.rounded_rectangle((x,cy-23*u,x+bw,cy+23*u),radius=23*u,fill='#303236',outline='#85888b',width=round(1.6*u));d.text((x+bw/2,cy),label,font=ImageFont.truetype(bold,round(17*u)),fill=FG,anchor='mm');x+=bw+gap
 im.save('dist/Preview-ruler-calibration.png')
rulerCalibration()
# Host model 0.1.4: exact pixel-size template strip beneath ruler/measurement.
def stripPreview():
 W,H=2048,914;u=min(W/900,H/450);ppm=17.493
 im=Image.open("dist/Preview-20x9.png").convert("RGB");d=ImageDraw.Draw(im)
 d.rectangle((0,0,W,H-78*u),fill=BG)
 f=lambda sz,b=True:ImageFont.truetype(bold if b else font,round(sz*u))
 vals=[10,11,12,13,14,15,16,17,18,19,20,21];gap=16*u;x=12*u
 cy=(68*u+H-80*u)/2
 for v in vals:
  width=v*ppm;cell=max(64*u,width);cx=x+cell/2;rad=width/3**.5
  pts=[(cx+cos(pi/6+k*pi/3)*rad,cy+sin(pi/6+k*pi/3)*rad) for k in range(6)]
  d.line(pts+[pts[0]],fill="#d9a744",width=round(2.4*u),joint="curve")
  yy=cy+rad+19*u;yy=cy+5*u if yy>H-137*u else yy;txt=f"{v} мм";tw=f(14).getlength(txt)/2+6*u
  if 0<=cx<=W:
   tx=max(tw,min(W-tw,cx));d.rounded_rectangle((tx-tw,yy-14*u,tx+tw,yy+5*u),radius=5*u,fill=BG);d.text((tx,yy),txt,font=f(14),fill=AM,anchor="ms")
  x+=cell+gap
  if x>W+300:break
 # Actual guides over template contours, scale and labels remain independent of swipe.
 left=30*ppm;right=56*ppm;end=H-112*u
 for n in range(int(W/ppm)+1):
  xx=n*ppm;major=n%10==0;half=n%5==0;d.line((xx,0,xx,(33 if major else 24 if half else 12)*u),fill=FG,width=round((2.2 if major else 1.1)*u))
  if major:d.text((max(15*u,min(W-25*u,xx)),48*u),str(n),font=f(18,False),fill=FG,anchor="mm")
 for j,x in enumerate((left,right)):
  d.line((x,0,x,33*u),fill=AM,width=round(3.5*u));d.line((x,62*u,x,end),fill=AM,width=round(3.5*u))
  d.rounded_rectangle((x-24*u,end-23*u,x+24*u,end+23*u),radius=13*u,fill="#ffc84f" if j else "#e8a52c")
  for n in [-1,0,1]:d.line((x-11*u,end+n*7*u,x+11*u,end+n*7*u),fill=BG,width=round(3*u))
 d.rounded_rectangle((W/2-145*u,75*u,W/2+145*u,117*u),radius=9*u,fill=BG)
 d.text((W/2,98*u),"26,0 мм",font=f(35),fill=FG,anchor="mm")
 # Track without page chevrons.
 bx=W/2-82.5*u;by=H-83*u;d.line((bx,by,bx+165*u,by),fill="#53565b",width=round(3*u));d.line((bx+45*u,by,bx+85*u,by),fill=AM,width=round(3*u))
 d.rectangle((W-430*u,H-92*u,W,H-73*u),fill=BG);d.text((W-12*u,H-78*u),"Ручная калибровка",font=f(12,False),fill="#bdbdbd",anchor="rs");im.save("dist/Preview-template-strip.png")
 # Settings glass overlay (layout model using standard density 3).
 dp=3;im2=Image.blend(im,Image.new("RGB",(W,H),"black"),.68);dr=ImageDraw.Draw(im2)
 pw=min(W-24*dp,540*dp);ph=H-34*dp;l=(W-pw)/2;t=(H-ph)/2
 dr.rounded_rectangle((l,t,l+pw,t+ph),radius=22*dp,fill="#24262a",outline="#777a80",width=dp)
 df=lambda sz,b=True:ImageFont.truetype(bold if b else font,round(sz*dp))
 dr.text((W/2,t+30*dp),"Настройки",font=df(20),fill=FG,anchor="mm")
 rows=["Длинная сторона карты","Короткая сторона карты","Калибровка настоящей линейкой","Шаг дюймов: 1/16"]
 yy=t+58*dp
 for n in rows:
  rr=(l+16*dp,yy,l+pw-16*dp,yy+48*dp)
  if rr[3]>t+ph-12*dp:break
  dr.rounded_rectangle(rr,radius=20*dp,fill="#34363a",outline="#73767c",width=dp)
  dr.text((l+30*dp,yy+24*dp),n,font=df(15),fill=FG,anchor="lm")
  yy+=55*dp
 im2.save("dist/Preview-glass-settings.png")
 # Overflow stacked at the existing chevron location; underlying measurement stays visible.
 base=Image.open("dist/Preview-20x9.png").convert("RGB");dr=ImageDraw.Draw(base)
 dr.rectangle((W-440*u,H-92*u,W,H-75*u),fill=BG)
 for xx in (826,1150):dr.rounded_rectangle((xx,H-135*u,xx+90,H-90*u),radius=9*u,fill=BG)
 weights=7.65;bw=min((W-80*u-6*17*u)/weights,76*u);barW=bw*weights+6*17*u;ax=(W+barW)/2-bw/2;ay=H-50*u;pw=172*u;half=19*u
 for i,label in enumerate(["Спецшкала","Шаблоны 1:1"]):
  cy=ay-(23*u+8*u+half)-(1-i)*(2*half+8*u)
  rr=(ax-pw/2,cy-half,ax+pw/2,cy+half)
  dr.rounded_rectangle(rr,radius=half,fill="#34363a",outline="#85888b",width=round(1.6*u));dr.text((ax,cy),label,font=f(14),fill=FG,anchor="mm")
 base.save("dist/Preview-overflow-vertical.png")
stripPreview()
# LevelMath.Geometry host views; physically modelled angles but no sensor/device runtime.
def levelPreview(W,H,mode,name,xv=0.0,yv=0.0,relative=False,carbon=False,manual=False):
 u=min(W/900,H/450);im=Image.new("RGB",(W,H),"#161719" if carbon else BG);d=ImageDraw.Draw(im)
 if carbon:
  tile=max(5,7*u)
  for iy in range(int(H/tile)+1):
   for ix in range(int(W/tile)+1):
    x,y=ix*tile,iy*tile;d.rectangle((x,y,x+tile,y+tile),fill="#1b1c1e" if (ix+iy)%2==0 else "#18191b")
 def text(s,x,y,sz,col=FG,b=True):d.text((x,y),s,font=ImageFont.truetype(bold if b else font,round(sz*u)),fill=col,anchor="ms")
 def ln(points,col=FG,sw=2.7):d.line(points,fill=col,width=max(1,round(sw*u)),joint="curve")
 def oval(x,y,r,fill=None,outline="#85888b",sw=2):d.ellipse((x-r,y-r,x+r,y+r),fill=fill,outline=outline,width=max(1,round(sw*u)))
 def deg(n):return f"{n:+.1f}°".replace(".",",")
 green="#9be3a8" if ((xv*xv+yv*yv)**.5<=.35 if mode==0 else abs(yv if mode==2 else xv)<=.35) else "#68ba87"
 title=["Плашмя","Горизонтальный","Вертикальный"][mode]
 text(("Относительный угол" if relative else "Уровень")+" · "+title,W/2,37*u,24)
 text("Относительный 0°" if relative else ("Положение фиксировано" if manual else "Авто"),W/2,59*u,13,AM if relative else "#bdbfc3",False)
 top=70*u;bottom=H-95*u;cy=(top+bottom)/2
 if mode==0:
  cx=W*.32;rx=W*.69;r=min(W*.22,(bottom-top)*.45,115*u);br=r*.145
  oval(cx,cy,r,"#303237",sw=2.2)
  for f in (.28,.52,.76):oval(cx,cy,r*f,None,"#c4c7cb" if f==.28 else "#5b5e64",2 if f==.28 else 1.1)
  ln([(cx-r*.93,cy),(cx+r*.93,cy)],"#787b80",1);ln([(cx,cy-r*.93),(cx,cy+r*.93)],"#787b80",1)
  dx=xv/10;dy=-yv/10;n=max(1,(dx*dx+dy*dy)**.5);bx=cx+dx/n*(r-br-3*u);by=cy+dy/n*(r-br-3*u)
  oval(bx,by,br,green,"#caffca",1.6);d.ellipse((bx-br*.62,by-br*.69,bx+br*.1,by-br*.18),fill="#c9efd5")
  text("X · "+deg(xv),rx,cy-18*u,34);text("Y · "+deg(yv),rx,cy+28*u,34)
 else:
  v=mode==2;cx=W*.32 if v else W/2;cy=cy if v else min(cy-35*u,H*.42);half=min((bottom-top)*.45,120*u) if v else min(W*.35,260*u);thin=(30 if v else 32)*u;br=thin*.66
  r=(cx-(thin if v else half),cy-(half if v else thin),cx+(thin if v else half),cy+(half if v else thin))
  d.rounded_rectangle(r,radius=thin,fill="#303237",outline="#85888b",width=round(2.2*u))
  for sign in [-1,1]:
   if v:ln([(r[0]+4*u,cy+sign*br*1.25),(r[2]-4*u,cy+sign*br*1.25)],"#d0d2d4",2)
   else:ln([(cx+sign*br*1.25,r[1]+4*u),(cx+sign*br*1.25,r[3]-4*u)],"#d0d2d4",2)
  primary=yv if v else xv;offset=max(-1,min(1,primary/10))*(half-br-4*u);bx=cx if v else cx+offset;by=cy-offset if v else cy
  oval(bx,by,br,green,"#caffca",1.6);d.ellipse((bx-br*.62,by-br*.69,bx+br*.1,by-br*.18),fill="#c9efd5")
  text(deg(primary),W*.69 if v else W/2,(cy if v else H*.68)+13*u,52)
 text("Изменение наклона: 15,0°" if relative else "Откалибровано для этого положения",W/2,H-80*u,15,"#bdbfc3",False)
 # Native Canvas icon geometry in equivalent glass pills.
 ids=["back","levelMode","zero","levelCal","levelReset"];gap=12*u;bw=min((W-28*u-4*gap)/5,135*u);start=(W-bw*5-4*gap)/2;yy=H-50*u
 for i,icon in enumerate(ids):
  left=start+i*(bw+gap);cx=left+bw/2
  d.rounded_rectangle((left,yy-23*u,left+bw,yy+23*u),radius=23*u,fill="#34363a",outline="#85888b",width=round(1.6*u))
  def p(coords,col=FG,sw=2.7):ln([(cx+px*u,yy+py*u) for px,py in coords],col,sw)
  if icon=="back":p([(11,0),(-11,0),(-3,-8)]);p([(-11,0),(-3,8)])
  if icon=="levelMode":
   if mode==0:oval(cx,yy,13*u,None,FG,2.2);oval(cx,yy,5*u,None,FG,2.2)
   else:
    a,b=(6,17) if mode==2 else (17,6);d.rounded_rectangle((cx-a*u,yy-b*u,cx+a*u,yy+b*u),radius=6*u,outline=FG,width=round(2.2*u));oval(cx,yy,3.5*u,None,FG,2.2)
   if not manual:d.arc((cx-22*u,yy-22*u,cx+22*u,yy+22*u),220,315,fill=AM,width=round(1.8*u));p([(14,-17),(21,-13),(23,-20)],AM,1.8)
   else:d.rounded_rectangle((cx+12*u,yy+6*u,cx+23*u,yy+18*u),radius=2*u,fill=AM);d.arc((cx+14*u,yy+1*u,cx+21*u,yy+10*u),180,360,fill=AM,width=round(1.6*u))
  if icon=="zero":text("0°",cx,yy+6*u,17,AM if relative else FG)
  if icon=="levelCal":
   oval(cx,yy,12*u,None,FG,2.2);oval(cx,yy,4*u,None,FG,2.2)
   for a in [(-18,0,-12,0),(12,0,18,0),(0,-18,0,-12),(0,12,0,18)]:p([a[:2],a[2:]])
  if icon=="levelReset":d.arc((cx-13*u,yy-13*u,cx+13*u,yy+13*u),290,575,fill=FG,width=round(2.7*u));p([(5,-14),(13,-12),(12,-3)])
 im.save("dist/"+name+".png")
levelPreview(2048,914,0,"Preview-level-flat",2.4,-1.6)
levelPreview(2048,914,1,"Preview-level-horizontal",0,0)
levelPreview(2048,914,2,"Preview-level-vertical",0,15,True,True,True)
levelPreview(1800,1500,0,"Preview-level-fold",0,0)
# 0.1.6 actual layout geometry sketches.
def preview16(kind,W=2048,H=914):
 u=min(W/900,H/450);im=Image.new("RGB",(W,H),BG);d=ImageDraw.Draw(im)
 def txt(s,x,y,sz,col=FG,b=True):d.text((x,y),s,font=ImageFont.truetype(bold if b else font,round(sz*u)),fill=col,anchor="ms")
 def ln(pts,col=FG,sw=2.7):d.line(pts,fill=col,width=max(1,round(sw*u)),joint="curve")
 def arc(r,start,end,col=FG,sw=2.7):d.arc(r,start,end,fill=col,width=max(1,round(sw*u)))
 def pill(cx,cy,ww,hh=23*u):d.rounded_rectangle((cx-ww/2,cy-hh,cx+ww/2,cy+hh),radius=hh,fill="#34363a",outline="#85888b",width=round(1.6*u))
 def icon(cx,cy,name):
  def p(a,col=FG,sw=2.7):ln([(cx+x*u,cy+y*u) for x,y in a],col,sw)
  if name=="back":p([(11,0),(-11,0),(-3,-8)]);p([(-11,0),(-3,8)])
  if name=="mode":
   if kind=="edge":d.rounded_rectangle((cx-14*u,cy-5*u,cx+14*u,cy+5*u),radius=5*u,outline=FG,width=round(2.2*u));d.ellipse((cx-2.8*u,cy-2.8*u,cx+2.8*u,cy+2.8*u),outline=FG,width=round(2.2*u));arc((cx-17*u,cy-17*u,cx+17*u,cy+17*u),205,310,AM,1.7);p([(9,-12),(14,-11),(15,-16)],AM,1.7)
   elif kind=="hinge":p([(-14,8),(0,8),(10,-9)]);d.ellipse((cx-2.5*u,cy+5.5*u,cx+2.5*u,cy+10.5*u),outline=FG,width=round(2.2*u))
   else:p([(-13,10),(-13,-10),(13,10),(-13,10)])
  if name=="zero":txt("0°",cx,cy+6*u,17,AM if kind=="angle" else FG)
  if name=="cal":d.ellipse((cx-12*u,cy-12*u,cx+12*u,cy+12*u),outline=FG,width=round(2.2*u));d.ellipse((cx-4*u,cy-4*u,cx+4*u,cy+4*u),outline=FG,width=round(2.2*u));p([(-18,0),(-12,0)]);p([(12,0),(18,0)]);p([(0,-18),(0,-12)]);p([(0,12),(0,18)])
  if name=="plane":p([(-13,9),(-13,-9),(13,9),(-13,9)]);p([(-9,5),(-5,5),(-5,1)],AM)
  if name=="reset":arc((cx-12*u,cy-12*u,cx+12*u,cy+12*u),0,270);p([(-6,-17),(0,-12),(-6,-7)])
  if name=="90":txt("90°",cx,cy+6*u,17)
 def bar(names):
  gap=12*u;ww=min((W-28*u-gap*(len(names)-1))/len(names),135*u);start=(W-len(names)*ww-gap*(len(names)-1))/2;cy=H-50*u
  for i,n in enumerate(names):cx=start+i*(ww+gap)+ww/2;pill(cx,cy,ww);icon(cx,cy,n)
 if kind=="edge":
  txt("Уровень · Горизонтальный",W/2,37*u,24);txt("Авто",W/2,59*u,13,"#bdbfc3",False)
  txt("+4,2°",W/2,H*.31,54);ax=W/2+142*u;ay=H*.275;ln([(ax-12*u,ay),(ax+12*u,ay)],AM);ln([(ax+6*u,ay-6*u),(ax+12*u,ay),(ax+6*u,ay+6*u)],AM)
  cx=W/2;cy=H*.56;half=min(W*.34,250*u);off=half*.42;ln([(cx-half,cy),(cx+half,cy)],"#686b70",5);ln([(cx,cy-14*u),(cx,cy+14*u)],FG,2);ln([(cx,cy),(cx+off,cy)],AM,5);d.ellipse((cx+off-9*u,cy-9*u,cx+off+9*u,cy+9*u),fill="#68ba87",outline="#a2d7af",width=round(1.6*u))
  txt("Откалибровано для этого положения",W/2,H-80*u,15,"#bdbfc3",False);bar(["back","mode","zero","cal","reset"])
 elif kind=="angle":
  txt("Угломер",W/2,39*u,26);txt("Горизонтальная плоскость",W/2,62*u,14,AM,False);txt("87.0°",W/2,H*.46,75);txt("От прямого угла: -3.0°",W/2,H*.58,19,AM,False)
  cx=W/2;cy=H*.68;ln([(cx-24*u,cy),(cx+24*u,cy)],AM);ln([(cx+16*u,cy-7*u),(cx+24*u,cy),(cx+16*u,cy+7*u)],AM)
  txt("Гироскопический вектор · возможен дрейф",W/2,H-80*u,15,"#bdbfc3",False);bar(["back","mode","zero","plane","reset"])
 elif kind=="hinge":
  txt("Угол шарнира",W/2,40*u,27);txt("Датчик шарнира",W/2,64*u,14,AM,False);cx=W*.31;cy=H*.53;ll=min(126*u,H*.25);ln([(cx,cy),(cx-ll,cy)],FG,7);ln([(cx,cy),(cx,cy-ll)],AM,7);d.ellipse((cx-7*u,cy-7*u,cx+7*u,cy+7*u),fill=AM)
  txt("90.0°",W*.68,H*.49,60);txt("Поправка: -4.0°",W*.68,H*.58,16,"#bdbfc3",False);bar(["back","mode","90","reset"])
 elif kind=="settings":
  txt("Настройки",W/2,90*u,26);width=min(540*3,W-24*3);height=H-25*u;left=(W-width)/2;top=12*u;d.rounded_rectangle((left,top,left+width,top+height),radius=22*3,fill="#24262a",outline="#777a80",width=3);txt("Настройки",W/2,top+40*u,26)
  for i,n in enumerate(["Калибровка      ▾","Линейка      ▾","Уровень и угломер      ▾","Внешний вид      ▾"]):cy=top+(82+i*61)*u;pill(W/2,cy,width-90,26*u);txt(n,W/2,cy+6*u,20)
  pill(W/2,top+height-33*u,200*u,22*u);txt("Закрыть",W/2,top+height-26*u,17)
 im.save("dist/Preview-016-"+kind+".png")
for k in ["edge","angle","hinge","settings"]:preview16(k)
# 0.1.7 true-size comb model, not Android screenshot.
def combPreview(metric=True,mirror=False,name="Preview-019-metric"):
 W,H=2048,914;u=min(W/900,H/450);ppm=17.493;im=Image.new("RGB",(W,H),BG);d=ImageDraw.Draw(im)
 values=[.25,.3,.35,.4,.45,.5,.6,.7,.75,.8,.9,1,1.25,1.5,1.75,2,2.5,3,3.5,4,4.5,5,5.5,6] if metric else [84,80,76,72,68,64,60,56,52,48,44,42,40,38,36,34,32,30,28,27,26,25,24,22,20,19,18,16,15,14,13,12,11.5,11,10,9,8,7,6,5.5,5,4.5,4]
 def sy(y):return H-y if mirror else y
 def txt(s,x,y,sz,col=FG,b=True):d.text((x,y),s,font=ImageFont.truetype(bold if b else font,round(sz*u)),fill=col,anchor="ms")
 def line(pts,col=FG,sw=2.7):d.line(pts,fill=col,width=max(1,round(sw*u)),joint="curve")
 x=5*u;samples=[]
 for val in values:
  p=val if metric else 25.4/val;n=max(6,__import__('math').ceil(30/p));span=n*p*ppm;cell=max(span,72*u);first=x+(cell-span)/2;samples.append((val,p,n,x,cell,first));x+=cell+15*u
 length=x-15*u+5*u;target=.25 if metric else 84;off=max(0,min(length-W,next(s[3] for s in samples if s[0]==target)-5*u));maxDepth=0
 for val,p,n,x,cell,first in samples:
  if x+cell<off or x>off+W:continue
  dx=p*ppm;depth=dx*.48;maxDepth=max(maxDepth,depth);pts=[(first-off,sy(0))]
  for i in range(n):pts += [(first-off+(i+.5)*dx,sy(depth)),(first-off+(i+1)*dx,sy(0))]
  line(pts,AM,max(.7/u,min(2.2,dx*.16/u)))
  cx=x+cell/2-off;label=(str(val).rstrip("0").rstrip(".") if isinstance(val,float) else str(val)).replace(".",",")+(" мм" if metric else " TPI")
  if 60*u<cx<W-60*u:txt(label,cx,sy(depth+25*u),15); 
  if not metric and cell>=90*u and 60*u<cx<W-60*u:txt(f"{p:.3f}".replace(".",",")+" мм",cx,sy(depth+43*u),11,"#aeb1b5",False)
 info=max(100*u,min(H-185*u,maxDepth+85*u));txt("Шаг резьбы · "+("мм" if metric else "TPI"),W/2,sy(info),25)
 txt("Приложите болт вдоль края · сдвигайте образцы пальцем",W/2,sy(info+28*u),14,"#c3c5c9",False);txt("Только сравнение шага, не диаметра и профиля",W/2,sy(info+50*u),12,"#bdbdbd",False)
 txt("Масштаб откалиброван",W/2,sy(H-100*u),12,"#bdbdbd",False);track=min(W*.65,310*u);thumb=max(7*u,track*W/length);left=(W-track)/2;y=sy(H-85*u);line([(left,y),(left+track,y)],"#53565b",3);xx=left+(track-thumb)*off/max(1,length-W);line([(xx,y),(xx+thumb,y)],AM,3)
 ids=["mirror","type","back","template","level","settings"];gap=12*u;bw=min((W-28*u-5*gap)/6,135*u);start=(W-6*bw-5*gap)/2;cy=sy(H-50*u)
 for i,n in enumerate(ids):
  cx=start+i*(bw+gap)+bw/2;d.rounded_rectangle((cx-bw/2,cy-23*u,cx+bw/2,cy+23*u),radius=23*u,fill="#34363a",outline="#85888b",width=round(1.6*u))
  def p(a,col=FG,sw=2.7):line([(cx+q*u,cy+r*u) for q,r in a],col,sw)
  if n=="type":txt("мм" if metric else "TPI",cx,cy+6*u,17,AM)
  elif n=="mirror":p([(0,-12),(0,12)]);p([(-5,-7),(0,-12),(5,-7)]);p([(-5,7),(0,12),(5,7)])
  elif n=="back":p([(11,0),(-11,0),(-3,-8)]);p([(-11,0),(-3,8)])
  elif n=="template":txt("Шаблоны 1:1",cx,cy+6*u,min(17,bw/u/11*1.3))
  elif n=="level":
   d.rounded_rectangle((cx-20*u,cy-8*u,cx+20*u,cy+8*u),radius=8*u,outline=FG,width=round(2.7*u));d.ellipse((cx-4*u,cy-4*u,cx+4*u,cy+4*u),outline=FG,width=round(2.7*u))
  else:
   from math import pi,cos,sin
   pts=[(cx+cos(2*pi*j/32)*(10 if j%4 in(0,3) else 14)*u,cy+sin(2*pi*j/32)*(10 if j%4 in(0,3) else 14)*u) for j in range(32)];d.polygon(pts,fill=FG);d.ellipse((cx-5*u,cy-5*u,cx+5*u,cy+5*u),fill="#34363a")
 im.save("dist/"+name+".png")
combPreview(True,False,"Preview-019-metric")
combPreview(False,True,"Preview-019-TPI-mirror")
# 0.1.10 host preview of the lower hinge workspace, not a device capture.
def hingeLowerPreview(dialog=False):
 W,H=1961,1884;g_top=H*.5+min(H*.035,40*min(W/900,H/450));hh=H-g_top;u=min(W/900,hh/450);im=Image.new("RGB",(W,H),BG);d=ImageDraw.Draw(im)
 def tx(s,x,y,z,col=FG,b=True):d.text((x,y),s,font=ImageFont.truetype(bold if b else font,round(z*u)),fill=col,anchor="ms")
 def ln(pts,col=FG,sw=2.7):d.line(pts,fill=col,width=max(1,round(sw*u)),joint="curve")
 cx,cy=W*.31,g_top+hh*.56;le=min(126*u,hh*.20,cy-g_top-76*u,H-90*u-cy);a=88.7 if dialog else 178.4
 tx("Угол шарнира",W/2,g_top+40*u,27);tx("Датчик шарнира",W/2,g_top+64*u,14,AM,False);ln([(cx,cy),(cx-le,cy)],FG,7);ln([(cx,cy),(cx-le*cos(a*pi/180),cy-le*sin(a*pi/180))],AM,7);d.ellipse((cx-7*u,cy-7*u,cx+7*u,cy+7*u),fill=AM)
 tx(f"{a:.1f}°",W*.68,g_top+hh*.49,60);tx("Без поправки",W*.68,g_top+hh*.62,16,"#bdbfc3",False)
 bw=min((W-28*u-3*12*u)/4,135*u);start=(W-4*bw-36*u)/2;yy=H-50*u
 for i,n in enumerate(["←","⌞","90°","↻"]):
  x=start+i*(bw+12*u);d.rounded_rectangle((x,yy-23*u,x+bw,yy+23*u),radius=23*u,fill="#34363a",outline="#85888b",width=round(1.6*u));tx(n,x+bw/2,yy+8*u,25)
 if dialog:
  shade=Image.new("RGBA",(W,H),(0,0,0,173));im=Image.alpha_composite(im.convert("RGBA"),shade);d=ImageDraw.Draw(im);left=W*.2;right=W*.8;bottom=H-20;top=bottom-390
  d.rounded_rectangle((left,top,right,bottom),radius=45,fill="#24262a",outline="#85888b",width=3);tx("Калибровать 90°",W/2,top+75,24);tx("Раскройте телефон на эталонные 90°.",W/2,top+150,19,FG,False);tx("Поправка сохраняется отдельно для шарнира.",W/2,top+195,17,FG,False)
  for i,n in enumerate(["Отмена","Калибровать 90°"]):
   x=left+28+i*(right-left-40)/2;rr=x+(right-left-95)/2;d.rounded_rectangle((x,bottom-125,rr,bottom-28),radius=46,fill="#383a3e" if i==0 else "#4b4030",outline=FG if i==0 else AM,width=3);tx(n,(x+rr)/2,bottom-63,17,FG if i==0 else AM)
 im.convert("RGB").save("dist/Preview-0110-hinge"+("-cal" if dialog else "")+".png")
hingeLowerPreview(False);hingeLowerPreview(True)
# 0.1.11 direct-instrument host layout models, not Android captures
def instrument11(mode=1,fold=False):
 W,H=(1961,1884) if fold else (2048,914)
 top0=H*.5+min(H*.035,40*min(W/900,H/450)) if fold else 0
 u=min(W/900,(H-top0)/450);top=top0+8*u;bh=42*u;gap=8*u;bw=min(122*u,(W-24*u-2*gap)/3);left=(W-3*bw-2*gap)/2;offset=round(top+bh+8*u)
 im=Image.new("RGB",(W,H),BG);d=ImageDraw.Draw(im)
 def txt(s,x,y,size,col=FG,b=True):d.text((x,y),s,font=ImageFont.truetype(bold if b else font,round(size*u)),fill=col,anchor="ms")
 for i,name in enumerate(["Уровень","Угломер","Шарнир"]):
  x=left+i*(bw+gap);d.rounded_rectangle((x,top,x+bw,top+bh),radius=bh/2,fill="#34363a",outline=AM if i==mode else "#85888b",width=round((2.5 if i==mode else 1.6)*u));txt(name,x+bw/2,top+bh/2+5*u,17,AM if i==mode else FG)
 h=H-offset;u=min(W/900,h/450)
 if mode==1:
  txt("Угломер",W/2,offset+39*u,26);txt("Наклон между поверхностями",W/2,offset+62*u,14,AM,False);txt("87.0°",W/2,offset+h*.46,75,AM);txt("От прямого угла: -3.0°",W/2,offset+h*.58,19,AM,False);txt("Прикладывайте одной и той же стороной · возможен дрейф",W/2,H-80*u,15,"#bdbfc3",False)
  labels=["←","0°","∟","◎"]
 elif mode==0:
  txt("Уровень · Горизонтальный",W/2,offset+37*u,24);txt("Авто",W/2,offset+59*u,13,"#bdbfc3",False);txt("+8,0°",W/2,offset+h*.31,54,AM);cx=W/2;cy=offset+h*.56;half=min(W*.34,250*u);d.line([(cx-half,cy),(cx+half,cy)],fill="#686b70",width=round(5*u));d.line([(cx,cy),(cx+half*.8,cy)],fill=AM,width=round(5*u));d.ellipse((cx+half*.8-9*u,cy-9*u,cx+half*.8+9*u,cy+9*u),fill=AM);txt("Без ручной поправки",W/2,H-80*u,15,"#bdbfc3",False);labels=["←","⊙","0°","◎"]
 else:
  txt("Угол шарнира",W/2,offset+40*u,27);txt("Датчик шарнира",W/2,offset+64*u,14,AM,False);cx=W*.31;cy=offset+h*.56;le=min(126*u,h*.2,cy-offset-76*u,H-90*u-cy);d.line([(cx-le,cy),(cx,cy)],fill=FG,width=round(7*u));d.line([(cx,cy),(cx-le*cos(88.7*pi/180),cy-le*sin(88.7*pi/180))],fill=AM,width=round(7*u));txt("88.7°",W*.68,offset+h*.49,60,AM);txt("Без поправки",W*.68,offset+h*.62,16,"#bdbfc3",False);labels=["←","◎"]
 count=len(labels);gap=12*u;bw=min((W-28*u-(count-1)*gap)/count,135*u);left=(W-count*bw-(count-1)*gap)/2;cy=H-50*u
 for i,n in enumerate(labels):
  x=left+i*(bw+gap);d.rounded_rectangle((x,cy-23*u,x+bw,cy+23*u),radius=23*u,fill="#34363a",outline="#85888b",width=round(1.6*u));txt(n,x+bw/2,cy+7*u,25)
 im.save("dist/Preview-0111-"+str(mode)+".png")
instrument11(0);instrument11(1);instrument11(2,True)
