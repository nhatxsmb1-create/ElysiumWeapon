import re

with open('src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'r', encoding='utf-8') as f:
    content = f.read()

import_statement = '''import dev.elysium.weapon.skill.custom.FlorentinoSkill;
import dev.elysium.weapon.skill.custom.DragonGreatsword;
import dev.elysium.weapon.skill.custom.IceStaff;
import dev.elysium.weapon.skill.custom.HunterBow;'''

content = re.sub(r'import dev\.elysium\.weapon\.skill\.custom\.FlorentinoSkill;', import_statement, content)

register_statement = '''florentinoListener = new dev.elysium.weapon.listener.FlorentinoListener(this);
        getServer().getPluginManager().registerEvents(florentinoListener, this);
        getServer().getPluginManager().registerEvents(new DragonGreatsword(this), this);
        getServer().getPluginManager().registerEvents(new IceStaff(this), this);
        getServer().getPluginManager().registerEvents(new HunterBow(this), this);'''

content = re.sub(r'florentinoListener = new dev\.elysium\.weapon\.listener\.FlorentinoListener\(this\);\s*getServer\(\)\.getPluginManager\(\)\.registerEvents\(florentinoListener, this\);', register_statement, content)

with open('src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'w', encoding='utf-8') as f:
    f.write(content)
