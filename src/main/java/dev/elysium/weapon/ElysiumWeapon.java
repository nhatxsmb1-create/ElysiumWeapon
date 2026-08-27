package dev.elysium.weapon;

import dev.elysium.weapon.animation.AnimationEngine;
import dev.elysium.weapon.api.WeaponAPI;
import dev.elysium.weapon.command.WeaponAdminCommand;
import dev.elysium.weapon.command.WeaponCommand;
import dev.elysium.weapon.database.WeaponDatabase;
import dev.elysium.weapon.gui.GuiListener;
import dev.elysium.weapon.listener.ElysiumDatabaseListener;
import dev.elysium.weapon.listener.ElysiumWeaponListener;
import dev.elysium.weapon.mastery.WeaponMastery;
import dev.elysium.weapon.skill.SkillEngine;
import dev.elysium.weapon.util.CooldownActionbarTask;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import dev.elysium.weapon.weapon.WeaponManager;
import dev.elysium.weapon.skill.custom.*;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Map;

public class ElysiumWeapon extends JavaPlugin implements Listener {

    private static ElysiumWeapon instance;

    private WeaponDatabase        weaponDatabase;
    private WeaponManager         weaponManager;
    private AnimationEngine       animationEngine;
    private SkillEngine           skillEngine;
    private WeaponMastery         weaponMastery;
    private CooldownActionbarTask cooldownActionbar;
    private dev.elysium.weapon.listener.FlorentinoListener florentinoListener;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveResource("weapons.yml", false);

        weaponDatabase    = new WeaponDatabase(this);
        weaponDatabase.initialize();

        animationEngine   = new AnimationEngine(this);
        weaponManager     = new WeaponManager(this);
        skillEngine       = new SkillEngine(this, animationEngine);
        weaponMastery     = new WeaponMastery(this);
        cooldownActionbar = new CooldownActionbarTask(this);

        WeaponAPI.init(this);

        getCommand("weapon").setExecutor(new WeaponCommand(this));
        getCommand("mas").setExecutor(new dev.elysium.weapon.command.MasteryCommand(this));
        getCommand("weaponadmin").setExecutor(new WeaponAdminCommand(this));

        getServer().getPluginManager().registerEvents(new ElysiumWeaponListener(this), this);
        getServer().getPluginManager().registerEvents(new ElysiumDatabaseListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(), this);

        florentinoListener = new dev.elysium.weapon.listener.FlorentinoListener(this);
        getServer().getPluginManager().registerEvents(florentinoListener, this);
        getServer().getPluginManager().registerEvents(new DragonGreatsword(this), this);
        getServer().getPluginManager().registerEvents(new IceStaff(this), this);
        getServer().getPluginManager().registerEvents(new HunterBow(this), this);
        getServer().getPluginManager().registerEvents(new Katana(this), this);
        getServer().getPluginManager().registerEvents(new HoaKiem(this), this);

        cooldownActionbar.start();

        // đŸ¨ Tá»° Äá»˜NG Dá»ŒN Dáº¸P ARMORSTAND Káº¸T KHI START/RELOAD PLUGIN đŸ¨
        cleanupStuckHolograms();

        getLogger().info("=== ElysiumWeapon v" + getDescription().getVersion() + " enabled! ===");
        getLogger().info("Weapons: " + weaponManager.getWeaponIds().size());
    }

    @Override
    public void onDisable() {
        if (cooldownActionbar != null) cooldownActionbar.stop();

        // Dá»n dáº¹p Hologram káº¹t trÆ°á»›c khi shutdown
        cleanupStuckHolograms();
        
        if (florentinoListener != null) {
            florentinoListener.getFlorentinoSkill().cleanupAll();
        }

        if (weaponDatabase != null) {
            for (Player p : getServer().getOnlinePlayers()) {
                PlayerWeaponState state = weaponManager.getState(p);
                Map<String, Long> allExp = state.getAllWeaponExp();
                if (!allExp.isEmpty()) {
                    weaponDatabase.saveAllWeaponExpSync(p.getUniqueId(), allExp);
                }
            }
            weaponDatabase.close();
        }
        getLogger().info("ElysiumWeapon disabled.");
    }

    /**
     * HĂ m quĂ©t vĂ  xoĂ¡ sáº¡ch toĂ n bá»™ ArmorStand "Marked" bá»‹ káº¹t trong cĂ¡c World
     */
    private void cleanupStuckHolograms() {
        int removedCount = 0;
        for (World world : getServer().getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof ArmorStand armorStand) {
                    if (armorStand.getCustomName() != null && armorStand.getCustomName().contains("Marked")) {
                        armorStand.remove();
                        removedCount++;
                    }
                }
            }
        }
        if (removedCount > 0) {
            getLogger().info("[CleanUp] ÄĂ£ dá»n dáº¹p thĂ nh cĂ´ng " + removedCount + " ArmorStand 'Marked' bá»‹ káº¹t!");
        }
    }

    
    @EventHandler
    public void onJoinUpdateLore(PlayerJoinEvent e) {
        weaponManager.updatePlayerInventory(e.getPlayer());
    }

    public static ElysiumWeapon   getInstance()         { return instance; }
    public WeaponDatabase         getWeaponDatabase()   { return weaponDatabase; }
    public WeaponManager          getWeaponManager()    { return weaponManager; }
    public AnimationEngine        getAnimationEngine()  { return animationEngine; }
    public SkillEngine            getSkillEngine()      { return skillEngine; }
    public WeaponMastery          getWeaponMastery()    { return weaponMastery; }
    public CooldownActionbarTask  getCooldownActionbar(){ return cooldownActionbar; }
}
