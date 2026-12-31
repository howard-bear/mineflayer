import json
W="execute in minecraft:overworld run "
c=[]; post=[]
def s(x): c.append(W+x)
def fill(a,b,blk,extra=""): s(f"fill {a[0]} {a[1]} {a[2]} {b[0]} {b[1]} {b[2]} {blk}{extra}")
def sb(p,blk): s(f"setblock {p[0]} {p[1]} {p[2]} {blk}")
def sign(p,lines,rot=4):
    m=",".join(json.dumps(json.dumps(l,ensure_ascii=False),ensure_ascii=False) for l in (lines+[""]*4)[:4])
    s(f"setblock {p[0]} {p[1]} {p[2]} oak_sign[rotation={rot}]{{front_text:{{messages:[{m}],has_glowing_text:1b}},back_text:{{messages:[{m}],has_glowing_text:1b}}}}")
def inter(x,y,z,tag): post.append(W+f'summon interaction {x}.5 {y} {z}.5 {{width:1.3f,height:2.3f,response:1b,Tags:["{tag}"]}}')
def pad(p,block,lines,tag,rot=4):
    sb(p,block); sign((p[0],p[1]+1,p[2]),lines,rot); inter(p[0],p[1],p[2],tag)
def back(p,rot=4): pad(p,"redstone_block",[{"text":"回出生点","color":"red","bold":True},"右键点我","Back to spawn",""],"yp.back",rot)
LIGHT="light[level=15]"
# ================= 冰上划船 =================
fill((6649,240,9249),(6771,240,9311),"quartz_bricks")
fill((6650,240,9250),(6770,240,9310),"blue_ice")
fill((6657,240,9257),(6763,241,9303),"snow_block")
for a,b in (((6649,241,9249),(6771,241,9249)),((6649,241,9311),(6771,241,9311)),((6649,241,9249),(6649,241,9311)),((6771,241,9249),(6771,241,9311))): fill(a,b,"quartz_bricks")
fill((6655,241,9249),(6657,241,9249),"air")
for (x,z) in ((6690,9252),(6705,9254),(6720,9252),(6735,9254),(6730,9308),(6715,9306),(6700,9308),(6685,9306)): sb((x,241,z),"snow_block")
# arches
fill((6665,241,9249),(6665,244,9249),"red_concrete"); fill((6665,242,9257),(6665,244,9257),"red_concrete"); fill((6665,245,9249),(6665,245,9257),"red_concrete")
fill((6710,242,9303),(6710,244,9303),"blue_concrete"); fill((6710,241,9311),(6710,244,9311),"blue_concrete"); fill((6710,245,9303),(6710,245,9311),"blue_concrete")
fill((6650,243,9250),(6770,243,9310),LIGHT," replace air")
# lobby
fill((6650,240,9241),(6662,240,9248),"smooth_quartz")
fill((6650,241,9241),(6662,241,9241),"white_stained_glass_pane"); fill((6650,241,9242),(6650,241,9248),"white_stained_glass_pane"); fill((6662,241,9242),(6662,241,9248),"white_stained_glass_pane")
for x in (6653,6659): sb((x,240,9244),"sea_lantern")
fill((6650,243,9241),(6662,243,9248),LIGHT," replace air")
sign((6658,241,9247),[{"text":"冰上划船","color":"aqua","bold":True},"右键木板领一条船","坐上去沿赛道跑一圈","过红门开始计时"],rot=8)
pad((6652,241,9246),"oak_planks",[{"text":"领一条船","color":"gold","bold":True},"右键点我","船会出现在赛道上",""],"yp.boatget",rot=8)
back((6660,241,9243),rot=8)
# ================= 射箭靶场 =================
fill((6790,240,9250),(6796,240,9270),"smooth_quartz")
fill((6796,241,9250),(6796,241,9270),"oak_fence")
fill((6790,241,9250),(6795,241,9250),"white_stained_glass_pane"); fill((6790,241,9270),(6795,241,9270),"white_stained_glass_pane"); fill((6790,241,9251),(6790,241,9269),"white_stained_glass_pane")
for z in (9255,9265): sb((6793,240,z),"sea_lantern")
fill((6790,243,9250),(6796,243,9270),LIGHT," replace air")
T=[(6808,242,9254),(6808,243,9260),(6808,242,9266),(6818,244,9252),(6818,246,9260),(6818,244,9268),(6828,247,9256),(6828,250,9260),(6828,248,9264)]
for (x,y,z) in T:
    sb((x,y,z),"target"); fill((x,y-2,z),(x,y-1,z),"oak_fence"); sb((x,y+1,z),"sea_lantern")
sign((6794,241,9258),[{"text":"射箭靶场","color":"gold","bold":True},"右键木桶领弓箭","离开时弓箭会收回","Archery / 弓道"])
sign((6794,241,9262),[{"text":"得分","color":"gold","bold":True},{"text":"近靶 +1","color":"green"},{"text":"中靶 +3","color":"yellow"},{"text":"远靶 +5","color":"red"}])
pad((6791,241,9253),"barrel",[{"text":"领弓箭","color":"gold","bold":True},"右键点我","箭射不完",""],"yp.arcbow",rot=12)
back((6791,241,9267),rot=12)
# ================= 弹跳床 =================
fill((6789,240,9284),(6805,240,9300),"smooth_quartz")
fill((6790,240,9285),(6804,240,9299),"slime_block")
for a,b in (((6789,241,9284),(6805,243,9284)),((6789,241,9300),(6805,243,9300)),((6789,241,9284),(6789,243,9300)),((6805,241,9284),(6805,243,9300))): fill(a,b,"lime_stained_glass")
fill((6789,241,9291),(6789,243,9293),"air")
fill((6790,244,9285),(6804,244,9299),LIGHT," replace air")
fill((6782,240,9288),(6788,240,9296),"smooth_quartz")
fill((6782,241,9288),(6788,241,9288),"white_stained_glass_pane"); fill((6782,241,9296),(6788,241,9296),"white_stained_glass_pane"); fill((6782,241,9289),(6782,241,9295),"white_stained_glass_pane")
sb((6785,240,9292),"sea_lantern"); fill((6782,243,9288),(6788,243,9296),LIGHT," replace air")
# tower with ladder (pillar at 6783,9290; ladder on east face at 6784)
fill((6783,241,9290),(6783,259,9290),"quartz_pillar")
fill((6783,260,9289),(6792,260,9291),"smooth_quartz")
sb((6784,260,9290),"air")
fill((6784,241,9290),(6784,260,9290),"ladder[facing=east]")
fill((6783,261,9289),(6783,261,9291),"white_stained_glass_pane")
fill((6783,263,9289),(6792,263,9291),LIGHT," replace air")
sign((6787,241,9289),[{"text":"弹跳床","color":"green","bold":True},"走进去跳一跳","爬梯子从高台跳下","弹得更高!"],rot=0)
back((6783,241,9295),rot=12)
open('cmds_build.txt','w').write("\n".join(c)+"\n")
c=[]
pad((11,65,27),"blue_ice",[{"text":"冰上划船","color":"aqua","bold":True},"右键点我传送","Ice Boat Race",""],"yp.goboat")
pad((11,65,29),"target",[{"text":"射箭靶场","color":"gold","bold":True},"右键点我传送","Archery",""],"yp.goarc")
pad((11,65,31),"slime_block",[{"text":"弹跳床","color":"green","bold":True},"右键点我传送","Trampoline",""],"yp.gotramp")
open('cmds_post.txt','w').write("\n".join(c+post)+"\n")
print("build",len(open('cmds_build.txt').read().splitlines()),"post",len(c+post))
