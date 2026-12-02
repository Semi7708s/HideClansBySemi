package dev.hideclanbysemi.config;

import dev.hideclanbysemi.combat.AttackProtectionMode;
import dev.hideclanbysemi.detection.DetectionConfidence;
import dev.hideclanbysemi.rendering.RenderMode;
import dev.hideclanbysemi.reveal.RevealMode;
import java.util.*;

public class ModConfig {
  public int formatVersion = 1;
  public String name = "Padrão";
  public boolean enabled = false;
  public RenderMode mode = RenderMode.HIDDEN;
  public double opacity = .2;
  public Detection detection = new Detection();
  public Distance distance = new Distance();
  public Reveal reveal = new Reveal();
  public Visual visual = new Visual();
  public Hud hud = new Hud();
  public Advanced advanced = new Advanced();
  public Notices notices = new Notices();
  public Combat combat = new Combat();
  public Map<String, String> allies = new LinkedHashMap<>();
  public Map<String, String> exceptions = new LinkedHashMap<>();

  public static class Detection {
    public boolean automatic = true,
        scoreboard = true,
        tab = true,
        nametag = true,
        autoTag = true,
        caseSensitive = false;
    public String manualTag = "";
    public DetectionConfidence minimum = DetectionConfidence.CONFIRMED;
    public Sensitivity sensitivity = Sensitivity.BALANCED;
    public String regex = "";
    public String ignoredAffixes = "";
    public String ignoredTags =
        "vip,mvp,admin,administrator,mod,moderator,moderador,staff,owner,dono,helper,ajudante,member,membro,default,player,jogador,premium,elite,legend,master,youtube,yt,twitch,rank";
  }

  public static class Combat {
    public boolean enabled = false;
    public AttackProtectionMode mode = AttackProtectionMode.NORMAL;
    public boolean notifications = false, sound = false, hud = false, suspendEnabled = false;
  }

  public enum Sensitivity {
    STRICT,
    BALANCED,
    PERMISSIVE
  }

  public static class Distance {
    public boolean limited = false, proximity = false, proximityPartial = false;
    public double maximum = 64, radius = 2;
  }

  public static class Reveal {
    public boolean enabled = true, indicator = true, sound = false;
    public RevealMode mode = RevealMode.FULL;
    public double opacity = .5;
  }

  public static class Visual {
    public boolean model = false,
        armor = false,
        items = false,
        shields = false,
        cape = false,
        elytra = false;
    public boolean nametag = false, shadow = false, arrows = false, layers = false;
  }

  public static class Hud {
    public boolean enabled = true,
        title = true,
        mode = true,
        tag = true,
        detected = true,
        hidden = true,
        profile = true,
        reveal = true;
    public boolean background = true, border = true, onlyActive = false, onlyReveal = false;
    public int x = 8, y = 8, textColor = 0xffe7f4f2, backgroundColor = 0xff101b24;
    public double scale = 1, opacity = .8;
  }

  public static class Advanced {
    public int updateTicks = 20;
    public boolean sound = false,
        notifications = true,
        autoEnable = false,
        disableDisconnect = true;
    public boolean diagnostic = false, animations = true, affectSpectator = false;
  }

  public enum NoticeChannel {
    OVERLAY,
    CHAT,
    NONE
  }

  public static class Notices {
    public NoticeChannel channel = NoticeChannel.OVERLAY;
    public boolean toggle = true,
        mode = true,
        tag = true,
        failure = true,
        profile = true,
        revealStart = false,
        revealEnd = false;
  }
}
