package com.hackpanel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/** Builds block-art vehicles in front of the player using /setblock (needs cheats / op). */
public final class Vehicles {
    public record Vehicle(String name, Map<Character, String> palette, String[][] layers) {}

    private static final Queue<String> QUEUE = new ArrayDeque<>();

    private static final String[] CAR_L0 = {
        ".BBB.", ".BBB.", "WBBBW", ".BBB.", ".BBB.", ".BBB.", ".BBB.", ".BBB.", "WBBBW", ".BBB.", ".BBB."
    };

    public static final Vehicle LAMBO = new Vehicle("Lamborghini", Map.of(
        'C', "minecraft:orange_concrete", 'B', "minecraft:gray_concrete", 'W', "minecraft:black_concrete",
        'G', "minecraft:tinted_glass", 'H', "minecraft:sea_lantern", 'R', "minecraft:red_concrete"),
        new String[][] {
            CAR_L0,
            { ".CCC.", "HCCCH", "CCCCC", "CCCCC", "CCCCC", "CAAAC", "CAAAC", "CCCCC", "CCCCC", "RCCCR", ".CCC." },
            { ".....", ".....", ".....", ".....", ".GGG.", ".CCC.", ".CCC.", ".GGG.", ".CCC.", ".....", "....." }
        });

    public static final Vehicle PORSCHE = new Vehicle("Porsche 911 GT3", Map.of(
        'C', "minecraft:light_gray_concrete", 'S', "minecraft:black_concrete", 'B', "minecraft:gray_concrete",
        'W', "minecraft:black_concrete", 'G', "minecraft:tinted_glass", 'H', "minecraft:sea_lantern",
        'R', "minecraft:red_concrete"),
        new String[][] {
            CAR_L0,
            { ".CCC.", "HCSCH", "CCSCC", "CCSCC", "CCCCC", "CAAAC", "CAAAC", "CAAAC", "CCCCC", "RCSCR", ".CCC." },
            { ".....", ".....", ".....", ".GGG.", ".CSC.", ".CSC.", ".CSC.", ".CSC.", ".GGG.", ".....", "....." }
        });

    public static final Vehicle KUKIRIN_G4 = new Vehicle("Kukirin G4", Map.of(
        'W', "minecraft:black_concrete", 'D', "minecraft:light_gray_concrete", 'T', "minecraft:gray_concrete",
        'O', "minecraft:orange_concrete", 'K', "minecraft:black_concrete"),
        new String[][] {
            { ".W.", ".D.", ".D.", ".D.", ".W." },
            { ".O.", "...", "...", "...", ".K." },
            { ".T.", "...", "...", "...", "..." },
            { ".T.", "...", "...", "...", "..." },
            { "KTK", "...", "...", "...", "..." }
        });

    public static final Vehicle LIGHT_BEE = new Vehicle("Sur-Ron Light Bee", Map.of(
        'W', "minecraft:black_concrete", 'F', "minecraft:black_concrete", 'Y', "minecraft:yellow_concrete",
        'K', "minecraft:gold_block", 'S', "minecraft:black_concrete", 'H', "minecraft:black_concrete"),
        new String[][] {
            { ".W.", "...", ".F.", ".F.", ".F.", "...", ".W." },
            { ".K.", ".K.", ".Y.", ".F.", ".S.", ".S.", ".Y." },
            { "...", ".K.", ".Y.", "...", "...", "...", "..." },
            { "...", "HKH", "...", "...", "...", "...", "..." }
        });

    public static final List<Vehicle> ALL = List.of(LAMBO, PORSCHE, KUKIRIN_G4, LIGHT_BEE);

    private Vehicles() {}

    public static void spawn(MinecraftClient mc, Vehicle v) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        Direction f = mc.player.getHorizontalFacing();
        int fx = f.getOffsetX(), fz = f.getOffsetZ();
        int rx = -fz, rz = fx;
        int len = v.layers()[0].length;
        int wid = v.layers()[0][0].length();
        BlockPos o = mc.player.getBlockPos();
        int baseX = o.getX() + fx * (len + 2);
        int baseZ = o.getZ() + fz * (len + 2);
        int cx = wid / 2;
        for (int y = 0; y < v.layers().length; y++) {
            for (int z = 0; z < len; z++) {
                String row = v.layers()[y][z];
                for (int x = 0; x < wid; x++) {
                    char c = row.charAt(x);
                    if (c == '.') continue;
                    String block = c == 'A' ? "minecraft:air" : v.palette().get(c);
                    if (block == null) continue;
                    int wx = baseX - fx * z + rx * (x - cx);
                    int wz = baseZ - fz * z + rz * (x - cx);
                    QUEUE.add("setblock " + wx + " " + (o.getY() + y) + " " + wz + " " + block);
                }
            }
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) { QUEUE.clear(); return; }
        for (int i = 0; i < 6 && !QUEUE.isEmpty(); i++) {
            mc.getNetworkHandler().sendChatCommand(QUEUE.poll());
        }
    }
}
