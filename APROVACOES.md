# Lorde Vampiro — registro de aprovações

Registro consultável do que o Davi já aprovou neste projeto, para não perder decisão nem refazer o que já foi fechado. Cada item traz data, veredito dele e onde está o arquivo.

> Regra do projeto: design aprovado ≠ implementar ≠ gerar jar. Aprovação aqui fecha o design/visual; código e jar só nas suas etapas.
> Ordem de trabalho definida pelo Davi: modelo 3D primeiro, uma coisa de cada vez → animações → programação por último.

## 2026-12-20 — Modelo 3D final do Lorde (v013) ✅ aprovado

Veredito do Davi: modelo bom o suficiente para ser o modelo praticamente final do vampiro; nos olhos brilhando no escuro, **"Uowww"**.

- **Arquivo:** `lorde-vampiro-modelo-final.bbmodel` (cópia idêntica da v013), GeckoLib, **535 elementos / 29 ossos**.
- **SHA256:** `41ebfe742d0686bd9c047d2ea5373cebad8e6b724993fe7631db5fbb14554ceb`
- **Onde está:** pasta local do projeto (`modelo/`) e no PC do Davi (`C:\Users\redfu\Lorde Vampiro\modelo\`), hash conferido igual nos dois. Camada emissiva dos olhos ao lado do modelo.
- **Histórico:** v001–v013 preservadas sem sobrescrever, local e no PC — cada versão nasceu de um veredito dele, um eixo por vez.

### Decisões fechadas no modelo

- **Rosto enfurecido:** sobrancelha em V com a ponta **interna** (perto do nariz) bem mais baixa que a externa — ponta interna alta lia tristeza e foi corrigido. Olhos vermelhos em fenda inclinada acompanhando a sobrancelha, nariz enrugado de rosnado, lábio levantado mostrando presas dentro da boca, mandíbula travada pra frente. Nada de dócil.
- **Nariz tipo Voldemort:** sem nariz de morcego; face quase plana na região, só duas fendinhas verticais discretas de narina, como no Lorde do Skyrim. Veredito dele: "bicho feio, mas ficou da hora".
- **Estrutura humanoide** um pouco Minecraft (não Steve literal): crânio, testa, bochechas e mandíbula humanos, com identidade de vampiro — orelhas pontudas em peça só, chifres triangulares agressivos, presas triangulares dentro da boca, pele cinza pálida.
- **Musculatura detalhada** de braços e pernas no nível do rosto: deltoide, bíceps com pico e veia, tríceps, antebraço completo; quadríceps, posterior, patela, panturrilha de duas cabeças, tendão de Aquiles.
- **Asas encolhidas atrás das costas** como pose padrão: conectadas na raiz, membrana atrás do corpo (atrás até da capa), garras da asa apontando pra cima atrás dos ombros. Nunca por dentro do modelo. A abertura é trabalho de animação, depois.
- **Proporção humana:** braços encurtados com a mão terminando na linha da coxa e pernas alongadas — antes lia "Bobinski do Coraline", corrigido e aprovado ("a proporção resolveu mesmo").
- **Olhos brilhando no escuro:** camada emissiva separada pintada só nos olhos (igual olho de aranha/enderman) — acesos no escuro sem iluminar o resto do corpo nem virar fonte de luz. A camada entra no renderer na etapa de programação; intensidade real só confirma em jogo.
- **Armadura sobre o peito** (placa dourada com espessura e gema saliente, correntes até as ombreiras), tanga dourada com painéis vermelho-escuros, capa escura, garras triangulares curvadas fechando pra dentro da palma, pé com calcanhar/arco/dedos assentados.

### Limites declarados (não são reprovação)

- Textura por zonas sombreadas; membrana da asa em colunas finas sobrepostas, não malha única.
- Prints de julgamento são prévia renderizada fundo escuro, não screenshot da GUI do Blockbench (GUI não verificada).
- Brilho real dos olhos só confirma em jogo.

## 2026-12-20 — Magia Sugar Sangue v002 ✅ aprovada

Veredito do Davi: **"Nuuusaaa que incrivel"**. Padrão que ele fixou: as magias de sangue têm que ser tão boas, brilhantes e impactantes quanto os olhos brilhantes.

- **Prévia:** GIF em loop ~3s (48 frames) fundo escuro, `previa-sugar-sangue-v002.gif`, SHA256 `895a04666477c53a36629460e7f59d08793976055a2353664a9f98d7f11ec524`, em `magias/` local e no PC (`C:\Users\redfu\Lorde Vampiro\magias\`), com frames-chave e antes/depois v001×v002.
- **Animação:** clip `sugar_sangue` em arquivo separado (`lorde-vampiro-anim-sugar-sangue-v002.bbmodel`, SHA256 `6a6c3d33749d7e47bfd355e92890b1a862389f40bfbfaf4020d50cb757ca7383`), loop de 1,6s, 16 ossos, keyframes de partícula/som marcados. Modelo final intocado.

### Como a magia é (design fechado)

- **Gesto de puxar:** braço estica com a garra aberta, puxa pro corpo fechando a garra, cabeça no alvo, mandíbula abrindo, asas abrindo levemente; segura e repete em ciclo enquanto a magia estiver ativa.
- **Sangue de verdade, não feixe de energia:** vermelho escuro profundo com brilho só de reflexo molhado/viscoso na borda. Filetes irregulares com bojos e coágulos viajando do alvo pra mão, gotas se soltando e caindo com gravidade, respingo e poça no chão.
- **Direção sempre alvo → mão:** o sangue sai do peito do alvo (ferida com escorrimento na roupa) e acumula num orbe líquido pingando na mão do usuário na puxada máxima. Alvo treme e inclina pro Lorde.

### Regras de jogo já decididas (implementação depois)

- Causa dano, suga bastante sangue, o alvo percebe e fica hostil, enche a barra de sangue do vampiro.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.
- No jogo: gesto = clip GeckoLib em loop; sangue = partículas por código próprio sobre o sistema vanilla, nesta direção de arte.

## Próximos passos (na ordem do Davi)

1. Próxima magia ou animação, uma de cada vez, no mesmo padrão de impacto — candidatas: esfera de sangue que explode e puxa o sangue em volta; transformação com rugido.
2. Animações do modelo.
3. Programação por último (aí entram camada emissiva dos olhos, partículas de sangue e regras de jogo).
