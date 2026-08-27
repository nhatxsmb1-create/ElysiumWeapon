import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_cd_check = '''        if (state.isOnCooldown(skill.getId())) {
            return false;
        }'''

new_cd_check = '''        if (state.isOnCooldown(skill.getId())) {
            player.sendActionBar(color("&c⏳ Đang hồi chiêu! &e(" + state.getCooldownRemaining(skill.getId()) + "s)"));
            return false;
        }'''

text = text.replace(old_cd_check, new_cd_check)

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("SkillEngine Action Bar updated!")