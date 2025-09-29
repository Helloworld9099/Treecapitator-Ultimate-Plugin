package treecapitator.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import treecapitator.Treecapitator;

import java.util.HashSet;
import java.util.Set;

public class PlayerListener implements Listener {

    private final Treecapitator plugin;

    public PlayerListener(Treecapitator plugin) {
        this.plugin = plugin;
        plugin.getLogger().info("Player Listener Instance Created");
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        
        if (player.isSneaking()) return;

        if (!isLog(block.getType()) || !isHoldingAxe(player)) return;
        Set<Block> visited = new HashSet<>();
        int[] count = {0};
        int maxLogs = plugin.getConfig().getInt("maxLogsPerTree", -1);
        breakTree(block, visited, player, maxLogs, count);
    }

    private boolean isHoldingAxe(Player player) {
        String item = player.getInventory().getItemInMainHand().getType().toString();
        return item.endsWith("_AXE");
    }

    private boolean isLog(Material material) {
        return material.toString().endsWith("_LOG");
    }

    private boolean isLeaf(Material material) {
        return material.toString().endsWith("_LEAVES");
    }

private boolean canBreakLog(Player player) {
    ItemStack tool = player.getInventory().getItemInMainHand();
    if (tool == null) return false;
    if (!(tool.getItemMeta() instanceof Damageable)) return false;

    int duraPerLog = plugin.getConfig().getInt("durabilityPerLog", 1);
    Damageable meta = (Damageable) tool.getItemMeta();

    if (meta.getDamage() + duraPerLog >= tool.getType().getMaxDurability()) {
        return false;
    }

    if (meta.getDamage() + duraPerLog < tool.getType().getMaxDurability()) {
        meta.setDamage(meta.getDamage() + duraPerLog);
        tool.setItemMeta(meta);
        return true;
    } else {
        return false;
    }
}


  private void breakTree(Block block, Set<Block> visited, Player player, int maxLogs, int[] count) {
    if (visited.contains(block)) return;

    Material type = block.getType();


    if (isLog(type)) {
        if (maxLogs != -1 && count[0] >= maxLogs) return;
        if (!canBreakLog(player)) return;

        visited.add(block);
        block.breakNaturally();
        count[0]++;


        for (Block connected : getNearbyBlocks(block)) {
            breakTree(connected, visited, player, maxLogs, count);
        }
    }


    else if (isLeaf(type)) {
        visited.add(block);
        block.breakNaturally();
    }
}


private Block[] getNearbyBlocks(Block block) {
    Set<Block> neighbors = new HashSet<>();
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && y == 0 && z == 0) continue; // skip self
                neighbors.add(block.getRelative(x, y, z));
            }
        }
    }
    return neighbors.toArray(new Block[0]);
}

}