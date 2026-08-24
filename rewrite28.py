import re

with open('src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'r', encoding='utf-8') as f:
    content = f.read()

import_statement = '''import dev.elysium.weapon.skill.custom.Katana;
import dev.elysium.weapon.skill.custom.IceStaff;'''

content = re.sub(r'import dev\.elysium\.weapon\.skill\.custom\.IceStaff;', import_statement, content)

register_statement = '''getServer().getPluginManager().registerEvents(new HunterBow(this), this);
        getServer().getPluginManager().registerEvents(new Katana(this), this);'''

content = re.sub(r'getServer\(\)\.getPluginManager\(\)\.registerEvents\(new HunterBow\(this\), this\);', register_statement, content)

with open('src/main/java/dev/elysium/weapon/ElysiumWeapon.java', 'w', encoding='utf-8') as f:
    f.write(content)
