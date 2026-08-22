package dev.elysium.weapon.util;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.mastery.WeaponMastery;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import dev.elysium.weapon.weapon.WeaponData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * CooldownActionbarTask
 * Hien thi cooldown tat ca skill + mana tren actionbar moi 0.5 giay.
 *
 * Format:
 * [Skill1: 3s] [Skill2: Ready] [Ult: 12s] | Mana: 80/100
 */
public class CooldownActionbarTask {

    private final ElysiumWeapon plugin;
    private BukkitTask task;

    public CooldownActionbarTask(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    public void start() {
        task = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    updateActionbar(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 10L); // moi 0.5 giay
    }

    public void stop() {
        if (task != null) task.cancel();
    }

    private void updateActionbar(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        if (weapon == null) return;

        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        StringBuilder bar = new StringBuilder();

        // Level, HP, Mana
        int hp = (int) player.getHealth();
        int maxHp = (int) player.getMaxHealth();
        int wLevel = plugin.getWeaponMastery().getWeaponLevel(player, weapon.getId());
        bar.append(color("&8[&eLv." + wLevel + "&8] "));
        bar.append(color("&c❤ " + hp + "/" + maxHp + " &8| "));

        try {
            var ep = dev.elysium.core.api.CoreAPI.getPlayer(player);
            bar.append(color("&b💧 " + ep.getMana() + "/" + ep.getMaxMana() + " &8| "));
        } catch (Exception ignored) {}

        // Skill 1
        if (weapon.getSkill1() != null) {
            bar.append(buildSkillSlot("C1", weapon.getSkill1().getId(), state));
        }
        // Skill 2
        if (weapon.getSkill2() != null) {
            bar.append(buildSkillSlot("C2", weapon.getSkill2().getId(), state));
        }
        // Ultimate
        if (weapon.getUltimate() != null) {
            bar.append(buildUltSlot(weapon.getUltimate().getId(), state));
        }
        // Combo
        if (weapon.getCombo() != null) {
            bar.append(buildComboSlot(weapon.getCombo(), state));
        }

        String finalBar = bar.toString().trim();

        // Gửi đè lên Combat HUD để tránh nhấp nháy
        try {
            Class<?> combatClass = Class.forName("dev.elysium.combat.ElysiumCombat");
            Object combatInstance = combatClass.getMethod("getInstance").invoke(null);
            Object hudManager = combatClass.getMethod("getActionBarManager").invoke(combatInstance);
            hudManager.getClass().getMethod("sendTemporaryMessage", Player.class, String.class, int.class)
                    .invoke(hudManager, player, finalBar, 20);
        } catch (Exception e) {
            player.sendActionBar(finalBar);
        }
    }

    private String buildSkillSlot(String label, String skillId, PlayerWeaponState state) {
        long cd = state.getCooldownRemaining(skillId);
        if (cd > 0) return color("&7[" + label + ": &c" + cd + "s&7] ");
        return color("&7[" + label + ": &a✓&7] ");
    }

    private String buildUltSlot(String skillId, PlayerWeaponState state) {
        long cd = state.getCooldownRemaining(skillId);
        if (cd > 0) return color("&7[Ult: &4" + cd + "s&7] ");
        return color("&7[Ult: &a✓&7] ");
    }

    private String buildComboSlot(WeaponData.ComboData combo, PlayerWeaponState state) {
        int clicks  = state.getComboClicks();
        int trigger = combo.getTriggerClicks();
        boolean expired = System.currentTimeMillis() - state.getLastClickTime() > combo.getWindowMs();
        if (expired) clicks = 0;

        if (clicks == 0) return "";
        if (clicks >= trigger) return color("&7[&6Combo!&7] ");

        StringBuilder cb = new StringBuilder("&7[");
        for (int i = 1; i <= trigger; i++) {
            cb.append(i <= clicks ? "&e●" : "&8●");
        }
        cb.append("&7]");
        return color(cb.toString());
    }

    private String color(String s) { return s.replace("&", "\u00a7"); }
}
