package jp.laogai.yanghearts;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.EntityEffect;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class YangHearts extends JavaPlugin implements Listener {

    private static final String P = "§c[❤] §r";

    private File dataFile;
    private YamlConfiguration data;
    private NamespacedKey kHeart, kBeacon, kRail, kStrike, rHeart, rBeacon;

    /** "谁打中过谁":key = 打人者uuid + ">" + 被打者uuid,value = 时间(毫秒) */
    private final Map<String, Long> hits = new HashMap<>();
    /** 轨道炮保护:uuid -> 保护到什么时候 */
    private final Map<UUID, Long> shield = new HashMap<>();
    private final Map<UUID, Long> railCooldown = new HashMap<>();
    private final Map<String, int[]> strikeStats = new HashMap<>();

    /** 复活信标的名单界面 */
    private static class ReviveHolder implements InventoryHolder {
        final Map<Integer, String> slotToUuid = new HashMap<>();
        Location beacon;
        Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        kHeart = new NamespacedKey(this, "heart");
        kBeacon = new NamespacedKey(this, "revive_beacon");
        kRail = new NamespacedKey(this, "railgun");
        kStrike = new NamespacedKey(this, "strike");
        rHeart = new NamespacedKey(this, "craft_heart");
        rBeacon = new NamespacedKey(this, "craft_revive_beacon");
        dataFile = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
        registerRecipes();
        Bukkit.getPluginManager().registerEvents(this, this);
        for (Player p : Bukkit.getOnlinePlayers()) applyHearts(p);
        getLogger().info("YangHearts 已启用,因为没心被封的有 " + outList().size() + " 人");
    }

    private void save() {
        try { data.save(dataFile); } catch (IOException e) { getLogger().warning("保存失败: " + e.getMessage()); }
    }

    // ------------------------------------------------------------ 物品

    private ItemStack tagged(Material m, NamespacedKey k, String name, List<String> lore, int n) {
        ItemStack it = new ItemStack(m, n);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName(name);
        im.setLore(lore);
        im.getPersistentDataContainer().set(k, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(im);
        return it;
    }

    private ItemStack heartItem(int n) {
        return tagged(Material.NETHER_STAR, kHeart, "§c§l❤ 生命之心",
                List.of("§7右键使用:自己多一颗心", "§75 颗 + 信标 + 3 黑曜石 = 复活信标"), n);
    }

    private ItemStack beaconItem(int n) {
        return tagged(Material.BEACON, kBeacon, "§d§l复活信标",
                List.of("§7放在满级(4 层)信标底座顶上", "§7右键它,选一个没心被封的玩家复活", "§7用一次就消失"), n);
    }

    private ItemStack railItem(int n) {
        return tagged(Material.BLAZE_ROD, kRail, "§b§l轨道炮",
                List.of("§7右键:对准的地方天降 TNT,一圈一圈向外炸", "§7覆盖直径约 65 格,足够铺满一整个基地", "§7每颗威力是普通 TNT 的一半", "§7只能用一次", "§7炸到玩家不会致死,对方 10 秒无敌", "§7圈了地的领地炸不坏"), n);
    }

    private boolean is(ItemStack it, NamespacedKey k) {
        return it != null && it.hasItemMeta() && it.getItemMeta().getPersistentDataContainer().has(k, PersistentDataType.BYTE);
    }

    private void registerRecipes() {
        Bukkit.removeRecipe(rHeart);
        Bukkit.removeRecipe(rBeacon);
        ShapelessRecipe h = new ShapelessRecipe(rHeart, heartItem(1));
        h.addIngredient(Material.TOTEM_OF_UNDYING);
        h.addIngredient(Material.DIAMOND);
        h.addIngredient(Material.NETHER_STAR);
        Bukkit.addRecipe(h);
        ShapedRecipe b = new ShapedRecipe(rBeacon, beaconItem(1));
        b.shape("HOH", "HBH", "OHO");
        b.setIngredient('H', new RecipeChoice.ExactChoice(heartItem(1)));
        b.setIngredient('O', Material.OBSIDIAN);
        b.setIngredient('B', Material.BEACON);
        Bukkit.addRecipe(b);
    }

    private void give(Player p, ItemStack it) {
        for (ItemStack left : p.getInventory().addItem(it).values()) {
            p.getWorld().dropItemNaturally(p.getLocation(), left);
        }
    }

    // ------------------------------------------------------------ 心

    private int start() { return getConfig().getInt("hearts.start", 10); }
    private int max() { return getConfig().getInt("hearts.max", 20); }

    private int hearts(UUID u) { return data.getInt("hearts." + u, start()); }

    private void setHearts(UUID u, String name, int n) {
        data.set("hearts." + u, n);
        if (name != null) data.set("names." + u, name);
        save();
        Player p = Bukkit.getPlayer(u);
        if (p != null) applyHearts(p);
    }

    private void applyHearts(Player p) {
        AttributeInstance a = p.getAttribute(Attribute.MAX_HEALTH);
        if (a == null) return;
        double want = Math.max(1, hearts(p.getUniqueId())) * 2.0;
        if (a.getBaseValue() != want) a.setBaseValue(want);
        if (p.getHealth() > want) p.setHealth(want);
    }

    private boolean isAdmin(Player p) { return p.isOp() || p.hasPermission("yanghearts.admin"); }

    private boolean isAi(String name) {
        for (String n : getConfig().getStringList("hearts.ai-names")) if (n.equalsIgnoreCase(name)) return true;
        return false;
    }

    private List<String> outList() {
        return new ArrayList<>(data.getStringList("out"));
    }

    private String nameOf(String uuid) { return data.getString("names." + uuid, uuid.substring(0, 8)); }

    private void eliminate(Player p) {
        List<String> out = outList();
        String u = p.getUniqueId().toString();
        if (!out.contains(u)) out.add(u);
        data.set("out", out);
        data.set("names." + u, p.getName());
        save();
        Bukkit.broadcastMessage(P + "§4" + p.getName() + " 失去了最后一颗心,被封禁了。§7只有复活信标能把他救回来。");
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (p.isOnline()) p.kickPlayer(outMessage());
        }, 80L);
    }

    private String outMessage() {
        return "§c你失去了所有的心,已被封禁。\n§7需要别的玩家用「复活信标」把你复活。\n§8You lost all your hearts. Another player must revive you with a Revive Beacon.\n§8ハートを全て失いました。復活ビーコンで復活してもらう必要があります。";
    }

    /** 复活:uuid 或名字都可以。返回名字,找不到返回 null */
    private String revive(String who) {
        List<String> out = outList();
        String hit = null;
        for (String u : out) {
            if (u.equalsIgnoreCase(who) || nameOf(u).equalsIgnoreCase(who)) { hit = u; break; }
        }
        if (hit == null) return null;
        out.remove(hit);
        data.set("out", out);
        data.set("hearts." + hit, getConfig().getInt("hearts.revive", 3));
        save();
        return nameOf(hit);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLogin(PlayerLoginEvent e) {
        Player p = e.getPlayer();
        if (!outList().contains(p.getUniqueId().toString())) return;
        if (p.isOp()) return;
        e.disallow(PlayerLoginEvent.Result.KICK_OTHER, outMessage());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        data.set("names." + p.getUniqueId(), p.getName());
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!p.isOnline()) return;
            applyHearts(p);
            for (NamespacedKey k : List.of(rHeart, rBeacon)) p.discoverRecipe(k);
        }, 40L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        shield.remove(e.getPlayer().getUniqueId());
    }

    // ------------------------------------------------------------ 对战记录和结算

    private Player attackerOf(Entity damager) {
        if (damager instanceof Player p) return p;
        if (damager instanceof Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHitRecord(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player a = attackerOf(e.getDamager());
        if (a == null || a.equals(victim)) return;
        hits.put(a.getUniqueId() + ">" + victim.getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;
        // 被击败的人之前有没有打中过对方(对战) —— 没有就是偷袭,不算
        Long t = hits.get(victim.getUniqueId() + ">" + killer.getUniqueId());
        long win = getConfig().getLong("hearts.fight-window-seconds", 60) * 1000L;
        boolean fight = t != null && System.currentTimeMillis() - t <= win;
        settle(victim, killer, fight);
    }

    /** 返回一句结果说明(给模拟命令看) */
    private String settle(Player victim, Player killer, boolean fight) {
        if (isAi(victim.getName()) || isAi(killer.getName())) return "有一方是 AI 居民,不算";
        if (isAdmin(victim) || isAdmin(killer)) return "有一方是管理员,不算";
        if (!fight) {
            killer.sendMessage(P + "§7对方没有还手,算偷袭,拿不到心。");
            return "偷袭,不算";
        }
        UUID v = victim.getUniqueId(), k = killer.getUniqueId();
        int vh = hearts(v) - 1;
        setHearts(v, victim.getName(), Math.max(0, vh));
        if (hearts(k) < max()) {
            setHearts(k, killer.getName(), hearts(k) + 1);
            killer.sendMessage(P + "§a你击败了 " + victim.getName() + ",拿走他一颗心。现在 " + hearts(k) + " 颗。");
        } else {
            give(killer, heartItem(1));
            killer.sendMessage(P + "§a你击败了 " + victim.getName() + "。你的心已经满了,这颗心放进了背包。");
        }
        if (vh <= 0) {
            eliminate(victim);
            return "被击败者没心了,已封禁";
        }
        victim.sendMessage(P + "§c你被 " + killer.getName() + " 击败,少了一颗心。还剩 " + vh + " 颗。");
        return "被击败者剩 " + vh + " 颗,击败者 " + hearts(k) + " 颗";
    }

    // ------------------------------------------------------------ 使用心 / 放信标 / 轨道炮

    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        boolean right = e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (!right) return;
        Player p = e.getPlayer();

        // 右键复活信标方块
        Block b = e.getClickedBlock();
        if (b != null && b.getType() == Material.BEACON && b.getState() instanceof TileState ts
                && ts.getPersistentDataContainer().has(kBeacon, PersistentDataType.BYTE)) {
            e.setCancelled(true);
            if (!fullBase(b)) {
                p.sendMessage(P + "§c下面不是满级信标底座(需要完整的 4 层:3×3、5×5、7×7、9×9)。");
                return;
            }
            openRevive(p, b.getLocation());
            return;
        }

        ItemStack it = e.getItem();
        if (is(it, kHeart)) {
            e.setCancelled(true);
            UUID u = p.getUniqueId();
            if (hearts(u) >= max()) { p.sendMessage(P + "§e你的心已经满了(" + max() + " 颗)。"); return; }
            it.setAmount(it.getAmount() - 1);
            setHearts(u, p.getName(), hearts(u) + 1);
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.4f);
            p.sendMessage(P + "§a多了一颗心!现在 " + hearts(u) + " 颗。");
        } else if (is(it, kRail)) {
            e.setCancelled(true);
            fire(p, it);
        }
    }

    private boolean fullBase(Block beacon) {
        for (int layer = 1; layer <= 4; layer++) {
            for (int dx = -layer; dx <= layer; dx++) {
                for (int dz = -layer; dz <= layer; dz++) {
                    if (!Tag.BEACON_BASE_BLOCKS.isTagged(beacon.getRelative(dx, -layer, dz).getType())) return false;
                }
            }
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        ItemStack it = e.getItemInHand();
        if (is(it, kHeart) || is(it, kRail)) { e.setCancelled(true); return; }
        if (!is(it, kBeacon)) return;
        Block b = e.getBlockPlaced();
        if (!fullBase(b)) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(P + "§c复活信标要放在满级信标底座的顶上(完整的 4 层:3×3、5×5、7×7、9×9)。");
            return;
        }
        Bukkit.getScheduler().runTask(this, () -> {
            BlockState st = b.getState();
            if (st instanceof TileState ts) {
                ts.getPersistentDataContainer().set(kBeacon, PersistentDataType.BYTE, (byte) 1);
                ts.update();
            }
        });
        e.getPlayer().sendMessage(P + "§d复活信标放好了。右键它,选一个要复活的玩家。");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        if (b.getType() != Material.BEACON || !(b.getState() instanceof TileState ts)) return;
        if (!ts.getPersistentDataContainer().has(kBeacon, PersistentDataType.BYTE)) return;
        e.setDropItems(false);
        b.getWorld().dropItemNaturally(b.getLocation().add(0.5, 0.5, 0.5), beaconItem(1));
    }

    private void openRevive(Player p, Location beacon) {
        ReviveHolder h = new ReviveHolder();
        h.beacon = beacon;
        Inventory inv = Bukkit.createInventory(h, 54, "§5§l复活谁? Revive 復活");
        h.inv = inv;
        int slot = 0;
        for (String u : outList()) {
            if (slot >= 54) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta sm = (SkullMeta) head.getItemMeta();
            try {
                OfflinePlayer op = Bukkit.getOfflinePlayer(UUID.fromString(u));
                sm.setOwningPlayer(op);
            } catch (IllegalArgumentException ignored) { }
            sm.setDisplayName("§e§l" + nameOf(u));
            sm.setLore(List.of("§7点击复活,复活后 " + getConfig().getInt("hearts.revive", 3) + " 颗心", "§c复活信标会消失"));
            head.setItemMeta(sm);
            inv.setItem(slot, head);
            h.slotToUuid.put(slot, u);
            slot++;
        }
        if (slot == 0) {
            ItemStack none = new ItemStack(Material.PAPER);
            ItemMeta im = none.getItemMeta();
            im.setDisplayName("§7现在没有因为没心被封的玩家");
            none.setItemMeta(im);
            inv.setItem(22, none);
        }
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof ReviveHolder h)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String u = h.slotToUuid.get(e.getRawSlot());
        if (u == null) return;
        p.closeInventory();
        Block b = h.beacon.getBlock();
        if (b.getType() != Material.BEACON || !(b.getState() instanceof TileState ts)
                || !ts.getPersistentDataContainer().has(kBeacon, PersistentDataType.BYTE)) {
            p.sendMessage(P + "§c复活信标已经不在了。");
            return;
        }
        String name = revive(u);
        if (name == null) { p.sendMessage(P + "§e这个玩家已经被别人复活了。"); return; }
        b.setType(Material.AIR);
        Location c = b.getLocation().add(0.5, 0.5, 0.5);
        c.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, c, 200, 0.5, 1.0, 0.5, 0.4);
        c.getWorld().playSound(c, Sound.ITEM_TOTEM_USE, 1f, 1f);
        Bukkit.broadcastMessage(P + "§d" + p.getName() + " 用复活信标复活了 " + name + "!他可以重新登录了。");
        getLogger().info(p.getName() + " 复活了 " + name);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof ReviveHolder) e.setCancelled(true);
    }

    // ------------------------------------------------------------ 轨道炮

    private void fire(Player p, ItemStack it) {
        long now = System.currentTimeMillis();
        long cd = getConfig().getLong("railgun.cooldown-seconds", 3) * 1000L;
        Long last = railCooldown.get(p.getUniqueId());
        if (last != null && now - last < cd) return;
        double range = getConfig().getDouble("railgun.range", 96);
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection();
        RayTraceResult r = p.getWorld().rayTrace(eye, dir, range, FluidCollisionMode.NEVER, true, 0.4,
                en -> en instanceof LivingEntity && !en.equals(p) && !en.isDead());
        if (r == null) {
            p.sendActionBar("§7太远了,要对准 " + (int) range + " 格以内的地面或目标");
            return;
        }
        railCooldown.put(p.getUniqueId(), now);
        it.setAmount(it.getAmount() - 1);          // 一次性
        Location target = r.getHitPosition().toLocation(p.getWorld());
        strike(p, target);
        p.sendMessage(P + "§b轨道炮已发射,TNT 会从中心一圈一圈向外落下,快离远点!这把已经用掉了。");
        getLogger().info(p.getName() + " 用了轨道炮 @ " + target.getWorld().getName() + " "
                + target.getBlockX() + " " + target.getBlockY() + " " + target.getBlockZ());
    }

    /** 以 target 为中心,一圈一圈向外降下 TNT;p 可以为空(管理员从后台下令) */
    private void strike(Player p, Location target) {
        double radius = getConfig().getDouble("railgun.radius", 32);
        double ringGap = Math.max(2, getConfig().getDouble("railgun.ring-gap", 4));
        double tntGap = Math.max(2, getConfig().getDouble("railgun.tnt-gap", 4));
        int wave = Math.max(1, getConfig().getInt("railgun.wave-ticks", 8));
        int warn = Math.max(0, getConfig().getInt("railgun.warn-ticks", 30));
        int height = getConfig().getInt("railgun.drop-height", 20);
        int fuse = getConfig().getInt("railgun.fuse-ticks", 50);
        float power = (float) getConfig().getDouble("railgun.power", 2.0);
        org.bukkit.World w = target.getWorld();
        int[] stat = new int[2];            // [0] 落下的 TNT 数 [1] 炸掉的方块数
        String id = UUID.randomUUID().toString();
        strikeStats.put(id, stat);

        // 预警:雷声、天上打下来的光柱、地上的范围圈、附近玩家的屏幕提示
        w.playSound(target, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 6f, 0.6f);
        w.playSound(target, Sound.BLOCK_BEACON_POWER_SELECT, 6f, 0.5f);
        Particle.DustOptions dust = new Particle.DustOptions(Color.fromRGB(255, 80, 60), 2.2f);
        int pts = (int) Math.max(48, radius * 4);
        for (int t = 0; t <= warn; t += 10) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                for (int a = 0; a < pts; a++) {
                    double ang = Math.PI * 2 * a / pts;
                    double x = target.getX() + Math.cos(ang) * radius, z = target.getZ() + Math.sin(ang) * radius;
                    int top = w.getHighestBlockYAt((int) Math.floor(x), (int) Math.floor(z));
                    w.spawnParticle(Particle.DUST, x, top + 1.5, z, 2, 0, 0.4, 0, 0, dust, true);
                }
                for (double y = 0; y < 60; y += 1.5)
                    w.spawnParticle(Particle.END_ROD, target.getX(), target.getY() + y, target.getZ(), 2, 0.15, 0.5, 0.15, 0, null, true);
            }, t);
        }
        for (Player near : w.getPlayers()) {
            if (near.getLocation().distanceSquared(target) <= (radius + 24) * (radius + 24))
                near.sendTitle("§c⚠ 轨道炮来袭", "§e快离开红圈!", 5, 40, 10);
        }

        // 一圈一圈向外
        int rings = (int) Math.floor(radius / ringGap);
        java.util.Random rnd = new java.util.Random();
        for (int k = 0; k <= rings; k++) {
            double rr = k * ringGap;
            int n = k == 0 ? 1 : Math.max(6, (int) Math.round(Math.PI * 2 * rr / tntGap));
            double off = rnd.nextDouble() * Math.PI * 2;
            long delay = warn + (long) k * wave;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                w.playSound(target, Sound.ENTITY_TNT_PRIMED, 6f, 0.8f);
                for (int i = 0; i < n; i++) {
                    double ang = off + Math.PI * 2 * i / n;
                    double x = target.getX() + Math.cos(ang) * rr, z = target.getZ() + Math.sin(ang) * rr;
                    int top = w.getHighestBlockYAt((int) Math.floor(x), (int) Math.floor(z));
                    double y = Math.min(w.getMaxHeight() - 2, top + 1 + height);
                    w.spawn(new Location(w, x, y, z), org.bukkit.entity.TNTPrimed.class, t -> {
                        t.setFuseTicks(fuse);
                        t.setYield(power);
                        t.setIsIncendiary(false);
                        if (p != null) t.setSource(p);
                        t.setVelocity(new Vector(0, -0.4, 0));
                        t.getPersistentDataContainer().set(kRail, PersistentDataType.BYTE, (byte) 1);
                        t.getPersistentDataContainer().set(kStrike, PersistentDataType.STRING, id);
                    });
                    stat[0]++;
                }
            }, delay);
        }
        long end = warn + (long) rings * wave + fuse + 40;
        Bukkit.getScheduler().runTaskLater(this, () -> {
            strikeStats.remove(id);
            getLogger().info("轨道炮打击结束 @ " + w.getName() + " " + target.getBlockX() + " " + target.getBlockZ()
                    + ":半径 " + (int) radius + " 格," + stat[0] + " 颗 TNT,炸掉 " + stat[1] + " 个方块");
        }, end);
    }

    /** 统计一次打击炸掉了多少方块(只记日志用) */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRailExplode(org.bukkit.event.entity.EntityExplodeEvent e) {
        String id = e.getEntity().getPersistentDataContainer().get(kStrike, PersistentDataType.STRING);
        if (id == null) return;
        int[] stat = strikeStats.get(id);
        if (stat != null) stat[1] += e.blockList().size();
    }

    /** 保护期内不受任何伤害 */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onShielded(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player v)) return;
        Long until = shield.get(v.getUniqueId());
        if (until == null) return;
        if (System.currentTimeMillis() > until) { shield.remove(v.getUniqueId()); return; }
        e.setCancelled(true);
    }

    /** 轨道炮的 TNT 炸到玩家:不会致死(触发不死图腾效果),并开始保护期 */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onRailHit(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player v)) return;
        if (!e.getDamager().getPersistentDataContainer().has(kRail, PersistentDataType.BYTE)) return;
        long ms = getConfig().getLong("railgun.protect-seconds", 10) * 1000L;
        shield.put(v.getUniqueId(), System.currentTimeMillis() + ms);
        if (e.getFinalDamage() >= v.getHealth()) {
            e.setCancelled(true);
            v.setHealth(Math.min(2.0, v.getAttribute(Attribute.MAX_HEALTH).getValue()));
            v.playEffect(EntityEffect.PROTECTED_FROM_DEATH);
            v.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 900, 1));
            v.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1));
            v.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 800, 0));
            v.sendMessage(P + "§6轨道炮本来会炸倒你,不死图腾的力量救了你。" + (ms / 1000) + " 秒内不受任何伤害。");
        } else {
            v.sendMessage(P + "§6你被轨道炮炸到了," + (ms / 1000) + " 秒内不受任何伤害。");
        }
    }

    // ------------------------------------------------------------ 命令

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (a.length == 0) {
            if (s instanceof Player p) {
                p.sendMessage(P + "你现在有 §c" + hearts(p.getUniqueId()) + " §r颗心(最多 " + max() + ")。");
                p.sendMessage("§7/heart withdraw 取出一颗变成物品;对战被击败少一颗,没心了会被封禁。");
            } else s.sendMessage("list | set | add | revive | give | simulate | reload");
            return true;
        }
        String sub = a[0].toLowerCase();
        if (sub.equals("withdraw")) {
            if (!(s instanceof Player p)) { s.sendMessage("只能在游戏里用"); return true; }
            int n = 1;
            if (a.length > 1) try { n = Integer.parseInt(a[1]); } catch (NumberFormatException ex) { n = 0; }
            UUID u = p.getUniqueId();
            if (n < 1 || hearts(u) - n < 1) {
                p.sendMessage(P + "§c至少要给自己留一颗心。你现在有 " + hearts(u) + " 颗。");
                return true;
            }
            setHearts(u, p.getName(), hearts(u) - n);
            give(p, heartItem(n));
            p.sendMessage(P + "§a取出了 " + n + " 颗心,放进背包了。还剩 " + hearts(u) + " 颗。");
            return true;
        }
        if (s instanceof Player p && !isAdmin(p)) { p.sendMessage(P + "§c这个命令只有管理员能用。"); return true; }
        switch (sub) {
            case "list" -> {
                List<String> out = outList();
                s.sendMessage(P + "因为没心被封的:" + (out.isEmpty() ? "没有" : ""));
                for (String u : out) s.sendMessage("  §e" + nameOf(u));
                ConfigurationSection hs = data.getConfigurationSection("hearts");
                if (hs != null) for (String u : hs.getKeys(false)) {
                    if (hs.getInt(u) != start()) s.sendMessage("  §7" + nameOf(u) + ": " + hs.getInt(u) + " 颗");
                }
            }
            case "set", "add" -> {
                if (a.length < 3) return false;
                OfflinePlayer op = Bukkit.getOfflinePlayer(a[1]);
                int n;
                try { n = Integer.parseInt(a[2]); } catch (NumberFormatException ex) { return false; }
                UUID u = op.getUniqueId();
                int v = Math.max(0, Math.min(max(), sub.equals("set") ? n : hearts(u) + n));
                setHearts(u, op.getName() != null ? op.getName() : a[1], v);
                s.sendMessage(P + a[1] + " 现在 " + v + " 颗心。");
                Player on = op.getPlayer();
                if (v == 0 && on != null) eliminate(on);
                else if (v == 0) {
                    List<String> out = outList();
                    if (!out.contains(u.toString())) out.add(u.toString());
                    data.set("out", out);
                    save();
                }
            }
            case "revive" -> {
                if (a.length < 2) return false;
                String name = revive(a[1]);
                s.sendMessage(P + (name == null ? "名单里没有 " + a[1] : name + " 已复活,可以登录了。"));
            }
            case "give" -> {
                if (a.length < 3) return false;
                Player t = Bukkit.getPlayerExact(a[1]);
                if (t == null) { s.sendMessage(P + a[1] + " 不在线"); return true; }
                int n = 1;
                if (a.length > 3) try { n = Math.max(1, Math.min(64, Integer.parseInt(a[3]))); } catch (NumberFormatException ignored) { }
                switch (a[2].toLowerCase()) {
                    case "heart" -> give(t, heartItem(n));
                    case "beacon" -> give(t, beaconItem(n));
                    case "railgun" -> give(t, railItem(n));
                    default -> { return false; }
                }
                s.sendMessage(P + "已给 " + t.getName() + " " + n + " 个 " + a[2]);
            }
            case "simulate" -> {
                if (a.length < 3) return false;
                Player v = Bukkit.getPlayerExact(a[1]), k = Bukkit.getPlayerExact(a[2]);
                if (v == null || k == null) { s.sendMessage(P + "两个人都要在线"); return true; }
                boolean fight = a.length < 4 || !a[3].equalsIgnoreCase("ambush");
                s.sendMessage(P + "模拟结果:" + settle(v, k, fight));
            }
            case "strike" -> {
                if (a.length < 2) return false;
                if (a.length >= 3) {        // strike <x> <z> [世界]:按坐标打
                    org.bukkit.World w = a.length > 3 ? Bukkit.getWorld(a[3])
                            : (s instanceof Player sp ? sp.getWorld() : Bukkit.getWorlds().get(0));
                    if (w == null) { s.sendMessage(P + "没有这个世界:" + a[3]); return true; }
                    int x, z;
                    try { x = Integer.parseInt(a[1]); z = Integer.parseInt(a[2]); } catch (NumberFormatException ex) { return false; }
                    Location loc = new Location(w, x + 0.5, w.getHighestBlockYAt(x, z) + 1, z + 0.5);
                    strike(s instanceof Player sp ? sp : null, loc);
                    s.sendMessage(P + "已在 " + w.getName() + " " + x + " " + z + " 发动轨道炮打击。");
                    return true;
                }
                Player t = Bukkit.getPlayerExact(a[1]);
                if (t == null) { s.sendMessage(P + a[1] + " 不在线"); return true; }
                strike(s instanceof Player sp ? sp : null, t.getLocation());
                s.sendMessage(P + "已在 " + t.getName() + " 的位置发动轨道炮打击。");
            }
            case "reload" -> {
                reloadConfig();
                s.sendMessage(P + "配置已重新读取。");
            }
            default -> { return false; }
        }
        return true;
    }
}
