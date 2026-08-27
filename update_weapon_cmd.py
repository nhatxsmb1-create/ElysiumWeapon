import re

with open(r'src/main/java/dev/elysium/weapon/command/WeaponAdminCommand.java', 'r', encoding='utf-8') as f:
    text = f.read()

reload_logic = '''        if (args[0].equalsIgnoreCase("reload")) {
            plugin.getWeaponManager().loadAll();
            
            // Auto update all online players
            for (org.bukkit.entity.Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
                plugin.getWeaponManager().updatePlayerInventory(p);
            }
            
            sender.sendMessage("§a[!] Đã tải lại Config Vũ Khí!");
            sender.sendMessage("§a[!] Đã làm mới giao diện Vũ khí cho toàn bộ server!");
            return true;
        }'''

if 'args[0].equalsIgnoreCase("reload")' in text:
    text = re.sub(r'if \(args\[0\]\.equalsIgnoreCase\("reload"\)\) \{.*?(?=return true;\n        })return true;\n        }', reload_logic, text, flags=re.DOTALL)
else:
    text = text.replace('if (args[0].equalsIgnoreCase("give") && args.length == 3) {', reload_logic + '\n\n        if (args[0].equalsIgnoreCase("give") && args.length == 3) {')

with open(r'src/main/java/dev/elysium/weapon/command/WeaponAdminCommand.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("WeaponAdminCommand Auto-update logic applied!")