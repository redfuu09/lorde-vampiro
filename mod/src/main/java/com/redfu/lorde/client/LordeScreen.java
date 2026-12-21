package com.redfu.lorde.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.redfu.lorde.LordeMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Tela X fiel ao layout aprovado v007 (2026-12-20): tres abas
 * Status / Rodinha / Skills, moldura ouro/osso sobre roxo escuro,
 * barra de sangue liquida animada, trilha de classes, rodinha de
 * 8 fatias (4 armas + 4 magias) com cabeca do vampiro no centro e
 * icones animados, skill tree 3 ramos com nos ON/OFF e cadeado.
 * Sem botao vanilla: tudo desenhado e clicavel com clique esquerdo.
 * Magias Explosao/Espinho/Nuvem seguem "em producao" (honesto);
 * Sugar e as 4 armas funcionam de verdade pelo servidor.
 */
public class LordeScreen extends Screen {
    private static final String[] WEAPONS = {"espada", "paxel", "maca", "arco"};
    private static final String[] WEAPON_LABEL = {"Espada", "Paxel", "Maça", "Arco"};
    private static final String[] WEAPON_TEX = {"blood_sword", "blood_paxel", "blood_mace", "blood_bow"};
    private static final String[] MAGIAS = {"sugar", "explosao", "espinho", "nuvem"};
    private static final String[] MAGIA_LABEL = {"Sugar", "Explosão", "Espinho", "Nuvem"};
    private static final String[] TABS = {"STATUS", "RODINHA", "SKILLS"};
    private static final String[] BRANCHES = {"Sangue", "Armas", "Forma/Necro"};

    private static final int BG = 0xF20D0210, PANEL = 0xF21A0A24, PANEL2 = 0xF2241030;
    private static final int GOLD = 0xFFC9973F, GOLD_L = 0xFFF0C96A, BONE = 0xFFE8DCC0;
    private static final int BLOOD = 0xFFA3121B, BLOOD_L = 0xFFD92632, BLOOD_D = 0xFF5E0810;
    private static final int TEXT = 0xFFFFE9D6, MUTED = 0xFFB8A0A0, GREEN = 0xFF3DDC68;

    private int tab = 0;
    private final long openedAt = System.currentTimeMillis();
    private boolean menuReleased;
    private int hoverSlice = -1, hoverSkill = -1, hoverTab = -1;

    public LordeScreen() { super(Component.literal("Lorde Vampiro")); }
    @Override public boolean isPauseScreen() { return false; }

    private int pw() { return Math.min(412, width - 8); }
    private int ph() { return Math.min(238, height - 8); }
    private int px() { return width / 2 - pw() / 2; }
    private int py() { return height / 2 - ph() / 2; }

    @Override public boolean keyReleased(KeyEvent event) {
        if (LordeClient.menuKey != null && LordeClient.menuKey.matches(event)) {
            menuReleased = true; return true;
        }
        return super.keyReleased(event);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_TAB) { tab = (tab + 1) % 3; return true; }
        if (LordeClient.menuKey != null && LordeClient.menuKey.matches(event)) {
            if (menuReleased && System.currentTimeMillis() - openedAt > 250) onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return true;
        double mx = event.x(), my = event.y();
        int x = px(), y = py(), w = pw();
        for (int i = 0; i < 3; i++) {
            int tx = x + w / 2 - 108 + i * 74;
            if (mx >= tx && mx < tx + 68 && my >= y + 22 && my < y + 38) { tab = i; return true; }
        }
        if (tab == 1) {
            int s = sliceAt(mx, my);
            if (s >= 0) { activateSlice(s); return true; }
            int gx = x + 14, gy = y + ph() - 30;
            if (mx >= gx && mx < gx + 92 && my >= gy && my < gy + 18) {
                LordeClient.send("weapon:nenhuma"); return true;
            }
        } else if (tab == 2) {
            int s = skillAt(mx, my);
            if (s >= 0) { LordeClient.send("skill:" + LordeMod.SKILLS[s].id()); return true; }
        } else {
            // Acesso rapido do status: espada / sugar / nuvem.
            int qy = y + ph() - 42;
            for (int i = 0; i < 3; i++) {
                int qx = x + 118 + i * 92;
                if (mx >= qx && mx < qx + 86 && my >= qy && my < qy + 30) {
                    if (i == 0) LordeClient.send("weapon:espada");
                    else if (i == 1) { LordeClient.send("sugar"); onClose(); }
                    else message("Nuvem de Morcegos ainda em produção.");
                    return true;
                }
            }
        }
        return true;
    }

    private void message(String s) {
        if (minecraft != null && minecraft.player != null)
            minecraft.player.sendSystemMessage(Component.literal("§7" + s));
    }

    private void activateSlice(int s) {
        if (s < 4) LordeClient.send("weapon:" + WEAPONS[s]);
        else if (s == 4) { LordeClient.send("sugar"); onClose(); }
        else message(MAGIA_LABEL[s - 4] + " ainda em produção.");
    }

    private int wheelCx() { return px() + pw() / 2; }
    private int wheelCy() { return py() + 138; }

    private int sliceAt(double mx, double my) {
        double dx = mx - wheelCx(), dy = my - wheelCy();
        double r = Math.hypot(dx, dy);
        if (r < 30 || r > 82) return -1;
        double a = Math.atan2(dy, dx) + Math.PI / 2;
        if (a < 0) a += Math.PI * 2;
        return (int) Math.round(a / (Math.PI / 4)) % 8;
    }

    private int[] skillPos(int i) {
        int branch = i / 3, row = i % 3;
        int x = px() + 58 + branch * 128, y = py() + 86 + row * 44;
        return new int[]{x, y};
    }

    private int skillAt(double mx, double my) {
        for (int i = 0; i < LordeMod.SKILLS.length; i++) {
            int[] p = skillPos(i);
            if (Math.hypot(mx - p[0], my - p[1]) <= 17) return i;
        }
        return -1;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        extractTransparentBackground(g);
        long now = System.currentTimeMillis();
        int[] st = minecraft != null ? LordeClient.state(minecraft.player) : new int[7];
        int x = px(), y = py(), w = pw(), h = ph();
        hoverTab = -1;
        for (int i = 0; i < 3; i++) {
            int tx = x + w / 2 - 108 + i * 74;
            if (mouseX >= tx && mouseX < tx + 68 && mouseY >= y + 22 && mouseY < y + 38) hoverTab = i;
        }
        hoverSlice = tab == 1 ? sliceAt(mouseX, mouseY) : -1;
        hoverSkill = tab == 2 ? skillAt(mouseX, mouseY) : -1;

        panel(g, x, y, w, h);
        // Cabecalho + abas
        g.text(font, "§6§lLORDE VAMPIRO", x + 12, y + 7, GOLD_L, true);
        String classe = LordeMod.CLASSES[Math.max(0, Math.min(4, st[1]))];
        String head = classe.toUpperCase() + "  •  Sangue " + st[2] + "/100";
        g.text(font, head, x + w - 12 - font.width(head), y + 7, 0xFFFFC9C9, true);
        for (int i = 0; i < 3; i++) {
            int tx = x + w / 2 - 108 + i * 74;
            boolean sel = tab == i;
            g.fill(tx, y + 22, tx + 68, y + 38, sel ? BLOOD_D : PANEL2);
            g.outline(tx, y + 22, 68, 16, sel ? GOLD_L : (hoverTab == i ? GOLD : 0xFF6B4A1F));
            g.centeredText(font, TABS[i], tx + 34, y + 26, sel ? 0xFFFFFFFF : MUTED);
        }
        if (st[0] == 0) {
            g.centeredText(font, "Você ainda não é vampiro.", x + w / 2, y + 110, TEXT);
            g.centeredText(font, "Use /lorde vampiro pra começar.", x + w / 2, y + 126, MUTED);
        } else if (tab == 0) drawStatus(g, st, now);
        else if (tab == 1) drawWheel(g, st, now);
        else drawSkills(g, st, now);

        g.centeredText(font, "X/Esc fecha • Tab troca aba • clique esquerdo usa",
                x + w / 2, y + h - 13, MUTED);
        bloodTransition(g, now);
        super.extractRenderState(g, mouseX, mouseY, partial);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG);
        g.outline(x, y, w, h, GOLD);
        g.outline(x + 3, y + 3, w - 6, h - 6, 0xFF6B4A1F);
        // Dentes de osso na borda superior/inferior (v007)
        for (int i = 0; i < w / 16; i++) {
            int tx = x + 8 + i * 16;
            g.fill(tx, y + 4, tx + 3, y + 8, BONE);
            g.fill(tx + 1, y + 8, tx + 2, y + 10, BONE);
            g.fill(tx, y + h - 8, tx + 3, y + h - 4, BONE);
        }
        // Cantos dourados
        int[][] c = {{x, y}, {x + w - 10, y}, {x, y + h - 10}, {x + w - 10, y + h - 10}};
        for (int[] p : c) { g.fill(p[0], p[1], p[0] + 10, p[1] + 3, GOLD); g.fill(p[0], p[1], p[0] + 3, p[1] + 10, GOLD); }
    }

    private void subPanel(GuiGraphicsExtractor g, int x, int y, int w, int h, String title) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.outline(x, y, w, h, 0xFF8A6428);
        if (title != null) g.text(font, title, x + 8, y + 5, GOLD_L, true);
    }

    /** Barra de sangue liquida: superficie ondulando, reflexo, bolhas, gota. */
    private void bloodBar(GuiGraphicsExtractor g, int x, int y, int w, int h, int blood, long now) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF1A0508);
        g.outline(x - 2, y - 2, w + 4, h + 4, GOLD);
        g.fill(x, y, x + w, y + h, 0xFF2A0A0E);
        int fill = Math.round(w * Math.max(0, Math.min(100, blood)) / 100f);
        for (int i = 0; i < fill; i++) {
            int wave = (int) Math.round(Math.sin(now / 240.0 + i * 0.22) * 1.6);
            int top = y + 2 + wave;
            g.fill(x + i, top, x + i + 1, y + h, i % 9 < 4 ? BLOOD : 0xFF8F1019);
            g.fill(x + i, top, x + i + 1, top + 2, BLOOD_L);
        }
        for (int b = 0; b < 7; b++) { // bolhas subindo
            int bx = x + 6 + (b * 37 + (int) (now / 90)) % Math.max(8, fill - 6);
            int by = y + h - 3 - (int) ((now / 130 + b * 5) % Math.max(3, h - 5));
            if (fill > 10) g.fill(bx, by, bx + 2, by + 2, 0xFFFF8A8A);
        }
        if (fill > 4) { // gota pingando na ponta
            int drip = (int) ((now / 90) % 12);
            g.fill(x + fill - 2, y + h + 2 + drip, x + fill, y + h + 5 + drip, BLOOD_L);
        }
        // Marcador losango dourado (v007)
        int mx = x + fill;
        for (int d = -5; d <= 5; d++) {
            int half = 5 - Math.abs(d);
            g.fill(mx - half, y + h / 2 + d, mx + half + 1, y + h / 2 + d + 1, GOLD_L);
        }
    }

    private void drawStatus(GuiGraphicsExtractor g, int[] st, long now) {
        int x = px(), y = py(), w = pw(), h = ph();
        // Forma (esquerda)
        subPanel(g, x + 12, y + 46, 92, 140, null);
        g.centeredText(font, st[4] == 1 ? "FORMA LORDE" : "FORMA HUMANA", x + 58, y + 52, GOLD_L);
        drawHead(g, x + 58, y + 96, 30, now, st[4] == 1);
        g.centeredText(font, st[4] == 1 ? "olhos brilhando" : "V transforma", x + 58, y + 140, MUTED);
        g.centeredText(font, "Progresso " + st[3], x + 58, y + 156, TEXT);
        // Nivel de sangue
        subPanel(g, x + 112, y + 46, w - 124, 52, "NÍVEL DE SANGUE");
        String num = st[2] + " / 100";
        g.text(font, num, x + w - 20 - font.width(num), y + 51, BLOOD_L, true);
        bloodBar(g, x + 122, y + 66, w - 144, 14, st[2], now);
        g.text(font, "Sugar enche • magias e transformação gastam • sol enfraquece",
                x + 122, y + 86, MUTED, false);
        // Trilha de classes
        subPanel(g, x + 112, y + 104, w - 124, 52, "ESTÁGIO DO VAMPIRISMO");
        int tx0 = x + 136, tx1 = x + w - 36, ty = y + 132;
        g.fill(tx0, ty, tx1, ty + 2, 0xFF4A2A35);
        for (int i = 0; i < 5; i++) {
            int nx = tx0 + (tx1 - tx0) * i / 4;
            boolean cur = i == st[1], done = i < st[1];
            int r = cur ? 11 + (int) (Math.sin(now / 200.0) * 1.5) : 9;
            circle(g, nx, ty + 1, r, cur ? BLOOD : done ? BLOOD_D : PANEL2);
            ring(g, nx, ty + 1, r, cur ? GOLD_L : GOLD);
            g.centeredText(font, String.valueOf(i + 1), nx, ty - 3, 0xFFFFFFFF);
            g.centeredText(font, LordeMod.CLASSES[i], nx, ty + 14, cur ? GOLD_L : MUTED);
        }
        // Acesso rapido
        String[] quick = {"Espada", "Sugar Sangue", "Nuvem"};
        for (int i = 0; i < 3; i++) {
            int qx = x + 118 + i * 92, qy = y + h - 42;
            g.fill(qx, qy, qx + 86, qy + 30, PANEL);
            g.outline(qx, qy, 86, 30, 0xFF8A6428);
            if (i == 0) weaponIcon(g, 0, qx + 4, qy + 3, 24, now);
            else magiaIcon(g, i == 1 ? 0 : 3, qx + 4, qy + 3, 24, now);
            g.text(font, quick[i], qx + 30, qy + 11, TEXT, true);
        }
    }

    private void drawWheel(GuiGraphicsExtractor g, int[] st, long now) {
        int x = px(), y = py(), w = pw(), h = ph();
        int cx = wheelCx(), cy = wheelCy();
        g.centeredText(font, hoverSlice >= 0
                        ? "SELECIONADA: " + (hoverSlice < 4 ? WEAPON_LABEL[hoverSlice] + " DE SANGUE"
                            : MAGIA_LABEL[hoverSlice - 4].toUpperCase())
                        : "RODINHA DO LORDE — armas e magias",
                cx, y + 44, GOLD_L);
        // Fatias
        for (int i = 0; i < 8; i++) {
            double mid = -Math.PI / 2 + i * Math.PI / 4, half = Math.PI / 8 - 0.03;
            int color = i == hoverSlice ? 0xE6B02040 : (i < 4 ? 0xD9241030 : 0xD91A0A24);
            for (double a = mid - half; a <= mid + half; a += 0.035) {
                for (int r = 31; r <= 80; r += 3) {
                    int sx = cx + (int) (Math.cos(a) * r), sy = cy + (int) (Math.sin(a) * r);
                    g.fill(sx - 1, sy - 1, sx + 2, sy + 2, color);
                }
            }
            int ix = cx + (int) (Math.cos(mid) * 57), iy = cy + (int) (Math.sin(mid) * 57);
            int size = i == hoverSlice ? 34 : 30;
            if (i < 4) weaponIcon(g, i, ix - size / 2, iy - size / 2, size, now);
            else magiaIcon(g, i - 4, ix - size / 2, iy - size / 2, size, now);
            String label = i < 4 ? WEAPON_LABEL[i] : MAGIA_LABEL[i - 4];
            int lx = cx + (int) (Math.cos(mid) * 94), ly = cy + (int) (Math.sin(mid) * 94);
            g.centeredText(font, label, lx, ly - 4, i == hoverSlice ? 0xFFFFFFFF : MUTED);
        }
        ring(g, cx, cy, 82, GOLD); ring(g, cx, cy, 30, GOLD);
        drawHead(g, cx, cy, 27, now, st[4] == 1);
        // Paineis laterais + guardar
        subPanel(g, x + 12, y + 62, 86, 58, "ARMAS");
        g.text(font, "Espada • Paxel", x + 20, y + 78, TEXT, false);
        g.text(font, "Maça • Arco", x + 20, y + 90, TEXT, false);
        g.text(font, "clique conjura", x + 20, y + 104, MUTED, false);
        subPanel(g, x + w - 98, y + 62, 86, 58, "MAGIAS");
        g.text(font, "Sugar • Explosão", x + w - 90, y + 78, TEXT, false);
        g.text(font, "Espinho • Nuvem", x + w - 90, y + 90, TEXT, false);
        g.text(font, "só Sugar pronta", x + w - 90, y + 104, MUTED, false);
        int gx = x + 14, gy = y + h - 30;
        g.fill(gx, gy, gx + 92, gy + 18, PANEL2);
        g.outline(gx, gy, 92, 18, GOLD);
        g.centeredText(font, "Guardar arma", gx + 46, gy + 5, TEXT);
        String info = "Sangue " + st[2] + "/100 • " + LordeMod.CLASSES[Math.max(0, Math.min(4, st[1]))];
        g.text(font, info, x + w - 14 - font.width(info), gy + 5, MUTED, true);
    }

    private void drawSkills(GuiGraphicsExtractor g, int[] st, long now) {
        int x = px(), y = py(), w = pw();
        g.text(font, "Progresso: " + st[3], x + 14, y + 44, GOLD_L, true);
        String right = "Estágio: " + LordeMod.CLASSES[Math.max(0, Math.min(4, st[1]))]
                + " • Sangue: " + st[2] + "/100";
        g.text(font, right, x + w - 14 - font.width(right), y + 44, MUTED, true);
        subPanel(g, x + 10, y + 56, w - 20, 164, null);
        for (int b = 0; b < 3; b++) {
            int bx = x + 58 + b * 128;
            g.fill(bx - 42, y + 62, bx + 42, y + 76, PANEL2);
            g.outline(bx - 42, y + 62, 84, 14, GOLD);
            g.centeredText(font, BRANCHES[b].toUpperCase(), bx, y + 65, GOLD_L);
            // Conector vertical de sangue
            for (int yy = y + 86; yy < y + 174; yy += 4)
                g.fill(bx - 1, yy, bx + 1, yy + 3, (yy / 4) % 2 == 0 ? BLOOD : BLOOD_D);
        }
        for (int i = 0; i < LordeMod.SKILLS.length; i++) {
            var sk = LordeMod.SKILLS[i];
            int[] p = skillPos(i);
            boolean locked = st[1] < sk.classeMin();
            boolean on = (st[5] & (1 << i)) != 0;
            int r = i == hoverSkill ? 17 : 15;
            circle(g, p[0], p[1], r, locked ? 0xFF2A2A33 : on ? BLOOD_D : PANEL2);
            ring(g, p[0], p[1], r, locked ? 0xFF555560 : on ? GOLD_L : GOLD);
            // Icone do no: magia/arma do ramo, animado
            int branch = i / 3, row = i % 3;
            if (locked) g.centeredText(font, "🔒", p[0], p[1] - 4, 0xFF9999A8);
            else if (branch == 0) magiaIcon(g, row, p[0] - 11, p[1] - 11, 22, now);
            else if (branch == 1) weaponIcon(g, row, p[0] - 11, p[1] - 11, 22, now);
            else magiaIcon(g, 3, p[0] - 11, p[1] - 11, 22, now);
            // Selo ON/OFF ou custo (classe minima)
            String seal = locked ? LordeMod.CLASSES[sk.classeMin()] : on ? "ON" : "OFF";
            int sw = font.width(seal) + 6;
            g.fill(p[0] + 8, p[1] - 20, p[0] + 8 + sw, p[1] - 10,
                    locked ? 0xFF333340 : on ? 0xFF14532D : 0xFF3A3A44);
            g.text(font, seal, p[0] + 11, p[1] - 19, locked ? MUTED : on ? GREEN : MUTED, false);
            // Nome ao lado, duas linhas se precisar
            String name = sk.name();
            int nx = p[0] + 20;
            if (font.width(name) > 82 && name.contains(" ")) {
                int cut = name.lastIndexOf(' ');
                g.text(font, name.substring(0, cut), nx, p[1] - 9, locked ? MUTED : TEXT, true);
                g.text(font, name.substring(cut + 1), nx, p[1] + 1, locked ? MUTED : TEXT, true);
            } else g.text(font, name, nx, p[1] - 4, locked ? MUTED : TEXT, true);
        }
        if (hoverSkill >= 0) {
            var sk = LordeMod.SKILLS[hoverSkill];
            String tip = sk.name() + " — " + sk.desc()
                    + (st[1] < sk.classeMin() ? " (libera em " + LordeMod.CLASSES[sk.classeMin()] + ")" : "");
            int tw = font.width(tip) + 12;
            int tx = Math.max(x + 8, Math.min(x + w - tw - 8, width / 2 - tw / 2));
            g.fill(tx, y + ph() - 34, tx + tw, y + ph() - 18, 0xF2000000);
            g.outline(tx, y + ph() - 34, tw, 16, GOLD);
            g.text(font, tip, tx + 6, y + ph() - 30, TEXT, false);
        }
    }

    /** Cabeca do vampiro pixel: pele cinza, olhos vermelhos pulsando, presas, chifres. */
    private void drawHead(GuiGraphicsExtractor g, int cx, int cy, int r, long now, boolean lord) {
        circle(g, cx, cy, r + 2, 0xFF0A0A12);
        ring(g, cx, cy, r + 2, GOLD);
        int skin = lord ? 0xFF8A93A8 : 0xFFC9A186, skinD = lord ? 0xFF5E6779 : 0xFFA67C5F;
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, dy > r / 2 ? skinD : skin);
        }
        // Chifres triangulares + orelhas pontudas
        if (lord) {
            for (int i = 0; i < r; i++) {
                g.fill(cx - r + i / 2, cy - r - i / 2, cx - r + i / 2 + 3, cy - r - i / 2 + 3, BONE);
                g.fill(cx + r - i / 2 - 3, cy - r - i / 2, cx + r - i / 2, cy - r - i / 2 + 3, BONE);
            }
        }
        // Sobrancelha em V + olhos vermelhos pulsando
        int eye = (int) (180 + 75 * Math.sin(now / 180.0));
        int eyeColor = 0xFF000000 | (eye << 16) | 0x2020;
        for (int i = 0; i < r / 2; i++) {
            g.fill(cx - r / 2 - 2 + i, cy - r / 4 + i / 3, cx - r / 2 + i, cy - r / 4 + i / 3 + 2, 0xFF1A1A22);
            g.fill(cx + r / 2 + 2 - i, cy - r / 4 + i / 3, cx + r / 2 - i, cy - r / 4 + i / 3 + 2, 0xFF1A1A22);
        }
        g.fill(cx - r / 2 - 3, cy - 2, cx - 3, cy + 2, eyeColor);
        g.fill(cx + 3, cy - 2, cx + r / 2 + 3, cy + 2, eyeColor);
        // Boca + presas
        g.fill(cx - r / 3, cy + r / 2, cx + r / 3, cy + r / 2 + 3, 0xFF2A0A0E);
        for (int i = 0; i < 6; i++) {
            g.fill(cx - r / 3 + 2 + i / 2, cy + r / 2 + i, cx - r / 3 + 5 - i / 2, cy + r / 2 + i + 1, 0xFFFFFFFF);
            g.fill(cx + r / 3 - 5 + i / 2, cy + r / 2 + i, cx + r / 3 - 2 - i / 2, cy + r / 2 + i + 1, 0xFFFFFFFF);
        }
    }

    private void weaponIcon(GuiGraphicsExtractor g, int i, int x, int y, int size, long now) {
        int frame = (int) ((now / 100) % 32);
        Identifier id = Identifier.fromNamespaceAndPath(LordeMod.MOD_ID,
                "textures/item/" + WEAPON_TEX[i] + ".png");
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, frame * 32f, size, size, 32, 32, 32, 1024);
    }

    private void magiaIcon(GuiGraphicsExtractor g, int i, int x, int y, int size, long now) {
        int frame = (int) ((now / 110) % 16);
        Identifier id = Identifier.fromNamespaceAndPath(LordeMod.MOD_ID,
                "textures/gui/icone_" + MAGIAS[i] + ".png");
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, frame * 32f, size, size, 32, 32, 32, 512);
    }

    private void circle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private void ring(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (double a = 0; a < Math.PI * 2; a += 0.04) {
            int sx = cx + (int) Math.round(Math.cos(a) * r);
            int sy = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(sx, sy, sx + 2, sy + 2, color);
        }
    }

    /** Transicao aprovada: onda de sangue cobre e escorre revelando. */
    private void bloodTransition(GuiGraphicsExtractor g, long now) {
        long t = now - openedAt;
        if (t > 650) return;
        float k = t / 650f; // 0..1 escorrendo pra baixo
        int cover = (int) (height * (1 - k));
        for (int sx = 0; sx < width; sx += 6) {
            int drip = (int) (Math.sin(sx * 0.35) * 14 + 18);
            g.fill(sx, 0, sx + 6, Math.max(0, cover - drip), 0xE65E0810);
            g.fill(sx, Math.max(0, cover - drip), sx + 6, Math.max(0, cover - drip) + 4, BLOOD_L);
        }
    }
}
