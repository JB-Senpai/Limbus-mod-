package limbusmod.client;

import java.util.Locale;
import limbusmod.LimbusConfig;
import limbusmod.LimbusMod;
import limbusmod.net.IdStatePayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** HUD estilo Limbus: tarjetas de skills con cuenta regresiva, Ojo de Precognición, munición, vida, Poise, Shin. */
public final class LimbusHud {
    private LimbusHud() {}

    private static final int[] SIN_COLORS = {
            0xFFE03030, // ira
            0xFFE07A20, // lujuria
            0xFFE0C020, // pereza
            0xFF40C040, // gula
            0xFF30B0D0, // melancolía
            0xFF3060E0, // orgullo
            0xFF9040D0  // envidia
    };

    private static boolean errorLogged;

    public static void render(GuiGraphics g, DeltaTracker tickCounter) {
        try {
            draw(g);
        } catch (RuntimeException e) {
            if (!errorLogged) {
                errorLogged = true;
                LimbusMod.LOGGER.error("Error dibujando el HUD de la ID (se sigue sin romper el juego)", e);
            }
        }
    }

    private static void draw(GuiGraphics g) {
        IdStatePayload s = ClientIdState.get();
        if (s == null || !s.equipped()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        Font font = mc.font;
        int w = g.guiWidth();
        int h = g.guiHeight();
        long now = mc.level.getGameTime();
        long turnLeft = Math.max(0L, s.turnEndsAt() - now);

        // ---- tarjetas de skills (centro, sobre el hotbar) ----
        long[] ready = parseCooldowns(s.cooldowns());
        String[] slots = s.skills().isEmpty() ? new String[0] : s.skills().split("~");
        int n = Math.min(3, slots.length);
        int cardW = 82, cardH = 38, gap = 6;
        int total = n * cardW + Math.max(0, n - 1) * gap;
        int x0 = (w - total) / 2;
        int y0 = h - 22 - 6 - cardH;
        for (int i = 0; i < n; i++) {
            String[] f = slots[i].split("\\|");
            if (f.length < 3) continue;
            String name = f[0];
            int coins = parseInt(f[1], 1);
            int color = SIN_COLORS[Math.floorMod(parseInt(f[2], 0), SIN_COLORS.length)];
            int x = x0 + i * (cardW + gap);
            g.fill(x, y0, x + cardW, y0 + cardH, 0xC0101018);
            g.fill(x, y0, x + cardW, y0 + 3, color);
            String key = LimbusClient.skillKey(i).getTranslatedKeyMessage().getString();
            g.drawString(font, "[" + key + "]", x + 4, y0 + 6, 0xFFFFFFFF, true);
            if (i == 2 && s.disposalQueued()) {
                g.drawString(font, "3-2", x + cardW - font.width("3-2") - 4, y0 + 6, 0xFFE03030, true);
            }
            g.drawString(font, fit(font, name, cardW - 8), x + 4, y0 + 17, 0xFFDDDDDD, false);
            for (int c = 0; c < Math.min(coins, 10); c++) {
                int cx = x + 4 + c * 7;
                g.fill(cx, y0 + cardH - 9, cx + 5, y0 + cardH - 4, color);
            }
            long remaining = Math.max(0L, ready[i] - now);
            if (remaining > 0) {
                g.fill(x, y0 + 3, x + cardW, y0 + cardH, 0xB0000000);
                String t = seconds(remaining);
                g.drawString(font, t, x + (cardW - font.width(t)) / 2, y0 + (cardH - 8) / 2 + 2, 0xFFFFFFFF, true);
            }
        }

        // ---- etiquetas Shin / Disposal y aviso de requisitos del skill 3-2 ----
        int tagY = y0 - 11;
        int tagX = x0;
        if (s.shin()) {
            String shin = "SHIN " + seconds(turnLeft);
            g.drawString(font, shin, tagX, tagY, 0xFFFFD040, true);
            tagX += font.width(shin) + 8;
        }
        if (s.disposalQueued()) {
            g.drawString(font, "DISPOSAL", tagX, tagY, 0xFFE03030, true);
        }
        String hint;
        int hintColor = 0xFF9A9A9A;
        if (s.disposalQueued()) {
            hint = "3-2 LISTO: usa la tecla del skill 3";
            hintColor = 0xFFE03030;
        } else if (s.overheat()) {
            int gain = Math.max(1, s.eyeGain());
            int turnsNeeded = Math.max(1, (int) Math.ceil((s.eyeMax() - s.eye()) / (double) gain));
            long ticks = turnLeft + (long) (turnsNeeded - 1) * LimbusConfig.TICKS_PER_TURN;
            hint = "OVERHEAT: el Ojo vuelve en " + seconds(ticks);
            hintColor = 0xFFE07020;
        } else {
            hint = "3-2 al agotar el Ojo: faltan " + s.eye();
        }
        g.drawString(font, hint, x0, tagY - 11, hintColor, true);

        // ---- panel izquierdo ----
        int px = 8;
        int py = h - 78;
        g.drawString(font, fit(font, s.idName(), 150), px, py - 12, 0xFFB080FF, true);

        float hp = mc.player.getHealth();
        float maxHp = Math.max(1f, mc.player.getMaxHealth());
        int hpNow = Math.round(hp * LimbusConfig.HP_SCALE);
        int hpMax = Math.round(maxHp * LimbusConfig.HP_SCALE);
        bar(g, px, py, 120, 8, hp / maxHp, 0xFFD03030);
        g.drawString(font, "HP " + hpNow + "/" + hpMax, px + 124, py, 0xFFFFFFFF, true);

        int ey = py + 14;
        float eyeFrac = s.eyeMax() > 0 ? (float) s.eye() / s.eyeMax() : 0f;
        bar(g, px, ey, 120, 8, eyeFrac, s.overheat() ? 0xFFE07020 : 0xFF9040D0);
        String eyeText = s.overheat() ? "OVERHEAT " + s.eye() : "OJO " + s.eye() + "/" + s.eyeMax();
        g.drawString(font, eyeText, px + 124, ey, 0xFFFFFFFF, true);

        int ay = ey + 14;
        int pips = Math.min(20, Math.max(0, s.ammoMax()));
        for (int i = 0; i < pips; i++) {
            int ax = px + i * 9;
            g.fill(ax, ay, ax + 7, ay + 7, i < s.ammo() ? 0xFFE0C020 : 0xFF3A3A3A);
        }
        g.drawString(font, "MUN " + s.ammo() + "/" + s.ammoMax(), px + pips * 9 + 4, ay, 0xFFFFFFFF, true);

        int ty = ay + 12;
        g.drawString(font, "POISE " + s.poisePotency() + "/" + s.poiseCount() + "   SP " + s.sp(), px, ty, 0xFFB0B0B0, true);
    }

    /** Ticks -> texto: "8" (segundos enteros hacia arriba) si pasa de 10 s, "3.2" con un decimal si no. */
    private static String seconds(long ticks) {
        if (ticks >= 200L) return ((ticks + 19L) / 20L) + "s";
        return String.format(Locale.ROOT, "%.1fs", ticks / 20.0);
    }

    private static long[] parseCooldowns(String raw) {
        long[] out = new long[3];
        String[] p = raw.split("\\|");
        for (int i = 0; i < 3 && i < p.length; i++) {
            try {
                out[i] = Long.parseLong(p[i].trim());
            } catch (NumberFormatException e) {
                out[i] = 0L;
            }
        }
        return out;
    }

    private static void bar(GuiGraphics g, int x, int y, int w, int h, float frac, int color) {
        float f = Math.max(0f, Math.min(1f, frac));
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        g.fill(x, y, x + w, y + h, 0xFF2A2A2A);
        int filled = Math.round(w * f);
        if (filled > 0) g.fill(x, y, x + filled, y + h, color);
    }

    private static String fit(Font font, String text, int maxWidth) {
        if (font.width(text) <= maxWidth) return text;
        String t = text;
        while (t.length() > 1 && font.width(t + "...") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "...";
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
