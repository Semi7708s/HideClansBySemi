package dev.hideclanbysemi.command;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.detection.*;
import dev.hideclanbysemi.gui.screen.*;
import dev.hideclanbysemi.rendering.RenderMode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class ClientCommands {
  public static void register() {
    ClientCommandRegistrationCallback.EVENT.register(
        (dispatcher, registry) -> {
          var root =
              literal("hideclanbysemi")
                  .executes(
                      ctx -> {
                        MinecraftClient.getInstance()
                            .send(
                                () ->
                                    MinecraftClient.getInstance()
                                        .setScreen(new HideClanBySemiScreen(null)));
                        return 1;
                      });
          root.then(
              literal("toggle")
                  .executes(
                      ctx -> {
                        HideClanBySemiClient.INSTANCE.toggle();
                        return 1;
                      }));
          root.then(
              literal("refresh")
                  .executes(
                      ctx -> {
                        HideClanBySemiClient.INSTANCE.detection.invalidate();
                        return 1;
                      }));
          root.then(
              literal("hud")
                  .executes(
                      ctx -> {
                        var c = HideClanBySemiClient.config();
                        c.hud.enabled = !c.hud.enabled;
                        HideClanBySemiClient.INSTANCE.save();
                        return 1;
                      }));
          root.then(
              literal("debug")
                  .executes(
                      ctx -> {
                        MinecraftClient.getInstance()
                            .send(
                                () ->
                                    MinecraftClient.getInstance()
                                        .setScreen(new DiagnosticScreen(null)));
                        return 1;
                      }));
          root.then(
              literal("list")
                  .executes(
                      ctx -> {
                        ctx.getSource()
                            .sendFeedback(
                                Text.literal(
                                    HideClanBySemiClient.config().allies.values().toString()));
                        return 1;
                      }));
          root.then(
              literal("tag")
                  .then(
                      argument("tag", StringArgumentType.string())
                          .executes(
                              ctx -> {
                                HideClanBySemiClient.config().detection.manualTag =
                                    StringArgumentType.getString(ctx, "tag");
                                HideClanBySemiClient.INSTANCE.save();
                                return 1;
                              })));
          var modes = literal("mode");
          for (var mode : RenderMode.values())
            modes.then(
                literal(mode.name().toLowerCase(java.util.Locale.ROOT))
                    .executes(
                        ctx -> {
                          HideClanBySemiClient.config().mode = mode;
                          HideClanBySemiClient.INSTANCE.save();
                          return 1;
                        }));
          root.then(modes);
          for (String operation : new String[] {"add", "remove", "exclude"})
            root.then(
                literal(operation)
                    .then(
                        argument("player", StringArgumentType.word())
                            .suggests(
                                (ctx, builder) -> {
                                  for (var p : HideClanBySemiClient.INSTANCE.detection.players)
                                    if (p.name()
                                        .toLowerCase(java.util.Locale.ROOT)
                                        .startsWith(builder.getRemainingLowerCase()))
                                      builder.suggest(p.name());
                                  return builder.buildFuture();
                                })
                            .executes(
                                ctx -> {
                                  String name = StringArgumentType.getString(ctx, "player");
                                  if (!name.matches("[A-Za-z0-9_]{1,16}")) return 0;
                                  var c = HideClanBySemiClient.config();
                                  var p =
                                      HideClanBySemiClient.INSTANCE.detection.players.stream()
                                          .filter(it -> it.name().equalsIgnoreCase(name))
                                          .findFirst();
                                  var id = p.map(PlayerSnapshot::uuid).orElse(null);
                                  switch (operation) {
                                    case "add" -> ManualAllyManager.put(c.allies, id, name);
                                    case "remove" -> ManualAllyManager.remove(c.allies, id, name);
                                    case "exclude" -> ManualAllyManager.put(c.exceptions, id, name);
                                  }
                                  HideClanBySemiClient.INSTANCE.save();
                                  return 1;
                                })));
          var command = dispatcher.register(root);
          // Keep existing local command workflows while presenting only the new identity.
          dispatcher.register(
              literal("hideclanlula").executes(command.getCommand()).redirect(command));
        });
  }
}
