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

## 2026-12-20 — Magia Explosão de Sangue v001 ✅ aprovada

Veredito do Davi: **"Cacetada que coisa boa e isso mesmo que estava imaginando"**.

- **Prévia:** GIF em loop ~4s (64 frames) fundo escuro, `previa-explosao-sangue-v001.gif`, SHA256 `f50d51ec95b60328ca4d50e49d2c0498e37fed5569f61685985716f90ad46c77`, em `magias/` local e no PC (`C:\Users\redfu\Lorde Vampiro\magias\`), com 5 frames-chave (conjurando, voo, impacto, expansão, sugando de volta).
- **Animação:** clip `explosao_sangue` em arquivo separado (`lorde-vampiro-anim-explosao-sangue-v001.bbmodel`, SHA256 `ecec1ca99d3565e8b345e6e28c7a173412727024795f87d69dfcde87808006e0`), once de 2,4s, 16 ossos (conjurar → arremessar → acompanhar → sugar de volta), keyframes de partícula/som marcados (`blood_orb_conjure`, `blood_orb_throw`, `blood_explosion`, `blood_lifesteal_stream`). Modelo final intocado.

### Como a magia é (design fechado)

- **Conjuração e arremesso:** esfera de sangue líquido cresce girando na mão, com gotas orbitando/subindo e pingos caindo; gesto de jogar e a esfera voa em arco com rastro de gotas caindo atrás.
- **Impacto e expansão:** bate no inimigo causando dano direto e expande numa massa/onda de sangue escuro que causa dano em área em quem estiver em volta — feridas com respingo e escorrimento, respingos radiais com gravidade, poça no chão e empurrão nos atingidos.
- **Roubo de vida:** filetes de sangue sugando dos inimigos atingidos de volta pra mão do Lorde, orbe acumulando na mão, atingidos tremendo e inclinando pro Lorde. Fecha o ciclo.
- **Direção de arte:** a mesma aprovada na Sugar Sangue v002 — sangue escuro profundo, brilho só de reflexo molhado/viscoso, gotas com gravidade, nada de neon/energia.

### Regras de jogo já decididas (implementação depois)

- Dano direto no inimigo atingido pelo projétil + dano em área na expansão + roubo de vida dos atingidos de volta pro Lorde.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.
- No jogo: gesto = clip GeckoLib; esfera = entidade/projétil com rastro de partículas; expansão e filetes = partículas por código próprio sobre o sistema vanilla, nesta direção de arte.
- **A fechar com o Davi antes de programar:** custo de sangue, cooldown, raio da expansão e números de dano/roubo de vida.

## 2026-12-20 — Magia Espinho de Sangue v001 ✅ aprovada

Veredito do Davi: **"Caralho top"**.

- **Prévia:** GIF em loop ~4s (64 frames) fundo escuro, `previa-espinho-sangue-v001.gif`, SHA256 `a9604764252a02efab03672f21d6f9723080b4ad0590f1403fe0cae7f14eefe0`, em `magias/` local e no PC (`C:\Users\redfu\Lorde Vampiro\magias\`), com 5 frames-chave (conjurando, solidificando, avançando, perfurando, dissolvendo).
- **Animação:** clip `espinho_sangue` em arquivo separado (`lorde-vampiro-anim-espinho-sangue-v001.bbmodel`, SHA256 `ed396a1d8b3aa58096d6a3b2a5cc9f5d512b01cf04f8952145ac819878c5a50a`), once de 2,4s, 16 ossos (conjurar → empurrar/solidificar → perfurar → dissolver), keyframes de partícula/som marcados (`blood_spike_conjure`, `blood_spike_solidify`, `blood_spike_pierce`, `blood_spike_dissolve`). Modelo final intocado.

### Como a magia é (design fechado)

- **Conjuração:** sangue líquido se junta girando na mão do Lorde, gotas subindo e pingando.
- **Solidificação:** o Lorde empurra a mão pra frente e o sangue solidifica no ar em espinhos longos e afiados de sangue cristalizado — vermelho escuro, pontas mais claras/translúcidas, brilho molhado nas arestas, rachaduras internas, gotas se soltando na formação.
- **Avanço e perfuração:** espinhos avançam em leque pra frente e atravessam os inimigos à frente, com ferida, respingo e escorrimento, empurrão e tremor nos atingidos, poça pingando no chão.
- **Dissolução:** espinhos racham, encurtam e dissolvem de volta em sangue líquido pingando, fechando o ciclo.
- **Direção de arte:** a mesma aprovada na Sugar Sangue v002 e na Explosão de Sangue v001 — sangue escuro profundo, brilho só de reflexo molhado/viscoso, gotas com gravidade, nada de neon/energia.

### Regras de jogo já decididas (implementação depois)

- Dano perfurante em linha/leque à frente: espinhos de sangue solidificado avançam na direção do olhar e perfuram os inimigos atingidos, com empurrão.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.
- No jogo: gesto = clip GeckoLib; espinhos = entidade/modelo cristalizado ou partículas sólidas por código próprio sobre o sistema vanilla, nesta direção de arte; dissolução em gotas ao fim.
- **A fechar com o Davi antes de programar:** custo de sangue, cooldown, alcance, abertura do leque e números de dano.

## 2026-12-20 — Magia Nuvem de Morcegos v002 (espiral) ✅ aprovada

Veredito do Davi: **"Exatamente"** — era a espiral que ele imaginou.

- **Prévia:** GIF em loop ~4s (64 frames) fundo escuro, `previa-nuvem-morcego-v002.gif`, SHA256 `19da28ed8aefaa2b65f3f5b66ac1bfe3cae2feb3db3120866e1034eae425df81`, em `magias/` local e no PC (`C:\Users\redfu\Lorde Vampiro\magias\`), com frames-chave (espiral de frente, espiral de cima, atingindo, sugando) e antes/depois v001×v002.
- **Animação:** clip `nuvem_morcego` em arquivo separado (`lorde-vampiro-anim-nuvem-morcego-v002.bbmodel`, SHA256 `9fb35e9aa2546717f7e5e1aaf95b4a894b6931b58cd12b7eab85a1bf430d231a`), loop de 3,0s, 16 ossos, keyframes de partícula/som marcados (`bat_swarm_summon`, `bat_swarm_orbit`, `bat_swarm_bite`, `bat_swarm_drain`). Modelo final intocado.

### Como a magia é (design fechado)

- **Enxame em espiral:** 36 morcegos de olhos vermelhos brilhando organizados numa hélice de 3,25 voltas subindo ao redor do Lorde, do chão até acima da cabeça, girando contínua — de frente lê hélice, de cima lê espiral. Fio de sangue escuro com reflexo molhado ligando os morcegos, gotas girando junto.
- **Dano ao redor:** morcegos saem da espiral em ciclos, mordem os inimigos próximos (ferida, respingo, escorrimento, tremor) e voltam pra espiral.
- **Suga de vida:** filetes de sangue escuro fluem dos inimigos atingidos pro Lorde, orbe acumulando nele, enquanto a espiral estiver ativa.
- **Direção de arte:** a mesma aprovada nas outras magias — sangue escuro profundo, brilho só de reflexo molhado/viscoso, gotas com gravidade, nada de neon/energia.

### Regras de jogo já decididas (implementação depois)

- Enquanto ativa, a espiral gira em volta do vampiro: dano em área nos inimigos ao redor + suga de vida, sangue voltando pro Lorde (enche a barra de sangue / roubo de vida).
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.
- No jogo: gesto = clip GeckoLib em loop; morcegos = entidades/partículas próprias em hélice orbitando o jogador e mergulhando nos alvos; filetes = partículas por código próprio sobre o sistema vanilla, nesta direção de arte.
- **A fechar com o Davi antes de programar:** custo de sangue por segundo (ou custo fixo + duração), cooldown, raio/altura da espiral, quantidade de morcegos e números de dano/suga.

## 2026-12-20 — Armas de Sangue (pixel art v006 + animação fluido v001) ✅ aprovadas

Vereditos do Davi: **"Agora ficou top"** (conjunto pixel art) e **"Incrivel ta de parabens"** (animação de sangue fluido).

- **Pixel art:** espada, paxel, maça e arco de sangue em sprites 32×32, grade `grade-armas-sangue-v006.png` SHA256 `b52911cdab9a4ef377c185132e3372066622eddbe5b7cc9c6f7adf5a8ec92de1`, em `magias/pixel-art-armas-v006/` local e no PC.
- **Animação fluido:** grade animada das 4 `grade-armas-sangue-fluido-v001.gif` SHA256 `dab41b3dfb8267009fc2e066ddcc5b2e7c8d78d671ed562ab8ffd0d27dbb2bd4` e espada em destaque `espada-sangue-fluido-v001.gif` SHA256 `d2b1547998626b1ba07326ad4e4ac7323e9e8055cbe72a48e76cda4f89495397`, em `magias/pixel-art-armas-anim-v001/`, com tiras de textura 32×1024 por arma prontas pra item animado.

### Como as armas são (design fechado)

- **Silhuetas agressivas triangulares, que dão medo:** espada serrilhada farpada com guarda em garra, maça estrela de espinhos, arco farpado com flecha farpada — pedido dele: mais triângulos, assustador.
- **Paxel na referência dele:** bico de picareta curvo longo à esquerda, pá no topo da cabeça, machado largo dentado à direita, enxada em L no pomo — picareta + machado + pá + enxada legíveis de cara.
- **Sangue fluido animado:** sangue escorrendo pelas lâminas, veias pulsando, brilho molhado varrendo, gotas formando, alongando e pingando em loop suave, estilo textura animada das armas vivas do Simbionte.
- **Direção de arte:** sangue escuro cristalizado, dourado discreto combinando com a armadura, nada de neon.

### Regras de jogo (implementação depois)

- Armas do Lorde igual ao conceito das armas vivas do Simbionte: forma reconhecível, material vivo.
- **A fechar com o Davi antes de programar:** dano de cada arma, custo de sangue pra conjurar/manter e por golpe/tiro, estágio que libera cada uma, durabilidade.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

## 2026-12-20 — Layout de Status v007 ✅ aprovado (corrige v002)

Veredito do Davi no conjunto final: **"Top"**. A v002 tinha sido aprovada sem querer e ele desaprovou em seguida ("ta muito basico quero mais bonito animações") — este registro substitui o da v002.

- **GIF principal:** `previa-layout-animado-v007.gif` SHA256 `acfc7f752273549906bbf1022dfffd8d12911bcb0f9ea37463f304cc14e4799a`, em `status-layout-v007/` local e no PC.
- **Grade de ícones animados:** `grade-icones-magias-animados-v007.gif` SHA256 `73db8731ded614732d85f71390db81547f8f1e93a7b51ece3675cff16708039c`; grade das 3 telas `grade-status-layout-v007.png` SHA256 `96fc4afef0f61a2acfe1ffa580f78f8da82ec421b64ac9aae8d96a143f2fe471`. Tiras de textura animada 32×512 por ícone prontas pra programação.

### Como o layout é (design fechado)

- **Status/HUD:** forma Lorde, barra de **nível de sangue** (prévia 72/100) líquida pixel art — superfície ondulando com reflexo molhado, bolhas subindo e estourando, gota formando/alongando/pingando/respingando — e **estágio do vampirismo** em trilha **Novato → Adepto → Mestre → Superior → Lorde**, atual em destaque pulsando.
- **Rodinha:** 8 fatias — 4 armas de sangue aprovadas + 4 magias aprovadas — com a **cabeça do vampiro no centro**, igual ao Simbionte, olhos vermelhos pulsando; seleção gira e pulsa com sangue fluindo na fatia.
- **Skills:** árvore igual à do Simbionte, ramificações Sangue / Armas / Forma-Necro, nós com ON/OFF brilhando e sangue descendo pelos conectores, bloqueados com cadeado e custo, pontos de essência no topo.
- **Design premium sanguíneo:** molduras ouro+osso ornamentadas, fundo texturizado com brasas, sangue pixel art bem feitinho fluindo/pingando nas 3 telas — filetes, veias pulsando, poças ondulando.
- **Transição entre telas aprovada ("Eita que lindo"):** onda de sangue líquido cobre a tela com línguas orgânicas e gotas pingando, enche de sangue vivo com bolhas e escorre revelando a próxima tela com filetes residuais e poças. Nada de cortina chapada.
- **Ícones de magia no nível das armas e animados:** Sugar (filetes fluindo pro orbe, garra puxando, gota pingando), Explosão/Esfera (núcleo rachado pulsando, respingo girando, gotas orbitando), Espinho (crescendo em onda, pontas acendendo, poça ondulando), Nuvem (morcegos orbitando em espiral, olhos piscando) — loop suave, sangue escuro cristalizado/líquido, dourado discreto.

### Histórico v002–v006 (vereditos dele, um eixo por vez)

- v002 desaprovada: muito básico, queria mais bonito e animações.
- v003: design premium + animações; animação de sangue ainda básica, queria pixel art bem feitinha.
- v004: sangue líquido caprichado; sangue da transição não agradou.
- v005: transição refeita — "Eita que lindo"; ícones de magia abaixo da qualidade das armas.
- v006: ícones redesenhados — "Agora sim goste"; pediu animação pra eles.
- v007: ícones animados — **"Top"**, conjunto aprovado.

### A fechar com o Davi antes de programar

- Nomes exatos das classes (ele citou adepto, mestre lendário e Lorde Vampiro; na prévia entrou Adepto como degrau 2 — Mestre Lendário substitui algum degrau?).
- Barra de sangue com número (72/100) ou sem número, igual à HUD do Simbionte.
- Teclas de status/rodinha/skills; nome e ganho dos pontos, custo por nó e reset da árvore.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

## 2026-12-20 — Transformação v003 (bolha de sangue) ✅ aprovada

Veredito do Davi: **"Top"** e pediu pra fazer no Blockbench — clip aberto no Blockbench do PC dele em `C:\Users\redfu\Lorde Vampiro\magias\transformacao-v003\lorde-vampiro-anim-transformacao-v003.bbmodel`.

- **GIF:** `previa-transformacao-v003.gif` SHA256 `96f6e643948b56744db86fad2ff4f4d6e07897c2992fb24fed8385c67632c99f`, em `magias/transformacao-v003/` local e no PC (12 arquivos, hash conferido igual).
- **Clip Blockbench/GeckoLib separado:** `lorde-vampiro-anim-transformacao-v003.bbmodel` SHA256 `483f03646a42a3c48ba6245945d1d3bcb71a24ba8b46e64dece5e167cb72bd31`, once 5,0s, 18 ossos, keyframes `blood_bubble_spiral/blackhole/collapse/explode` + `lord_roar`. Modelo final v013 intocado.

### Como a transformação é (design fechado, correção dele: bolha, não ovo)

1. **Bolha de sangue esférica** se forma em espiral em volta do Steve, **do pé pra cabeça**, até cobrir tudo.
2. **Rotaciona como buraco negro:** disco de sangue orbitando a bolha, gotas e filetes sendo sugados pra dentro em espiral, velocidade aumentando.
3. **Colapsa** pra dentro virando núcleo denso brilhando e **explode** em camadas (onda, névoa, respingo, gotas com gravidade).
4. **Lorde aparece rugindo:** aterrissa com peso, asas abrem em estágios, braços e cabeça sobem, mandíbula abre progressiva, olhos brilhando, sangue escorrendo do corpo.
5. Fluidez da v002 mantida: 120 frames ~24fps, easing em todas as fases, sangue pixel art no padrão aprovado.

### Histórico v001–v002

- v001: casulo rotativo — cena certa, pediu mais fluidez e qualidade.
- v002: fluidez/qualidade superiores, mas formato de ovo/casulo oval — corrigiu pra bolha esférica espiral pé→cabeça, buraco negro, colapso e explosão.
- v003: **"Top"**, aprovada e aberta no Blockbench dele.

### A fechar antes de programar

- Som do rugido aprovado depois (Rugido B dragão antigo, seção própria abaixo); custo de sangue e nível mínimo pra transformar, duração/cooldown da forma Lorde.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

## 2026-12-20 — Rugido B (dragão antigo) ✅ aprovado

Veredito do Davi: **"Rugido B, dragão antigo, aprovado"** — julgado pelo ouvido entre 3 amostras de base vanilla (A fera bruta/Warden, B dragão antigo, C chefe final/Wither).

- **Amostra guardada:** `audio/rugido-b-dragao-antigo-aprovado.mp3` SHA256 `e1a140c6e12ae80895561ecabc90a09d9f1f6d804b5f103e1361c9adf8e94804`, 2,95 s, ≈ −17,7 LUFS, pico −8,43 dBTP, local e no PC em `C:\Users\redfu\Lorde Vampiro\audio\`.
- **Receita (base vanilla 26.3, camadas):** growl do Ender Dragon (`mob/enderdragon/growl3.ogg`) pitch ×0,82 volume 0,62 + ambiente do Wither (`mob/wither/idle1.ogg`) pitch ×0,65 volume 0,20 com atraso de 250 ms — senhor antigo nobre e morto-vivo, sem colar a identidade de outro mob no Lorde.
- **Como entra na programação:** no keyframe `lord_roar` da Transformação v003, o código toca os **eventos vanilla em camadas** com pitch/volume/atraso da receita. **Sem embutir áudio da Mojang no jar** — zero redistribuição de asset; ajustar depois é mudar número no código. Nomes exatos dos SoundEvents na 26.3 se confirmam na fase de código.
- Julgamento final do volume/sensação é no teste em jogo; nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

## 2026-12-21 — Modelo e animação de Transformação v012 ✅ aprovados

Veredito do Davi: **"top modelo aprovado e animacao de tranformacao aprovado"**.

Este registro fecha a revisão do clip de transformação iniciada depois da prévia v003 e substitui o clip v003 como animação aprovada. A cena aprovada na v003 continua a mesma: bolha esférica de sangue em espiral do pé pra cabeça, rotação como buraco negro, colapso, explosão e o Lorde aparecendo rugindo. O que a v012 corrige é a produção do gesto no Blockbench.

- **Clip aprovado:** `lorde-vampiro-anim-transformacao-v012-rosto.bbmodel`, SHA256 `36b8386c941d3cf53136c1d860cc23b26cb119b11595e1769d627c01642e207a`, 42 animadores, 7,6 s, em `magias/transformacao-v012/`.
- **GIF corpo inteiro:** `render-blockbench-transformacao-v012-rosto.gif`, SHA256 `b25192fc1ffaf7de56a98b083d02a4d17a811680cbe4d487fde42c815cd31c1e`.
- **GIF close do rosto:** `close-rosto-rig-v012.gif`, SHA256 `ebc0ce012ed8e1d0dc9a7cef2fc7aa0173ee9dc95f7640f8743337303291d921`.
- **Modelo:** modelo final v013 reaprovado junto, sem alteração da geometria aprovada.

### O que ficou fechado na revisão v004–v012

- **Rugido legível e fluido:** cabeça balançando levemente pra direita e esquerda durante o rugido, mandíbula aberta, peito estufado, movimento secundário e easing — sem pose dura.
- **Asas:** na primeira transformação abrem até o final no rugido e depois recolhem fluidamente até ficarem pequenas atrás das costas, sem entrar no corpo nem na perna.
- **Mãos com rig próprio:** 10 ossos novos por mão no clip (dedos e polegar), movimento baseado em anatomia real e nas fotos da mão do Davi; dedão na posição anatômica, nunca virado pra coxa. Mão aprovada na v011 ("agora sim") e mantida na v012.
- **Rosto:** presas sempre visíveis no rugido, sem dente sumindo nem bug — o interior da boca foi pra trás dos dentes.
- **Sangue:** bolha, buraco negro, colapso e explosão seguem como keyframes de partícula no clip; ganham vida por partículas na programação. Steve não está no arquivo; a troca Steve → Lorde é lógica de código.

### Histórico da revisão (vereditos dele, um eixo por vez)

- v003: prévia aprovada, mas no render o gesto não lia rugido — sinais invertidos no clip.
- v004: sinais corrigidos; ele julgou duro, sem fluidez e cara bugada.
- v005: fluidez e rosto corrigidos — "bem melhor"; pediu asas sem bugar no corpo e cabeça balançando no rugido.
- v006: cabeça balançando; asa ainda entrava na perna e ele definiu a regra abre-total → recolhe-pequena.
- v007: regra aplicada, mas no Blockbench real as asas não abriam e a parte de baixo estava errada — a prévia usava ordem de rotação diferente da do Blockbench.
- v008: render na ordem do Blockbench, asas sólidas abrindo de verdade, sem clip e sem barra preta da capa.
- v009–v010: rig de dedos criado e movimento refeito por anatomia real a partir das fotos da mão dele.
- v011: dedão corrigido pra posição anatômica — mão aprovada ("agora sim").
- v012: rosto corrigido, presas visíveis — **modelo e animação de transformação aprovados**.

### Limites declarados

- Prévias são render do arquivo `.bbmodel` fundo escuro, não screenshot da GUI do Blockbench nem o jogo; fluidez final confirma no play e em jogo.
- Funcionário (segundo Muse) ainda não validou esta entrega — validação pendente, declarada.
- Sem código e sem jar: design aprovado ≠ implementar ≠ gerar jar.

## 2026-12-21 — Mordida Furtiva v001 (ícone + cena + spec) ✅ aprovada

Veredito do Davi ao ver o ícone, o ícone animado e a prévia de cena: **"sim"** — é isso que ele imaginou.

### Como funciona (spec definida por ele)

- **Vale nas duas formas:** humano (vampiro não transformado) e transformado em Lorde Vampiro.
- **Segurar Shift + mirar** num alvo válido (aldeão, zumbi, esqueleto etc.): aparece o **ícone de mordida sobre o alvo mirado**, indicando que dá para morder.
- **Apertar a tecla da mordida** (tecla ainda a definir com ele): o vampiro morde o alvo mirado.
- **Sem rastros:** o alvo sofre o dano e tem o sangue sugado (enche a barra de sangue), mas **não percebe, não fica hostil** e não sabe que sofreu. É o oposto da magia Sugar Sangue, em que o alvo percebe e fica hostil.

### Visual aprovado

- **Ícone v001** pixel art 32×32 no padrão aprovado (sangue escuro profundo, osso, dourado): gengiva escura em arco, duas presas longas triangulares com sangue na ponta, dentinhos entre elas e gotas caindo. Sprite `icone-mordida-furtiva-32.png` SHA256 `69b9bed00707b7150928c510e73934744171c5e5261b911ad0042b124366baa3`; grade de apresentação `grade-icone-mordida-furtiva-v001.png` SHA256 `5b2aa96eebf0169acedcd95dfd175e708925513da046872ec792600ba41c1be0`, em `magias/mordida-furtiva-v001/`.
- **Ícone animado v001:** `icone-mordida-furtiva-animado-v001.gif` SHA256 `0c108efc62e50bf647bc66370e3880c66b037ee3899cd726edc2e9d7b1a707b4` (pulso + gota em loop); tira de textura 32×512 pronta pra programação.
- **Prévia de cena v001:** `previa-cena-mordida-furtiva-v001.gif` SHA256 `ca85d9adeec8d0d5a264df6fb278a0a0915a33f178ccc1db182ad356bf0717b7` — Shift mirando com o ícone sobre o aldeão → tecla da mordida → morde e suga (barra de sangue sobe) → aldeão segue sem saber de nada, sem rastros.

### A fechar com o Davi antes de programar

- Qual tecla executa a mordida; alcance máximo da mira; precisa estar atrás/agachado ou só Shift + mira basta.
- Quais alvos valem (aldeão, zumbi, esqueleto, outros jogadores, animais?) e se alvo dormindo muda algo.
- Dano, quantidade de sangue sugado, cooldown e se pode repetir no mesmo alvo.
- Se testemunhas (outros aldeões/guardas) percebem mesmo o alvo não percebendo.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

### Limites declarados

- Ícone e cena são prévia/mock pixel art fundo escuro, não o jogo; julgamento final em jogo.
- Funcionário (segundo Muse) ainda não validou esta entrega — validação pendente, declarada.
- Sem código e sem jar: design aprovado ≠ implementar ≠ gerar jar.

## Próximos passos (na ordem do Davi)

1. Mordida Furtiva v001 aprovada; fechar tecla e alcance com o Davi. Próxima frente visual depois, uma de cada vez — candidatas: necromancia (gárgula/esqueleto), voo com asas abrindo.
2. Animações do modelo.
3. Programação por último (aí entram camada emissiva dos olhos, partículas de sangue e regras de jogo).

## 2026-12-21 — Produção do mod começou (ordem do Davi)
Davi: animações por enquanto do Minecraft vanilla, depois ele vê se adiciona mais; "pode começar a produção do mod agora... mão na massa".
- **0.1.0-fabric.1 compilada/validada estruturalmente, NÃO testada em jogo por ele (parcial).** Jar `lorde-vampiro-0.1.0-fabric.1.jar` SHA256 `6d1d7ef208e33a461df12be30985f1f0961f7e7292d7aab73dea464b312bb3a5`, instalada na instância `teste` (jogo fechado, Minecraft não aberto por Muse).
- Entrou: dados do jogador (vampiro, classe Novato→Adepto→Mestre→Superior→Lorde, sangue 0-100, progresso, forma; fome segue vanilla separada), barra de sangue + classe na HUD, transformação em Lorde (modelo aprovado v013/v012 via GeckoLib, clip de transformação aprovado, rugido B em camadas vanilla, voo criativo + planar B estilo elytra, força/velocidade/resistência/visão noturna, gasta sangue), Mordida Furtiva (Shift+mira mostra ícone aprovado sobre o alvo, F padrão configurável, sem rastros — alvo não percebe nem fica hostil, +18 sangue), Sugar Sangue (G, alcance 12, dano 6, +25 sangue, alvo percebe/hostil, filetes de partículas), sol enfraquece sem dano (Lorde quase resiste), regen com sangue alto, evolução de classe por progresso.
- Comandos de teste: `/lorde help|status|vampiro|transformar|mordida|sugar|sangue set <0-100>|classe set <0-4>|cura`. Teclas configuráveis: F mordida, V transformar, G sugar, B planar.
- Código em `mod/` no repo. Funcionário (segundo Muse) pendente. Próximo: Davi testar em jogo e mandar os errinhos.

## 2026-12-21 — Modelo simplificado v004 ✅ aprovado como forma Lorde

Davi viu o modelo complicado em jogo (fabric.1) e pediu um segundo modelo bem mais simplificado, formato Steve um pouco maior, pixel art 128×128, sem firulas. Iteração v001–v004 com ele olhando no Blockbench: textura com profundidade/degradê de pele por região, tecido detalhado no nível do dourado, sem sobrancelha vermelha, olhos melhorados, presas só na skin 2D, orelhas e chifres um pouco mais pontudinhos/triangulares. Veredito: **"Perfeito, esse vai ser um modelo de transformação de Lorde"**. Modelo complicado v013 preservado, não apagado. Arquivos em `modelo-simplificado-v004/` e cópias no PC.

## 2026-12-21 — fabric.2 parcial compilada/validada (NÃO testada em jogo)

Ordem do Davi: modelo simplificado v004 como forma Lorde + skill tree/status no X igual Simbionte + armas de sangue pra testar; reforço: transformação nada seca (casulo/bolha, buraco negro, surge rugindo). Anotado em IDEIAS.md: magia de sangue real (não partícula vanilla simples) pra tratar depois.

- **Jar:** `lorde-vampiro-0.1.0-fabric.2.jar`, 195.133 bytes, SHA256 `285d4299a07cafb4dcf6add3592320e85a893081db978271b4674fdbde2a88d9`, build no PC (JDK 25, Gradle 9.8.2, Loom 1.19.3, Fabric 26.3) BUILD SUCCESSFUL, conteúdo conferido. Cópia na instância `teste`; jogo estava aberto com a fabric.1 travando o arquivo — vigia remove a fabric.1 quando o jogo fechar, antes de reabrir. Minecraft não aberto por Muse.
- **Modelo simplificado v004** na transformação (41 elementos/10 ossos, textura 128×128, animação surgir rugindo: asas abrem e recolhem pequenas, braços sobem, cabeça balança).
- **Transformação em sequência (~2,7s):** espiral de sangue escuro pé→cabeça fechando casulo/bolha com poça pingando nos pés → rotação/colapso tipo buraco negro sugando → explosão de sangue e o Lorde surge rugindo (rugido B camadas vanilla), pronto pra batalha. Partículas próprias coreografadas, não vanilla solta.
- **Tela X** status/skills/armas: classe, barra de sangue, progresso, rodinha 4 armas + 4 magias (Sugar funcional; Explosão/Espinho/Nuvem em produção), skill tree 9 nós Sangue/Armas/Forma-Necro com ON/OFF, cadeado por classe e efeitos reais (mordida/sugar/regen/armas/voo/resistência).
- **Armas de Sangue conjuráveis** (pixel art v006 + fluido animado): espada, paxel (minera/corta/cava/ara), maça vanilla e arco com flecha infinita; custo de sangue, clicar de novo guarda. Comandos `/lorde arma <espada|paxel|maca|arco|nenhuma>`, `/lorde skills`, `/lorde skill <id>`.
- **Errinho do F corrigido:** F é a tecla vanilla de trocar de mão e o clique não chegava; agora polling com borda de subida pra todas as teclas do mod. Alcance da mordida 5,0.
- Funcionário (segundo Muse) pendente. Próximo: Davi fechar/reabrir o jogo, testar e mandar os errinhos.

## 2026-12-21 — fabric.3 parcial compilada/validada (NÃO testada em jogo)

Davi: prévia boa, mas efeito real no jogo inferior — quer ver o efeito real que aparece no Minecraft. Sugar Sangue refeita seguindo a prévia Blockbench v001 (mão levantada em terceira pessoa, sangue fluido real).

- **Jar:** `lorde-vampiro-0.1.0-fabric.3.jar`, 205.547 bytes, SHA256 `678b34eb6b7733fdf8fe62689e49d0b85bf200056b4bc9b551dffd2731d8ad04`, BUILD SUCCESSFUL no PC (JDK 25/Gradle 9.8.2/Loom 1.19.3/Fabric 26.3), conteúdo conferido (classes + partículas/texturas/animação). Cópia na instância `teste`; jogo estava aberto, vigia remove fabric.1/fabric.2 quando fechar — Davi fecha e reabre pra testar, sem duplicar mod. Minecraft não aberto por Muse.
- **Partículas customizadas próprias** (`BloodParticle`, texturas pixel art próprias): gota do filete, pingo com gravidade que estica ao cair, orbe pulsante na mão e respingo achatado no chão. Nada de partícula vanilla no Sugar.
- **Sugar Sangue em canal de ~2,5s (tecla G / `/lorde sugar`):** mão esquerda levantada (animação `sugar_sangue` no modelo simplificado v004, terceira pessoa), 3 filetes de sangue em arco do peito do inimigo até a mão com gotas viajando, ferida no peito, pingos caindo do filete e da mão, respingo/poça nos pés dos dois e orbe de sangue pulsante na mão. Dano e sangue aos poucos (total 6 dano/+25 sangue; Sugar Forte 10/+35), alvo percebe e fica hostil, cancela se sair do alcance ou morrer.
- Funcionário (segundo Muse) pendente. Próximo: Davi fechar/reabrir, testar o Sugar em terceira pessoa e mandar os errinhos — julgamento do efeito real é dele em jogo.
