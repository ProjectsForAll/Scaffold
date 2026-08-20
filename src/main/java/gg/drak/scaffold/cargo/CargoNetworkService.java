package gg.drak.scaffold.cargo;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.registry.CargoAPI;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.storage.BlockRecord;
import gg.drak.scaffold.storage.BlockStore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Moves items from input nodes to output nodes on the same channel.
 */
public final class CargoNetworkService implements CargoAPI {
    private final BlockStore store;

    public CargoNetworkService(BlockStore store) {
        this.store = store;
    }

    @Override
    public int getChannel(Location location) {
        return this.store.get(location).map(BlockRecord::cargoChannel).orElse(0);
    }

    @Override
    public void setChannel(Location location, int channel) {
        this.store.get(location).ifPresent(record -> record.setCargoChannel(channel));
    }

    public void tick() {
        int range = Scaffold.getMainConfig().getCargoRange();
        for (BlockRecord input : this.store.loadedBlocks()) {
            MachineDefinition inDef = def(input);
            if (inDef == null || inDef.kind() != MachineKind.CARGO_INPUT) {
                continue;
            }
            Inventory from = adjacentInventory(input);
            if (from == null) {
                continue;
            }
            for (BlockRecord output : this.store.loadedBlocks()) {
                MachineDefinition outDef = def(output);
                if (outDef == null || outDef.kind() != MachineKind.CARGO_OUTPUT) {
                    continue;
                }
                if (!input.world().equals(output.world()) || input.cargoChannel() != output.cargoChannel()) {
                    continue;
                }
                if (chebyshev(input, output) > range) {
                    continue;
                }
                Inventory to = adjacentInventory(output);
                if (to == null) {
                    continue;
                }
                moveOne(from, to);
            }
        }
    }

    private MachineDefinition def(BlockRecord record) {
        return Scaffold.getApi().machines().get(gg.drak.scaffold.api.ScaffoldKeys.of(record.itemId())).orElse(null);
    }

    private static Inventory adjacentInventory(BlockRecord record) {
        World world = Bukkit.getWorld(record.world());
        if (world == null) {
            return null;
        }
        Block block = world.getBlockAt(record.x(), record.y(), record.z());
        for (var face : org.bukkit.block.BlockFace.values()) {
            if (!face.isCartesian()) {
                continue;
            }
            Block relative = block.getRelative(face);
            if (relative.getState() instanceof Container container) {
                return container.getInventory();
            }
        }
        return null;
    }

    private static void moveOne(Inventory from, Inventory to) {
        ItemStack[] contents = from.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            ItemStack one = stack.clone();
            one.setAmount(1);
            var leftover = to.addItem(one);
            if (leftover.isEmpty()) {
                stack.setAmount(stack.getAmount() - 1);
                if (stack.getAmount() <= 0) {
                    from.setItem(i, null);
                }
                return;
            }
        }
    }

    private static int chebyshev(BlockRecord a, BlockRecord b) {
        return Math.max(Math.abs(a.x() - b.x()), Math.max(Math.abs(a.y() - b.y()), Math.abs(a.z() - b.z())));
    }
}
