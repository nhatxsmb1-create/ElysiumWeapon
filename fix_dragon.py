import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/DragonGreatsword.java', 'r', encoding='utf-8') as f:
    code = f.read()

# Fix 1: Stop infinite recursion in onAttack
old_attack = '''    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            if (isHoldingGreatsword(player)) {
                WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);'''
new_attack = '''    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            if (isHoldingGreatsword(player)) {
                if (plugin.getWeaponManager().getState(player).isSkillDamage()) return;
                WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);'''
code = code.replace(old_attack, new_attack)

# Fix 2: exclude invalid targets from cleave loop
old_cleave = '''                for (Entity nearby : e.getEntity().getNearbyEntities(3, 3, 3)) {
                    if (nearby instanceof LivingEntity target && target != player && target != e.getEntity()) {
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, cleaveDamage);'''
new_cleave = '''                for (Entity nearby : e.getEntity().getNearbyEntities(3, 3, 3)) {
                    if (nearby instanceof LivingEntity target && target != player && target != e.getEntity()) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, cleaveDamage);'''
code = code.replace(old_cleave, new_cleave)

# Fix 3: Leap smash filter
old_leap = '''                    for (Entity e : player.getNearbyEntities(4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            target.setVelocity(new Vector(0, 0.8, 0)); // Háất tung'''
new_leap = '''                    for (Entity e : player.getNearbyEntities(4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            target.setVelocity(new Vector(0, 0.8, 0)); // Háất tung'''
code = code.replace(old_leap, new_leap)

# Fix 4: Whirlwind filter
old_ww = '''                    for (Entity e : player.getNearbyEntities(3, 3, 3)) {
                        if (e instanceof LivingEntity target && target != player) {
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, dmg);'''
new_ww = '''                    for (Entity e : player.getNearbyEntities(3, 3, 3)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, dmg);'''
code = code.replace(old_ww, new_ww)

# Fix 5: Execution filter and max health div zero
old_exec = '''        for (Entity e : hitLoc.getWorld().getNearbyEntities(hitLoc, 3, 3, 3)) {
            if (e instanceof LivingEntity target && target != player) {
                if (target.getHealth() / target.getMaxHealth() <= 0.3) {'''
new_exec = '''        for (Entity e : hitLoc.getWorld().getNearbyEntities(hitLoc, 3, 3, 3)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                if (target.getMaxHealth() > 0 && (target.getHealth() / target.getMaxHealth()) <= 0.3) {'''
code = code.replace(old_exec, new_exec)


with open(r'src/main/java/dev/elysium/weapon/skill/custom/DragonGreatsword.java', 'w', encoding='utf-8') as f:
    f.write(code)

print("All fixes applied successfully!")