import json, math
W="execute in minecraft:overworld run "
cmds=[]; lights=[]; cps=[]; allblocks=[]
def s(c): cmds.append(W+c)
def sb(x,y,z,b): s(f"setblock {x} {y} {z} {b}"); allblocks.append((x,y,z))
def fill(x1,y1,z1,x2,y2,z2,b): s(f"fill {x1} {y1} {z1} {x2} {y2} {z2} {b}")
def sign(x,y,z,lines,rot=4):
    lines=(lines+[""]*4)[:4]
    m=",".join(json.dumps(json.dumps(l,ensure_ascii=False),ensure_ascii=False) for l in lines)
    s(f"setblock {x} {y} {z} oak_sign[rotation={rot}]{{front_text:{{messages:[{m}],has_glowing_text:1b}},back_text:{{messages:[{m}],has_glowing_text:1b}}}}")
def light(x,y,z): lights.append((x,y,z))
cur=None; curtop=None; njumps=0; maxx=0
def lim(d,hard):
    if d<=-0.9: return 4
    if d<=0.01: return 4 if hard else 3
    if d<=0.51: return 3
    if d<=1.01: return 2
    raise SystemExit(f"too high {d} at {cur}")
def jump(dx,dz,block,dy=0,h=1.0,hard=False,ext=None,lit=True):
    """place landing block at offset; dy = block-y offset; h = height of landing block top above its y"""
    global cur,curtop,njumps,maxx
    x,y,z=cur; nx,ny,nz=x+dx,y+dy,z+dz; top=ny+h
    g=math.hypot(max(0,abs(dx)-1),max(0,abs(dz)-1)); L=lim(top-curtop,hard)
    if g>L+1e-6: raise SystemExit(f"gap {g:.2f}>{L} dtop {top-curtop} at {cur}->{(nx,ny,nz)}")
    sb(nx,ny,nz,block)
    if ext:
        for (ex,ez) in ext: sb(nx+ex,ny,nz+ez,block)
    if lit: light(nx,ny+3,nz)
    cur=(nx,ny,nz); curtop=top; njumps+=1; maxx=max(maxx,nx)
def walk(dx,dz):
    global cur; cur=(cur[0]+dx,cur[1],cur[2]+dz)
def checkpoint(dx,dz,dy,block,title,sub,accent,hard=False):
    """5(z) x 3(x) platform whose west-middle block is the landing block; arch on the west edge; cur ends at east-middle"""
    global cur,curtop
    jump(dx,dz,block,dy=dy,hard=hard)
    x,y,z=cur
    fill(x,y,z-2,x+2,y,z+2,block)
    sb(x+1,y,z,"sea_lantern")
    for zz in (z-2,z+2): fill(x,y+1,zz,x,y+4,zz,accent)
    fill(x,y+5,z-2,x,y+5,z+2,accent)
    sign(x+1,y+1,z+2,[{"text":title,"color":"gold","bold":True},sub,{"text":"✔ 检查点","color":"green"},"掉下去会回到这里"])
    cps.append((x+1,y+1,z))
    cur=(x+2,y,z); curtop=y+1
# ---------------- lobby ----------------
LX,LY,LZ=6767,240,9178
fill(6762,LY,9173,6771,LY,9183,"smooth_quartz")
fill(6762,LY,9173,6771,LY,9173,"quartz_bricks"); fill(6762,LY,9183,6771,LY,9183,"quartz_bricks"); fill(6762,LY,9173,6762,LY,9183,"quartz_bricks")
fill(6762,LY+1,9173,6771,LY+1,9173,"white_stained_glass_pane"); fill(6762,LY+1,9183,6771,LY+1,9183,"white_stained_glass_pane"); fill(6762,LY+1,9174,6762,LY+1,9182,"white_stained_glass_pane")
for (x,z) in ((6764,9175),(6764,9181),(6769,9175),(6769,9181)): sb(x,LY,z,"sea_lantern")
sb(6765,LY+1,9180,"redstone_block"); sign(6765,LY+2,9180,[{"text":"回出生点","color":"red","bold":True},"右键点我","Back to spawn",""],rot=12)
sign(6770,LY+1,9176,[{"text":"羊羊跑酷","color":"gold","bold":True},"共 6 关 · 6 Stages","掉下去自动回检查点",{"text":"加油!","color":"green"}])
sign(6770,LY+1,9180,[{"text":"怎么玩","color":"aqua","bold":True},"踩绿色台开始计时","/trigger pk_back 回检查点","/trigger pk_quit 退出"])
# start pad (lime) x6772..6774
fill(6772,LY,9177,6774,LY,9179,"lime_concrete"); light(6773,LY+3,9178)
START=(6773,LY+1,9178)
cur=(6774,LY,9178); curtop=LY+1
C=['white_concrete','light_blue_concrete','cyan_concrete','lime_concrete','yellow_concrete','orange_concrete','pink_concrete','magenta_concrete']
ci=0
def col():
    global ci; ci+=1; return C[ci%len(C)]
# ---------------- Stage 1: 新手热身 ----------------
jump(2,0,col()); jump(2,0,col()); jump(3,0,col()); jump(2,1,col()); jump(3,0,col(),dy=1)
jump(2,-1,col()); jump(3,-1,col()); jump(3,0,col(),dy=1); jump(2,2,col()); jump(3,0,col())
jump(3,1,col(),dy=1); jump(2,-2,col()); jump(4,0,col())
checkpoint(3,0,0,"oak_planks","第 2 关 · 攀爬","Stage 2 · Climb","oak_log")
# ---------------- Stage 2: 梯子 / 藤蔓 ----------------
def ladder_tower(gapx,height,block="stone_bricks"):
    global cur,curtop,njumps
    x,y,z=cur; px=x+gapx+2          # ladder column at px-1, pillar at px
    fill(px,y,z,px,y+height,z,block)
    fill(px-1,y+1,z,px-1,y+height,z,"ladder[facing=west]")
    light(px,y+height+3,z); allblocks.append((px,y,z))
    cur=(px,y+height,z); curtop=y+height+1; njumps+=1
jump(3,0,"spruce_planks"); ladder_tower(1,4)
jump(3,0,"spruce_planks",dy=-1); jump(2,2,"spruce_planks"); ladder_tower(1,3,"mossy_stone_bricks")
jump(2,-2,"spruce_planks",dy=-1); jump(3,0,"oak_leaves[persistent=true]"); jump(3,-1,"oak_leaves[persistent=true]",dy=1)
ladder_tower(1,5,"stone_bricks"); jump(3,1,"spruce_planks",dy=-2); jump(3,0,"spruce_planks")
checkpoint(3,0,0,"prismarine_bricks","第 3 关 · 史莱姆","Stage 3 · Slime","sea_lantern")
# ---------------- Stage 3: 史莱姆下落 + 半砖 ----------------
def slime_drop(dx,dz,drop):
    global cur,curtop,njumps
    x,y,z=cur; nx,ny,nz=x+dx,y-drop,z+dz
    fill(nx-1,ny,nz-1,nx+1,ny,nz+1,"slime_block"); light(nx,ny+3,nz); allblocks.append((nx,ny,nz))
    cur=(nx+1,ny,nz); curtop=ny+1; njumps+=1
slime_drop(3,0,4)
jump(3,0,"smooth_stone_slab[type=bottom]",dy=0,h=0.5); jump(3,1,"smooth_stone_slab[type=bottom]",dy=0,h=0.5); jump(3,0,"lime_concrete",dy=0)
jump(3,-1,"smooth_stone_slab[type=bottom]",dy=1,h=0.5); jump(3,0,"lime_concrete",dy=0)
slime_drop(4,1,3)
jump(3,0,"lime_stained_glass",dy=1); jump(3,-2,"lime_stained_glass"); jump(2,0,"lime_stained_glass",dy=1); jump(3,1,"smooth_stone_slab[type=bottom]",dy=1,h=0.5); jump(3,0,"lime_concrete",dy=0)
checkpoint(3,0,1,"snow_block","第 4 关 · 冰面","Stage 4 · Ice","blue_ice")
# ---------------- Stage 4: 冰面滑行 ----------------
def ice_strip(gap,dz=0,dy=0,length=5):
    global cur,curtop,njumps
    x,y,z=cur; nx=x+gap+1; ny=y+dy; nz=z+dz
    g=math.hypot(gap,max(0,abs(dz)-1))
    if g>lim(dy,False): raise SystemExit("ice gap")
    fill(nx,ny,nz,nx+length-1,ny,nz,"packed_ice"); light(nx+2,ny+3,nz); allblocks.append((nx,ny,nz))
    cur=(nx+length-1,ny,nz); curtop=ny+1; njumps+=1
ice_strip(2); ice_strip(3); ice_strip(2,dz=1,dy=1); ice_strip(3); ice_strip(2,dz=-2); ice_strip(3,dy=0)
jump(3,0,"snow_block",dy=1); jump(3,1,"snow_block")
checkpoint(3,0,0,"nether_bricks","第 5 关 · 细柱","Stage 5 · Poles","red_nether_bricks")
# ---------------- Stage 5: 栅栏 / 细柱 ----------------
F="nether_brick_fence"
jump(2,0,F,dy=0,h=1.5); jump(2,0,F,dy=0,h=1.5); jump(2,1,F,dy=0,h=1.5); jump(2,-1,"nether_bricks",dy=1); 
jump(3,0,"cobblestone_wall",dy=0,h=1.5); jump(3,-1,"cobblestone_wall",dy=0,h=1.5); jump(3,0,"cobblestone_wall",dy=0,h=1.5); jump(2,1,"nether_bricks",dy=1)
jump(3,0,"nether_brick_wall",dy=0,h=1.5); jump(3,0,"nether_brick_wall",dy=0,h=1.5); jump(2,0,"nether_brick_wall",dy=1,h=1.5); jump(3,1,"nether_bricks",dy=0)
jump(2,0,F,dy=0,h=1.5); jump(2,-1,F,dy=0,h=1.5); jump(3,0,"nether_bricks",dy=0)
checkpoint(3,0,0,"purpur_block","第 6 关 · 终极挑战","Stage 6 · FINAL","purpur_pillar")
# ---------------- Stage 6: 终极(4 格远跳 + 连续上升)----------------
def runway(gap,dz=0,dy=0,length=3,block="obsidian",hard=False):
    global cur,curtop,njumps
    x,y,z=cur; nx=x+gap+1; ny=y+dy; nz=z+dz
    g=math.hypot(gap,max(0,abs(dz)-1))
    if g>lim(dy,hard)+1e-6: raise SystemExit("runway gap")
    fill(nx,ny,nz,nx+length-1,ny,nz,block); light(nx+1,ny+3,nz); allblocks.append((nx,ny,nz))
    cur=(nx+length-1,ny,nz); curtop=ny+1; njumps+=1
runway(3); runway(4,hard=True); runway(3,dz=1,dy=1,length=3) if False else runway(2,dz=1,dy=1)
jump(3,0,"crying_obsidian"); jump(2,0,"crying_obsidian",dy=1); jump(2,-1,"crying_obsidian",dy=1); jump(2,0,"crying_obsidian",dy=1)
runway(3,block="purple_concrete"); runway(4,hard=True,block="purple_concrete"); 
jump(3,1,"end_rod",dy=0,h=1.0) if False else jump(3,1,"purple_stained_glass")
jump(3,-1,"purple_stained_glass",dy=1); jump(2,0,F.replace("nether_brick","crimson") ,dy=0,h=1.5); jump(2,0,"crimson_fence",dy=0,h=1.5); jump(3,0,"purple_concrete",dy=0)
runway(3,block="gold_block",length=1)
# finish island 7x7
x,y,z=cur
fill(x,y,z-3,x+6,y,z+3,"gold_block"); fill(x+2,y,z-1,x+4,y,z+1,"emerald_block"); sb(x+3,y,z,"beacon")
for (ex,ez) in ((x,z-3),(x,z+3),(x+6,z-3),(x+6,z+3)): fill(ex,y+1,ez,ex,y+3,ez,"quartz_pillar"); sb(ex,y+4,ez,"sea_lantern")
sign(x+5,y+1,z-1,[{"text":"🏆 通关!","color":"gold","bold":True},"YOU WIN! 勝利!","你太厉害了","右键红石块回家"])
sb(x+5,y+1,z+1,"redstone_block"); sign(x+5,y+2,z+1,[{"text":"回出生点","color":"red","bold":True},"右键点我","Back to spawn",""],rot=4)
FIN=(x+1,y+1,z); BACK2=(x+5,y+1,z+1); maxx=x+6
for (lx,ly,lz) in lights: s(f"setblock {lx} {ly} {lz} light[level=15] keep")
open('cmds_build.txt','w').write("\n".join(cmds)+"\n")
post=[W.replace(" run "," ")+f"positioned {START[0]} {START[1]} {START[2]} run function yygames:parkour/set_start"]
for c in cps: post.append(W.replace(" run "," ")+f"positioned {c[0]} {c[1]} {c[2]} run function yygames:parkour/set_checkpoint")
post.append(W.replace(" run "," ")+f"positioned {FIN[0]} {FIN[1]} {FIN[2]} run function yygames:parkour/set_finish")
post.append(W+'summon interaction 6765.5 %d 9180.5 {width:1.3f,height:2.3f,response:1b,Tags:["yp.back"]}' % (LY+1))
post.append(W+f'summon interaction {BACK2[0]}.5 {BACK2[1]} {BACK2[2]}.5 {{width:1.3f,height:2.3f,response:1b,Tags:["yp.back"]}}')
open('cmds_post.txt','w').write("\n".join(post)+"\n")
ys=[b[1] for b in allblocks]; zs=[b[2] for b in allblocks]
print("commands",len(cmds),"jumps",njumps,"x",6762,"..",maxx,"y",min(ys),"..",max(ys)+6,"z",min(zs)-3,"..",max(zs)+3)
print("start",START,"cps",cps,"finish",FIN,"back2",BACK2)
