import re

with open('src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'r', encoding='utf-8') as f:
    content = f.read()

pattern = r'public void castUltimate\(Player player\)\s*\{.*?world\.playSound.*?\}'

replacement = """public void castUltimate(Player player) {
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        String ultId = getUltId(player);

        if (state.isOnCooldown(ultId) || state.isOnCooldown(ULT_CD_KEY)) {
            player.sendActionBar(color("&cTài Hoa đang hồi! &e" + state.getCooldownRemaining(ultId) + "s"));
            return;
        }

        int ultCdModifier = plugin.getWeaponMastery().getCooldownModifier(player, "FLORENTINO_SWORD", "ULTIMATE");
        int finalUltCd = Math.max(1, ULT_CD_S + ultCdModifier);
        state.setCooldown(ultId, finalUltCd);
        state.setCooldown(ULT_CD_KEY, finalUltCd);

        World world = player.getWorld();
        Location start = player.getLocation();
        Vector dir = start.getDirection().normalize().multiply(1.8).setY(0.2); // Dash forward
        player.setVelocity(dir);

        new BukkitRunnable() {
            int ticks = 0;
            boolean hit = false;

            @Override public void run() {
                if (hit || ticks >= 10 || !player.isOnline()) { cancel(); return; }
                ticks++;
                
                world.spawnParticle(Particle.CHERRY_LEAVES, player.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.05);

                LivingEntity target = null;
                for (Entity e : player.getNearbyEntities(1.5, 1.5, 1.5)) {
                    if (isValidTarget(player, e)) {
                        target = (LivingEntity) e;
                        break;
                    }
                }

                if (target != null) {
                    hit = true;
                    cancel();
                    player.setVelocity(new Vector(0, 0.1, 0)); // Stop dash
                    onUltimateHit(player, target, state, world);
                }
            }
        }.runTaskTimer(plugin, 0, 1);

        world.playSound(start, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.8f);
        player.sendActionBar(color("&5✦ &d&lTài Hoa!"));
    }"""

content = re.sub(pattern, replacement, content, flags=re.DOTALL)

with open('src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'w', encoding='utf-8') as f:
    f.write(content)
