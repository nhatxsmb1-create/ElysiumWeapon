package dev.elysium.weapon.gui;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.weapon.WeaponData;
import dev.elysium.core.gui.ElysiumGui;
import dev.elysium.core.gui.GuiButton;
import dev.elysium.core.gui.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AdminWeaponGui extends ElysiumGui {

    private final ElysiumWeapon plugin;
    private int page = 0;
    private static final int ITEMS_PER_PAGE = 36; // 4 rows

    public AdminWeaponGui(ElysiumWeapon plugin) {
        super("&4&lAdmin Weapons", 54);
        this.plugin = plugin;
    }

    public void open(Player player) {
        build(player);
        GuiListener.register(player.getUniqueId(), this);
        player.openInventory(getInventory());
    }

    @Override
    public void build(Player player) {
        // Filler
        fill(ItemBuilder.filler());

        List<WeaponData> weapons = new ArrayList<>(plugin.getWeaponManager().getAllWeapons().values());
        
        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, weapons.size());

        int slot = 9; // Bắt đầu từ hàng 2
        for (int i = startIndex; i < endIndex; i++) {
            WeaponData data = weapons.get(i);
            
            ItemStack displayItem = plugin.getWeaponManager().createWeaponItem(data.getId());
            if (displayItem == null) continue;
            
            // Add click hint to lore
            org.bukkit.inventory.meta.ItemMeta meta = displayItem.getItemMeta();
            List<String> lore = meta.getLore();
            if (lore == null) lore = new ArrayList<>();
            lore.add("");
            lore.add(color("&e➡ Click để lấy vũ khí này!"));
            meta.setLore(lore);
            displayItem.setItemMeta(meta);

            setButton(slot++, new GuiButton(
                    displayItem,
                    e -> {
                        e.setCancelled(true);
                        player.getInventory().addItem(plugin.getWeaponManager().createWeaponItemForPlayer(data.getId(), player));
                        player.sendMessage(color("&aBạn đã nhận vũ khí: &f" + data.getDisplayName()));
                    }
            ));
        }

        // Pagination buttons
        if (page > 0) {
            setButton(48, new GuiButton(
                    new ItemBuilder(Material.ARROW).name(color("&e⬅ Trang Trước")).build(),
                    e -> { 
                        e.setCancelled(true);
                        AdminWeaponGui newGui = new AdminWeaponGui(plugin);
                        newGui.page = this.page - 1;
                        newGui.open(player);
                    }
            ));
        }

        if (endIndex < weapons.size()) {
            setButton(50, new GuiButton(
                    new ItemBuilder(Material.ARROW).name(color("&eTrang Tiếp ➡")).build(),
                    e -> { 
                        e.setCancelled(true);
                        AdminWeaponGui newGui = new AdminWeaponGui(plugin);
                        newGui.page = this.page + 1;
                        newGui.open(player);
                    }
            ));
        }

        // Nút Đóng
        setButton(49, new GuiButton(
                new ItemBuilder(Material.BARRIER).name(color("&c✖ Đóng")).build(),
                e -> { e.setCancelled(true); player.closeInventory(); }
        ));
    }

    private String color(String s) { return s.replace("&", "\u00a7"); }
}
