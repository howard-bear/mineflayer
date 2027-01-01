package jp.laogai.yangmaps;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class YangMaps extends JavaPlugin implements Listener {

    private File dataFile;
    private YamlConfiguration data;
    private NamespacedKey toolKey;
    /** 正在等输入说明的玩家 -> 截止时间(毫秒) */
    private final Map<UUID, Long> waiting = new ConcurrentHashMap<>();

    private static final String P = "§6[乐园] §r";

    /** 乐园列表界面 */
    private static class ParkHolder implements InventoryHolder {
        final Map<Integer, Integer> slotToId = new HashMap<>();
        Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        toolKey = new NamespacedKey(this, "review_tool");
        dataFile = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("YangMaps 已启用,待审核 " + count("pending", null) + " 个,已通过 " + count("approved", null) + " 个");
    }

    private void save() {
        try { data.save(dataFile); } catch (IOException e) { getLogger().warning("保存失败: " + e.getMessage()); }
    }

    private ConfigurationSection maps() {
        ConfigurationSection s = data.getConfigurationSection("maps");
        return s != null ? s : data.createSection("maps");
    }

    private List<Integer> ids(String status) {
        List<Integer> out = new ArrayList<>();
        for (String k : maps().getKeys(false)) {
            if (status == null || status.equals(maps().getString(k + ".status"))) {
                try { out.add(Integer.parseInt(k)); } catch (NumberFormatException ignored) { }
            }
        }
        out.sort(Integer::compare);
        return out;
    }

    private int count(String status, UUID owner) {
        int n = 0;
        for (int id : ids(status)) {
            if (owner == null || owner.toString().equals(maps().getString(id + ".owner-uuid"))) n++;
        }
        return n;
    }

    private String clean(String s) {
        s = s.replace("§", "").replace("&", "").replaceAll("[\\r\\n\\t]", " ").trim();
        int max = getConfig().getInt("max-text-length", 100);
        return s.length() > max ? s.substring(0, max) : s;
    }

    private String when(long ms) {
        SimpleDateFormat f = new SimpleDateFormat("MM-dd HH:mm");
        f.setTimeZone(TimeZone.getTimeZone("Asia/Tokyo"));
        return f.format(new Date(ms));
    }

    private Location loc(int id) {
        ConfigurationSection m = maps().getConfigurationSection(String.valueOf(id));
        if (m == null) return null;
        World w = Bukkit.getWorld(m.getString("world", ""));
        if (w == null) return null;
        return new Location(w, m.getDouble("x"), m.getDouble("y"), m.getDouble("z"),
                (float) m.getDouble("yaw"), (float) m.getDouble("pitch"));
    }

    private String coords(int id) {
        ConfigurationSection m = maps().getConfigurationSection(String.valueOf(id));
        return m.getString("world") + " " + (int) Math.floor(m.getDouble("x")) + " "
                + (int) Math.floor(m.getDouble("y")) + " " + (int) Math.floor(m.getDouble("z"));
    }

    // ---------------------------------------------------------------- 投稿

    private boolean refuse(Player p, String why) {
        p.sendMessage(P + "§c" + why);
        getLogger().info(p.getName() + " 投稿被挡: " + why);
        return false;
    }

    private boolean canSubmit(Player p) {
        if (count("pending", p.getUniqueId()) >= getConfig().getInt("max-pending-per-player", 1)) {
            return refuse(p, "你已经有一个投稿在等审核了,等管理员看完再投下一个。");
        }
        if (count("approved", p.getUniqueId()) >= getConfig().getInt("max-approved-per-player", 5)) {
            return refuse(p, "你通过的地图已经到上限了,想换的话请找管理员撤掉旧的。");
        }
        Location l = p.getLocation();
        boolean ground = !l.getBlock().getType().isAir() || !l.clone().subtract(0, 0.3, 0).getBlock().getType().isAir();
        if (!ground) {
            return refuse(p, "请先站到地图起点的地面上再投稿(现在脚下是空的)。");
        }
        return true;
    }

    private void submit(Player p, String text) {
        text = clean(text);
        if (text.length() < 2) {
            refuse(p, "说明太短了,请写上地图名字和怎么玩。");
            return;
        }
        if (!canSubmit(p)) return;
        int id = data.getInt("next-id", 1);
        data.set("next-id", id + 1);
        Location l = p.getLocation();
        String k = "maps." + id + ".";
        data.set(k + "owner", p.getName());
        data.set(k + "owner-uuid", p.getUniqueId().toString());
        data.set(k + "text", text);
        data.set(k + "name", p.getName() + " 的地图");
        data.set(k + "world", l.getWorld().getName());
        data.set(k + "x", Math.floor(l.getX()) + 0.5);
        data.set(k + "y", l.getY());
        data.set(k + "z", Math.floor(l.getZ()) + 0.5);
        data.set(k + "yaw", l.getYaw());
        data.set(k + "pitch", 0);
        data.set(k + "time", System.currentTimeMillis());
        data.set(k + "status", "pending");
        save();
        p.sendMessage(P + "§a投稿成功!编号 #" + id + ",起点记在你现在站的位置 §7(" + coords(id) + ")§a。");
        p.sendMessage(P + "§7管理员上线后会来看,通过后会出现在 菜单 → 乐园 里。");
        for (Player a : Bukkit.getOnlinePlayers()) {
            if (a.hasPermission("yangmaps.admin") && !a.equals(p)) {
                a.sendMessage(P + "§e" + p.getName() + " 投稿了一张地图 #" + id + ",用审核器点一下或输入 /mapreview 查看。");
            }
        }
        getLogger().info(p.getName() + " 投稿地图 #" + id + " @ " + coords(id) + " : " + text);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        Long until = waiting.get(p.getUniqueId());
        if (until == null) return;
        waiting.remove(p.getUniqueId());
        if (System.currentTimeMillis() > until) return;   // 超时了,当普通聊天
        e.setCancelled(true);
        String msg = e.getMessage().trim();
        if (msg.equals("取消") || msg.equalsIgnoreCase("cancel")) {
            p.sendMessage(P + "§7已取消投稿。");
            return;
        }
        Bukkit.getScheduler().runTask(this, () -> submit(p, msg));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        waiting.remove(e.getPlayer().getUniqueId());
    }

    // ---------------------------------------------------------------- 审核

    private void showList(CommandSender s) {
        List<Integer> pend = ids("pending");
        if (pend.isEmpty()) {
            s.sendMessage(P + "§a现在没有待审核的投稿。已通过 " + count("approved", null) + " 张。");
            return;
        }
        s.sendMessage(P + "§e待审核 " + pend.size() + " 个:");
        for (int id : pend) {
            ConfigurationSection m = maps().getConfigurationSection(String.valueOf(id));
            s.sendMessage("§6#" + id + " §f" + m.getString("owner") + " §7" + when(m.getLong("time")) + " §b" + coords(id));
            s.sendMessage("  §f「" + m.getString("text") + "」");
            if (s instanceof Player pl) {
                pl.spigot().sendMessage(new BaseComponent[]{
                        new TextComponent("  "),
                        btn("§b[传送去看]", "/mapreview tp " + id), new TextComponent(" "),
                        btn("§a[通过]", "/mapreview approve " + id), new TextComponent(" "),
                        btn("§c[拒绝]", "/mapreview reject " + id)});
            } else {
                s.sendMessage("  /mapreview tp " + id + " | approve " + id + " | reject " + id);
            }
        }
    }

    private TextComponent btn(String label, String cmd) {
        TextComponent t = new TextComponent(TextComponent.fromLegacyText(label));
        t.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd));
        return t;
    }

    private ItemStack tool() {
        ItemStack it = new ItemStack(Material.SPYGLASS);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName("§6§l地图审核器");
        im.setLore(List.of("§7右键:在聊天框里列出玩家投稿的地图", "§7只有管理员能用"));
        im.getPersistentDataContainer().set(toolKey, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(im);
        return it;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack it = e.getItem();
        if (it == null || !it.hasItemMeta()) return;
        if (!it.getItemMeta().getPersistentDataContainer().has(toolKey, PersistentDataType.BYTE)) return;
        e.setCancelled(true);
        if (!e.getPlayer().hasPermission("yangmaps.admin")) {
            e.getPlayer().sendMessage(P + "§c这个工具只有管理员能用。");
            return;
        }
        showList(e.getPlayer());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!p.isOnline()) return;
            if (p.hasPermission("yangmaps.admin")) {
                int n = count("pending", null);
                if (n > 0) p.sendMessage(P + "§e有 " + n + " 个地图投稿等你审核,用审核器点一下或输入 /mapreview 查看。");
            }
            // 告诉投稿人审核结果
            for (int id : ids(null)) {
                String k = "maps." + id + ".";
                if (!p.getUniqueId().toString().equals(data.getString(k + "owner-uuid"))) continue;
                String note = data.getString(k + "note");
                if (note == null) continue;
                p.sendMessage(P + note);
                data.set(k + "note", null);
                save();
            }
        }, 100L);
    }

    private void tellOwner(int id, String msg) {
        String k = "maps." + id + ".";
        Player o = null;
        try { o = Bukkit.getPlayer(UUID.fromString(data.getString(k + "owner-uuid", ""))); } catch (IllegalArgumentException ignored) { }
        if (o != null) o.sendMessage(P + msg);
        else data.set(k + "note", msg);
    }

    // ---------------------------------------------------------------- 乐园界面

    private void openPark(Player p) {
        ParkHolder h = new ParkHolder();
        Inventory inv = Bukkit.createInventory(h, 54, "§2§l乐园 Park パーク");
        h.inv = inv;
        int slot = 0;
        for (int id : ids("approved")) {
            if (slot >= 45) break;
            ConfigurationSection m = maps().getConfigurationSection(String.valueOf(id));
            ItemStack it = new ItemStack(Material.FILLED_MAP);
            ItemMeta im = it.getItemMeta();
            im.setDisplayName("§e§l" + m.getString("name"));
            List<String> lore = new ArrayList<>();
            lore.add("§7作者: §f" + m.getString("owner"));
            String t = m.getString("text", "");
            for (int i = 0; i < t.length(); i += 20) lore.add("§7" + t.substring(i, Math.min(t.length(), i + 20)));
            lore.add("");
            lore.add("§a点击传送到起点 §8#" + id);
            im.setLore(lore);
            it.setItemMeta(im);
            inv.setItem(slot, it);
            h.slotToId.put(slot, id);
            slot++;
        }
        if (slot == 0) {
            inv.setItem(22, named(Material.PAPER, "§7还没有玩家地图", List.of("§7自己做一张,在 菜单 → 做地图 里投稿吧!")));
        }
        inv.setItem(48, named(Material.FIREWORK_ROCKET, "§6§l游乐园 §r§7(出生点)", List.of("§7官方小游戏的入口都在出生点", "§a点击回出生点")));
        inv.setItem(50, named(Material.WRITABLE_BOOK, "§b§l做地图投稿", List.of("§7站在你地图的起点", "§a点击开始投稿")));
        p.openInventory(inv);
    }

    private ItemStack named(Material mat, String name, List<String> lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName(name);
        im.setLore(lore);
        it.setItemMeta(im);
        return it;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof ParkHolder h)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        int raw = e.getRawSlot();
        if (raw < 0 || raw >= 54) return;
        Integer id = h.slotToId.get(raw);
        if (id != null) {
            p.closeInventory();
            go(p, id);
        } else if (raw == 48) {
            p.closeInventory();
            p.performCommand("spawn");
        } else if (raw == 50) {
            p.closeInventory();
            p.performCommand("mapsubmit");
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof ParkHolder) e.setCancelled(true);
    }

    private void go(Player p, int id) {
        if (!"approved".equals(maps().getString(id + ".status")) && !p.hasPermission("yangmaps.admin")) {
            p.sendMessage(P + "§c没有这张地图。");
            return;
        }
        Location l = loc(id);
        if (l == null) {
            p.sendMessage(P + "§c这张地图所在的世界现在没开。");
            return;
        }
        p.teleportAsync(l).thenAccept(ok -> {
            if (ok) p.sendMessage(P + "§a已传送到「" + maps().getString(id + ".name") + "」的起点,作者 " + maps().getString(id + ".owner") + "。");
            else p.sendMessage(P + "§c传送失败。");
        });
    }

    // ---------------------------------------------------------------- 命令

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        switch (c.getName().toLowerCase()) {
            case "mapsubmit" -> {
                if (!(s instanceof Player p)) { s.sendMessage("只能在游戏里用"); return true; }
                if (a.length > 0) { submit(p, String.join(" ", a)); return true; }
                if (!canSubmit(p)) return true;
                int sec = getConfig().getInt("input-seconds", 90);
                waiting.put(p.getUniqueId(), System.currentTimeMillis() + sec * 1000L);
                p.sendMessage(P + "§e现在请在聊天框里输入:§f地图名字 + 怎么玩§e,然后发送。");
                p.sendMessage(P + "§7起点 = 你现在站的位置。这句话不会被别人看到;输入 §f取消 §7放弃。(" + sec + " 秒内有效)");
                return true;
            }
            case "maps" -> {
                if (!(s instanceof Player p)) { s.sendMessage("只能在游戏里用"); return true; }
                if (a.length > 0) {
                    try { go(p, Integer.parseInt(a[0])); } catch (NumberFormatException ex) { p.sendMessage(P + "§c编号要写数字。"); }
                } else openPark(p);
                return true;
            }
            case "mapreview" -> { return review(s, a); }
        }
        return false;
    }

    private boolean review(CommandSender s, String[] a) {
        if (a.length == 0 || a[0].equalsIgnoreCase("list")) { showList(s); return true; }
        String sub = a[0].toLowerCase();
        if (sub.equals("tool")) {
            if (!(s instanceof Player p)) { s.sendMessage("只能在游戏里用"); return true; }
            p.getInventory().addItem(tool());
            p.sendMessage(P + "§a审核器已放进背包,拿在手上右键就能看投稿。");
            return true;
        }
        if (sub.equals("all")) {
            for (int id : ids(null)) {
                s.sendMessage("#" + id + " [" + maps().getString(id + ".status") + "] " + maps().getString(id + ".owner")
                        + " | " + maps().getString(id + ".name") + " | " + coords(id));
            }
            return true;
        }
        if (a.length < 2) return false;
        int id;
        try { id = Integer.parseInt(a[1]); } catch (NumberFormatException ex) { s.sendMessage(P + "§c编号要写数字。"); return true; }
        if (!maps().isConfigurationSection(String.valueOf(id))) { s.sendMessage(P + "§c没有 #" + id + " 这个投稿。"); return true; }
        String k = "maps." + id + ".";
        String rest = a.length > 2 ? clean(String.join(" ", java.util.Arrays.copyOfRange(a, 2, a.length))) : null;
        switch (sub) {
            case "tp" -> {
                if (!(s instanceof Player p)) { s.sendMessage("只能在游戏里用"); return true; }
                go(p, id);
            }
            case "approve" -> {
                if (rest != null && !rest.isEmpty()) data.set(k + "name", rest);
                data.set(k + "status", "approved");
                tellOwner(id, "§a你投稿的地图 #" + id + " 通过审核了!已经出现在 菜单 → 乐园 里。");
                save();
                s.sendMessage(P + "§a#" + id + " 已通过,显示名「" + data.getString(k + "name") + "」,玩家在 菜单 → 乐园 里点一下就能传送过去。");
            }
            case "reject" -> {
                data.set(k + "status", "rejected");
                tellOwner(id, "§c你投稿的地图 #" + id + " 这次没有通过" + (rest != null && !rest.isEmpty() ? ":" + rest : "") + "。改好后可以再投。");
                save();
                s.sendMessage(P + "§e#" + id + " 已拒绝。");
            }
            case "remove" -> {
                data.set(k + "status", "removed");
                save();
                s.sendMessage(P + "§e#" + id + " 已从乐园里撤下(记录还留着)。");
            }
            case "rename" -> {
                if (rest == null || rest.isEmpty()) return false;
                data.set(k + "name", rest);
                save();
                s.sendMessage(P + "§a#" + id + " 现在叫「" + rest + "」。");
            }
            default -> { return false; }
        }
        return true;
    }
}
