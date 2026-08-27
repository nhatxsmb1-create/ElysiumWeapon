import re

with open(r'src/main/java/dev/elysium/weapon/database/WeaponDatabase.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_logic = '''        try {
            File dbFile = new File(plugin.getDataFolder(), "weapon_data.db");
            String url  = "jdbc:sqlite:" + dbFile.getAbsolutePath();'''

new_logic = '''        try {
            File coreFolder = new File(plugin.getDataFolder().getParentFile(), "ElysiumCore/data");
            if (!coreFolder.exists()) {
                coreFolder.mkdirs();
            }
            File dbFile = new File(coreFolder, "weapon_mastery.db");
            String url  = "jdbc:sqlite:" + dbFile.getAbsolutePath();'''

text = text.replace(old_logic, new_logic)

with open(r'src/main/java/dev/elysium/weapon/database/WeaponDatabase.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("WeaponDatabase path updated to ElysiumCore/data!")