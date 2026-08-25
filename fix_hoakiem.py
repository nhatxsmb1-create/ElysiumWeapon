import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/HoaKiem.java', 'r', encoding='utf-8') as f:
    code = f.read()

# Fix BladeDash
old_blade = '''                for (Entity e : player.getNearbyEntities(2.5, 2.5, 2.5)) {
                    if (e instanceof LivingEntity target && target != player && !hitTargets.contains(target.getUniqueId())) {
                        hitTargets.add(target.getUniqueId());'''
new_blade = '''                for (Entity e : player.getNearbyEntities(2.5, 2.5, 2.5)) {
                    if (e instanceof LivingEntity target && target != player && !hitTargets.contains(target.getUniqueId())) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        hitTargets.add(target.getUniqueId());'''
code = code.replace(old_blade, new_blade)

# Fix SpinSlash
old_spin = '''        for (Entity e : player.getNearbyEntities(4, 4, 4)) {
            if (e instanceof LivingEntity target && target != player) {
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.3);'''
new_spin = '''        for (Entity e : player.getNearbyEntities(4, 4, 4)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.3);'''
code = code.replace(old_spin, new_spin)

# Fix SakuraBloom
old_sakura = '''                    for (Entity e : loc.getWorld().getNearbyEntities(loc, radius, 2, radius)) {
                        if (e instanceof LivingEntity target && target != player) {
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);'''
new_sakura = '''                    for (Entity e : loc.getWorld().getNearbyEntities(loc, radius, 2, radius)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);'''
code = code.replace(old_sakura, new_sakura)

with open(r'src/main/java/dev/elysium/weapon/skill/custom/HoaKiem.java', 'w', encoding='utf-8') as f:
    f.write(code)

print("HoaKiem fixed!")