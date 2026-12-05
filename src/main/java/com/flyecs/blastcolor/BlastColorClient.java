package com.flyecs.blastcolor;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlastColorClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("blastcolor");

    @Override
    public void onInitializeClient() {
        BlastColorConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("blastcolor")
                // /blastcolor  -> opens the settings screen
                .executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new BlastColorScreen(null)));
                    return 1;
                })
                .then(ClientCommandManager.literal("on").executes(ctx -> {
                    BlastColorConfig.enabled = true;
                    BlastColorConfig.save();
                    ctx.getSource().sendFeedback(Text.literal("Blast colour: on"));
                    return 1;
                }))
                .then(ClientCommandManager.literal("off").executes(ctx -> {
                    BlastColorConfig.enabled = false;
                    BlastColorConfig.save();
                    ctx.getSource().sendFeedback(Text.literal("Blast colour: off"));
                    return 1;
                }))
                // /blastcolor #FF8800  -> set colour directly
                .then(ClientCommandManager.argument("hex", StringArgumentType.word()).executes(ctx -> {
                    String s = StringArgumentType.getString(ctx, "hex");
                    int parsed = BlastColorConfig.parseHex(s, -1);
                    if (parsed < 0) {
                        ctx.getSource().sendFeedback(Text.literal("Invalid colour. Use e.g. /blastcolor #FF8800"));
                        return 0;
                    }
                    BlastColorConfig.rgb = parsed;
                    BlastColorConfig.save();
                    ctx.getSource().sendFeedback(Text.literal("Blast colour set to " + BlastColorConfig.hex()));
                    return 1;
                }))
            )
        );
    }
}
