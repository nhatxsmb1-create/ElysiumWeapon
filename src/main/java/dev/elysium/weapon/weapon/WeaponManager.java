package dev.elysium.weapon.weapon;

import dev.elysium.weapon.ElysiumWeapon;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class WeaponManager {

    private final ElysiumWeapon plugin;

    private final Map<String, WeaponData>       weaponDataMap  = new HashMap<>();
    private final Map<UUID, PlayerWeaponState>  playerStates   = new HashMap<>();

    // NBT key de nhan biet vu khi Elysium
    public static final String WEAPON_ID_KEY = "elysium_weapon_id";

    public WeaponManager(ElysiumWeapon plugin) {
        this.plugin = plugin;
        loadWeapons();
    }

    // ── Load Config ───────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public void loadWeapons() {
        weaponDataMap.clear();
        File f = new File(plugin.getDataFolder(), "weapons.yml");
        if (!f.exists()) plugin.saveResource("weapons.yml", false);
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);

        ConfigurationSection root = cfg.getConfigurationSection("weapons");
        if (root == null) return;

        for (String id : root.getKeys(false)) {
            ConfigurationSection w = root.getConfigurationSection(id);
            if (w == null) continue;

            WeaponData.WeaponType type;
            try { type = WeaponData.WeaponType.valueOf(w.getString("type", "SWORD")); }
            catch (Exception e) { type = WeaponData.WeaponType.SWORD; }

            WeaponData.ClassAffinity affinity;
            try { affinity = WeaponData.ClassAffinity.valueOf(w.getString("class-affinity", "NONE")); }
            catch (Exception e) { affinity = WeaponData.ClassAffinity.NONE; }

            WeaponData.PassiveData passive = loadPassive(w.getConfigurationSection("passive"));
            WeaponData.SkillData   skill1  = loadSkill(w.getConfigurationSection("skill1"));
            WeaponData.SkillData   skill2  = loadSkill(w.getConfigurationSection("skill2"));
            WeaponData.SkillData   ultimate= loadSkill(w.getConfigurationSection("ultimate"));
            WeaponData.ComboData   combo   = loadCombo(w.getConfigurationSection("combo"));

            weaponDataMap.put(id, new WeaponData(
                    id,
                    w.getString("display-name", id),
                    type, affinity,
                    w.getString("material", "IRON_SWORD"),
                    w.getInt("model-data", 0),
                    w.getStringList("lore"),
                    w.getDouble("base-damage", 10),
                    w.getDouble("base-speed", 1.0),
                    w.getInt("mana-cost-skill1", 20),
                    w.getInt("mana-cost-skill2", 30),
                    w.getInt("mana-cost-ultimate", 60),
                    passive, skill1, skill2, ultimate, combo
            ));
        }
        plugin.getLogger().info("Loaded " + weaponDataMap.size() + " weapon(s).");
    }

    private WeaponData.PassiveData loadPassive(ConfigurationSection s) {
        if (s == null) return null;
        Map<String, Object> props = new HashMap<>(s.getValues(false));
        return new WeaponData.PassiveData(
                s.getString("id", "UNKNOWN"),
                s.getString("name", "&6[Nội Tại] " + s.getString("id", "UNKNOWN")),
                s.getString("description", ""),
                props
        );
    }

    private WeaponData.SkillData loadSkill(ConfigurationSection s) {
        if (s == null) return null;
        Map<String, Object> props = new HashMap<>(s.getValues(false));
        return new WeaponData.SkillData(
                s.getString("id", "UNKNOWN"),
                s.getString("name", ""),
                s.getString("description", ""),
                s.getInt("cooldown", 10),
                s.getString("animation", "NONE"),
                s.getString("particle", "CRIT"),
                s.getString("sound", "ENTITY_PLAYER_ATTACK_CRIT"),
                props
        );
    }

    @SuppressWarnings("unchecked")
    private WeaponData.ComboData loadCombo(ConfigurationSection s) {
        if (s == null) return null;
        List<Double> damages = new ArrayList<>();
        for (Object o : s.getList("damages", new ArrayList<>())) {
            if (o instanceof Number n) damages.add(n.doubleValue());
        }
        Map<String, Object> props = new HashMap<>(s.getValues(false));
        return new WeaponData.ComboData(
                s.getString("id", "UNKNOWN"),
                s.getString("name", ""),
                s.getString("description", ""),
                s.getInt("trigger-clicks", 3),
                s.getLong("window", 1500),
                damages,
                s.getString("animation", "NONE"),
                s.getString("particle", "CRIT"),
                s.getString("sound", "ENTITY_PLAYER_ATTACK_CRIT"),
                props
        );
    }

    // ── Give Weapon ───────────────────────────────────────────────────────────

    public ItemStack createWeaponItem(String weaponId) {
        WeaponData data = weaponDataMap.get(weaponId);
        if (data == null) return null;

        Material mat;
        try { mat = Material.valueOf(data.getMaterial()); }
        catch (Exception e) { mat = Material.IRON_SWORD; }

        ItemStack item = new ItemStack(mat);
        ItemMeta  meta = item.getItemMeta();

        meta.setDisplayName(color(data.getDisplayName()));
        meta.setCustomModelData(data.getModelData());

        // Khong mat do ben, khong the pha huy
        meta.setUnbreakable(true);
        meta.addItemFlags(
            org.bukkit.inventory.ItemFlag.HIDE_UNBREAKABLE,
            org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES,
            org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS
        );

        // Lore
        List<String> lore = new ArrayList<>();
        lore.add(color("&8ID: " + weaponId + " | " + data.getType().name() + " | " + data.getAffinity().name()));
        lore.add("");
        data.getLore().forEach(l -> lore.add(color(l)));
        if (data.getPassive() != null) {
            lore.add("");
            lore.add(color(data.getPassive().getName()));
            lore.addAll(wrapLore("&f", data.getPassive().getDescription(), 60));
        }
        if (data.getSkill1() != null) {
            String mana = data.getManaCostSkill1() > 0 ? " &b(" + data.getManaCostSkill1() + " MP)" : "";
            String cd = " &e(" + data.getSkill1().getCooldown() + "s CD)";
            lore.add(color(data.getSkill1().getName() + mana + cd));
            lore.addAll(wrapLore("&7", data.getSkill1().getDescription(), 60));
        }
        if (data.getSkill2() != null) {
            String mana = data.getManaCostSkill2() > 0 ? " &b(" + data.getManaCostSkill2() + " MP)" : "";
            String cd = " &e(" + data.getSkill2().getCooldown() + "s CD)";
            lore.add(color(data.getSkill2().getName() + mana + cd));
            lore.addAll(wrapLore("&7", data.getSkill2().getDescription(), 60));
        }
        if (data.getUltimate() != null) {
            String mana = data.getManaCostUltimate() > 0 ? " &b(" + data.getManaCostUltimate() + " MP)" : "";
            String cd = " &e(" + data.getUltimate().getCooldown() + "s CD)";
            lore.add(color(data.getUltimate().getName() + mana + cd));
            lore.addAll(wrapLore("&7", data.getUltimate().getDescription(), 60));
        }
        if (data.getCombo() != null) {
            lore.add(color(data.getCombo().getName()));
            lore.addAll(wrapLore("&7", data.getCombo().getDescription(), 60));
        }

        meta.setLore(lore);

        // NBT tag weapon ID
        meta.getPersistentDataContainer().set(
                new org.bukkit.NamespacedKey(plugin, WEAPON_ID_KEY),
                org.bukkit.persistence.PersistentDataType.STRING,
                weaponId
        );

        // Vo hieu hoa damage mac dinh cua Bukkit (ElysiumCombat xu ly)
        meta.addAttributeModifier(
                org.bukkit.attribute.Attribute.ATTACK_DAMAGE,
                new org.bukkit.attribute.AttributeModifier(
                        new org.bukkit.NamespacedKey(plugin, "weapon_dmg"),
                        0,
                        org.bukkit.attribute.AttributeModifier.Operation.ADD_NUMBER,
                        org.bukkit.inventory.EquipmentSlotGroup.MAINHAND
                )
        );

        item.setItemMeta(meta);
        return item;
    }

    /** Tao weapon item co hien thi Mastery cho player cu the */
    public ItemStack createWeaponItemForPlayer(String weaponId, Player player) {
        ItemStack item = createWeaponItem(weaponId);
        if (item == null || player == null) return item;

        try {
            int level    = plugin.getWeaponMastery().getWeaponLevel(player, weaponId);
            long totalExp= getState(player).getWeaponExp(weaponId);
            long expNext = plugin.getWeaponMastery().getExpForNextLevel(level);
            long expCur  = totalExp - plugin.getWeaponMastery().getExpForLevel(level);
            double pct   = expNext > 0 ? (expCur / (double) expNext) * 100.0 : 100.0;

            // Lay cooldown modifier theo mastery
            int s1Cd = plugin.getWeaponMastery().getCooldownModifier(player, weaponId, "SKILL1");
            int s2Cd = plugin.getWeaponMastery().getCooldownModifier(player, weaponId, "SKILL2");
            int ultCd= plugin.getWeaponMastery().getCooldownModifier(player, weaponId, "ULTIMATE");
            double dmgBonus = plugin.getWeaponMastery().getDamageBonus(player, weaponId, "SKILL1");

            org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
            
            // AP DUNG SKIN NEU CO (Thong qua Reflection de khong bi hard-depend)
            if (org.bukkit.Bukkit.getPluginManager().isPluginEnabled("ElysiumCosmetics")) {
                try {
                    Class<?> cosmeticApi = Class.forName("dev.elysium.cosmetics.api.CosmeticAPI");
                    java.lang.reflect.Method getSkinModel = cosmeticApi.getMethod("getSkinModel", Player.class, String.class);
                    java.lang.reflect.Method getSkinMaterial = cosmeticApi.getMethod("getSkinMaterial", Player.class, String.class);
                    
                    int overrideModel = (int) getSkinModel.invoke(null, player, weaponId);
                    if (overrideModel > 0) {
                        meta.setCustomModelData(overrideModel);
                    }
                    
                    String overrideMaterial = (String) getSkinMaterial.invoke(null, player, weaponId);
                    if (overrideMaterial != null && !overrideMaterial.isEmpty()) {
                        item.setType(org.bukkit.Material.valueOf(overrideMaterial.toUpperCase()));
                    }
                } catch (Exception ignored) {}
            }

            java.util.List<String> lore = meta.getLore();
            if (lore == null) lore = new java.util.ArrayList<>();

            // Xoa dong cu
            lore.removeIf(l -> l.contains("ID:") || l.contains("Mastery") || l.contains("EXP:") || l.contains("──") || l.contains("Trái Hệ:") || l.contains("Khóa Mastery:") || l.contains("Tiếp theo:"));

            lore.add(color("&8──────────────────"));
            
            // Mastery Bar
            lore.add(color("&6✦ Mastery: &eLv." + level + "&7/50 " + buildExpBar(expCur, expNext, pct).replace("&7EXP: ", "")));
            
            // Next unlock
            String nextUnlock = getNextUnlockHint(level);
            if (nextUnlock != null)
                lore.add(color("&7Tiếp theo: " + nextUnlock));

            // Unlock bonus hien tai (Combine if possible, or just keep as is)
            if (s1Cd < 0) lore.add(color("&a▸ Skill1 CD: &f" + Math.abs(s1Cd) + "s"));
            if (s2Cd < 0) lore.add(color("&a▸ Skill2 CD: &f" + Math.abs(s2Cd) + "s"));
            if (ultCd < 0) lore.add(color("&a▸ Ult CD: &f" + Math.abs(ultCd) + "s"));
            if (dmgBonus > 1.0) lore.add(color("&a▸ Dame Bonus: &f+" + String.format("%.0f%%", (dmgBonus - 1.0) * 100)));

            if (!checkAffinity(player, getWeaponData(weaponId))) {
                lore.add(color("&c⚠ Trái Hệ: &7Sát thương -50% & Không nhận EXP Mastery"));
            }

            meta.setLore(lore);
            item.setItemMeta(meta);
        } catch (Exception ignored) {}

        return item;
    }

    private List<String> wrapLore(String prefix, String text, int maxLineLength) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) return result;
        
        // Ho tro multiple lines (\n) tu config
        String[] lines = text.split("\\n");
        for (String rawLine : lines) {
            String[] words = rawLine.split(" ");
            StringBuilder currentLine = new StringBuilder(prefix);
            int currentLength = 0;

            for (String word : words) {
                // Ignore color codes length roughly
                int wordLength = word.replaceAll("&[0-9a-fk-or]", "").length();
                if (currentLength + wordLength > maxLineLength && currentLength > 0) {
                    result.add(color(currentLine.toString()));
                    currentLine = new StringBuilder(prefix).append("  ").append(word).append(" ");
                    currentLength = wordLength + 2;
                } else {
                    currentLine.append(word).append(" ");
                    currentLength += wordLength + 1;
                }
            }
            if (currentLine.length() > prefix.length()) {
                result.add(color(currentLine.toString().trim()));
            }
        }
        return result;
    }

    private String buildExpBar(long cur, long max, double pct) {
        int bars   = 10;
        int filled = (int) (pct / 100.0 * bars);
        StringBuilder bar = new StringBuilder(color("&7EXP: &6["));
        for (int i = 0; i < bars; i++) {
            bar.append(i < filled ? color("&e|") : color("&8|"));
        }
        bar.append(color("&6] &f" + cur + "/" + max));
        return bar.toString();
    }

    private String getNextUnlockHint(int level) {
        if (level < 5)  return color("&eLv.5 &7- Skill1 CD -1s");
        if (level < 10) return color("&eLv.10 &7- Skill1 Damage +20%");
        if (level < 15) return color("&eLv.15 &7- Skill2 CD -2s");
        if (level < 20) return color("&eLv.20 &7- Skill2 Effect+");
        if (level < 25) return color("&eLv.25 &7- Ultimate CD -5s");
        if (level < 30) return color("&eLv.30 &7- Ultimate Damage +30%");
        if (level < 35) return color("&eLv.35 &7- Passive Tier 2");
        if (level < 40) return color("&eLv.40 &7- Basic Skin");
        if (level < 45) return color("&eLv.45 &7- Kill Effect");
        if (level < 50) return color("&eLv.50 &7- Mastery Skin");
        return color("&6✦ MASTERY COMPLETE!");
    }

    
    // ── Auto-Update Lore System ────────────────────────────────────────────────
    public void updatePlayerInventory(Player player) {
        org.bukkit.inventory.Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            String weaponId = getHeldWeaponId(item);
            if (weaponId != null && weaponDataMap.containsKey(weaponId)) {
                ItemStack updated = createWeaponItemForPlayer(weaponId, player);
                if (updated != null) {
                    updated.setAmount(item.getAmount());
                    // Sao chép các Sockets / NBT bổ sung ở đây nếu sau này Vũ khí có hệ thống khảm
                    // Hien tai vu khi chi luu WEAPON_ID_KEY, viec tao moi roi gan Amount la du
                    inv.setItem(i, updated);
                }
            }
        }
    }

    public String getHeldWeaponId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        var pdc = item.getItemMeta().getPersistentDataContainer();
        var key = new org.bukkit.NamespacedKey(plugin, WEAPON_ID_KEY);
        if (!pdc.has(key)) return null;
        return pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
    }

    public void giveWeapon(Player player, String weaponId) {
        ItemStack item = createWeaponItemForPlayer(weaponId, player);
        if (item == null) { player.sendMessage(color("&cWeapon khong ton tai: " + weaponId)); return; }
        player.getInventory().addItem(item);
        player.sendMessage(color("&aNhan duoc: " + weaponDataMap.get(weaponId).getDisplayName()));
    }

    // ── Check Class Affinity (Tương Thích Class) ──────────────────────────────
    public boolean checkAffinity(Player player, WeaponData weapon) {
        if (weapon.getAffinity() == WeaponData.ClassAffinity.NONE) return true;
        try {
            Class<?> combatApi = Class.forName("dev.elysium.combat.api.CombatAPI");
            java.lang.reflect.Method getClassMethod = combatApi.getMethod("getClass", Player.class);
            Object playerClassEnum = getClassMethod.invoke(null, player);
            if (playerClassEnum != null) {
                String className = ((Enum<?>) playerClassEnum).name();
                return weapon.getAffinity().name().equals(className);
            }
        } catch (Exception e) {
            // Nếu không tìm thấy ElysiumCombat, mặc định cho qua
            return true;
        }
        return false;
    }

    // ── Detect Held Weapon ────────────────────────────────────────────────────

    public String getHeldWeaponId(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !item.hasItemMeta()) return null;
        var pdc = item.getItemMeta().getPersistentDataContainer();
        var key = new org.bukkit.NamespacedKey(plugin, WEAPON_ID_KEY);
        if (!pdc.has(key)) return null;
        return pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
    }

    public WeaponData getHeldWeaponData(Player player) {
        String id = getHeldWeaponId(player);
        return id != null ? weaponDataMap.get(id) : null;
    }

    // ── Player State ──────────────────────────────────────────────────────────

    public PlayerWeaponState getState(Player player) {
        return playerStates.computeIfAbsent(player.getUniqueId(),
                uuid -> new PlayerWeaponState(uuid));
    }

    public void removeState(UUID uuid) { playerStates.remove(uuid); }

    // ── Cosmetics Integration ─────────────────────────────────────────────────

    public String getSkinParticle(Player player, String weaponId, String skillId, String defaultParticle) {
        if (org.bukkit.Bukkit.getPluginManager().isPluginEnabled("ElysiumCosmetics")) {
            try {
                Class<?> cosmeticApi = Class.forName("dev.elysium.cosmetics.api.CosmeticAPI");
                java.lang.reflect.Method method = cosmeticApi.getMethod("getSkinParticle", Player.class, String.class, String.class);
                String p = (String) method.invoke(null, player, weaponId, skillId);
                if (p != null) return p;
            } catch (Exception ignored) {}
        }
        return defaultParticle;
    }

    public String getSkinSound(Player player, String weaponId, String skillId, String defaultSound) {
        if (org.bukkit.Bukkit.getPluginManager().isPluginEnabled("ElysiumCosmetics")) {
            try {
                Class<?> cosmeticApi = Class.forName("dev.elysium.cosmetics.api.CosmeticAPI");
                java.lang.reflect.Method method = cosmeticApi.getMethod("getSkinSound", Player.class, String.class, String.class);
                String s = (String) method.invoke(null, player, weaponId, skillId);
                if (s != null) return s;
            } catch (Exception ignored) {}
        }
        return defaultSound;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public WeaponData           getWeaponData(String id) { return weaponDataMap.get(id); }
    public Set<String>          getWeaponIds()           { return weaponDataMap.keySet(); }
    public Map<String, WeaponData> getAllWeapons()        { return Collections.unmodifiableMap(weaponDataMap); }

    private String color(String s) { return s.replace("&", "\u00a7"); }
}
