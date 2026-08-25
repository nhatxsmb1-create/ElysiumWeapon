import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/IceStaff.java', 'r', encoding='utf-8') as f:
    code = f.read()

# Fix IceShard
old_shard = '''                for (Entity e : current.getWorld().getNearbyEntities(current, 1, 1, 1)) {
                    if (e instanceof LivingEntity target && target != player) {
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);'''
new_shard = '''                for (Entity e : current.getWorld().getNearbyEntities(current, 1, 1, 1)) {
                    if (e instanceof LivingEntity target && target != player) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);'''
code = code.replace(old_shard, new_shard)

# Fix Blizzard
old_bliz = '''                    for (Entity e : center.getWorld().getNearbyEntities(center, 4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);'''
new_bliz = '''                    for (Entity e : center.getWorld().getNearbyEntities(center, 4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);'''
code = code.replace(old_bliz, new_bliz)

# Fix AbsoluteZero
old_zero = '''        for (Entity e : loc.getWorld().getNearbyEntities(loc, 6, 6, 6)) {
            if (e instanceof LivingEntity target && target != player) {
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 2.5);'''
new_zero = '''        for (Entity e : loc.getWorld().getNearbyEntities(loc, 6, 6, 6)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 2.5);'''
code = code.replace(old_zero, new_zero)

with open(r'src/main/java/dev/elysium/weapon/skill/custom/IceStaff.java', 'w', encoding='utf-8') as f:
    f.write(code)

print("IceStaff fixed!")