import math, json, collections
W="execute in minecraft:overworld run "
floor={}   # (x,z)->(y,block)
def put(x,z,y,b="blue_ice"): floor[(x,z)]=(y,b)
# Leg A (east), 3 gentle steps down
for x in range(6660,6749):
    y=270 if x<6692 else 269 if x<6712 else 268 if x<6732 else 267
    for z in range(9257,9264): put(x,z,y)
# Turn 1 (east end) centre (6748,9271) r 8..14
for x in range(6748,6764):
    for z in range(9255,9288):
        r=math.hypot(x-6748,z-9271)
        if 7.5<=r<=14.5: put(x,z,267)
# Leg B (west) with cliff at x=6738 : 267 -> 261
for x in range(6672,6749):
    y=267 if x>=6738 else 261
    for z in range(9279,9286): put(x,z,y)
divider=set()
# Turn 2 (west end) centre (6672,9293): outer lane r 8.5..14.5, inner lane r 2.5..6.5, divider between
for x in range(6656,6673):
    for z in range(9277,9310):
        r=math.hypot(x-6672,z-9293)
        if 8.5<=r<=14.5 or 2.5<=r<=6.5: put(x,z,261)
        elif 6.5<r<8.5: divider.add((x,z)); floor.pop((x,z),None)
# wedges feeding / leaving the inner lane, and splitter noses
for x in range(6673,6691):
    k=min(4,(6690-x)//2)
    for d in range(0,k+1):
        put(x,9286+d,261); put(x,9300-d,261)
for x in range(6673,6676):
    for z in (9285,9286,9300,9301): divider.add((x,z)); floor.pop((x,z),None)
# Leg C (east) to finish
for x in range(6672,6765):
    y=261 if x<6726 else 260
    for z in range(9301,9308):
        if (x,z) not in divider: put(x,z,y)
# snow obstacles: leg C chicane + inner lane of the fork
for (x0,z0) in ((6698,9301),(6706,9304),(6714,9301)):
    for x in (x0,x0+1):
        for z in range(z0,z0+4): put(x,z,261,"snow_block")
mounds=[(6702,9307),(6710,9301),(6718,9307)]
for (x,z),(y,b) in list(floor.items()):
    r=math.hypot(x-6672,z-9293)
    if x<=6669 and abs(z-9293)<=1 and 4.5<=r<=6.5: put(x,z,y,"snow_block")
# ---------- derive walls ----------
walls={}   # (x,z)->(bottom,top,block)
for (x,z),(y,b) in floor.items():
    for dx in (-1,0,1):
        for dz in (-1,0,1):
            p=(x+dx,z+dz)
            if p in floor or p in walls: continue
            adj=[floor[(p[0]+a,p[1]+c)][0] for a in (-1,0,1) for c in (-1,0,1) if (p[0]+a,p[1]+c) in floor]
            near=[floor[(p[0]+a,p[1]+c)][0] for a in range(-2,3) for c in range(-2,3) if (p[0]+a,p[1]+c) in floor]
            top=max(near)+3; blk="snow_block" if p in divider else "packed_ice"
            if 6704<=p[0]<=6737 and p[1] in (9278,9286): top=270
            if 6738<=p[0]<=6742 and p[1] in (9278,9286): blk="yellow_concrete"
            walls[p]=(min(adj)+1,top,blk)
for p in divider:
    if p not in walls: walls[p]=(262,264,"snow_block")
# cliff face fill under higher neighbours
faces=[]
for (x,z),(y,b) in floor.items():
    lows=[floor[(x+a,z+c)][0] for a,c in ((1,0),(-1,0),(0,1),(0,-1)) if (x+a,z+c) in floor]
    if lows and y-min(lows)>=2: faces.append((x,z,min(lows),y-1))
cmds=[]
def s(c): cmds.append(W+c)
def runs(items):
    """items: dict (x,z)->key ; yield (z,x1,x2,key) runs along x"""
    by=collections.defaultdict(list)
    for (x,z),k in items.items(): by[(z,k)].append(x)
    for (z,k),xs in sorted(by.items(),key=lambda t:(t[0][0],str(t[0][1]))):
        xs.sort(); st=prev=xs[0]
        for x in xs[1:]+[None]:
            if x is None or x!=prev+1:
                yield z,st,prev,k; st=x
            prev=x
# teardown old arches
s("fill 6665 241 9249 6665 245 9257 air"); s("fill 6710 241 9303 6710 245 9311 air")
n0=len(cmds)
for z,x1,x2,(y,b) in runs(floor): s(f"fill {x1} {y} {z} {x2} {y} {z} {b}")
for z,x1,x2,(lo,hi,b) in runs(walls): s(f"fill {x1} {lo} {z} {x2} {hi} {z} {b}")
for (x,z,lo,hi) in faces: s(f"fill {x} {lo} {z} {x} {hi} {z} packed_ice")
for (x,z) in mounds: s(f"setblock {x} 262 {z} snow_block")
for z,x1,x2,y in runs({p:v[0]+5 for p,v in floor.items()}): s(f"fill {x1} {y} {z} {x2} {y} {z} light[level=15] replace air")
# gates
s("fill 6668 271 9256 6668 275 9256 red_concrete"); s("fill 6668 271 9264 6668 275 9264 red_concrete"); s("fill 6668 275 9257 6668 275 9263 red_concrete")
s("fill 6749 261 9300 6749 265 9300 black_concrete"); s("fill 6749 261 9308 6749 265 9308 black_concrete")
for i,z in enumerate(range(9301,9308)): s(f"setblock 6749 265 {z} {'white_concrete' if i%2 else 'black_concrete'}")
# lobby sign + pad sign texts
def sign(x,y,z,lines,rot):
    m=",".join(json.dumps(json.dumps(l,ensure_ascii=False),ensure_ascii=False) for l in (lines+[""]*4)[:4])
    s(f"setblock {x} {y} {z} oak_sign[rotation={rot}]{{front_text:{{messages:[{m}],has_glowing_text:1b}},back_text:{{messages:[{m}],has_glowing_text:1b}}}}")
sign(6658,241,9247,[{"text":"冰船速降","color":"aqua","bold":True},"右键木板：领船并上山","下坡·断崖·分岔·雪堆","冲过黑白门计时结束"],8)
sign(6652,242,9246,[{"text":"领船 + 去起点","color":"gold","bold":True},"右键点我","Ice Boat Downhill",""],8)
open("cmds_build.txt","w").write("\n".join(cmds)+"\n")
ys=[v[0] for v in floor.values()]
print("floor cells",len(floor),"walls",len(walls),"cmds",len(cmds),"y",min(ys),max(ys),"x",min(p[0] for p in walls),max(p[0] for p in walls),"z",min(p[1] for p in walls),max(p[1] for p in walls))
json.dump({"floor":[[x,z,y,b] for (x,z),(y,b) in floor.items()],"walls":[[x,z,b] for (x,z),(lo,hi,b) in walls.items()],"mounds":mounds},open("map.json","w"))
