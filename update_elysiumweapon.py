import re

with open(r'src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'r', encoding='utf-8') as f:
    text = f.read()

imports = 'import org.bukkit.event.player.PlayerJoinEvent;\n'
if 'PlayerJoinEvent' not in text:
    text = text.replace('import org.bukkit.plugin.java.JavaPlugin;', 'import org.bukkit.plugin.java.JavaPlugin;\nimport org.bukkit.event.player.PlayerJoinEvent;\nimport org.bukkit.event.EventHandler;\nimport org.bukkit.event.Listener;')

if 'implements Listener' not in text:
    text = text.replace('public class ElysiumWeapon extends JavaPlugin {', 'public class ElysiumWeapon extends JavaPlugin implements Listener {')

on_enable_old = '''        cooldownActionbar.start();

        // đŸš¨ Tá»° Ä á»˜NG Dá»ŒN Dáº¸P ARMORSTAND Káº¸T KHI START/RELOAD PLUGIN đŸš¨'''
        
on_enable_new = '''        cooldownActionbar.start();

        // Fix reload issue: Load data for already online players
        for (Player p : getServer().getOnlinePlayers()) {
            getServer().getScheduler().runTaskAsynchronously(this, () -> {
                java.util.Map<String, Long> dbData = getWeaponDatabase().loadWeaponExp(p.getUniqueId());
                getServer().getScheduler().runTask(this, () -> {
                    getWeaponManager().getState(p).loadExpFromDb(dbData);
                    getWeaponManager().updatePlayerInventory(p);
                });
            });
        }

        // đŸš¨ Tá»° Ä á»˜NG Dá»ŒN Dáº¸P ARMORSTAND Káº¸T KHI START/RELOAD PLUGIN đŸš¨'''

text = text.replace(on_enable_old, on_enable_new)

event_logic = '''
    @EventHandler
    public void onJoinUpdateLore(PlayerJoinEvent e) {
        weaponManager.updatePlayerInventory(e.getPlayer());
    }
'''

if 'onJoinUpdateLore' not in text:
    text = text.replace('public static ElysiumWeapon   getInstance()', event_logic + '\n    public static ElysiumWeapon   getInstance()')

with open(r'src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("ElysiumWeapon patched for mastery wiping and auto lore!")