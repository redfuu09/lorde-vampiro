package com.redfu.lorde.client;

import com.redfu.lorde.LordeMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Tela X do Lorde (igual espírito do Simbionte): status + rodinha de
 * armas/magias + skill tree ON/OFF. Layout aprovado v007 como guia;
 * primeira versão funcional pra teste do Davi.
 */
public class LordeScreen extends Screen {
    private static final String[] WEAPONS = {"espada", "paxel", "maca", "arco"};
    private static final String[] WEAPON_LABEL = {"Espada", "Paxel", "Maça", "Arco"};
    private static final String[] MAGIAS = {"sugar", "explosao", "espinho", "nuvem"};
    private static final String[] MAGIA_LABEL = {"Sugar Sangue", "Explosão", "Espinho", "Nuvem"};

    public LordeScreen() { super(Component.literal("Lorde Vampiro")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        int cx = width / 2, top = height / 2 - 105;
        // Rodinha: 4 armas (clicar conjura/guardar) + 4 magias.
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(i * 45 - 90);
            int bx = cx - 150 + (int) Math.round(Math.cos(a) * 62) - 34;
            int by = top + 92 + (int) Math.round(Math.sin(a) * 62) - 10;
            final int idx = i;
            String label = i < 4 ? WEAPON_LABEL[i] : MAGIA_LABEL[i - 4];
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                if (idx < 4) LordeClient.send("weapon:" + WEAPONS[idx]);
                else if (idx == 4) { LordeClient.send("sugar"); onClose(); }
                else if (minecraft != null && minecraft.player != null)
                    minecraft.player.sendSystemMessage(
                            Component.literal("§7" + MAGIA_LABEL[idx - 4] + " ainda em produção."));
            }).bounds(bx, by, 68, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Guardar arma"),
                b -> LordeClient.send("weapon:nenhuma"))
                .bounds(cx - 184, top + 178, 68, 20).build());
        // Skill tree: um botão ON/OFF por nó, agrupado por ramo.
        int sx = cx + 8, sy = top + 34;
        for (int i = 0; i < LordeMod.SKILLS.length; i++) {
            var sk = LordeMod.SKILLS[i];
            addRenderableWidget(Button.builder(Component.literal(""), b -> {
                LordeClient.send("skill:" + sk.id());
            }).bounds(sx, sy + i * 21, 168, 19).build());
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        extractTransparentBackground(g);
        int cx = width / 2, top = height / 2 - 105;
        int[] st = minecraft != null ? LordeClient.state(minecraft.player) : new int[6];
        // Painel
        g.fill(cx - 200, top - 8, cx + 200, top + 216, 0xE60D0205);
        g.outline(cx - 200, top - 8, 400, 224, 0xFFA3121B);
        g.centeredText(font, "§4§lLORDE VAMPIRO", cx, top, 0xFFFFFFFF);
        // Status
        String classe = LordeMod.CLASSES[Math.max(0, Math.min(4, st[1]))];
        g.text(font, "Classe: " + classe + (st[4] == 1 ? " (Lorde)" : " (humano)"),
                cx - 192, top + 16, 0xFFFFC9C9, true);
        int bw = 180, bx = cx - 192, by = top + 28;
        g.fill(bx - 1, by - 1, bx + bw + 1, by + 11, 0xFF1A0508);
        g.fill(bx, by, bx + bw, by + 10, 0xFF2A0A0E);
        int fill = Math.round(bw * st[2] / 100f);
        if (fill > 0) {
            g.fill(bx, by, bx + fill, by + 10, 0xFFA3121B);
            g.fill(bx, by, bx + fill, by + 3, 0xFFD92632);
        }
        g.centeredText(font, "Sangue " + st[2] + "/100  •  Progresso " + st[3],
                bx + bw / 2, by + 1, 0xFFFFFFFF);
        g.centeredText(font, "Rodinha — armas e magias", cx - 150, top + 44, 0xFFFFC9C9);
        // Ícones das magias no centro da rodinha (tira animada, 1º frame)
        for (int i = 0; i < 4; i++) {
            Identifier icon = Identifier.fromNamespaceAndPath(LordeMod.MOD_ID,
                    "textures/gui/icone_" + MAGIAS[i] + ".png");
            g.blit(RenderPipelines.GUI_TEXTURED, icon,
                    cx - 150 - 34 + i * 18, top + 80, 0f, 0f, 16, 16, 32, 512);
        }
        // Skill tree labels sobre os botões
        g.text(font, "Skill tree — clique liga/desliga", cx + 8, top + 20, 0xFFFFC9C9, true);
        int sx = cx + 8, sy = top + 34;
        for (int i = 0; i < LordeMod.SKILLS.length; i++) {
            var sk = LordeMod.SKILLS[i];
            boolean locked = st[1] < sk.classeMin();
            boolean on = (st[5] & (1 << i)) != 0;
            String label = (locked ? "§8🔒 " : on ? "§a● " : "§7○ ")
                    + sk.name() + " §8[" + sk.branch() + "]"
                    + (locked ? " " + LordeMod.CLASSES[sk.classeMin()] : on ? " ON" : " OFF");
            g.text(font, label, sx + 5, sy + i * 21 + 5,
                    locked ? 0xFF777777 : 0xFFFFFFFF, true);
        }
        g.centeredText(font, "X/Esc fecha • F mordida • V transformar • G sugar • B planar",
                cx, top + 204, 0xFFB8A0A0);
        super.extractRenderState(g, mouseX, mouseY, partial);
    }
}
