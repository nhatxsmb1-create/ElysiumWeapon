import re

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'r', encoding='utf-8') as f:
    text = f.read()

update_logic = '''
    // ── Auto-Update Lore System ────────────────────────────────────────────────
    public void updatePlayerInventory(Player player) {
        org.bukkit.inventory.Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            String weaponId = getHeldWeaponId(item);
            if (weaponId != null && weaponDataMap.containsKey(weaponId)) {
                ItemStack updated = createWeaponItemForPlayer(weaponId, player);
                if (updated != null) {
                    updated.setAmount(item.getAmount());
                    // Sao chép các Sockets / NBT bổ sung ở đây nếu sau này Vũ khí có hệ thống khảm
                    // Hien tai vu khi chi luu WEAPON_ID_KEY, viec tao moi roi gan Amount la du
                    inv.setItem(i, updated);
                }
            }
        }
    }

    public String getHeldWeaponId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        var pdc = item.getItemMeta().getPersistentDataContainer();
        var key = new org.bukkit.NamespacedKey(plugin, WEAPON_ID_KEY);
        if (!pdc.has(key)) return null;
        return pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
    }
'''

text = text.replace('public void giveWeapon(Player player, String weaponId) {', update_logic + '\n    public void giveWeapon(Player player, String weaponId) {')

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'w', encoding='utf-8') as f:
    f.write(text)