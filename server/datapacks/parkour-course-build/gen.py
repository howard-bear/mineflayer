import json
DX,DY,DZ=6740,46,9170
W="execute in minecraft:overworld run "
cmds=[]
def s(c): cmds.append(W+c)
def P(x,y,z): return f"{x+DX} {y+DY} {z+DZ}"
def sign(x,y,z,lines,rot=None,wall=None):
    lines=(lines+[""]*4)[:4]
    m=",".join(json.dumps(json.dumps(l,ensure_ascii=False),ensure_ascii=False) for l in lines)
    blk=f"oak_wall_sign[facing={wall}]" if wall else f"oak_sign[rotation={rot or 0}]"
    s(f"setblock {P(x,y,z)} {blk}{{front_text:{{messages:[{m}],has_glowing_text:1b}},back_text:{{messages:[{m}],has_glowing_text:1b}}}}")
# floor + border + glass wall
s(f"fill {P(24,64,2)} {P(57,64,28)} grass_block")
for a,b in [((24,64,2),(57,64,2)),((24,64,28),(57,64,28)),((24,64,2),(24,64,28)),((57,64,2),(57,64,28))]:
    s(f"fill {P(*a)} {P(*b)} smooth_stone")
    s(f"fill {P(a[0],65,a[2])} {P(b[0],67,b[2])} glass")
for x in range(28,57,7):
    for z in range(5,28,7):
        s(f"setblock {P(x,64,z)} sea_lantern")
# start
sx,sy,sz=30,66,8
s(f"fill {P(sx-1,65,sz-1)} {P(sx+1,65,sz+1)} lime_concrete")
sign(sx-1,66,sz-1,[{"text":"跑酷起点","color":"green","bold":True},"START / スタート",{"text":"沿彩色方块往前跳"},"/trigger pk_back"],rot=4)
colors=['red_concrete','orange_concrete','yellow_concrete','lime_concrete','light_blue_concrete','cyan_concrete','blue_concrete','purple_concrete','magenta_concrete','pink_concrete']
x,y,z=sx,sy,sz; path=[(x,y,z)]
rows=[8,11,14,17,20]; xlo,xhi=30,46; d=1; ri=0
while len(path)<=16 and ri<len(rows):
    nx=x+3*d
    if nx<xlo or nx>xhi:
        ri+=1
        if ri>=len(rows): break
        y+=1; z=rows[ri]; d=-d; path.append((x,y,z))
    else:
        x=nx; path.append((x,y,z))
for i,(bx,by,bz) in enumerate(path):
    s(f"setblock {P(bx,by,bz)} {colors[i%len(colors)]}")
cx,cy,cz=path[7]
s(f"fill {P(cx-1,cy,cz-1)} {P(cx+1,cy,cz+1)} smooth_stone")
sign(cx,cy+1,cz+1,[{"text":"加油! 一半啦","color":"gold"},"Halfway","がんばれ",""],rot=0)
fx,fy,fz=path[-1]
s(f"fill {P(fx,fy,fz-1)} {P(fx+2,fy,fz+1)} gold_block")
sign(fx+2,fy+1,fz,[{"text":"你赢了!","color":"gold","bold":True},"YOU WIN! 勝利!","再来一次?",""],rot=4)
s(f"setblock {P(fx+2,fy+1,fz+1)} sea_lantern")
# return pad at arrival
s(f"setblock {P(25,65,10)} redstone_block")
sign(25,66,10,[{"text":"回出生点","color":"red","bold":True},"右键点我","Back to spawn",""],rot=12)
open('cmds_course.txt','w').write("\n".join(cmds)+"\n")
spawn=[W+"setblock 11 65 13 emerald_block"]
cmds=[]; DX=DY=DZ=0
sign(11,66,13,[{"text":"跑酷场","color":"green","bold":True},"右键点我传送","Parkour / パルクール",""],rot=4)
open('cmds_spawn.txt','w').write("\n".join(spawn+cmds)+"\n")
print("path", [(a+6740,b+46,c+9170) for a,b,c in path])
print("cp", (cx+6740,cy+46,cz+9170), "finish", (fx+6740,fy+46,fz+9170))
