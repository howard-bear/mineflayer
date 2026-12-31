import json, random
W="execute in minecraft:overworld run "
c=[]
def s(x): c.append(W+x)
def fill(a,b,blk,extra=""): s(f"fill {a[0]} {a[1]} {a[2]} {b[0]} {b[1]} {b[2]} {blk}{extra}")
def sb(p,blk): s(f"setblock {p[0]} {p[1]} {p[2]} {blk}")
def sign(p,lines,rot=4):
    m=",".join(json.dumps(json.dumps(l,ensure_ascii=False),ensure_ascii=False) for l in (lines+[""]*4)[:4])
    s(f"setblock {p[0]} {p[1]} {p[2]} oak_sign[rotation={rot}]{{front_text:{{messages:[{m}],has_glowing_text:1b}},back_text:{{messages:[{m}],has_glowing_text:1b}}}}")
post=[]
def inter(x,y,z,tag): post.append(W+f'summon interaction {x}.5 {y} {z}.5 {{width:1.3f,height:2.3f,response:1b,Tags:["{tag}"]}}')
def back(p,rot=4):
    sb(p,"redstone_block"); sign((p[0],p[1]+1,p[2]),[{"text":"回出生点","color":"red","bold":True},"右键点我","Back to spawn",""],rot); inter(p[0],p[1],p[2],"yp.back")
# ================= 1. 高空跳水 =================
fill((6700,238,9168),(6720,240,9188),"smooth_quartz")
def pool(x1,z1,x2,z2,ring):
    fill((x1-1,240,z1-1),(x2+1,240,z2+1),ring)
    fill((x1,239,z1),(x2,240,z2),"water")
pool(6703,9171,6707,9175,"lime_concrete")      # big 5x5
pool(6713,9180,6715,9182,"yellow_concrete")    # mid 3x3
pool(6710,9176,6710,9176,"red_concrete")       # small 1x1
for (x,z) in ((6701,9169),(6719,9169),(6701,9187),(6719,9187),(6710,9184)): sb((x,240,z),"sea_lantern")
# top deck y=284
fill((6694,284,9168),(6699,284,9188),"smooth_quartz")
fill((6694,285,9168),(6699,285,9168),"white_stained_glass_pane"); fill((6694,285,9188),(6699,285,9188),"white_stained_glass_pane"); fill((6694,285,9169),(6694,285,9187),"white_stained_glass_pane")
for z in (9170,9178,9186): sb((6696,284,z),"sea_lantern")
fill((6700,284,9173),(6703,284,9173),"lime_concrete")      # board to big pool
fill((6700,284,9181),(6711,284,9181),"yellow_concrete")    # board to mid pool
fill((6700,284,9176),(6708,284,9176),"red_concrete")       # board to small pool
sign((6698,285,9172),[{"text":"高空跳水","color":"aqua","bold":True},"从跳板跳进水池","High Dive","没跳中也不会受伤"])
sign((6698,285,9178),[{"text":"得分","color":"gold","bold":True},{"text":"绿圈大池 +1","color":"green"},{"text":"黄圈中池 +3","color":"yellow"},{"text":"红圈小池 +10","color":"red"}])
back((6696,285,9184),rot=12)
# ================= 2. 踩踩消失 =================
fill((6699,239,9199),(6715,239,9215),"smooth_quartz")
for (a,b) in (((6699,240,9199),(6715,265,9199)),((6699,240,9215),(6715,265,9215)),((6699,240,9199),(6699,265,9215)),((6715,240,9199),(6715,265,9215))): fill(a,b,"light_blue_stained_glass")
fill((6700,240,9200),(6714,241,9214),"water")
for y in (250,256,262): fill((6700,y,9200),(6714,y,9214),"white_concrete")
for y in (253,259,266): fill((6700,y,9200),(6714,y,9214),"light[level=15]"," replace air")
fill((6716,262,9203),(6722,262,9211),"smooth_quartz")
fill((6716,263,9203),(6722,263,9203),"white_stained_glass_pane"); fill((6716,263,9211),(6722,263,9211),"white_stained_glass_pane"); fill((6722,263,9204),(6722,263,9210),"white_stained_glass_pane")
fill((6715,263,9205),(6715,265,9209),"air")                 # doorway
for z in (9205,9209): sb((6719,262,z),"sea_lantern")
sign((6717,263,9204),[{"text":"踩踩消失","color":"gold","bold":True},"踩过的地板会消失","一共三层 掉进水里出局","看谁撑得久"])
back((6721,263,9210),rot=4)
# ================= 3. 迷宫 =================
random.seed(2027)
N=15; X0,Z0=6660,9168
fill((X0,240,Z0),(X0+30,240,Z0+30),"moss_block")
fill((X0,241,Z0),(X0+30,243,Z0+30),"stone_bricks")
seen=[[False]*N for _ in range(N)]; stack=[(0,0)]; seen[0][0]=True; open_cells=[]
def cell(i,j): return (X0+1+2*i, Z0+1+2*j)
carve=[]
carve.append(cell(0,0))
while stack:
    i,j=stack[-1]
    nb=[(i+di,j+dj,di,dj) for di,dj in ((1,0),(-1,0),(0,1),(0,-1)) if 0<=i+di<N and 0<=j+dj<N and not seen[i+di][j+dj]]
    if not nb: stack.pop(); continue
    ni,nj,di,dj=random.choice(nb); seen[ni][nj]=True
    x,z=cell(i,j); carve.append((x+di,z+dj)); carve.append(cell(ni,nj)); stack.append((ni,nj))
# merge carve cells into runs along x
cs=set(carve)
done=set()
for (x,z) in sorted(cs,key=lambda p:(p[1],p[0])):
    if (x,z) in done: continue
    x2=x
    while (x2+1,z) in cs and (x2+1,z) not in done: x2+=1
    for xx in range(x,x2+1): done.add((xx,z))
    fill((x,241,z),(x2,243,z),"air")
fill((X0,241,Z0+1),(X0,243,Z0+1),"air")                      # entrance (west wall of cell 0,0)
fill((X0+30,241,Z0+29),(X0+30,243,Z0+29),"air")              # exit (east wall of cell 14,14)
fill((X0,243,Z0),(X0+30,243,Z0+30),"light[level=15]"," replace air")
fill((X0,244,Z0),(X0+30,244,Z0+30),"barrier")
# lobby (west) x6653..6659 z9165..9173
fill((6653,240,9165),(6659,240,9173),"smooth_quartz")
fill((6653,241,9165),(6659,241,9165),"white_stained_glass_pane"); fill((6653,241,9173),(6659,241,9173),"white_stained_glass_pane"); fill((6653,241,9166),(6653,241,9172),"white_stained_glass_pane")
for z in (9167,9171): sb((6656,240,z),"sea_lantern")
sign((6658,241,9167),[{"text":"迷宫","color":"green","bold":True},"从这里进 找到出口","Maze / 迷路","走出去会公布用时"])
back((6655,241,9171),rot=12)
# exit pad x6691..6693 z9196..9198
fill((6691,240,9196),(6693,240,9198),"gold_block")
fill((6691,241,9195),(6694,243,9195),"glass"); fill((6691,241,9199),(6694,243,9199),"glass"); fill((6694,241,9196),(6694,243,9198),"glass"); fill((6691,244,9195),(6694,244,9199),"glass")
open('cmds_build.txt','w').write("\n".join(c)+"\n")
# spawn pads
sp=[]
c=[]
def pad(z,block,lines,tag):
    sb((11,65,z),block); sign((11,66,z),lines); c.append(W+f'summon interaction 11.5 65 {z}.5 {{width:1.3f,height:2.3f,response:1b,Tags:["{tag}"]}}')
pad(21,"prismarine_bricks",[{"text":"高空跳水","color":"aqua","bold":True},"右键点我传送","High Dive",""],"yp.godive")
pad(23,"orange_concrete",[{"text":"踩踩消失","color":"gold","bold":True},"右键点我传送","地板会消失!",""],"yp.gofloor")
pad(25,"mossy_stone_bricks",[{"text":"迷宫","color":"green","bold":True},"右键点我传送","Maze / 迷路",""],"yp.gomaze")
open('cmds_post.txt','w').write("\n".join(post+c)+"\n")
print("build",len(open('cmds_build.txt').read().splitlines()),"post",len(post+c))
