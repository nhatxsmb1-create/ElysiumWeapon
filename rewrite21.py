import re

with open('src/main/java/dev/elysium/weapon/command/WeaponAdminCommand.java', 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace("plugin.reloadConfig();", "plugin.reloadConfig();\n                plugin.getWeaponManager().loadWeapons();")
content = content.replace("Reloaded config!", "Reloaded config & weapons!")

with open('src/main/java/dev/elysium/weapon/command/WeaponAdminCommand.java', 'w', encoding='utf-8') as f:
    f.write(content)
