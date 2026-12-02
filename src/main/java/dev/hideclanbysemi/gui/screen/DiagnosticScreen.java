package dev.hideclanbysemi.gui.screen;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.diagnostic.DiagnosticManager;
import net.minecraft.client.gui.screen.Screen;

public final class DiagnosticScreen extends PanelScreen {
  public DiagnosticScreen(Screen parent) {
    super(parent, "action.diagnostic");
  }

  @Override
  protected void content() {
    bool(
        "setting.advanced.diagnostic",
        () -> HideClanBySemiClient.config().advanced.diagnostic,
        v -> HideClanBySemiClient.config().advanced.diagnostic = v);
    if (!HideClanBySemiClient.config().advanced.diagnostic) return;
    action(
        tr("action.refresh"),
        () -> {
          HideClanBySemiClient.INSTANCE.detection.refresh(client);
          init();
        });
    action(tr("action.copy"), () -> client.keyboard.setClipboard(DiagnosticManager.report()));
    for (String line : DiagnosticManager.report().split("\n")) info(line);
  }
}
