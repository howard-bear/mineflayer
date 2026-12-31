#!/usr/bin/env python3
# 羊羊乐园 · 出生点大屏背面的「总分榜」
# 每分钟由 yy-scoreboard.timer 触发一次:
#   1) 用 RCON 读在线玩家的 yp.total(总分),合并进 /var/lib/yy-scoreboard/scores.json
#      (分数只有在线的人会变,所以不用读全部玩家)
#   2) 榜单内容没变就什么都不画,只确认画框还指着我们的地图
#   3) 变了:用 ffmpeg 把榜单画成 896x512 的图 → 换算成地图颜色 → 写 28 个 map_<id>.dat
#      → 用 RCON 把背面 28 个画框的 map_id 换成新编号
# 只用普通地图(不经过视频插件),基岩版也能显示。地图编号用 800000 以上的号段,
# 不会和玩家自己做的地图撞号;每次重画用新编号(服务器会把读过的地图一直记在内存里,
# 同一个编号改了文件也不会重读),旧文件只留最近两代。
import gzip, hashlib, json, os, re, struct, subprocess, sys, time

RCON = '/usr/local/bin/mc-rcon'
STATE_DIR = '/var/lib/yy-scoreboard'
MAP_DIR = '/opt/minecraft/world/data'
FONT = '/usr/share/fonts/truetype/droid/DroidSansFallbackFull.ttf'
ID_BASE = 800000
COLS, ROWS = 7, 4
W, H = COLS * 128, ROWS * 128
FX0, FY_TOP, FZ = 5, 72, 47          # 背面画框:x 5..11(从西到东 = 观众的左到右),y 72..69,z 47
TOP_N = 10
DATA_VERSION = 4189                   # 1.21.4
BOTS = {'XiaoMai', 'MaiDou', 'MaiNiang'}   # AI 一家不上榜

def rcon(cmd):
    try:
        out = subprocess.run([RCON, cmd], capture_output=True, text=True, timeout=15).stdout
    except Exception as e:
        return ''
    return re.sub('\u00a7.', '', out).strip()

def load(name, default):
    try:
        with open(os.path.join(STATE_DIR, name), encoding='utf-8') as f:
            return json.load(f)
    except Exception:
        return default

def save(name, obj):
    p = os.path.join(STATE_DIR, name)
    with open(p + '.tmp', 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=1)
    os.replace(p + '.tmp', p)

def online_players():
    out = rcon('minecraft:list')
    m = re.search(r'online:\s*(.*)$', out, re.S)
    if not m:
        return None
    return [n.strip() for n in m.group(1).split(',') if n.strip()]

# ---------- 地图颜色 ----------
BASES = {29: (25, 25, 25), 21: (76, 76, 76), 22: (153, 153, 153), 8: (255, 255, 255),
         30: (250, 238, 77), 15: (216, 127, 51), 31: (92, 219, 213), 33: (0, 217, 58), 28: (153, 51, 51)}
SHADES = (180, 220, 255, 135)
PALETTE = [(b * 4 + s, tuple(c * SHADES[s] // 255 for c in rgb)) for b, rgb in BASES.items() for s in range(4)]
_cache = {}
def nearest(rgb):
    v = _cache.get(rgb)
    if v is None:
        r, g, b = rgb
        v = min(PALETTE, key=lambda p: (p[1][0] - r) ** 2 + (p[1][1] - g) ** 2 + (p[1][2] - b) ** 2)[0]
        _cache[rgb] = v
    return v

# ---------- 画图 ----------
def esc(t):
    return t.replace('\\', '\\\\').replace("'", '').replace(':', '\\:').replace('%', '\\%').replace(',', '\\,')

def clean_name(n):
    return re.sub(r'[^A-Za-z0-9_.\- \u4e00-\u9fff]', '?', n)[:18]

FONT_ASCII = '/usr/share/fonts/truetype/noto/NotoSansMono-Bold.ttf'

def runs(t):
    out = []
    for ch in t:
        k = ord(ch) > 0x2E7F
        if out and out[-1][0] == k: out[-1][1] += ch
        else: out.append([k, ch])
    return out

def width(t, size):
    return sum(size if ord(ch) > 0x2E7F else size * 0.6 for ch in t)

def render(rows):
    dt = []
    def text(t, x, y, size, color, align='left'):
        # 中文用 Droid(不含英文字形),英文数字用等宽 Noto;自己算宽度来排位置
        w = width(t, size)
        if align == 'center': x = (W - w) / 2
        elif align == 'right': x = x - w
        for cjk, seg in runs(t):
            if seg.strip():
                dt.append("drawtext=fontfile=%s:text='%s':x=%d:y=%d:fontsize=%d:fontcolor=%s" % (FONT if cjk else FONT_ASCII, esc(seg), round(x), y + (0 if cjk else round(size * 0.02)), size, color))
            x += width(seg, size)
    text('羊羊乐园 总分榜', 0, 20, 60, '0xFAEE4D', 'center')
    text('跑酷 +50  迷宫 +20  划船一圈 +10  跳水 射箭 踩踩消失 按表现得分', 0, 100, 22, '0x999999', 'center')
    if not rows:
        text('还没有人得分 快去出生点那排方块玩', 0, 250, 34, '0xFFFFFF', 'center')
    y = 146
    for i, (name, score) in enumerate(rows):
        color = ('0xFAEE4D', '0xFFFFFF', '0xD87F33')[i] if i < 3 else '0x5CDBD5'
        text('%d' % (i + 1), 150, y, 30, color, 'right')
        text(clean_name(name), 190, y, 30, color)
        text('%d' % score, 770, y, 30, color, 'right')
        y += 35
    cmd = ['ffmpeg', '-v', 'error', '-f', 'lavfi', '-i', 'color=c=0x0D0D0D:s=%dx%d' % (W, H),
           '-vf', ','.join(dt), '-frames:v', '1', '-f', 'rawvideo', '-pix_fmt', 'rgb24', 'pipe:1']
    raw = subprocess.run(cmd, capture_output=True, timeout=60).stdout
    if len(raw) != W * H * 3:
        raise SystemExit('ffmpeg render failed (%d bytes)' % len(raw))
    return raw

# ---------- 写地图文件(NBT) ----------
def nbt_str(s):
    b = s.encode('utf-8'); return struct.pack('>H', len(b)) + b
def tag(t, name): return bytes([t]) + nbt_str(name)
def map_nbt(colors):
    d = b''
    d += tag(1, 'scale') + b'\x00'
    d += tag(8, 'dimension') + nbt_str('minecraft:overworld')
    d += tag(1, 'trackingPosition') + b'\x00'
    d += tag(1, 'unlimitedTracking') + b'\x00'
    d += tag(1, 'locked') + b'\x01'
    d += tag(3, 'xCenter') + struct.pack('>i', 29999999)
    d += tag(3, 'zCenter') + struct.pack('>i', 29999999)
    d += tag(9, 'banners') + b'\x00' + struct.pack('>i', 0)
    d += tag(9, 'frames') + b'\x00' + struct.pack('>i', 0)
    d += tag(7, 'colors') + struct.pack('>i', len(colors)) + bytes(colors)
    root = tag(10, '') + tag(10, 'data') + d + b'\x00' + tag(3, 'DataVersion') + struct.pack('>i', DATA_VERSION) + b'\x00'
    return gzip.compress(root)

def write_maps(raw, gen):
    import pwd
    u = pwd.getpwnam('minecraft')
    ids = []
    for r in range(ROWS):
        for c in range(COLS):
            colors = bytearray(128 * 128)
            for y in range(128):
                base = ((r * 128 + y) * W + c * 128) * 3
                row = raw[base:base + 384]
                for x in range(128):
                    colors[y * 128 + x] = nearest((row[x * 3], row[x * 3 + 1], row[x * 3 + 2]))
            mid = ID_BASE + gen * 28 + r * COLS + c
            p = os.path.join(MAP_DIR, 'map_%d.dat' % mid)
            with open(p + '.tmp', 'wb') as f:
                f.write(map_nbt(colors))
            os.chown(p + '.tmp', u.pw_uid, u.pw_gid)
            os.replace(p + '.tmp', p)
            ids.append(mid)
    return ids

def write_preview(raw, path):
    import zlib
    rgbmap = dict(PALETTE)
    out = bytearray()
    for y in range(H):
        out.append(0)
        row = raw[y * W * 3:(y + 1) * W * 3]
        for x in range(W):
            out += bytes(rgbmap[nearest((row[x * 3], row[x * 3 + 1], row[x * 3 + 2]))])
    def chunk(k, d): return struct.pack('>I', len(d)) + k + d + struct.pack('>I', zlib.crc32(k + d) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', W, H, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(bytes(out), 6)) + chunk(b'IEND', b'')
    open(path, 'wb').write(png)

def frame_sel(c, r):
    return '@e[type=item_frame,x=%d,y=%d,z=%d,dx=0,dy=0,dz=0,limit=1]' % (FX0 + c, FY_TOP - r, FZ)

def apply_frames(gen):
    ok = 0
    for r in range(ROWS):
        for c in range(COLS):
            mid = ID_BASE + gen * 28 + r * COLS + c
            out = rcon('execute in minecraft:overworld run data modify entity %s Item.components."minecraft:map_id" set value %d' % (frame_sel(c, r), mid))
            if 'Modified' in out or 'Nothing changed' in out:
                ok += 1
    return ok

def frames_are_ours(gen):
    out = rcon('execute in minecraft:overworld run data get entity %s Item.components."minecraft:map_id"' % frame_sel(0, 0))
    m = re.search(r'data:\s*(-?\d+)', out)
    return bool(m) and int(m.group(1)) == ID_BASE + gen * 28

def cleanup(keep_from_gen):
    for fn in os.listdir(MAP_DIR):
        m = re.fullmatch(r'map_(\d+)\.dat', fn)
        if m and ID_BASE <= int(m.group(1)) < ID_BASE + keep_from_gen * 28:
            try: os.remove(os.path.join(MAP_DIR, fn))
            except OSError: pass

def main():
    os.makedirs(STATE_DIR, exist_ok=True)
    scores = load('scores.json', {})
    state = load('state.json', {'gen': -1, 'hash': ''})
    names = online_players()
    if names is None:
        print('server not answering, skip'); return
    for n in names:
        if n in BOTS: continue
        out = rcon('scoreboard players get %s yp.total' % n)
        m = re.search(r' has (-?\d+) ', out)
        if m:
            v = int(m.group(1))
            if v > 0: scores[n] = v
    save('scores.json', scores)
    rows = sorted(scores.items(), key=lambda kv: (-kv[1], kv[0]))[:TOP_N]
    h = hashlib.sha1(json.dumps(rows, ensure_ascii=False).encode()).hexdigest()
    force = '--force' in sys.argv
    if h == state.get('hash') and state.get('gen', -1) >= 0 and not force:
        if frames_are_ours(state['gen']):
            print('unchanged'); return
        n = apply_frames(state['gen'])
        print('frames re-pointed to gen %d (%d/28)' % (state['gen'], n)); return
    gen = state.get('gen', -1) + 1
    raw = render(rows)
    if '--preview' in sys.argv:
        write_preview(raw, '/tmp/yyboard.png')
    write_maps(raw, gen)
    n = apply_frames(gen)
    if n == 0:
        print('maps written (gen %d) but no frame accepted the change; will retry' % gen)
        save('state.json', {'gen': gen, 'hash': '', 'at': time.strftime('%F %T')}); return
    save('state.json', {'gen': gen, 'hash': h, 'at': time.strftime('%F %T')})
    cleanup(gen - 1)
    print('redrawn gen %d, %d players on board, frames %d/28' % (gen, len(rows), n))

if __name__ == '__main__':
    main()
