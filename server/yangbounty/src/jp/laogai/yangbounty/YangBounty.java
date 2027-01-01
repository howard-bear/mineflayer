package jp.laogai.yangbounty;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.api.JobsJoinEvent;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobProgression;
import com.gamingmesh.jobs.container.JobsPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 羊羊服 · 赏金与击败锁定 —— Owner 2027-01-01:
 *   ·「被玩家击败之后会被 ban 24 个小时，对管理员无效，管理员可以解除」
 *   ·「猎人职业等级达到 30 就解锁隐藏职业赏金猎人」「击杀…在线玩家可以获得超高奖金」
 *
 * 锁定名单是本插件自己的(data.yml),【故意不用服务器的封禁名单】:
 * 领地插件会把"和被封的人同一个来源地址的新号"自动封掉,而走中转线路的玩家来源地址都一样,
 * 用正式封禁会连累无辜的人。
 */
public class YangBounty extends JavaPlugin implements Listener {

    private static final String PERM_UNLOCKED = "yangbounty.unlocked.bountyhunter";

    private File dataFile;
    private YamlConfiguration data;
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();
    private final Set<String> aiNames = new HashSet<>();

    private boolean lockEnabled;
    private long lockMillis;
    private String hunterJob, hiddenJob;
    private int hunterLevel;
    private boolean bountyEnabled;
    private double bountyReward;
    private long minTargetTicks, pairCooldownMillis;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dataFile = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
        readConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        for (Player p : Bukkit.getOnlinePlayers()) applyPerms(p);
        // 每 30 秒看一眼:谁的猎人到了等级就解锁
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) checkUnlock(p);
        }, 200L, 600L);
    }

    @Override
    public void onDisable() {
        for (Map.Entry<UUID, PermissionAttachment> e : attachments.entrySet()) {
            try { e.getValue().remove(); } catch (Throwable ignored) { }
        }
        attachments.clear();
    }

    private void readConfig() {
        reloadConfig();
        lockEnabled = getConfig().getBoolean("pvp-lock.enabled", true);
        lockMillis = (long) (getConfig().getDouble("pvp-lock.hours", 24) * 3600_000L);
        aiNames.clear();
        for (String s : getConfig().getStringList("pvp-lock.ai-names")) aiNames.add(s.toLowerCase(Locale.ROOT));
        hunterJob = getConfig().getString("hidden-job.hunter-job", "Hunter");
        hunterLevel = getConfig().getInt("hidden-job.hunter-level", 30);
        hiddenJob = getConfig().getString("hidden-job.job", "BountyHunter");
        bountyEnabled = getConfig().getBoolean("player-bounty.enabled", true);
        bountyReward = getConfig().getDouble("player-bounty.reward", 1000);
        minTargetTicks = (long) (getConfig().getDouble("player-bounty.min-target-playtime-hours", 5) * 72000L);
        pairCooldownMillis = (long) (getConfig().getDouble("player-bounty.same-target-cooldown-days", 7) * 86400_000L);
    }

    private void saveData() {
        try { data.save(dataFile); } catch (IOException e) { getLogger().warning("data.yml 保存失败: " + e.getMessage()); }
    }

    private boolean isAi(String name) { return aiNames.contains(name.toLowerCase(Locale.ROOT)); }

    private static String c(String s) { return ChatColor.translateAlternateColorCodes('&', s); }

    // ───────────── 隐藏职业解锁 ─────────────

    private boolean isUnlocked(UUID id) { return data.getStringList("unlocked").contains(id.toString()); }

    private void applyPerms(Player p) {
        PermissionAttachment a = attachments.get(p.getUniqueId());
        if (a == null) {
            a = p.addAttachment(this);
            attachments.put(p.getUniqueId(), a);
        }
        boolean un = isUnlocked(p.getUniqueId());
        a.setPermission(PERM_UNLOCKED, un);
        a.setPermission("jobs.join." + hiddenJob.toLowerCase(Locale.ROOT), un);
        p.recalculatePermissions();
    }

    private void unlock(Player p, boolean announce) {
        if (isUnlocked(p.getUniqueId())) return;
        List<String> l = new ArrayList<>(data.getStringList("unlocked"));
        l.add(p.getUniqueId().toString());
        data.set("unlocked", l);
        saveData();
        applyPerms(p);
        if (announce) {
            Bukkit.broadcastMessage(c("&6&l✦ &e" + p.getName() + " &6解锁了隐藏职业 &e&l赏金猎人&6! &7Hidden job unlocked: Bounty Hunter / 隠し職業解放"));
            p.sendMessage(c("&6打开菜单 → 职业 → 隐藏职业,就能加入。&7Menu → Jobs → Hidden"));
        }
    }

    private void checkUnlock(Player p) {
        if (isUnlocked(p.getUniqueId())) return;
        try {
            Job hunter = Jobs.getJob(hunterJob);
            JobsPlayer jp = Jobs.getPlayerManager().getJobsPlayer(p);
            if (hunter == null || jp == null) return;
            JobProgression prog = jp.getJobProgression(hunter);
            if (prog != null && prog.getLevel() >= hunterLevel) unlock(p, true);
        } catch (Throwable t) {
            getLogger().warning("检查猎人等级失败: " + t);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        applyPerms(p);
        Bukkit.getScheduler().runTaskLater(this, () -> { if (p.isOnline()) checkUnlock(p); }, 100L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        PermissionAttachment a = attachments.remove(e.getPlayer().getUniqueId());
        if (a != null) try { a.remove(); } catch (Throwable ignored) { }
    }

    @EventHandler(ignoreCancelled = true)
    public void onJobJoin(JobsJoinEvent e) {
        if (e.getJob() == null || !e.getJob().getName().equalsIgnoreCase(hiddenJob)) return;
        JobsPlayer jp = e.getPlayer();
        if (jp == null || jp.getUniqueId() == null) return;
        if (!isUnlocked(jp.getUniqueId())) {
            e.setCancelled(true);
            Player p = Bukkit.getPlayer(jp.getUniqueId());
            if (p != null) p.sendMessage(c("&c这个职业还没解锁。&7This job is locked. / 未解放"));
        }
    }

    // ───────────── 被玩家击败:锁 24 小时 + 玩家赏金 ─────────────

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) return;
        if (isAi(killer.getName()) || isAi(victim.getName())) return;
        handleDefeat(victim, killer);
    }

    /** 真正的处理:发赏金 + 锁定 + 踢出。/pvpban simulate 也走这里(只用于测试,不需要真的打死人)。 */
    private void handleDefeat(Player victim, Player killer) {
        if (victim.isOp() || victim.hasPermission("yangbounty.exempt")) return;

        payBounty(killer, victim);

        if (!lockEnabled) return;
        long until = System.currentTimeMillis() + lockMillis;
        String key = "locks." + victim.getUniqueId();
        data.set(key + ".name", victim.getName());
        data.set(key + ".killer", killer.getName());
        data.set(key + ".until", until);
        saveData();
        long hours = Math.round(lockMillis / 3600000.0);
        Bukkit.broadcastMessage(c("&c&l☠ &e" + victim.getName() + " &c被 &e" + killer.getName()
                + " &c击败,&l" + hours + " 小时&c内不能进服。&7Defeated — locked out for " + hours + "h / " + hours + "時間入れません"));
        getLogger().info("[lock] " + victim.getName() + " 被 " + killer.getName() + " 击败,锁到 " + new java.util.Date(until));
        final String msg = lockMessage(until, killer.getName());
        Bukkit.getScheduler().runTaskLater(this, () -> { if (victim.isOnline()) victim.kickPlayer(msg); }, 80L);
    }

    private void payBounty(Player killer, Player victim) {
        if (!bountyEnabled) return;
        try {
            Job job = Jobs.getJob(hiddenJob);
            JobsPlayer jp = Jobs.getPlayerManager().getJobsPlayer(killer);
            if (job == null || jp == null || !jp.isInJob(job)) return;
        } catch (Throwable t) {
            getLogger().warning("查赏金猎人职业失败: " + t);
            return;
        }
        if (victim.getStatistic(Statistic.PLAY_ONE_MINUTE) < minTargetTicks) {
            killer.sendMessage(c("&7这个目标是新人,没有赏金。&8No bounty on newcomers."));
            return;
        }
        String pair = "paid." + killer.getUniqueId() + "." + victim.getUniqueId();
        long now = System.currentTimeMillis();
        if (now - data.getLong(pair, 0L) < pairCooldownMillis) {
            killer.sendMessage(c("&7同一个目标的赏金最近已经领过了。&8Bounty on this target already claimed recently."));
            return;
        }
        data.set(pair, now);
        saveData();
        String amount = String.format(Locale.ROOT, "%.0f", bountyReward);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + killer.getName() + " " + amount);
        Bukkit.broadcastMessage(c("&6&l✦ 赏金! &e" + killer.getName() + " &6拿下了 &e" + victim.getName()
                + " &6,获得 &e&l" + amount + "&6。&7Bounty claimed / 賞金獲得"));
        getLogger().info("[bounty] " + killer.getName() + " <- " + victim.getName() + " " + amount);
    }

    private String lockMessage(long until, String killer) {
        long left = Math.max(0, until - System.currentTimeMillis());
        long h = left / 3600000L, m = (left / 60000L) % 60;
        return c("&c&l你被玩家击败了\n&f还要等 &e" + h + " 小时 " + m + " 分钟 &f才能再进服"
                + (killer == null ? "" : "\n&7击败你的是: " + killer)
                + "\n\n&7You were defeated by a player. Come back in &e" + h + "h " + m + "m"
                + "\n&7プレイヤーに倒されました。あと &e" + h + "時間" + m + "分");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLogin(PlayerLoginEvent e) {
        String key = "locks." + e.getPlayer().getUniqueId();
        if (!data.contains(key)) return;
        long until = data.getLong(key + ".until", 0L);
        Player p = e.getPlayer();
        if (until <= System.currentTimeMillis() || p.isOp() || !lockEnabled) {
            data.set(key, null);
            saveData();
            return;
        }
        e.disallow(PlayerLoginEvent.Result.KICK_OTHER, lockMessage(until, data.getString(key + ".killer")));
    }

    // ───────────── 管理员命令 ─────────────

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length == 0 || a[0].equalsIgnoreCase("list")) {
            ConfigurationSection sec = data.getConfigurationSection("locks");
            int n = 0;
            long now = System.currentTimeMillis();
            if (sec != null) for (String id : sec.getKeys(false)) {
                long until = sec.getLong(id + ".until");
                if (until <= now) continue;
                n++;
                long left = until - now;
                s.sendMessage(c("&e" + sec.getString(id + ".name") + " &7被 &f" + sec.getString(id + ".killer")
                        + " &7击败,还剩 &f" + (left / 3600000L) + " 小时 " + ((left / 60000L) % 60) + " 分"));
            }
            s.sendMessage(c(n == 0 ? "&a现在没有人被锁。" : "&7共 " + n + " 人。解除: /pvpban free <名字>"));
            return true;
        }
        if (a[0].equalsIgnoreCase("reload")) {
            readConfig();
            data = YamlConfiguration.loadConfiguration(dataFile);
            for (Player p : Bukkit.getOnlinePlayers()) applyPerms(p);
            s.sendMessage(c("&a已重新读取。"));
            return true;
        }
        if (a.length < 2) return false;
        String name = a[1];
        if (a[0].equalsIgnoreCase("free")) {
            ConfigurationSection sec = data.getConfigurationSection("locks");
            boolean found = false;
            if (sec != null) for (String id : new ArrayList<>(sec.getKeys(false))) {
                if (name.equalsIgnoreCase(sec.getString(id + ".name"))) {
                    data.set("locks." + id, null);
                    found = true;
                }
            }
            if (found) saveData();
            s.sendMessage(c(found ? "&a已解除 " + name + " 的锁定,现在可以进服了。" : "&e名单里没有 " + name + "。"));
            return true;
        }
        if (a[0].equalsIgnoreCase("simulate") && a.length >= 3) {
            Player v = Bukkit.getPlayerExact(a[1]), k = Bukkit.getPlayerExact(a[2]);
            if (v == null || k == null) { s.sendMessage(c("&e两个人都要在线。")); return true; }
            if (isAi(v.getName()) || isAi(k.getName())) { s.sendMessage(c("&eAI 居民不参与。")); return true; }
            handleDefeat(v, k);
            s.sendMessage(c("&a已按「" + a[1] + " 被 " + a[2] + " 击败」处理(测试)。"));
            return true;
        }
        if (a[0].equalsIgnoreCase("grant") || a[0].equalsIgnoreCase("revoke")) {
            Player p = Bukkit.getPlayerExact(name);
            if (p == null) { s.sendMessage(c("&e" + name + " 不在线。")); return true; }
            if (a[0].equalsIgnoreCase("grant")) {
                unlock(p, false);
                s.sendMessage(c("&a已给 " + name + " 解锁赏金猎人。"));
            } else {
                List<String> l = new ArrayList<>(data.getStringList("unlocked"));
                l.remove(p.getUniqueId().toString());
                data.set("unlocked", l);
                saveData();
                applyPerms(p);
                s.sendMessage(c("&a已收回 " + name + " 的赏金猎人解锁。"));
            }
            return true;
        }
        return false;
    }
}
